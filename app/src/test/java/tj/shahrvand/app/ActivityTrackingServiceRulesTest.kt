package tj.shahrvand.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityTrackingServiceRulesTest {
    @Test
    fun locationTrackingRequiresExplicitStartAndFineLocationPermission() {
        assertFalse(ActivityTrackingServiceRules.shouldStart(false, true))
        assertFalse(ActivityTrackingServiceRules.shouldStart(true, false))
        assertTrue(ActivityTrackingServiceRules.shouldStart(true, true))
    }

    @Test
    fun gpsTrackingDoesNotRestartAutomaticallyAfterProcessDeath() {
        assertFalse(ActivityTrackingServiceRules.shouldRestartAfterProcessDeath())
    }
}
