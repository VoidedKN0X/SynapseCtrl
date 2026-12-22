package com.vknxworks.synapsectrl.ui.components

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.PersistableBundle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/**
 * Screens that always get FLAG_SECURE, whatever the "Hide content" setting says: server setup,
 * where the password is typed. A count rather than a flag, so two such screens overlapping during
 * a transition can't clear it early.
 */
object ScreenPrivacy {
    var forced by mutableIntStateOf(0)
        private set

    internal fun acquire() { forced++ }
    internal fun release() { forced = (forced - 1).coerceAtLeast(0) }
}

/** Keeps FLAG_SECURE on for as long as the calling screen is shown. */
@Composable
fun SecureScreen() {
    DisposableEffect(Unit) {
        ScreenPrivacy.acquire()
        onDispose { ScreenPrivacy.release() }
    }
}

/**
 * Copies [text] marked as sensitive, so Android hides it from the clipboard preview and keyboards
 * don't keep it in their clipboard history.
 */
fun copySensitive(context: Context, label: String, text: String) {
    val clip = ClipData.newPlainText(label, text).apply {
        description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) }
    }
    context.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(clip)
}

/** How long a copied password stays on the clipboard. */
const val SECRET_CLIP_MS = 60_000L

private val secretClipHandler = android.os.Handler(android.os.Looper.getMainLooper())
private var secretClipClear: Runnable? = null

/**
 * Copies a password: marked as sensitive like [copySensitive], and taken off the clipboard again after
 * [SECRET_CLIP_MS] unless something else was copied since. When SynapseCtrl isn't on screen then, Android doesn't
 * let it look at the clipboard; it is cleared all the same (the password is the likeliest thing on it). The timer
 * doesn't survive the app being ended.
 */
fun copySecret(context: Context, label: String, text: String) {
    copySensitive(context, label, text)
    val cm = context.applicationContext.getSystemService(ClipboardManager::class.java) ?: return
    secretClipClear?.let(secretClipHandler::removeCallbacks)
    val task = Runnable {
        secretClipClear = null
        runCatching {
            val desc = cm.primaryClipDescription
            if (desc == null || desc.label == label) cm.clearPrimaryClip()
        }
    }
    secretClipClear = task
    secretClipHandler.postDelayed(task, SECRET_CLIP_MS)
}
