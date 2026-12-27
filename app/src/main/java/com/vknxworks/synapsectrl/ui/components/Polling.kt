package com.vknxworks.synapsectrl.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.vknxworks.synapsectrl.data.api.ApiError
import kotlinx.coroutines.delay

/**
 * Runs [refresh] right away and then every [intervalMs] while the screen is visible, and stops
 * completely when the app goes to the background. After a failed refresh ([refresh] returns false)
 * the interval doubles up to [maxIntervalMs], so an unreachable server isn't hammered.
 */
@Composable
fun PollWhileVisible(key: Any?, intervalMs: Long, maxIntervalMs: Long = 60_000L, refresh: suspend () -> Boolean) {
    val owner = LocalLifecycleOwner.current
    val current by rememberUpdatedState(refresh)
    LaunchedEffect(owner, key) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            var wait = intervalMs
            while (true) {
                val ok = current()
                wait = if (ok) intervalMs else (wait * 2).coerceAtMost(maxIntervalMs)
                delay(wait)
            }
        }
    }
}

/**
 * Where [error] is shown: calls [again] once when the app comes back to the front, only when the server couldn't be
 * reached. A refused sign-in and every other answer wait for a tap on Retry.
 */
@Composable
fun AgainOnReturn(error: Throwable, again: () -> Unit) {
    if (error !is ApiError.Unreachable) return
    var left by remember { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { left = true }
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        if (left) {
            left = false
            again()
        }
    }
}
