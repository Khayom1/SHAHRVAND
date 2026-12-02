package tj.shahrvand.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ActivityRouteHashTest {
    @Test
    fun emptyRouteHasNoHash() {
        assertEquals("", ActivityRouteHash.sha256(""))
    }

    @Test
    fun sha256MatchesKnownVector() {
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            ActivityRouteHash.sha256("abc")
        )
    }

    @Test
    fun differentRoutesProduceDifferentHashes() {
        assertNotEquals(ActivityRouteHash.sha256("route-a"), ActivityRouteHash.sha256("route-b"))
    }
}
