package tj.shahrvand.app

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Shares one refresh attempt (including its failure) among concurrent callers.
 *
 * A mutex-only implementation retries immediately for every waiter when the first
 * refresh fails. With rotating refresh tokens, a response lost after server-side
 * rotation could make those retries consume the same stale token. Waiters now
 * observe the same deferred result; a later, independent call may retry.
 */
internal class AuthSessionRefreshCoordinator<T : Any> {
    private val mutex = Mutex()
    private var inFlight: CompletableDeferred<T>? = null

    suspend fun refreshIfNeeded(
        shouldRefresh: () -> Boolean,
        refresh: suspend () -> T,
        persist: suspend (T) -> Unit
    ): T? {
        if (!shouldRefresh()) return null

        val (attempt, isOwner) = mutex.withLock {
            if (!shouldRefresh()) {
                return null
            }

            val current = inFlight
            if (current != null) {
                current to false
            } else {
                CompletableDeferred<T>().also { inFlight = it } to true
            }
        }

        if (isOwner) {
            try {
                val refreshed = refresh()
                persist(refreshed)
                attempt.complete(refreshed)
            } catch (error: Throwable) {
                attempt.completeExceptionally(error)
                throw error
            } finally {
                // A cancelled caller must not strand a completed deferred in inFlight.
                withContext(NonCancellable) {
                    mutex.withLock {
                        if (inFlight === attempt) inFlight = null
                    }
                }
            }
        }

        return attempt.await()
    }
}
