package tj.shahrvand.app

import android.content.Context
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.LocalTime
import java.time.Duration
import java.util.Locale
import java.util.UUID
import java.util.zip.GZIPInputStream
import org.json.JSONArray
import org.json.JSONObject

internal data class FoodReference(
    val id: String,
    val name: String,
    val kcalPer100: BigDecimal?,
    val tajik: String = "",
    val russian: String = ""
) {
    fun title(language: String): String = lt(language, tajik.ifBlank { name }, russian.ifBlank { name }, name)
    fun matches(query: String): Boolean = listOf(name, tajik, russian).any {
        it.lowercase(Locale.ROOT).replace('ё', 'е').contains(query)
    }
}

internal enum class HealthKind { WATER, WALK, WORKOUT, FOOD, SLEEP }

internal data class HealthEntry(
    val id: String = UUID.randomUUID().toString(),
    val kind: HealthKind,
    val label: String,
    val amount: BigDecimal,
    val kcalPer100: BigDecimal? = null,
    val source: String = ""
) {
    val kcal: BigDecimal? get() = kcalPer100?.multiply(amount)?.movePointLeft(2)
}

internal data class HealthProfile(
    val age: Int? = null,
    val sex: String = "",
    val height: BigDecimal? = null,
    val weight: BigDecimal? = null
)

internal enum class PhysicalActivityLevel { INACTIVE, LOW_ACTIVE, ACTIVE, VERY_ACTIVE }

internal object HealthRules {
    fun amount(raw: String, maximum: Int): BigDecimal? =
        raw.trim().replace(',', '.').takeIf { it.matches(Regex("[0-9]{1,5}([.][0-9]{1,2})?")) }
            ?.toBigDecimalOrNull()?.takeIf { it.signum() > 0 && it <= maximum.toBigDecimal() }

    fun allowsCalories(age: Int?) = age != null && age >= 18

    fun density(foods: List<HealthEntry>, cookedWeight: BigDecimal): BigDecimal? {
        if (foods.isEmpty() || cookedWeight.signum() <= 0 || foods.any { it.kcal == null }) return null
        val energy = foods.sumOf { requireNotNull(it.kcal) }
        return energy.movePointRight(2).divide(cookedWeight, 4, RoundingMode.HALF_UP)
    }

    // NASEM 2023 DRI Table S-3, nonpregnant and nonlactating adults aged 19+.
    fun estimatedEnergy(profile: HealthProfile, level: PhysicalActivityLevel): Double? {
        val age = profile.age?.takeIf { it in 19..120 } ?: return null
        val height = profile.height?.toDouble()?.takeIf { it in 100.0..250.0 } ?: return null
        val weight = profile.weight?.toDouble()?.takeIf { it in 30.0..350.0 } ?: return null
        return when (profile.sex) {
            "male" -> when (level) {
                PhysicalActivityLevel.INACTIVE -> 753.07 - 10.83 * age + 6.50 * height + 14.10 * weight
                PhysicalActivityLevel.LOW_ACTIVE -> 581.47 - 10.83 * age + 8.30 * height + 14.94 * weight
                PhysicalActivityLevel.ACTIVE -> 1004.82 - 10.83 * age + 6.52 * height + 15.91 * weight
                PhysicalActivityLevel.VERY_ACTIVE -> -517.88 - 10.83 * age + 15.61 * height + 19.11 * weight
            }
            "female" -> when (level) {
                PhysicalActivityLevel.INACTIVE -> 584.90 - 7.01 * age + 5.72 * height + 11.71 * weight
                PhysicalActivityLevel.LOW_ACTIVE -> 575.77 - 7.01 * age + 6.60 * height + 12.14 * weight
                PhysicalActivityLevel.ACTIVE -> 710.25 - 7.01 * age + 6.54 * height + 12.34 * weight
                PhysicalActivityLevel.VERY_ACTIVE -> 511.83 - 7.01 * age + 9.07 * height + 12.56 * weight
            }
            else -> null
        }?.takeIf { it > 0 }
    }

