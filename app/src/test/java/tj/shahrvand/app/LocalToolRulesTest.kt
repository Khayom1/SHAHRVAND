package tj.shahrvand.app

import org.junit.Assert.*
import org.junit.Test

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
 @Test fun focusClockIsNonnegative() {
   assertEquals("10:00",LocalToolRules.clock(600))
   assertEquals("00:00",LocalToolRules.clock(-1))
   assertEquals("01:05",LocalToolRules.clock(65))
 }
}
