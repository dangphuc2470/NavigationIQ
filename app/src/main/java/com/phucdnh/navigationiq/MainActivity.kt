package com.phucdnh.navigationiq

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.text.TextUtils
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.roundToInt
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TurnRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.phucdnh.navigationiq.garmin.GarminManager
import com.phucdnh.navigationiq.history.TripHistoryManager
import com.phucdnh.navigationiq.model.NavigationInfo
import com.phucdnh.navigationiq.service.NavNotificationService
import com.phucdnh.navigationiq.update.AppUpdateInfo
import com.phucdnh.navigationiq.update.UpdateChecker
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// =============================================================================
// Material You Expressive palette (legacy token names retained for existing screens)
// =============================================================================
val IosBg = Color(0xFFF2F2F7)
val IosCard = Color(0xFFFFFFFF)
val IosBorder = Color(0xFFE5E5EA)
val IosTextPrimary = Color(0xFF1D1D1F)
val IosTextSecondary = Color(0xFF86868B)
val IosTextTertiary = Color(0xFFAEAEB2)
val IosBlue = Color(0xFF007AFF)
val IosGreen = Color(0xFF34C759)
val IosOrange = Color(0xFFFF9500)
val IosRed = Color(0xFFFF3B30)
val IosIndigo = Color(0xFF5856D6)
val IosTeal = Color(0xFF30B0C7)
val IosPillBg = Color(0xFFE5E5EA)

@Immutable
data class AppleThemePalette(
    val isDark: Boolean,
    val bg: Color,
    val card: Color,
    val cardSubtle: Color,
    val separator: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val pillTrack: Color,
    val pillThumb: Color,
    val blue: Color,
    val green: Color,
    val orange: Color,
    val red: Color,
    val indigo: Color,
    val glassFillTop: Color,
    val glassFillBottom: Color,
    val glassBorderLit: Color,
    val glassBorderShadow: Color,
    val glassShadowColor: Color
)

val LightApplePalette = AppleThemePalette(
    false, Color(0xFFFAF8EF), Color(0xFFFFFDF6), Color(0xFFEDF2E3),
    Color(0xFFD9DFD0), Color(0xFF10251A), Color(0xFF606960), Color(0xFF7A8377),
    Color(0xFFE6EEDB), Color(0xFF194F36), Color(0xFF194F36), Color(0xFF28734B),
    Color(0xFFEE8E28), Color(0xFFBA3B30), Color(0xFF476341),
    Color(0xFFEAF1DF), Color(0xFFEAF1DF), Color.Transparent, Color.Transparent, Color.Transparent
)
val DarkApplePalette = AppleThemePalette(
    true, Color(0xFF111810), Color(0xFF1B241A), Color(0xFF263323),
    Color(0xFF3C4836), Color(0xFFE7EEDC), Color(0xFFB7C4AE), Color(0xFF91A187),
    Color(0xFF303E2A), Color(0xFFB8D8A4), Color(0xFFB8D8A4), Color(0xFFADD39D),
    Color(0xFFFFB877), Color(0xFFFFB4A9), Color(0xFFBCD2AB),
    Color(0xFF263323), Color(0xFF263323), Color.Transparent, Color.Transparent, Color.Transparent
)

val LocalApplePalette = staticCompositionLocalOf { LightApplePalette }

// =============================================================================
// Language Configuration (English as default)
// =============================================================================
enum class AppLanguage(val code: String, val displayName: String) {
    EN("en", "English"),
    VI("vi", "Tiếng Việt")
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN }

// =============================================================================
// Navigation Page Definitions
// =============================================================================
enum class AppPage(
    val titleEn: String,
    val titleVi: String,
    val headerTitleEn: String,
    val headerTitleVi: String,
    val headerSubtitleEn: String,
    val headerSubtitleVi: String,
    val icon: ImageVector
) {
    DASHBOARD(
        titleEn = "Navigation",
        titleVi = "Điều hướng",
        headerTitleEn = "Dashboard",
        headerTitleVi = "Bảng điều khiển",
        headerSubtitleEn = "Turn-by-turn HUD & trip history",
        headerSubtitleVi = "Trung tâm chỉ đường & Lịch sử chuyến đi",
        icon = Icons.Default.Navigation
    ),
    WATCH_STUDIO(
        titleEn = "Watch",
        titleVi = "Đồng hồ",
        headerTitleEn = "Watch Studio",
        headerTitleVi = "Mặt đồng hồ",
        headerSubtitleEn = "Watch face layout & typography",
        headerSubtitleVi = "Tùy biến mặt đồng hồ & Cỡ chữ Garmin",
        icon = Icons.Default.Watch
    ),
    SYSTEM(
        titleEn = "Settings",
        titleVi = "Hệ thống",
        headerTitleEn = "System",
        headerTitleVi = "Hệ thống",
        headerSubtitleEn = "Connect IQ device & background runtime",
        headerSubtitleVi = "Kết nối Connect IQ & Quyền chạy nền",
        icon = Icons.Default.Settings
    ),
    CONSOLE(
        titleEn = "Logs",
        titleVi = "Nhật ký",
        headerTitleEn = "Console Logs",
        headerTitleVi = "Nhật ký",
        headerSubtitleEn = "Real-time Bluetooth packet telemetry",
        headerSubtitleVi = "Luồng gói tin Bluetooth thời gian thực",
        icon = Icons.Default.Code
    );

    fun title(isVi: Boolean) = if (isVi) titleVi else titleEn
    fun headerTitle(isVi: Boolean) = if (isVi) headerTitleVi else headerTitleEn
    fun headerSubtitle(isVi: Boolean) = if (isVi) headerSubtitleVi else headerSubtitleEn
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NavNotificationService.resumeService(this)
        GarminManager.initSdk(this)
        if (com.phucdnh.navigationiq.BuildConfig.DEBUG && intent?.getBooleanExtra("seed_demo", false) == true) {
            seedDebugDemoData(intent)
        }
        TripHistoryManager.init(this)
        setContent {
            MainScreen()
        }
    }

    private fun seedDebugDemoData(intent: Intent) {
        val prefs = getSharedPreferences("navigation_iq_prefs", Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val demoTrips = org.json.JSONArray().apply {
            put(org.json.JSONObject().apply {
                put("destination", "Landmark 81 SkyView")
                put("duration", "22m 15s")
                put("distance", "8.4 km")
                put("avgSpeed", "22.7 km/h")
                put("startTime", "18:10")
                put("endTime", "18:32")
                put("timestamp", now - 2 * 3600_000L)
                put("vehicle", "motorbike")
                put("scenery", "city")
                put("note", "Evening ride across Saigon Bridge")
                put("isLocked", true)
            })
            put(org.json.JSONObject().apply {
                put("destination", "Tan Son Nhat Airport")
                put("duration", "34m 40s")
                put("distance", "14.2 km")
                put("avgSpeed", "24.6 km/h")
                put("startTime", "14:05")
                put("endTime", "14:40")
                put("timestamp", now - 26 * 3600_000L)
                put("vehicle", "car")
                put("scenery", "city")
                put("note", "Terminal pickup via Nam Ky Khoi Nghia")
                put("isLocked", false)
            })
            put(org.json.JSONObject().apply {
                put("destination", "Vung Tau Front Beach")
                put("duration", "2h 12m")
                put("distance", "96.5 km")
                put("avgSpeed", "43.8 km/h")
                put("startTime", "06:30")
                put("endTime", "08:42")
                put("timestamp", now - 3 * 86400_000L)
                put("vehicle", "motorbike")
                put("scenery", "beach")
                put("note", "Coastal highway weekend ride")
                put("isLocked", true)
            })
            put(org.json.JSONObject().apply {
                put("destination", "Da Lat Pine Forest")
                put("duration", "48m 10s")
                put("distance", "18.6 km")
                put("avgSpeed", "23.2 km/h")
                put("startTime", "07:15")
                put("endTime", "08:03")
                put("timestamp", now - 6 * 86400_000L)
                put("vehicle", "bicycle")
                put("scenery", "forest")
                put("note", "Morning loop through pine hills")
                put("isLocked", false)
            })
            put(org.json.JSONObject().apply {
                put("destination", "Saigon Riverfront Park")
                put("duration", "38m 05s")
                put("distance", "3.2 km")
                put("avgSpeed", "5.1 km/h")
                put("startTime", "17:20")
                put("endTime", "17:58")
                put("timestamp", now - 9 * 86400_000L)
                put("vehicle", "walk")
                put("scenery", "field")
                put("note", "Sunset walk")
                put("isLocked", false)
            })
        }
        prefs.edit()
            .putBoolean("has_seen_tester_invite_v107", true)
            .putBoolean("trip_history_enabled", true)
            .putString("trip_history_json", demoTrips.toString())
            .putBoolean("apple_dark_mode", intent.getBooleanExtra("demo_dark", false))
            .putString("app_language", "en")
            .apply()
        GarminManager.seedDemoWatch()
    }

    override fun onResume() {
        super.onResume()
        NavNotificationService.resumeService(this)
        GarminManager.loadDevices(this)
    }
}

