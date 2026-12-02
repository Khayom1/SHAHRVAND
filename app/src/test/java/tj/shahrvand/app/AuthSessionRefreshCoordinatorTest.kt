package tj.shahrvand.app

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class AuthSessionRefreshCoordinatorTest {
    @Test
    fun concurrentExpiredRequestsRotateAndPersistTheRefreshTokenOnlyOnce() = runBlocking {
        val coordinator = AuthSessionRefreshCoordinator()
        var refreshRequired = true
        var refreshCalls = 0
        var persistedToken: String? = null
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
                        persistedToken = token
                        refreshRequired = false
                    }
                )
            }
        }

        refreshStarted.await()
        finishRefresh.complete(Unit)
        val results = requests.awaitAll()

        assertEquals(1, refreshCalls)
        assertEquals(1, results.count { it == "rotated-access-token" })
        assertEquals("rotated-access-token", persistedToken)
        assertFalse(refreshRequired)
    }

    @Test
    fun validSessionSkipsRefreshAndPersistence() = runBlocking {
        val coordinator = AuthSessionRefreshCoordinator()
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
