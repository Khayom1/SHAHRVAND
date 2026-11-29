package tj.shahrvand.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.LocalDate
import java.time.ZoneId

data class MealLogRecord(
    val id: String,
    val itemName: String,
    val portionGrams: Double,
    val nutrients: NutritionTotals,
    val sourceSnapshot: String,
    val loggedAt: String
)

data class WaterLogRecord(
    val id: String,
    val volumeMl: Int,
    val loggedAt: String
)

object NutritionRepository {
    private const val ZONE_ID = "Asia/Dushanbe"
    private val baseUrl get() = BuildConfig.SUPABASE_URL.trimEnd('/')
    private val publicKey get() = BuildConfig.SUPABASE_PUBLISHABLE_KEY

    suspend fun searchFoods(query: String, accessToken: String): List<FoodCatalogItem> =
        withContext(Dispatchers.IO) {
            requireValidSession(accessToken)
            val term = query.trim().take(60)
            val normalized = term.lowercase()
                .replace('ӣ', 'и')
                .replace('ҷ', 'ч')
                .replace('ҳ', 'х')
            val category = when (normalized) {
                "гушт", "гӯшт", "мясо", "meat", "fish", "protein", "гӯшту моҳӣ" -> "meat_fish_eggs"
                "мева", "меваги", "меваҳо", "фрукты", "fruit", "fruits" -> "fruits"
                "сабзавот", "сабзавотҳо", "овощи", "vegetable", "vegetables" -> "vegetables"
                "равған", "равган", "масло", "oil", "oils" -> "oils"
                "биринҷ", "биринч", "рис", "rice", "ғалладона", "крупа", "grains" -> "grains"
                "шир", "молоко", "молочные", "dairy" -> "dairy"
                "лӯбиё", "лӯбиёгиҳо", "бобовые", "legumes" -> "legumes_nuts"
                else -> null
            }
            val filter = when {
                term.isBlank() -> ""
                category != null -> "&category=eq.$category"
                else -> {
                    val encoded = URLEncoder.encode("*$term*", Charsets.UTF_8.name())
                    "&or=(name_tg.ilike.$encoded,name_ru.ilike.$encoded,name_en.ilike.$encoded)"
                }
            }
            val rows = JSONArray(
                request(
                    "/rest/v1/shahrvand_food_catalog?select=id,name_tg,name_ru,name_en,category,preparation_state,energy_kcal_per_100g,protein_g_per_100g,carbohydrate_g_per_100g,fat_g_per_100g,fiber_g_per_100g,sodium_mg_per_100g,data_source,source_reference,verified_at,is_locally_verified&is_active=eq.true$filter&order=name_tg.asc&limit=100",
                    "GET",
                    accessToken
                )
            )
            val localFoods = buildList {
                for (i in 0 until rows.length()) {
                    val row = rows.optJSONObject(i) ?: continue
                    val food = row.toFoodCatalogItem()
                    if (food.isUsableForCalculation()) add(food)
                }
            }
            if (term.length < 2) return@withContext localFoods
            val externalFoods = runCatching { searchOpenFoodFacts(term) }.getOrDefault(emptyList())
            (localFoods + externalFoods).distinctBy { it.id }.take(80)
        }

