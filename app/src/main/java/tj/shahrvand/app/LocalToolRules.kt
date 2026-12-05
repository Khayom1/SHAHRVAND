package tj.shahrvand.app

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.format.DateTimeParseException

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
    fun quantity(value: String): BigDecimal? {
        val text=value.trim().replace(',', '.')
        if(!text.matches(Regex("[0-9]{1,8}(\\.[0-9]{1,3})?"))) return null
        return text.toBigDecimalOrNull()?.takeIf{it.signum()>0}
    }
    fun unitPrice(price:String,size:String):BigDecimal? {
        val p=money(price) ?: return null
        val q=quantity(size) ?: return null
        return p.divide(q,4,RoundingMode.HALF_UP)
    }
    fun compareUnitPrices(a:String,aq:String,b:String,bq:String):Int? {
        val ap=money(a) ?: return null
        val asize=quantity(aq) ?: return null
        val bp=money(b) ?: return null
        val bsize=quantity(bq) ?: return null
        return ap.multiply(bsize).compareTo(bp.multiply(asize)).coerceIn(-1,1)
    }
    fun parsePlannerDate(value: String): LocalDate? = try {
        LocalDate.parse(value)
    } catch (_: DateTimeParseException) {
        null
    }

    fun matchesPlannerFilter(due: LocalDate?, done: Boolean, today: LocalDate, filter: String): Boolean =
        when (filter) {
            "today" -> due == today || (!done && due != null && due < today)
            "week" -> due != null && due <= today.plusDays(6) && (!done || due >= today)
            else -> true
        }

    fun clock(seconds: Long): String {
        val safe = seconds.coerceAtLeast(0)
        return "%02d:%02d".format(java.util.Locale.ROOT, safe / 60, safe % 60)
    }
}
