package tj.shahrvand.app

import java.math.BigDecimal
import org.junit.Assert.*
import org.junit.Test

class HealthRulesTest {
    @Test fun portionUsesPer100gReference() {
        val food = HealthEntry("test", HealthKind.FOOD, "Apple", BigDecimal("150"), BigDecimal("52"))
        assertEquals(0, BigDecimal("78").compareTo(food.kcal!!))
    }

    @Test fun cookedRecipeUsesFinishedWeightAndRejectsIncompleteEnergy() {
        val food = HealthEntry("test", HealthKind.FOOD, "Rice", BigDecimal("100"), BigDecimal("365"))
        assertEquals(BigDecimal("121.6667"), HealthRules.density(listOf(food), BigDecimal("300")))
        assertNull(HealthRules.density(listOf(food.copy(kcalPer100 = null)), BigDecimal("300")))
        assertNull(HealthRules.density(listOf(food), BigDecimal.ZERO))
    }

    @Test fun quantitiesAndAgeBoundaries() {
        assertEquals(BigDecimal("150.5"), HealthRules.amount("150,5", 1000))
        assertNull(HealthRules.amount("0", 1000))
        assertNull(HealthRules.amount("1001", 1000))
        assertNull(HealthRules.amount("1e2", 1000))
        assertFalse(HealthRules.allowsCalories(null))
        assertFalse(HealthRules.allowsCalories(17))
        assertTrue(HealthRules.allowsCalories(18))
        assertEquals(540L, HealthRules.sleepMinimum(7))
        assertEquals(480L, HealthRules.sleepMinimum(17))
        assertEquals(420L, HealthRules.sleepMinimum(18))
        assertEquals(BigDecimal("480"), HealthRules.sleepMinutes("23:00", "07:00"))
        assertNull(HealthRules.sleepMinutes("23:00", "23:00"))
    }
    @Test fun adultEnergyUsesPublishedCoefficientsAndRejectsMinors() {
        val profile = HealthProfile(30, "female", BigDecimal("165"), BigDecimal("65"))
        assertEquals(2079.55, HealthRules.estimatedEnergy(profile, PhysicalActivityLevel.INACTIVE)!!, 0.001)
        assertNull(HealthRules.estimatedEnergy(profile.copy(age = 18), PhysicalActivityLevel.INACTIVE))
        assertNull(HealthRules.estimatedEnergy(profile.copy(sex = ""), PhysicalActivityLevel.INACTIVE))
    }
}
