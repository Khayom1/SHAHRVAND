package tj.shahrvand.app

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Serializes refresh-token rotation and re-checks expiry after acquiring the lock.
 *
 * Multiple UI effects can request an access token at the same time (for example,
 * when the selected tab changes). Only the first caller should consume the
 * rotating refresh token; the remaining callers observe the persisted new session.
 */
internal class AuthSessionRefreshCoordinator {
    private val mutex = Mutex()

    suspend fun <T : Any> refreshIfNeeded(
        shouldRefresh: () -> Boolean,
        refresh: suspend () -> T,
        persist: suspend (T) -> Unit
    ): T? {
        if (!shouldRefresh()) return null

        return mutex.withLock {
            if (!shouldRefresh()) {
                null
            } else {
                val refreshed = refresh()
                persist(refreshed)
                refreshed
            }
        }
    }
}
