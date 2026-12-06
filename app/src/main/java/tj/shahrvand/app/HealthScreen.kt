package tj.shahrvand.app

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val healthZone = ZoneId.of("Asia/Dushanbe")

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HealthScreen(language: String, userId: String?, accountAge: Int?, today: LocalDate, onBack: () -> Unit) {
    val context = LocalContext.current
    val journal = remember(userId, context) { HealthJournal(context, userId) }
    var profile by remember(journal) { mutableStateOf(journal.profile()) }
    val age = accountAge ?: profile.age
    val adults = HealthRules.allowsCalories(age)
    var dateText by rememberSaveable { mutableStateOf<String?>(null) }
    val date = dateText?.let(LocalDate::parse)?.coerceAtMost(today) ?: today
    var entries by remember(journal, date) { mutableStateOf(journal.entries(date)) }
    var page by rememberSaveable { mutableStateOf("today") }
    var editId by rememberSaveable { mutableStateOf<String?>(null) }
    val editing = entries.firstOrNull { it.id == editId }
    var entryKind by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedFoodData by rememberSaveable { mutableStateOf<ArrayList<String>?>(null) }
    val selectedFood = selectedFoodData?.let { values ->
        FoodReference(values[0], values[1], values[2].toBigDecimalOrNull())
    }
    var clear by remember { mutableStateOf(false) }
    var recipes by remember(journal) { mutableStateOf(journal.recipes()) }
    var foods by remember { mutableStateOf<List<FoodReference>?>(null) }
    var catalogError by remember { mutableStateOf(false) }

    LaunchedEffect(page, language) {
        if (page != "food" || foods != null) return@LaunchedEffect
        try {
            foods = withContext(Dispatchers.IO) { readFoodReferences(context) }
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (_: Exception) {
            catalogError = true
        }
    }

    fun patch(next: List<HealthEntry>) {
        journal.save(date, next)
        entries = next
    }

    fun goBack() {
        if (page == "today") onBack() else page = "today"
    }
    BackHandler(onBack = ::goBack)

    Column(Modifier.fillMaxSize().shahrvandCanvas().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = ::goBack) { Text(lt(language, "Бозгашт", "Назад", "Back")) }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { page = "profile" }) { Text(lt(language, "Профил", "Профиль", "Profile")) }
        }
        when (page) {
            "profile" -> HealthProfileEditor(language, profile, accountAge) {
                journal.saveProfile(it, today)
                profile = it
                page = "today"
            }
            "sleep" -> SleepTrackingScreen(language, age ?: 18)
            "food" -> FoodJournalPage(language, adults, foods, catalogError, recipes,
                onSelect = { food ->
                    selectedFoodData = food?.let { arrayListOf(it.id, it.title(language), it.kcalPer100?.toPlainString().orEmpty()) }
                    entryKind = HealthKind.FOOD.name
                },
                onRecipe = { journal.saveRecipe(it); recipes = journal.recipes() })
            else -> {
                val water = entries.filter { it.kind == HealthKind.WATER }.sumOf { it.amount }
                val motion = entries.filter { it.kind in setOf(HealthKind.WALK, HealthKind.WORKOUT) }.sumOf { it.amount }
                val meals = entries.filter { it.kind == HealthKind.FOOD }
                val week = remember(today, entries, journal) {
                    (0L..6L).count { journal.entries(today.minusDays(it)).isNotEmpty() }
                }
                val weights = remember(journal, profile, adults) { if (adults) journal.recentWeights() else emptyList() }
                LazyColumn(Modifier.testTag("health-journal"), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                    item {
                        Text(lt(language, "Саломатӣ", "Здоровье", "Health"), style = MaterialTheme.typography.headlineLarge)
                        Text(lt(language, "Дафтари шахсӣ · дар ҳамин дастгоҳ", "Личный журнал · на этом устройстве",
                            "Private journal · on this device"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(onClick = { dateText = date.minusDays(1).toString() }) {
                                Text(lt(language, "Пеш", "Назад", "Previous"))
                            }
                            Text(if (date == today) lt(language, "Имрӯз", "Сегодня", "Today") else date.toString())
                            OutlinedButton(enabled = date < today, onClick = { dateText = date.plusDays(1).takeIf { it < today }?.toString() }) {
                                Text(lt(language, "Баъд", "Далее", "Next"))
                            }
                        }
                    }
                    item {
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(15.dp)) {
                                    Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(progress = { week / 7f }, modifier = Modifier.fillMaxSize())
                                        Text("$week/7", style = MaterialTheme.typography.labelMedium)
                                    }
                                    Text(lt(language, "Рӯзҳои дорои сабт дар 7 рӯзи охир", "Дни с записями за последние 7 дней",
                                        "Days with entries in the last 7 days"), modifier = Modifier.weight(1f))
                                }
                                if (week > 0) Text(if (week >= 3)
                                    lt(language, "Нишони шахсӣ · Дафтари ҳафта", "Личный значок · Дневник недели", "Personal badge · Weekly journal")
                                else lt(language, "Нишони шахсӣ · Сабти аввал", "Личный значок · Первая запись", "Personal badge · First entry"))
                                Text(lt(language, "Об", "Вода", "Water") + " · " + water.healthText() + " mL")
                                Text(lt(language, "Ҳаракати сабтшуда", "Записанная активность", "Logged activity") + " · " +
                                    motion.healthText() + " " + lt(language, "дақ", "мин", "min"))
                                Text(lt(language, "Сабтҳои ғизо", "Записи питания", "Food entries") + " · " + meals.size)
                                if (adults && meals.any { it.kcal != null }) {
                                    Text(meals.mapNotNull { it.kcal }.sumOf { it }.healthText() + " kcal · " +
                                        lt(language, "аз сабтҳои дорои маълумот", "по записям с данными", "from entries with energy data"))
                                }
                            }
                        }
                    }
                    item {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HealthKind.entries.forEach { kind ->
                                FilledTonalButton(onClick = {
                                    editId = null
                                    selectedFoodData = null
                                    if (kind == HealthKind.FOOD) page = "food" else entryKind = kind.name
                                }) { Text("+ " + kind.title(language)) }
                            }
                        }
                    }
                    item {
                        val sleep = entries.firstOrNull { it.kind == HealthKind.SLEEP }
                        if (age != null && sleep != null && sleep.amount < HealthRules.sleepMinimum(age).toBigDecimal()) {
                            Text(lt(language, "Фосилаи сабти хоб кӯтоҳ аст. Имшаб вақти мунтазами хобро интихоб кунед.",
                                "Записанный интервал сна короткий. Постарайтесь лечь в привычное время.",
                                "This recorded sleep interval is short. Aim for a regular bedtime tonight."))
                        }
                        if (age == null) Text(lt(language, "Барои маслиҳати мувофиқ синну солро дар профил интихоб кунед.",
                            "Укажите возраст в профиле для подходящих подсказок.", "Set your age in Profile for age-specific guidance."))
                        else Text(if (age < 18) lt(language, "Бозӣ, сайругашт ё рақсро мувофиқи шавқ интихоб кунед.",
                            "Выберите игру, прогулку или танцы по интересам.", "Pick active play, a walk or dancing you enjoy.")
                        else lt(language, "Роҳгардӣ ё машқи мувофиқи ҳолати худро интихоб кунед. Суръат ва танаффусро худатон танзим кунед.",
                            "Выберите прогулку или упражнения по самочувствию. Подберите удобный темп и паузы.",
                            "Choose walking or movement that feels appropriate. Set your own pace and breaks."))
                    }
                    if (adults) {
                        if (weights.isNotEmpty()) item {
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(lt(language, "Сабтҳои вазн", "Записи веса", "Weight entries"),
                                        style = MaterialTheme.typography.titleMedium)
                                    weights.forEach { (day, amount) -> Text("$day · ${amount.healthText()} kg") }
                                }
                            }
                        }
                        item { HealthStepsCard(language, date) }
                        item {
                            OutlinedButton(onClick = { page = "sleep" }) {
                                Text(lt(language, "Хоб аз Health Connect", "Сон из Health Connect", "Sleep from Health Connect"))
                            }
                        }
                    }
                    item { Text(lt(language, "Сабтҳои рӯз", "Записи за день", "Daily entries"), style = MaterialTheme.typography.titleLarge) }
                    if (entries.isEmpty()) item {
                        Text(lt(language, "Ҳанӯз сабте нест.", "Записей пока нет.", "No entries yet."))
                    }
                    items(entries.asReversed(), key = HealthEntry::id) { entry ->
                        val name = entry.label.ifBlank { entry.kind.title(language) }
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text(name, style = MaterialTheme.typography.titleMedium)
                                val unit = when (entry.kind) {
                                    HealthKind.WATER -> "mL"
                                    HealthKind.FOOD -> "g"
                                    else -> lt(language, "дақ", "мин", "min")
                                }
                                val amount = entry.amount.healthText() + " " + unit
                                val kcal = entry.kcal?.takeIf { adults }?.healthText()
                                Text(if (kcal == null) amount else "$amount · $kcal kcal")
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = { editId = entry.id; entryKind = entry.kind.name }) {
                                        Text(lt(language, "Тағйир", "Изменить", "Edit"))
                                    }
                                    TextButton(onClick = { patch(entries.filterNot { it.id == entry.id }) }) {
                                        Text(lt(language, "Нест кардан", "Удалить", "Delete"))
                                    }
                                }
                            }
                        }
                    }
                    item {
                        TextButton(onClick = { clear = true }) {
                            Text(lt(language, "Пок кардани дафтари саломатӣ", "Очистить журнал здоровья", "Clear health journal"))
                        }
                    }
                }
            }
        }
    }
    if (clear) AlertDialog(
        onDismissRequest = { clear = false },
        title = { Text(lt(language, "Ҳамаи сабтҳои саломатиро пок кунем?", "Очистить все данные здоровья?", "Clear all health data?")) },
        text = { Text(lt(language, "Профил, дорухатҳо ва таърихи маҳаллӣ пок мешаванд.", "Профиль, рецепты и местная история будут удалены.",
            "Your local profile, recipes and history will be removed.")) },
        confirmButton = { TextButton(onClick = {
            journal.clear(); entries = emptyList(); recipes = emptyList(); profile = journal.profile(); clear = false
        }) { Text(lt(language, "Пок кардан", "Очистить", "Clear")) } },
        dismissButton = { TextButton(onClick = { clear = false }) { Text(lt(language, "Бекор", "Отмена", "Cancel")) } }
    )
    entryKind?.let { kind ->
        val selectedKind = HealthKind.valueOf(kind)
        HealthEntryEditor(language, selectedKind, adults, editing, selectedFood, onClose = {
            entryKind = null; editId = null; selectedFoodData = null
        }) { entry ->
            patch(if (editing == null) entries + entry else entries.map { if (it.id == entry.id) entry else it })
            entryKind = null; editId = null; selectedFoodData = null
            page = "today"
        }
    }
}

