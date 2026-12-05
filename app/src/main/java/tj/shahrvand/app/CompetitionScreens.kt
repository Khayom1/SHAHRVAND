package tj.shahrvand.app

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val C_Navy: Color @Composable get() = LocalShahrvandPalette.current.navyText
private val C_NavyText: Color @Composable get() = LocalShahrvandPalette.current.navyText
private val C_Gold: Color @Composable get() = LocalShahrvandPalette.current.gold
private val C_Green: Color @Composable get() = LocalShahrvandPalette.current.green
private val C_Muted: Color @Composable get() = LocalShahrvandPalette.current.muted
private val C_Border: Color @Composable get() = LocalShahrvandPalette.current.border

data class WeeklyTask(
    val id: String, val weekday: Int, val titleTg: String, val titleRu: String, val titleEn: String,
    val descriptionTg: String, val descriptionRu: String, val descriptionEn: String,
    val category: String, val icon: String, val xp: Int
) {
    fun title(l: String) = when(l) { "ru" -> titleRu; "en" -> titleEn; else -> titleTg }
    fun description(l: String) = when(l) { "ru" -> descriptionRu; "en" -> descriptionEn; else -> descriptionTg }
}
data class WeeklyData(val tasks: List<WeeklyTask>, val completed: Map<String, Int>, val today: LocalDate, val weekStart: LocalDate)
data class LeaderEntry(
    val rank: Int,
    val login: String,
    val xp: Int,
    val completed: Int,
    val isMe: Boolean,
    val achievementCodes: List<String> = emptyList()
)

data class AchievementSummary(
    val totalXp: Int,
    val verifiedTasks: Int,
    val progressFrom: Int,
    val nextThreshold: Int,
    val progress: Float,
    val unlockedCodes: List<String>
)

object SupabaseCompetitionRepository {
    private val base get() = BuildConfig.SUPABASE_URL.trimEnd('/')
    private val key get() = BuildConfig.SUPABASE_PUBLISHABLE_KEY
    private val zone = ZoneId.of("Asia/Dushanbe")
    private suspend fun call(path: String, method: String, token: String, body: JSONObject? = null): String = withContext(Dispatchers.IO) {
        var c: HttpURLConnection? = null
        try {
            c = (URL(base + path).openConnection() as HttpURLConnection).apply {
                requestMethod = method; connectTimeout = 12000; readTimeout = 15000
                setRequestProperty("apikey", key); setRequestProperty("Authorization", "Bearer " + token)
                setRequestProperty("Accept", "application/json")
                if (body != null) { doOutput = true; setRequestProperty("Content-Type", "application/json") }
            }
            if (body != null) c.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(body.toString()) }
            val code = c.responseCode
            val stream = if (code in 200..299) c.inputStream else c.errorStream
            val raw = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                val message = runCatching { JSONObject(raw).optString("message") }.getOrNull().orEmpty()
                val friendly = when {
                    message.contains("TASK_ALREADY_COMPLETED") -> "Ин вазифа аллакай иҷро шудааст."
                    message.contains("TASK_NOT_AVAILABLE_TODAY") -> "Ин вазифа имрӯз дастрас нест."
                    message.contains("AUTH_REQUIRED") -> "Сессия ба охир расид. Дубора ворид шавед."
                    message.contains("PROFILE_REQUIRED") -> "Профили корбар ёфт нашуд."
                    else -> message.takeIf { it.isNotBlank() } ?: "HTTP " + code
                }
                throw IllegalStateException(friendly)
            }
            raw
        } finally { c?.disconnect() }
    }
    suspend fun fetchWeek(token: String): WeeklyData {
        val today = LocalDate.now(zone)
        val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
        val a = JSONArray(call("/rest/v1/shahrvand_weekly_tasks?select=id,weekday,title_tg,title_ru,title_en,description_tg,description_ru,description_en,category,icon,xp&is_active=eq.true&order=weekday.asc,sort_order.asc", "GET", token))
        val tasks = buildList {
            for (i in 0 until a.length()) {
                val o = a.optJSONObject(i) ?: continue
                add(WeeklyTask(o.optString("id"),o.optInt("weekday"),o.optString("title_tg"),o.optString("title_ru"),o.optString("title_en"),
                    o.optString("description_tg"),o.optString("description_ru"),o.optString("description_en"),o.optString("category"),o.optString("icon"),o.optInt("xp")))
            }
        }
        val b = JSONArray(call("/rest/v1/shahrvand_weekly_completions?select=task_id,xp_awarded&week_start=eq." + monday, "GET", token))
        val completed = buildMap { for (i in 0 until b.length()) { val o=b.optJSONObject(i) ?: continue; put(o.optString("task_id"),o.optInt("xp_awarded")) } }
        return WeeklyData(tasks, completed, today, monday)
    }
    suspend fun complete(token: String, taskId: String): Int {
        val o = JSONObject(call("/rest/v1/rpc/shahrvand_complete_weekly_task","POST",token,JSONObject().put("p_task_id",taskId)))
        if (!o.optBoolean("ok")) throw IllegalStateException("Вазифа тасдиқ нашуд.")
        return o.optInt("xp_awarded")
    }
    suspend fun dailyQuiz(token: String): JSONObject =
        JSONObject(call("/rest/v1/rpc/shahrvand_get_daily_quiz", "POST", token, JSONObject()))
    suspend fun submitDailyQuiz(token: String, id: String, option: Int): JSONObject =
        JSONObject(call("/rest/v1/rpc/shahrvand_submit_daily_quiz", "POST", token,
            JSONObject().put("p_task_id", id).put("p_option", option)))

    suspend fun myAchievements(token: String): AchievementSummary {
        val raw = call("/rest/v1/rpc/shahrvand_get_my_achievements", "POST", token, JSONObject())
        val result = JSONObject(raw)
        val array = result.optJSONArray("achievements")
        val codes = buildList {
            if (array != null) for (i in 0 until array.length()) {
                val code = array.optJSONObject(i)?.optString("code").orEmpty()
                if (code.isNotBlank()) add(code)
            }
        }
        return AchievementSummary(
            totalXp = result.optInt("total_xp"),
            verifiedTasks = result.optInt("verified_tasks"),
            progressFrom = result.optInt("progress_from"),
            nextThreshold = result.optInt("next_threshold"),
            progress = result.optDouble("progress").toFloat().coerceIn(0f, 1f),
            unlockedCodes = codes
        )
    }
}

