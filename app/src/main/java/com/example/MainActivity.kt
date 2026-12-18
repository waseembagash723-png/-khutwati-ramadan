package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.firebase.AiAssistantRepository
import com.example.data.firebase.configureAppCheck
import com.example.data.local.KhutwatiDatabase
import com.example.data.local.PreferencesStore
import com.example.domain.model.AppLanguage
import com.example.domain.model.PrayerSettings
import com.example.domain.model.ScheduleStatus
import com.example.domain.model.UserPreferences
import com.example.domain.model.UserProfile
import com.example.domain.services.NotificationScheduler
import com.example.domain.services.TactileFeedback
import com.example.localization.stringsFor
import com.example.ui.KhutwatiViewModel
import com.example.ui.screens.AdhkarAndTasbeehScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.ChallengesAndAchievementsScreen
import com.example.ui.screens.DailyPlanScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EidModeScreen
import com.example.ui.screens.ElectronicTasbeehScreen
import com.example.ui.screens.HelpSupportScreen
import com.example.ui.screens.HijriMoonScreen
import com.example.ui.screens.LanguageSelectionScreen
import com.example.ui.screens.LastTenNightsScreen
import com.example.ui.screens.MealAndShoppingScreen
import com.example.ui.screens.MonthlyCalendarScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingWizardScreen
import com.example.ui.screens.PlanPreviewScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QiblaCompassScreen
import com.example.ui.screens.QuranHubScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SleepManagerScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.screens.TaskManagerScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.screens.ZakatAndCharityScreen
import com.example.ui.components.KhutwatiSideDrawerSheet
import com.example.ui.components.LocalOpenDrawer
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.GoldSpecular
import com.example.ui.theme.KhutwatiTheme
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldLight

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        NotificationScheduler.ensureChannels(this)
        enableEdgeToEdge()

        val appCtx = applicationContext
        val prefsStore = PreferencesStore(appCtx)
        val db = KhutwatiDatabase.getInstance(appCtx)
        val aiRepo = AiAssistantRepository()

        setContent {
            val vm: KhutwatiViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return KhutwatiViewModel(
                            appContext = appCtx,
                            prefsStore = prefsStore,
                            db = db,
                            aiRepo = aiRepo
                        ) as T
                    }
                }
            )
            KhutwatiRootApp(viewModel = vm)
        }
    }
}

