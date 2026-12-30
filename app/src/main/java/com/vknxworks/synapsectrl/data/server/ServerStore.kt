package com.vknxworks.synapsectrl.data.server

import android.content.Context
import android.content.SharedPreferences
import com.vknxworks.synapsectrl.data.lock.LockVault
import com.vknxworks.synapsectrl.data.lock.TwicePrefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.IOException

/** The [ServerStore] on the phone. */
fun ServerStore(context: Context, vault: LockVault) = ServerStore(
    TwicePrefs.of(context, "servers"),
    KeystoreCrypto,
    object : Sealer {
        override val isOn get() = vault.enabled
        override val isOpen get() = vault.isOpen
        override fun isSealed(plain: String) = LockVault.isSealed(plain)
        override fun seal(plain: String) = vault.seal(plain)
        override fun open(sealed: String) = vault.open(sealed)
    },
    { vault.enabled },
)

/**
 * Saved servers and the active one. Server settings are plain JSON; access tokens are encrypted with an
 * AES-GCM key that lives in the Android Keystore and never leaves it ([KeystoreCrypto]). With the app lock on, every token is also sealed with the lock's vault key, so
 * it can't be read while SynapseCtrl is locked. On the phone all of it is kept twice ([TwicePrefs]). Nothing here is backed up or moved to another phone (see
 * data_extraction_rules).
 */