// =============================================================================
// Root Apple Liquid Glass Scaffold & Page Host
// =============================================================================
@Composable
fun MainScreen() {
    val context = LocalContext.current
    val sharedPrefs = remember { context.getSharedPreferences("navigation_iq_prefs", Context.MODE_PRIVATE) }
    var isDarkTheme by remember { mutableStateOf(sharedPrefs.getBoolean("apple_dark_mode", false)) }
    val palette = if (isDarkTheme) DarkApplePalette else LightApplePalette

    val rootView = androidx.compose.ui.platform.LocalView.current
    if (!rootView.isInEditMode) {
        SideEffect {
            val window = (rootView.context as? android.app.Activity)?.window
            if (window != null) {
                val controller = androidx.core.view.WindowCompat.getInsetsController(window, rootView)
                controller.isAppearanceLightStatusBars = !isDarkTheme
                controller.isAppearanceLightNavigationBars = !isDarkTheme
            }
        }
    }

    val savedLangCode = remember { sharedPrefs.getString("app_language", "en") ?: "en" }
    var currentLanguage by remember { mutableStateOf(if (savedLangCode == "vi") AppLanguage.VI else AppLanguage.EN) }
    val isVi = currentLanguage == AppLanguage.VI

    val isInstalledFromPlayStore = remember {
        try {
            val installer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getInstallerPackageName(context.packageName)
            }
            installer == "com.android.vending"
        } catch (e: Exception) {
            false
        }
    }

    var showTesterInviteDialog by remember {
        mutableStateOf(
            !isInstalledFromPlayStore && !sharedPrefs.getBoolean("has_seen_tester_invite_v107", false)
        )
    }

    val demoInitialPage = remember {
        val actIntent = (context as? android.app.Activity)?.intent
        if (com.phucdnh.navigationiq.BuildConfig.DEBUG && actIntent?.getBooleanExtra("seed_demo", false) == true) {
            AppPage.entries[actIntent.getIntExtra("demo_page", 0).coerceIn(0, AppPage.entries.lastIndex)]
        } else {
            AppPage.DASHBOARD
        }
    }
    var activePage by remember { mutableStateOf(demoInitialPage) }
    val pagerState = rememberPagerState(
        initialPage = activePage.ordinal,
        pageCount = { AppPage.entries.size }
    )
    val coroutineScope = rememberCoroutineScope()
    var updateInfo by remember { mutableStateOf<AppUpdateInfo?>(null) }

    LaunchedEffect(Unit) {
        val info = UpdateChecker.checkForUpdate(context, isManualCheck = false)
        if (info != null) {
            updateInfo = info
        }
    }

    LaunchedEffect(pagerState.settledPage) {
        activePage = AppPage.entries[pagerState.settledPage]
    }

    val navigateToPage: (AppPage) -> Unit = { targetPage ->
        activePage = targetPage
        coroutineScope.launch {
            pagerState.animateScrollToPage(targetPage.ordinal)
        }
    }
    var isNotificationPermissionGranted by remember { mutableStateOf(isNotificationServiceEnabled(context)) }
    var isBatteryOptIgnored by remember { mutableStateOf(isBatteryOptimizationIgnored(context)) }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val postNotificationLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { /* System updates notification channel */ }

        LaunchedEffect(Unit) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                postNotificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isNotificationPermissionGranted = isNotificationServiceEnabled(context)
                isBatteryOptIgnored = isBatteryOptimizationIgnored(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val currentNavInfo by NavNotificationService.currentNavigationInfo.collectAsState()
    val isHeartbeatLive by GarminManager.isHeartbeatLiveFlow.collectAsState()
    val isWatchFound by GarminManager.isWatchFoundFlow.collectAsState()
    val watchName by GarminManager.watchNameFlow.collectAsState()
    val sentCount by GarminManager.sentCountFlow.collectAsState()
    val logs by GarminManager.logsFlow.collectAsState()

    var simulatedNavInfo by remember { mutableStateOf<NavigationInfo?>(null) }
    val effectiveNavInfo = simulatedNavInfo ?: currentNavInfo
    val isLiveFromMaps = (simulatedNavInfo == null && currentNavInfo != null)

    CompositionLocalProvider(
        LocalApplePalette provides palette,
        LocalAppLanguage provides currentLanguage
    ) {
        MaterialTheme(
            colorScheme = if (isDarkTheme) {
                darkColorScheme(
                    primary = palette.blue,
                    background = palette.bg,
                    surface = palette.card,
                    onSurface = palette.textPrimary
                )
            } else {
                lightColorScheme(
                    primary = palette.blue,
                    background = palette.bg,
                    surface = palette.card,
                    onSurface = palette.textPrimary
                )
            }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.bg)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // 1. TOP NAVIGATION HEADER
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.bg)
                            .statusBarsPadding()
                            .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 10.dp)
                    ) {
                        AppleFloatingHeader(
                            page = activePage,
                            watchName = watchName,
                            isHeartbeatLive = isHeartbeatLive,
                            isDarkTheme = isDarkTheme,
                            isVi = isVi,
                            onRefreshWatch = {
                                GarminManager.loadDevices(context)
                                GarminManager.sendPing()
                            },
                            onOpenSettings = { navigateToPage(AppPage.SYSTEM) }
                        )
                    }

                    // 2. UNDERLYING CONTENT LAYER (SWIPEABLE HORIZONTAL PAGER)
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) { pageIndex ->
                        when (AppPage.entries[pageIndex]) {
                            AppPage.DASHBOARD -> DashboardPage(
                                effectiveNavInfo = effectiveNavInfo,
                                isLiveFromMaps = isLiveFromMaps,
                                isHeartbeatLive = isHeartbeatLive,
                                isWatchFound = isWatchFound,
                                watchName = watchName,
                                sentCount = sentCount,
                                isNotificationGranted = isNotificationPermissionGranted,
                                isBatteryOptIgnored = isBatteryOptIgnored,
                                isVi = isVi,
                                onSendSimulation = { mock ->
                                    simulatedNavInfo = mock
                                    GarminManager.sendNavigationInfo(context, mock)
                                },
                                onClearSimulation = {
                                    simulatedNavInfo = null
                                    GarminManager.sendNavigationEnd(context)
                                },
                                onNavigateToSystem = { navigateToPage(AppPage.SYSTEM) },
                                onNavigateToWatchStudio = { navigateToPage(AppPage.WATCH_STUDIO) },
                                isInstalledFromPlayStore = isInstalledFromPlayStore,
                                onOpenTesterInvite = { showTesterInviteDialog = true }
                            )

                            AppPage.WATCH_STUDIO -> WatchStudioPage(
                                previewNavInfo = effectiveNavInfo,
                                isVi = isVi
                            )

                            AppPage.SYSTEM -> SystemSettingsPage(
                                isNotificationGranted = isNotificationPermissionGranted,
                                isBatteryOptIgnored = isBatteryOptIgnored,
                                isWatchFound = isWatchFound,
                                isHeartbeatLive = isHeartbeatLive,
                                watchName = watchName,
                                sentCount = sentCount,
                                currentLanguage = currentLanguage,
                                isVi = isVi,
                                isDarkTheme = isDarkTheme,
                                onToggleTheme = {
                                    val next = !isDarkTheme
                                    isDarkTheme = next
                                    sharedPrefs.edit().putBoolean("apple_dark_mode", next).apply()
                                },
                                onSelectLanguage = { lang ->
                                    currentLanguage = lang
                                    sharedPrefs.edit().putString("app_language", lang.code).apply()
                                },
                                onTriggerUpdate = { info ->
                                    updateInfo = info
                                },
                                isInstalledFromPlayStore = isInstalledFromPlayStore,
                                onOpenTesterInvite = { showTesterInviteDialog = true },
                                onSendSimulation = { mock ->
                                    simulatedNavInfo = mock
                                    GarminManager.sendNavigationInfo(context, mock)
                                }
                            )

                            AppPage.CONSOLE -> ConsoleLogPage(
                                logs = logs,
                                sentCount = sentCount,
                                isHeartbeatLive = isHeartbeatLive,
                                isVi = isVi
                            )
                        }
                    }
                }

                // 3. INSET FLOATING LIQUID GLASS TAB BAR
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    palette.bg.copy(alpha = 0.88f),
                                    palette.bg
                                )
                            )
                        )
                        .navigationBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 6.dp)
                ) {
                    AppleFloatingBottomBar(
                        activePage = activePage,
                        pagerPosition = pagerState.currentPage + pagerState.currentPageOffsetFraction,
                        isPagerDragging = pagerState.interactionSource.collectIsDraggedAsState().value,
                        hasActiveNavigation = effectiveNavInfo != null,
                        isVi = isVi,
                        onSelectPage = navigateToPage,
                        onQuickAction = {
                            if (effectiveNavInfo != null) {
                                simulatedNavInfo = null
                                GarminManager.sendNavigationEnd(context)
                            } else {
                                val quickMock = NavigationInfo(
                                    isPublicTransport = true,
                                    units = "km",
                                    eta = "17:45",
                                    length = "4.6 km",
                                    duration = "12 min",
                                    distance = "350 m",
                                    signs = if (isVi) "Rẽ phải vào đường Nguyễn Huệ" else "Turn right onto Main Street",
                                    progress = 42
                                )
                                simulatedNavInfo = quickMock
                                GarminManager.sendNavigationInfo(context, quickMock)
                            }
                        }
                    )
                }

                if (updateInfo != null) {
                    val info = updateInfo!!
                    UpdateDialog(
                        updateInfo = info,
                        isVi = isVi,
                        onDismiss = { updateInfo = null },
                        onSkipVersion = {
                            UpdateChecker.setSkippedVersion(context, info.versionName)
                            updateInfo = null
                        },
                        onUpdateNow = {
                            val isPlayStore = try {
                                val installer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                    context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
                                } else {
                                    @Suppress("DEPRECATION")
                                    context.packageManager.getInstallerPackageName(context.packageName)
                                }
                                installer == "com.android.vending"
                            } catch (e: Exception) {
                                false
                            }

                            if (isPlayStore) {
                                UpdateChecker.openPlayStore(context)
                            } else {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(info.apkDownloadUrl)).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    UpdateChecker.openPlayStore(context)
                                }
                            }
                            updateInfo = null
                        }
                    )
                }

                if (showTesterInviteDialog && updateInfo == null) {
                    TesterInviteDialog(
                        isVi = isVi,
                        onDismiss = {
                            sharedPrefs.edit().putBoolean("has_seen_tester_invite_v107", true).apply()
                            showTesterInviteDialog = false
                        }
                    )
                }
            }
        }
    }
}

// =============================================================================
// Liquid Glass Floating Components (Strictly for Navigation Layer)
// =============================================================================
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 999.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    content: @Composable RowScope.() -> Unit
) {
    val palette = LocalApplePalette.current
    val shape = RoundedCornerShape(cornerRadius)

    Row(
        modifier = modifier
            .shadow(
                elevation = 18.dp,
                shape = shape,
                ambientColor = palette.glassShadowColor,
                spotColor = palette.glassShadowColor
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(palette.glassFillTop, palette.glassFillBottom)
                ),
                shape = shape
            )
            .border(
                width = 0.8.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(palette.glassBorderLit, palette.glassBorderShadow)
                ),
                shape = shape
            )
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
fun LiquidGlassCircleButton(
    icon: ImageVector,
    contentDescription: String?,
    tint: Color = LocalApplePalette.current.textPrimary,
    size: Dp = 42.dp,
    onClick: () -> Unit
) {
    val palette = LocalApplePalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glass_btn_scale"
    )

    Box(
        modifier = Modifier
            .scale(scale)
            .size(size)
            .shadow(
                elevation = 12.dp,
                shape = CircleShape,
                ambientColor = palette.glassShadowColor,
                spotColor = palette.glassShadowColor
            )
            .clip(CircleShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(palette.glassFillTop, palette.glassFillBottom)
                ),
                shape = CircleShape
            )
            .border(
                width = 0.8.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(palette.glassBorderLit, palette.glassBorderShadow)
                ),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun AppleFloatingHeader(
    page: AppPage,
    watchName: String?,
    isHeartbeatLive: Boolean,
    isDarkTheme: Boolean,
    isVi: Boolean,
    onRefreshWatch: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val palette = LocalApplePalette.current
    var menu by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("NAVIGATION IQ", fontSize = 9.sp, letterSpacing = 3.sp,
                fontWeight = FontWeight.Bold, color = palette.blue)
            AnimatedContent(
                targetState = page.headerTitle(isVi),
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                },
                label = "header_title"
            ) { titleText ->
                Text(
                    text = titleText,
                    fontSize = 34.sp,
                    lineHeight = 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary
                )
            }
        }
        Box {
            FilledTonalIconButton(onClick = { menu = true },
                colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = palette.pillTrack, contentColor = palette.blue)) {
                Icon(Icons.Default.PersonOutline, contentDescription = if (isVi) "Tùy chọn" else "Options")
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text(if (isVi) "Cài đặt" else "Settings") }, onClick = { menu = false; onOpenSettings() })
                DropdownMenuItem(text = { Text(if (isVi) "Quét lại đồng hồ" else "Rescan watch") }, onClick = { menu = false; onRefreshWatch() })
            }
        }
    }
}

