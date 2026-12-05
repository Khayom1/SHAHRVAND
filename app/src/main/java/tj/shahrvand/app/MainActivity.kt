package tj.shahrvand.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

private val Navy: Color @Composable get() = LocalShahrvandPalette.current.navy
private val NavyText: Color @Composable get() = LocalShahrvandPalette.current.navyText
private val NavyLight: Color @Composable get() = LocalShahrvandPalette.current.navyLight
private val Gold: Color @Composable get() = LocalShahrvandPalette.current.gold
private val Green: Color @Composable get() = LocalShahrvandPalette.current.green
private val Page: Color @Composable get() = LocalShahrvandPalette.current.background
private val Ink: Color @Composable get() = LocalShahrvandPalette.current.ink
private val Muted: Color @Composable get() = LocalShahrvandPalette.current.muted
private val BorderTone: Color @Composable get() = LocalShahrvandPalette.current.border
private const val PREFS_NAME = "shahrvand_v1"
private const val DAILY_TARGET = 3

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val preferences = remember {
                getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE)
            }
            var themeMode by remember {
                mutableStateOf(preferences.getString("theme_mode", "system") ?: "system")
            }
            DisposableEffect(preferences) {
                val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { shared, key ->
                    if (key == "theme_mode") {
                        themeMode = shared.getString("theme_mode", "system") ?: "system"
                    }
                }
                preferences.registerOnSharedPreferenceChangeListener(listener)
                onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
            }
            ShahrvandTheme(themeMode) { ShahrvandApp() }
        }
    }
}

private fun tr(lang: String, tg: String, ru: String, en: String): String = when (lang) {
    "ru" -> ru
    "en" -> en
    else -> tg
}

private fun ageBandLabel(lang: String, band: String): String = when (band) {
    "7_12" -> tr(lang, "7–12 сола", "7–12 лет", "Ages 7–12")
    "13_17" -> tr(lang, "13–17 сола", "13–17 лет", "Ages 13–17")
    else -> tr(lang, "18+ сола", "18+ лет", "Ages 18+")
}

data class Mission(
    val id: String,
    val titleTg: String,
    val titleRu: String,
    val titleEn: String,
    val descriptionTg: String,
    val descriptionRu: String,
    val descriptionEn: String,
    val category: String,
    val icon: String,
    val xp: Int,
    val minAge: Int = 7
) {
    fun title(lang: String) = tr(lang, titleTg, titleRu, titleEn)
    fun description(lang: String) = tr(lang, descriptionTg, descriptionRu, descriptionEn)
}

private val builtInMissions = listOf(
    Mission("v2_plan", "Се кори муҳим", "Три важных дела", "Three priorities", "Се кори воқеиро барои имрӯз навис. Якеашро аввал оғоз кун.", "Запиши три реальных дела и начни с одного.", "Write three realistic priorities and start one.", "wellbeing", "📝", 5),
    Mission("v2_learn", "10 дақиқа дониш", "10 минут знаний", "10 minutes of learning", "Матни дарсӣ ё китоби дастрасро хон ва як фикрашро бо суханони худ шарҳ деҳ.", "Прочитай доступный учебный текст или книгу и объясни одну мысль своими словами.", "Read an available study text or book and explain one idea in your own words.", "learning", "📚", 5),
    Mission("v2_help", "Ёрӣ бо розигӣ", "Помощь с согласия", "Help with consent", "Аз аҳли хона пурс, ки кадом кори сабуку бехатарро карда метавонӣ. Ёрӣ ихтиёрӣ аст.", "Спроси дома, какое лёгкое безопасное дело можно сделать. Помощь добровольна.", "Ask at home what small safe task would help. Helping is voluntary.", "kindness", "🤝", 5),
    Mission("v2_spend", "Хароҷоти имрӯз", "Расходы сегодня", "Today's spending", "Агар харид доштӣ, маблағашро барои худ қайд кун. Агар надоштӣ, ин вазифаро гузар.", "Если были покупки, запиши сумму для себя. Если нет, пропусти.", "If you made a purchase, note the amount privately. Otherwise skip.", "learning", "💰", 5),
    Mission("v2_digital", "Амнияти телефон", "Безопасность телефона", "Phone safety", "Як танзими махфият ё қулфи экранро санҷ. Рамзро ба касе надеҳ.", "Проверь настройку приватности или блокировку экрана. Не сообщай код.", "Review a privacy setting or screen lock. Never share your code.", "learning", "🔒", 5),
    Mission("v2_move", "Ҳаракати ихтиёрӣ", "Добровольное движение", "Optional movement", "Агар худро хуб ҳис мекунӣ, чанд дақиқа бо суръати бароҳат ҳаракат кун. Агар лозим бошад, нишаста ё дар хона; дард ё хастагӣ — сабаби гузаштан аст.", "Если самочувствие позволяет, несколько минут двигайся в удобном темпе, сидя или дома при необходимости. При боли или усталости пропусти.", "If you feel well, move comfortably for a few minutes, seated or indoors if needed. Skip if tired or in pain.", "wellbeing", "🌿", 5),
    Mission("v2_winter", "Омодагӣ ба рӯзи сард", "Подготовка к холоду", "Prepare for a cold day", "Пеш аз баромадан ҳолати роҳ ва либоси мувофиқро санҷ. Агар роҳ хатарнок бошад, вазифаро дар хона иҷро кун.", "Перед выходом проверь состояние дороги и одежду. Если путь опасен, оставайся дома.", "Before going out, check the route and suitable clothing. Stay indoors if travel is unsafe.", "wellbeing", "🧣", 5),
    Mission("v2_summer", "Нақша барои гармӣ", "План на жару", "Plan for heat", "Агар берун гарм бошад, вақти салқинро интихоб кун ва оби дастрас дошта бош. Агар лозим бошад, дар хона мон.", "Если жарко, выбери прохладное время и имей доступ к воде. При необходимости останься дома.", "If it's hot, choose a cooler time and have access to water. Stay indoors if needed.", "wellbeing", "☀️", 5),
    Mission("v2_community", "Муҳити тоза", "Чистое пространство", "Clean surroundings", "Ҷои шахсии худ ё кори сабуки хонагиро ба тартиб дарор. Ба партовҳои хатарнок ё асбоби барқ даст нарасон.", "Приведи в порядок личное место или выполни лёгкое домашнее дело. Не трогай опасные отходы и электроприборы.", "Tidy your own space or do a light household task. Do not touch hazardous waste or electrical equipment.", "community", "🧹", 5)
)

private fun categoryTitle(lang: String, category: String): String = when (category) {
    "learning" -> tr(lang, "Дониш", "Знания", "Learning")
    "kindness" -> tr(lang, "Некӣ", "Доброта", "Kindness")
    "nature" -> tr(lang, "Табиат", "Природа", "Nature")
    "community" -> tr(lang, "Ҷомеа", "Общество", "Community")
    else -> tr(lang, "Диққат", "Внимание", "Focus")
}

private fun safeNickname(raw: String): String =
    raw.trim().filter { it.isLetterOrDigit() || it.isWhitespace() || it == '_' || it == '-' }
        .replace(Regex("\\s+"), " ")
        .take(18)

