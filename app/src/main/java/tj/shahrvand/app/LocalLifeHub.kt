package tj.shahrvand.app

import android.app.DatePickerDialog
import android.content.Context
import android.content.SharedPreferences
import android.content.Intent
import android.provider.CalendarContract
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

internal fun lt(l:String,t:String,r:String,e:String)=when(l){"ru"->r;"en"->e;else->t}

internal fun localToolsPrefs(context:Context, userId:String?):SharedPreferences =
    context.getSharedPreferences("shahrvand_tools_"+(userId?.takeIf{it.isNotBlank()} ?: "guest"),Context.MODE_PRIVATE)

private data class LocalItem(
    val id: String,
    val title: String,
    val done: Boolean = false,
    val price: String = "",
    val due: LocalDate? = null,
    val priority: Boolean = false
)
private fun loadItems(p:SharedPreferences,key:String):List<LocalItem> = runCatching {
    val array=JSONArray(p.getString(key,"[]") ?: "[]")
    buildList {
        for(i in 0 until array.length().coerceAtMost(100)){
            val o=array.optJSONObject(i) ?: continue
            val id=o.optString("id")
            val title=o.optString("title").take(120)
            if (id.isNotBlank() && title.isNotBlank()) {
                add(LocalItem(id, title, o.optBoolean("done"), o.optString("price"),
                    LocalToolRules.parsePlannerDate(o.optString("due")), o.optBoolean("priority")))
            }
        }
    }
}.getOrDefault(emptyList())
private fun saveItems(p:SharedPreferences,key:String,items:List<LocalItem>){
    val array=JSONArray()
    items.forEach { item ->
        array.put(JSONObject().put("id", item.id).put("title", item.title).put("done", item.done)
            .put("price", item.price).put("due", item.due?.toString()).put("priority", item.priority))
    }
    p.edit().putString(key,array.toString()).apply()
}