private fun HealthKind.title(language: String) = when (this) {
    HealthKind.WATER -> lt(language, "Об", "Вода", "Water")
    HealthKind.WALK -> lt(language, "Роҳгардӣ", "Прогулка", "Walk")
    HealthKind.WORKOUT -> lt(language, "Машқ", "Тренировка", "Exercise")
    HealthKind.FOOD -> lt(language, "Ғизо", "Питание", "Food")
    HealthKind.SLEEP -> lt(language, "Хоб", "Сон", "Sleep")
}

@Composable
private fun HealthEntryEditor(language: String, kind: HealthKind, adults: Boolean, entry: HealthEntry?,
    food: FoodReference?, onClose: () -> Unit, onSave: (HealthEntry) -> Unit) {
    var amount by rememberSaveable { mutableStateOf(entry?.amount?.toPlainString().orEmpty()) }
    var label by rememberSaveable { mutableStateOf(entry?.label ?: food?.title(language).orEmpty()) }
    var kcal by rememberSaveable { mutableStateOf(entry?.kcalPer100?.toPlainString().orEmpty()) }
    var bedtime by rememberSaveable { mutableStateOf(entry?.label?.substringBefore("–")?.trim().orEmpty()) }
    var wakeup by rememberSaveable { mutableStateOf(entry?.label?.substringAfter("–")?.trim().orEmpty()) }
    val maximum = when (kind) {
        HealthKind.WATER -> 5000
        HealthKind.FOOD -> 10000
        else -> 1440
    }
    val value = if (kind == HealthKind.SLEEP) HealthRules.sleepMinutes(bedtime, wakeup)
        else HealthRules.amount(amount, maximum)
    val foodSource = entry?.source ?: food?.id.orEmpty()
    val referencedKcal = if (foodSource.isNotBlank()) (entry?.kcalPer100 ?: food?.kcalPer100) else null
    val manualDensity = kcal.trim().replace(',', '.').toBigDecimalOrNull()?.takeIf {
        it >= BigDecimal.ZERO && it <= BigDecimal(900) && it.scale() in 0..4 && kcal.length <= 8
    }
    AlertDialog(onDismissRequest = onClose, title = { Text(kind.title(language)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (kind in setOf(HealthKind.FOOD, HealthKind.WORKOUT))
                    OutlinedTextField(label, { label = it.take(100) }, label = { Text(lt(language, "Ном", "Название", "Name")) }, singleLine = true,
                        readOnly = kind == HealthKind.FOOD && foodSource.isNotBlank())
                val unit = when (kind) {
                    HealthKind.WATER -> lt(language, "Миллилитр", "Миллилитры", "Millilitres")
                    HealthKind.FOOD -> lt(language, "Грамм", "Граммы", "Grams")
                    else -> lt(language, "Дақиқа", "Минуты", "Minutes")
                }
                if (kind == HealthKind.SLEEP) {
                    OutlinedTextField(bedtime, { bedtime = it.take(5) }, singleLine = true,
                        label = { Text(lt(language, "Вақти хоб (23:00)", "Время сна (23:00)", "Bedtime (23:00)")) })
                    OutlinedTextField(wakeup, { wakeup = it.take(5) }, singleLine = true,
                        label = { Text(lt(language, "Вақти бедорӣ (07:00)", "Пробуждение (07:00)", "Wake time (07:00)")) })
                    Text(lt(language, "Сабт ба рӯзи бедорӣ тааллуқ дорад.", "Запись относится ко дню пробуждения.",
                        "The entry belongs to the wake-up date."))
                } else {
                    if (kind == HealthKind.WATER) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("150", "250", "500").forEach { preset ->
                            FilterChip(amount == preset, { amount = preset }, { Text("$preset mL") })
                        }
                    }
                    HealthNumberField(amount, { amount = it }, unit)
                }
                if (kind == HealthKind.FOOD && adults) {
                    if (foodSource.isBlank()) HealthNumberField(kcal, { kcal = it },
                        lt(language, "ккал / 100 г аз тамға (ихтиёрӣ)", "ккал / 100 г с этикетки (необязательно)", "Label kcal / 100 g (optional)"))
                    else if (referencedKcal != null) Text(referencedKcal.healthText() + " kcal / 100 g")
                }
            }
        }, confirmButton = { TextButton(enabled = value != null && (kind != HealthKind.FOOD || label.isNotBlank()) &&
            (kind != HealthKind.FOOD || !adults || kcal.isBlank() || foodSource.isNotBlank() || manualDensity != null),
            onClick = {
                val density = referencedKcal ?: if (adults && kind == HealthKind.FOOD) manualDensity else null
                val title = if (kind == HealthKind.SLEEP) "$bedtime – $wakeup" else label.trim()
                onSave(HealthEntry(entry?.id ?: UUID.randomUUID().toString(), kind, title,
                    requireNotNull(value), density, foodSource))
            }) { Text(lt(language, "Сабт", "Сохранить", "Save")) } },
        dismissButton = { TextButton(onClick = onClose) { Text(lt(language, "Бекор", "Отмена", "Cancel")) } })
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HealthProfileEditor(language: String, profile: HealthProfile, accountAge: Int?, onSave: (HealthProfile) -> Unit) {
    var age by rememberSaveable { mutableStateOf((accountAge ?: profile.age)?.toString().orEmpty()) }
    var sex by rememberSaveable { mutableStateOf(profile.sex) }
    var height by rememberSaveable { mutableStateOf(profile.height?.toPlainString().orEmpty()) }
    var weight by rememberSaveable { mutableStateOf(profile.weight?.toPlainString().orEmpty()) }
    val years = age.toIntOrNull()?.takeIf { it in 7..120 }
    val cm = HealthRules.amount(height, 260)
    val kg = HealthRules.amount(weight, 500)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(lt(language, "Профили саломатӣ", "Профиль здоровья", "Health profile"), style = MaterialTheme.typography.headlineMedium)
        Text(lt(language, "Ин маълумот дар ҳамин дастгоҳ мемонад. Синну сол барои интихоби маслиҳат истифода мешавад.",
            "Данные останутся на этом устройстве. Возраст используется для выбора подсказок.",
            "Data stays on this device. Age is used to select guidance."))
        HealthNumberField(age, { age = it.filter(Char::isDigit).take(3) },
            lt(language, "Синну сол (7–120)", "Возраст (7–120)", "Age (7–120)"), enabled = accountAge == null)
        val options = listOf("" to lt(language, "Бе ҷавоб", "Не указывать", "Unspecified"),
            "female" to lt(language, "Зан", "Женский", "Female"), "male" to lt(language, "Мард", "Мужской", "Male"))
        Text(lt(language, "Ҷинс (ихтиёрӣ)", "Пол (необязательно)", "Sex (optional)"))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { (id, text) -> FilterChip(sex == id, { sex = id }, { Text(text) }) }
        }
        HealthNumberField(height, { height = it }, lt(language, "Қад (см, ихтиёрӣ)", "Рост (см, необязательно)", "Height (cm, optional)"))
        HealthNumberField(weight, { weight = it }, lt(language, "Вазн (кг, ихтиёрӣ)", "Вес (кг, необязательно)", "Weight (kg, optional)"))
        Button(enabled = (accountAge != null || age.isBlank() || years != null) &&
            (height.isBlank() || cm != null) && (weight.isBlank() || kg != null),
            onClick = { onSave(HealthProfile(accountAge ?: years, sex, cm, kg)) }) {
            Text(lt(language, "Нигоҳ доштан", "Сохранить", "Save"))
        }
        if ((accountAge ?: years ?: 0) >= 19) {
            AdultEnergyEstimate(language, HealthProfile(accountAge ?: years, sex, cm, kg))
        }

    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdultEnergyEstimate(language: String, profile: HealthProfile) {
    var open by rememberSaveable { mutableStateOf(false) }
    var applicable by rememberSaveable { mutableStateOf(false) }
    var level by rememberSaveable { mutableStateOf<PhysicalActivityLevel?>(null) }
    OutlinedButton(onClick = { open = !open }) {
        Text(lt(language, "Тахмини энергия барои 19+", "Оценка энергии для 19+", "Energy estimate for ages 19+"))
    }
    if (!open) return
    Text(lt(language, "Тахмини умумии рӯзона барои нигоҳдории вазн аз рӯйи NASEM 2023.",
        "Ориентировочная суточная потребность для поддержания веса по NASEM 2023.",
        "An approximate daily maintenance estimate using NASEM 2023."))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(applicable, onCheckedChange = { applicable = it })
        Text(lt(language, "Муодилаи умумии калонсолон ба ман мувофиқ аст. Ҳомиладорӣ ва ширмаконӣ ҳисобкунии ҷудогона доранд.",
            "Мне подходит общая формула для взрослых. При беременности и грудном вскармливании применяются другие расчёты.",
            "The general adult equation applies to me. Pregnancy and breastfeeding use separate equations."))
    }
    if (applicable) {
        val labels = listOf(
            lt(language, "Камҳаракат", "Малоподвижный", "Inactive"),
            lt(language, "Каме фаъол", "Низкая активность", "Low active"),
            lt(language, "Фаъол", "Активный", "Active"),
            lt(language, "Хеле фаъол", "Очень активный", "Very active")
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PhysicalActivityLevel.entries.forEach { option ->
                FilterChip(level == option, { level = option }, { Text(labels[option.ordinal]) })
            }
        }
        level?.let { activity ->
            val estimate = HealthRules.estimatedEnergy(profile, activity)
            Text(if (estimate == null) lt(language, "Барои ҳисоб ҷинс, қад ва вазни мувофиқро ворид кунед.",
                "Для расчёта укажите пол, рост и вес в допустимом диапазоне.",
                "Enter sex, height and weight within the calculator range.")
            else "≈ " + ((estimate / 100.0).roundToInt() * 100) + " " +
                lt(language, "ккал дар рӯз", "ккал в день", "kcal per day"))
        }
    }
}