@Composable
private fun ShahrvandApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE) }
    val tokenStorage = remember(context, prefs) { AuthTokenStorage(context, prefs) }
    val refreshCoordinator = remember { AuthSessionRefreshCoordinator<ShahrvandTokens>() }
    val scope = rememberCoroutineScope()

    var language by remember { mutableStateOf(prefs.getString("language", "tg") ?: "tg") }
    var ageBand by remember { mutableStateOf(prefs.getString("age_band", null)) }
    var accessToken by remember { mutableStateOf("") }
    var refreshToken by remember { mutableStateOf("") }
    var expiresAt by remember { mutableLongStateOf(0L) }
    var isAuthenticated by remember { mutableStateOf(false) }
    var guestMode by remember { mutableStateOf(false) }
    var tokenStorageReady by remember { mutableStateOf(false) }
    var authErrorMessage by remember { mutableStateOf("") }

    // Android Keystore access and encrypted preference I/O must not block first composition.
    LaunchedEffect(tokenStorage) {
        val result = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                // Access/refresh tokens belong to the project that issued them.
                // Never send a previous project's credentials to a new backend.
                if (prefs.getString("auth_backend_url", null) != BuildConfig.SUPABASE_URL) {
                    tokenStorage.clear()
                    check(prefs.edit()
                        .putBoolean("auth_signed_in", false)
                        .remove("auth_user_id")
                        .putString("auth_backend_url", BuildConfig.SUPABASE_URL)
                        .commit()) { "Could not reset the previous backend session" }
                    null
                } else {
                    tokenStorage.load()
                }
            }
        }
        val tokens = result.getOrNull()
        accessToken = tokens?.accessToken.orEmpty()
        refreshToken = tokens?.refreshToken.orEmpty()
        expiresAt = tokens?.expiresAt ?: 0L
        isAuthenticated = prefs.getBoolean("auth_signed_in", false) &&
            accessToken.isNotBlank() && refreshToken.isNotBlank()
        if (result.isFailure) {
            authErrorMessage = tr(
                language,
                "Сессияи ҳифзшударо кушода натавонистем. Лутфан дубора ворид шавед.",
                "Не удалось открыть защищённую сессию. Войдите снова.",
                "The protected session could not be opened. Please sign in again."
            )
        }
        tokenStorageReady = true
    }
    var authRetryCount by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    var nickname by remember { mutableStateOf(prefs.getString("nickname", "") ?: "") }
    var accountFirstName by remember { mutableStateOf(prefs.getString("first_name", "") ?: "") }
    var accountLastName by remember { mutableStateOf(prefs.getString("last_name", "") ?: "") }
    var accountAge by remember { mutableIntStateOf(prefs.getInt("account_age", 18)) }
    var accountLogin by remember { mutableStateOf(prefs.getString("login", "") ?: "") }
    var fontScale by remember { mutableFloatStateOf(prefs.getFloat("font_scale", 1.0f).coerceIn(0.90f, 1.15f)) }
    var fontFamilyChoice by remember { mutableStateOf(prefs.getString("font_family", "system") ?: "system") }
    var themeMode by remember { mutableStateOf(prefs.getString("theme_mode", "system") ?: "system") }
    val currentThemeIsDark = LocalShahrvandPalette.current.isDark
    var financeEntries by remember { mutableStateOf(emptyList<MoneyEntry>()) }
    var tab by remember { mutableIntStateOf(0) }
    var totalXp by remember { mutableIntStateOf(prefs.getInt("total_xp", 0)) }
    var totalCompleted by remember { mutableIntStateOf(0) }
    var achievementSummary by remember { mutableStateOf<AchievementSummary?>(null) }
    var achievementSummaryLoading by remember { mutableStateOf(true) }
    var missions by remember { mutableStateOf(builtInMissions) }
    var catalogStatus by remember { mutableStateOf("") }
    var isLoadingCatalog by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    var homeDestination by remember { mutableStateOf("dashboard") }
    var personalSection by remember { mutableStateOf("notes") }

    val baseDensity = LocalDensity.current
    val scaledDensity = remember(baseDensity, fontScale) {
        Density(baseDensity.density, baseDensity.fontScale * fontScale)
    }
    val appFontFamily = when (fontFamilyChoice) {
        "sans" -> FontFamily.SansSerif
        "serif" -> FontFamily.Serif
        else -> FontFamily.Default
    }

    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    var today by remember { mutableStateOf(ProgressRules.competitionDate().toString()) }
    val completedToday = remember {
        mutableStateListOf<String>().apply {
            addAll(prefs.getStringSet("completed_today", emptySet()) ?: emptySet())
        }
    }

    // Keep the Dushanbe day boundary current even while the app stays open.
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(ProgressRules.millisUntilNextCompetitionDay())
            today = ProgressRules.competitionDate().toString()
        }
    }
    DisposableEffect(lifecycle) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                today = ProgressRules.competitionDate().toString()
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(today) {
        val storedDay = prefs.getString("progress_day", "") ?: ""
        if (storedDay != today) {
            completedToday.clear()
            prefs.edit()
                .putString("progress_day", today)
                .putStringSet("completed_today", emptySet())
                .apply()
        } else {
            val savedIds = prefs.getStringSet("completed_today", emptySet()) ?: emptySet()
            completedToday.clear()
            completedToday.addAll(savedIds)
        }
    }

    suspend fun getValidAccessToken(): String {
        if (accessToken.isBlank() || refreshToken.isBlank()) {
            throw MissingAuthSessionException("Сессияи корбар ёфт нашуд. Дубора ворид шавед.")
        }
        refreshCoordinator.refreshIfNeeded(
            shouldRefresh = {
                expiresAt <= System.currentTimeMillis() / 1000L + 120L
            },
            refresh = {
                val currentRefreshToken = refreshToken
                if (currentRefreshToken.isBlank()) {
                    throw MissingAuthSessionException("Сессияи корбар ёфт нашуд. Дубора ворид шавед.")
                }
                SupabaseAuthRepository.refreshSession(currentRefreshToken).getOrThrow()
            },
            persist = { tokens ->
                tokenStorage.save(
                    AuthTokenSession(tokens.accessToken, tokens.refreshToken, tokens.expiresAt)
                )
                accessToken = tokens.accessToken
                refreshToken = tokens.refreshToken
                expiresAt = tokens.expiresAt
            }
        )
        return accessToken.takeIf { it.isNotBlank() }
            ?: throw MissingAuthSessionException("Сессияи корбар ёфт нашуд. Дубора ворид шавед.")
    }

    LaunchedEffect(authErrorMessage, isAuthenticated) {
        if (authErrorMessage.isNotBlank() && isAuthenticated) {
            val result = snackbarHostState.showSnackbar(
                message = authErrorMessage,
                actionLabel = tr(language, "Такрор", "Повторить", "Retry"),
                withDismissAction = true,
                duration = SnackbarDuration.Indefinite
            )
            if (result == SnackbarResult.ActionPerformed) {
                authErrorMessage = ""
                authRetryCount += 1
            } else {
                authErrorMessage = ""
            }
        }
    }

    LaunchedEffect(isAuthenticated, tab, authRetryCount) {
        if (isAuthenticated && tab != 3) {
            val token = try {
                getValidAccessToken()
            } catch (error: Exception) {
                achievementSummaryLoading = false
                if (AuthSessionFailurePolicy.shouldClearSession(error)) {
                    runCatching { tokenStorage.clear() }
                    prefs.edit().putBoolean("auth_signed_in", false)
                        .remove("access_token").remove("refresh_token").remove("session_expires_at").apply()
                    accessToken = ""
                    refreshToken = ""
                    expiresAt = 0L
                    isAuthenticated = false
                    authErrorMessage = ""
                } else {
                    authErrorMessage = tr(
                        language,
                        "Пайвастшавӣ муваққатан дастнорас аст. Маълумоти маҳаллӣ нигоҳ дошта шуд; дубора кӯшиш кунед.",
                        "Соединение временно недоступно. Локальные данные сохранены; попробуйте снова.",
                        "Connection is temporarily unavailable. Local data is preserved; please retry."
                    )
                }
                return@LaunchedEffect
            }
            authErrorMessage = ""

            achievementSummaryLoading = true
            val serverSummary = runCatching {
                SupabaseCompetitionRepository.myAchievements(token)
            }.getOrNull()
            achievementSummary = serverSummary
            achievementSummaryLoading = false
            if (serverSummary != null) {
                totalXp = serverSummary.totalXp
                totalCompleted = serverSummary.verifiedTasks
                prefs.edit()
                    .putInt("total_xp", serverSummary.totalXp)
                    .putInt("total_completed", serverSummary.verifiedTasks)
                    .apply()
            }

            if (tab == 0) {
                runCatching { PersonalSpaceRepository.fetchMoneyEntries(token) }
                    .onSuccess { financeEntries = it }
            }
        }
    }

    LaunchedEffect(ageBand, isAuthenticated) {
        if (isAuthenticated && ageBand == "18_plus") {
            isLoadingCatalog = true
            catalogStatus = tr(language,
                "Миссияҳо аз сервер санҷида мешаванд…",
                "Проверяем список заданий…",
                "Checking the public mission catalogue…")
            val remote = SupabaseMissionRepository.fetchMissions()
            if (!remote.isNullOrEmpty()) {
                missions = remote
                catalogStatus = tr(language, "Феҳристи миссияҳо нав аст.",
                    "Список заданий обновлён.", "Mission catalogue is up to date.")
            } else {
                missions = builtInMissions
                catalogStatus = tr(language,
                    "Офлайн: феҳристи дохилии миссияҳо истифода мешавад.",
                    "Офлайн: используется встроенный список заданий.",
                    "Offline: using the built-in mission catalogue.")
            }
            isLoadingCatalog = false
        } else {
            missions = builtInMissions
            catalogStatus = tr(language,
                "Профил дар Supabase нигоҳ дошта мешавад; пешрафт дар ҳамин телефон мемонад.",
                "Профиль хранится в Supabase; игровой прогресс остаётся на этом устройстве.",
                "Your profile is stored in Supabase; game progress stays on this device.")
        }
    }

    fun changeLanguage(value: String) {
        language = value
        prefs.edit().putString("language", value).apply()
    }

    fun finishMission(mission: Mission) {
        if (!ProgressRules.canCompleteToday(mission.id, completedToday.toSet())) return
        completedToday.add(mission.id)
        // Local checklist state is separate from server-verified XP and task totals.
        prefs.edit()
            .putStringSet("completed_today", completedToday.toSet())
            .putString("progress_day", today)
            .apply()
    }

    if (!tokenStorageReady) {
        Box(
            modifier = Modifier.fillMaxSize().background(Page),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    if (!isAuthenticated && guestMode) {
        LocalGuestScreen(language, today, context.getSharedPreferences("shahrvand_guest", android.content.Context.MODE_PRIVATE)) { guestMode = false }
        return
    }

    if (!isAuthenticated) {
        CompositionLocalProvider(
            LocalDensity provides scaledDensity,
            LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = appFontFamily)
        ) {
        AuthScreen(
            language = language,
            onLanguage = ::changeLanguage,
            externalError = authErrorMessage,
            onGuest = { guestMode = true }
        ) { account ->
            val stored = runCatching {
                tokenStorage.save(AuthTokenSession(account.accessToken, account.refreshToken, account.expiresAt))
            }
            if (stored.isFailure) {
                authErrorMessage = tr(
                    language,
                    "Сессияро бехатар нигоҳ дошта натавонистем. Лутфан дубора кӯшиш кунед.",
                    "Не удалось безопасно сохранить сессию. Попробуйте ещё раз.",
                    "The session could not be stored securely. Please try again."
                )
                return@AuthScreen
            }
            authErrorMessage = ""
            isAuthenticated = true
            ageBand = account.ageBand
            nickname = account.login
            accountFirstName = account.firstName
            accountLastName = account.lastName.orEmpty()
            accountAge = account.age
            accountLogin = account.login
            accessToken = account.accessToken
            refreshToken = account.refreshToken
            expiresAt = account.expiresAt
            prefs.edit()
                .putBoolean("auth_signed_in", true)
                .putString("auth_user_id", account.userId)
                .putString("first_name", account.firstName)
                .putString("last_name", account.lastName ?: "")
                .putInt("account_age", account.age)
                .putString("login", account.login)
                .putString("age_band", account.ageBand)
                .putString("nickname", account.login)
                .putString("language", language)
                .apply()
        }
        }
        return
    }
    if (ageBand == null) ageBand = prefs.getString("age_band", "18_plus") ?: "18_plus"

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = appFontFamily)
    ) {
    Scaffold(
        modifier = Modifier.fillMaxSize().shahrvandCanvas(),
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            val labels = listOf(
                tr(language, "Асосӣ", "Главная", "Home"),
                tr(language, "Вазифаҳо", "Задания", "Tasks"),
                tr(language, "Рушд", "Прогресс", "Progress"),
                tr(language, "Профил", "Профиль", "Profile")
            )
            val icons = listOf(Icons.Filled.Home, Icons.Filled.Explore, Icons.Filled.EmojiEvents, Icons.Filled.AccountCircle)
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 7.dp),
                shape = RoundedCornerShape(25.dp),
                color = LocalShahrvandPalette.current.surface.copy(alpha = 0.98f),
                contentColor = Ink,
                border = BorderStroke(1.dp, LocalShahrvandPalette.current.border),
                shadowElevation = 3.dp
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    labels.forEachIndexed { index, label ->
                        val selected = tab == index
                        Column(
                            Modifier.weight(1f).clip(RoundedCornerShape(18.dp))
                                .background(if (selected) LocalShahrvandPalette.current.selected else Color.Transparent)
                                .clickable {
                                    tab = index
                                    if (index != 0) homeDestination = "dashboard"
                                }
                                .padding(horizontal = 2.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                icons[index], contentDescription = label,
                                tint = if (selected) Navy else Muted,
                                modifier = Modifier.size(23.dp)
                            )
                            Text(
                                label, color = if (selected) Navy else Muted,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                0 -> when (homeDestination) {
                    "life" -> LocalLifeHub(language, localToolsPrefs(context, prefs.getString("auth_user_id", "")),
                        onBack = { homeDestination = "dashboard" }, onSleep = { homeDestination = "sleep" })
                    "personal" -> PersonalSpaceHubScreen(
                        language = language,
                        userId = prefs.getString("auth_user_id", "") ?: "",
                        initialSection = personalSection,
                        entries = financeEntries,
                        onEntriesChanged = { financeEntries = it },
                        getAccessToken = ::getValidAccessToken,
                        onBack = { homeDestination = "dashboard" }
                    )
                    "sleep" -> Column(Modifier.fillMaxSize()) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { homeDestination = "dashboard" }) {
                                Text("‹ " + tr(language, "Асосӣ", "Главная", "Home"))
                            }
                            Text(
                                tr(language, "Хоб ва барқароршавӣ", "Сон и восстановление", "Sleep and recovery"),
                                color = NavyText, fontSize = 17.sp, fontWeight = FontWeight.Bold
                            )
                        }
                        Box(Modifier.weight(1f)) {
                            SleepTrackingScreen(
                                language = language,
                                age = accountAge,
                                onReward = { _, _, _, _, _ -> false }
                            )
                        }
                    }
                    else -> HomeScreen(
                        language = language,
                        nickname = nickname,
                        ageBand = ageBand ?: "7_12",
                        summary = achievementSummary,
                        summaryLoading = achievementSummaryLoading,
                        onOpenMissions = { tab = 1 },
                        onOpenLeaderboard = { tab = 2 },
                        onOpenNotes = {
                            personalSection = "notes"
                            homeDestination = "personal"
                        },
                        onOpenSleep = { homeDestination = "sleep" },
                        onOpenLife = { homeDestination = "life" },
                        onOpenProfile = { tab = 3 },
                        onOpenSettings = { settingsOpen = true },
                        onToggleTheme = {
                            themeMode = if (currentThemeIsDark) "light" else "dark"
                            prefs.edit().putString("theme_mode", themeMode).apply()
                        }
                    )
                }
                1 -> MissionsScreen(
                    language, missions.filter {
                        val month = LocalDate.parse(today).monthValue
                        when (it.id) {
                            "v2_winter" -> month in listOf(12, 1, 2)
                            "v2_summer" -> month in 6..8
                            else -> true
                        }
                    }, completedToday, ::finishMission, today, ::getValidAccessToken
                )
                2 -> PersonalProgressScreen(language, achievementSummary, achievementSummaryLoading) {
                    if (!achievementSummaryLoading) {
                        achievementSummaryLoading = true
                        scope.launch {
                            try {
                                val summary = SupabaseCompetitionRepository.myAchievements(getValidAccessToken())
                                achievementSummary = summary
                                totalXp = summary.totalXp
                                totalCompleted = summary.verifiedTasks
                            } catch (e: kotlinx.coroutines.CancellationException) {
                                throw e
                            } catch (_: Exception) {
                                snackbarHostState.showSnackbar(tr(language,"Навсозӣ муваффақ нашуд.","Не удалось обновить.","Could not refresh."))
                            } finally {
                                achievementSummaryLoading = false
                            }
                        }
                    }
                }
                3 -> ShahrvandProfileScreen(
                    language = language,
                    firstName = accountFirstName,
                    lastName = accountLastName,
                    age = accountAge,
                    login = accountLogin,
                    totalXp = totalXp,
                    totalCompleted = totalCompleted,
                    getAccessToken = ::getValidAccessToken,
                    onServerSummary = { summary ->
                        achievementSummary = summary
                        achievementSummaryLoading = false
                        totalXp = summary.totalXp
                        totalCompleted = summary.verifiedTasks
                        prefs.edit()
                            .putInt("total_xp", summary.totalXp)
                            .putInt("total_completed", summary.verifiedTasks)
                            .apply()
                    },
                    onBack = {
                        tab = 0
                        homeDestination = "dashboard"
                    },
                    onSettings = { settingsOpen = true }
                )
                else -> HomeScreen(
                    language = language,
                    nickname = nickname,
                    ageBand = ageBand ?: "7_12",
                    summary = achievementSummary,
                    summaryLoading = achievementSummaryLoading,
                    onOpenMissions = { tab = 1 },
                    onOpenLeaderboard = { tab = 2 },
                    onOpenNotes = {
                        personalSection = "notes"
                        homeDestination = "personal"
                    },
                    onOpenSleep = { homeDestination = "sleep" },
                        onOpenLife = { homeDestination = "life" },
                    onOpenProfile = { tab = 3 },
                    onOpenSettings = { settingsOpen = true },
                    onToggleTheme = {
                            themeMode = if (currentThemeIsDark) "light" else "dark"
                            prefs.edit().putString("theme_mode", themeMode).apply()
                        }
                )
            }
        }
    }

    }
    if (settingsOpen) {
        CompositionLocalProvider(
            LocalDensity provides scaledDensity,
            LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = appFontFamily)
        ) {
        ShahrvandSettingsDialog(
            language = language,
            firstName = accountFirstName,
            lastName = accountLastName,
            age = accountAge,
            login = accountLogin,
            getAccessToken = ::getValidAccessToken,
            fontScale = fontScale,
            fontFamilyChoice = fontFamilyChoice,
            themeMode = themeMode,
            onClose = { settingsOpen = false },
            onLanguage = ::changeLanguage,
            onFontScale = { value ->
                fontScale = value.coerceIn(0.90f, 1.15f)
                prefs.edit().putFloat("font_scale", fontScale).apply()
            },
            onFontFamily = { value ->
                fontFamilyChoice = value
                prefs.edit().putString("font_family", value).apply()
            },
            onThemeMode = { value ->
                themeMode = value
                prefs.edit().putString("theme_mode", value).apply()
            },
            onProfileSaved = { profile ->
                accountFirstName = profile.firstName
                accountLastName = profile.lastName.orEmpty()
                accountAge = profile.age
                accountLogin = profile.login
                nickname = profile.login
                ageBand = profile.ageBand
                prefs.edit()
                    .putString("first_name", profile.firstName)
                    .putString("last_name", profile.lastName ?: "")
                    .putInt("account_age", profile.age)
                    .putString("login", profile.login)
                    .putString("nickname", profile.login)
                    .putString("age_band", profile.ageBand)
                    .apply()
            },
            onSignOut = {
                localToolsPrefs(context,prefs.getString("auth_user_id","")).edit().clear().apply()
                runCatching { tokenStorage.clear() }
                authErrorMessage = ""
                prefs.edit()
                    .putBoolean("auth_signed_in", false)
                    .remove("access_token")
                    .remove("refresh_token")
                    .remove("session_expires_at")
                    .remove("auth_user_id")
                    .remove("first_name")
                    .remove("last_name")
                    .remove("account_age")
                    .remove("login")
                    .remove("age_band")
                    .remove("nickname")
                    .putInt("total_xp", 0)
                    .putInt("total_completed", 0)
                    .putStringSet("completed_today", emptySet())
                    .apply()
                isAuthenticated = false
                accessToken = ""
                refreshToken = ""
                expiresAt = 0L
                financeEntries = emptyList()
                achievementSummary = null
                achievementSummaryLoading = true
                nickname = ""
                accountFirstName = ""
                accountLastName = ""
                accountAge = 18
                accountLogin = ""
                totalXp = 0
                totalCompleted = 0
                completedToday.clear()
                homeDestination = "dashboard"
                settingsOpen = false
                tab = 0
            },
            onClearLocalProgress = {
                prefs.edit()
                    .putInt("total_xp", 0)
                    .putInt("total_completed", 0)
                    .putStringSet("completed_today", emptySet())
                    .putString("progress_day", today)
                    .apply()
                totalXp = 0
                totalCompleted = 0
                completedToday.clear()
            }
        )
        }
    }
}