@Composable
internal fun LocalLifeHub(
    language: String,
    prefs: SharedPreferences,
    onBack: () -> Unit,
    onSleep: (() -> Unit)? = null,
    initialPage: String = "home"
) {
    var page by rememberSaveable { mutableStateOf(initialPage) }
    BackHandler { if(page=="home") onBack() else page="home" }
    val palette=LocalShahrvandPalette.current
    Column(Modifier.fillMaxSize().shahrvandCanvas().padding(horizontal=16.dp,vertical=10.dp)){
        Row(verticalAlignment=Alignment.CenterVertically){
            TextButton(onClick={if(page=="home")onBack() else page="home"}) {Text("‹ "+lt(language,"Бозгашт","Назад","Back"))}
            Spacer(Modifier.weight(1f))
            Text(lt(language,"ОФЛАЙН","ОФЛАЙН","OFFLINE"),fontSize=10.sp,color=palette.muted,fontWeight=FontWeight.Bold)
        }
        when(page){
            "plan" -> LocalListScreen(language,prefs,false)
            "shop" -> LocalListScreen(language,prefs,true)
            "focus" -> LocalFocusScreen(language)
            "compare" -> UnitPriceScreen(language)
            "calendar" -> CalendarHandoffScreen(language)
            "wellbeing" -> LocalWellbeingScreen(language,onSleep)
            "guides" -> EverydayGuidesScreen(language)
            else -> {
                var clear by remember{mutableStateOf(false)}
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
                    Text(lt(language,"Рӯзгори ман","Мой день","My everyday life"),fontSize=28.sp,fontWeight=FontWeight.Bold,color=palette.ink)
                    Text(lt(language,"Корҳои воқеӣ, бе интернет ва бе рақобат.","Практические дела без интернета и соревнований.","Practical tools without internet or competition."),color=palette.muted)
                    LocalToolCard("🗓",lt(language,"Нақшаи рӯз ва ҳафта","План дня и недели","Day and week planner"),lt(language,"Рӯйхати корҳо бо сана ва афзалият.","Список дел со сроками и приоритетами.","Organize tasks by date and priority.")){page="plan"}
                    LocalToolCard("🛒",lt(language,"Рӯйхати харид","Список покупок","Shopping list"),lt(language,"Маблағи тахминӣ бо сомонӣ ва муқоиса бо буҷа.","Примерная сумма в сомони и сравнение с бюджетом.","Estimated total in somoni and budget comparison.")){page="shop"}
                    LocalToolCard("⚖️",lt(language,"Муқоисаи нарх","Сравнение цен","Unit price comparison"),lt(language,"Ду нархро барои як воҳиди баробар муқоиса кун.","Сравни стоимость одинаковой единицы товара.","Compare prices per equal unit.")){page="compare"}
                    LocalToolCard("📅",lt(language,"Вохӯрӣ ва муҳлат","Встреча и срок","Appointments and deadlines"),lt(language,"Рӯйдодро дар тақвими телефон кушо ва худат сабт кун.","Открой событие в календаре и сохрани его сам.","Open an event in your calendar and save it yourself.")){page="calendar"}
                    LocalToolCard("⏳",lt(language,"Вақти диққат","Время концентрации","Focus time"),lt(language,"Таймери ихтиёрӣ барои дарс ё кори ором.","Добровольный таймер для учёбы или спокойной работы.","An optional timer for study or calm work.")){page="focus"}
                    LocalToolCard("🌿",lt(language,"Саломатӣ ва истироҳат","Самочувствие и отдых","Wellbeing and rest"),lt(language,"Маслиҳатҳои одии рӯзгор, бе хол ва ташхис.","Простые советы без баллов и диагнозов.","Gentle everyday guidance, no scores or diagnoses.")){page="wellbeing"}
                    LocalToolCard("📖", lt(language, "Дониши рӯзгор", "Практические памятки", "Everyday guides"),
                        lt(language, "Буҷа, амнияти рақамӣ ва омодагӣ ба фаслҳо.",
                            "Бюджет, цифровая безопасность и подготовка к сезону.",
                            "Budgeting, digital safety and seasonal planning.")) { page = "guides" }
                    Text(lt(language,"Нақшаҳо ва харидҳо дар хотираи хусусии ҳамин телефон мемонанд. Маълумот ҳамоҳанг намешавад. Дар телефони муштарак маълумоти ҳассос нанависед.","Планы и покупки остаются в приватной памяти телефона, без синхронизации. Не записывайте чувствительные данные на общем устройстве.","Plans and shopping lists stay in private device storage, without sync. Avoid sensitive entries on shared devices."),fontSize=12.sp,color=palette.muted)
                    OutlinedButton(onClick={clear=true}){Text(lt(language,"Пок кардани маълумоти маҳаллӣ","Очистить локальные данные","Clear local data"))}
                    if(clear) AlertDialog(onDismissRequest={clear=false},title={Text(lt(language,"Пок кунем?","Очистить?","Clear data?"))},
                        text={Text(lt(language,"Рӯйхати корҳо, харид ва буҷаи маҳаллӣ нест мешаванд.","Локальные дела, покупки и бюджет будут удалены.","Local tasks, shopping list and budget will be removed."))},
                        confirmButton={TextButton(onClick={prefs.edit().clear().apply();clear=false}){Text(lt(language,"Пок кардан","Очистить","Clear"))}},
                        dismissButton={TextButton(onClick={clear=false}){Text(lt(language,"Бекор","Отмена","Cancel"))}})
                }
            }
        }
    }
}
@Composable
private fun LocalToolCard(icon:String,title:String,description:String,onClick:()->Unit){
    val p=LocalShahrvandPalette.current
    Card(onClick=onClick,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(20.dp),
        colors=CardDefaults.cardColors(containerColor=p.surface)){
        Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
            Text(icon,fontSize=27.sp)
            Column(Modifier.weight(1f)){
                Text(title,fontWeight=FontWeight.Bold,fontSize=17.sp,color=p.ink)
                Text(description,color=p.muted,fontSize=12.sp)
            }
            Text("›",fontSize=24.sp,color=p.muted)
        }
    }
}
@Composable
private fun LocalListScreen(l:String,prefs:SharedPreferences,shopping:Boolean){
    val context = LocalContext.current
    val today = LocalDate.now(ZoneId.of("Asia/Dushanbe"))
    val key=if(shopping)"shopping" else "planner"
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val scope = rememberCoroutineScope()
    var filter by rememberSaveable { mutableStateOf("all") }
    var due by rememberSaveable { mutableStateOf<String?>(null) }
    var priority by rememberSaveable { mutableStateOf(false) }
    var entries by remember(prefs,key){mutableStateOf(loadItems(prefs,key))}
    var title by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("") }
    var budget by remember(prefs){mutableStateOf(prefs.getString("shopping_budget","") ?: "")}
    var error by remember{mutableStateOf(false)}
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    fun resetEditor() {
        editing = null
        title = ""
        price = ""
        due = null
        priority = false
        error = false
    }
    val visibleEntries = if (shopping) entries else entries
        .filter { LocalToolRules.matchesPlannerFilter(it.due, it.done, today, filter) }
        .sortedWith(compareBy<LocalItem> { it.done }
            .thenByDescending { it.priority }.thenBy { it.due ?: LocalDate.MAX })
    fun update(v:List<LocalItem>){entries=v;saveItems(prefs,key,v)}
    val p=LocalShahrvandPalette.current
    LazyColumn(Modifier.fillMaxSize().testTag("local-list"),state=listState,verticalArrangement=Arrangement.spacedBy(10.dp),contentPadding=PaddingValues(bottom=20.dp)){
        item{
            Text(if(shopping)lt(l,"Рӯйхати харид","Список покупок","Shopping list") else lt(l,"Нақшаи рӯз ва ҳафта","План дня и недели","Day and week planner"),fontSize=24.sp,fontWeight=FontWeight.Bold,color=p.ink)
            Text(if(shopping)lt(l,"Нархҳоро худат ворид мекунӣ. Инҳо нархи бозори зинда нестанд.","Цены вводишь сам. Это не текущие рыночные цены.","Enter your own prices; these are not live market prices.") else lt(l,"Корҳои худро илова кун. Рӯйхат то пок кардан нигоҳ дошта мешавад.","Добавь свои дела. Список сохраняется до удаления.","Add your own tasks. The list stays until you delete entries."),color=p.muted,fontSize=12.sp)
        }
        if (!shopping) item {
            val filters = listOf(
                "all" to lt(l, "Ҳама", "Все", "All"),
                "today" to lt(l, "Имрӯз", "Сегодня", "Today"),
                "week" to lt(l, "7 рӯз", "7 дней", "7 days")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                filters.forEach { (key, label) ->
                    FilterChip(selected = filter == key, onClick = { filter = key }, label = { Text(label) })
                }
            }
        }
        if(shopping)item{
            Card(colors=CardDefaults.cardColors(containerColor=p.surface),modifier=Modifier.fillMaxWidth()){
                Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
                    OutlinedTextField(budget,{budget=it.take(12);prefs.edit().putString("shopping_budget",budget).apply()},Modifier.fillMaxWidth(),singleLine=true,
                        label={Text(lt(l,"Буҷа (сомонӣ, ихтиёрӣ)","Бюджет (сомони, необязательно)","Budget (somoni, optional)"))},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),
                        isError=budget.isNotBlank() && LocalToolRules.money(budget)==null)
                    val total=LocalToolRules.total(entries.map{it.price})
                    val remaining=LocalToolRules.remaining(budget,entries.map{it.price})
                    Text(lt(l,"Ҷамъ (нархҳои воридшуда): ","Итого по введённым ценам: ","Total of entered prices: ")+total.toPlainString()+" TJS",fontWeight=FontWeight.Bold,color=p.ink)
                    if(remaining!=null)Text(lt(l,"Фарқи буҷа: ","Остаток бюджета: ","Budget difference: ")+remaining.toPlainString()+" TJS",color=p.ink)
                    val missing=entries.count{it.price.isBlank()}
                    if(missing>0)Text(lt(l,"Бе нарх: ","Без цены: ","Unpriced: ")+missing,color=p.muted,fontSize=12.sp)
                }
            }
        }
        item{
            OutlinedTextField(title, { title = it.take(120); error = false }, Modifier.fillMaxWidth(),
                singleLine = true, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                label = { Text(if (shopping) lt(l, "Маҳсулот", "Товар", "Item") else lt(l, "Кор", "Дело", "Task")) })
            if(shopping)OutlinedTextField(price,{price=it.take(12);error=false},Modifier.fillMaxWidth(),singleLine=true,label={Text(lt(l,"Нархи умумӣ (сомонӣ)","Общая цена (сомони)","Total price (somoni)"))},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),isError=price.isNotBlank() && LocalToolRules.money(price)==null)
            if (!shopping) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = {
                        val selected = due?.let(LocalDate::parse) ?: today
                        DatePickerDialog(context, { _, year, month, day ->
                            due = LocalDate.of(year, month + 1, day).toString()
                        }, selected.year, selected.monthValue - 1, selected.dayOfMonth).show()
                    }) { Text(due ?: lt(l, "Сана (ихтиёрӣ)", "Срок (необязательно)", "Due date (optional)")) }
                    if (due != null) TextButton(onClick = { due = null }) {
                        Text(lt(l, "Бе сана", "Без срока", "Clear date"))
                    }
                }
                Row(Modifier.selectable(selected = priority, onClick = { priority = !priority }, role = Role.Checkbox)
                    .heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = priority, onCheckedChange = null, modifier = Modifier.padding(end = 8.dp))
                    Text(lt(l, "Муҳим", "Важное", "Priority"))
                }
            }
            if(error)Text(lt(l,"Ном ва маблағи дурустро ворид кун. Ҳадди рӯйхат 100 адад.","Введи название и корректную сумму. Лимит — 100 записей.","Enter a name and valid amount. Limit: 100 entries."),color=MaterialTheme.colorScheme.error,fontSize=12.sp)
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                Button(onClick={
                    if(title.isBlank() || (shopping && price.isNotBlank() && LocalToolRules.money(price)==null) || (editing==null && entries.size>=100))error=true
                    else {
                        val edit=editing
                        val value = LocalItem(
                            edit ?: UUID.randomUUID().toString(), title.trim(),
                            entries.find { it.id == edit }?.done ?: false,
                            if (shopping) LocalToolRules.money(price)?.toPlainString().orEmpty() else "",
                            LocalToolRules.parsePlannerDate(due.orEmpty()), priority
                        )
                        update(if(edit==null)entries+value else entries.map{if(it.id==edit)value else it})
                        resetEditor()
                    }
                }){Text(if(editing==null)lt(l,"Илова кардан","Добавить","Add") else lt(l,"Сабт кардан","Сохранить","Save"))}
                if(editing!=null)TextButton(onClick=::resetEditor){Text(lt(l,"Бекор","Отмена","Cancel"))}
            }
            Text(lt(l,"Анҷомшуда: ","Выполнено: ","Completed: ")+entries.count{it.done}+"/"+entries.size,color=p.muted,fontSize=12.sp)
        }
        if (visibleEntries.isEmpty() && entries.isNotEmpty()) item {
            Text(lt(l, "Барои ин давра коре нест.", "На этот период дел нет.", "No tasks in this period."), color = p.muted)
        }
        items(visibleEntries,key={it.id}){entry->
            Card(colors=CardDefaults.cardColors(containerColor=p.surface),modifier=Modifier.fillMaxWidth()){
                Column(Modifier.padding(8.dp)){
                    Row(verticalAlignment=Alignment.CenterVertically){
                        Checkbox(checked=entry.done,onCheckedChange={done->update(entries.map{if(it.id==entry.id)it.copy(done=done) else it})},
                            modifier = Modifier.semantics { contentDescription = entry.title })
                        Column(Modifier.weight(1f)){
                            Text(entry.title,color=p.ink,fontWeight=FontWeight.Medium)
                            if(shopping && entry.price.isNotBlank())Text(entry.price+" TJS",color=p.muted,fontSize=12.sp)
                            if (entry.priority) Text(lt(l, "Муҳим", "Важное", "Priority"), color = p.navyText)
                            entry.due?.let { date ->
                                val overdue = !entry.done && date.isBefore(today)
                                val text = if (overdue) lt(l, "Муҳлат гузашт", "Просрочено", "Overdue") + " · " else ""
                                Text(text + date.toString(), color = if (overdue) p.danger else p.muted, fontSize = 12.sp)
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End){
                        TextButton(onClick = {
                            editing = entry.id
                            title = entry.title
                            price = entry.price
                            due = entry.due?.toString()
                            priority = entry.priority
                            error = false
                            scope.launch { listState.animateScrollToItem(0) }
                        }){Text(lt(l,"Тағйир","Изменить","Edit"))}
                        TextButton(onClick={update(entries.filter{it.id!=entry.id});if (editing == entry.id) resetEditor()}){Text(lt(l,"Нест кардан","Удалить","Delete"))}
                    }
                }
            }
        }
        if(entries.any{it.done})item{OutlinedButton(onClick={update(entries.filterNot{it.done});resetEditor()}){Text(lt(l,"Пок кардани анҷомшудаҳо","Убрать выполненные","Clear completed"))}}
    }
}
@Composable
internal fun PlannerTodayCard(language: String, prefs: SharedPreferences, today: LocalDate, onOpen: () -> Unit) {
    val pending = remember(prefs, today) {
        loadItems(prefs, "planner").filter { !it.done && it.due?.let { date -> date <= today } == true }
            .sortedWith(compareByDescending<LocalItem> { it.priority }.thenBy { it.due })
    }
    val palette = LocalShahrvandPalette.current
    Card(onClick = onOpen, modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = palette.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(lt(language, "Нақшаи имрӯз", "План на сегодня", "Today's plan"),
                color = palette.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            if (pending.isEmpty()) {
                Text(lt(language, "Кори муҳлатдор нест. Кори нав илова кунед.",
                    "Дел со сроком нет. Добавьте новое дело.", "No tasks due. Add a task."), color = palette.muted)
            } else {
                pending.take(3).forEach { entry ->
                    val marker = if (entry.priority) "★ " else ""
                    Text(marker + entry.title, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        color = palette.ink)
                }
                if (pending.size > 3) Text(lt(language, "Боз ", "Ещё ", "More: ") + (pending.size - 3),
                    color = palette.muted)
            }
            Text(lt(language, "Кушодани нақша", "Открыть план", "Open planner"), color = palette.navyText)
        }
    }
}