    fun sleepMinutes(bedtime: String, wakeTime: String): BigDecimal? {
        val start = runCatching { LocalTime.parse(bedtime) }.getOrNull() ?: return null
        val end = runCatching { LocalTime.parse(wakeTime) }.getOrNull() ?: return null
        val minutes = Duration.between(start, end).toMinutes()
        return if (minutes == 0L) null else Math.floorMod(minutes, 1440L).toBigDecimal()
    }

    fun sleepMinimum(age: Int): Long = when (age) {
        in 7..12 -> 540
        in 13..17 -> 480
        else -> 420
    }
}

internal fun BigDecimal.healthText() = setScale(1, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()

internal class HealthJournal(context: Context, userId: String?) {
    private val prefs = context.getSharedPreferences(
        "shahrvand_health_" + (userId?.takeIf(String::isNotBlank) ?: "guest"), Context.MODE_PRIVATE
    )

    fun profile(): HealthProfile = HealthProfile(
        prefs.getInt("age", 0).takeIf { it in 7..120 },
        prefs.getString("sex", "").orEmpty(),
        prefs.getString("height", null)?.toBigDecimalOrNull(),
        prefs.getString("weight", null)?.toBigDecimalOrNull()
    )

    fun saveProfile(value: HealthProfile, recordedOn: LocalDate) {
        val previous = profile().weight
        val change = prefs.edit().putInt("age", value.age ?: 0).putString("sex", value.sex)
            .putString("height", value.height?.toPlainString()).putString("weight", value.weight?.toPlainString())
        if (value.weight != null && (previous == null || value.weight.compareTo(previous) != 0 ||
                prefs.contains("weight:$recordedOn"))) {
            change.putString("weight:$recordedOn", value.weight.toPlainString())
        }
        if (value.weight == null) change.remove("weight:$recordedOn")
        change.apply()
    }

    fun recentWeights(): List<Pair<String, BigDecimal>> = prefs.all.entries.asSequence()
        .filter { it.key.startsWith("weight:") }
        .sortedByDescending { it.key }
        .mapNotNull { row -> (row.value as? String)?.toBigDecimalOrNull()?.let { row.key.removePrefix("weight:") to it } }
        .take(7).toList()

    fun entries(date: LocalDate): List<HealthEntry> = array(date.toString()).mapNotNull { row ->
        val kind = HealthKind.entries.firstOrNull { it.name == row.optString("kind") } ?: return@mapNotNull null
        val amount = row.optString("amount").toBigDecimalOrNull() ?: return@mapNotNull null
        HealthEntry(row.optString("id"), kind, row.optString("label"), amount,
            row.optString("kcal").toBigDecimalOrNull(), row.optString("source"))
    }

    fun save(date: LocalDate, entries: List<HealthEntry>) {
        val data = JSONArray()
        entries.forEach { entry ->
            data.put(JSONObject().put("id", entry.id).put("kind", entry.kind.name).put("label", entry.label)
                .put("amount", entry.amount.toPlainString()).put("kcal", entry.kcalPer100?.toPlainString())
                .put("source", entry.source))
        }
        prefs.edit().putString(date.toString(), data.toString()).apply()
    }

    fun recipes(): List<FoodReference> = array("recipes").map { row ->
        FoodReference(row.optString("id"), row.optString("name"), row.optString("kcal").toBigDecimalOrNull())
    }

    fun saveRecipe(food: FoodReference) {
        val data = JSONArray()
        (recipes() + food).forEach {
            data.put(JSONObject().put("id", it.id).put("name", it.name).put("kcal", it.kcalPer100?.toPlainString()))
        }
        prefs.edit().putString("recipes", data.toString()).apply()
    }

    fun clear() { prefs.edit().clear().apply() }

    private fun array(key: String): List<JSONObject> {
        val data = runCatching { JSONArray(prefs.getString(key, "[]")) }.getOrDefault(JSONArray())
        return (0 until data.length()).mapNotNull(data::optJSONObject)
    }
}

internal fun readFoodReferences(context: Context): List<FoodReference> =
    GZIPInputStream(context.assets.open("foods-sr.tsv.gz")).bufferedReader().useLines { lines ->
        lines.mapNotNull { row ->
            val parts = row.split('\t')
            if (parts.size != 5) null else FoodReference(parts[0], parts[2], parts[1].toBigDecimalOrNull(), parts[3], parts[4])
        }.toList()
    }
