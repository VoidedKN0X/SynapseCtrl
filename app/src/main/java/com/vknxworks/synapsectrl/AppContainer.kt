package com.vknxworks.synapsectrl

import android.content.Context
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.vknxworks.synapsectrl.data.api.SignIns
import com.vknxworks.synapsectrl.data.api.WriteGuard
import com.vknxworks.synapsectrl.data.lock.LockVault
import com.vknxworks.synapsectrl.data.lock.SealNow
import com.vknxworks.synapsectrl.data.notify.CheckStore
import com.vknxworks.synapsectrl.data.notify.Notifier
import com.vknxworks.synapsectrl.data.notify.NotifySettingsRepository
import com.vknxworks.synapsectrl.data.notify.NotifyWorker
import com.vknxworks.synapsectrl.data.notify.Push
import com.vknxworks.synapsectrl.data.notify.PushStatus
import com.vknxworks.synapsectrl.data.notify.RefusedNotice
import com.vknxworks.synapsectrl.ui.lock.AppLock
import com.vknxworks.synapsectrl.data.server.HostAllowlist
import com.vknxworks.synapsectrl.data.health.HealthChecker
import com.vknxworks.synapsectrl.data.overview.OverviewRepository
import com.vknxworks.synapsectrl.data.server.ServerStore
import com.vknxworks.synapsectrl.data.server.Sessions
import com.vknxworks.synapsectrl.data.settings.SettingsRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.work.WorkManager
import okhttp3.OkHttpClient
import java.io.File
import java.util.concurrent.TimeUnit

/** A launcher shortcut, waiting for the main screen (and the app lock) to handle it. */
enum class ShortcutAction { INVITE, USERS, REPORTS }