@Composable
private fun LocalFocusScreen(l:String){
    var minutes by remember{mutableIntStateOf(10)}
    var deadline by remember{mutableLongStateOf(0L)}
    var left by remember{mutableLongStateOf(600L)}
    var running by remember{mutableStateOf(false)}
    var finished by remember{mutableStateOf(false)}
    LaunchedEffect(running,deadline){
        while(running){
            left=((deadline-SystemClock.elapsedRealtime()+999)/1000).coerceAtLeast(0)
            if(left==0L){running=false;finished=true;break}
            delay(200)
        }
    }
    val p=LocalShahrvandPalette.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(16.dp),horizontalAlignment=Alignment.CenterHorizontally){
        Text(lt(l,"Вақти диққат","Время концентрации","Focus time"),fontSize=24.sp,fontWeight=FontWeight.Bold,color=p.ink)
        Text(lt(l,"Як кори ором интихоб кун. Ҳар вақт истодан мумкин аст. Таймер танҳо дар ҳамин саҳифа кор мекунад.","Выбери спокойное дело. Можно остановиться в любое время. Таймер работает на этой странице.","Choose a calm task. Stop whenever you like. Timer runs on this screen."),color=p.muted)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
            listOf(5,10,20).forEach{m->FilterChip(selected=minutes==m,enabled=!running,onClick={minutes=m;left=m*60L;finished=false},label={Text(m.toString()+" "+lt(l,"дақ","мин","min"))})}
        }
        Text(LocalToolRules.clock(left),fontSize=54.sp,fontWeight=FontWeight.Bold,color=p.ink)
        if(finished)Text(lt(l,"Вақт гузашт. Агар хоҳӣ, истироҳат кун.","Время вышло. При желании отдохни.","Time is up. Rest if you like."),color=p.muted)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Button(onClick={if(running)running=false else {if(left==0L)left=minutes*60L;finished=false;deadline=SystemClock.elapsedRealtime()+left*1000;running=true}}){Text(if(running)lt(l,"Таваққуф","Пауза","Pause") else lt(l,"Оғоз / идома","Старт / продолжить","Start / resume"))}
            OutlinedButton(onClick={running=false;left=minutes*60L;finished=false}){Text(lt(l,"Аз нав","Сброс","Reset"))}
        }
    }
}
@Composable
private fun LocalWellbeingScreen(l:String,onSleep:(()->Unit)?){
    val p=LocalShahrvandPalette.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
        Text(lt(l,"Саломатӣ ва истироҳат","Самочувствие и отдых","Wellbeing and rest"),fontSize=24.sp,fontWeight=FontWeight.Bold,color=p.ink)
        Text(lt(l,"Ин бахш ташхиси тиббӣ намедиҳад, ҳолати саломатиро хол намедиҳад ва маълумоти ҳассосро сабт намекунад.","Раздел не ставит диагнозов, не оценивает здоровье баллами и не хранит чувствительные данные.","This section does not diagnose, score health or store sensitive information."),color=p.muted)
        val tips=listOf(
            Triple("🌙",lt(l,"Хоб ва истироҳат","Сон и отдых","Sleep and rest"),lt(l,"Барои истироҳат вақти муносиб ҷудо кун; рӯзи душворро бо холҳо ҷазо надеҳ.","Выдели время на отдых; трудный день не повод для штрафов.","Make time for rest; a difficult day is not a reason for penalties.")),
            Triple("🌿",lt(l,"Танаффуси ором","Спокойная пауза","Quiet break"),lt(l,"Агар хоҳӣ, барои лаҳзае аз экран дур шав, бароҳат нишин ё ба кори ором гузар.","При желании отойди от экрана, удобно сядь или займись спокойным делом.","If you like, step away from the screen, sit comfortably or choose a calm activity.")),
            Triple("🚰",lt(l,"Оби дастрас","Доступная вода","Water access"),lt(l,"Оби бехатарро дар дастрасӣ нигоҳ дор. Ҳадафи маҷбурии миқдор нест.","Держи безопасную питьевую воду под рукой. Обязательной нормы нет.","Keep safe drinking water available. No compulsory volume target.")),
            Triple("🤝",lt(l,"Дастгирӣ","Поддержка","Support"),lt(l,"Агар худро бад ҳис кунӣ ё нигаронӣ идома ёбад, бо шахси боэътимод ё мутахассиси тиббӣ суҳбат кун.","Если самочувствие плохое или тревога сохраняется, поговори с доверенным человеком или врачом.","If you feel unwell or worries persist, talk to a trusted person or clinician."))
        )
        tips.forEach{(icon,title,body)->Card(colors=CardDefaults.cardColors(containerColor=p.surface),modifier=Modifier.fillMaxWidth()){Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){Text(icon+"  "+title,fontWeight=FontWeight.Bold,color=p.ink);Text(body,color=p.muted,fontSize=13.sp)}}}
        if(onSleep!=null)Button(onClick=onSleep,modifier=Modifier.fillMaxWidth()){Text(lt(l,"Намоиши хоб дар телефон","Просмотр сна на устройстве","View sleep on device"))}
    }
}

