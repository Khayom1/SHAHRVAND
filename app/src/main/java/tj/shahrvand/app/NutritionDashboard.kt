package tj.shahrvand.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private fun nutritionDashboardTr(language: String, tg: String, ru: String, en: String): String =
    when (language) { "ru" -> ru; "en" -> en; else -> tg }

@Composable
internal fun NutritionDashboardCard(
    language: String,
    userId: String,
    age: Int,
    getAccessToken: suspend () -> String,
    onOpenNutrition: () -> Unit
) {
    val palette = LocalShahrvandPalette.current
    var meals by remember(userId) { mutableStateOf<List<MealLogRecord>>(emptyList()) }
    var loading by remember(userId) { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var dailyEnergyTarget by remember(userId, age) { mutableStateOf<Double?>(null) }

    LaunchedEffect(userId, age) {
        loading = true
        error = ""
        try {
            val token = getAccessToken()
            meals = NutritionRepository.loadTodayMeals(token)
            if (userId.isNotBlank()) {
                val snapshot = runCatching { HealthProfileRepository.load(userId, token) }.getOrNull()
                val profile = snapshot?.profile
                val measurement = snapshot?.latestMeasurement
                if (profile != null && measurement != null) {
                    dailyEnergyTarget = HealthAssessment.estimateMaintenanceEnergyKcalPerDay(
                        ageYears = age,
                        heightCm = profile.heightCm,
                        weightKg = measurement.weightKg,
                        sexAtBirth = profile.sexAtBirth,
                        activityLevel = profile.activityLevel
                    )
                }
            }
        } catch (e: Exception) {
            error = e.message ?: nutritionDashboardTr(language, "Маълумоти ғизо дастрас нест.", "Данные питания недоступны.", "Nutrition data is unavailable.")
        } finally {
            loading = false
        }
    }

    val calories = meals.sumOf { it.nutrients.energyKcal }
    val protein = meals.sumOf { it.nutrients.proteinG }
    val carbs = meals.sumOf { it.nutrients.carbohydrateG }
    val fat = meals.sumOf { it.nutrients.fatG }
    val macroEnergy = protein * 4.0 + carbs * 4.0 + fat * 9.0
    val proteinShare = if (macroEnergy > 0.0) (protein * 4.0 / macroEnergy).toFloat() else 0f
    val fatShare = if (macroEnergy > 0.0) (fat * 9.0 / macroEnergy).toFloat() else 0f
    val carbShare = if (macroEnergy > 0.0) (carbs * 4.0 / macroEnergy).toFloat() else 0f
    val progress = dailyEnergyTarget?.takeIf { it > 0.0 }
        ?.let { (calories / it).toFloat().coerceIn(0f, 1f) } ?: 0f

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(25.dp),
        border = BorderStroke(1.dp, palette.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        nutritionDashboardTr(language, "ҒИЗО ВА ҒИЗОГИРӢ", "ПИТАНИЕ", "NUTRITION"),
                        color = palette.muted, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        nutritionDashboardTr(language, "Ғизои имрӯз", "Питание за сегодня", "Today's nutrition"),
                        color = palette.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    nutritionDashboardTr(language, "Имрӯз", "Сегодня", "Today"),
                    color = palette.navyLight, fontSize = 10.sp, fontWeight = FontWeight.Bold
                )
            }

            if (loading) {
                Box(Modifier.fillMaxWidth().padding(vertical = 18.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                }
            } else if (error.isNotBlank()) {
                Text(error, color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp)
            } else {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    Box(Modifier.size(112.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.size(104.dp),
                            color = Color(0xFF39D982),
                            trackColor = palette.surfaceVariant,
                            strokeWidth = 9.dp
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🍽", fontSize = 20.sp)
                            Text(
                                String.format(Locale.US, "%.0f", calories),
                                color = palette.ink, fontSize = 21.sp, fontWeight = FontWeight.Black
                            )
                            Text("ккал", color = palette.muted, fontSize = 9.sp)
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            dailyEnergyTarget?.let {
                                String.format(Locale.US, "%.0f", it) + " " +
                                    nutritionDashboardTr(language, "ккал тахминӣ", "ккал ориентир", "kcal estimate")
                            } ?: nutritionDashboardTr(language, "Ҳадафи шахсӣ ҳоло дастрас нест", "Личная цель пока недоступна", "Personal target unavailable"),
                            color = palette.muted, fontSize = 10.sp, lineHeight = 14.sp
                        )
                        if (dailyEnergyTarget != null) {
                            Surface(color = palette.successSurface, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    String.format(Locale.US, "%.0f%%", progress * 100f),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    color = palette.green, fontSize = 11.sp, fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                nutritionDashboardTr(language, "аз меъёри тахминӣ", "от примерного ориентира", "of estimated reference"),
                                color = palette.muted, fontSize = 9.sp
                            )
                        }
                        Text(
                            nutritionDashboardTr(language, "${meals.size} сабти ғизоӣ имрӯз", "${meals.size} записей за сегодня", "${meals.size} food entries today"),
                            color = palette.ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp))
                        .background(palette.surfaceVariant).padding(horizontal = 10.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MacroValue(nutritionDashboardTr(language, "Сафеда", "Белки", "Protein"), protein, proteinShare, Color(0xFF4EA7F5), Modifier.weight(1f))
                    MacroValue(nutritionDashboardTr(language, "Равған", "Жиры", "Fat"), fat, fatShare, Color(0xFFFFB84D), Modifier.weight(1f))
                    MacroValue(nutritionDashboardTr(language, "Карбогидрат", "Углеводы", "Carbs"), carbs, carbShare, Color(0xFFB17CF4), Modifier.weight(1f))
                }

                Text(
                    nutritionDashboardTr(language, "ҒИЗОҲОИ ИМРӮЗ", "ПРИЁМЫ ПИЩИ", "TODAY'S MEALS"),
                    color = palette.muted, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold
                )
                if (meals.isEmpty()) {
                    Text(
                        nutritionDashboardTr(language, "Ҳоло хӯрок сабт нашудааст. Барои ҳисобҳои воқеӣ хӯроки истеъмолкардаатро илова кун.",
                            "Пока нет записей. Добавь съеденную пищу для фактического расчёта.",
                            "No meals logged yet. Add what you ate for an accurate daily total."),
                        color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp
                    )
                } else {
                    meals.take(3).forEachIndexed { index, meal ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(color = palette.surfaceVariant, shape = CircleShape) {
                                Text(
                                    listOf("🥣", "🥗", "🍲")[index % 3],
                                    modifier = Modifier.padding(9.dp), fontSize = 19.sp
                                )
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(meal.itemName, color = palette.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Text(
                                    String.format(Locale.US, "%.0f г", meal.portionGrams),
                                    color = palette.muted, fontSize = 9.sp
                                )
                            }
                            Text(
                                String.format(Locale.US, "%.0f ккал", meal.nutrients.energyKcal),
                                color = palette.ink, fontSize = 10.sp, fontWeight = FontWeight.Bold
                            )
                            Text("›", color = palette.muted, fontSize = 22.sp)
                        }
                        if (index < minOf(meals.size, 3) - 1) {
                            HorizontalDivider(color = palette.border, thickness = 0.7.dp, modifier = Modifier.padding(start = 48.dp))
                        }
                    }
                }
            }

            Button(
                onClick = onOpenNutrition,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(nutritionDashboardTr(language, "+ Илова кардани ғизо", "+ Добавить еду", "+ Add food"))
            }
        }
    }
}

@Composable
private fun MacroValue(
    label: String,
    value: Double,
    share: Float,
    color: Color,
    modifier: Modifier
) {
    val palette = LocalShahrvandPalette.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(color))
            Text(label, color = palette.muted, fontSize = 9.sp, maxLines = 1)
        }
        Text(String.format(Locale.US, "%.0f г", value), color = color, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(
            progress = { share.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
            color = color,
            trackColor = palette.border
        )
    }
}
