package tj.shahrvand.app

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val DASHBOARD_ZONE: ZoneId = ZoneId.of("Asia/Dushanbe")
private const val STEP_GOAL = 10000L
private const val ACTIVE_MINUTE_GOAL = 30L
private const val ACTIVE_CALORIE_GOAL = 500.0

private fun dashboardTr(language: String, tg: String, ru: String, en: String): String =
    when (language) {
        "ru" -> ru
        "en" -> en
        else -> tg
    }

internal data class DailyHealthActivity(
    val date: LocalDate,
    val steps: Long,
    val activeCalories: Double,
    val exerciseMinutes: Long
)

internal data class HealthActivityWeek(
    val supported: Boolean,
    val permissionsGranted: Boolean,
    val days: List<DailyHealthActivity>
) {
    val today: DailyHealthActivity?
        get() = days.lastOrNull()
}

internal object HealthConnectDashboardRepository {
    val permissions = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class),
        HealthPermission.getReadPermission(ExerciseSessionRecord::class)
    )

    fun isSupported(context: Context): Boolean =
        HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE

    suspend fun hasPermissions(context: Context): Boolean {
        if (!isSupported(context)) return false
        val client = HealthConnectClient.getOrCreate(context)
        return client.permissionController.getGrantedPermissions().containsAll(permissions)
    }

    suspend fun readWeek(context: Context): HealthActivityWeek = withContext(Dispatchers.IO) {
        if (!isSupported(context)) return@withContext HealthActivityWeek(false, false, emptyList())
        val client = HealthConnectClient.getOrCreate(context)
        val granted = client.permissionController.getGrantedPermissions()
        if (!granted.containsAll(permissions)) {
            return@withContext HealthActivityWeek(true, false, emptyList())
        }

        val now = Instant.now()
        val today = now.atZone(DASHBOARD_ZONE).toLocalDate()
        val startDate = today.minusDays(6)
        val start = startDate.atStartOfDay(DASHBOARD_ZONE).toInstant()
        val range = TimeRangeFilter.between(start, now)

        val stepRecords = client.readRecords(
            ReadRecordsRequest(
                recordType = StepsRecord::class,
                timeRangeFilter = range,
                pageSize = 1000
            )
        ).records
        val calorieRecords = client.readRecords(
            ReadRecordsRequest(
                recordType = ActiveCaloriesBurnedRecord::class,
                timeRangeFilter = range,
                pageSize = 1000
            )
        ).records
        val exerciseRecords = client.readRecords(
            ReadRecordsRequest(
                recordType = ExerciseSessionRecord::class,
                timeRangeFilter = range,
                pageSize = 1000
            )
        ).records

        val stepsByDay = stepRecords.groupBy { it.endTime.atZone(DASHBOARD_ZONE).toLocalDate() }
            .mapValues { (_, records) -> records.sumOf { it.count } }
        val caloriesByDay = calorieRecords.groupBy { it.endTime.atZone(DASHBOARD_ZONE).toLocalDate() }
            .mapValues { (_, records) -> records.sumOf { it.energy.inKilocalories } }
        val minutesByDay = exerciseRecords.groupBy { it.endTime.atZone(DASHBOARD_ZONE).toLocalDate() }
            .mapValues { (_, records) ->
                records.sumOf { Duration.between(it.startTime, it.endTime).toMinutes().coerceAtLeast(0L) }
            }

        val days = (0L..6L).map { offset ->
            val date = startDate.plusDays(offset)
            DailyHealthActivity(
                date = date,
                steps = stepsByDay[date] ?: 0L,
                activeCalories = caloriesByDay[date] ?: 0.0,
                exerciseMinutes = minutesByDay[date] ?: 0L
            )
        }
        HealthActivityWeek(true, true, days)
    }
}