@Composable
private fun UnitPriceScreen(l:String){
    var unit by remember{mutableStateOf("kg")}
    var aPrice by remember{mutableStateOf("")}
    var aSize by remember{mutableStateOf("")}
    var bPrice by remember{mutableStateOf("")}
    var bSize by remember{mutableStateOf("")}
    val a=LocalToolRules.unitPrice(aPrice,aSize)
    val b=LocalToolRules.unitPrice(bPrice,bSize)
    val p=LocalShahrvandPalette.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){
        Text(lt(l,"Муқоисаи нарх","Сравнение цен","Compare unit prices"),fontSize=24.sp,fontWeight=FontWeight.Bold,color=p.ink)
        Text(lt(l,"Миқдори ҳар ду маҳсулотро бо як воҳид ворид кун. Муқоиса танҳо аз рӯйи нарх аст, на сифат.","Введи количество обоих товаров в одинаковых единицах. Сравнивается цена, не качество.","Enter both quantities in the same units. This compares price, not quality."),color=p.muted)
        Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){
            listOf("kg","l","pc").forEach{u->FilterChip(selected=unit==u,onClick={unit=u},label={Text(when(u){"kg"->lt(l,"кг","кг","kg");"l"->lt(l,"литр","литр","L");else->lt(l,"адад","шт","item")})})}
        }
        @Composable fun fields(label:String,price:String,setPrice:(String)->Unit,size:String,setSize:(String)->Unit){
            Card(colors=CardDefaults.cardColors(containerColor=p.surface),modifier=Modifier.fillMaxWidth()){
                Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
                    Text(label,fontWeight=FontWeight.Bold,color=p.ink)
                    OutlinedTextField(price,{setPrice(it.take(12))},Modifier.fillMaxWidth(),singleLine=true,label={Text(lt(l,"Нарх (сомонӣ)","Цена (сомони)","Price (somoni)"))},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),isError=price.isNotBlank() && LocalToolRules.money(price)==null)
                    OutlinedTextField(size,{setSize(it.take(12))},Modifier.fillMaxWidth(),singleLine=true,label={Text(lt(l,"Миқдор","Количество","Quantity")+" ("+unit+")")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),isError=size.isNotBlank() && LocalToolRules.quantity(size)==null)
                }
            }
        }
        fields(lt(l,"Маҳсулоти A","Товар A","Product A"),aPrice,{aPrice=it},aSize,{aSize=it})
        fields(lt(l,"Маҳсулоти B","Товар B","Product B"),bPrice,{bPrice=it},bSize,{bSize=it})
        if(a!=null && b!=null){
            Card(colors=CardDefaults.cardColors(containerColor=p.surface),modifier=Modifier.fillMaxWidth()){
                Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
                    Text("A: "+a.toPlainString()+" TJS/"+unit,color=p.ink,fontWeight=FontWeight.Bold)
                    Text("B: "+b.toPlainString()+" TJS/"+unit,color=p.ink,fontWeight=FontWeight.Bold)
                    Text(when(LocalToolRules.compareUnitPrices(aPrice,aSize,bPrice,bSize)){
                        -1->lt(l,"A барои як воҳид арзонтар аст.","A дешевле за единицу.","A costs less per unit.")
                        1->lt(l,"B барои як воҳид арзонтар аст.","B дешевле за единицу.","B costs less per unit.")
                        else->lt(l,"Нархи як воҳид баробар аст.","Цена за единицу одинакова.","The unit prices are equal.")
                    },color=p.ink)
                    Text(lt(l,"Нархҳои нишоншуда то 4 рақами пас аз вергул гирд шудаанд.","Отображение округлено до 4 знаков.","Displayed prices are rounded to 4 decimal places."),fontSize=11.sp,color=p.muted)
                }
            }
        }
    }
}
@Composable
private fun CalendarHandoffScreen(l:String){
    val context=LocalContext.current
    val p=LocalShahrvandPalette.current
    var title by remember{mutableStateOf("")}
    var date by remember{mutableStateOf(java.time.LocalDate.now(ZoneId.of("Asia/Dushanbe")).toString())}
    var time by remember{mutableStateOf("09:00")}
    var error by remember{mutableStateOf("")}
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){
        Text(lt(l,"Вохӯрӣ ва муҳлат","Встреча и срок","Appointments and deadlines"),fontSize=24.sp,fontWeight=FontWeight.Bold,color=p.ink)
        Text(lt(l,"Барои дарс, вохӯрӣ, пардохт ё қабули духтур рӯйдод соз. SHAHRVAND тақвими туро намехонад. Барномаи тақвимро мекушояд; сабт ва ёдрасониро худат тасдиқ мекунӣ.","Создай событие для занятий, встречи, оплаты или приёма врача. SHAHRVAND не читает календарь. Откроется приложение календаря; ты сам подтверждаешь сохранение и напоминание.","Prepare a class, appointment, bill or meeting event. SHAHRVAND does not read your calendar. It opens your calendar app; you confirm saving and reminders."),color=p.muted)
        OutlinedTextField(title,{title=it.take(120);error=""},Modifier.fillMaxWidth(),singleLine=true,label={Text(lt(l,"Номи рӯйдод","Название события","Event title"))})
        OutlinedTextField(date,{date=it.take(10);error=""},Modifier.fillMaxWidth(),singleLine=true,label={Text(lt(l,"Сана (сол-моҳ-рӯз)","Дата (год-месяц-день)","Date (YYYY-MM-DD)"))})
        OutlinedTextField(time,{time=it.take(5);error=""},Modifier.fillMaxWidth(),singleLine=true,label={Text(lt(l,"Вақт (соат:дақиқа)","Время (часы:минуты)","Time (HH:MM)"))})
        Text(lt(l,"Минтақаи вақт: Душанбе (UTC+5). Маълумот баъди кушодан ба барномаи тақвим дода мешавад; он метавонад бо ҳисоби тақвим ҳамоҳанг шавад.","Часовой пояс: Душанбе (UTC+5). При открытии данные передаются календарю, который может их синхронизировать.","Time zone: Dushanbe (UTC+5). Opening transfers event details to the calendar, which may sync them."),fontSize=12.sp,color=p.muted)
        if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error)
        Button(onClick={
            val start=runCatching{LocalDateTime.parse(date+"T"+time,DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm").withResolverStyle(ResolverStyle.STRICT)).atZone(ZoneId.of("Asia/Dushanbe")).toInstant().toEpochMilli()}.getOrNull()
            if(title.isBlank() || start==null){error=lt(l,"Ном, сана ва вақтро дуруст ворид кун.","Введи корректное название, дату и время.","Enter a valid title, date and time.")}
            else try{
                context.startActivity(Intent(Intent.ACTION_INSERT,CalendarContract.Events.CONTENT_URI)
                    .putExtra(CalendarContract.Events.TITLE,title.trim())
                    .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME,start)
                    .putExtra(CalendarContract.EXTRA_EVENT_END_TIME,start+30*60*1000L)
                    .putExtra(CalendarContract.Events.EVENT_TIMEZONE,"Asia/Dushanbe"))
            }catch(_:Exception){error=lt(l,"Барномаи тақвими мувофиқ ёфт нашуд.","Подходящий календарь не найден.","No compatible calendar app was found.")}
        },modifier=Modifier.fillMaxWidth()){Text(lt(l,"Кушодан дар тақвим","Открыть в календаре","Open in calendar"))}
    }
}
