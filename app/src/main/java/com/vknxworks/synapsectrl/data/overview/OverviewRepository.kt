package com.vknxworks.synapsectrl.data.overview

import com.vknxworks.synapsectrl.data.api.ApiError
import com.vknxworks.synapsectrl.data.health.HealthChecker
import com.vknxworks.synapsectrl.data.server.Sessions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The Overview of one server: the last summary, whether it's loading, and the last error. */
data class OverviewState(
    val summary: Summary? = null,
    val loading: Boolean = false,
    val error: ApiError? = null,
)

/** Loads and keeps the Overview of each server, in memory only. */
class OverviewRepository(
    private val sessions: Sessions,
    private val health: HealthChecker,
    @Suppress("unused") private val scope: CoroutineScope,
) {
    private val _states = MutableStateFlow<Map<String, OverviewState>>(emptyMap())
    val states: StateFlow<Map<String, OverviewState>> = _states.asStateFlow()

    private fun update(id: String, f: (OverviewState) -> OverviewState) {
        _states.value = _states.value + (id to f(_states.value[id] ?: OverviewState()))
    }

    /**
     * Reloads the active server's Overview. Skips if it loaded less than [maxAgeMs] ago, unless forced.
     *
     * Everything but the media usage is loaded and shown first. The media usage, which can take many
     * requests, follows: a total younger than [MediaTotalsCache.MAX_AGE_MS] is used as it is (never
     * when forced); otherwise the last known total stays on screen while a new one is added up, and
     * [OverviewState.loading] stays true until that is done.
     */
    suspend fun refresh(force: Boolean, maxAgeMs: Long = 30_000) {
        val active = sessions.active.value ?: return
        val id = active.server.id
        val current = _states.value[id]
        if (!force && current?.summary != null && System.currentTimeMillis() - current.summary.loadedAt < maxAgeMs) return
        update(id) { it.copy(loading = true) }
        try {
            // The server's own numbers first: they take one round of requests. The health checks ask other addresses
            // (discovery, the federation port, the call service), and one that doesn't answer takes its whole timeout:
            // the page must not wait behind a spinner for that. The last results stay on screen until the new ones are in.
            val base = loadSummary(active.client, null, includeMedia = false)
            val key = MediaTotalsCache.keyFor(active.client)
            val reuse = if (force) null else MediaTotalsCache.fresh(key)
            val summary = base.withMedia(reuse ?: MediaTotalsCache.last(key)).copy(health = current?.summary?.health.orEmpty(), healthPending = true)
            update(id) { OverviewState(summary = summary, loading = reuse == null, error = null) }
            sessions.reportStatus(id, summary.status)
            // Only onto the summary these were loaded for: a newer refresh brings its own.
            fun onto(change: (Summary) -> Summary) = updateExisting(id) { state ->
                val shown = state.summary
                if (shown != null && shown.loadedAt == summary.loadedAt) state.copy(summary = change(shown)) else state
            }
            coroutineScope {
                launch {
                    val checks = loadHealth(active.client, health, summary.status, force)
                    onto { it.copy(health = checks, healthPending = false) }
                }
                if (reuse == null) {
                    launch {
                        val media = loadMediaTotals(active.client)
                        if (media != null) MediaTotalsCache.put(key, media)
                        onto { it.withMedia(media) }
                        // The refresh indicator goes with the numbers; a slow health check finishes quietly in its own rows.
                        updateExisting(id) { it.copy(loading = false) }
                    }
                }
            }
        } catch (e: ApiError) {
            update(id) { it.copy(loading = false, error = e) }
            sessions.reportError(id, e)
        } finally {
            // Also when the screen was left half-way (the load is cancelled): never leave "loading" on.
            updateExisting(id) { state ->
                val pending = state.summary?.healthPending == true
                if (state.loading || pending) state.copy(loading = false, summary = state.summary?.copy(healthPending = false)) else state
            }
        }
    }

    /** Like [update], but leaves a server alone that has no Overview here (any more). */
    private fun updateExisting(id: String, f: (OverviewState) -> OverviewState) {
        val current = _states.value[id] ?: return
        val next = f(current)
        if (next !== current) _states.value = _states.value + (id to next)
    }

    fun forget(id: String) {
        _states.value = _states.value - id
        MediaTotalsCache.forget(id)
    }
}
