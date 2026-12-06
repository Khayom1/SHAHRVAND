package tj.shahrvand.app

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private val SLEEP_NAVY: Color @Composable get() = LocalShahrvandPalette.current.navy
private val SLEEP_NAVY_TEXT: Color @Composable get() = LocalShahrvandPalette.current.navyText
private val SLEEP_GOLD: Color @Composable get() = LocalShahrvandPalette.current.gold
private val SLEEP_GREEN: Color @Composable get() = LocalShahrvandPalette.current.green
private val SLEEP_MUTED: Color @Composable get() = LocalShahrvandPalette.current.muted
private val SLEEP_BORDER: Color @Composable get() = LocalShahrvandPalette.current.border

private val SLEEP_ZONE: ZoneId = ZoneId.of("Asia/Dushanbe")

private fun sleepTr(language: String, tg: String, ru: String, en: String): String =
    when (language) { "ru" -> ru; "en" -> en; else -> tg }

private fun recordingMethodLabel(language: String, method: Int): String = when (method) {
    Metadata.RECORDING_METHOD_MANUAL_ENTRY -> sleepTr(language,
        "Корбар дастӣ ворид кардааст.", "Введено пользователем вручную.", "Entered manually by the user.")
    Metadata.RECORDING_METHOD_AUTOMATICALLY_RECORDED -> sleepTr(language,
        "Манбаъ ба таври худкор сабт кардааст; фосила метавонад тахминӣ бошад.",
        "Источник записал автоматически; длительность может быть приблизительной.",
        "Automatically recorded by the source; the interval can be an estimate.")
    Metadata.RECORDING_METHOD_ACTIVELY_RECORDED -> sleepTr(language,
        "Сабтро корбар оғоз кардааст.", "Запись запущена пользователем.", "Recording started by the user.")
    else -> sleepTr(language, "Тарзи сабт аз манбаъ маълум нест.",
        "Источник не указал способ записи.", "Recording method unavailable from the source.")
}

private data class SleepNight(
    val wakeDate: LocalDate,
    val start: Instant,
    val end: Instant,
    val minutes: Long,
    val sourcePackage: String,
    val hasStages: Boolean,
    val recordingMethod: Int
)


private object SleepHealthConnectRepository {
    val permissions = setOf(
        HealthPermission.getReadPermission(SleepSessionRecord::class)
    )

    suspend fun hasPermission(context: Context): Boolean {
        if (HealthConnectClient.getSdkStatus(context) != HealthConnectClient.SDK_AVAILABLE) return false
        val client = HealthConnectClient.getOrCreate(context)
        return client.permissionController.getGrantedPermissions().containsAll(permissions)
    }

    suspend fun readRecentNights(context: Context): List<SleepNight> {
        check(HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE) {
            "Health Connect дастрас нест."
        }
        val client = HealthConnectClient.getOrCreate(context)
        check(client.permissionController.getGrantedPermissions().containsAll(permissions)) {
            "Иҷозати хондани маълумоти хоб дода нашудааст."
        }

        val now = Instant.now()
        val from = now.minus(Duration.ofDays(10))
        val zone = SLEEP_ZONE
        val response = client.readRecords(
            ReadRecordsRequest(
                recordType = SleepSessionRecord::class,
                timeRangeFilter = TimeRangeFilter.between(from, now)
            )
        )

        val candidates = response.records.mapNotNull { record ->
            if (record.endTime.isAfter(now)) return@mapNotNull null

            // Display the recorded session interval, not inferred sleep-stage duration.
            val minutes = Duration.between(record.startTime, record.endTime).toMinutes()
            if (minutes <= 0L || minutes > 1440L) return@mapNotNull null

            SleepNight(
                wakeDate = record.endTime.atZone(zone).toLocalDate(),
                start = record.startTime,
                end = record.endTime,
                minutes = minutes,
                sourcePackage = record.metadata.dataOrigin.packageName,
                hasStages = record.stages.isNotEmpty(),
                recordingMethod = record.metadata.recordingMethod
            )
        }

        // Prefer one longest record per wake-up date to avoid duplicate providers
        // counting the same night's sleep more than once.
        return candidates.groupBy { it.wakeDate }
            .values
            .mapNotNull { sameDate ->
                sameDate.maxWithOrNull(compareBy<SleepNight> {
                    it.recordingMethod == Metadata.RECORDING_METHOD_AUTOMATICALLY_RECORDED
                }.thenBy { it.minutes })
            }
            .sortedByDescending { it.wakeDate }
    }
}