@Composable
internal fun HealthNumberField(value: String, update: (String) -> Unit, label: String, enabled: Boolean = true) {
    OutlinedTextField(value, { update(it.take(10)) }, label = { Text(label) }, enabled = enabled,
        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth())
}

@Composable
private fun HealthStepsCard(language: String, date: LocalDate) {
    val context = LocalContext.current
    val permission = HealthPermission.getReadPermission(StepsRecord::class)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var refresh by remember { mutableIntStateOf(0) }
    var count by remember(date) { mutableStateOf<Long?>(null) }
    var status by remember(date) { mutableStateOf("loading") }
    val launcher = rememberLauncherForActivityResult(PermissionController.createRequestPermissionResultContract()) { refresh++ }

    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) refresh++ }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(date, refresh) {
        count = null
        status = "loading"
        try {
            if (HealthConnectClient.getSdkStatus(context) != HealthConnectClient.SDK_AVAILABLE) {
                status = "unavailable"
                return@LaunchedEffect
            }
            val client = HealthConnectClient.getOrCreate(context)
            if (permission !in client.permissionController.getGrantedPermissions()) {
                status = "permission"
                return@LaunchedEffect
            }
            val start = date.atStartOfDay(healthZone).toInstant()
            val end = minOf(date.plusDays(1).atStartOfDay(healthZone).toInstant(), Instant.now())
            if (end > start) count = client.aggregate(AggregateRequest(
                setOf(StepsRecord.COUNT_TOTAL), TimeRangeFilter.between(start, end)
            ))[StepsRecord.COUNT_TOTAL]
            status = "ready"
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (_: Exception) {
            status = "error"
        }
    }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Text(lt(language, "Қадамҳо · Health Connect", "Шаги · Health Connect", "Steps · Health Connect"),
                style = MaterialTheme.typography.titleMedium)
            when (status) {
                "loading" -> LinearProgressIndicator(Modifier.fillMaxWidth())
                "permission" -> TextButton(onClick = { runCatching { launcher.launch(setOf(permission)) }
                    .onFailure { status = "error" } }) { Text(lt(language, "Иҷозати хондани қадамҳо", "Разрешить чтение шагов", "Allow step access")) }
                "ready" -> Text(count?.toString() ?: lt(language, "Сабте дастрас нест.", "Нет доступных записей.", "No records available."))
                "unavailable" -> Text(lt(language, "Health Connect дастрас нест.", "Health Connect недоступен.", "Health Connect is unavailable."))
                else -> Text(lt(language, "Хондани қадамҳо муваффақ нашуд.", "Не удалось прочитать шаги.", "Could not read steps."))
            }
            if (status != "loading" && status != "permission")
                TextButton(onClick = { refresh++ }) { Text(lt(language, "Навсозӣ", "Обновить", "Refresh")) }
        }
    }
}
