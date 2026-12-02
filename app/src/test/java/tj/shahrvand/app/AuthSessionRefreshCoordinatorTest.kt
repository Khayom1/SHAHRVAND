package tj.shahrvand.app

import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthSessionRefreshCoordinatorTest {
    @Test
    fun concurrentExpiredRequestsShareOneSuccessfulRefreshAndPersistence() = runBlocking {
        val coordinator = AuthSessionRefreshCoordinator<String>()
        var refreshRequired = true
        var refreshCalls = 0
        var persistCalls = 0
        val persistedToken = CompletableDeferred<String>()
        val refreshStarted = CompletableDeferred<Unit>()
        val finishRefresh = CompletableDeferred<Unit>()

        val requests = List(3) {
            async(start = CoroutineStart.UNDISPATCHED) {
                coordinator.refreshIfNeeded(
                    shouldRefresh = { refreshRequired },
                    refresh = {
                        refreshCalls += 1
                        refreshStarted.complete(Unit)
                        finishRefresh.await()
                        "rotated-access-token"
                    },
                    persist = { token ->
                        persistCalls += 1
                        persistedToken.complete(token)
                        refreshRequired = false
                    }
                )
            }
        }

        refreshStarted.await()
        finishRefresh.complete(Unit)
        val results = requests.awaitAll()

        assertEquals(1, refreshCalls)
        assertEquals(1, persistCalls)
        assertEquals(listOf("rotated-access-token", "rotated-access-token", "rotated-access-token"), results)
        assertEquals("rotated-access-token", persistedToken.await())
        assertFalse(refreshRequired)
    }

    @Test
    fun concurrentFailedRefreshIsSharedInsteadOfRetriedByEveryWaiter() = runBlocking {
        val coordinator = AuthSessionRefreshCoordinator<String>()
        var refreshCalls = 0
        var persistCalls = 0
        val refreshStarted = CompletableDeferred<Unit>()
        val finishRefresh = CompletableDeferred<Unit>()
        val expectedFailure = IOException("temporary network failure")

        val requests = List(3) {
            async(start = CoroutineStart.UNDISPATCHED) {
                runCatching {
                    coordinator.refreshIfNeeded(
                        shouldRefresh = { true },
                        refresh = {
                            refreshCalls += 1
                            refreshStarted.complete(Unit)
                            finishRefresh.await()
                            throw expectedFailure
                        },
                        persist = { persistCalls += 1 }
                    )
                }
            }
        }

        refreshStarted.await()
        finishRefresh.complete(Unit)
        val results = requests.awaitAll()

        assertEquals(1, refreshCalls)
        assertEquals(0, persistCalls)
        assertTrue(results.all { result ->
            val failure = result.exceptionOrNull()
            failure is IOException && failure.message == expectedFailure.message
        })
    }

    @Test
    fun cancelledRefreshOwnerReleasesTheCoordinatorForALaterRetry() = runBlocking {
        val coordinator = AuthSessionRefreshCoordinator<String>()
        val refreshStarted = CompletableDeferred<Unit>()

        val owner = launch(start = CoroutineStart.UNDISPATCHED) {
            coordinator.refreshIfNeeded(
                shouldRefresh = { true },
                refresh = {
                    refreshStarted.complete(Unit)
                    awaitCancellation()
                },
                persist = {}
            )
        }

        refreshStarted.await()
        owner.cancelAndJoin()

        val retry = coordinator.refreshIfNeeded(
            shouldRefresh = { true },
            refresh = { "retry-succeeded" },
            persist = {}
        )

        assertEquals("retry-succeeded", retry)
    }

    @Test
    fun validSessionSkipsRefreshAndPersistence() = runBlocking {
        val coordinator = AuthSessionRefreshCoordinator<String>()
        var refreshCalls = 0
        var persistCalls = 0

        val result = coordinator.refreshIfNeeded(
            shouldRefresh = { false },
            refresh = {
                refreshCalls += 1
                "unexpected"
            },
            persist = { persistCalls += 1 }
        )

        assertNull(result)
        assertEquals(0, refreshCalls)
        assertEquals(0, persistCalls)
    }
}