    /**
     * Open Food Facts broadens discovery beyond the small curated local catalogue.
     * Only products with a complete per-100 g nutrition panel are accepted.
     */
    private fun searchOpenFoodFacts(term: String): List<FoodCatalogItem> {
        val url = URL("https://world.openfoodfacts.org/cgi/search.pl?search_terms=" +
            URLEncoder.encode(term, Charsets.UTF_8.name()) +
            "&search_simple=1&action=process&json=1&page_size=30&fields=code,product_name,product_name_en,product_name_ru,brands,nutriments,categories")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 10_000
            setRequestProperty("User-Agent", "SHAHRVAND/1.0 (https://github.com/Khayom1/SHAHRVAND)")
            setRequestProperty("Accept", "application/json")
        }
        try {
            if (connection.responseCode !in 200..299) return emptyList()
            val payload = JSONObject(connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() })
            val products = payload.optJSONArray("products") ?: return emptyList()
            return buildList {
                for (i in 0 until products.length()) {
                    val product = products.optJSONObject(i) ?: continue
                    val code = product.optString("code").trim()
                    val name = product.optString("product_name").trim()
                    val nutrients = product.optJSONObject("nutriments") ?: continue
                    val kcal = nutrients.optDouble("energy-kcal_100g", Double.NaN)
                        .takeIf { it.isFinite() } ?: run {
                            val kj = nutrients.optDouble("energy_100g", Double.NaN)
                            if (kj.isFinite()) kj / 4.184 else Double.NaN
                        }
                    val protein = nutrients.optDouble("proteins_100g", Double.NaN)
                    val carbs = nutrients.optDouble("carbohydrates_100g", Double.NaN)
                    val fat = nutrients.optDouble("fat_100g", Double.NaN)
                    if (code.isBlank() || name.isBlank() ||
                        listOf(kcal, protein, carbs, fat).any { !it.isFinite() || it < 0.0 } ||
                        kcal > 1000 || protein > 100 || carbs > 100 || fat > 100
                    ) continue
                    val brand = product.optString("brands").trim()
                    val categories = product.optString("categories").lowercase()
                    val category = when {
                        "beverage" in categories || "drink" in categories -> "beverage"
                        "dairy" in categories || "cheese" in categories -> "dairy"
                        "meat" in categories || "fish" in categories -> "protein"
                        "snack" in categories || "cereal" in categories -> "snack"
                        else -> "packaged"
                    }
                    val display = if (brand.isNotBlank()) "$name ($brand)" else name
                    add(
                        FoodCatalogItem(
                            id = "off:$code",
                            nameTg = display,
                            nameRu = product.optString("product_name_ru").ifBlank { display },
                            nameEn = product.optString("product_name_en").ifBlank { name },
                            category = category,
                            preparationState = FoodPreparationState.AS_SOLD,
                            nutrientsPer100g = FoodNutrients(
                                kcal, protein, carbs, fat,
                                nutrients.optDouble("fiber_100g", 0.0).coerceAtLeast(0.0),
                                nutrients.optDouble("sodium_100g", 0.0).coerceAtLeast(0.0) * 1000.0
                            ),
                            source = NutritionDataSource.OPEN_FOOD_FACTS,
                            sourceReference = "openfoodfacts:$code",
                            verifiedAt = null,
                            isLocallyVerified = false
                        )
                    )
                }
            }
        } finally {
            connection.disconnect()
        }
    }

    suspend fun loadTodayMeals(accessToken: String): List<MealLogRecord> =
        withContext(Dispatchers.IO) {
            requireValidSession(accessToken)
            val zone = ZoneId.of(ZONE_ID)
            val today = LocalDate.now(zone)
            val start = today.atStartOfDay(zone).toInstant().toString()
            val end = today.plusDays(1).atStartOfDay(zone).toInstant().toString()
            val rows = JSONArray(
                request(
                    "/rest/v1/shahrvand_meal_logs?select=id,item_name_snapshot,portion_g,energy_kcal,protein_g,carbohydrate_g,fat_g,fiber_g,sodium_mg,source_snapshot,logged_at&logged_at=gte.${encode(start)}&logged_at=lt.${encode(end)}&order=logged_at.desc&limit=200",
                    "GET",
                    accessToken
                )
            )
            buildList {
                for (i in 0 until rows.length()) {
                    val row = rows.optJSONObject(i) ?: continue
                    add(
                        MealLogRecord(
                            id = row.optString("id"),
                            itemName = row.optString("item_name_snapshot"),
                            portionGrams = row.optDouble("portion_g"),
                            nutrients = NutritionTotals(
                                energyKcal = row.optDouble("energy_kcal"),
                                proteinG = row.optDouble("protein_g"),
                                carbohydrateG = row.optDouble("carbohydrate_g"),
                                fatG = row.optDouble("fat_g"),
                                fiberG = row.optDouble("fiber_g"),
                                sodiumMg = row.optDouble("sodium_mg")
                            ),
                            sourceSnapshot = row.optString("source_snapshot"),
                            loggedAt = row.optString("logged_at")
                        )
                    )
                }
            }
        }

    suspend fun addFoodMeal(
        food: FoodCatalogItem,
        portionGrams: Double,
        displayName: String,
        accessToken: String
    ): MealLogRecord = withContext(Dispatchers.IO) {
        requireValidSession(accessToken)
        if (food.source == NutritionDataSource.OPEN_FOOD_FACTS || food.id.startsWith("off:")) {
            require(displayName.trim().isNotEmpty() && displayName.trim().length <= 160) {
                "Номи хӯрок нодуруст аст."
            }
            require(NutritionCalculator.forFoodPortion(food, portionGrams) != null) {
                "Миқдор ё маълумоти ғизоӣ нодуруст аст."
            }
            val oneFoodIngredient = JSONArray().put(
                JSONObject()
                    .put("custom_name", food.nameTg)
                    .put("amount_g", portionGrams)
                    .put("energy_kcal_per_100g", food.nutrientsPer100g.energyKcal)
                    .put("protein_g_per_100g", food.nutrientsPer100g.proteinG)
                    .put("carbohydrate_g_per_100g", food.nutrientsPer100g.carbohydrateG)
                    .put("fat_g_per_100g", food.nutrientsPer100g.fatG)
                    .put("fiber_g_per_100g", food.nutrientsPer100g.fiberG)
                    .put("sodium_mg_per_100g", food.nutrientsPer100g.sodiumMg)
                    .put("data_source", "open_food_facts")
                    .put("source_reference", food.sourceReference)
            )
            val saved = JSONArray(
                request(
                    "/rest/v1/rpc/shahrvand_add_recipe_meal",
                    "POST",
                    accessToken,
                    JSONObject()
                        .put("p_display_name", displayName.trim())
                        .put("p_ingredients", oneFoodIngredient)
                        .put("p_final_cooked_weight_g", portionGrams)
                        .put("p_portion_g", portionGrams),
                    null
                )
            ).optJSONObject(0) ?: throw IllegalStateException("Сервер сабти хӯрокро барнагардонд.")
            return@withContext MealLogRecord(
                id = saved.optString("id"),
                itemName = saved.optString("item_name_snapshot"),
                portionGrams = saved.optDouble("portion_g"),
                nutrients = NutritionTotals(
                    saved.optDouble("energy_kcal"), saved.optDouble("protein_g"),
                    saved.optDouble("carbohydrate_g"), saved.optDouble("fat_g"),
                    saved.optDouble("fiber_g"), saved.optDouble("sodium_mg")
                ),
                sourceSnapshot = saved.optString("source_snapshot"),
                loggedAt = saved.optString("logged_at")
            )
        }
        require(displayName.trim().isNotEmpty() && displayName.trim().length <= 160) {
            "Номи хӯрок нодуруст аст."
        }
        require(NutritionCalculator.forFoodPortion(food, portionGrams) != null) {
            "Миқдор ё маълумоти ғизоӣ нодуруст аст."
        }
        val returned = JSONArray(
            request(
                "/rest/v1/rpc/shahrvand_add_food_meal",
                "POST",
                accessToken,
                JSONObject()
                    .put("p_food_id", food.id)
                    .put("p_portion_g", portionGrams)
                    .put("p_display_name", displayName.trim()),
                null
            )
        )
        val row = returned.optJSONObject(0)
            ?: throw IllegalStateException("Сервер сабти хӯрокро барнагардонд.")
        MealLogRecord(
            id = row.optString("id"),
            itemName = row.optString("item_name_snapshot"),
            portionGrams = row.optDouble("portion_g"),
            nutrients = NutritionTotals(
                row.optDouble("energy_kcal"),
                row.optDouble("protein_g"),
                row.optDouble("carbohydrate_g"),
                row.optDouble("fat_g"),
                row.optDouble("fiber_g"),
                row.optDouble("sodium_mg")
            ),
            sourceSnapshot = row.optString("source_snapshot"),
            loggedAt = row.optString("logged_at")
        )
    }

    suspend fun addRecipeMeal(
        displayName: String,
        ingredients: List<RecipeIngredient>,
        finalCookedWeightGrams: Double,
        portionGrams: Double,
        accessToken: String
    ): MealLogRecord = withContext(Dispatchers.IO) {
        requireValidSession(accessToken)
        require(displayName.trim().isNotEmpty() && displayName.trim().length <= 160) {
            "Номи таом нодуруст аст."
        }
        require(ingredients.size in 1..30) {
            "Шумораи компонентҳо бояд аз 1 то 30 бошад."
        }
        require(NutritionCalculator.forRecipe(ingredients, finalCookedWeightGrams) != null) {
            "Миқдори компонентҳо ё вазни ниҳоии таом нодуруст аст."
        }
        require(portionGrams.isFinite() && portionGrams in 0.01..10000.0) {
            "Миқдори порсия нодуруст аст."
        }

        val ingredientArray = JSONArray()
        ingredients.forEach { ingredient ->
            val food = ingredient.food
            if (food.source == NutritionDataSource.USER_ENTERED ||
                food.source == NutritionDataSource.OPEN_FOOD_FACTS ||
                food.id.startsWith("manual:") || food.id.startsWith("off:")
            ) {
                ingredientArray.put(
                    JSONObject()
                        .put("custom_name", food.nameTg)
                        .put("amount_g", ingredient.amountGrams)
                        .put("energy_kcal_per_100g", food.nutrientsPer100g.energyKcal)
                        .put("protein_g_per_100g", food.nutrientsPer100g.proteinG)
                        .put("carbohydrate_g_per_100g", food.nutrientsPer100g.carbohydrateG)
                        .put("fat_g_per_100g", food.nutrientsPer100g.fatG)
                        .put("fiber_g_per_100g", food.nutrientsPer100g.fiberG)
                        .put("sodium_mg_per_100g", food.nutrientsPer100g.sodiumMg)
                        .put("data_source", if (food.source == NutritionDataSource.OPEN_FOOD_FACTS || food.id.startsWith("off:")) "open_food_facts" else "user_entered")
                        .put("source_reference", food.sourceReference)
                )
            } else {
                ingredientArray.put(
                    JSONObject()
                        .put("food_id", food.id)
                        .put("amount_g", ingredient.amountGrams)
                )
            }
        }
        val returned = JSONArray(
            request(
                "/rest/v1/rpc/shahrvand_add_recipe_meal",
                "POST",
                accessToken,
                JSONObject()
                    .put("p_display_name", displayName.trim())
                    .put("p_ingredients", ingredientArray)
                    .put("p_final_cooked_weight_g", finalCookedWeightGrams)
                    .put("p_portion_g", portionGrams),
                null
            )
        )
        val row = returned.optJSONObject(0)
            ?: throw IllegalStateException("Сервер сабти таомро барнагардонд.")
        MealLogRecord(
            id = row.optString("id"),
            itemName = row.optString("item_name_snapshot"),
            portionGrams = row.optDouble("portion_g"),
            nutrients = NutritionTotals(
                row.optDouble("energy_kcal"),
                row.optDouble("protein_g"),
                row.optDouble("carbohydrate_g"),
                row.optDouble("fat_g"),
                row.optDouble("fiber_g"),
                row.optDouble("sodium_mg")
            ),
            sourceSnapshot = row.optString("source_snapshot"),
            loggedAt = row.optString("logged_at")
        )
    }

    suspend fun deleteMeal(mealId: String, accessToken: String) =
        withContext(Dispatchers.IO) {
            requireValidSession(accessToken)
            require(mealId.matches(Regex("^[0-9a-fA-F-]{36}$"))) { "ID-и сабти хӯрок нодуруст аст." }
            request(
                "/rest/v1/shahrvand_meal_logs?id=eq.${encode(mealId)}",
                "DELETE",
                accessToken
            )
        }

    suspend fun loadTodayWater(accessToken: String): List<WaterLogRecord> =
        withContext(Dispatchers.IO) {
            requireValidSession(accessToken)
            val zone = ZoneId.of(ZONE_ID)
            val today = LocalDate.now(zone)
            val start = today.atStartOfDay(zone).toInstant().toString()
            val end = today.plusDays(1).atStartOfDay(zone).toInstant().toString()
            val rows = JSONArray(
                request(
                    "/rest/v1/shahrvand_water_logs?select=id,volume_ml,logged_at&logged_at=gte.${encode(start)}&logged_at=lt.${encode(end)}&order=logged_at.desc&limit=200",
                    "GET",
                    accessToken
                )
            )
            buildList {
                for (i in 0 until rows.length()) {
                    val row = rows.optJSONObject(i) ?: continue
                    add(WaterLogRecord(row.optString("id"), row.optInt("volume_ml"), row.optString("logged_at")))
                }
            }
        }

    suspend fun addWater(volumeMl: Int, accessToken: String): WaterLogRecord =
        withContext(Dispatchers.IO) {
            requireValidSession(accessToken)
            require(volumeMl in 1..5000) { "Миқдори об бояд аз 1 то 5000 мл бошад." }
            val rows = JSONArray(
                request(
                    "/rest/v1/shahrvand_water_logs?select=id,volume_ml,logged_at",
                    "POST",
                    accessToken,
                    JSONObject().put("volume_ml", volumeMl),
                    "return=representation"
                )
            )
            val row = rows.optJSONObject(0)
                ?: throw IllegalStateException("Сервер сабти обро барнагардонд.")
            WaterLogRecord(row.optString("id"), row.optInt("volume_ml"), row.optString("logged_at"))
        }

    suspend fun deleteWater(logId: String, accessToken: String) =
        withContext(Dispatchers.IO) {
            requireValidSession(accessToken)
            require(logId.matches(Regex("^[0-9a-fA-F-]{36}$"))) { "ID-и сабти об нодуруст аст." }
            request(
                "/rest/v1/shahrvand_water_logs?id=eq.${encode(logId)}",
                "DELETE",
                accessToken
            )
        }

    private fun JSONObject.toFoodCatalogItem() = FoodCatalogItem(
        id = optString("id"),
        nameTg = optString("name_tg"),
        nameRu = optString("name_ru"),
        nameEn = optString("name_en"),
        category = optString("category"),
        preparationState = when (optString("preparation_state")) {
            "raw" -> FoodPreparationState.RAW
            "cooked" -> FoodPreparationState.COOKED
            "dried" -> FoodPreparationState.DRIED
            "baked" -> FoodPreparationState.BAKED
            "fermented" -> FoodPreparationState.FERMENTED
            "canned" -> FoodPreparationState.CANNED
            "as_sold" -> FoodPreparationState.AS_SOLD
            else -> FoodPreparationState.UNKNOWN
        },
        nutrientsPer100g = FoodNutrients(
            optDouble("energy_kcal_per_100g"),
            optDouble("protein_g_per_100g"),
            optDouble("carbohydrate_g_per_100g"),
            optDouble("fat_g_per_100g"),
            optDouble("fiber_g_per_100g"),
            optDouble("sodium_mg_per_100g")
        ),
        source = when (optString("data_source")) {
            "usda_fdc" -> NutritionDataSource.USDA_FOOD_DATA_CENTRAL
            "tajik_lab" -> NutritionDataSource.TAJIK_LAB_ANALYSIS
            "manufacturer_label" -> NutritionDataSource.MANUFACTURER_LABEL
            "recipe_estimate" -> NutritionDataSource.RECIPE_ESTIMATE
            else -> NutritionDataSource.UNKNOWN
        },
        sourceReference = optString("source_reference"),
        verifiedAt = optString("verified_at").takeIf { it.isNotBlank() && it != "null" },
        isLocallyVerified = optBoolean("is_locally_verified")
    )

    private fun requireValidSession(accessToken: String) {
        require(accessToken.isNotBlank()) { "Сессия ба охир расид. Дубора ворид шавед." }
        require(baseUrl.startsWith("https://") && publicKey.isNotBlank()) {
            "Танзимоти Supabase нодуруст аст."
        }
    }

    private fun encode(value: String): String =
        URLEncoder.encode(value, Charsets.UTF_8.name())

    private fun request(
        path: String,
        method: String,
        accessToken: String,
        body: JSONObject? = null,
        prefer: String? = null
    ): String {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(baseUrl + path).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 12_000
                readTimeout = 15_000
                doInput = true
                setRequestProperty("apikey", publicKey)
                setRequestProperty("Authorization", "Bearer " + accessToken)
                setRequestProperty("Accept", "application/json")
                if (body != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                }
                if (prefer != null) setRequestProperty("Prefer", prefer)
            }
            if (body != null) {
                connection.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(body.toString()) }
            }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val raw = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (status !in 200..299) {
                val error = runCatching { JSONObject(raw) }.getOrNull()
                val message = error?.optString("message").orEmpty()
                val code = error?.optString("code").orEmpty()
                throw IllegalStateException(
                    message.takeIf { it.isNotBlank() }
                        ?: code.takeIf { it.isNotBlank() }
                        ?: "HTTP $status"
                )
            }
            return raw
        } finally {
            connection?.disconnect()
        }
    }
}