class ServerStore(
    private val sp: SharedPreferences,
    box: SecretBox,
    private val lock: Sealer,
    /**
     * Whether tokens are sealed with the app lock (AppContainer sets it): with the lock on, unless
     * background checks are on, because those have to sign in while SynapseCtrl is locked.
     * Asked only under this store's own lock, see [com.vknxworks.synapsectrl.data.lock.SealNow].
     */
    var sealPolicy: () -> Boolean,
) {
    private val texts = SavedTexts(box, lock)
    private val twice = sp as? TwicePrefs

    // Before the list below is read: that sets it.
    private var damagedList = false
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val listSerializer = ListSerializer(Server.serializer())

    private val _servers = MutableStateFlow(load())
    val servers: StateFlow<List<Server>> = _servers.asStateFlow()

    private val _activeId = MutableStateFlow(savedActive())
    val activeId: StateFlow<String?> = _activeId.asStateFlow()

    /** There is a saved list of servers, but it can't be read. It is put aside, never written over. */
    val damaged: Boolean get() = damagedList

    private fun savedActive() = sp.getString(KEY_ACTIVE, null)?.takeIf { id -> _servers.value.any { it.id == id } } ?: _servers.value.firstOrNull()?.id

    /** Neither of the two files could be read. [readAgain] may help. */
    val unread: Boolean get() = twice?.unreadable == true

    /** Looks at both files again. True when the servers are back. */
    @Synchronized
    fun readAgain(): Boolean {
        if (!unread || twice?.reload() != true) return false
        damagedList = false
        _servers.value = load()
        _activeId.value = savedActive()
        return true
    }

    /** Before the first server after [unread] is saved: the old files are put aside, or nothing is saved. */
    private fun makeRoom() {
        if (!unread || readAgain()) return
        if (twice?.startNew() != true) throw IOException("the old list can't be put aside")
        damagedList = false
    }

    private fun load(): List<Server> = if (unread) {
        damagedList = true
        emptyList()
    } else try {
        sp.getString(KEY_SERVERS, null)?.let { json.decodeFromString(listSerializer, it) } ?: emptyList()
    } catch (_: Exception) {
        damagedList = true
        emptyList()
    }

    /** The first new list after one that couldn't be read: the old text stays, under another name. */
    private fun SharedPreferences.Editor.keepDamaged() = apply {
        if (damagedList) sp.getString(KEY_SERVERS, null)?.let { putString(KEY_SERVERS + "_unreadable_" + System.currentTimeMillis(), it) }
        damagedList = false
    }

    @Synchronized
    fun save(server: Server) {
        makeRoom()
        val old = _servers.value
        val list = if (old.any { it.id == server.id }) old.map { if (it.id == server.id) server else it } else old + server
        sp.edit().keepDamaged().putString(KEY_SERVERS, json.encodeToString(listSerializer, list)).apply()
        _servers.value = list
    }

    @Synchronized
    fun update(id: String, transform: (Server) -> Server) {
        val current = _servers.value.firstOrNull { it.id == id } ?: return
        save(transform(current))
    }

    /**
     * Throws when that can't be saved; the server and its login are still there then. With the last one everything that was
     * set aside goes too, because its login may be in there. False when some of that is left.
     */
    @Synchronized
    fun remove(id: String): Boolean {
        val list = _servers.value.filterNot { it.id == id }
        val before = sp.all.filterKeys { it == KEY_SERVERS || it == secretKey(id) }
        val edit = sp.edit()
            .putString(KEY_SERVERS, json.encodeToString(listSerializer, list))
            .remove(secretKey(id))
        if (!edit.commit()) {
            // Preferences keep a save that failed in memory, and the next one that works would write it after all.
            val back = sp.edit()
            for ((k, v) in before) when (v) {
                is String -> back.putString(k, v)
                is Long -> back.putLong(k, v)
            }
            back.apply()
            throw IOException("not saved")
        }
        _servers.value = list
        if (_activeId.value == id) setActive(list.firstOrNull()?.id)
        return list.isNotEmpty() || dropAsides()
    }

    /** Also the logins of a list that couldn't be read: they stayed under their own names. */
    private fun dropAsides(): Boolean {
        val old = sp.all.keys.filter { it.startsWith(KEY_SERVERS + "_unreadable_") || it.startsWith("secret_") }
        val edit = sp.edit()
        old.forEach { edit.remove(it) }
        val gone = old.isEmpty() || edit.commit()
        return (twice == null || twice.dropAsides()) && gone
    }

    fun setActive(id: String?) {
        sp.edit().putString(KEY_ACTIVE, id).apply()
        _activeId.value = id
    }

    /** The token is empty while it's sealed and SynapseCtrl is locked. [wait]: when it can't be opened, once more a moment later; off the main thread. */
    fun secrets(id: String, wait: Boolean = false): ServerSecrets = when (val read = texts.read(sp.getString(secretKey(id), null), wait)) {
        is Secret.Text -> ServerSecrets(token = read.value)
        Secret.Locked -> ServerSecrets()
        is Secret.Unreadable -> ServerSecrets(unreadable = true, busy = read.busy)
    }

    /** Throws when the token can't be saved (the secure storage failed, or SynapseCtrl is locked); what was saved before stays then. */
    @Synchronized
    fun saveSecrets(id: String, s: ServerSecrets) {
        makeRoom()
        check(sp.edit().putString(secretKey(id), texts.write(s.token, sealPolicy())).commit()) { "not saved" }
    }

    /** The server's token is sealed and SynapseCtrl is locked, so nothing can sign in to it right now. */
    fun sealedNow(id: String): Boolean = !lock.isOpen && texts.read(sp.getString(secretKey(id), null)) == Secret.Locked

    /**
     * Seals or unseals every saved token to match [sealed], asked once it is this one's turn (the app lock was turned on or off), with a new Keystore key
     * for those that have one from an earlier version. All or nothing: throws when one can't be written the other way
     * now. A token that can't be opened any more stays as it is.
     */
    @Synchronized
    fun applySealing(sealed: () -> Boolean = sealPolicy) {
        val seal = sealed()
        val edit = sp.edit()
        var changed = false
        for ((key, value) in sp.all) {
            if (!key.startsWith("secret_") || value !is String) continue
            val now = texts.again(value, seal)
            if (now != value) { edit.putString(key, now); changed = true }
        }
        if (changed) check(edit.commit()) { "not saved" }
    }

    /** Deletes every saved server and token ("Forgot PIN?"). Throws when something is left. */
    @Synchronized
    fun removeAll() {
        check(if (twice != null) twice.forget() else sp.edit().clear().commit()) { "not everything could be deleted" }
        damagedList = false
        _servers.value = emptyList()
        _activeId.value = null
    }

    private fun secretKey(id: String) = "secret_${id}_token"

    private companion object {
        const val KEY_SERVERS = "servers"
        const val KEY_ACTIVE = "active"
    }
}