private fun cTr(l:String,t:String,r:String,e:String)=when(l){"ru"->r;"en"->e;else->t}
private fun cBand(l:String,b:String)=when(b){"7_12"->cTr(l,"7–12 сола","7–12 лет","Ages 7–12");"13_17"->cTr(l,"13–17 сола","13–17 лет","Ages 13–17");else->cTr(l,"18+ сола","18+ лет","Ages 18+")}

@Composable
fun WeeklyChallengesScreen(language:String,getAccessToken:suspend()->String) {
    var data by remember { mutableStateOf<WeeklyData?>(null) }
    var loading by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }
    val scope= rememberCoroutineScope()
    LaunchedEffect(refresh) {
        loading=true; error=""
        try { data=SupabaseCompetitionRepository.fetchWeek(getAccessToken()) }
        catch(e:Exception) { error=e.message ?: "Network error" }
        finally { loading=false }
    }
    Column(Modifier.fillMaxSize().shahrvandCanvas().padding(14.dp)) {
        Text(cTr(language,"Вазифаҳои ҳафтаина","Задания на неделю","Weekly challenges"),color=C_NavyText,fontSize=21.sp,fontWeight=FontWeight.Black)
        Text(cTr(language,"Ҳар рӯз 6 вазифа · 42 қадам дар як ҳафта","6 заданий в день · 42 шага за неделю","6 tasks per day · 42 steps per week"),color=C_Muted,fontSize=11.sp)
        Spacer(Modifier.height(10.dp))
        val d=data
        if(loading && d==null) Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){CircularProgressIndicator()}
        else if(d==null) { Text(error,color=LocalShahrvandPalette.current.danger); OutlinedButton(onClick={refresh++}){Text(cTr(language,"Аз нав кӯшиш кун","Повторить","Retry"))} }
        else {
            val todays=d.tasks.filter{it.weekday==d.today.dayOfWeek.value}
            val done=todays.count{d.completed.containsKey(it.id)}
            Card(
                colors=CardDefaults.cardColors(containerColor=LocalShahrvandPalette.current.surface.copy(alpha=0.98f)),
                border=BorderStroke(1.dp,LocalShahrvandPalette.current.border),
                elevation=CardDefaults.cardElevation(defaultElevation=1.dp),
                shape=RoundedCornerShape(21.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(cTr(language,"Пешрафти имрӯз","Прогресс сегодня","Today's progress"),fontWeight=FontWeight.Bold,color=C_NavyText)
                            Text(d.today.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))+" · "+done+"/6",fontSize=11.sp,color=C_Muted)
                        }
                        Text(d.completed.values.sum().toString()+" XP",fontWeight=FontWeight.Black,color=C_Gold,fontSize=19.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(progress={done/6f},modifier=Modifier.fillMaxWidth(),color=C_Green,trackColor=C_Border)
                    Text(cTr(language,"Холҳои вазифаҳоро сервер тасдиқ мекунад.","Очки заданий подтверждает сервер.","Task points are confirmed by the server."),fontSize=10.sp,color=C_Muted,modifier=Modifier.padding(top=5.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            if(error.isNotBlank()) Text(error,color=Color.Red,fontSize=11.sp)
            LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp),contentPadding=PaddingValues(bottom=18.dp)) {
                items((1..7).toList()) { day ->
                    val list=d.tasks.filter{it.weekday==day}
                    val isToday=day==d.today.dayOfWeek.value
                    val isPast=day<d.today.dayOfWeek.value
                    val dayDone=list.count{d.completed.containsKey(it.id)}
                    val namesT=listOf("Душанбе","Сешанбе","Чоршанбе","Панҷшанбе","Ҷумъа","Шанбе","Якшанбе")
                    val namesR=listOf("Понедельник","Вторник","Среда","Четверг","Пятница","Суббота","Воскресенье")
                    val namesE=listOf("Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday")
                    Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.padding(top=4.dp)) {
                        Text(cTr(language,namesT[day-1],namesR[day-1],namesE[day-1]),fontWeight=FontWeight.Bold,color=C_Navy,fontSize=14.sp)
                        Spacer(Modifier.weight(1f)); Text(dayDone.toString()+"/"+list.size,fontSize=11.sp,color=C_Muted)
                    }
                    list.forEach { task ->
                        val completed=d.completed.containsKey(task.id)
                        Card(
                            colors=CardDefaults.cardColors(containerColor=if(completed) LocalShahrvandPalette.current.successSurface else LocalShahrvandPalette.current.surface.copy(alpha=0.98f)),
                            border=BorderStroke(1.dp,if(completed) LocalShahrvandPalette.current.successBorder else LocalShahrvandPalette.current.border),
                            elevation=CardDefaults.cardElevation(defaultElevation=5.dp),
                            shape=RoundedCornerShape(19.dp)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(10.dp)) {
                                Row(verticalAlignment=Alignment.CenterVertically) {
                                    Text(task.icon,fontSize=21.sp); Spacer(Modifier.width(8.dp))
                                    Text(task.title(language),modifier=Modifier.weight(1f),fontSize=12.sp,fontWeight=FontWeight.Bold,color=C_Navy)
                                    Text("+"+task.xp+" XP",fontSize=11.sp,color=C_Gold,fontWeight=FontWeight.Bold)
                                }
                                Text(task.description(language),fontSize=11.sp,lineHeight=16.sp,color=C_Muted,modifier=Modifier.padding(top=4.dp))
                                if(completed) Text("✓ "+cTr(language,"Иҷро шуд","Выполнено","Completed")+" · +"+d.completed[task.id]+" XP",color=C_Green,fontSize=11.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=6.dp))
                                else if(isToday) Button(onClick={
                                    scope.launch { busy=task.id; error=""
                                        try { SupabaseCompetitionRepository.complete(getAccessToken(),task.id); refresh++ }
                                        catch(e:Exception){error=e.message ?: "Error"}
                                        finally{busy=null}
                                    }
                                },enabled=busy==null,modifier=Modifier.padding(top=6.dp).height(36.dp),shape=RoundedCornerShape(9.dp),contentPadding=PaddingValues(horizontal=12.dp)) {
                                    if(busy==task.id) CircularProgressIndicator(Modifier.size(15.dp),strokeWidth=2.dp)
                                    else Text(cTr(language,"Иҷро кардам","Выполнено","Mark complete"),fontSize=11.sp)
                                }
                                else Text(if(isPast)cTr(language,"Муҳлат гузашт","День завершён","Day ended") else cTr(language,"Дар рӯзи худ фаъол мешавад","Откроется в свой день","Unlocks on its day"),fontSize=10.sp,color=C_Muted,modifier=Modifier.padding(top=5.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PersonalProgressScreen(language:String,summary:AchievementSummary?,loading:Boolean,onRefresh:()->Unit) {
    Column(Modifier.fillMaxSize().shahrvandCanvas().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Text(cTr(language,"Рушди шахсӣ","Личный прогресс","Personal growth"),
            color=C_Navy,fontSize=24.sp,fontWeight=FontWeight.Black)
        Text(cTr(language,"Бо худи дирӯзаат рақобат кун, на бо дигарон.",
            "Сравнивай себя с собой вчерашним, а не с другими.",
            "Compare yourself with your past self, not with others."),
            color=C_Muted,fontSize=14.sp)
        Card(modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(20.dp),
            colors=CardDefaults.cardColors(containerColor=LocalShahrvandPalette.current.surface)) {
            Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Text(cTr(language,"Натиҷаҳои шахсии сервер","Личные результаты сервера","Your server results"),
                    color=C_Navy,fontWeight=FontWeight.Bold,fontSize=17.sp)
                if (summary != null) {
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                        Text("${summary.totalXp} XP",fontSize=26.sp,fontWeight=FontWeight.Black,color=C_Gold)
                        Text("${summary.verifiedTasks} "+cTr(language,"вазифа","заданий","tasks"),color=C_Navy,fontSize=15.sp)
                    }
                    Text(cTr(language,"Сатҳ","Уровень","Level")+" ${ProgressRules.levelFor(summary.totalXp)}",color=C_Navy)
                    LinearProgressIndicator(progress={ProgressRules.levelProgress(summary.totalXp)},modifier=Modifier.fillMaxWidth(),color=C_Green)
                    if(summary.unlockedCodes.isNotEmpty()) {
                        Text(cTr(language,"Нишонҳо","Награды","Achievements"),color=C_Muted)
                        Text(summary.unlockedCodes.distinct().joinToString("  "){achievementSymbol(it)},fontSize=23.sp)
                    }
                } else {
                    Text(cTr(language,"Ҳоло натиҷаи дастрас нест.","Результаты пока недоступны.","Results are not available yet."),color=C_Muted)
                }
                OutlinedButton(onClick=onRefresh,enabled=!loading) {
                    Text(if(loading)cTr(language,"Боркунӣ…","Загрузка…","Loading…") else cTr(language,"Навсозӣ","Обновить","Refresh"))
                }
            }
        }
        listOf(
            cTr(language,"🎯  Ҳадафҳои ҳаррӯза","🎯  Ежедневные цели","🎯  Daily goals") to
                cTr(language,"Миссияҳоро аз саҳифаи асосӣ интихоб кун.","Выбирай задания на главной странице.","Choose missions on the home screen."),
            cTr(language,"🏅  Дастовардҳои шахсӣ","🏅  Личные достижения","🏅  Personal achievements") to
                cTr(language,"Холҳо ва нишонҳо барои пешрафти худат мебошанд.","Очки и награды отражают твой прогресс.","Points and badges reflect your own progress."),
            cTr(language,"🔒  Махфият","🔒  Конфиденциальность","🔒  Privacy") to
                cTr(language,"Рӯйхати умумии рейтинг муваққатан ғайрифаъол аст. Хоб ва саломатӣ набояд рақобат бошанд.",
                    "Общий рейтинг временно отключён. Сон и здоровье не должны быть соревнованием.",
                    "Public rankings are temporarily disabled. Sleep and health should not be a competition.")
        ).forEach { (heading, body) ->
            Card(modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(18.dp),
                colors=CardDefaults.cardColors(containerColor=LocalShahrvandPalette.current.surface)) {
                Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text(heading,color=C_Navy,fontWeight=FontWeight.Bold,fontSize=16.sp)
                    Text(body,color=C_Muted,fontSize=13.sp)
                }
            }
        }
    }
}

private fun achievementSymbol(code: String): String = when(code) {
    "app_entry" -> "🌟"
    "first_task" -> "⚡"
    "steady_10" -> "🛡️"
    "dedicated_25" -> "💠"
    "expert_50" -> "🏆"
    "legend_100" -> "👑"
    else -> "🏅"
}

@Composable
fun DailyKnowledgeCard(language: String, day: String, getAccessToken: suspend () -> String) {
    var quiz by remember(day) { mutableStateOf<JSONObject?>(null) }
    var selected by remember(day) { mutableIntStateOf(-1) }
    var loading by remember(day) { mutableStateOf(true) }
    var error by remember(day) { mutableStateOf(false) }
    var refresh by remember(day) { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    fun localized(value: JSONObject?): String =
        value?.optString(language)?.takeIf { it.isNotBlank() } ?: value?.optString("tg").orEmpty()
    LaunchedEffect(day, refresh) {
        loading = true; error = false
        try { quiz = SupabaseCompetitionRepository.dailyQuiz(getAccessToken()) }
        catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (_: Exception) { error = true }
        finally { loading = false }
    }
    Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LocalShahrvandPalette.current.surface),
        border = BorderStroke(1.dp, LocalShahrvandPalette.current.border)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(cTr(language, "Саволи рӯз", "Вопрос дня", "Question of the day"),
                fontWeight = FontWeight.Bold, fontSize = 18.sp, color = C_NavyText)
            Text(cTr(language, "Як ҷавоб · 10 XP барои ҷавоби дуруст · бе рейтинг",
                "Одна попытка · 10 XP за верный ответ · без рейтинга",
                "One attempt · 10 XP for a correct answer · no ranking"), color = C_Muted, fontSize = 12.sp)
            val q = quiz
            if (q != null) {
                Text(localized(q.optJSONObject("question")), fontWeight = FontWeight.SemiBold, color = C_NavyText)
                val answered = q.optBoolean("answered")
                val allOptions = q.optJSONObject("options")
                val options = allOptions?.optJSONArray(language) ?: allOptions?.optJSONArray("tg")
                for (i in 0 until (options?.length() ?: 0)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = (if (answered) q.optInt("selected", -1) else selected) == i,
                            enabled = !answered && !loading, onClick = { selected = i })
                        Text(options?.optString(i).orEmpty(), modifier = Modifier.weight(1f), color = C_NavyText)
                    }
                }
                if (answered) {
                    Text(if (q.optBoolean("correct")) cTr(language,"Дуруст! +10 XP","Верно! +10 XP","Correct! +10 XP")
                        else cTr(language,"Имрӯз XP нест. Аз шарҳ омӯз.","Сегодня без XP. Изучи объяснение.","No XP today. Learn from the explanation."),
                        color = C_NavyText, fontWeight = FontWeight.Bold)
                    Text(localized(q.optJSONObject("explanation")), color = C_Muted)
                } else {
                    Button(enabled = selected in 0..2 && !loading, onClick = {
                        scope.launch {
                            loading = true; error = false
                            try { quiz = SupabaseCompetitionRepository.submitDailyQuiz(getAccessToken(), q.optString("id"), selected) }
                            catch (e: kotlinx.coroutines.CancellationException) { throw e }
                            catch (_: Exception) { error = true }
                            finally { loading = false }
                        }
                    }) { Text(cTr(language,"Санҷидани ҷавоб","Проверить ответ","Check answer")) }
                }
            }
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (error) {
                Text(cTr(language,"Савол дастрас нест. Амалҳои шахсӣ офлайн кор мекунанд.","Вопрос недоступен. Личные дела работают офлайн.","Question unavailable. Personal habits work offline."), color = C_Muted)
                OutlinedButton(onClick = { refresh++ }) { Text(cTr(language,"Аз нав","Повторить","Retry")) }
            }
        }
    }
}