@Composable
private fun KhutwatiRootApp(
    viewModel: KhutwatiViewModel
) {
    val bundle by viewModel.bundle.collectAsStateWithLifecycle()
    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val exportJson by viewModel.exportJson.collectAsStateWithLifecycle()

    val lang = bundle.localState.language
    val isArabic = lang == AppLanguage.AR
    val strings = remember(lang) { stringsFor(lang) }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    var draftProfile by remember { mutableStateOf<UserProfile?>(null) }
    var draftPrefs by remember { mutableStateOf<UserPreferences?>(null) }
    var draftPrayer by remember { mutableStateOf<PrayerSettings?>(null) }

    val context = LocalContext.current
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    val notifCfg = bundle.localState.notificationSettings
    LaunchedEffect(notifCfg.uiSoundVolume) {
        TactileFeedback.uiVolumeScale = notifCfg.uiSoundVolume
    }

    LaunchedEffect(Unit) {
        TactileFeedback.playAppIntro(context, notifCfg.adhanSoundEnabled)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val topTabRoutes = setOf("home", "quran", "profile", "settings")
    val showBottomBar = currentRoute in topTabRoutes
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()
    val drawerAllowed = currentRoute !in setOf("splash", "language", "welcome", "onboarding", "plan_preview")

    BackHandler(enabled = drawerState.isOpen) {
        drawerScope.launch { drawerState.close() }
    }

    fun navigateTop(route: String) {
        TactileFeedback.playTap(context, bundle.localState.notificationSettings.adhanSoundEnabled)
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    KhutwatiTheme(darkTheme = bundle.localState.darkMode, isArabic = isArabic) {
        CompositionLocalProvider(
            LocalOpenDrawer provides if (drawerAllowed) {
                {
                    TactileFeedback.playMenuOpen(context, bundle.localState.notificationSettings.adhanSoundEnabled)
                    drawerScope.launch { drawerState.open() }
                }
            } else null
        ) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = drawerAllowed,
                drawerContent = {
                    KhutwatiSideDrawerSheet(
                        bundle = bundle,
                        currentRoute = currentRoute,
                        onSelectRoute = { route ->
                            drawerScope.launch { drawerState.close() }
                            if (route in topTabRoutes) navigateTop(route) else navController.navigate(route)
                        },
                        onToggleLanguage = {
                            val nextLang = if (isArabic) AppLanguage.EN else AppLanguage.AR
                            viewModel.setLanguage(nextLang)
                        },
                        onToggleDarkMode = {
                            viewModel.setDarkMode(!bundle.localState.darkMode)
                        },
                        onCloseDrawer = {
                            drawerScope.launch { drawerState.close() }
                        }
                    )
                }
            ) {
                Scaffold(
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showBottomBar) {
                    val navItems = listOf(
                        Triple("home", if (isArabic) "الرئيسية" else "Home", Icons.Default.Home),
                        Triple("quran", if (isArabic) "القرآن" else "Quran", Icons.Default.MenuBook),
                        Triple("profile", if (isArabic) "حسابي" else "Account", Icons.Default.Person),
                        Triple("settings", if (isArabic) "الإعدادات" else "Settings", Icons.Default.Settings)
                    )
                    Column {
                        HorizontalDivider(color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.28f), thickness = 1.dp)
                        NavigationBar(
                            containerColor = EmeraldMidnight.copy(alpha = 0.94f),
                            tonalElevation = 10.dp
                        ) {
                            navItems.forEach { (route, label, icon) ->
                                val selected = currentRoute == route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTop(route) },
                                    icon = {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = label,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = GoldSpecular,
                                        selectedTextColor = GoldSpecular,
                                        indicatorColor = com.example.ui.theme.SapphireLightTint.copy(alpha = 0.55f),
                                        unselectedIconColor = PremiumGoldLight.copy(alpha = 0.80f),
                                        unselectedTextColor = PremiumGoldLight.copy(alpha = 0.80f)
                                    ),
                                    modifier = Modifier.testTag("nav_tab_$route")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("splash") {
                        SplashScreen {
                            val local = bundle.localState
                            val dest = when {
                                !local.languageChosen -> "language"
                                !local.onboardingDone -> "welcome"
                                else -> "home"
                            }
                            navController.navigate(dest) {
                                popUpTo("splash") { inclusive = true }
                            }
                        }
                    }

                    composable("language") {
                        LanguageSelectionScreen(
                            currentLanguage = lang,
                            strings = strings,
                            onSelectLanguage = { viewModel.setLanguage(it) },
                            onContinue = {
                                val next = if (bundle.localState.onboardingDone) "home" else "welcome"
                                navController.navigate(next) {
                                    popUpTo("language") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("welcome") {
                        WelcomeScreen(
                            strings = strings,
                            isArabic = isArabic,
                            onToggleLanguage = {
                                val nextLang = if (isArabic) AppLanguage.EN else AppLanguage.AR
                                viewModel.setLanguage(nextLang)
                            },
                            onStartOnboarding = { navController.navigate("onboarding") },
                            onQuickStart = {
                                viewModel.completeOnboardingAndGeneratePlan(
                                    bundle.localState.profile,
                                    bundle.localState.preferences,
                                    bundle.localState.prayerSettings,
                                    approved = true
                                )
                                navController.navigate("home") {
                                    popUpTo("welcome") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("onboarding") {
                        OnboardingWizardScreen(
                            initialProfile = bundle.localState.profile,
                            initialPrefs = bundle.localState.preferences,
                            initialPrayer = bundle.localState.prayerSettings,
                            language = lang,
                            strings = strings,
                            onBack = { navController.popBackStack() },
                            onGeneratePlan = { p, pref, pray ->
                                draftProfile = p
                                draftPrefs = pref
                                draftPrayer = pray
                                viewModel.completeOnboardingAndGeneratePlan(
                                    p,
                                    pref,
                                    pray,
                                    approved = true
                                )
                                navController.navigate("home") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("plan_preview") {
                        PlanPreviewScreen(
                            preferences = draftPrefs ?: bundle.localState.preferences,
                            prayerSettings = draftPrayer ?: bundle.localState.prayerSettings,
                            language = lang,
                            strings = strings,
                            onApprove = {
                                viewModel.completeOnboardingAndGeneratePlan(
                                    draftProfile ?: bundle.localState.profile,
                                    draftPrefs ?: bundle.localState.preferences,
                                    draftPrayer ?: bundle.localState.prayerSettings,
                                    approved = true
                                )
                                navController.navigate("home") {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                            onCustomize = { navController.popBackStack() }
                        )
                    }

                    composable("home") {
                        DashboardScreen(
                            bundle = bundle,
                            strings = strings,
                            onToggleLanguage = {
                                val nextLang = if (isArabic) AppLanguage.EN else AppLanguage.AR
                                viewModel.setLanguage(nextLang)
                            },
                            onIncrementSalawat = { viewModel.incrementTasbeeh() },
                            onTriggerBellChime = { viewModel.playBellChime() },
                            onToggleSchedule = { item ->
                                val nextStatus = if (item.status == ScheduleStatus.COMPLETED.raw) ScheduleStatus.PENDING else ScheduleStatus.COMPLETED
                                viewModel.toggleScheduleStatus(item, nextStatus)
                            },
                            onRescheduleMissed = { viewModel.rescheduleMissedActivity(it) },
                            onSkipMissed = { viewModel.toggleScheduleStatus(it, ScheduleStatus.SKIPPED) },
                            onNavigate = { route ->
                                if (route in topTabRoutes) navigateTop(route) else navController.navigate(route)
                            }
                        )
                    }

                    composable("plan") {
                        DailyPlanScreen(
                            bundle = bundle,
                            strings = strings,
                            onSelectDay = { viewModel.selectDay(it) },
                            onToggleSchedule = { item ->
                                val nextStatus = if (item.status == ScheduleStatus.COMPLETED.raw) ScheduleStatus.PENDING else ScheduleStatus.COMPLETED
                                viewModel.toggleScheduleStatus(item, nextStatus)
                            },
                            onEditScheduleItem = { item, en, ar, start, end ->
                                viewModel.updateScheduleItemTimes(item, en, ar, start, end)
                            },
                            onApplyReadyPlan = { viewModel.applyReadyPlan(it) },
                            onSelectCity = { viewModel.selectCityPreset(it) },
                            onOpenPrayerTimes = { navController.navigate("prayer_times") },
                            onRegeneratePlan = { viewModel.regeneratePlan() },
                            onResetPlan = { viewModel.resetPlanToDefaults() },
                            onOpenCalendar = { navController.navigate("calendar") },
                            onOpenAi = { navController.navigate("ai_assistant") }
                        )
                    }

                    composable("quran") {
                        QuranHubScreen(
                            bundle = bundle,
                            strings = strings,
                            onJumpToPage = { viewModel.jumpToQuranPage(it) },
                            onLogPagesRead = { delta, target -> viewModel.logQuranPages(delta, target) },
                            onAddBookmark = { page, label -> viewModel.addBookmark(page, label) },
                            onDeleteBookmark = { viewModel.deleteBookmark(it) },
                            onUpdateKhatmaTarget = { viewModel.updateKhatmaTarget(it) }
                        )
                    }

                    composable("progress") {
                        StatisticsScreen(
                            bundle = bundle,
                            strings = strings,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("more") {
                        MoreHubScreen(
                            bundle = bundle,
                            strings = strings,
                            onNavigate = { route ->
                                if (route in topTabRoutes) navigateTop(route) else navController.navigate(route)
                            },
                            onGoHome = { navigateTop("home") }
                        )
                    }

                    composable("prayer_times") {
                        PrayerTimesScreen(
                            bundle = bundle,
                            strings = strings,
                            onSelectCity = { viewModel.selectCityPreset(it) },
                            onUpdateGpsLocation = { lat, lon, city -> viewModel.updatePrayerCoordinates(lat, lon, city) },
                            onUpdatePrayerSettings = { viewModel.updatePrayerSettings(it) },
                            onToggleAdhanSound = { enabled ->
                                viewModel.saveNotificationSettings(
                                    bundle.localState.notificationSettings.copy(
                                        adhanSoundEnabled = enabled,
                                        prayersEnabled = enabled
                                    )
                                )
                            },
                            onSaveNotificationSettings = { viewModel.saveNotificationSettings(it) },
                            onTestMuezzinBell = {
                                val title = if (isArabic) {
                                    "المؤذن — ${bundle.localState.profile.city}"
                                } else {
                                    "Muezzin — ${bundle.localState.prayerSettings.cityName}"
                                }
                                val body = if (isArabic) {
                                    "الصلاة القادمة: ${bundle.countdown.nextPrayerNameAr} ${bundle.countdown.nextPrayerTimeAr}"
                                } else {
                                    "Next Prayer: ${bundle.countdown.nextPrayerNameEn} ${bundle.countdown.nextPrayerTimeEn}"
                                }
                                viewModel.triggerTestNotification(title, body)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("adhkar") {
                        AdhkarAndTasbeehScreen(
                            bundle = bundle,
                            strings = strings,
                            onToggleAdhkar = { viewModel.toggleAdhkarCompleted(it) },
                            onIncrementTasbeeh = { viewModel.incrementTasbeeh() },
                            onResetTasbeeh = { viewModel.resetTasbeeh() },
                            onSendSalawatTest = { viewModel.triggerSalawatNotification() },
                            onOpenElectronicTasbeeh = { navController.navigate("tasbeeh") },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("tasbeeh") {
                        ElectronicTasbeehScreen(
                            bundle = bundle,
                            strings = strings,
                            onIncrementTasbeeh = { viewModel.incrementTasbeeh() },
                            onResetTasbeeh = { viewModel.resetTasbeeh() },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("qibla") {
                        QiblaCompassScreen(
                            bundle = bundle,
                            onOpenCitySelector = { navController.navigate("prayer_times") },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("hijri_calendar") {
                        HijriMoonScreen(
                            bundle = bundle,
                            onOpenImsakiya = { navController.navigate("calendar") },
                            onOpenLastTenNights = { navController.navigate("last_ten_nights") },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("tasks") {
                        TaskManagerScreen(
                            bundle = bundle,
                            strings = strings,
                            onSaveTask = { viewModel.saveTask(it) },
                            onToggleTask = { viewModel.toggleTaskCompleted(it) },
                            onDeleteTask = { viewModel.deleteTask(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("challenges") {
                        ChallengesAndAchievementsScreen(
                            bundle = bundle,
                            strings = strings,
                            onIncrementChallenge = { viewModel.incrementChallenge(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("ai_assistant") {
                        AiAssistantScreen(
                            bundle = bundle,
                            messages = aiMessages,
                            aiState = aiState,
                            strings = strings,
                            onSendMessage = { msg, propose -> viewModel.sendAiMessage(msg, propose) },
                            onApplyProposal = { viewModel.applyAiProposal(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("calendar") {
                        MonthlyCalendarScreen(
                            bundle = bundle,
                            strings = strings,
                            onSelectDayAndOpenPlan = { d ->
                                viewModel.selectDay(d)
                                navigateTop("plan")
                            },
                            onUpdateOffsetAndLength = { off, days -> viewModel.updateRamadanDayOffset(off, days) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("sleep") {
                        SleepManagerScreen(
                            bundle = bundle,
                            strings = strings,
                            onSaveSleep = { bed, wake, nap -> viewModel.saveSleepRecord(bed, wake, nap) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("meals") {
                        MealAndShoppingScreen(
                            bundle = bundle,
                            strings = strings,
                            onSaveMeal = { viewModel.saveMeal(it) },
                            onDeleteMeal = { viewModel.deleteMeal(it) },
                            onSaveShopping = { viewModel.saveShoppingItem(it) },
                            onDeleteShopping = { viewModel.deleteShoppingItem(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("zakat") {
                        ZakatAndCharityScreen(
                            bundle = bundle,
                            strings = strings,
                            onAddCharity = { t, a, c, cat -> viewModel.addCharityRecord(t, a, c, cat) },
                            onDeleteCharity = { viewModel.deleteCharityRecord(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("last_ten_nights") {
                        LastTenNightsScreen(
                            bundle = bundle,
                            strings = strings,
                            onOpenQuran = { navigateTop("quran") },
                            onOpenAdhkar = { navigateTop("adhkar") },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("eid_mode") {
                        EidModeScreen(
                            bundle = bundle,
                            strings = strings,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("notifications") {
                        NotificationsScreen(
                            bundle = bundle,
                            strings = strings,
                            onSaveSettings = { viewModel.saveNotificationSettings(it) },
                            onTriggerTest = { t, b -> viewModel.triggerTestNotification(t, b) },
                            onTriggerSalawat = { viewModel.triggerSalawatNotification() },
                            onTriggerDhikr = { viewModel.triggerDhikrNotification() },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("profile") {
                        ProfileScreen(
                            bundle = bundle,
                            strings = strings,
                            exportJson = exportJson,
                            onExportData = { viewModel.exportUserData() },
                            onDismissExport = { viewModel.clearExportDialog() },
                            onDeleteAllData = {
                                viewModel.deleteAllData()
                                navController.navigate("home") {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                            onOpenSettings = { navigateTop("settings") },
                            onNavigate = { route ->
                                if (route in topTabRoutes) navigateTop(route) else navController.navigate(route)
                            },
                            onBack = null
                        )
                    }

                    composable("settings") {
                        SettingsScreen(
                            bundle = bundle,
                            strings = strings,
                            onSelectLanguage = { viewModel.setLanguage(it) },
                            onToggleDarkMode = { viewModel.setDarkMode(it) },
                            onOpenNotifications = { navController.navigate("notifications") },
                            onOpenPrayerTimes = { navController.navigate("prayer_times") },
                            onOpenPrivacy = { navController.navigate("privacy") },
                            onOpenHelp = { navController.navigate("help") },
                            onSaveNotificationSettings = { viewModel.saveNotificationSettings(it) },
                            onUpdatePrayerSettings = { viewModel.updatePrayerSettings(it) },
                            onUpdateHijriOffset = { viewModel.setHijriDayOffset(it) },
                            onBack = null
                        )
                    }

                    composable("privacy") {
                        PrivacyScreen(isArabic = isArabic, strings = strings, onBack = { navController.popBackStack() })
                    }

                    composable("help") {
                        HelpSupportScreen(isArabic = isArabic, strings = strings, onBack = { navController.popBackStack() })
                    }
                }
            }
        }
            }
        }
    }
}