@Composable
private fun WelcomeScreen(
    language: String,
    nickname: String,
    onNickname: (String) -> Unit,
    onLanguage: (String) -> Unit,
    onContinue: (String) -> Unit
) {
    var selectedBand by remember { mutableStateOf("7_12") }
    Column(
        Modifier.fillMaxSize().shahrvandCanvas().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            listOf("tg", "ru", "en").forEach { code ->
                FilterChip(selected = language == code, onClick = { onLanguage(code) }, label = { Text(code.uppercase()) })
                Spacer(Modifier.width(5.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        BrandHeader(
            tr(language, "ҲАР ҚАДАМ — ЯК ПЕШРАФТ", "КАЖДЫЙ ШАГ — ПРОГРЕСС", "EVERY STEP IS PROGRESS"),
            tr(language, "ПЛАТФОРМАИ РУШДИ ШАҲРВАНД", "ПЛАТФОРМА РАЗВИТИЯ ГРАЖДАН", "CITIZEN DEVELOPMENT PLATFORM")
        )
        Spacer(Modifier.height(18.dp))
        Text(tr(language, "Хуш омадӣ!", "Добро пожаловать!", "Welcome!"),
            color = Navy, fontSize = 25.sp, fontWeight = FontWeight.Black)
        Text(
            tr(language, "Барои истифода сабти ном бо ном, синну сол, логин ва парол ҳатмист. Email ва телефон талаб намешавад.",
                "Для использования обязательна регистрация: имя, возраст, логин и пароль. Email и телефон не нужны.",
                "Registration is required: first name, age, username, and password. No email or phone number is needed."),
            color = Muted, fontSize = 13.sp, textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 7.dp, bottom = 16.dp)
        )
        OutlinedTextField(
            value = nickname, onValueChange = { onNickname(it.take(30)) },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            label = { Text(tr(language, "Номи бозӣ (ихтиёрӣ)", "Игровое имя (необязательно)", "Nickname (optional)")) },
            supportingText = { Text(tr(language, "Номи ҳақиқӣ навиштан шарт нест.",
                "Настоящее имя указывать не нужно.", "You do not need to use your real name.")) }
        )
        Spacer(Modifier.height(16.dp))
        Text(tr(language, "Гурӯҳи синнусолиро интихоб кун", "Выбери возрастную группу", "Choose an age group"),
            color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp,
            modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        AgeChoice(selectedBand == "7_12", tr(language, "7–12 сола", "7–12 лет", "Ages 7–12"),
            tr(language, "Профил дар Supabase нигоҳ дошта мешавад; пешрафти бозӣ дар телефон мемонад. Барои корҳои берунӣ аз калонсол иҷозат пурс.",
                "Профиль хранится в Supabase, игровой прогресс — на телефоне. Для занятий на улице спроси разрешение взрослого.",
                "Your profile is stored in Supabase; game progress stays on this device. Ask an adult before outdoor activities.")) { selectedBand = "7_12" }
        AgeChoice(selectedBand == "13_17", tr(language, "13–17 сола", "13–17 лет", "Ages 13–17"),
            tr(language, "Профил дар Supabase, пешрафти бозӣ дар ҳамин телефон нигоҳ дошта мешавад.",
                "Профиль хранится в Supabase, игровой прогресс — на этом устройстве.",
                "Your profile is stored in Supabase; game progress stays on this device.")) { selectedBand = "13_17" }
        AgeChoice(selectedBand == "18_plus", tr(language, "18+ сола", "18+ лет", "Ages 18+"),
            tr(language, "Феҳристи миссияҳо аз сервер нав мешавад; профили регистрация дар Supabase нигоҳ дошта мешавад, холҳо ҳоло дар телефон мемонанд.",
                "Список заданий обновляется с сервера; регистрационный профиль хранится в Supabase, очки пока остаются на устройстве.",
                "The public mission list is refreshed from the server; your registration profile is stored in Supabase, while scores remain on this device for now.")) { selectedBand = "18_plus" }
        Spacer(Modifier.height(15.dp))
        Button(onClick = { onContinue(selectedBand) },
            modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
            Text(tr(language, "Оғоз кардан", "Начать", "Start"), fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            tr(language,
                "Бе реклама ва чат. Саволи рӯз дар сервер санҷида мешавад; амалҳои ихтиёрӣ ва хоб дар телефон мемонанд.",
                "Без рекламы и чата. Вопрос дня проверяется сервером; добровольные дела и сон остаются на устройстве.",
                "No ads or chat. The daily question is server-graded; optional habits and sleep stay on-device."),
            color = Muted, fontSize = 10.sp, lineHeight = 15.sp, textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AgeChoice(selected: Boolean, title: String, description: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = if (selected) LocalShahrvandPalette.current.goldSurface else LocalShahrvandPalette.current.surface),
        border = BorderStroke(1.dp, if (selected) Gold else BorderTone)
    ) {
        Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = onClick)
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Navy, fontWeight = FontWeight.Bold)
                Text(description, color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
            }
        }
    }
}

@Composable
private fun BrandHeader(title: String, subtitle: String) {
    Column(
        Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(34.dp).clip(RoundedCornerShape(11.dp))
                    .background(LocalShahrvandPalette.current.navy),
                contentAlignment = Alignment.Center
            ) {
                Text("Ш", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.width(9.dp))
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text("ШАҲРВАНД", color = LocalShahrvandPalette.current.ink,
                    fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.7.sp)
                Text(subtitle, color = LocalShahrvandPalette.current.muted, fontSize = 10.sp, maxLines = 1)
            }
        }
        Text(title, color = LocalShahrvandPalette.current.ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}
@Composable
private fun HomeScreen(
    language: String,
    nickname: String,
    ageBand: String,
    summary: AchievementSummary?,
    summaryLoading: Boolean,
    onOpenMissions: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenSleep: () -> Unit,
    onOpenLife: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val palette = LocalShahrvandPalette.current
    val xp = summary?.totalXp ?: 0
    val tasks = summary?.verifiedTasks ?: 0
    val badgeCount = summary?.unlockedCodes?.size ?: 0
    val nextTarget = summary?.nextThreshold ?: 10
    val animatedXp by animateIntAsState(xp, tween(650), label = "home_xp_count")
    val animatedTasks by animateIntAsState(tasks, tween(650), label = "home_task_count")
    val animatedProgress by animateFloatAsState(summary?.progress ?: 0f, tween(800), label = "home_title_progress")
    val citizenName = nickname.ifBlank { tr(language, "Шаҳрванд", "Гражданин", "Citizen") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("ШАҲРВАНД", color = palette.navyLight, fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
                Text(
                    tr(language, "Салом, ", "Привет, ", "Hello, ") + citizenName,
                    color = palette.ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1
                )
                Text(ageBandLabel(language, ageBand), color = palette.muted, fontSize = 11.sp)
            }
            IconButton(onClick = onToggleTheme) {
                Icon(if (palette.isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = tr(language, "Иваз кардани мавзӯъ", "Сменить тему", "Switch theme"),
                    tint = palette.ink)
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Filled.Settings, contentDescription = tr(language, "Танзимот", "Настройки", "Settings"), tint = palette.ink)
            }
            IconButton(onClick = onOpenProfile) {
                Icon(Icons.Filled.AccountCircle, contentDescription = tr(language, "Профил", "Профиль", "Profile"), tint = palette.ink)
            }
        }

        Surface(modifier=Modifier.fillMaxWidth().clickable(onClick=onOpenLife),
            color=palette.navy,contentColor=Color.White,shape=RoundedCornerShape(21.dp)) {
            Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
                Text("🗓",fontSize=25.sp)
                Column(Modifier.weight(1f)){
                    Text(tr(language,"Рӯзгори ман","Мой день","My everyday life"),fontWeight=FontWeight.Bold,fontSize=18.sp)
                    Text(tr(language,"Нақша · харид · диққат · истироҳат","План · покупки · фокус · отдых","Plan · shopping · focus · rest"),fontSize=12.sp)
                }
                Text("›",fontSize=24.sp)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().animateContentSize(),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            shape = RoundedCornerShape(25.dp),
            border = BorderStroke(1.dp, palette.border),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(tr(language, "ПЕШРАФТИ ШАХСӢ", "ЛИЧНЫЙ ПРОГРЕСС", "PERSONAL PROGRESS"),
                            color = palette.muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                        Text(tr(language, "Натиҷаи ту", "Твой результат", "Your progress"),
                            color = palette.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Surface(color = palette.goldSurface, shape = RoundedCornerShape(13.dp)) {
                        Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("🏅", fontSize = 14.sp)
                            Text(if (summaryLoading) "…" else if (summary == null) "—" else badgeCount.toString(),
                                color = palette.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(if (summaryLoading) "…" else if (summary == null) "—" else animatedXp.toString(),
                            color = palette.ink, fontSize = 35.sp, fontWeight = FontWeight.Black)
                        Text("XP · " + tr(language, "холҳои ҷамъшуда", "всего очков", "total points"),
                            color = palette.muted, fontSize = 11.sp)
                    }
                    Column(
                        Modifier.clip(RoundedCornerShape(15.dp)).background(palette.surfaceVariant)
                            .padding(horizontal = 13.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(if (summaryLoading) "…" else if (summary == null) "—" else animatedTasks.toString(),
                            color = palette.ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text(tr(language, "вазифаи тасдиқшуда", "подтверждено", "verified tasks"),
                            color = palette.muted, fontSize = 9.sp, maxLines = 1)
                    }
                }
                LinearProgressIndicator(
                    progress = { if (summary == null) 0f else animatedProgress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = palette.green, trackColor = palette.surfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(language, "То унвони навбатӣ", "До следующего титула", "Next title"),
                        color = palette.muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text(if (summaryLoading) "…" else if (summary == null) "—" else "$tasks/$nextTarget",
                        color = palette.ink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                if (!summaryLoading && summary == null) {
                    Text(tr(language,
                        "Маълумоти сервер дастрас нест. Пайвастро санҷ ва саҳифаро аз нав кушо.",
                        "Данные сервера недоступны. Проверь подключение и открой страницу снова.",
                        "Server data is unavailable. Check your connection and reopen the page."),
                        color = palette.danger, fontSize = 10.sp, lineHeight = 14.sp)
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenMissions),
            color = palette.navy, contentColor = Color.White,
            shape = RoundedCornerShape(19.dp), shadowElevation = 1.dp
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Filled.TaskAlt, contentDescription = null, modifier = Modifier.size(23.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(tr(language, "Вазифаҳои имрӯз", "Задания на сегодня", "Today's tasks"),
                        fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(tr(language, "Қадами навбатии худро интихоб кун", "Выбери следующий шаг", "Choose your next step"),
                        color = Color.White.copy(alpha = 0.82f), fontSize = 10.sp)
                }
                Text("›", fontSize = 27.sp, fontWeight = FontWeight.Light)
            }
        }

        Text(tr(language, "ҚИСМҲОИ ШАҲРВАНД", "РАЗДЕЛЫ SHAHRVAND", "EXPLORE SHAHRVAND"),
            color = palette.muted, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.7.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            DashboardShortcut(Modifier.weight(1f), "🏆", tr(language, "Рушд", "Прогресс", "Progress"), palette, onOpenLeaderboard)
            DashboardShortcut(Modifier.weight(1f), "🗒", tr(language, "Ёддоштҳо", "Заметки", "Notes"), palette, onOpenNotes)
            DashboardShortcut(Modifier.weight(1f), "🌙", tr(language, "Хоб", "Сон", "Sleep"), palette, onOpenSleep)
        }
        Spacer(Modifier.height(5.dp))
    }
}
@Composable
private fun DashboardStatPill(
    modifier: Modifier,
    icon: String,
    value: String,
    label: String,
    palette: ShahrvandPalette
) {
    Row(
        modifier.clip(RoundedCornerShape(13.dp))
            .background(palette.surfaceVariant)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(icon, fontSize = 14.sp)
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(value, color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(label, color = palette.muted, fontSize = 9.sp, maxLines = 1)
        }
    }
}

@Composable
private fun DashboardMetric(modifier: Modifier, value: String, label: String, icon: String) {
    Column(modifier.clip(RoundedCornerShape(15.dp))
        .background(Color.White.copy(alpha = 0.11f))
        .padding(horizontal = 10.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(icon, fontSize = 14.sp)
        Text(value, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Black, maxLines = 1)
        Text(label, color = Color(0xFFDCE6ED), fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun DashboardPrimaryAction(
    title: String, subtitle: String, icon: String,
    palette: ShahrvandPalette, onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        color = palette.surface, shape = RoundedCornerShape(19.dp),
        border = BorderStroke(1.dp, palette.border), shadowElevation = 1.dp
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(palette.surfaceVariant),
                contentAlignment = Alignment.Center) { Text(icon, fontSize = 21.sp) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = palette.ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = palette.muted, fontSize = 11.sp)
            }
            Text("›", color = palette.navyLight, fontSize = 26.sp)
        }
    }
}

@Composable
private fun DashboardShortcut(
    modifier: Modifier, icon: String, label: String,
    palette: ShahrvandPalette, onClick: () -> Unit
) {
    Surface(
        modifier = modifier.heightIn(min = 88.dp).clickable(onClick = onClick),
        color = palette.surface, shape = RoundedCornerShape(19.dp),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 11.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(Modifier.size(34.dp).clip(RoundedCornerShape(12.dp)).background(palette.surfaceVariant),
                contentAlignment = Alignment.Center) { Text(icon, fontSize = 19.sp) }
            Text(label, color = palette.ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}
@Composable
private fun HomeMetricCard(
    modifier: Modifier,
    label: String,
    value: String,
    icon: String
) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.10f),
        shape = RoundedCornerShape(15.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(icon, fontSize = 15.sp)
            Text(
                value,
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
            Text(
                label,
                color = Color(0xFFDCE6ED),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HomeBadgeCard(icon: String, title: String) {
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = LocalShahrvandPalette.current.surface),
        border = BorderStroke(1.dp, LocalShahrvandPalette.current.border),
        shape = RoundedCornerShape(15.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 11.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(icon, fontSize = 23.sp)
            Text(title, color = Navy, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 2,
                textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun HomeActionTile(
    modifier: Modifier,
    icon: String,
    title: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderTone),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(icon, fontSize = 19.sp)
            Text(title, color = Navy, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

private fun homeBadgeDetails(language: String, code: String): Pair<String, String> = when (code) {
    "app_entry" -> "🌟" to tr(language, "Воридшавӣ", "Вход", "Joined")
    "first_task" -> "⚡" to tr(language, "Вазифаи аввал", "Первое задание", "First task")
    "steady_10" -> "🛡️" to tr(language, "Устувор", "Постоянный", "Steady")
    "dedicated_25" -> "💠" to tr(language, "Садоқатманд", "Преданный", "Dedicated")
    "expert_50" -> "🏆" to tr(language, "Устод", "Эксперт", "Expert")
    "legend_100" -> "👑" to tr(language, "Афсона", "Легенда", "Legend")
    else -> "🏅" to tr(language, "Нишон", "Значок", "Badge")
}

@Composable
private fun MissionsScreen(
    language: String,
    missions: List<Mission>,
    completedToday: List<String>,
    onComplete: (Mission) -> Unit,
    today: String,
    getAccessToken: suspend () -> String
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 15.dp)) {
        Spacer(Modifier.height(15.dp))
        BrandHeader(tr(language, "Миссияҳо", "Задания", "Missions"),
            tr(language, "Қадамҳои хурд, натиҷаи воқеӣ", "Маленькие шаги, реальный результат", "Small steps, real progress"))
        Text(tr(language, "Амалҳо ихтиёрӣ ва танҳо қайди шахсӣ мебошанд. Барои онҳо XP дода намешавад.",
            "Дела добровольные, отмечаются лично и не дают XP.",
            "Habits are optional and self-reported; they do not award XP."),
            color = Muted, fontSize = 11.sp, modifier = Modifier.padding(vertical = 10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 14.dp)) {
            item { DailyKnowledgeCard(language, today, getAccessToken) }
            items(missions, key = { it.id }) { mission ->
                MissionCard(language, mission, mission.id in completedToday, onComplete)
            }
        }
    }
}

@Composable
private fun MissionCard(language: String, mission: Mission, completed: Boolean, onComplete: (Mission) -> Unit) {
    val palette = LocalShahrvandPalette.current
    Card(
        colors = CardDefaults.cardColors(containerColor = if (completed) palette.successSurface else palette.surface),
        shape = RoundedCornerShape(21.dp),
        border = BorderStroke(1.dp, if (completed) palette.successBorder else palette.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(palette.surfaceVariant),
                    contentAlignment = Alignment.Center) { Text(mission.icon, fontSize = 23.sp) }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(mission.title(language), color = palette.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(categoryTitle(language, mission.category), color = palette.navyLight,
                        fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
                if (completed) {
                    Surface(color = palette.successBorder, shape = RoundedCornerShape(10.dp)) {
                        Text("✓", modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            color = palette.green, fontWeight = FontWeight.Black)
                    }
                }
            }
            Text(mission.description(language), color = palette.muted, fontSize = 11.sp, lineHeight = 16.sp)
            Button(
                onClick = { onComplete(mission) }, enabled = !completed,
                modifier = Modifier.fillMaxWidth().heightIn(min = 42.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.navy,
                    disabledContainerColor = palette.successBorder,
                    disabledContentColor = palette.green
                ),
                shape = RoundedCornerShape(13.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(if (completed) tr(language, "Иҷро шуд", "Выполнено", "Completed")
                    else tr(language, "Иҷро кардам", "Выполнено", "I completed it"),
                    fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}
@Composable
private fun ProgressScreen(language: String, xp: Int, completed: Int, doneToday: Int) {
    val badges = listOf(
        Triple(1, "🌟", tr(language, "Қадами аввал", "Первый шаг", "First step")),
        Triple(5, "🤝", tr(language, "Ёрдамчӣ", "Помощник", "Helper")),
        Triple(20, "📚", tr(language, "Ҷӯяндаи дониш", "Искатель знаний", "Knowledge seeker")),
        Triple(50, "🏅", tr(language, "Шаҳрванди фаъол", "Активный гражданин", "Active citizen"))
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        BrandHeader(tr(language, "Пешрафти ман", "Мой прогресс", "My progress"),
            tr(language, "Натиҷаи шахсӣ — бе мусобиқаи сунъӣ", "Личный результат — без искусственного соревнования", "Personal progress, without fake competition"))
        Spacer(Modifier.height(14.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = Navy),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 9.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text(tr(language, "ҲОЛҲОИ ҶАМЪШУДА", "НАКОПЛЕННЫЕ ОЧКИ", "TOTAL POINTS"), color = Color(0xFFDCE6ED), fontSize = 10.sp)
                Text("$xp XP", color = Color.White, fontSize = 31.sp, fontWeight = FontWeight.Black)
                Text(tr(language, "Сатҳ", "Уровень", "Level") + " " + ProgressRules.levelFor(xp),
                    color = Color(0xFFE7D4A8), fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        SummaryCard(tr(language, "Миссияҳои иҷрошуда", "Выполнено заданий", "Missions completed"), completed.toString(), Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        SummaryCard(tr(language, "Имрӯз", "Сегодня", "Today"), "$doneToday/$DAILY_TARGET", Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        Text(tr(language, "Нишонҳо", "Достижения", "Achievements"), color = Navy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        badges.forEach { (threshold, icon, title) ->
            val unlocked = completed >= threshold
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = if (unlocked) Color(0xFFFFF8E8) else Color.White),
                border = BorderStroke(1.dp, if (unlocked) Gold.copy(alpha = .5f) else BorderTone),
                shape = RoundedCornerShape(13.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (unlocked) icon else "🔒", fontSize = 25.sp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(title, color = Navy, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(tr(language, "Пас аз $threshold миссия", "После $threshold заданий", "After $threshold missions"),
                            color = Muted, fontSize = 10.sp)
                    }
                    if (unlocked) Text("✓", color = Green, fontWeight = FontWeight.Black)
                }
            }
        }
        Text(tr(language,
            "Холҳо танҳо нишондиҳандаи пешрафти шахсӣ мебошанд. Онҳо мукофоти пулӣ ё тасдиқи фаъолияти расмӣ нестанд.",
            "Очки показывают только личный прогресс. Это не денежное вознаграждение и не официальное подтверждение действий.",
            "Points only represent personal progress. They are not cash rewards or official verification."),
            color = Muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun SummaryCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderTone),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            Text(value, color = Navy, fontSize = 19.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun FutureScreen(language: String, ageBand: String, catalogStatus: String) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        BrandHeader(tr(language, "Мақсади бузург", "Большая цель", "The bigger vision"),
            tr(language, "Роҳи рушди ШАҲРВАНД", "Путь развития SHAHRVAND", "The SHAHRVAND roadmap"))
        Spacer(Modifier.height(12.dp))
        Text(tr(language,
            "Шаҳрванд бояд ба платформае табдил ёбад, ки одатҳои хуб, дониш, масъулият ва саҳм ба ҷомеаро ба пешрафти равшан табдил медиҳад.",
            "SHAHRVAND должен стать платформой, которая превращает полезные привычки, знания, ответственность и вклад в общество в понятный прогресс.",
            "SHAHRVAND aims to turn helpful habits, learning, responsibility, and community contribution into visible personal progress."),
            color = Ink, fontSize = 14.sp, lineHeight = 21.sp)
        RoadmapItem(language, "1", tr(language, "Версияи аввал — ҳозир", "Первая версия — сейчас", "Version 1 — now"),
            tr(language, "Миссияҳои бехатар, пешрафти маҳаллӣ, нишонҳо ва се забон.",
                "Безопасные задания, локальный прогресс, достижения и три языка.",
                "Safe missions, local progress, achievements, and three languages."), true)
        RoadmapItem(language, "2", tr(language, "Тасдиқи шаффоф", "Прозрачная проверка", "Transparent verification"),
            tr(language, "Системаи воқеии баррасии далелҳо ва қоидаҳои равшани тасдиқ.",
                "Реальная система проверки доказательств и понятные правила подтверждения.",
                "A real evidence-review system with clear verification rules."), false)
        RoadmapItem(language, "3", tr(language, "Лоиҳаҳои маҳаллӣ", "Местные проекты", "Local community projects"),
            tr(language, "Ҳамкорӣ бо мактабҳо, оилаҳо ва ташкилотҳо бо иҷозат ва назорати зарурӣ.",
                "Сотрудничество со школами, семьями и организациями с необходимыми разрешениями и контролем.",
                "Work with schools, families, and organisations with appropriate permission and oversight."), false)
        RoadmapItem(language, "4", tr(language, "Рейтинги боэътимод", "Надёжный рейтинг", "A trustworthy leaderboard"),
            tr(language, "Рейтинг танҳо баъди санҷиши серверӣ, зиддиқаллобӣ ва сиёсати ҳифзи маълумот.",
                "Рейтинг появится только после серверной проверки, защиты от накрутки и политики конфиденциальности.",
                "A leaderboard only after server-side verification, anti-abuse controls, and privacy safeguards."), false)
        RoadmapItem(language, "5", tr(language, "Ҳамкории миллӣ", "Национальное участие", "National participation"),
            tr(language, "Нишон додани саҳми воқеии шаҳрвандон бо ҳисоботи ҷамъбастӣ ва ченшаванда.",
                "Показывать реальный вклад граждан с помощью измеримых сводных отчётов.",
                "Show measurable, aggregated reports of real civic contribution."), false)
        Spacer(Modifier.height(12.dp))
        Text(tr(language, "Ҳоло фаъол", "Сейчас работает", "Active now"), color = Navy, fontWeight = FontWeight.Bold)
        Text(
            if (ageBand == "18_plus") catalogStatus else tr(language,
                "Маълумоти ҳисоб ва баъзе натиҷаҳо дар сервер нигоҳ дошта мешаванд.",
                "Аккаунт и некоторые результаты хранятся на сервере.",
                "Account data and some results are stored on the server."),
            color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
        Spacer(Modifier.height(10.dp))
        Card(colors = CardDefaults.cardColors(containerColor = LocalShahrvandPalette.current.surface), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(13.dp)) {
                Text(tr(language, "Қоидаҳои версияи 1", "Правила версии 1", "Version 1 principles"),
                    color = Navy, fontWeight = FontWeight.Bold)
                PrivacyLine(tr(language, "Маълумоти профил ва баъзе натиҷаҳо дар Supabase нигоҳ дошта мешаванд.",
                    "Профиль и некоторые результаты хранятся в Supabase.", "Profile data and some results are stored in Supabase."))
                PrivacyLine(tr(language, "Ҳисоб ва натиҷаҳои баъзе вазифаҳо барои ҳамаи гурӯҳҳои синнусолӣ метавонанд ба сервер фиристода шаванд.",
                    "Аккаунт и некоторые результаты могут передаваться на сервер для всех возрастных групп.", "Account data and some results may be sent to the server for all age groups."))
                PrivacyLine(tr(language, "Вазифаҳои нав GPS ва камера талаб намекунанд. Микрофон, чат ва реклама нест.",
                    "Новые задания не требуют GPS и камеры. Нет микрофона, чата и рекламы.", "New tasks do not require GPS or camera. No microphone, chat or ads."))
                PrivacyLine(tr(language, "Холҳо мукофоти пулӣ ё тасдиқи расмӣ нестанд.",
                    "Очки — не деньги и не официальное подтверждение.", "Points are not money or official verification."))
            }
        }
    }
}

@Composable
private fun RoadmapItem(language: String, number: String, title: String, description: String, active: Boolean) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.Top) {
        Box(Modifier.size(30.dp).clip(CircleShape).background(if (active) Green else Color(0xFFE7E2D8)),
            contentAlignment = Alignment.Center) {
            Text(number, color = if (active) Color.White else Muted, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Navy, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Text(if (active) tr(language, "ФАЪОЛ", "АКТИВНО", "ACTIVE")
                    else tr(language, "НАҚША", "ПЛАН", "PLANNED"),
                    color = if (active) Green else Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
            Text(description, color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun PrivacyLine(text: String) {
    Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.Top) {
        Text("•", color = Green, fontWeight = FontWeight.Black)
        Spacer(Modifier.width(6.dp))
        Text(text, color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
    }
}

@Composable
private fun SettingsDialog(
    language: String,
    nickname: String,
    ageBand: String,
    onClose: () -> Unit,
    onLanguage: (String) -> Unit,
    onSaveNickname: (String) -> Unit,
    onReset: () -> Unit
) {
    var editName by remember { mutableStateOf(nickname) }
    var confirmReset by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(tr(language, "Танзимот", "Настройки", "Settings"), color = Navy) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr(language, "Номи бозӣ", "Игровое имя", "Nickname"), color = Navy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                OutlinedTextField(value = editName, onValueChange = { editName = it.take(30) },
                    singleLine = true, label = { Text(tr(language, "Ихтиёрӣ", "Необязательно", "Optional")) })
                Text(tr(language, "Гурӯҳи синнусолӣ", "Возрастная группа", "Age group") + ": " + ageBandLabel(language, ageBand),
                    color = Muted, fontSize = 11.sp)
                Text(tr(language, "Забон", "Язык", "Language"), color = Navy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("tg", "ru", "en").forEach { code ->
                        FilterChip(selected = language == code, onClick = { onLanguage(code) }, label = { Text(code.uppercase()) })
                    }
                }
                TextButton(onClick = { confirmReset = true }) {
                    Text(tr(language, "Нест кардани ҳамаи маълумоти маҳаллӣ",
                        "Удалить все локальные данные", "Delete all local data"),
                        color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSaveNickname(editName); onClose() }) {
                Text(tr(language, "Нигоҳ доштан", "Сохранить", "Save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onClose) { Text(tr(language, "Пӯшидан", "Закрыть", "Close")) }
        }
    )
    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text(tr(language, "Ҳамаи маълумот нест шавад?", "Удалить все данные?", "Delete all data?")) },
            text = { Text(tr(language,
                "Сессияи воридшавӣ ва пешрафти маҳаллӣ пок мешаванд. Ҳисоби серверӣ боқӣ мемонад.",
                "Состояние входа и локальный прогресс будут удалены. Серверный аккаунт сохранится.",
                "Your sign-in state and local progress will be cleared. Your server account will remain.")) },
            confirmButton = {
                TextButton(onClick = onReset) {
                    Text(tr(language, "Нест кардан", "Удалить", "Delete"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text(tr(language, "Бекор", "Отмена", "Cancel"))
                }
            }
        )
    }
}


@Composable
private fun AuthScreen(
    language: String,
    onLanguage: (String) -> Unit,
    externalError: String,
    onGuest: () -> Unit,
    onAuthenticated: (ShahrvandAccount) -> Unit
) {
    var isRegister by remember { mutableStateOf(true) }
    var recoveryMode by remember { mutableStateOf(false) }
    var recoveryCode by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("") }
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().shahrvandCanvas().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            listOf("tg", "ru", "en").forEach { code ->
                FilterChip(selected = language == code, onClick = { onLanguage(code) }, label = { Text(code.uppercase()) })
                Spacer(Modifier.width(5.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        BrandHeader(tr(language, "ҲАР ҚАДАМ — ЯК ПЕШРАФТ", "КАЖДЫЙ ШАГ — ПРОГРЕСС", "EVERY STEP IS PROGRESS"),
            tr(language, "ПЛАТФОРМАИ РУШДИ ШАҲРВАНД", "ПЛАТФОРМА РАЗВИТИЯ ГРАЖДАН", "CITIZEN DEVELOPMENT PLATFORM"))
        Spacer(Modifier.height(20.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = LocalShahrvandPalette.current.surface), elevation = CardDefaults.cardElevation(3.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Text(tr(language, "Ҳисоби ШАҲРВАНД", "Аккаунт SHAHRVAND", "SHAHRVAND account"), color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Black)
                Text(tr(language, "Барои нигоҳ доштани профил ва ворид шудан аз дастгоҳҳои дигар.", "Создай аккаунт, чтобы сохранить профиль и входить с других устройств.", "Create an account to keep your profile and sign in on other devices."), color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Page)
                        .padding(4.dp).selectableGroup()
                ) {
                    listOf(true, false).forEach { register ->
                        Box(
                            Modifier.weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (isRegister == register) Navy else Color.Transparent)
                                .selectable(
                                    selected = isRegister == register,
                                    enabled = !loading,
                                    role = Role.Tab
                                ) { isRegister = register; recoveryMode = false; errorText = "" }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (register) tr(language, "Регистрация", "Регистрация", "Sign up") else tr(language, "Вход", "Вход", "Sign in"),
                                color = if (isRegister == register) Color.White else Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
                if (isRegister) {
                    Text(tr(language,"Ҳисоби онлайн: 18+. Барои синни дигар ҳолати бе ҳисоб дастрас аст.","Онлайн-аккаунт: 18+. Для других возрастов доступен режим без аккаунта.","Online account: 18+. Other ages can use guest mode."),color=Muted,fontSize=12.sp)
                    OutlinedTextField(firstName, { firstName = it.take(60); errorText = "" }, Modifier.fillMaxWidth(), singleLine = true, label = { Text(tr(language, "Ном", "Имя", "First name")) })
                    OutlinedTextField(lastName, { lastName = it.take(60) }, Modifier.fillMaxWidth(), singleLine = true, label = { Text(tr(language, "Насаб (ихтиёрӣ)", "Фамилия (необязательно)", "Last name (optional)")) })
                    OutlinedTextField(ageText, { ageText = it.filter(Char::isDigit).take(3); errorText = "" }, Modifier.fillMaxWidth(), singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), label = { Text(tr(language, "Синну сол", "Возраст", "Age")) })
                }
                OutlinedTextField(login, { login = it.filter { ch -> ch in "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789._-" }.take(24); errorText = "" },
                    Modifier.fillMaxWidth(), singleLine = true, label = { Text(tr(language, "Логин", "Логин", "Username")) },
                    supportingText = if (isRegister) ({ Text(tr(language, "4–24 аломат; a–z, 0–9, нуқта, _ ё -", "4–24 символа; a–z, 0–9, точка, _ или -", "4–24 characters; a–z, 0–9, dot, _ or -")) }) else null)
                OutlinedTextField(password, { password = it; errorText = "" }, Modifier.fillMaxWidth(), singleLine = true,
                    visualTransformation = PasswordVisualTransformation(), label = { Text(tr(language, "Парол", "Пароль", "Password")) })
                if (!isRegister && recoveryMode) {
                    OutlinedTextField(recoveryCode,{recoveryCode=it.take(60)},Modifier.fillMaxWidth(),singleLine=true,
                        label={Text(tr(language,"Рамзи барқарорсозӣ","Код восстановления","Recovery code"))})
                    Text(tr(language,"Дар майдони парол пароли навро ворид кун.","В поле пароля введи новый пароль.","Enter a new password in the password field."),color=Muted,fontSize=12.sp)
                }
                val visibleError = errorText.ifBlank { externalError }
                if (visibleError.isNotBlank()) {
                    Text(visibleError, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, lineHeight = 17.sp)
                }
                Button(onClick = {
                    if (loading) return@Button
                    loading = true
                    errorText = ""
                    scope.launch {
                        if (!isRegister && recoveryMode) {
                            val reset = SupabaseAuthRepository.recoverAccount(login,recoveryCode,password)
                            loading=false
                            reset.onSuccess { recoveryMode=false; recoveryCode=""; errorText=tr(language,"Парол иваз шуд. Бо пароли нав ворид шав.","Пароль изменён. Войди с новым паролем.","Password changed. Sign in with the new password.") }
                                .onFailure { errorText=it.message ?: "Error" }
                            return@launch
                        }
                        val result = if (isRegister) {
                            val age = ageText.toIntOrNull()
                            if (age == null) Result.failure(IllegalArgumentException("Синну солро дуруст ворид кунед."))
                            else SupabaseAuthRepository.register(firstName, lastName, age, login, password)
                        } else SupabaseAuthRepository.signIn(login, password)
                        loading = false
                        result.onSuccess(onAuthenticated).onFailure { errorText = it.message ?: tr(language, "Хатогӣ рух дод.", "Произошла ошибка.", "Something went wrong.") }
                    }
                }, enabled = !loading, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(13.dp)) {
                    if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text(if (isRegister) tr(language, "Сохтани ҳисоб", "Создать аккаунт", "Create account") else if(recoveryMode) tr(language,"Барқарор кардан","Восстановить","Recover") else tr(language, "Ворид шудан", "Войти", "Sign in"), fontWeight = FontWeight.Bold)
                }
                if(!isRegister) TextButton(enabled=!loading,onClick={recoveryMode=!recoveryMode;recoveryCode="";password="";errorText=""}) {
                    Text(if(recoveryMode) tr(language,"Ба воридшавӣ","К входу","Back to sign in") else tr(language,"Паролро фаромӯш кардам","Забыл пароль","Forgot password"))
                }
                TextButton(
                    onClick = { isRegister = !isRegister; recoveryMode=false; errorText = "" },
                    enabled = !loading
                ) {
                    Text(
                        if (isRegister) tr(language,
                            "Ҳисоб доред? Ворид шавед",
                            "Уже есть аккаунт? Войти",
                            "Already have an account? Sign in")
                        else tr(language,
                            "Ҳисоб надоред? Сабти ном кунед",
                            "Нет аккаунта? Зарегистрироваться",
                            "Don’t have an account? Sign up"),
                        color = Navy,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                OutlinedButton(onClick=onGuest,enabled=!loading,modifier=Modifier.fillMaxWidth()) {
                    Text(tr(language,"Бе ҳисоб истифода баред","Продолжить без аккаунта","Continue without an account"))
                }
                Text(tr(language, "Маълумоти профил дар Supabase нигоҳ дошта мешавад. Парол танҳо тавассути Supabase Auth ҳифз мешавад.", "Данные профиля хранятся в Supabase. Пароль защищён Supabase Auth.", "Your profile is stored in Supabase. Passwords are handled by Supabase Auth."), color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("SHAHRVAND • " + tr(language, "Ҳисоби ягонаи корбар", "Единый аккаунт пользователя", "One user account"), color = Muted, fontSize = 10.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun LocalGuestScreen(language: String, today: String, prefs: android.content.SharedPreferences, onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var toolsOpen by remember { mutableStateOf(false) }
    if(toolsOpen) {
        LocalLifeHub(language,localToolsPrefs(context,null),onBack={toolsOpen=false})
        return
    }
    var completed by remember(today) { mutableStateOf(prefs.getStringSet(today, emptySet())?.toSet() ?: emptySet()) }
    LaunchedEffect(today) {
        val edit = prefs.edit()
        prefs.all.keys.filter { it != today }.forEach { edit.remove(it) }
        edit.apply()
    }
    val month = LocalDate.parse(today).monthValue
    Column(Modifier.fillMaxSize().shahrvandCanvas().padding(16.dp)) {
        TextButton(onClick=onBack) { Text(tr(language,"‹ Ба воридшавӣ","‹ К входу","‹ Back to sign in")) }
        Button(onClick={toolsOpen=true},modifier=Modifier.fillMaxWidth()) {
            Text(tr(language,"Рӯзгори ман · абзорҳои офлайн","Мой день · офлайн-инструменты","My everyday life · offline tools"))
        }
        BrandHeader(tr(language,"Рушди шахсӣ","Личное развитие","Personal growth"),tr(language,"Бе ҳисоб · танҳо дар телефон","Без аккаунта · только на устройстве","No account · on-device only"))
        Text(tr(language,"Вазифаҳо ихтиёрӣ ҳастанд. Маълумот ба сервер намеравад. Барои қайдҳо ва пешрафти онлайн ҳисоби калонсолон лозим аст.","Задания добровольные. Данные не отправляются на сервер. Для онлайн-прогресса нужен аккаунт взрослого.","Habits are optional. Nothing is sent to the server. Online progress requires an adult account."),color=Muted,fontSize=12.sp,modifier=Modifier.padding(vertical=10.dp))
        LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp),contentPadding=PaddingValues(bottom=16.dp)) {
            items(builtInMissions.filter { when(it.id) { "v2_winter" -> month in listOf(12,1,2); "v2_summer" -> month in 6..8; else -> true } },key={it.id}) { mission ->
                MissionCard(language,mission,mission.id in completed) {
                    completed=completed+mission.id
                    prefs.edit().putStringSet(today,completed).apply()
                }
            }
            item { OutlinedButton(onClick={completed=emptySet();prefs.edit().clear().apply()}) { Text(tr(language,"Пок кардани қайдҳои маҳаллӣ","Очистить локальные отметки","Clear local checklist")) } }
        }
    }
}