@Composable
fun SleepTrackingScreen(
    language: String,
    age: Int
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val sdkStatus = remember { HealthConnectClient.getSdkStatus(context) }
    var permissionGranted by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var refreshCounter by remember { mutableIntStateOf(0) }
    var nights by remember { mutableStateOf<List<SleepNight>>(emptyList()) }

    val permissionLauncher = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        permissionGranted = SleepHealthConnectRepository.permissions.all { it in granted }
        if (permissionGranted) refreshCounter++
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refreshCounter++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(refreshCounter, sdkStatus) {
        if (sdkStatus != HealthConnectClient.SDK_AVAILABLE) return@LaunchedEffect
        loading = true
        error = ""
        try {
            permissionGranted = SleepHealthConnectRepository.hasPermission(context)
            nights = if (permissionGranted) {
                SleepHealthConnectRepository.readRecentNights(context)
            } else emptyList()
        } catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (e: Exception) {
            nights = emptyList()
            error = sleepTr(language, "Маълумоти хоб гирифта нашуд.", "Не удалось прочитать сон.", "Could not read sleep data.")
        } finally {
            loading = false
        }
    }

    val latest = nights.firstOrNull()

    Column(
        modifier = Modifier.fillMaxSize().shahrvandCanvas().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(sleepTr(language, "ОДАТИ ХОБ", "ПРИВЫЧКА СНА", "SLEEP HABIT"),
                color = SLEEP_GOLD, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
            Text(sleepTr(language, "Хоби кофӣ — пешрафти ҳаррӯза.", "Достаточный сон — ежедневный прогресс.", "Enough sleep is daily progress."),
                color = SLEEP_NAVY_TEXT, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Text(
                sleepTr(
                    language,
                    "SHAHRVAND бо иҷозати ту сабти хобро аз Health Connect танҳо дар телефон мехонад. Ба сервер фиристода намешавад ва XP надорад.",
                    "SHAHRVAND с твоего разрешения читает сон из Health Connect только на телефоне. Данные не отправляются на сервер и не дают XP.",
                    "With your permission SHAHRVAND reads sleep from Health Connect on-device only. No sleep data is sent to the server or earns XP."
                ), color = SLEEP_MUTED, fontSize = 12.sp, lineHeight = 18.sp
            )
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = LocalShahrvandPalette.current.surface.copy(alpha = 0.98f)),
            border = BorderStroke(1.dp, LocalShahrvandPalette.current.border),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Surface(shape = RoundedCornerShape(12.dp), color = LocalShahrvandPalette.current.goldSurface) {
                        androidx.compose.material3.Icon(
                            Icons.Filled.Bedtime, contentDescription = null,
                            tint = SLEEP_GOLD, modifier = Modifier.padding(10.dp)
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(sleepTr(language, "Маълумоти умумӣ", "Общая информация", "General guidance"),
                            color = SLEEP_NAVY_TEXT, fontWeight = FontWeight.Bold)
                        Text(
                            when {
                                age in 6..12 -> sleepTr(language, "9–12 соат дар шабонарӯз", "9–12 часов в сутки", "9–12 hours per day")
                                age in 13..17 -> sleepTr(language, "8–10 соат дар шабонарӯз", "8–10 часов в сутки", "8–10 hours per day")
                                age in 61..64 -> sleepTr(language, "7–9 соат", "7–9 часов", "7–9 hours")
                                age >= 65 -> sleepTr(language, "7–8 соат", "7–8 часов", "7–8 hours")
                                else -> sleepTr(language, "7 соат ё бештар", "7 часов или больше", "7 hours or more")
                            }, color = SLEEP_MUTED, fontSize = 11.sp
                        )
                    }

                }
                HorizontalDivider(color = SLEEP_BORDER)
                when {
                    sdkStatus != HealthConnectClient.SDK_AVAILABLE -> {
                        Text(
                            sleepTr(language,
                                "Health Connect дастрас нест. Онро дар телефон насб ё навсозӣ кун ва Samsung Health-ро низ навсозӣ намо.",
                                "Health Connect недоступен. Установи или обнови его на телефоне и обнови Samsung Health.",
                                "Health Connect is unavailable. Install or update it on your phone and update Samsung Health."),
                            color = SLEEP_MUTED, fontSize = 12.sp, lineHeight = 18.sp
                        )
                    }
                    !permissionGranted -> {
                        Text(
                            sleepTr(language,
                                "Барои хондани давомнокии хоб иҷозати READ_SLEEP лозим аст. SHAHRVAND танҳо сабтҳоро мехонад.",
                                "Для чтения продолжительности сна нужно разрешение READ_SLEEP. SHAHRVAND только читает записи.",
                                "The READ_SLEEP permission is needed to read sleep duration. SHAHRVAND only reads records."),
                            color = SLEEP_MUTED, fontSize = 12.sp, lineHeight = 18.sp
                        )
                        Button(onClick = { permissionLauncher.launch(SleepHealthConnectRepository.permissions) },
                            modifier = Modifier.fillMaxWidth()) {
                            Text(sleepTr(language, "Пайваст кардани хоб", "Подключить сон", "Connect sleep"))
                        }
                    }
                    else -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(sleepTr(language, "Health Connect пайваст аст", "Health Connect подключён", "Health Connect connected"),
                                color = SLEEP_GREEN, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                                modifier = Modifier.weight(1f))
                            OutlinedButton(onClick = { refreshCounter++ }) {
                                androidx.compose.material3.Icon(Icons.Filled.Refresh, contentDescription = null)
                                Spacer(Modifier.width(5.dp))
                                Text(sleepTr(language, "Навсозӣ", "Обновить", "Refresh"), fontSize = 11.sp)
                            }
                        }
                        if (loading) {
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                        } else if (nights.isEmpty()) {
                            Text(
                                sleepTr(language,
                                    "Сабт ёфт нашуд. Дар барномаи сабти хоб мубодила бо Health Connect-ро санҷед ва навсозӣ кунед.",
                                    "Записей нет. Проверьте передачу данных в Health Connect в приложении для сна, затем обновите экран.",
                                    "No records found. Check Health Connect sharing in your sleep app, then refresh."),
                                color = SLEEP_MUTED, fontSize = 12.sp, lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }

        if (error.isNotBlank()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = LocalShahrvandPalette.current.dangerSurface),
                border = BorderStroke(1.dp, LocalShahrvandPalette.current.border),
                shape = RoundedCornerShape(19.dp)
            ) {
                Text(error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp,
                    modifier = Modifier.padding(14.dp))
            }
        }

        if (permissionGranted && latest != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = LocalShahrvandPalette.current.surface.copy(alpha = 0.98f)),
                border = BorderStroke(1.dp, LocalShahrvandPalette.current.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(sleepTr(language, "САБТИ ОХИРИН", "ПОСЛЕДНЯЯ ЗАПИСЬ", "LATEST SLEEP RECORD"),
                        color = SLEEP_GOLD, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        latest.minutes.div(60).toString() + " " + sleepTr(language, "соат", "ч", "h") + " " +
                            (latest.minutes % 60).toString() + " " + sleepTr(language, "дақиқа", "мин", "min"),
                        color = SLEEP_NAVY, fontSize = 30.sp, fontWeight = FontWeight.Black
                    )
                    val dateLabel = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.getDefault()).format(latest.wakeDate)
                    val startLabel = DateTimeFormatter.ofPattern("HH:mm").withZone(SLEEP_ZONE).format(latest.start)
                    val endLabel = DateTimeFormatter.ofPattern("HH:mm").withZone(SLEEP_ZONE).format(latest.end)
                    Text(dateLabel + " · " + startLabel + " – " + endLabel, color = SLEEP_MUTED, fontSize = 12.sp)
                    Text(
                        sleepTr(language, "Манба: ", "Источник: ", "Source: ") +
                            if (latest.sourcePackage == "com.sec.android.app.shealth") "Samsung Health"
                            else latest.sourcePackage.substringAfterLast('.').ifBlank { "Health Connect" },
                        color = SLEEP_MUTED, fontSize = 10.sp
                    )
                    Text(
                        if (latest.hasStages)
                            sleepTr(language, "Марҳилаҳо дар манбаъ ҳастанд; ин ҷо фосилаи сабт нишон дода шудааст.", "Стадии есть в источнике; здесь показана длительность записи.", "Stages exist in the source; the recorded session interval is shown here.")
                        else
                            sleepTr(language, "Марҳилаҳо дастрас нестанд; вақти сессия истифода шуд.", "Стадии недоступны; использовано время сессии.", "Stages are unavailable; session duration is used."),
                        color = SLEEP_MUTED, fontSize = 10.sp
                    )
                    Text(recordingMethodLabel(language, latest.recordingMethod),
                        color = SLEEP_MUTED, fontSize = 11.sp, lineHeight = 16.sp)

                    if (latest.wakeDate == LocalDate.now(SLEEP_ZONE) &&
                        latest.minutes < HealthRules.sleepMinimum(age)) {
                        Text(sleepTr(language,
                            "Фосилаи сабти имрӯза аз тавсияи умумии синну сол кӯтоҳтар аст. Барои шаби оянда вақти мунтазами хобро интихоб кунед ва пеш аз хоб экранро канор гузоред.",
                            "Сегодняшний интервал записи короче общей возрастной рекомендации. Запланируйте привычное время сна и отложите экран перед сном.",
                            "Today's recorded interval is below the general age guideline. Aim for a regular bedtime tonight and put screens away before bed."),
                            color = SLEEP_MUTED)
                    }

                }
            }
        }

        if (permissionGranted && nights.isNotEmpty()) {
            SleepHistoryCard(language, nights.take(7))
        }

        if (permissionGranted) {
            Card(
                colors = CardDefaults.cardColors(containerColor = LocalShahrvandPalette.current.goldSurface),
                border = BorderStroke(1.dp, SLEEP_BORDER),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        sleepTr(language, "ЧӢ КОР КУНӢ, ТО ХОБ БЕҲТАР ШАВАД", "КАК УЛУЧШИТЬ СОН", "HOW TO IMPROVE YOUR SLEEP"),
                        color = SLEEP_NAVY_TEXT, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp
                    )
                    Text(
                        sleepTr(language,
                            "Ин одатҳо метавонанд ба истироҳат кумак кунанд. Сабти телефон ташхис нест:",
                            "Эти привычки могут помочь отдыху. Запись телефона не является диагнозом:",
                            "These habits may support rest. A device record is not a diagnosis:"
                        ), color = SLEEP_NAVY_TEXT, fontSize = 12.sp, lineHeight = 18.sp
                    )
                    val tips = when (language) {
                        "ru" -> listOf(
                            "Ложись и вставай примерно в одно время, включая выходные.",
                            "Не пей чай с кофеином, кофе и энергетики во второй половине дня.",

                            "За 30–60 минут до сна убери телефон и приглуши свет."
                        )
                        "en" -> listOf(
                            "Keep a consistent bedtime and wake time, including weekends.",
                            "Avoid caffeinated tea, coffee and energy drinks in the afternoon and evening.",

                            "Put the phone away and dim lights 30–60 minutes before bedtime."
                        )
                        else -> listOf(
                            "Ҳар рӯз, ҳатто рӯзҳои истироҳат, тақрибан дар як вақт хоб раву бедор шав.",
                            "Нимаи дуюми рӯз чойи сиёҳи сахт, қаҳва ва энергетик нанӯш.",

                            "30–60 дақиқа пеш аз хоб телефонро канор гузор ва чароғро кам кун."
                        )
                    }
                    tips.forEach { tip ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                            Text("•", color = SLEEP_GOLD, fontWeight = FontWeight.Black)
                            Text(tip, color = SLEEP_NAVY_TEXT, fontSize = 11.sp, lineHeight = 16.sp)
                        }
                    }
                    Text(
                        sleepTr(language,
                            "Ғизои махсусе нест, ки камхобиро ҷуброн кунад. Агар мушкили хоб чанд ҳафта давом кунад ё рӯзона сахт хоболуд бошӣ, ба духтур муроҷиат кун.",
                            "Нет продукта, который компенсирует недостаток сна. Если проблемы длятся несколько недель или есть сильная дневная сонливость, обратись к врачу.",
                            "No food can compensate for insufficient sleep. If sleep problems persist for weeks or you have severe daytime sleepiness, consult a clinician."
                        ), color = SLEEP_MUTED, fontSize = 10.sp, lineHeight = 15.sp
                    )
                }
            }
        }

        Text(
            sleepTr(language,
                "Маълумоти хоб метавонад дертар ба Health Connect ҳамоҳанг шавад. Баъди кушодани Samsung Health ин саҳифаро навсозӣ кун.",
                "Данные сна могут синхронизироваться с Health Connect с задержкой. После открытия Samsung Health обнови эту страницу.",
                "Sleep data may sync to Health Connect with a delay. After opening Samsung Health, refresh this page."
            ), color = SLEEP_MUTED, fontSize = 10.sp, lineHeight = 15.sp
        )
    }
}

