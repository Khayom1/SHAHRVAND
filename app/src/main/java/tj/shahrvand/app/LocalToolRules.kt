package tj.shahrvand.app

import java.math.BigDecimal
import java.math.RoundingMode

internal object LocalToolRules {
    fun money(value: String): BigDecimal? {
        val text = value.trim().replace(',', '.')
        if (!text.matches(Regex("[0-9]{1,8}(\\.[0-9]{1,2})?"))) return null
        return text.toBigDecimalOrNull()?.setScale(2, RoundingMode.UNNECESSARY)
    }
    fun total(values: List<String>): BigDecimal =
        values.mapNotNull(::money).fold(BigDecimal.ZERO.setScale(2), BigDecimal::add)
    fun remaining(budget: String, values: List<String>): BigDecimal? =
        money(budget)?.subtract(total(values))
    fun clock(seconds: Long): String {
        val safe = seconds.coerceAtLeast(0)
        return "%02d:%02d".format(java.util.Locale.ROOT, safe / 60, safe % 60)
    }
}
