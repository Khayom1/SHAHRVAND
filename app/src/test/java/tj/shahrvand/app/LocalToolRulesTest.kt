package tj.shahrvand.app

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class LocalToolRulesTest {
 @Test fun acceptsSomoniAndDiram() {
   assertEquals("12.30",LocalToolRules.money("12,3")?.toPlainString())
   assertEquals("0.00",LocalToolRules.money("0")?.toPlainString())
   assertNull(LocalToolRules.money("-1"))
   assertNull(LocalToolRules.money("2.345"))
   assertNull(LocalToolRules.money("NaN"))
   assertNull(LocalToolRules.money("100000000"))
 }
 @Test fun totalsAndBudgetUseExactDecimalArithmetic() {
   assertEquals("0.30",LocalToolRules.total(listOf("0.10","0.20","")).toPlainString())
   assertEquals("-2.50",LocalToolRules.remaining("10",listOf("12.50"))?.toPlainString())
   assertNull(LocalToolRules.remaining("",listOf("1")))
 }
 @Test fun unitPriceHandlesSmallQuantitiesAndExactComparison() {
   assertEquals("20.0000",LocalToolRules.unitPrice("10","0.5")?.toPlainString())
   assertNull(LocalToolRules.unitPrice("10","0"))
   assertNull(LocalToolRules.quantity("-1"))
   assertEquals(-1,LocalToolRules.compareUnitPrices("10","0.75","15","1"))
   assertEquals(0,LocalToolRules.compareUnitPrices("6","0.3","20","1"))
 }
 @Test fun focusClockIsNonnegative() {
   assertEquals("10:00",LocalToolRules.clock(600))
   assertEquals("00:00",LocalToolRules.clock(-1))
   assertEquals("01:05",LocalToolRules.clock(65))
 }
 @Test fun plannerFiltersIncludeOverdueOpenTasksAndIncludeSevenDays() {
   val today = LocalDate.of(2026, 12, 6)
   assertTrue(LocalToolRules.matchesPlannerFilter(today.minusDays(1), false, today, "today"))
   assertFalse(LocalToolRules.matchesPlannerFilter(today.minusDays(1), true, today, "today"))
   assertTrue(LocalToolRules.matchesPlannerFilter(today.plusDays(6), false, today, "week"))
   assertFalse(LocalToolRules.matchesPlannerFilter(today.plusDays(7), false, today, "week"))
   assertTrue(LocalToolRules.matchesPlannerFilter(null, false, today, "all"))
   assertFalse(LocalToolRules.matchesPlannerFilter(null, false, today, "today"))
   assertNull(LocalToolRules.parsePlannerDate("2026-02-30"))
 }
}
