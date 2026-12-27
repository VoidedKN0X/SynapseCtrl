package com.vknxworks.synapsectrl

import com.vknxworks.synapsectrl.ui.lock.GuardWindow
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import android.graphics.drawable.ColorDrawable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.toArgb
import com.vknxworks.synapsectrl.ui.theme.CtrlColors
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.vknxworks.synapsectrl.ui.lock.AppLockOverlay
import com.vknxworks.synapsectrl.ui.lock.lockCovering
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.synapsectrl.ui.components.ScreenPrivacy
import com.vknxworks.synapsectrl.ui.nav.AppRoot
import com.vknxworks.synapsectrl.ui.theme.SynapseCtrlTheme

/**
 * Whether this process has shown the app before. Opened from the recent apps after Android ended it, the app comes back
 * with its saved state: that is opening it too, turning the phone isn't.
 */
private var openedBefore = false

class MainActivity : ComponentActivity() {
    private val handledIntents = HandledIntents()

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        handledIntents.save(outState)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Debug builds only (QA on a phone with a password manager): no autofill pop-ups over the test's fields.
        // Release builds keep the normal autofill behaviour.
        if (BuildConfig.DEBUG) window.decorView.importantForAutofill = android.view.View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
        // Blank Recents card and no screenshots until the settings have been read; the switches below lift it.
        setRecentsScreenshotEnabled(false)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        // Edge to edge; the bar icons are set to match the theme below, once it is known.
        enableEdgeToEdge()
        val c = container
        if (handledIntents.shouldTake(savedInstanceState, intent)) {
            handledIntents.taken(intent)
            handleIntent(intent)
        }
        if (savedInstanceState == null) {
            container.cleanUpRemovedWidget()
        }
        if (savedInstanceState == null || !openedBefore) container.sessions.newStart()
        openedBefore = true
        setContent {
            val settings by c.settings.settings.collectAsStateWithLifecycle()
            // "Hide in screenshots": FLAG_SECURE (also blanks the Recents preview). Always on, whatever the
            // switch says, while server setup, the lock screen or a PIN screen is open.
            val secure = settings.hideScreenshots || ScreenPrivacy.forced > 0 || lockCovering(c.vault)
            // "Hide in recent apps": a blank Recents card; screenshots still work. Always with the app lock on,
            // so Recents never shows what's behind the lock.
            val blankRecents = settings.hideRecents || c.vault.enabled
            LaunchedEffect(secure, blankRecents) {
                if (secure) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                setRecentsScreenshotEnabled(!blankRecents)
            }
            // Ctrl / Signal follows the device: light status and navigation bar icons on the dark background,
            // dark icons on the light one. The window behind the app gets the theme's background too.
            val dark = isSystemInDarkTheme()
            DisposableEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                window.setBackgroundDrawable(ColorDrawable((if (dark) CtrlColors.Dark else CtrlColors.Light).background.toArgb()))
                onDispose { }
            }
            val covered = lockCovering(c.vault)
            // No overlays over the lock and PIN screens, and their content hidden from accessibility misuse.
            GuardWindow(covered, sensitive = true)
            SynapseCtrlTheme(dark) {
                Box(Modifier.fillMaxSize()) {
                    // The app stays underneath (so nothing you typed is lost), hidden from TalkBack too.
                    Box(if (covered) Modifier.fillMaxSize().clearAndSetSemantics { } else Modifier.fillMaxSize()) { AppRoot() }
                    // The app lock: lock screen, PIN screens and "Confirm changes".
                    AppLockOverlay()
                    // Not over the lock or a PIN screen.
                    if (!covered) com.vknxworks.synapsectrl.ui.components.SettingsNotice(c.settings.safe)
                    com.vknxworks.synapsectrl.ui.components.NotSavedNotice(c.settings.notSaved)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handledIntents.taken(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    /** A launcher shortcut: the main screen handles it once SynapseCtrl is unlocked. */
    private fun handleIntent(intent: Intent?) {
        val action = when (intent?.action) {
            ACTION_INVITE -> ShortcutAction.INVITE
            ACTION_USERS -> ShortcutAction.USERS
            ACTION_REPORTS -> ShortcutAction.REPORTS
            else -> null
        } ?: return
        container.pendingShortcut.value = action
    }

    companion object {
        const val ACTION_INVITE = "com.vknxworks.synapsectrl.INVITE"
        const val ACTION_USERS = "com.vknxworks.synapsectrl.USERS"
        const val ACTION_REPORTS = "com.vknxworks.synapsectrl.REPORTS"
    }
}
