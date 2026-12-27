package com.vknxworks.synapsectrl.data.server

import com.vknxworks.synapsectrl.data.api.SignIns
import com.vknxworks.synapsectrl.data.api.SynapseClient
import com.vknxworks.synapsectrl.data.api.ApiError
import com.vknxworks.synapsectrl.data.api.ServerStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** The active server and its API client. */
class ActiveServer(val server: Server, val client: SynapseClient)

/** Whether removing a server also logged its access token out on the server. */
enum class LogoutResult { LOGGED_OUT, FAILED, NOTHING }

/** A server was removed. [asideLeft]: something damaged that was set aside, maybe with its token, couldn't be deleted. */
class Removed(val logout: LogoutResult, val asideLeft: Boolean = false)

/** The active server's last status: what it runs, who's signed in, and whether it can be reached right now. */
data class Connection(
    val status: ServerStatus? = null,
    val loading: Boolean = true,
    val error: ApiError? = null,
)

/**
 * Keeps the list of servers, which one is active, an API client for it and its status.
 * Switching servers rebuilds the client; any change to a server (address, certificate, read-only) does too.
 */
class Sessions(
    private val store: ServerStore,
    private val baseHttp: OkHttpClient,
    private val scope: CoroutineScope,
    /** The app lock is locked: the tokens are sealed, and requests wait until it's unlocked. */
    private val locked: StateFlow<Boolean>,
    private val signIns: SignIns,
) {
    /** Decrypted tokens, kept in memory only while unlocked (see [forgetSecrets]). */
    private val secretCache = ConcurrentHashMap<String, ServerSecrets>()

    val servers: StateFlow<List<Server>> = store.servers

    /** Bumped when the token changes without other server settings changing, so the client is rebuilt. */
    private val revision = MutableStateFlow(0)

    /**
     * The client last made, with the server settings and revision it was made for. The value [active]
     * starts with is reused when the flow below reaches the same server, so the app starts with one
     * client instead of two.
     */
    @Volatile
    private var built: Triple<Server, Int, ActiveServer>? = null

    private fun activeFor(server: Server, rev: Int): ActiveServer {
        val last = built
        if (last != null && last.first == server && last.second == rev) return last.third
        return ActiveServer(server, clientFor(server)).also { built = Triple(server, rev, it) }
    }

    val active: StateFlow<ActiveServer?> = combine(store.servers, store.activeId, revision) { list, id, rev -> list.firstOrNull { it.id == id } to rev }
        .distinctUntilChanged()
        .map { (server, rev) ->
            if (server == null) {
                built = null
                null
            } else {
                activeFor(server, rev)
            }
        }
        .stateIn(scope, SharingStarted.Eagerly, store.servers.value.firstOrNull { it.id == store.activeId.value }?.let { activeFor(it, revision.value) })

    private val _connection = MutableStateFlow(Connection())
    val connection: StateFlow<Connection> = _connection.asStateFlow()
    private var statusJob: Job? = null

    init {
        signIns.onAccepted = { id -> if (id == active.value?.server?.id && _connection.value.error is ApiError.Unauthorized) refreshStatus() }
        scope.launch {
            active.map { it?.server?.let { s -> Triple(s.id, s.url, s.certPin) } to revision.value }
                .distinctUntilChanged()
                .collect { refreshStatus() }
        }
    }

    /** Retry was tapped: a token the active server refused may be sent once more. */
    fun tryAgain() {
        active.value?.server?.id?.let(signIns::tryAgain)
    }

    /**
     * The app was opened: an error from before is looked at again. Android can have started the program hours ago for a
     * background check, when there was no connection.
     */
    fun newStart() {
        signIns.newStart()
        if (_connection.value.error != null) refreshStatus()
    }

    fun clientFor(server: Server): SynapseClient = SynapseClient(
        server,
        baseHttp,
        secrets = { cachedSecrets(server.id) },
        // The saved setting, not this copy of the server: a client made before read-only was
        // switched on must not keep writing.
        isReadOnly = { store.servers.value.firstOrNull { it.id == server.id }?.readOnly ?: server.readOnly },
        awaitUnlocked = { locked.first { !it } },
        signIn = signIns.of(server.id),
    )

    /**
     * A client for background work (notifications) that reads the token straight from
     * storage and doesn't wait for the app lock: it only works while the token isn't sealed (see
     * [ServerStore.sealedNow]). Reads only; it refuses to send any change.
     */
    fun backgroundClient(server: Server): SynapseClient = SynapseClient(
        server,
        baseHttp,
        secrets = { store.secrets(server.id, wait = true) },
        isReadOnly = { true },
        signIn = signIns.of(server.id),
    )

    private fun cachedSecrets(id: String): ServerSecrets =
        secretCache[id] ?: store.secrets(id, wait = true).also { if (it.token.isNotEmpty() && !locked.value) secretCache[id] = it }

    /** The app locked: drop every decrypted token from memory. */
    fun forgetSecrets() = secretCache.clear()

    /** Reloads the active server's status: who's signed in, admin access and the Synapse version. */
    fun refreshStatus() {
        statusJob?.cancel()
        val current = active.value
        if (current == null) {
            _connection.value = Connection(loading = false)
            return
        }
        _connection.value = _connection.value.copy(loading = true)
        statusJob = scope.launch {
            // The secure storage is sometimes busy right after the phone starts: asked again by itself for a while.
            for (wait in listOf(2_000L, 10_000L, 60_000L, 0L)) {
                val error = loadStatus(current) ?: break
                if (wait == 0L || (error as? ApiError.LoginLost)?.busy != true) break
                delay(wait)
            }
        }
    }

    private suspend fun loadStatus(current: ActiveServer): ApiError? = try {
        val status = current.client.status()
        if (status.version != current.server.version) {
            store.update(current.server.id) { it.copy(version = status.version) }
        }
        _connection.value = Connection(status = status, loading = false)
        null
    } catch (e: ApiError) {
        _connection.value = _connection.value.copy(loading = false, error = e)
        e
    }

    /** A screen loaded the active server's status itself: share it, so the connection card stays current. */
    fun reportStatus(serverId: String, status: ServerStatus) {
        if (active.value?.server?.id != serverId) return
        _connection.value = Connection(status = status, loading = false)
    }

    /** A screen's request to the active server failed in a way that affects the whole connection. */
    fun reportError(serverId: String, e: ApiError) {
        if (active.value?.server?.id != serverId) return
        val connectionWide = e is ApiError.Unreachable || e is ApiError.Unauthorized || e is ApiError.LoginLost || e is ApiError.NotAdmin ||
            e is ApiError.AdminApiUnavailable || e is ApiError.PinMismatch || e is ApiError.UntrustedCertificate ||
            e is ApiError.CleartextRefused || e is ApiError.Redirect || e is ApiError.NotSynapse
        if (!connectionWide) return
        _connection.value = _connection.value.copy(loading = false, error = e)
    }

    /** Throws when the token can't be saved; nothing changed then. */
    fun add(server: Server, secrets: ServerSecrets): Server {
        val saved = if (server.id.isBlank()) server.copy(id = UUID.randomUUID().toString()) else server
        store.saveSecrets(saved.id, secrets)
        signIns.savedAnew(saved.id)
        secretCache.remove(saved.id)
        store.save(saved)
        store.setActive(saved.id)
        // Editing a server can leave its settings unchanged but its token new: rebuild the client either way.
        revision.value++
        return saved
    }

    fun switchTo(id: String) = store.setActive(id)

    /**
     * Removes a server: forgets it and its access token on this phone, then logs that token out at the server (POST
     * /_matrix/client/v3/logout) so it stops working there too. Removing doesn't need the server to answer;
     * [Removed] says whether the token was logged out. Throws when it can't be deleted here: nothing changed then,
     * and the server wasn't told.
     */
    suspend fun remove(id: String): Removed {
        val server = store.servers.value.firstOrNull { it.id == id } ?: return Removed(LogoutResult.NOTHING)
        val secrets = if (store.sealedNow(id)) null else cachedSecrets(id)
        val all = store.remove(id)
        signIns.savedAnew(id)
        secretCache.remove(id)
        if (secrets == null) return Removed(LogoutResult.FAILED, asideLeft = !all)
        val logout = try {
            SynapseClient(server, baseHttp, secrets).logout()
            LogoutResult.LOGGED_OUT
        } catch (e: ApiError.Unauthorized) {
            // Already logged out or expired: nothing left to invalidate. Without a token nobody asked.
            if (secrets.token.isEmpty() || !e.isToken) LogoutResult.FAILED else LogoutResult.LOGGED_OUT
        } catch (e: Exception) {
            LogoutResult.FAILED
        }
        return Removed(logout, asideLeft = !all)
    }

    /** Logs out a token that's no longer saved (replaced by signing in again). Best effort. */
    suspend fun logoutToken(server: Server, secrets: ServerSecrets) {
        SynapseClient(server, baseHttp, secrets).logout()
    }

    fun setReadOnly(id: String, readOnly: Boolean) = store.update(id) { it.copy(readOnly = readOnly) }

    fun secrets(id: String): ServerSecrets = store.secrets(id)
}