/** Manual dependency container; one per process. */
class AppContainer(val context: Context) {
    /**
     * Fire-and-forget work that outlives a screen (saving a setting, a refresh after a change, a push
     * from ntfy). A failure there (storage, network, a server answering oddly) must never crash SynapseCtrl,
     * least of all while it's being closed, so it ends that job only. Nothing is logged.
     */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default + CoroutineExceptionHandler { _, _ -> })

    val settings = SettingsRepository(context, appScope)

    /** Background checks and what they notify about. */
    val notifySettings = NotifySettingsRepository(context, settings.safe, appScope)

    /** The app lock's PIN, fingerprint key and the key that seals the saved access tokens while locked. */
    val vault = LockVault(context, "synapsectrl")

    /** The app lock is locked: the access tokens are sealed and requests wait. Locked from the start when the lock is on. */
    val locked = MutableStateFlow(vault.enabled)

    /** [sealing] for whoever writes a token, also while the lock is being turned off. */
    private val sealNow = SealNow(::sealing)

    val serverStore = ServerStore(context, vault).apply {
        // Background checks sign in while SynapseCtrl is locked, so with them on the access tokens stay
        // encrypted with the Keystore only (as without the app lock).
        sealPolicy = { sealNow() }
    }

    /** Passwords are sealed with the app lock: the lock is on and background checks are off. */
    fun sealing(): Boolean = vault.enabled && !notifySettings.pollingNow()

    /** The saved servers (and the one being set up) are the only hosts SynapseCtrl may connect to. */
    val allowlist = HostAllowlist(serverStore)

    /**
     * Shared HTTP client. Each server gets a copy with its own certificate pin (see httpFor), so a
     * pinned certificate is only ever accepted for the server it belongs to. Redirects are not
     * followed: Synapse's API never needs them, and following one could send the access token to
     * another host. No cookies are kept and nothing is cached on disk.
     */
    val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .addInterceptor(allowlist.interceptor)
        .addInterceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("User-Agent", "SynapseCtrl/${BuildConfig.VERSION_NAME} (Android)")
                    .build(),
            )
        }
        .build()

    /** Which saved sign-ins were refused: those aren't sent again by themselves. */
    private val refusals by lazy { context.getSharedPreferences(SignIns.PREFS, Context.MODE_PRIVATE) }
    val refusedNotice = RefusedNotice(
        refused = { refusals.getStringSet(SignIns.KEY, null).orEmpty() },
        told = { refusals.getStringSet(RefusedNotice.KEY, null).orEmpty() },
        keep = { refusals.edit().putStringSet(RefusedNotice.KEY, it).apply() },
        cancel = { Notifier.cancel(context, RefusedNotice.key(it)) },
    )
    private val signIns = SignIns(
        load = { refusals.getStringSet(SignIns.KEY, null).orEmpty() },
        save = {
            refusals.edit().putStringSet(SignIns.KEY, it).apply()
            refusedNotice.changed(it)
        },
    )
    val sessions = Sessions(serverStore, http, appScope, locked, signIns)

    /** Health checks against the public discovery endpoints; their own HTTP client, never with the token. */
    val health = HealthChecker(File(context.noBackupFilesDir, "health"))
    val overview = OverviewRepository(sessions, health, appScope)

    /** Set by MainActivity when a launcher shortcut opened SynapseCtrl; the main screen handles it after unlocking. */
    val pendingShortcut = MutableStateFlow<ShortcutAction?>(null)

    /** Turns the app lock on with [pin]: every saved password is sealed with it from now on. */
    suspend fun enableLock(pin: String) {
        // Unlocked first, so the lock screen doesn't flash up while the PIN is being saved.
        AppLock.markUnlocked()
        withContext(Dispatchers.Default) {
            vault.setUp(pin)
            // The PIN counts from here on; what fails now is done at the next unlock.
            runCatching { serverStore.applySealing() }
        }
        locked.value = false
    }

    /**
     * The PIN chosen after resetting a lock whose key was lost. It takes the place of the old one in one step. Servers and
     * settings stay; access tokens sealed with the lost lock can't be opened any more, and SynapseCtrl asks to sign in again.
     */
    suspend fun resetLostLock(pin: String) {
        withContext(Dispatchers.Default) { vault.setUp(pin) }
        // Locked while the PIN was being saved: the new PIN counts, and it is asked for now.
        if (vault.isOpen) onUnlocked() else AppLock.lock()
    }

    /** Turns the app lock off (after the PIN was confirmed): access tokens go back to Keystore-only encryption. */
    suspend fun disableLock() {
        withContext(Dispatchers.Default) {
            sealNow.turnOff(
                vault,
                // Still on: sealed again at once. What can't be saved now either is sealed at the next unlock.
                sealAgain = { withContext(NonCancellable) { runCatching { serverStore.applySealing() } } },
            ) { serverStore.applySealing() }
        }
        locked.value = false
        // The lock is off already, and without it this switch does nothing.
        runCatching { settings.update(quiet = true) { it.copy(lockChanges = false) } }
    }

    /** "Forgot PIN?": the sealed access tokens can't be read any more, so remove every server and start over. */
    suspend fun forgetEverything() {
        withContext(Dispatchers.IO) {
            serverStore.removeAll()
            CheckStore.forgetAll(context)
        }
        Notifier.cancelAll(context)
        sessions.forgetSecrets()
        vault.disable()
        AppLock.markUnlocked()
        locked.value = false
        // The lock is off already, and without it this switch does nothing.
        runCatching { settings.update(quiet = true) { it.copy(lockChanges = false) } }
    }

    /** Locked: wipe the key and every decrypted password from memory; requests wait until unlocked. */
    fun onLocked() {
        vault.close()
        if (vault.enabled) {
            locked.value = true
            sessions.forgetSecrets()
        }
    }

    fun onUnlocked() {
        AppLock.markUnlocked()
        locked.value = false
        // Seal any password left unsealed (SynapseCtrl stopped between setting up the lock and sealing them),
        // and match background checks turned on or off since.
        if (vault.enabled) appScope.launch { runCatching { serverStore.applySealing() } }
    }

    /**
     * The home screen widget was removed. An install that had it placed may still have its refresh job
     * waiting and its saved numbers: cancel the job and delete the file. Runs off the main thread and is
     * harmless when there is nothing to clean up.
     */
    fun cleanUpRemovedWidget() {
        appScope.launch(Dispatchers.IO) {
            runCatching { WorkManager.getInstance(context).cancelUniqueWork("synapsectrl-widget") }
            runCatching { File(context.noBackupFilesDir, "widget.json").delete() }
        }
    }

    /** A server was removed: its notifications and check state go too. */
    fun forgetServer(id: String) {
        overview.forget(id)
        CheckStore.forget(context, id)
        Notifier.cancelServer(context, id)
    }

    init {
        AppLock.onLocked = { onLocked() }
        // Without the lock's seal nothing else moves the tokens to a new Keystore key, while the old one still works.
        if (!vault.enabled) appScope.launch(Dispatchers.IO) { runCatching { serverStore.applySealing() } }
        // Background checks follow their settings; turning them on or off unseals or seals the
        // access tokens again (only possible while unlocked, where the settings are).
        appScope.launch {
            // While they can't be read this waits: the planned checks and the push address stay, and do nothing meanwhile.
            val first = notifySettings.saved.first()
            NotifyWorker.schedule(context, first)
            // Push through ntfy: register again at every start (same address), register when turned on, drop
            // it when turned off. It follows its own switch only, so pausing background checks keeps the address.
            Push.start(context, first.push)
            launch {
                var was = first.push
                notifySettings.saved.map { it.push }.collect { on ->
                    if (on == was) return@collect
                    was = on
                    when {
                        on -> Push.register(context)
                        Push.status.value !is PushStatus.Off -> Push.unregister(context)
                    }
                }
            }
            var planned = first.polling to first.intervalMinutes
            notifySettings.saved.collect { s ->
                if (s.polling to s.intervalMinutes == planned) return@collect
                planned = s.polling to s.intervalMinutes
                val polling = s.polling
                NotifyWorker.schedule(context, s)
                // What fails now is done at the next unlock.
                if (vault.isOpen) withContext(Dispatchers.Default) { runCatching { serverStore.applySealing { sealNow { vault.enabled && !polling } } } }
            }
        }
        // "Confirm changes": every request that could change something asks for the fingerprint or PIN first.
        WriteGuard.check = { AppLock.confirmChange(vault.enabled && settings.settings.value.lockChanges) }
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                AppLock.onForeground(vault.enabled, settings.settings.value.lockTimeout.millis)
            }

            override fun onStop(owner: LifecycleOwner) {
                AppLock.onBackground(vault.enabled, settings.settings.value.lockTimeout.millis)
            }
        })
    }
}

val Context.container: AppContainer
    get() = (applicationContext as SynapseCtrlApp).container