@Composable
fun AppleFloatingBottomBar(
    activePage: AppPage,
    pagerPosition: Float,
    isPagerDragging: Boolean,
    hasActiveNavigation: Boolean,
    isVi: Boolean,
    onSelectPage: (AppPage) -> Unit,
    onQuickAction: () -> Unit
) {
    val palette = LocalApplePalette.current
    val pages = AppPage.entries
    val pageCount = pages.size

    val coroutineScope = rememberCoroutineScope()
    val indicatorOffset = remember { Animatable(activePage.ordinal.toFloat()) }
    var isBarDragging by remember { mutableStateOf(false) }

    // Chỉ đồng bộ real-time với pagerPosition khi người dùng ĐANG THỰC SỰ VUỐT TRÊN MÀN HÌNH NỘI DUNG
    LaunchedEffect(pagerPosition, isPagerDragging) {
        if (!isBarDragging && isPagerDragging) {
            indicatorOffset.snapTo(pagerPosition.coerceIn(0f, (pageCount - 1).toFloat()))
        }
    }

    // Khi activePage đổi từ bên ngoài (như Header menu) và không có cử chỉ vuốt nào đang diễn ra
    LaunchedEffect(activePage) {
        if (!isBarDragging && !isPagerDragging) {
            indicatorOffset.animateTo(
                targetValue = activePage.ordinal.toFloat(),
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    val currentPosition = indicatorOffset.value.coerceIn(0f, (pageCount - 1).toFloat())
    val fontScale = LocalDensity.current.fontScale
    val barHeight = if (fontScale > 1.05f) {
        (52f + (fontScale - 1f) * 22f).coerceAtMost(62f).dp
    } else {
        52.dp
    }
    val pillRadius = barHeight / 2

    Surface(
        color = palette.card,
        shape = RoundedCornerShape(if (fontScale > 1.05f) (barHeight / 2 + 6.dp) else 36.dp),
        border = BorderStroke(0.8.dp, palette.separator),
        shadowElevation = 3.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp)
                .pointerInput(pageCount) {
                    val availableWidthPx = size.width.toFloat()
                    val tabWidthPx = availableWidthPx / pageCount.toFloat()
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val downX = down.position.x
                        var isDrag = false
                        var lastX = downX

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                // Thả ngón tay ra!
                                val targetIndex = if (isDrag) {
                                    kotlin.math.round(indicatorOffset.value).toInt().coerceIn(0, pageCount - 1)
                                } else {
                                    (downX / tabWidthPx).toInt().coerceIn(0, pageCount - 1)
                                }
                                isBarDragging = false
                                onSelectPage(pages[targetIndex])
                                coroutineScope.launch {
                                    indicatorOffset.animateTo(
                                        targetValue = targetIndex.toFloat(),
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                                break
                            } else {
                                val dx = kotlin.math.abs(change.position.x - downX)
                                if (dx > 8f || isDrag) {
                                    if (!isDrag) {
                                        isDrag = true
                                        isBarDragging = true
                                    }
                                    change.consume()
                                    lastX = change.position.x
                                    val rawProgress = ((lastX / tabWidthPx) - 0.5f).coerceIn(0f, (pageCount - 1).toFloat())
                                    coroutineScope.launch {
                                        indicatorOffset.snapTo(rawProgress)
                                    }
                                }
                            }
                        }
                    }
                }
        ) {
            val tabWidth = maxWidth / pageCount
            val pillOffset = tabWidth * currentPosition

            // 1. Sliding Pill Background
            Box(
                modifier = Modifier
                    .offset(x = pillOffset)
                    .width(tabWidth)
                    .height(barHeight)
                    .padding(horizontal = 2.dp)
                    .clip(RoundedCornerShape(pillRadius))
                    .background(palette.blue)
            )

            // 2. Tab Items Layer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight),
                verticalAlignment = Alignment.CenterVertically
            ) {
                pages.forEachIndexed { index, page ->
                    val distance = kotlin.math.abs(currentPosition - index)
                    val activeFraction = (1f - distance).coerceIn(0f, 1f)
                    val activeColor = if (palette.isDark) palette.bg else Color.White
                    val inactiveColor = palette.textSecondary
                    val foreground = lerp(inactiveColor, activeColor, activeFraction)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = if (fontScale > 1.05f) 2.dp else 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = page.icon,
                            contentDescription = null,
                            tint = foreground,
                            modifier = Modifier.size(if (fontScale > 1.15f) 21.dp else 24.dp)
                        )
                        Spacer(modifier = Modifier.height(if (fontScale > 1.15f) 1.dp else 2.dp))
                        Text(
                            text = page.title(isVi),
                            color = foreground,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = if (activeFraction > 0.45f) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

// =============================================================================
// PAGE 1: COCKPIT PAGE (Live Navigation & Quick Route Simulator)
// =============================================================================
private data class SimulatedRoutePreset(
    val labelEn: String,
    val labelVi: String,
    val subtitleEn: String,
    val subtitleVi: String,
    val distance: String,
    val signsEn: String,
    val signsVi: String,
    val eta: String,
    val duration: String,
    val length: String,
    val progress: Int
)

private val QuickSimulationPresets = listOf(
    SimulatedRoutePreset(
        labelEn = "City • Turn Right",
        labelVi = "Nội đô • Rẽ phải",
        subtitleEn = "Main Street (350 m)",
        subtitleVi = "Nguyễn Huệ (350 m)",
        distance = "350 m",
        signsEn = "Turn right onto Main Street",
        signsVi = "Rẽ phải vào đường Nguyễn Huệ",
        eta = "17:45",
        duration = "12 min",
        length = "4.6 km",
        progress = 45
    ),
    SimulatedRoutePreset(
        labelEn = "Highway • Straight",
        labelVi = "Cao tốc • Đi thẳng",
        subtitleEn = "Highway 1 (2.8 km)",
        subtitleVi = "Quốc lộ 1A (2.8 km)",
        distance = "2.8 km",
        signsEn = "Continue straight on Highway 1 towards City Center",
        signsVi = "Đi thẳng theo Quốc lộ 1A hướng Trung tâm",
        eta = "18:10",
        duration = "28 min",
        length = "19.4 km",
        progress = 68
    ),
    SimulatedRoutePreset(
        labelEn = "Roundabout • Exit 2",
        labelVi = "Vòng xuyến • Lối ra 2",
        subtitleEn = "Parkway (120 m)",
        subtitleVi = "Điện Biên Phủ (120 m)",
        distance = "120 m",
        signsEn = "At the roundabout, take the 2nd exit onto Parkway",
        signsVi = "Tại vòng xuyến, đi theo lối ra thứ 2 vào Điện Biên Phủ",
        eta = "17:38",
        duration = "6 min",
        length = "1.8 km",
        progress = 82
    ),
    SimulatedRoutePreset(
        labelEn = "Arrived",
        labelVi = "Đến nơi",
        subtitleEn = "Lotte Mart",
        subtitleVi = "Lotte Mart",
        distance = "0 m",
        signsEn = "Arrived · Lotte Mart",
        signsVi = "Đã đến · Lotte Mart",
        eta = "17:45",
        duration = "22 min",
        length = "8.4 km",
        progress = 100
    )
)

@Composable
fun DashboardPage(
    effectiveNavInfo: NavigationInfo?,
    isLiveFromMaps: Boolean = false,
    isHeartbeatLive: Boolean,
    isWatchFound: Boolean,
    watchName: String?,
    sentCount: Int,
    isNotificationGranted: Boolean = true,
    isBatteryOptIgnored: Boolean,
    isVi: Boolean,
    onSendSimulation: (NavigationInfo) -> Unit,
    onClearSimulation: () -> Unit,
    onNavigateToSystem: () -> Unit,
    onNavigateToWatchStudio: () -> Unit,
    isInstalledFromPlayStore: Boolean = false,
    onOpenTesterInvite: () -> Unit = {}
) {
    val context = LocalContext.current
    val p = LocalApplePalette.current
    val sharedPrefs = remember { context.getSharedPreferences("navigation_iq_prefs", Context.MODE_PRIVATE) }
    var isTesterCardDismissed by remember {
        mutableStateOf(sharedPrefs.getBoolean("hide_tester_card", false))
    }
    val lastTripSummary by com.phucdnh.navigationiq.service.NavNotificationService.lastTripSummaryFlow.collectAsState()
    fun send(preset: SimulatedRoutePreset) {
        onSendSimulation(NavigationInfo(isPublicTransport = true, units = "km", eta = preset.eta,
            length = preset.length, duration = preset.duration, distance = preset.distance,
            signs = if (isVi) preset.signsVi else preset.signsEn, progress = preset.progress))
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!isNotificationGranted || !isBatteryOptIgnored) item {
            Surface(onClick = {
                if (!isNotificationGranted) context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                else requestIgnoreBatteryOptimizations(context)
            }, color = if (p.isDark) Color(0xFF53331F) else Color(0xFFFFE5D0), shape = RoundedCornerShape(24.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, null, tint = if (p.isDark) Color(0xFFFFB877) else Color(0xFFE7742E), modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(if (!isNotificationGranted) { if (isVi) "Cho phép đọc thông báo" else "Allow notification access" }
                            else { if (isVi) "Cho phép hoạt động nền" else "Allow background activity" }, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                        Text(if (!isNotificationGranted) { if (isVi) "Cần quyền đọc thông báo để lấy chỉ đường từ Google Maps." else "Required to capture turn-by-turn directions from Google Maps." }
                            else { if (isVi) "Giữ kết nối đồng hồ khi tắt màn hình." else "Keep your watch connected in the background." }, fontSize = 11.sp, color = p.textSecondary)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = p.orange)
                }
            }
        }
        if (!isInstalledFromPlayStore && !isTesterCardDismissed) item {
            Surface(
                onClick = onOpenTesterInvite,
                color = if (p.isDark) Color(0xFF1E2D24) else Color(0xFFE2F0D9),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(0.8.dp, p.green.copy(alpha = 0.35f))
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(38.dp).background(p.green.copy(alpha = 0.16f), Cookie4SidedShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_store),
                            contentDescription = null,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = if (isVi) "Đã có mặt trên Google Play" else "Now on Google Play",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.textPrimary
                        )
                        Text(
                            text = if (isVi) "Cài qua CH Play để nhận cập nhật tự động" else "Install from Play Store for automatic updates",
                            fontSize = 11.sp,
                            color = p.textSecondary
                        )
                    }
                    IconButton(
                        onClick = {
                            isTesterCardDismissed = true
                            sharedPrefs.edit().putBoolean("hide_tester_card", true).apply()
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Dismiss",
                            tint = p.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
        if (lastTripSummary != null) item {
            ExpressivePanel {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(34.dp).background(p.pillTrack, CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Check, null, tint = p.blue, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(if (isVi) "ĐÃ ĐẾN ĐIỂM ĐẾN" else "ARRIVED AT DESTINATION", Modifier.weight(1f), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = p.blue)
                        IconButton(onClick = { com.phucdnh.navigationiq.service.NavNotificationService.setSimulatedTripSummary(null) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, "Dismiss", tint = p.textSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(lastTripSummary!!.destination, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = p.textPrimary)
                    HorizontalDivider(color = p.separator)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(if (isVi) "THỜI GIAN" else "TIME", fontSize = 10.sp, color = p.textSecondary, fontWeight = FontWeight.Bold)
                            Text(lastTripSummary!!.duration, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = p.blue)
                        }
                        Column {
                            Text(if (isVi) "QUÃNG ĐƯỜNG" else "DISTANCE", fontSize = 10.sp, color = p.textSecondary, fontWeight = FontWeight.Bold)
                            Text(lastTripSummary!!.distance, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                        }
                        Column {
                            Text(if (isVi) "TỐC ĐỘ TB" else "AVG SPEED", fontSize = 10.sp, color = p.textSecondary, fontWeight = FontWeight.Bold)
                            Text(lastTripSummary!!.avgSpeed, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                        }
                    }
                }
            }
        }
        item {
            ExpressivePanel(tonal = false, ornament = true) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(72.dp).background(p.pillTrack, WatchBadgeShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Watch, null, tint = p.blue, modifier = Modifier.size(38.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(watchName?.takeUnless { it.equals("Simulator", true) } ?: "Garmin Watch", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).background(if (isHeartbeatLive) p.green else p.orange, CircleShape))
                            Spacer(Modifier.width(6.dp))
                            Text(when {
                                isHeartbeatLive -> if (isVi) "Đã kết nối" else "Connected"
                                isWatchFound -> if (isVi) "Chờ mở app đồng hồ" else "Waiting for watch app"
                                else -> if (isVi) "Chưa tìm thấy đồng hồ" else "No watch found"
                            }, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = p.textPrimary)

                            val watchBattery by com.phucdnh.navigationiq.garmin.GarminManager.watchBatteryFlow.collectAsState()
                            val watchDrainRate by com.phucdnh.navigationiq.garmin.GarminManager.watchDrainRateFlow.collectAsState()
                            if (watchBattery != null) {
                                Spacer(Modifier.width(8.dp))
                                val drainStr = if ((watchDrainRate ?: 0f) > 0f) " (-${String.format(java.util.Locale.US, "%.1f", watchDrainRate)}%/h)" else ""
                                Text("Battery: ${watchBattery!!.toInt()}%$drainStr", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.blue)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(if (isHeartbeatLive) { if (isVi) "Đã gửi $sentCount gói tin." else "$sentCount packets sent." }
                            else if (isWatchFound) { if (isVi) "Mở app trên đồng hồ để kết nối." else "Open the app on your watch to connect." }
                            else { if (isVi) "Mở Garmin Connect để tìm thiết bị." else "Open Garmin Connect to find your watch." }, fontSize = 11.sp, color = p.textSecondary)
                    }
                }
                HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = p.separator)
                Row(Modifier.fillMaxWidth().clickable(onClick = onNavigateToWatchStudio).padding(horizontal = 18.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Tune, null, tint = p.blue, modifier = Modifier.size(20.dp))
                    Text(if (isVi) "Tùy chỉnh HUD" else "Customize HUD", Modifier.weight(1f).padding(start = 14.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = p.blue)
                }
            }
        }
        item {
            ExpressivePanel(ornament = true) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (effectiveNavInfo == null) { if (isVi) "Sẵn sàng lên đường" else "Ready when you are" }
                        else { if (isLiveFromMaps) { if (isVi) "Đang dẫn đường" else "Live navigation" } else { if (isVi) "Đang mô phỏng" else "Route simulation" } },
                        fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = p.textPrimary)
                    if (effectiveNavInfo != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val bitmap = effectiveNavInfo.bitmap
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Turn direction",
                                    modifier = Modifier.size(48.dp),
                                    colorFilter = ColorFilter.tint(p.blue)
                                )
                            } else {
                                Icon(Icons.Default.TurnRight, null, tint = p.blue, modifier = Modifier.size(42.dp))
                            }
                            Column(Modifier.padding(start = 12.dp)) {
                                Text(effectiveNavInfo.distance, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                                Text(effectiveNavInfo.signs, fontSize = 14.sp, color = p.textPrimary)
                            }
                        }
                        if (effectiveNavInfo.progress in 0..100) LinearProgressIndicator(progress = { effectiveNavInfo.progress / 100f }, modifier = Modifier.fillMaxWidth(), color = p.blue, trackColor = p.pillTrack)
                        val metaParts = listOf(effectiveNavInfo.eta, effectiveNavInfo.duration, effectiveNavInfo.length)
                            .map { it.trim() }
                            .filter { it.isNotEmpty() && it != "." && it != "·" && it != "-" }
                        if (metaParts.isNotEmpty()) {
                            Text(metaParts.joinToString("  ·  "), color = p.textSecondary, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onClearSimulation,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, p.blue)
                        ) {
                            Text(if (isVi) "Kết thúc chỉ đường" else "End navigation", color = p.blue, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text(if (isVi) "Gửi chỉ đường thẳng đến cổ tay bạn." else "Send directions straight to your wrist.", fontSize = 13.sp, color = p.textSecondary)
                        Button(onClick = {
                            val launch = context.packageManager.getLaunchIntentForPackage("com.google.android.apps.maps")
                                ?: Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com"))
                            context.startActivity(launch)
                        }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = p.blue, contentColor = if (p.isDark) p.bg else Color.White)) {
                            Icon(Icons.Default.Navigation, null, modifier = Modifier.size(27.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(if (isVi) "Mở Google Maps" else "Open Google Maps", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { send(QuickSimulationPresets.first()) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, p.blue)
                        ) {
                            Icon(Icons.Default.PlayArrow, null, tint = p.blue, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (isVi) "Thử lộ trình" else "Test a route", color = p.blue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        item {
            val isHistoryEnabled by TripHistoryManager.isEnabledFlow.collectAsState()
            val tripHistory by TripHistoryManager.historyFlow.collectAsState()
            val selectedVehicle by TripHistoryManager.selectedVehicleFlow.collectAsState()
            val selectedScenery by TripHistoryManager.selectedSceneryFlow.collectAsState()
            var showDisableHistoryDialog by remember { mutableStateOf(false) }
            var showConfirmClearDialog by remember { mutableStateOf(false) }
            val demoTripIdx = remember {
                val actIntent = (context as? android.app.Activity)?.intent
                if (com.phucdnh.navigationiq.BuildConfig.DEBUG && actIntent?.getBooleanExtra("seed_demo", false) == true) {
                    actIntent.getIntExtra("demo_trip_index", -1).takeIf { it >= 0 }
                } else null
            }
            var selectedTripIndex by remember { mutableStateOf<Int?>(demoTripIdx) }
            var pendingDeleteTripIndex by remember { mutableStateOf<Int?>(null) }
            var pendingUnlockTripIndex by remember { mutableStateOf<Int?>(null) }

            val activeDetailTrip = selectedTripIndex?.let { tripHistory.getOrNull(it) }
            if (activeDetailTrip != null && selectedTripIndex != null) {
                val idx = selectedTripIndex!!
                var isEditing by remember(idx) { mutableStateOf(false) }
                var draftVehicle by remember(idx, activeDetailTrip.vehicle) { mutableStateOf(activeDetailTrip.vehicle) }
                var draftScenery by remember(idx, activeDetailTrip.scenery) { mutableStateOf(activeDetailTrip.scenery) }
                var draftNote by remember(idx, activeDetailTrip.note) { mutableStateOf(activeDetailTrip.note) }

                val fullDateStr = remember(activeDetailTrip.timestamp) {
                    val sdf = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
                    sdf.format(java.util.Date(activeDetailTrip.timestamp))
                }
                val arrivalFallback = remember(activeDetailTrip.timestamp) {
                    val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                    sdf.format(java.util.Date(activeDetailTrip.timestamp))
                }
                val sceneryKeys = listOf("city", "field", "beach", "forest", "mountain")
                val vehicleOptions = listOf(
                    "motorbike" to R.drawable.ic_vehicle_motorbike,
                    "car" to R.drawable.ic_vehicle_car,
                    "bicycle" to R.drawable.ic_vehicle_bicycle,
                    "walk" to R.drawable.ic_vehicle_walk
                )

                androidx.compose.ui.window.Dialog(
                    onDismissRequest = {
                        isEditing = false
                        selectedTripIndex = null
                    }
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = p.card,
                        shadowElevation = 12.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = activeDetailTrip.destination.ifBlank { if (isVi) "Điểm đến" else "Destination" },
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = p.textPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = fullDateStr,
                                        fontSize = 12.sp,
                                        color = p.textSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    onClick = {
                                        if (activeDetailTrip.isLocked) {
                                            pendingUnlockTripIndex = idx
                                        } else {
                                            TripHistoryManager.setTripLocked(context, idx, true)
                                        }
                                    },
                                    shape = CircleShape,
                                    color = if (activeDetailTrip.isLocked) p.blue.copy(alpha = 0.14f) else p.pillTrack
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = if (activeDetailTrip.isLocked) "Locked" else "Lock",
                                            tint = if (activeDetailTrip.isLocked) p.blue else p.textSecondary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (activeDetailTrip.isLocked) {
                                                if (isVi) "Đã khóa" else "Locked"
                                            } else {
                                                if (isVi) "Khóa" else "Lock"
                                            },
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (activeDetailTrip.isLocked) p.blue else p.textSecondary
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(168.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(p.pillTrack)
                                    .border(0.75.dp, p.separator.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            ) {
                                val isNight = isNightTrip(activeDetailTrip.timestamp)
                                TripArtworkThumbnail(
                                    vehicle = if (isEditing) draftVehicle else activeDetailTrip.vehicle,
                                    scenery = if (isEditing) draftScenery else activeDetailTrip.scenery,
                                    isNight = isNight,
                                    modifier = Modifier.fillMaxSize()
                                )

                                if (!isEditing) {
                                    Surface(
                                        onClick = {
                                            draftVehicle = activeDetailTrip.vehicle
                                            draftScenery = activeDetailTrip.scenery
                                            draftNote = activeDetailTrip.note
                                            isEditing = true
                                        },
                                        shape = CircleShape,
                                        color = p.card.copy(alpha = 0.92f),
                                        border = BorderStroke(0.75.dp, p.separator),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = if (isVi) "Chỉnh sửa" else "Edit",
                                                tint = p.blue,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = if (isVi) "Sửa" else "Edit",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = p.blue
                                            )
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .fillMaxWidth()
                                            .padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = p.card.copy(alpha = 0.92f),
                                            border = BorderStroke(0.75.dp, p.separator)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                vehicleOptions.forEach { (key, iconRes) ->
                                                    val selected = draftVehicle == key
                                                    Surface(
                                                        onClick = { draftVehicle = key },
                                                        shape = CircleShape,
                                                        color = if (selected) p.blue else Color.Transparent,
                                                        modifier = Modifier.size(28.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(
                                                                painter = androidx.compose.ui.res.painterResource(id = iconRes),
                                                                contentDescription = key,
                                                                tint = if (selected) (if (p.isDark) p.bg else Color.White) else p.textSecondary,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                onClick = {
                                                    draftVehicle = activeDetailTrip.vehicle
                                                    draftScenery = activeDetailTrip.scenery
                                                    isEditing = false
                                                },
                                                shape = CircleShape,
                                                color = p.card.copy(alpha = 0.92f),
                                                border = BorderStroke(0.75.dp, p.separator)
                                            ) {
                                                Text(
                                                    text = if (isVi) "Hủy" else "Cancel",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = p.textSecondary,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                            Surface(
                                                onClick = {
                                                    TripHistoryManager.updateTripStyle(
                                                        context = context,
                                                        index = idx,
                                                        vehicle = draftVehicle,
                                                        scenery = draftScenery
                                                    )
                                                    isEditing = false
                                                },
                                                shape = CircleShape,
                                                color = p.blue
                                            ) {
                                                Text(
                                                    text = if (isVi) "Lưu" else "Save",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (p.isDark) p.bg else Color.White,
                                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(start = 8.dp, bottom = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            onClick = {
                                                val cur = sceneryKeys.indexOf(draftScenery).coerceAtLeast(0)
                                                draftScenery = sceneryKeys[(cur - 1 + sceneryKeys.size) % sceneryKeys.size]
                                            },
                                            shape = CircleShape,
                                            color = p.card.copy(alpha = 0.92f),
                                            border = BorderStroke(0.75.dp, p.separator),
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "<",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = p.blue
                                                )
                                            }
                                        }
                                        Surface(
                                            onClick = {
                                                val cur = sceneryKeys.indexOf(draftScenery).coerceAtLeast(0)
                                                draftScenery = sceneryKeys[(cur + 1) % sceneryKeys.size]
                                            },
                                            shape = CircleShape,
                                            color = p.card.copy(alpha = 0.92f),
                                            border = BorderStroke(0.75.dp, p.separator),
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = ">",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = p.blue
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = p.pillTrack
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 12.dp, vertical = 9.dp)
                                    ) {
                                        Text(
                                            text = if (isVi) "GIỜ ĐI" else "DEPARTURE",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = p.textSecondary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = activeDetailTrip.startTime.ifBlank { "--" },
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = p.textPrimary
                                        )
                                    }
                                    VerticalDivider(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .padding(vertical = 8.dp),
                                        thickness = 0.75.dp,
                                        color = p.separator
                                    )
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 12.dp, vertical = 9.dp)
                                    ) {
                                        Text(
                                            text = if (isVi) "GIỜ ĐẾN" else "ARRIVAL",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = p.textSecondary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = activeDetailTrip.endTime.ifBlank { arrivalFallback },
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = p.blue
                                        )
                                    }
                                }
                            }

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = p.pillTrack
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 10.dp, vertical = 9.dp)
                                    ) {
                                        Text(
                                            text = if (isVi) "THỜI GIAN" else "TIME",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = p.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = activeDetailTrip.duration.ifBlank { "--" },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = p.blue,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    VerticalDivider(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .padding(vertical = 8.dp),
                                        thickness = 0.75.dp,
                                        color = p.separator
                                    )
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 10.dp, vertical = 9.dp)
                                    ) {
                                        Text(
                                            text = if (isVi) "QUÃNG ĐƯỜNG" else "DISTANCE",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = p.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = activeDetailTrip.distance.ifBlank { "--" },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = p.blue,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    VerticalDivider(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .padding(vertical = 8.dp),
                                        thickness = 0.75.dp,
                                        color = p.separator
                                    )
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 10.dp, vertical = 9.dp)
                                    ) {
                                        Text(
                                            text = if (isVi) "TỐC ĐỘ TB" else "AVG SPEED",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = p.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = activeDetailTrip.avgSpeed.ifBlank { "--" },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = p.blue,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = p.pillTrack
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp)
                                ) {
                                    Text(
                                        text = if (isVi) "GHI CHÚ" else "NOTE",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = p.textSecondary
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    androidx.compose.foundation.text.BasicTextField(
                                        value = draftNote,
                                        onValueChange = {
                                            draftNote = it
                                            TripHistoryManager.updateTripNote(context, idx, it)
                                        },
                                        textStyle = LocalTextStyle.current.copy(
                                            fontSize = 13.sp,
                                            color = p.textPrimary
                                        ),
                                        cursorBrush = androidx.compose.ui.graphics.SolidColor(p.blue),
                                        maxLines = 4,
                                        modifier = Modifier.fillMaxWidth(),
                                        decorationBox = { innerTextField ->
                                            if (draftNote.isEmpty()) {
                                                Text(
                                                    text = if (isVi) "Viết ghi chú cho chuyến đi..." else "Write a note about this trip...",
                                                    fontSize = 13.sp,
                                                    color = p.textSecondary.copy(alpha = 0.65f)
                                                )
                                            }
                                            innerTextField()
                                        }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Surface(
                                    onClick = {
                                        isEditing = false
                                        selectedTripIndex = null
                                    },
                                    shape = CircleShape,
                                    color = p.pillTrack
                                ) {
                                    Text(
                                        text = if (isVi) "Đóng" else "Close",
                                        fontSize = 13.sp,
                                        color = p.blue,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val deleteTrip = pendingDeleteTripIndex?.let { tripHistory.getOrNull(it) }
            if (deleteTrip != null && pendingDeleteTripIndex != null) {
                val delIdx = pendingDeleteTripIndex!!
                CompactAlertDialog(
                    onDismissRequest = { pendingDeleteTripIndex = null },
                    containerColor = p.card,
                    titleContentColor = p.textPrimary,
                    textContentColor = p.textSecondary,
                    title = {
                        Text(
                            text = if (isVi) "Xóa chuyến đi?" else "Delete trip?",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        val destName = deleteTrip.destination.ifBlank { if (isVi) "chuyến đi này" else "this trip" }
                        Text(
                            text = if (isVi)
                                "Bạn có chắc muốn xóa \"$destName\" khỏi lịch sử di chuyển không?"
                            else
                                "Are you sure you want to remove \"$destName\" from your trip history?"
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                TripHistoryManager.deleteTrip(context, delIdx)
                                if (selectedTripIndex == delIdx) selectedTripIndex = null
                                pendingDeleteTripIndex = null
                            }
                        ) {
                            Text(
                                text = if (isVi) "Xóa" else "Delete",
                                color = Color(0xFFD32F2F),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { pendingDeleteTripIndex = null }) {
                            Text(
                                text = if (isVi) "Hủy" else "Cancel",
                                color = p.textSecondary
                            )
                        }
                    }
                )
            }

            val unlockTrip = pendingUnlockTripIndex?.let { tripHistory.getOrNull(it) }
            if (unlockTrip != null && pendingUnlockTripIndex != null) {
                val unlockIdx = pendingUnlockTripIndex!!
                CompactAlertDialog(
                    onDismissRequest = { pendingUnlockTripIndex = null },
                    containerColor = p.card,
                    titleContentColor = p.textPrimary,
                    textContentColor = p.textSecondary,
                    title = {
                        Text(
                            text = if (isVi) "Mở khóa chuyến đi?" else "Unlock trip?",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        val destName = unlockTrip.destination.ifBlank { if (isVi) "chuyến đi này" else "this trip" }
                        Text(
                            text = if (isVi)
                                "Chuyến đi \"$destName\" đang được khóa để tránh xóa nhầm. Bạn có muốn mở khóa để cho phép xóa không?"
                            else
                                "\"$destName\" is locked to prevent accidental deletion. Unlock it so it can be deleted?"
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                TripHistoryManager.setTripLocked(context, unlockIdx, false)
                                pendingUnlockTripIndex = null
                            }
                        ) {
                            Text(
                                text = if (isVi) "Mở khóa" else "Unlock",
                                color = p.blue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { pendingUnlockTripIndex = null }) {
                            Text(
                                text = if (isVi) "Hủy" else "Cancel",
                                color = p.textSecondary
                            )
                        }
                    }
                )
            }

            if (showDisableHistoryDialog) {
                androidx.compose.ui.window.Dialog(
                    onDismissRequest = { showDisableHistoryDialog = false }
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        color = p.card,
                        shadowElevation = 10.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 22.dp, top = 22.dp, end = 22.dp, bottom = 12.dp)
                        ) {
                            Text(
                                text = if (isVi) "Tùy chọn lịch sử" else "History Options",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.textPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (isVi)
                                    "M có thể chỉ tắt ghi lịch sử hoặc xóa vĩnh viễn toàn bộ chuyến đi đã lưu."
                                else
                                    "You can choose to just disable recording or permanently clear all saved trip data.",
                                fontSize = 14.sp,
                                color = p.textSecondary,
                                lineHeight = 20.sp
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                TextButton(
                                    onClick = {
                                        showDisableHistoryDialog = false
                                        showConfirmClearDialog = true
                                    }
                                ) {
                                    Text(
                                        text = if (isVi) "Tắt & Xóa dữ liệu" else "Disable & Clear data",
                                        color = Color(0xFFD32F2F),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        TripHistoryManager.setHistoryEnabled(context, false)
                                        showDisableHistoryDialog = false
                                    }
                                ) {
                                    Text(
                                        text = if (isVi) "Chỉ tắt" else "Just disable",
                                        color = p.blue,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                }
                                TextButton(onClick = { showDisableHistoryDialog = false }) {
                                    Text(
                                        text = if (isVi) "Hủy" else "Cancel",
                                        color = p.textSecondary,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showConfirmClearDialog) {
                CompactAlertDialog(
                    onDismissRequest = { showConfirmClearDialog = false },
                    containerColor = p.card,
                    titleContentColor = p.textPrimary,
                    textContentColor = p.textSecondary,
                    title = {
                        Text(
                            text = if (isVi) "Xác nhận xóa toàn bộ dữ liệu?" else "Clear all trip data?",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text(
                            text = if (isVi)
                                "Toàn bộ lịch sử các chuyến đi sẽ bị xóa vĩnh viễn và tắt tính năng lưu lịch sử. Hành động này không thể hoàn tác."
                            else
                                "All recorded trips will be permanently deleted and trip history will be disabled. This action cannot be undone."
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                TripHistoryManager.clearHistory(context)
                                TripHistoryManager.setHistoryEnabled(context, false)
                                showConfirmClearDialog = false
                            }
                        ) {
                            Text(
                                text = if (isVi) "Xóa vĩnh viễn" else "Clear permanently",
                                color = Color(0xFFD32F2F),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showConfirmClearDialog = false }) {
                            Text(
                                text = if (isVi) "Hủy" else "Cancel",
                                color = p.textSecondary
                            )
                        }
                    }
                )
            }

            if (!isHistoryEnabled && tripHistory.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(p.card)
                ) {
                    Image(
                        painter = androidx.compose.ui.res.painterResource(id = R.drawable.bg_trip_history_roadscape),
                        contentDescription = null,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        alignment = Alignment.BottomCenter,
                        alpha = if (p.isDark) 0.16f else 0.92f,
                        modifier = Modifier.matchParentSize()
                    )
                    androidx.compose.foundation.Canvas(
                        modifier = Modifier.matchParentSize()
                    ) {
                        drawRect(
                            brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                0.0f to p.card.copy(alpha = if (p.isDark) 0.90f else 0.88f),
                                0.28f to p.card.copy(alpha = if (p.isDark) 0.72f else 0.68f),
                                0.48f to Color.Transparent
                            )
                        )
                        drawRect(
                            brush = androidx.compose.ui.graphics.Brush.radialGradient(
                                0.0f to p.card.copy(alpha = if (p.isDark) 0.86f else 0.78f),
                                0.55f to p.card.copy(alpha = if (p.isDark) 0.42f else 0.36f),
                                1.0f to Color.Transparent,
                                center = androidx.compose.ui.geometry.Offset(size.width * 0.80f, size.height * 0.88f),
                                radius = size.width * 0.28f
                            )
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 244.dp)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = if (isVi) "Lịch sử di chuyển" else "Trip History",
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = p.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isVi)
                                    "Lưu thời gian, quãng đường và tốc độ cục bộ sau mỗi chuyến đi."
                                else
                                    "Save duration, distance, and speed locally after each trip.",
                                fontSize = 12.sp,
                                color = p.textSecondary,
                                textAlign = TextAlign.Start,
                                lineHeight = 16.sp
                            )
                        }
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Button(
                                onClick = { TripHistoryManager.setHistoryEnabled(context, true) },
                                modifier = Modifier
                                    .widthIn(min = 148.dp)
                                    .heightIn(min = 42.dp),
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = p.blue,
                                    contentColor = if (p.isDark) p.bg else Color.White
                                )
                            ) {
                                Icon(Icons.Default.History, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isVi) "Bật" else "Enable",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            } else if (tripHistory.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(p.card)
                ) {
                    Image(
                        painter = androidx.compose.ui.res.painterResource(id = sceneryDrawableRes(selectedScenery)),
                        contentDescription = null,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        alpha = if (p.isDark) 0.14f else 0.72f,
                        modifier = Modifier.matchParentSize()
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 230.dp)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isVi) "Lịch sử di chuyển" else "Trip History",
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = p.textPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isVi) "Lưu cục bộ trên thiết bị" else "Stored locally on device",
                                    fontSize = 12.sp,
                                    color = p.textSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                onClick = { showDisableHistoryDialog = true },
                                shape = CircleShape,
                                color = p.pillTrack.copy(alpha = 0.92f)
                            ) {
                                Text(
                                    text = if (isVi) "Tắt" else "Disable",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = p.textSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = p.card.copy(alpha = 0.84f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (isVi) "Chưa có chuyến đi nào" else "No trips recorded yet",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = p.textPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isVi)
                                            "Hoàn thành dẫn đường trên Google Maps để tự động lưu tại đây."
                                        else
                                            "Complete a Google Maps route to automatically save it here.",
                                        fontSize = 12.sp,
                                        color = p.textSecondary,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            } else {
                ExpressivePanel {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (isVi) "Lịch sử di chuyển" else "Trip History",
                                        fontSize = 23.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = p.textPrimary
                                    )
                                    Box(
                                        modifier = Modifier
                                            .defaultMinSize(minWidth = 26.dp, minHeight = 26.dp)
                                            .background(p.pillTrack, CircleShape)
                                            .padding(horizontal = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${tripHistory.size}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = p.blue
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (!isHistoryEnabled) {
                                        if (isVi) "Đã tạm dừng ghi chuyến đi mới" else "Recording paused"
                                    } else {
                                        if (isVi) "Lưu cục bộ trên thiết bị" else "Stored locally on device"
                                    },
                                    fontSize = 13.sp,
                                    color = p.textSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                onClick = {
                                    if (isHistoryEnabled) {
                                        showDisableHistoryDialog = true
                                    } else {
                                        TripHistoryManager.setHistoryEnabled(context, true)
                                    }
                                },
                                shape = CircleShape,
                                color = if (isHistoryEnabled) p.card.copy(alpha = 0.88f) else p.blue
                            ) {
                                Text(
                                    text = if (isHistoryEnabled) {
                                        if (isVi) "Tắt" else "Disable"
                                    } else {
                                        if (isVi) "Bật" else "Enable"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = if (isHistoryEnabled) FontWeight.SemiBold else FontWeight.Bold,
                                    color = if (isHistoryEnabled) p.textSecondary else if (p.isDark) p.bg else Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        tripHistory.forEachIndexed { index, trip ->
                            if (index > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 5.dp),
                                    color = p.separator,
                                    thickness = 0.5.dp
                                )
                            }
                            TripHistoryItemRow(
                                trip = trip,
                                isVi = isVi,
                                onClick = { selectedTripIndex = index },
                                onDelete = {
                                    if (trip.isLocked) {
                                        pendingUnlockTripIndex = index
                                    } else {
                                        pendingDeleteTripIndex = index
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TripHistoryIllustration(modifier: Modifier = Modifier) {
    val p = LocalApplePalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(p.pillTrack),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Secondary ambient contour anchored to container edges
            val contour = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, h * 0.72f)
                cubicTo(w * 0.35f, h * 0.55f, w * 0.58f, h * 0.92f, w, h * 0.62f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(contour, color = p.blue.copy(alpha = 0.12f))

            // Route path from bottom-left to top-right
            val routePath = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.24f, h * 0.74f)
                cubicTo(
                    w * 0.22f, h * 0.44f,
                    w * 0.76f, h * 0.56f,
                    w * 0.74f, h * 0.28f
                )
            }
            drawPath(
                path = routePath,
                color = p.blue,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = w * 0.065f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                        floatArrayOf(w * 0.11f, w * 0.08f),
                        0f
                    )
                )
            )

            // Start node (bottom-left)
            val startCenter = androidx.compose.ui.geometry.Offset(w * 0.24f, h * 0.74f)
            drawCircle(
                color = p.green.copy(alpha = 0.22f),
                radius = w * 0.13f,
                center = startCenter
            )
            drawCircle(
                color = p.green,
                radius = w * 0.075f,
                center = startCenter
            )

            // Destination pin (top-right)
            val endCenter = androidx.compose.ui.geometry.Offset(w * 0.74f, h * 0.28f)
            drawCircle(
                color = p.blue.copy(alpha = 0.20f),
                radius = w * 0.15f,
                center = endCenter
            )
            drawCircle(
                color = p.blue,
                radius = w * 0.095f,
                center = endCenter
            )
            drawCircle(
                color = p.card,
                radius = w * 0.04f,
                center = endCenter
            )
        }
    }
}

private fun isNightTrip(timestamp: Long): Boolean {
    val cal = java.util.Calendar.getInstance()
    cal.timeInMillis = timestamp
    val hour = cal.get(java.util.Calendar.HOUR_OF_DAY)
    val minute = cal.get(java.util.Calendar.MINUTE)
    val minutesFromMidnight = hour * 60 + minute
    // Night is defined from 18:00 (1080 min) to 05:30 (330 min)
    return minutesFromMidnight >= 1080 || minutesFromMidnight < 330
}

@Composable
private fun TripArtworkThumbnail(
    vehicle: String,
    scenery: String,
    modifier: Modifier = Modifier,
    isNight: Boolean = false
) {
    val p = LocalApplePalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(p.card)
    ) {
        Image(
            painter = androidx.compose.ui.res.painterResource(id = sceneryDrawableRes(scenery, isNight)),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            alpha = if (p.isDark) (if (isNight) 0.85f else 0.58f) else 0.96f,
            modifier = Modifier.matchParentSize()
        )
        Image(
            painter = androidx.compose.ui.res.painterResource(id = vehicleDrawableRes(vehicle, isNight)),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.68f)
                .fillMaxHeight(0.50f)
                .padding(bottom = 6.dp)
        )
    }
}

private fun sceneryDrawableRes(scenery: String, isNight: Boolean = false): Int = if (isNight) {
    when (scenery) {
        "field" -> R.drawable.bg_scenery_field_night
        "beach" -> R.drawable.bg_scenery_beach_night
        "forest" -> R.drawable.bg_scenery_forest_night
        "mountain" -> R.drawable.bg_scenery_mountain_night
        else -> R.drawable.bg_scenery_city_night
    }
} else {
    when (scenery) {
        "field" -> R.drawable.bg_scenery_field
        "beach" -> R.drawable.bg_scenery_beach
        "forest" -> R.drawable.bg_scenery_forest
        "mountain" -> R.drawable.bg_scenery_mountain
        else -> R.drawable.bg_scenery_city
    }
}

private fun vehicleDrawableRes(vehicle: String, isNight: Boolean = false): Int = if (isNight) {
    when (vehicle) {
        "car" -> R.drawable.ic_vehicle_car_night
        "bicycle" -> R.drawable.ic_vehicle_bicycle_night
        "walk" -> R.drawable.ic_vehicle_walk_night
        else -> R.drawable.ic_vehicle_motorbike_night
    }
} else {
    when (vehicle) {
        "car" -> R.drawable.ic_vehicle_car
        "bicycle" -> R.drawable.ic_vehicle_bicycle
        "walk" -> R.drawable.ic_vehicle_walk
        else -> R.drawable.ic_vehicle_motorbike
    }
}

@Composable
private fun TripHistoryItemRow(
    trip: com.phucdnh.navigationiq.model.TripSummary,
    isVi: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val p = LocalApplePalette.current
    val dateStr = remember(trip.timestamp) {
        val sdf = java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale.getDefault())
        sdf.format(java.util.Date(trip.timestamp))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
            .heightIn(min = 86.dp)
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val isNight = isNightTrip(trip.timestamp)
        TripArtworkThumbnail(
            vehicle = trip.vehicle,
            scenery = trip.scenery,
            isNight = isNight,
            modifier = Modifier
                .weight(0.35f)
                .fillMaxHeight()
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(
            modifier = Modifier
                .weight(0.65f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = trip.destination.ifBlank { if (isVi) "Điểm đến" else "Destination" },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = dateStr,
                        fontSize = 11.sp,
                        color = p.textSecondary,
                        maxLines = 1,
                        lineHeight = 13.sp
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(20.dp)
                ) {
                    Icon(
                        imageVector = if (trip.isLocked) Icons.Default.Lock else Icons.Default.Close,
                        contentDescription = if (trip.isLocked) "Locked" else "Delete",
                        tint = if (trip.isLocked) p.blue else p.textSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            val currentDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides androidx.compose.ui.unit.Density(
                    density = currentDensity.density,
                    fontScale = currentDensity.fontScale.coerceAtMost(1.18f)
                )
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = p.pillTrack
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 7.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (isVi) "THỜI GIAN" else "TIME",
                                fontSize = 9.sp,
                                letterSpacing = (-0.2).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = p.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 11.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = trip.duration.ifBlank { "--" },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.blue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 14.sp
                            )
                        }
                        VerticalDivider(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(vertical = 6.dp),
                            thickness = 0.75.dp,
                            color = p.separator
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 7.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (isVi) "QUÃNG ĐƯỜNG" else "DISTANCE",
                                fontSize = 9.sp,
                                letterSpacing = (-0.2).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = p.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 11.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = trip.distance.ifBlank { "--" },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.blue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 14.sp
                            )
                        }
                        VerticalDivider(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(vertical = 6.dp),
                            thickness = 0.75.dp,
                            color = p.separator
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 7.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (isVi) "TỐC ĐỘ TB" else "AVG SPEED",
                                fontSize = 9.sp,
                                letterSpacing = (-0.2).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = p.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 11.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = trip.avgSpeed.ifBlank { "--" },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.blue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

private val WatchBadgeShape = GenericShape { size, _ ->
    val cx = size.width / 2; val cy = size.height / 2
    for (i in 0..120) {
        val angle = i * 2 * Math.PI / 120
        val radius = 0.46f + 0.035f * kotlin.math.cos(6 * angle).toFloat()
        val x = cx + size.width * radius * kotlin.math.cos(angle).toFloat()
        val y = cy + size.height * radius * kotlin.math.sin(angle).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private val Cookie4SidedShape = GenericShape { size, _ ->
    val cx = size.width / 2; val cy = size.height / 2
    for (i in 0..120) {
        val angle = i * 2 * Math.PI / 120
        val radius = 0.44f + 0.055f * kotlin.math.cos(4 * angle).toFloat()
        val x = cx + size.width * radius * kotlin.math.cos(angle).toFloat()
        val y = cy + size.height * radius * kotlin.math.sin(angle).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

@Composable
private fun ExpressivePanel(tonal: Boolean = false, ornament: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalApplePalette.current
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(if (tonal) p.cardSubtle else p.card)) {
        if (ornament) androidx.compose.foundation.Canvas(Modifier.align(Alignment.TopEnd).size(100.dp, 66.dp)) {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width, size.height)
                cubicTo(size.width * .55f, size.height, size.width * .9f, size.height * .45f, size.width * .42f, size.height * .45f)
                cubicTo(size.width * .1f, size.height * .45f, size.width * .1f, size.height * .2f, 0f, 0f); close()
            }
            drawPath(path, if (p.isDark) Color(0xFF34482C) else Color(0xFFD7E4C6))
        }
        Column(Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
private fun ExpressiveRouteRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    val p = LocalApplePalette.current
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(46.dp).background(p.pillTrack, CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = p.blue, modifier = Modifier.size(28.dp))
        }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
            Text(subtitle, fontSize = 11.sp, color = p.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Box(Modifier.size(40.dp).background(p.pillTrack, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.PlayArrow, null, tint = p.blue, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun TelemetryStatItem(
    label: String,
    value: String,
    valueColor: Color
) {
    val palette = LocalApplePalette.current
    Column {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

// =============================================================================
// PAGE 2: WATCH STUDIO PAGE (HUD Appearance, Layout Profile & Typography)
// =============================================================================
@Composable
fun WatchStudioPage(
    previewNavInfo: NavigationInfo?,
    isVi: Boolean
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 112.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            WatchAppearanceCard(previewNavInfo = previewNavInfo, isVi = isVi)
        }
    }
}

// =============================================================================
// Watch Appearance Models & Presets
// =============================================================================
enum class WatchLayoutProfile(
    val id: Int,
    val titleEn: String,
    val titleVi: String,
    val subtitleEn: String,
    val subtitleVi: String
) {
    AUTO(0, "Auto", "Tự động", "Detect from device", "Nhận diện từ thiết bị"),
    RECT(1, "Square", "Mặt vuông", "Venu Sq, Venu 2 Sq, Venu X1", "Venu Sq, Venu 2 sq, Venu X1"),
    ROUND(2, "Round", "Mặt tròn", "Sports round display", "Mặt tròn thể thao"),
    INSTINCT(3, "Instinct", "Mặt Instinct", "Monochrome / Rugged", "Đơn sắc / Gồ ghề");

    fun title(isVi: Boolean) = if (isVi) titleVi else titleEn
    fun subtitle(isVi: Boolean) = if (isVi) subtitleVi else subtitleEn
}

enum class WatchTextPreset(
    val id: Int,
    val titleEn: String,
    val titleVi: String,
    val descEn: String,
    val descVi: String,
    val distSp: Float,
    val streetSp: Float,
    val actionSp: Float
) {
    BALANCED(0, "Balanced", "Cân bằng", "Optimal proportions for most routes", "Tỷ lệ chuẩn tối ưu cho mọi cung đường", 34f, 14f, 15f),
    STREET_FOCUS(1, "Street Focus", "Ưu tiên tên đường", "Large street name, easy to glance while moving", "Chữ tên đường to rõ, dễ liếc khi chạy nhanh", 28f, 18f, 16f),
    DISTANCE_FOCUS(2, "Distance Focus", "Ưu tiên khoảng cách", "Huge distance digits, prominent from afar", "Số khoảng cách khổng lồ, nổi bật từ xa", 42f, 12f, 13f),
    LARGE_TEXT(3, "Large Text", "Chữ lớn toàn diện", "Maximum font size for distance and street", "Phóng to tối đa cả số và chữ cho mắt yếu", 38f, 16f, 17f);

    fun title(isVi: Boolean) = if (isVi) titleVi else titleEn
    fun description(isVi: Boolean) = if (isVi) descVi else descEn
}

@Composable
fun WatchAppearanceCard(
    previewNavInfo: NavigationInfo? = null,
    isVi: Boolean = false
) {
    val context = LocalContext.current
    val palette = LocalApplePalette.current
    val sharedPrefs = remember { context.getSharedPreferences("navigation_iq_prefs", Context.MODE_PRIVATE) }
    var selectedProfileId by remember { mutableStateOf(sharedPrefs.getInt("watch_layout_profile", 0)) }
    var selectedPresetId by remember { mutableStateOf(sharedPrefs.getInt("watch_text_preset", 0)) }
    var syncStatusText by remember { mutableStateOf<String?>(null) }
    var isSyncing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val currentProfile = WatchLayoutProfile.entries.find { it.id == selectedProfileId } ?: WatchLayoutProfile.AUTO
    val currentPreset = WatchTextPreset.entries.find { it.id == selectedPresetId } ?: WatchTextPreset.BALANCED

    val rawDist = previewNavInfo?.distance?.trim().orEmpty()
    val distTokens = if (rawDist.isNotEmpty()) rawDist.split(" ") else emptyList()
    val previewDistNumber = distTokens.firstOrNull()?.takeIf { it.isNotEmpty() } ?: "2.8"
    val previewDistUnit = distTokens.getOrNull(1)?.takeIf { it.isNotEmpty() } ?: "km"
    val previewEta = previewNavInfo?.eta?.takeIf { it.isNotEmpty() } ?: "17:48"
    val previewAction = if (!previewNavInfo?.signs.isNullOrBlank()) {
        previewNavInfo?.signs?.take(22) ?: (if (isVi) "Đi thẳng" else "Continue straight")
    } else {
        if (isVi) "Đi thẳng" else "Continue straight"
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Live Watch Face Preview Stage
        AppleFlatCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.FormatSize,
                            contentDescription = null,
                            tint = palette.blue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isVi) "Mô phỏng HUD thực tế" else "Live HUD Preview",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.blue.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "${currentProfile.title(isVi)} • ${currentPreset.title(isVi)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.blue,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Segmented Control for Watch Shape
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.pillTrack, shape = CircleShape)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    WatchLayoutProfile.entries.forEach { profile ->
                        val isSelected = (selectedProfileId == profile.id)
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) palette.pillThumb else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable {
                                    selectedProfileId = profile.id
                                    sharedPrefs.edit().putInt("watch_layout_profile", profile.id).apply()
                                    try {
                                        GarminManager.sendLayoutProfile(profile.id)
                                    } catch (e: Exception) {
                                        Log.w("MainActivity", "Failed to send layout profile: ${e.message}")
                                    }
                                }
                        ) {
                            Text(
                                text = profile.title(isVi),
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) (if (palette.isDark) palette.bg else Color.White) else palette.textSecondary,
                                modifier = Modifier
                                    .padding(vertical = 7.dp)
                                    .wrapContentWidth(Alignment.CenterHorizontally)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Watch Hardware Bezel Preview (Isolate fontScale to accurately simulate Garmin watch hardware display)
                CompositionLocalProvider(
                    LocalDensity provides Density(
                        density = LocalDensity.current.density,
                        fontScale = 1.0f
                    )
                ) {
                    val isInstinct = (selectedProfileId == WatchLayoutProfile.INSTINCT.id)
                    val isRound = (selectedProfileId == WatchLayoutProfile.ROUND.id)

                    if (isRound) {
                        Box(
                            modifier = Modifier
                                .size(240.dp)
                                .clip(CircleShape)
                                .background(Color.Black, CircleShape)
                                .border(2.dp, Color(0xFF3A3A3C), CircleShape)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(Color(0xFF143B42), CircleShape)
                                        .padding(3.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .background(Color(0xFF4A8B99), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowUpward,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = previewDistNumber,
                                        fontSize = (currentPreset.distSp * 0.85f).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        lineHeight = (currentPreset.distSp * 0.85f).sp
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = previewDistUnit,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF94A3B8),
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = previewAction,
                                        fontSize = currentPreset.actionSp.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (isVi) "vào Quốc lộ 1A" else "on Highway 1",
                                        fontSize = currentPreset.streetSp.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFE4E4E7),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = if (isVi) "hướng Trung tâm TP" else "towards City Center",
                                        fontSize = (currentPreset.streetSp - 1).sp,
                                        fontWeight = FontWeight.Normal,
                                        color = Color(0xFFA1A1AA),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF1A242B),
                                    border = BorderStroke(1.dp, Color(0xFF2E3D47)),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                ) {
                                    Text(
                                        text = "ETA $previewEta • 12:09",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    } else if (isInstinct) {
                        Box(
                            modifier = Modifier
                                .size(236.dp)
                                .clip(RoundedCornerShape(26.dp))
                                .background(Color.Black, RoundedCornerShape(26.dp))
                                .border(3.dp, Color(0xFF384238), RoundedCornerShape(26.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            Text(
                                                text = previewDistNumber,
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                color = Color.White
                                            )
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text(
                                                text = previewDistUnit,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                color = Color.White
                                            )
                                        }
                                        Text(
                                            text = "ETA $previewEta",
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .background(Color.Black, CircleShape)
                                            .border(2.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowUpward,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(Color.White)
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(26.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.9f)
                                            .height(10.dp)
                                            .background(Color(0xFF666666).copy(alpha = 0.5f), RoundedCornerShape(2.dp))
                                            .border(1.dp, Color(0xFF888888), RoundedCornerShape(2.dp))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(Color(0xFF333333), CircleShape)
                                            .border(1.dp, Color(0xFFAAAAAA), CircleShape)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(Color.White)
                                )

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = previewAction,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = "on Highway 1",
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = if (isVi) "hướng Trung tâm TP" else "towards City Center",
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFFCCCCCC),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(width = 220.dp, height = 248.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .background(Color.Black, RoundedCornerShape(28.dp))
                                .border(2.dp, Color(0xFF3A3A3C), RoundedCornerShape(28.dp))
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.Start
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(Color(0xFF143B42), CircleShape)
                                            .padding(3.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .background(Color(0xFF4A8B99), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ArrowUpward,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = previewDistNumber,
                                            fontSize = currentPreset.distSp.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            lineHeight = currentPreset.distSp.sp
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = previewDistUnit,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF94A3B8),
                                            modifier = Modifier.padding(bottom = 3.dp)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(Color(0xFF27272A))
                                )

                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = previewAction,
                                        fontSize = currentPreset.actionSp.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (isVi) "vào Quốc lộ 1A" else "on Highway 1",
                                        fontSize = currentPreset.streetSp.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFE4E4E7),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isVi) "hướng Trung tâm TP" else "towards City Center",
                                        fontSize = (currentPreset.streetSp - 1).sp,
                                        fontWeight = FontWeight.Normal,
                                        color = Color(0xFFA1A1AA),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color(0xFF1A242B),
                                    border = BorderStroke(1.dp, Color(0xFF2E3D47)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 5.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color(0xFF163238),
                                            border = BorderStroke(1.dp, Color(0xFF2EC4B6))
                                        ) {
                                            Text(
                                                text = "ETA $previewEta",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }

                                        Text(
                                            text = "•   12:09",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFE4E4E7),
                                            modifier = Modifier.padding(end = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Inset Grouped List for Typography Presets
        AppleSectionHeader(title = if (isVi) "BỐ CỤC & CỠ CHỮ HIỂN THỊ" else "LAYOUT & TYPOGRAPHY PRESETS")
        AppleFlatCard {
            Column(modifier = Modifier.fillMaxWidth()) {
                WatchTextPreset.entries.forEachIndexed { index, preset ->
                    val isSelected = (preset.id == selectedPresetId)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedPresetId = preset.id
                                sharedPrefs.edit().putInt("watch_text_preset", preset.id).apply()
                                try {
                                    GarminManager.sendTextPreset(preset.id)
                                } catch (e: Exception) {
                                    Log.w("MainActivity", "Failed to send text preset: ${e.message}")
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = preset.title(isVi),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) palette.blue else palette.textPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${preset.distSp.toInt()}pt / ${preset.streetSp.toInt()}pt",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.textTertiary
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = preset.description(isVi),
                                fontSize = 12.sp,
                                color = palette.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = if (isVi) "Đang chọn" else "Selected",
                                tint = palette.blue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    if (index < WatchTextPreset.entries.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 16.dp),
                            thickness = 0.5.dp,
                            color = palette.separator
                        )
                    }
                }
            }
        }

        // 3. Push Sync Button
        Button(
            onClick = {
                isSyncing = true
                syncStatusText = if (isVi) "Đang gửi cấu hình sang đồng hồ..." else "Syncing configuration with watch..."
                try {
                    GarminManager.sendLayoutProfile(selectedProfileId)
                    GarminManager.sendTextPreset(selectedPresetId) { success ->
                        scope.launch {
                            isSyncing = false
                            syncStatusText = if (success) {
                                if (isVi) "Đã đồng bộ giao diện sang đồng hồ thành công!" else "Successfully synced layout to watch!"
                            } else {
                                if (isVi) "Không thể kết nối đồng hồ hoặc ứng dụng trên đồng hồ chưa mở"
                                else "Unable to connect to watch or watch app is closed"
                            }
                            delay(4000L)
                            syncStatusText = null
                        }
                    }
                } catch (e: Exception) {
                    isSyncing = false
                    syncStatusText = if (isVi) "Không thể kết nối đồng hồ hoặc ứng dụng trên đồng hồ chưa mở" else "Unable to connect to watch or watch app is closed"
                }
            },
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = palette.blue),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Sync,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isSyncing) (if (isVi) "Đang đồng bộ..." else "Syncing...") else (if (isVi) "Đồng bộ giao diện & cỡ chữ sang đồng hồ" else "Sync Layout & Typography to Watch"),
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }

        if (syncStatusText != null) {
            Text(
                text = syncStatusText ?: "",
                fontSize = 12.sp,
                color = if (syncStatusText?.contains("thành công") == true || syncStatusText?.contains("Successfully") == true) palette.green else palette.orange,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}

// =============================================================================
// PAGE 3: SYSTEM SETTINGS PAGE (iOS Settings Inset Grouped Lists)
// =============================================================================
@Composable
fun SystemSettingsPage(
    isNotificationGranted: Boolean = true,
    isBatteryOptIgnored: Boolean,
    isWatchFound: Boolean,
    isHeartbeatLive: Boolean,
    watchName: String?,
    sentCount: Int,
    currentLanguage: AppLanguage,
    isVi: Boolean,
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit,
    onTriggerUpdate: (AppUpdateInfo) -> Unit = {},
    isInstalledFromPlayStore: Boolean = false,
    onOpenTesterInvite: () -> Unit = {},
    onSendSimulation: ((NavigationInfo) -> Unit)? = null
) {
    val context = LocalContext.current
    val palette = LocalApplePalette.current
    val selectedChannel by GarminManager.selectedChannelFlow.collectAsState()
    val settingsPrefs = remember {
        context.getSharedPreferences("navigation_iq_settings", android.content.Context.MODE_PRIVATE)
    }
    var showDevSettings by remember {
        mutableStateOf(settingsPrefs.getBoolean("show_dev_settings", false))
    }
    var showConfirmClearHistory by remember { mutableStateOf(false) }

    if (showConfirmClearHistory) {
        CompactAlertDialog(
            onDismissRequest = { showConfirmClearHistory = false },
            containerColor = palette.card,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textSecondary,
            title = {
                Text(
                    text = if (isVi) "Xóa toàn bộ lịch sử?" else "Clear all trip history?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isVi)
                        "Toàn bộ chuyến đi đã lưu sẽ bị xóa vĩnh viễn khỏi thiết bị."
                    else
                        "All saved trips will be permanently deleted from this device."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        TripHistoryManager.clearHistory(context)
                        showConfirmClearHistory = false
                        android.widget.Toast.makeText(
                            context,
                            if (isVi) "Đã xóa toàn bộ lịch sử chuyến đi" else "Trip history cleared",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                ) {
                    Text(
                        text = if (isVi) "Xóa" else "Clear",
                        color = Color(0xFFD32F2F),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmClearHistory = false }) {
                    Text(
                        text = if (isVi) "Hủy" else "Cancel",
                        color = palette.textSecondary
                    )
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 112.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section 1: Garmin Watch
        item {
            AppleSectionHeader(title = if (isVi) "ĐỒNG HỒ GARMIN" else "GARMIN WATCH")
            AppleFlatCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Watch Activity Session Mode Switcher Row
                    val isActivityRecording by GarminManager.isActivityRecordingFlow.collectAsState()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(palette.green.copy(alpha = 0.14f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsRun,
                                    contentDescription = null,
                                    tint = palette.green,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.padding(end = 8.dp)) {
                                Text(
                                    text = if (isVi) "Chế độ đắm chìm (Immersive)" else "Immersive Workout Mode",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary
                                )
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    text = if (isActivityRecording) {
                                        if (isVi) "Đang bật • Giữ màn hình sáng, tốn pin hơn" else "On • Keeps screen awake (higher battery)"
                                    } else {
                                        if (isVi) "Đang tắt • Tối ưu pin mặc định" else "Off • Standard battery optimization"
                                    },
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }

                        Switch(
                            checked = isActivityRecording,
                            onCheckedChange = { enabled ->
                                GarminManager.setActivityRecording(context, enabled)
                            },
                            thumbContent = if (isActivityRecording) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(SwitchDefaults.IconSize)
                                    )
                                }
                            } else null,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = palette.green,
                                checkedIconColor = palette.green,
                                uncheckedThumbColor = palette.textSecondary,
                                uncheckedTrackColor = palette.pillTrack,
                                uncheckedBorderColor = Color.Transparent
                            )
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(start = 58.dp), thickness = 0.5.dp, color = palette.separator)

                    AppleSettingsRow(
                        icon = Icons.Default.RestartAlt,
                        iconTint = palette.orange,
                        title = if (isVi) "Khôi phục kết nối đồng hồ" else "Recover Watch Connection",
                        subtitle = if (isVi) "Xóa bộ đệm kẹt và kết nối lại phiên" else "Clear stuck cache and restart session",
                        showChevron = true,
                        onClick = {
                            android.widget.Toast.makeText(context, if (isVi) "Đang khôi phục kết nối..." else "Recovering connection...", android.widget.Toast.LENGTH_SHORT).show()
                            GarminManager.recoverConnection(context) {
                                (context as? android.app.Activity)?.runOnUiThread {
                                    android.widget.Toast.makeText(context, if (isVi) "Đã khôi phục kết nối thành công!" else "Connection recovered successfully!", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(start = 58.dp), thickness = 0.5.dp, color = palette.separator)

                    AppleSettingsRow(
                        icon = Icons.Default.Download,
                        iconTint = palette.green,
                        title = if (isVi) "Cài ứng dụng trên đồng hồ" else "Install Garmin Watch App",
                        subtitle = if (isVi) "Mở Connect IQ Store để tải Navigation IQ" else "Download Navigation IQ from Connect IQ Store",
                        showChevron = true,
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(GarminManager.GARMIN_STORE_URL))
                            context.startActivity(intent)
                        }
                    )
                }
            }
        }

        // Section 2: Permissions
        item {
            AppleSectionHeader(title = if (isVi) "QUYỀN HỆ THỐNG" else "PERMISSIONS")
            AppleFlatCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    AppleSettingsRow(
                        icon = Icons.Default.NotificationsActive,
                        iconTint = if (isNotificationGranted) palette.green else palette.orange,
                        title = if (isVi) "Quyền đọc thông báo" else "Notification Access",
                        subtitle = if (isNotificationGranted) {
                            if (isVi) "Đang lắng nghe chỉ đường từ Google Maps"
                            else "Capturing directions from Google Maps"
                        } else {
                            if (isVi) "Chưa cấp quyền • Bấm để mở cài đặt"
                            else "Not granted • Tap to open settings"
                        },
                        badgeText = if (isNotificationGranted) (if (isVi) "ĐÃ BẬT" else "ENABLED") else (if (isVi) "CẦN BẬT" else "REQUIRED"),
                        badgeColor = if (isNotificationGranted) palette.green else palette.orange,
                        showChevron = true,
                        onClick = {
                            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(start = 58.dp), thickness = 0.5.dp, color = palette.separator)

                    AppleSettingsRow(
                        icon = Icons.Default.BatteryChargingFull,
                        iconTint = if (isBatteryOptIgnored) palette.green else palette.orange,
                        title = if (isVi) "Chạy nền không hạn chế pin" else "Unrestricted Background Battery",
                        subtitle = if (isBatteryOptIgnored) {
                            if (isVi) "Không bị ngắt kết nối khi khóa màn hình"
                            else "Won't sleep when screen is locked"
                        } else {
                            if (isVi) "Đang bị giới hạn • Bấm để tắt tối ưu pin"
                            else "Restricted • Tap to disable optimization"
                        },
                        badgeText = if (isBatteryOptIgnored) (if (isVi) "ĐÃ TẮT" else "UNRESTRICTED") else (if (isVi) "CẦN TẮT" else "ACTION NEEDED"),
                        badgeColor = if (isBatteryOptIgnored) palette.green else palette.orange,
                        showChevron = true,
                        onClick = { requestIgnoreBatteryOptimizations(context) }
                    )
                }
            }
        }

        // Section 3: General & Data
        item {
            val isHistoryEnabled by TripHistoryManager.isEnabledFlow.collectAsState()
            val tripHistory by TripHistoryManager.historyFlow.collectAsState()
            AppleSectionHeader(title = if (isVi) "CHUNG & DỮ LIỆU" else "GENERAL & DATA")
            AppleFlatCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Language Switcher Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(palette.blue.copy(alpha = 0.14f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = null,
                                    tint = palette.blue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isVi) "Ngôn ngữ" else "Language",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary
                                )
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    text = if (isVi) "Tiếng Việt" else "English",
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .background(palette.pillTrack, CircleShape)
                                .padding(2.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                val isSelected = currentLanguage == lang
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) palette.pillThumb else Color.Transparent,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { onSelectLanguage(lang) }
                                ) {
                                    Text(
                                        text = lang.name,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) (if (palette.isDark) palette.bg else Color.White) else palette.textSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(start = 58.dp), thickness = 0.5.dp, color = palette.separator)

                    // Appearance (Light / Dark Mode) Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(palette.blue.copy(alpha = 0.14f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                                    contentDescription = null,
                                    tint = palette.blue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isVi) "Giao diện" else "Appearance",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary
                                )
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    text = if (isDarkTheme) (if (isVi) "Chế độ tối" else "Dark mode") else (if (isVi) "Chế độ sáng" else "Light mode"),
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .background(palette.pillTrack, CircleShape)
                                .padding(2.dp)
                        ) {
                            listOf(false to (if (isVi) "Sáng" else "Light"), true to (if (isVi) "Tối" else "Dark")).forEach { (darkOption, label) ->
                                val isSelected = isDarkTheme == darkOption
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) palette.pillThumb else Color.Transparent,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable {
                                            if (isDarkTheme != darkOption) onToggleTheme()
                                        }
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) (if (palette.isDark) palette.bg else Color.White) else palette.textSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(start = 58.dp), thickness = 0.5.dp, color = palette.separator)

                    // Save Trip History Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(palette.blue.copy(alpha = 0.14f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = palette.blue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.padding(end = 8.dp)) {
                                Text(
                                    text = if (isVi) "Lưu lịch sử di chuyển" else "Save Trip History",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary
                                )
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    text = if (isHistoryEnabled) {
                                        if (isVi) "Tự động lưu cục bộ khi đến nơi" else "Auto-saved locally on arrival"
                                    } else {
                                        if (isVi) "Đang tắt ghi chuyến đi mới" else "New trip recording is paused"
                                    },
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }

                        Switch(
                            checked = isHistoryEnabled,
                            onCheckedChange = { enabled ->
                                TripHistoryManager.setHistoryEnabled(context, enabled)
                            },
                            thumbContent = if (isHistoryEnabled) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(SwitchDefaults.IconSize)
                                    )
                                }
                            } else null,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = palette.blue,
                                checkedIconColor = palette.blue,
                                uncheckedThumbColor = palette.textSecondary,
                                uncheckedTrackColor = palette.pillTrack,
                                uncheckedBorderColor = Color.Transparent
                            )
                        )
                    }

                    if (tripHistory.isNotEmpty()) {
                        HorizontalDivider(modifier = Modifier.padding(start = 58.dp), thickness = 0.5.dp, color = palette.separator)
                        AppleSettingsRow(
                            icon = Icons.Default.Close,
                            iconTint = palette.green,
                            title = if (isVi) "Xóa toàn bộ lịch sử" else "Clear All History",
                            subtitle = if (isVi) "Đang lưu ${tripHistory.size} chuyến đi trên máy" else "Storing ${tripHistory.size} trips on device",
                            showChevron = false,
                            onClick = { showConfirmClearHistory = true }
                        )
                    }
                }
            }
        }

        // Section 4: About
        item {
            AppleSectionHeader(title = if (isVi) "THÔNG TIN ỨNG DỤNG" else "ABOUT")
            AppleFlatCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    var isCheckingUpdate by remember { mutableStateOf(false) }
                    val settingsScope = rememberCoroutineScope()
                    AppleSettingsRow(
                        icon = Icons.Default.Refresh,
                        iconTint = palette.blue,
                        title = if (isVi) "Kiểm tra cập nhật" else "Check for Updates",
                        subtitle = if (isVi) "Phiên bản hiện tại: v${BuildConfig.VERSION_NAME}" else "Current version: v${BuildConfig.VERSION_NAME}",
                        badgeText = if (isCheckingUpdate) (if (isVi) "ĐANG KIỂM TRA" else "CHECKING") else null,
                        badgeColor = palette.blue,
                        showChevron = true,
                        onClick = {
                            if (!isCheckingUpdate) {
                                settingsScope.launch {
                                    isCheckingUpdate = true
                                    val info = UpdateChecker.checkForUpdate(context, isManualCheck = true)
                                    isCheckingUpdate = false
                                    if (info != null) {
                                        onTriggerUpdate(info)
                                    } else {
                                        android.widget.Toast.makeText(
                                            context,
                                            if (isVi) "Bạn đang ở phiên bản mới nhất (v${BuildConfig.VERSION_NAME})"
                                            else "You are on the latest version (v${BuildConfig.VERSION_NAME})",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        }
                    )

                    if (!isInstalledFromPlayStore) {
                        HorizontalDivider(modifier = Modifier.padding(start = 58.dp), thickness = 0.5.dp, color = palette.separator)
                        AppleSettingsRow(
                            icon = Icons.Default.Verified,
                            iconRes = R.drawable.ic_store,
                            iconTint = palette.green,
                            title = if (isVi) "Đã có mặt trên Google Play" else "Now on Google Play",
                            subtitle = if (isVi) "Cài qua CH Play để nhận cập nhật tự động" else "Install from Play Store for automatic updates",
                            showChevron = true,
                            onClick = onOpenTesterInvite
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(start = 58.dp), thickness = 0.5.dp, color = palette.separator)

                    AppleSettingsRow(
                        icon = Icons.Default.Code,
                        iconTint = palette.blue,
                        title = if (isVi) "Mã nguồn mở GitHub" else "Open Source on GitHub",
                        subtitle = "dangphuc2470/NavigationIQ",
                        showChevron = true,
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(GarminManager.GITHUB_REPO_URL))
                            context.startActivity(intent)
                        }
                    )
                }
            }
        }

        // Section 5: Testing & Channel (Default Off)
        item {
            AppleSectionHeader(title = if (isVi) "KIỂM THỬ & PHÁT TRIỂN" else "TESTING & DEVELOPER")
            AppleFlatCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Master toggle row (Default Off)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background((if (showDevSettings) palette.green else palette.textSecondary).copy(alpha = 0.14f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = if (showDevSettings) palette.green else palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.padding(end = 8.dp)) {
                                Text(
                                    text = if (isVi) "Tùy chọn kiểm thử" else "Testing Options",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary
                                )
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    text = if (isVi) "Kênh Beta và mô phỏng lộ trình" else "Beta channel and route simulation",
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }

                        Switch(
                            checked = showDevSettings,
                            onCheckedChange = { enabled ->
                                showDevSettings = enabled
                                settingsPrefs.edit().putBoolean("show_dev_settings", enabled).apply()
                            },
                            thumbContent = if (showDevSettings) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(SwitchDefaults.IconSize)
                                    )
                                }
                            } else null,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = palette.green,
                                checkedIconColor = palette.green,
                                uncheckedThumbColor = palette.textSecondary,
                                uncheckedTrackColor = palette.pillTrack,
                                uncheckedBorderColor = Color.Transparent
                            )
                        )
                    }

                    if (showDevSettings) {
                        HorizontalDivider(modifier = Modifier.padding(start = 58.dp), thickness = 0.5.dp, color = palette.separator)

                        // Watch App Target Channel Selector (Release vs Beta)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background((if (selectedChannel == GarminManager.WatchAppChannel.BETA) palette.green else palette.blue).copy(alpha = 0.14f), RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.BluetoothConnected,
                                        contentDescription = null,
                                        tint = if (selectedChannel == GarminManager.WatchAppChannel.BETA) palette.green else palette.blue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.padding(end = 8.dp)) {
                                    Text(
                                        text = if (isVi) "Kênh app đồng hồ" else "Watch App Channel",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.textPrimary
                                    )
                                    Spacer(modifier = Modifier.height(1.dp))
                                    Text(
                                        text = "${selectedChannel.label} • ${selectedChannel.id.take(8)}...",
                                        fontSize = 12.sp,
                                        color = palette.textSecondary
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .background(palette.pillTrack, CircleShape)
                                    .padding(2.dp)
                            ) {
                                GarminManager.WatchAppChannel.entries.forEach { ch ->
                                    val isSelected = selectedChannel == ch
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isSelected) palette.pillThumb else Color.Transparent,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable {
                                            if (!isSelected) {
                                                GarminManager.setWatchAppChannel(context, ch)
                                                android.widget.Toast.makeText(
                                                    context,
                                                    if (isVi) "Đã chọn kênh: ${ch.label}" else "Selected: ${ch.label}",
                                                    android.widget.Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    ) {
                                        Text(
                                            text = ch.label,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) (if (palette.isDark) palette.bg else Color.White) else palette.textSecondary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (onSendSimulation != null) {
                            QuickSimulationPresets.forEachIndexed { index, preset ->
                                HorizontalDivider(modifier = Modifier.padding(start = 58.dp), thickness = 0.5.dp, color = palette.separator)
                                val routeIcon = when (index) {
                                    0 -> Icons.Default.TurnRight
                                    1 -> Icons.Default.ArrowUpward
                                    2 -> Icons.Default.Route
                                    else -> Icons.Default.Check
                                }
                                val routeTitle = if (isVi) {
                                    listOf("Mô phỏng: Nội đô", "Mô phỏng: Cao tốc", "Mô phỏng: Vòng xuyến", "Mô phỏng: Đến nơi")[index]
                                } else {
                                    listOf("Sim: City route", "Sim: Highway route", "Sim: Roundabout", "Sim: Arrival")[index]
                                }
                                AppleSettingsRow(
                                    icon = routeIcon,
                                    iconTint = palette.blue,
                                    title = routeTitle,
                                    subtitle = if (isVi) preset.subtitleVi else preset.subtitleEn,
                                    showChevron = true,
                                    onClick = {
                                        if (index == 3) {
                                            val mockSummary = com.phucdnh.navigationiq.model.TripSummary(
                                                destination = "Lotte Mart",
                                                duration = "22m",
                                                distance = "8.4 km",
                                                avgSpeed = "26 km/h",
                                                startTime = "17:23",
                                                endTime = "17:45"
                                            )
                                            com.phucdnh.navigationiq.service.NavNotificationService.setSimulatedTripSummary(mockSummary)
                                            com.phucdnh.navigationiq.garmin.GarminManager.sendNavigationArrived(context, mockSummary)
                                        }
                                        onSendSimulation(
                                            NavigationInfo(
                                                isPublicTransport = true,
                                                units = "km",
                                                eta = preset.eta,
                                                length = preset.length,
                                                duration = preset.duration,
                                                distance = preset.distance,
                                                signs = if (isVi) preset.signsVi else preset.signsEn,
                                                progress = preset.progress
                                            )
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppleSettingsRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    badgeColor: Color = IosBlue,
    showChevron: Boolean = false,
    iconRes: Int? = null,
    onClick: (() -> Unit)? = null
) {
    val palette = LocalApplePalette.current
    val rowModifier = if (onClick != null) {
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 13.dp)
    } else {
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 13.dp)
    }

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(iconTint.copy(alpha = 0.14f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (iconRes != null) {
                    Image(
                        painter = androidx.compose.ui.res.painterResource(id = iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = palette.textSecondary
                )
            }
        }

        if (badgeText != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = badgeColor.copy(alpha = 0.14f)
            ) {
                Text(
                    text = badgeText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        if (showChevron) {
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.textTertiary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// =============================================================================
// PAGE 4: CONSOLE LOG PAGE (Live Telemetry & Filtered Monospace Logs)
// =============================================================================
private enum class LogFilter(val labelEn: String, val labelVi: String) {
    ALL("All", "Tất cả"),
    SEND("Send", "Gửi đi"),
    RECV("Recv", "Nhận về"),
    ALERT("Alerts", "Cảnh báo");

    fun label(isVi: Boolean) = if (isVi) labelVi else labelEn
}

@Composable
fun ConsoleLogPage(
    logs: List<String>,
    sentCount: Int,
    isHeartbeatLive: Boolean,
    isVi: Boolean
) {
    val palette = LocalApplePalette.current
    var selectedFilter by remember { mutableStateOf(LogFilter.ALL) }

    val filteredLogs = remember(logs, selectedFilter) {
        when (selectedFilter) {
            LogFilter.ALL -> logs
            LogFilter.SEND -> logs.filter {
                it.contains("[SEND") || it.contains("[PRESET]") || it.contains("[PROFILE]") || it.contains("[TOAST]")
            }
            LogFilter.RECV -> logs.filter {
                it.contains("[RECV") || it.contains("Device") || it.contains("Found")
            }
            LogFilter.ALERT -> logs.filter {
                it.contains("[WARN]") || it.contains("[FAIL]") || it.contains("[ERR]") || it.contains("error")
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 112.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Filter Bar & Quick Ping
        item {
            AppleFlatCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isVi) "${filteredLogs.size} bản ghi • Đã gửi $sentCount gói" else "${filteredLogs.size} entries • Sent $sentCount pkts",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary
                        )
                        Text(
                            text = if (isVi) "Gửi Ping" else "Send Ping",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.blue,
                            modifier = Modifier.clickable { GarminManager.sendPing() }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.pillTrack, CircleShape)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        LogFilter.entries.forEach { filter ->
                            val isSelected = (selectedFilter == filter)
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) palette.pillThumb else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedFilter = filter }
                            ) {
                                Text(
                                    text = filter.label(isVi),
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) (if (palette.isDark) palette.bg else Color.White) else palette.textSecondary,
                                    modifier = Modifier
                                        .padding(vertical = 6.dp)
                                        .wrapContentWidth(Alignment.CenterHorizontally)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Log Stream Card
        if (filteredLogs.isEmpty()) {
            item {
                AppleFlatCard {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 42.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isVi) "Chưa có bản ghi nhật ký nào trong mục này" else "No log entries found in this category",
                            fontSize = 13.sp,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        } else {
            item {
                AppleFlatCard {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        filteredLogs.forEachIndexed { index, entry ->
                            val tagColor = when {
                                entry.contains("[SEND") || entry.contains("[MAP]") -> palette.green
                                entry.contains("[FAIL]") || entry.contains("[ERR]") -> palette.red
                                entry.contains("[WARN]") -> palette.orange
                                entry.contains("[RECV") -> palette.blue
                                entry.contains("[PRESET]") || entry.contains("[PROFILE]") || entry.contains("[TOAST]") -> palette.indigo
                                else -> palette.textSecondary
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = tagColor,
                                    modifier = Modifier
                                        .padding(top = 5.dp)
                                        .size(6.dp)
                                ) {}
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = entry,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = palette.textPrimary,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            if (index < filteredLogs.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 30.dp),
                                    thickness = 0.5.dp,
                                    color = palette.separator
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// Shared Flat Content Layer Primitives (No Glass on Content Layer)
// =============================================================================
@Composable
fun AppleFlatCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalApplePalette.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = palette.card,
        content = content
    )
}

@Composable
fun AppleSectionHeader(title: String) {
    val palette = LocalApplePalette.current
    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = palette.textSecondary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, bottom = 6.dp)
    )
}

@Composable
fun ClickableLinkText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color,
    linkColor: Color,
    fontSize: androidx.compose.ui.unit.TextUnit = 12.sp,
    lineHeight: androidx.compose.ui.unit.TextUnit = 17.sp
) {
    val uriHandler = LocalUriHandler.current
    val urlRegex = remember {
        Regex("(https?://[^\\s]+|[a-zA-Z0-9-]+\\.[a-zA-Z0-9-.]+/[^\\s]*)")
    }

    val annotatedString = remember(text, color, linkColor) {
        buildAnnotatedString {
            var lastIndex = 0
            val matches = urlRegex.findAll(text)
            for (match in matches) {
                append(text.substring(lastIndex, match.range.first))
                val rawUrl = match.value
                val fullUrl = if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) rawUrl else "https://$rawUrl"
                pushStringAnnotation(tag = "URL", annotation = fullUrl)
                withStyle(
                    style = SpanStyle(
                        color = linkColor,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline
                    )
                ) {
                    append(rawUrl)
                }
                pop()
                lastIndex = match.range.last + 1
            }
            if (lastIndex < text.length) {
                append(text.substring(lastIndex))
            }
        }
    }

    ClickableText(
        text = annotatedString,
        modifier = modifier,
        style = TextStyle(
            color = color,
            fontSize = fontSize,
            lineHeight = lineHeight
        ),
        onClick = { offset ->
            annotatedString.getStringAnnotations(tag = "URL", start = offset, end = offset)
                .firstOrNull()?.let { annotation ->
                    try {
                        uriHandler.openUri(annotation.item)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
        }
    )
}

@Composable
private fun CompactAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(28.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    titleContentColor: Color = MaterialTheme.colorScheme.onSurface,
    textContentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    tonalElevation: androidx.compose.ui.unit.Dp = 6.dp
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            shape = shape,
            color = containerColor,
            tonalElevation = tonalElevation,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 14.dp)
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        icon()
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
                if (title != null) {
                    CompositionLocalProvider(LocalContentColor provides titleContentColor) {
                        ProvideTextStyle(
                            value = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 19.sp,
                                lineHeight = 25.sp
                            )
                        ) {
                            title()
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
                if (text != null) {
                    CompositionLocalProvider(LocalContentColor provides textContentColor) {
                        ProvideTextStyle(value = MaterialTheme.typography.bodyMedium) {
                            text()
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dismissButton != null) {
                        dismissButton()
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    confirmButton()
                }
            }
        }
    }
}

@Composable
fun UpdateDialog(
    updateInfo: AppUpdateInfo,
    isVi: Boolean,
    onDismiss: () -> Unit,
    onSkipVersion: () -> Unit,
    onUpdateNow: () -> Unit
) {
    val palette = LocalApplePalette.current
    CompactAlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = palette.card,
        tonalElevation = 6.dp,
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(palette.blue.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = null,
                    tint = palette.blue,
                    modifier = Modifier.size(26.dp)
                )
            }
        },
        title = {
            Text(
                text = if (isVi) "Phiên bản mới: v${updateInfo.versionName}" else "New Version: v${updateInfo.versionName}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                if (updateInfo.whatsNew.isNotBlank()) {
                    Text(
                        text = if (isVi) "Có gì mới:" else "What's new:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 160.dp)
                            .background(palette.bg, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        SelectionContainer {
                            ClickableLinkText(
                                text = updateInfo.whatsNew,
                                color = palette.textPrimary,
                                linkColor = palette.blue,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                modifier = Modifier.verticalScroll(rememberScrollState())
                            )
                        }
                    }
                } else {
                    Text(
                        text = if (isVi) "Đã có bản cập nhật mới trên GitHub với nhiều cải tiến và sửa lỗi." else "A new update is available on GitHub with performance improvements and bug fixes.",
                        fontSize = 13.sp,
                        color = palette.textSecondary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isVi) "Tải APK mới từ GitHub (hoặc tham gia Closed Beta Google Play)" else "Direct APK download from GitHub (or join Google Play Closed Beta)",
                    fontSize = 11.sp,
                    color = palette.textTertiary
                )
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onSkipVersion,
                    shape = ButtonDefaults.shape,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = palette.blue
                    )
                ) {
                    Text(
                        text = if (isVi) "Bỏ qua bản này" else "Skip this version",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onUpdateNow,
                    shape = ButtonDefaults.shape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.blue,
                        contentColor = if (palette.isDark) palette.bg else Color.White
                    )
                ) {
                    Text(
                        text = if (isVi) "Cập nhật" else "Update",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = null
    )
}

@Composable
fun TesterInviteDialog(
    isVi: Boolean,
    onDismiss: () -> Unit
) {
    val palette = LocalApplePalette.current
    val uriHandler = LocalUriHandler.current

    val playStoreUrl = "https://play.google.com/store/apps/details?id=com.phucdnh.navigationiq"

    CompactAlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = palette.card,
        tonalElevation = 6.dp,
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(palette.green.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_store),
                    contentDescription = null,
                    modifier = Modifier.size(26.dp)
                )
            }
        },
        title = {
            Text(
                text = if (isVi) "Đã có mặt trên Google Play" else "Now on Google Play",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Text(
                text = if (isVi)
                    "Navigation IQ đã chính thức phát hành trên Google Play! Bạn có thể cài đặt từ CH Play để nhận các bản cập nhật tự động mượt mà hơn."
                else
                    "Navigation IQ is now officially available on Google Play! Install from the Play Store to receive seamless automatic updates.",
                fontSize = 13.sp,
                color = palette.textSecondary,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismiss,
                    shape = CircleShape,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = palette.textSecondary
                    )
                ) {
                    Text(
                        text = if (isVi) "Bỏ qua" else "Ignore",
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = {
                        try {
                            uriHandler.openUri(playStoreUrl)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                        onDismiss()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.green,
                        contentColor = if (palette.isDark) palette.bg else Color.White
                    )
                ) {
                    Text(
                        text = if (isVi) "Mở" else "Open",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = null
    )
}

// =============================================================================
// System Helpers
// =============================================================================
private fun requestIgnoreBatteryOptimizations(context: Context) {
    try {
        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${context.packageName}")
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
    }
}


fun isNotificationServiceEnabled(context: Context): Boolean {
    val pkgName = context.packageName
    val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
    if (!TextUtils.isEmpty(flat)) {
        val names = flat.split(":")
        for (name in names) {
            val cn = ComponentName.unflattenFromString(name)
            if (cn != null && TextUtils.equals(pkgName, cn.packageName)) {
                return true
            }
        }
    }
    return false
}

fun isBatteryOptimizationIgnored(context: Context): Boolean {
    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    return pm?.isIgnoringBatteryOptimizations(context.packageName) == true
}