@Composable
internal fun HealthActivityDashboard(
    language: String,
    waterTargetMl: Int,
    getAccessToken: suspend () -> String,
    onOpenActivity: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val palette = LocalShahrvandPalette.current
    val supported = remember { HealthConnectDashboardRepository.isSupported(context) }
    var permissionGranted by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var refresh by remember { mutableIntStateOf(0) }
    var week by remember { mutableStateOf<HealthActivityWeek?>(null) }
    var waterMl by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        permissionGranted = HealthConnectDashboardRepository.permissions.all { it in granted }
        if (permissionGranted) refresh++
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(refresh) {
        runCatching {
            NutritionRepository.loadTodayWater(getAccessToken()).sumOf { it.volumeMl }
        }.onSuccess { waterMl = it }
    }

    LaunchedEffect(refresh, supported) {
        if (!supported) {
            permissionGranted = false
            week = null
            loading = false
            return@LaunchedEffect
        }
        loading = true
        error = ""
        try {
            permissionGranted = HealthConnectDashboardRepository.hasPermissions(context)
            week = if (permissionGranted) HealthConnectDashboardRepository.readWeek(context) else null
        } catch (e: Exception) {
            error = e.message ?: dashboardTr(language, "Маълумоти фаъолият дастрас нест.", "Данные активности недоступны.", "Activity data is unavailable.")
        } finally {
            loading = false
        }
    }

    val today = week?.today
    val steps = today?.steps ?: 0L
    val calories = today?.activeCalories ?: 0.0
    val stepProgress = (steps.toDouble() / STEP_GOAL.toDouble()).toFloat().coerceIn(0f, 1f)
    val calorieProgress = (calories / ACTIVE_CALORIE_GOAL).toFloat().coerceIn(0f, 1f)
    val waterProgress = if (waterTargetMl > 0) (waterMl.toFloat() / waterTargetMl).coerceIn(0f, 1f) else 0f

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
                        dashboardTr(language, "ФАЪОЛИЯТИ ИМРӮЗА", "АКТИВНОСТЬ СЕГОДНЯ", "TODAY'S ACTIVITY"),
                        color = palette.muted, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        dashboardTr(language, "Саломатӣ ва ҳаракат", "Здоровье и движение", "Health & activity"),
                        color = palette.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold
                    )
                }
                Surface(color = palette.surfaceVariant, shape = RoundedCornerShape(11.dp)) {
                    Text(
                        dashboardTr(language, "Имрӯз", "Сегодня", "Today"),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        color = palette.navy, fontSize = 9.sp, fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(150.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { stepProgress },
                        modifier = Modifier.size(142.dp),
                        color = palette.green,
                        trackColor = palette.surfaceVariant,
                        strokeWidth = 8.dp
                    )
                    CircularProgressIndicator(
                        progress = { calorieProgress },
                        modifier = Modifier.size(112.dp),
                        color = palette.navyLight,
                        trackColor = palette.surfaceVariant,
                        strokeWidth = 8.dp
                    )
                    CircularProgressIndicator(
                        progress = { waterProgress },
                        modifier = Modifier.size(82.dp),
                        color = palette.gold,
                        trackColor = palette.surfaceVariant,
                        strokeWidth = 8.dp
                    )
                    Text("●", color = palette.muted, fontSize = 16.sp)
                }

                Column(
                    Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    ActivitySummaryLine(
                        icon = "👟",
                        title = dashboardTr(language, "Қадам", "Шаги", "Steps"),
                        value = String.format(Locale.US, "%,d", steps),
                        target = "/ 10 000",
                        progress = stepProgress,
                        color = palette.green,
                        palette = palette
                    )
                    ActivitySummaryLine(
                        icon = "🔥",
                        title = dashboardTr(language, "Калория", "Калории", "Calories"),
                        value = String.format(Locale.US, "%.0f", calories),
                        target = "/ 500 ккал",
                        progress = calorieProgress,
                        color = palette.navyLight,
                        palette = palette
                    )
                    ActivitySummaryLine(
                        icon = "💧",
                        title = dashboardTr(language, "Об", "Вода", "Water"),
                        value = String.format(Locale.US, "%,d мл", waterMl),
                        target = if (waterTargetMl > 0) "/ " + waterTargetMl + " мл" else dashboardTr(language, "ҳадаф нест", "цель не задана", "no target"),
                        progress = waterProgress,
                        color = palette.gold,
                        palette = palette
                    )
                }
            }

            if (!supported) {
                Text(
                    dashboardTr(language, "Health Connect дастрас нест. Сабти об фаъол мемонад; қадам ва калория нишон дода намешаванд.",
                        "Health Connect недоступен. Учёт воды работает; шаги и калории не отображаются.",
                        "Health Connect is unavailable. Water logging remains available; steps and active calories are not shown."),
                    color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp
                )
            } else if (!permissionGranted) {
                Text(
                    dashboardTr(language,
                        "Барои қадамҳо ва калорияҳои фаъол иҷозати хондани Health Connect лозим аст. Маълумот танҳо хонда мешавад.",
                        "Для шагов и активных калорий нужно разрешить чтение Health Connect. Данные доступны только для чтения.",
                        "Allow read access to Health Connect for steps and active calories. SHAHRVAND only reads this data."),
                    color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp
                )
                Button(
                    onClick = { permissionLauncher.launch(HealthConnectDashboardRepository.permissions) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(dashboardTr(language, "Пайваст кардани Health Connect", "Подключить Health Connect", "Connect Health Connect"))
                }
            } else if (loading) {
                Box(Modifier.fillMaxWidth().padding(4.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                }
            } else if (error.isNotBlank()) {
                Text(error, color = palette.muted, fontSize = 10.sp)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    dashboardTr(language, "Таърихи фаъолият ва машқҳо", "История активности и тренировок", "Activity and workout history"),
                    modifier = Modifier.weight(1f),
                    color = palette.muted, fontSize = 10.sp
                )
                androidx.compose.material3.TextButton(onClick = onOpenActivity) {
                    Text(dashboardTr(language, "Кушодан", "Открыть", "Open"), fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun ActivitySummaryLine(
    icon: String,
    title: String,
    value: String,
    target: String,
    progress: Float,
    color: Color,
    palette: ShahrvandPalette
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 15.sp)
            Spacer(Modifier.size(6.dp))
            Text(title, color = palette.muted, fontSize = 9.sp)
        }
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(target, color = palette.muted, fontSize = 8.sp, maxLines = 1)
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
            color = color,
            trackColor = palette.surfaceVariant
        )
    }
}

