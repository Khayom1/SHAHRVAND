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

private val C_Navy: Color @Composable get() = LocalShahrvandPalette.current.navyText
private val C_NavyText: Color @Composable get() = LocalShahrvandPalette.current.navyText
private val C_Gold: Color @Composable get() = LocalShahrvandPalette.current.gold
private val C_Green: Color @Composable get() = LocalShahrvandPalette.current.green
private val C_Muted: Color @Composable get() = LocalShahrvandPalette.current.muted
private val C_Border: Color @Composable get() = LocalShahrvandPalette.current.border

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
    private suspend fun call(path: String, method: String, token: String, body: JSONObject? = null): String = withContext(Dispatchers.IO) {
        var c: HttpURLConnection? = null
        try {
            c = (URL(base + path).openConnection() as HttpURLConnection).apply {
                requestMethod = method; connectTimeout = 12000; readTimeout = 15000
                setRequestProperty("apikey", key); setRequestProperty("Authorization", "Bearer " + token)
                setRequestProperty("Accept", "application/json")
                if (body != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                }
            }
            if (body != null) c.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(body.toString()) }
            val code = c.responseCode
            val stream = if (code in 200..299) c.inputStream else c.errorStream
            val raw = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                val message = runCatching { JSONObject(raw).optString("message") }.getOrNull().orEmpty()
                val friendly = when {
                    message.contains("AUTH_REQUIRED") -> "Сессия ба охир расид. Дубора ворид шавед."
                    message.contains("PROFILE_REQUIRED") -> "Профили корбар ёфт нашуд."
                    else -> message.takeIf { it.isNotBlank() } ?: "HTTP " + code
                }
                throw IllegalStateException(friendly)
            }
            raw
        } finally { c?.disconnect() }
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
                cTr(language,"Рейтинги оммавӣ вуҷуд надорад. Хоб ва саломатӣ набояд рақобат бошанд.",
                    "Публичного рейтинга нет. Сон и здоровье не должны быть соревнованием.",
                    "There are no public rankings. Sleep and health should not be a competition.")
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