@Composable
private fun SleepHistoryCard(language:String,nights:List<SleepNight>){
    val p=LocalShahrvandPalette.current
    Card(colors=CardDefaults.cardColors(containerColor=p.surface),modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(22.dp)){
        Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Text(sleepTr(language,"Сабтҳои охир","Последние записи","Recent records"),fontWeight=FontWeight.Bold,color=p.ink,fontSize=18.sp)
            Text(sleepTr(language,"То 7 сабти дастрас; шабҳои бе маълумот ҳисоб намешаванд. Ин ҳисобот ташхис нест.","До 7 доступных записей; ночи без данных не учитываются. Это не диагноз.","Up to 7 available records; missing nights are not counted. This is not a diagnosis."),color=p.muted,fontSize=12.sp)
            val max=nights.maxOfOrNull{it.minutes}?.coerceAtLeast(1) ?: 1L
            nights.asReversed().forEach{n->
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    Text(n.wakeDate.format(DateTimeFormatter.ofPattern("dd.MM")),fontSize=12.sp,color=p.muted,modifier=Modifier.width(44.dp))
                    LinearProgressIndicator(progress={n.minutes.toFloat()/max.toFloat()},modifier=Modifier.weight(1f),color=p.navyLight)
                    Text((n.minutes/60).toString()+":"+String.format(Locale.ROOT,"%02d",n.minutes%60),fontSize=12.sp,color=p.ink,modifier=Modifier.width(48.dp))
                }
            }
        }
    }
}