@Composable
private fun ActivityGoalRing(
    modifier: Modifier,
    value: Double,
    target: Double,
    displayValue: String,
    label: String,
    color: Color
) {
    val palette = LocalShahrvandPalette.current
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { if (target <= 0.0) 0f else (value / target).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier.size(68.dp),
                color = color,
                trackColor = palette.surfaceVariant,
                strokeWidth = 6.dp
            )
            Text(
                when {
                    target <= 0.0 -> "—"
                    value >= target -> "✓"
                    else -> String.format(Locale.US, "%.0f%%", value / target * 100.0)
                },
                color = palette.ink, fontSize = 10.sp, fontWeight = FontWeight.Bold
            )
        }
        Text(displayValue, color = palette.ink, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(label, color = palette.muted, fontSize = 8.sp, maxLines = 1)
    }
}

@Composable
private fun WeeklyStepsChart(
    language: String,
    days: List<DailyHealthActivity>,
    palette: ShahrvandPalette
) {
    val maxSteps = maxOf(STEP_GOAL, days.maxOfOrNull { it.steps } ?: STEP_GOAL).toFloat()
    Row(
        Modifier.fillMaxWidth().height(94.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        days.forEachIndexed { index, day ->
            val barHeight = (day.steps / maxSteps * 65f).coerceIn(3f, 65f)
            val dayLabel = day.date.dayOfWeek.getDisplayName(
                TextStyle.SHORT,
                when (language) {
                    "ru" -> Locale("ru")
                    "en" -> Locale.ENGLISH
                    else -> Locale("tg", "TJ")
                }
            ).take(2)
            Column(
                Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    Modifier.fillMaxWidth().height(68.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        Modifier.fillMaxWidth(0.58f).height(barHeight.dp)
                            .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                            .background(if (index == days.lastIndex) palette.green else palette.navyLight.copy(alpha = 0.55f))
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(dayLabel, color = palette.muted, fontSize = 8.sp, maxLines = 1)
            }
        }
    }
}


@Composable
internal fun SleepRecoveryDashboardCard(
    language: String,
    age: Int,
    onOpenSleep: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val palette = LocalShahrvandPalette.current
    val supported = remember { HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE }
    val sleepPermission = remember { HealthPermission.getReadPermission(SleepSessionRecord::class) }
    var permissionGranted by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var refresh by remember { mutableIntStateOf(0) }
    var lastNightMinutes by remember { mutableStateOf<Long?>(null) }
    var hasStages by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        permissionGranted = sleepPermission in granted
        if (permissionGranted) refresh++
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(refresh, supported) {
        if (!supported) return@LaunchedEffect
        loading = true
        error = ""
        try {
            val client = HealthConnectClient.getOrCreate(context)
            permissionGranted = sleepPermission in client.permissionController.getGrantedPermissions()
            if (permissionGranted) {
                val now = Instant.now()
                val from = now.minus(Duration.ofDays(10))
                val records = client.readRecords(
                    ReadRecordsRequest(
                        recordType = SleepSessionRecord::class,
                        timeRangeFilter = TimeRangeFilter.between(from, now),
                        pageSize = 500
                    )
                ).records
                val valid = records.filter { record ->
                    !record.endTime.isAfter(now) &&
                        Duration.between(record.startTime, record.endTime).toMinutes() in 120L..960L
                }
                val latestDate = valid.maxOfOrNull { it.endTime.atZone(DASHBOARD_ZONE).toLocalDate() }
                val latest = latestDate?.let { date ->
                    val sameNight = valid.filter { it.endTime.atZone(DASHBOARD_ZONE).toLocalDate() == date }
                    sameNight.filterNot {
                        it.metadata.recordingMethod == androidx.health.connect.client.records.metadata.Metadata.RECORDING_METHOD_MANUAL_ENTRY ||
                            it.metadata.dataOrigin.packageName != "com.sec.android.app.shealth"
                    }.maxByOrNull { it.endTime }
                        ?: sameNight.maxByOrNull { it.endTime }
                }
                lastNightMinutes = latest?.let { Duration.between(it.startTime, it.endTime).toMinutes() }
                hasStages = latest?.stages?.isNotEmpty() == true
            } else {
                lastNightMinutes = null
                hasStages = false
            }
        } catch (e: Exception) {
            error = e.message ?: dashboardTr(language, "Маълумоти хоб гирифта нашуд.", "Не удалось получить данные сна.", "Sleep data could not be read.")
        } finally {
            loading = false
        }
    }

    val targetMinutes = SleepRules.minimumTargetMinutes(age)
    val minutes = lastNightMinutes ?: 0L
    val hoursLabel = if (lastNightMinutes == null) "—" else "${minutes / 60}с ${minutes % 60}д"
    val progress = if (targetMinutes > 0) (minutes.toFloat() / targetMinutes.toFloat()).coerceIn(0f, 1f) else 0f

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(23.dp),
        border = BorderStroke(1.dp, palette.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(dashboardTr(language, "ХОБ ВА БАРҚАРОРШАВӢ", "СОН И ВОССТАНОВЛЕНИЕ", "SLEEP & RECOVERY"),
                        color = palette.muted, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                    Text(dashboardTr(language, "Хоби охирин", "Последний сон", "Last sleep"),
                        color = palette.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Text(hoursLabel, color = palette.navy, fontSize = 19.sp, fontWeight = FontWeight.Black)
            }
            when {
                !supported -> Text(
                    dashboardTr(language, "Health Connect дастрас нест.", "Health Connect недоступен.", "Health Connect is unavailable."),
                    color = palette.muted, fontSize = 10.sp
                )
                !permissionGranted -> {
                    Text(
                        dashboardTr(language, "Барои нишон додани хоби сабтшуда иҷозати хондан лозим аст.", "Нужно разрешение на чтение записей сна.", "Permission is needed to read recorded sleep."),
                        color = palette.muted, fontSize = 10.sp
                    )
                    Button(
                        onClick = { permissionLauncher.launch(setOf(sleepPermission)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Text(dashboardTr(language, "Пайваст кардани маълумоти хоб", "Подключить данные сна", "Connect sleep data"))
                    }
                }
                loading -> CircularProgressIndicator(Modifier.size(19.dp), strokeWidth = 2.dp)
                lastNightMinutes != null -> {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                        color = palette.navyLight,
                        trackColor = palette.surfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (minutes >= targetMinutes)
                                dashboardTr(language, "Ҳадафи хоб иҷро шуд", "Цель сна достигнута", "Sleep goal reached")
                            else
                                dashboardTr(language, "То ҳадаф: ${(targetMinutes - minutes).coerceAtLeast(0) / 60} соат", "До цели: ${(targetMinutes - minutes).coerceAtLeast(0) / 60} ч", "Below sleep goal by ${(targetMinutes - minutes).coerceAtLeast(0) / 60} h"),
                            modifier = Modifier.weight(1f),
                            color = palette.muted, fontSize = 9.sp
                        )
                        if (hasStages) {
                            Text(dashboardTr(language, "Марҳилаҳо дастрас", "Фазы доступны", "Stages available"),
                                color = palette.green, fontSize = 8.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                else -> Text(
                    error.ifBlank { dashboardTr(language, "Сабти хоб ёфт нашуд. Хобро аз Health Connect пайваст кун.", "Запись сна не найдена. Подключи сон через Health Connect.", "No sleep record found. Connect a sleep source through Health Connect.") },
                    color = palette.muted, fontSize = 10.sp, lineHeight = 14.sp
                )
            }
            androidx.compose.material3.TextButton(onClick = onOpenSleep) {
                Text(dashboardTr(language, "Таҳлили пурраи хоб", "Полный анализ сна", "Full sleep analysis"), fontSize = 10.sp)
            }
        }
    }
}
