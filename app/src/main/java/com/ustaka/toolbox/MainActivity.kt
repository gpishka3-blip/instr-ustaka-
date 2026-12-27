package com.ustaka.toolbox

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.BluetoothSearching
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import android.graphics.Bitmap
import android.graphics.Paint
import android.util.Base64
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import java.io.ByteArrayOutputStream
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ustaka.toolbox.ai.GeminiGateway
import com.ustaka.toolbox.bluetooth.BluetoothScanResult
import com.ustaka.toolbox.bluetooth.BluetoothState
import com.ustaka.toolbox.bluetooth.BluetoothTools
import com.ustaka.toolbox.bluetooth.Elm327Client
import com.ustaka.toolbox.bluetooth.GmDtcCatalog
import com.ustaka.toolbox.bluetooth.ObdDecoder
import com.ustaka.toolbox.bluetooth.PairedDevice
import com.ustaka.toolbox.data.AppPreferencesStore
import com.ustaka.toolbox.data.AppPrefs
import com.ustaka.toolbox.data.HistoryEntry
import com.ustaka.toolbox.domain.Calculations
import com.ustaka.toolbox.domain.ConverterCategory
import com.ustaka.toolbox.domain.ProfessionGuide
import com.ustaka.toolbox.domain.ProfessionsCatalog
import com.ustaka.toolbox.domain.UnitConverter
import com.ustaka.toolbox.domain.ApplianceBrand
import com.ustaka.toolbox.domain.ApplianceError
import com.ustaka.toolbox.domain.BoilerCatalog
import com.ustaka.toolbox.domain.WasherCatalog
import com.ustaka.toolbox.domain.AirConditionerCatalog
import com.ustaka.toolbox.domain.FridgeCatalog
import com.ustaka.toolbox.domain.WaterHeaterCatalog
import com.ustaka.toolbox.domain.uz.AirConditionerCatalogUz
import com.ustaka.toolbox.domain.uz.BoilerCatalogUz
import com.ustaka.toolbox.domain.uz.FridgeCatalogUz
import com.ustaka.toolbox.domain.uz.GmDtcCatalogUz
import com.ustaka.toolbox.domain.uz.ProfessionsCatalogUz
import com.ustaka.toolbox.domain.uz.WasherCatalogUz
import com.ustaka.toolbox.domain.uz.WaterHeaterCatalogUz
import com.ustaka.toolbox.ui.AppLang
import com.ustaka.toolbox.ui.AppStrings
import com.ustaka.toolbox.ui.EstimateTab
import com.ustaka.toolbox.ui.UiStrings
import androidx.compose.ui.graphics.PathEffect
import com.ustaka.toolbox.ui.ArRulerOrFallbackTab
import com.ustaka.toolbox.ui.SmartRulerAndArTab
import com.ustaka.toolbox.ui.UzAutoHubSection
import com.ustaka.toolbox.domain.WasherBrand
import com.ustaka.toolbox.domain.WasherError
import com.ustaka.toolbox.measurement.ArCoreCapabilities
import com.ustaka.toolbox.measurement.DigitalLevelSensor
import com.ustaka.toolbox.measurement.LevelReading
import com.ustaka.toolbox.recognition.DetectionFrame
import com.ustaka.toolbox.recognition.OnDeviceObjectDetector
import com.ustaka.toolbox.update.AppUpdate
import com.ustaka.toolbox.update.DownloadState
import com.ustaka.toolbox.update.UpdateCheckWorker
import com.ustaka.toolbox.update.UpdateManager
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.math.abs

// Flagship Obsidian / Titanium / Cyan / Brushed Gold palette
private val Obsidian = Color(0xFF090E1C)
private val SurfaceDark = Color(0xFF0E1629)
private val CardGlass = Color(0xFF131E38)
private val CardElevated = Color(0xFF192748)
private val Hairline = Color.White.copy(alpha = 0.08f)
private val Cyan = Color(0xFF22C7E8)
private val CyanSoft = Color(0xFF22C7E8).copy(alpha = 0.14f)
private val Gold = Color(0xFFFFC65C)
private val GoldSoft = Color(0xFFFFC65C).copy(alpha = 0.14f)
private val Emerald = Color(0xFF39D98A)
private val Coral = Color(0xFFFF6B6B)
private val TextMuted = Color(0xFF96A3BE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UpdateCheckWorker.schedule(applicationContext, enabled = true)
        setContent { UstakaApp() }
    }
}

private enum class Page { HOME, CAMERA, MEASURE, CALCULATORS, AI, DEVICES, PROFESSIONS, HISTORY }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UstakaApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val prefs by AppPreferencesStore.observe(context).collectAsState(initial = AppPrefs())

    var page by remember { mutableStateOf(Page.HOME) }
    var calculatorInitialTab by remember { mutableIntStateOf(0) }
    var measureInitialTab by remember { mutableIntStateOf(0) }
    var aiDraftPrompt by remember { mutableStateOf("") }
    var showUpdateSheet by remember { mutableStateOf(false) }

    // Shared OTA update state
    var checkingUpdate by remember { mutableStateOf(false) }
    var updateMessage by remember { mutableStateOf("Актуальная версия ${BuildConfig.VERSION_NAME}") }
    var availableUpdate by remember { mutableStateOf<AppUpdate?>(null) }
    var downloadProgress by remember { mutableStateOf<Int?>(null) }
    var downloadedApk by remember { mutableStateOf<File?>(null) }
    var shaVerified by remember { mutableStateOf<Boolean?>(null) }

    val activeRepo = UpdateManager.resolveRepository(prefs.githubRepository)
    val appLang = AppLang.fromCode(prefs.language)
    val s = AppStrings.get(appLang)
    val toggleLanguage: () -> Unit = {
        val next = if (appLang == AppLang.RU) AppLang.UZ else AppLang.RU
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        scope.launch { AppPreferencesStore.setLanguage(context, next.code) }
    }

    fun runUpdateCheck() {
        checkingUpdate = true
        updateMessage = "Проверка GitHub Releases…"
        scope.launch {
            try {
                val update = UpdateManager.check(prefs.githubRepository, prefs.githubToken)
                AppPreferencesStore.setLastUpdateCheckMs(context, System.currentTimeMillis())
                availableUpdate = update
                downloadedApk = null
                shaVerified = null
                updateMessage = if (update == null) {
                    "Актуальная версия ${BuildConfig.VERSION_NAME}"
                } else {
                    "Доступно обновление ${update.version}"
                }
            } catch (e: Exception) {
                updateMessage = e.message ?: "Не удалось проверить обновления"
            } finally {
                checkingUpdate = false
            }
        }
    }

    val installOrDownload: () -> Unit = {
        val apk = downloadedApk
        val upd = availableUpdate
        if (apk != null) {
            UpdateManager.installApk(context, apk)
        } else if (upd != null) {
            scope.launch {
                UpdateManager.downloadApk(context, upd, prefs.githubToken).collect { state ->
                    when (state) {
                        is DownloadState.Progress -> downloadProgress = state.percent
                        is DownloadState.Completed -> {
                            downloadProgress = null
                            downloadedApk = state.file
                            shaVerified = state.shaVerified
                            updateMessage = if (state.shaVerified == true) {
                                "SHA-256 подтверждён. Готово к установке."
                            } else {
                                "APK скачан. Нажми «Установить»."
                            }
                            UpdateManager.installApk(context, state.file)
                        }
                        is DownloadState.Error -> {
                            downloadProgress = null
                            updateMessage = state.message
                        }
                    }
                }
            }
        } else {
            runUpdateCheck()
        }
    }

    LaunchedEffect(activeRepo) {
        if (prefs.autoUpdateEnabled && UpdateManager.isRepositoryConfigured(activeRepo)) {
            runUpdateCheck()
        }
    }

    val saveHistory: (String, String) -> Unit = { category, text ->
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            AppPreferencesStore.addHistory(context, category, text)
            Toast.makeText(context, "Сохранено в историю", Toast.LENGTH_SHORT).show()
        }
    }

    val navigateTo: (Page) -> Unit = { target ->
        if (page != target) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            page = target
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Cyan,
            secondary = Gold,
            background = Obsidian,
            surface = SurfaceDark,
            surfaceVariant = CardGlass,
            onPrimary = Obsidian,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Obsidian,
            bottomBar = {
                FloatingNavBar(
                    current = page,
                    strings = s,
                    onSelect = navigateTo
                )
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                Crossfade(targetState = page, animationSpec = tween(220), label = "page_transition") { current ->
                    when (current) {
                        Page.HOME -> HomeScreen(
                            prefs = prefs,
                            strings = s,
                            lang = appLang,
                            onToggleLang = toggleLanguage,
                            activeRepo = activeRepo,
                            checkingUpdate = checkingUpdate,
                            updateMessage = updateMessage,
                            availableUpdate = availableUpdate,
                            downloadProgress = downloadProgress,
                            downloadedApk = downloadedApk,
                            onOpenSettings = { showUpdateSheet = true },
                            onOpen = navigateTo,
                            onOpenCalculatorTab = { tab ->
                                calculatorInitialTab = tab
                                navigateTo(Page.CALCULATORS)
                            },
                            onOpenMeasureTab = { tab ->
                                measureInitialTab = tab
                                navigateTo(Page.MEASURE)
                            },
                            onInstallOrDownload = { showUpdateSheet = true }
                        )
                        Page.CAMERA -> CameraScreen(
                            geminiEndpoint = prefs.geminiEndpoint,
                            strings = s,
                            lang = appLang,
                            onAskGemini = { hint ->
                                aiDraftPrompt = hint
                                navigateTo(Page.AI)
                            }
                        )
                        Page.MEASURE -> MeasureScreen(
                            initialTab = measureInitialTab,
                            strings = s,
                            prefs = prefs,
                            onSave = { saveHistory("Замеры", it) },
                            onSaveCalibration = { pitch, roll ->
                                scope.launch { AppPreferencesStore.setLevelCalibration(context, pitch, roll) }
                            }
                        )
                        Page.CALCULATORS -> CalculatorsScreen(
                            initialTab = calculatorInitialTab,
                            strings = s,
                            lang = appLang,
                            onSave = { cat, text -> saveHistory(cat, text) },
                            onAskGemini = { prompt ->
                                aiDraftPrompt = prompt
                                navigateTo(Page.AI)
                            }
                        )
                        Page.AI -> AiScreen(
                            prefs = prefs,
                            strings = s,
                            lang = appLang,
                            initialPrompt = aiDraftPrompt,
                            onConsumePrompt = { aiDraftPrompt = "" },
                            onSaveEndpoint = { url -> scope.launch { AppPreferencesStore.setGeminiEndpoint(context, url) } }
                        )
                        Page.DEVICES -> DevicesScreen(
                            lang = appLang,
                            onBack = { navigateTo(Page.HOME) },
                            onSave = { saveHistory("OBD-II", it) },
                            onAskGemini = { prompt ->
                                aiDraftPrompt = prompt
                                navigateTo(Page.AI)
                            }
                        )
                        Page.PROFESSIONS -> ProfessionsScreen(
                            lang = appLang,
                            onBack = { navigateTo(Page.HOME) },
                            onOpenCalculator = { tab ->
                                calculatorInitialTab = tab
                                navigateTo(Page.CALCULATORS)
                            },
                            onAskGemini = { prompt ->
                                aiDraftPrompt = prompt
                                navigateTo(Page.AI)
                            }
                        )
                        Page.HISTORY -> HistoryScreen(
                            lang = appLang,
                            history = prefs.history,
                            onBack = { navigateTo(Page.HOME) },
                            onDelete = { id -> scope.launch { AppPreferencesStore.deleteHistoryItem(context, id) } },
                            onClearAll = { scope.launch { AppPreferencesStore.clearHistory(context) } }
                        )
                    }
                }
            }
        }

        if (showUpdateSheet) {
            UpdateSettingsSheet(
                prefs = prefs,
                strings = s,
                activeRepo = activeRepo,
                checking = checkingUpdate,
                statusMessage = updateMessage,
                availableUpdate = availableUpdate,
                downloadProgress = downloadProgress,
                downloadedApk = downloadedApk,
                shaVerified = shaVerified,
                onInstallOrDownload = installOrDownload,
                onDismiss = { showUpdateSheet = false },
                onSaveAndCheck = { repo, token, auto ->
                    scope.launch {
                        AppPreferencesStore.setGithubRepository(context, repo)
                        AppPreferencesStore.setGithubToken(context, token)
                        AppPreferencesStore.setAutoUpdateEnabled(context, auto)
                        UpdateCheckWorker.schedule(context, auto)
                        runUpdateCheck()
                    }
                }
            )
        }
    }
}

@Composable
private fun FloatingNavBar(
    current: Page,
    strings: UiStrings,
    onSelect: (Page) -> Unit
) {
    val navItems = listOf(
        Triple(Page.HOME, "Главная", Icons.Default.Home),
        Triple(Page.CAMERA, "Камера", Icons.Default.CameraAlt),
        Triple(Page.MEASURE, "Замеры", Icons.Default.Straighten),
        Triple(Page.CALCULATORS, "Расчёты", Icons.Default.Calculate),
        Triple(Page.AI, "AI", Icons.Default.AutoAwesome)
    )
    Surface(
        color = SurfaceDark.copy(alpha = 0.96f),
        shadowElevation = 12.dp,
        border = BorderStroke(1.dp, Hairline),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEach { (target, label, icon) ->
                val selected = current == target
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) CyanSoft else Color.Transparent)
                        .clickable { onSelect(target) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (selected) Cyan else TextMuted,
                        modifier = Modifier.size(21.dp)
                    )
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) Cyan else TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun BrandTopBar(
    title: String,
    subtitle: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Surface(
                color = CardGlass,
                shape = CircleShape,
                border = BorderStroke(1.dp, Hairline),
                modifier = Modifier.size(40.dp).clickable { onBack() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = Cyan, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = TextMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

@Composable
private fun HomeScreen(
    prefs: AppPrefs,
    strings: UiStrings,
    lang: AppLang,
    onToggleLang: () -> Unit,
    activeRepo: String,
    checkingUpdate: Boolean,
    updateMessage: String,
    availableUpdate: AppUpdate?,
    downloadProgress: Int?,
    downloadedApk: File?,
    onOpenSettings: () -> Unit,
    onOpen: (Page) -> Unit,
    onOpenCalculatorTab: (Int) -> Unit,
    onOpenMeasureTab: (Int) -> Unit,
    onInstallOrDownload: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Sleek Top Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.ic_3d_trades),
                contentDescription = "INSTRO",
                modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(strings.appBrand, color = Color.White, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 15.sp)
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(GoldSoft)
                            .border(1.dp, Gold.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text("PRO", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    }
                }
                Text("v${BuildConfig.VERSION_NAME} · ${activeRepo.substringAfter('/').ifBlank { "TOOLBOX" }}", color = TextMuted, fontSize = 10.sp)
            }
            Surface(
                color = CyanSoft,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Cyan.copy(alpha = 0.5f)),
                modifier = Modifier.height(34.dp).clickable { onToggleLang() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "RU",
                        color = if (lang == AppLang.RU) Gold else TextMuted,
                        fontSize = 11.sp,
                        fontWeight = if (lang == AppLang.RU) FontWeight.ExtraBold else FontWeight.Medium
                    )
                    Text("|", color = TextMuted.copy(alpha = 0.5f), fontSize = 11.sp)
                    Text(
                        "ÖZ",
                        color = if (lang == AppLang.UZ) Gold else TextMuted,
                        fontSize = 11.sp,
                        fontWeight = if (lang == AppLang.UZ) FontWeight.ExtraBold else FontWeight.Medium
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            Surface(
                color = CardGlass,
                shape = CircleShape,
                border = BorderStroke(1.dp, Hairline),
                modifier = Modifier.size(38.dp).clickable { onOpen(Page.HISTORY) }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.History, "История", tint = Cyan, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                color = CardGlass,
                shape = CircleShape,
                border = BorderStroke(1.dp, Hairline),
                modifier = Modifier.size(38.dp).clickable { onOpenSettings() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Settings, "Настройки", tint = Gold, modifier = Modifier.size(18.dp))
                }
            }
        }

        // OTA Update Card with unmistakable action button
        val hasUpdate = availableUpdate != null || downloadedApk != null
        Surface(
            color = if (hasUpdate) CyanSoft else CardGlass,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, if (hasUpdate) Gold.copy(alpha = 0.65f) else Hairline),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clickable { if (hasUpdate) onInstallOrDownload() else onOpenSettings() }
        ) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (hasUpdate) Gold else Emerald)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (checkingUpdate) strings.otaChecking else updateMessage,
                        color = if (hasUpdate) Color.White else TextMuted,
                        fontSize = 12.sp,
                        fontWeight = if (hasUpdate) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (hasUpdate) strings.otaSettingsHint else strings.otaGithub,
                        color = if (hasUpdate) Gold else Cyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                downloadProgress?.let { pct ->
                    LinearProgressIndicator(
                        progress = { pct / 100f },
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                        color = Gold,
                        trackColor = Color.White.copy(alpha = 0.12f)
                    )
                }
            }
        }

        // Cinematic Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(178.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, Hairline, RoundedCornerShape(24.dp))
        ) {
            Image(
                painter = painterResource(R.drawable.hero_workshop),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Obsidian.copy(alpha = 0.94f),
                                Obsidian.copy(alpha = 0.72f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier.fillMaxSize().padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniBadge("ОФЛАЙН-ГОТОВ", Emerald)
                    MiniBadge("12 ПРОФЕССИЙ", Cyan)
                }
                Column {
                    Text(
                        strings.heroTitle,
                        color = Color.White,
                        fontSize = 23.sp,
                        lineHeight = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(strings.heroSubtitle, color = TextMuted, fontSize = 11.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onOpen(Page.CAMERA) },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.heroScannerBtn, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onOpenMeasureTab(1) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Gold.copy(alpha = 0.6f)),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(strings.heroLevelBtn, color = Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Quick Action Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickChip(strings.chipElectric, Icons.Default.Bolt, Gold) { onOpenCalculatorTab(1) }
            QuickChip(strings.chipTile, Icons.Default.GridView, Cyan) { onOpenCalculatorTab(0) }
            QuickChip(strings.chipWasher, Icons.Default.LocalLaundryService, Cyan) { onOpenCalculatorTab(2) }
            QuickChip(strings.chipBoiler, Icons.Default.LocalFireDepartment, Gold) { onOpenCalculatorTab(3) }
            QuickChip(strings.chipWaterHeater, Icons.Default.WaterDrop, Cyan) { onOpenCalculatorTab(4) }
            QuickChip(strings.chipFridge, Icons.Default.Kitchen, Cyan) { onOpenCalculatorTab(5) }
            QuickChip(strings.chipAc, Icons.Default.AcUnit, Cyan) { onOpenCalculatorTab(6) }
            QuickChip(strings.chipEstimate, Icons.Default.ReceiptLong, Gold) { onOpenCalculatorTab(7) }
            QuickChip(strings.chipUzAuto, Icons.Default.DirectionsCar, Gold) { onOpen(Page.DEVICES) }
            QuickChip(strings.chipAngle, Icons.Default.SquareFoot, Cyan) { onOpenCalculatorTab(8) }
            QuickChip(strings.chipConverter, Icons.Default.SwapHoriz, Emerald) { onOpenCalculatorTab(9) }
            QuickChip("${strings.chipHistory} (${prefs.history.size})", Icons.Default.History, TextMuted) { onOpen(Page.HISTORY) }
        }

        // Section Label
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                strings.sectionTools,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.6.sp,
                modifier = Modifier.weight(1f)
            )
            Text(strings.modulesCount, color = TextMuted, fontSize = 11.sp)
        }

        // 2x3 Photorealistic 3D Tool Grid
        val tiles = listOf(
            ToolTile(strings.tileMeasure, strings.tileMeasureSub, R.drawable.ic_3d_measure, Cyan) { onOpen(Page.MEASURE) },
            ToolTile(strings.tileCamera, strings.tileCameraSub, R.drawable.ic_3d_camera, Cyan) { onOpen(Page.CAMERA) },
            ToolTile(strings.tileCalc, strings.tileCalcSub, R.drawable.ic_3d_calc, Gold) { onOpenCalculatorTab(0) },
            ToolTile(strings.tileObd, strings.tileObdSub, R.drawable.ic_3d_obd, Gold) { onOpen(Page.DEVICES) },
            ToolTile(strings.tileAi, strings.tileAiSub, R.drawable.ic_3d_ai, Cyan) { onOpen(Page.AI) },
            ToolTile(strings.tileTrades, strings.tileTradesSub, R.drawable.ic_3d_trades, Emerald) { onOpen(Page.PROFESSIONS) }
        )
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            tiles.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { tile ->
                        ToolCard3D(tile, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private data class ToolTile(
    val title: String,
    val subtitle: String,
    @DrawableRes val iconRes: Int,
    val accent: Color,
    val onClick: () -> Unit
)

@Composable
private fun ToolCard3D(tile: ToolTile, modifier: Modifier = Modifier) {
    Surface(
        color = CardGlass,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Hairline),
        modifier = modifier.clickable { tile.onClick() }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(tile.iconRes),
                    contentDescription = tile.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, Hairline, RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.weight(1f))
                Icon(
                    Icons.Default.NorthEast,
                    contentDescription = null,
                    tint = tile.accent.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(tile.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(tile.subtitle, color = TextMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun MiniBadge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text, color = color, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
    }
}

@Composable
private fun QuickChip(label: String, icon: ImageVector, tint: Color, onClick: () -> Unit) {
    Surface(
        color = CardGlass,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Hairline),
        modifier = Modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(15.dp))
            Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UpdateSettingsSheet(
    prefs: AppPrefs,
    strings: UiStrings,
    activeRepo: String,
    checking: Boolean,
    statusMessage: String,
    availableUpdate: AppUpdate?,
    downloadProgress: Int?,
    downloadedApk: File?,
    shaVerified: Boolean?,
    onInstallOrDownload: () -> Unit,
    onDismiss: () -> Unit,
    onSaveAndCheck: (repo: String, token: String, auto: Boolean) -> Unit
) {
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    val context = LocalContext.current

    var repoDraft by remember(prefs.githubRepository) { mutableStateOf(prefs.githubRepository.ifBlank { activeRepo }) }
    var tokenDraft by remember(prefs.githubToken) { mutableStateOf(prefs.githubToken) }
    var autoDraft by remember(prefs.autoUpdateEnabled) { mutableStateOf(prefs.autoUpdateEnabled) }
    var showRepoSettings by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        dragHandle = { BottomSheetDefaults.DragHandle(color = TextMuted.copy(alpha = 0.4f)) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(strings.settingsTitle, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(statusMessage, color = Cyan, fontSize = 12.sp)
            if (shaVerified == true) {
                Text("Последний APK прошёл проверку SHA-256.", color = Emerald, fontSize = 11.sp)
            }
            availableUpdate?.notes?.takeIf { it.isNotBlank() }?.let { notes ->
                Card(colors = CardDefaults.cardColors(containerColor = CardGlass)) {
                    Text(notes.take(400), color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(12.dp))
                }
            }

            if (availableUpdate != null || downloadedApk != null) {
                Button(
                    onClick = onInstallOrDownload,
                    enabled = downloadProgress == null,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(
                        text = when {
                            downloadProgress != null -> "${strings.downloading} ${downloadProgress}%…"
                            downloadedApk != null -> strings.installUpdate
                            else -> "${strings.updateNow} (${availableUpdate?.version.orEmpty()})"
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
                downloadProgress?.let { pct ->
                    LinearProgressIndicator(
                        progress = { pct / 100f },
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                        color = Gold,
                        trackColor = Color.White.copy(alpha = 0.12f)
                    )
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (tokenDraft.isNotBlank()) strings.repoHiddenOk else strings.repoDefaultBaked,
                    color = Emerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(onClick = { showRepoSettings = !showRepoSettings }) {
                    Text(if (showRepoSettings) strings.repoToggleHide else "Токен", color = TextMuted, fontSize = 11.sp)
                }
            }
            if (showRepoSettings) {
                OutlinedTextField(
                    value = tokenDraft,
                    onValueChange = { tokenDraft = it },
                    label = { Text("Fine-Grained токен (приватный репо)") },
                    placeholder = { Text("github_pat_... (Contents: Read-only)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(strings.autoCheck12h, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text(strings.autoCheckSub, color = TextMuted, fontSize = 11.sp)
                }
                Switch(
                    checked = autoDraft,
                    onCheckedChange = { enabled ->
                        autoDraft = enabled
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                        ) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )
            }

            Button(
                enabled = !checking,
                onClick = { onSaveAndCheck(repoDraft, tokenDraft, autoDraft) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(if (checking) "Проверка…" else "Сохранить и проверить", fontWeight = FontWeight.Bold)
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = CardGlass),
                border = BorderStroke(1.dp, Hairline)
            ) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("ДИАГНОСТИКА ПРИЛОЖЕНИЯ", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("Версия: ${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE})", color = Color.White, fontSize = 12.sp)
                    Text("Записей в истории: ${prefs.history.size}", color = TextMuted, fontSize = 12.sp)
                    Text("Android SDK: ${Build.VERSION.SDK_INT}", color = TextMuted, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun CameraScreen(
    geminiEndpoint: String,
    strings: UiStrings,
    lang: AppLang,
    onAskGemini: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }

    var detectEnabled by remember { mutableStateOf(true) }
    var torchOn by remember { mutableStateOf(false) }
    var zoom2x by remember { mutableStateOf(false) }
    var gridOn by remember { mutableStateOf(true) }
    val horizonSensor = remember { DigitalLevelSensor(context) }
    var horizonReading by remember { mutableStateOf(LevelReading()) }
    DisposableEffect(Unit) {
        horizonSensor.start { r -> horizonReading = r }
        onDispose { horizonSensor.stop() }
    }
    var detectionFrame by remember { mutableStateOf(DetectionFrame(emptyList(), 0, 0)) }
    var cameraRef by remember { mutableStateOf<Camera?>(null) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    val visionScope = rememberCoroutineScope()
    var visionBusy by remember { mutableStateOf(false) }
    var visionAnswer by remember { mutableStateOf<String?>(null) }

    val detector = remember { OnDeviceObjectDetector() }
    val executor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose {
            detector.close()
            executor.shutdown()
        }
    }

    LaunchedEffect(torchOn, cameraRef) {
        cameraRef?.cameraControl?.enableTorch(torchOn)
    }
    LaunchedEffect(zoom2x, cameraRef) {
        cameraRef?.cameraControl?.setZoomRatio(if (zoom2x) 2.0f else 1.0f)
    }

    Column(Modifier.fillMaxSize()) {
        BrandTopBar(strings.cameraTitle, strings.cameraSub)
        if (!granted) {
            Column(
                Modifier.fillMaxSize().padding(28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_3d_camera),
                    contentDescription = null,
                    modifier = Modifier.size(96.dp).clip(RoundedCornerShape(24.dp))
                )
                Spacer(Modifier.height(16.dp))
                Text("Нужен доступ к камере", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Для живого распознавания объектов, прицела и фонарика.", color = TextMuted, fontSize = 13.sp)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }, shape = RoundedCornerShape(14.dp)) {
                    Text("Разрешить камеру")
                }
            }
        } else {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, Hairline, RoundedCornerShape(24.dp))
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        val previewView = PreviewView(ctx).also { previewViewRef = it }
                        val future = ProcessCameraProvider.getInstance(ctx)
                        future.addListener({
                            val provider = future.get()
                            val preview = Preview.Builder().build().also {
                                it.surfaceProvider = previewView.surfaceProvider
                            }
                            val analysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                                .also { ia ->
                                    ia.setAnalyzer(
                                        executor,
                                        detector.createAnalyzer(
                                            enabledProvider = { detectEnabled },
                                            onResult = { frame -> detectionFrame = frame }
                                        )
                                    )
                                }
                            try {
                                provider.unbindAll()
                                cameraRef = provider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    analysis
                                )
                            } catch (_: Exception) {}
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    }
                )

                Canvas(Modifier.fillMaxSize()) {
                    if (gridOn) {
                        val gCol = Color.White.copy(alpha = 0.22f)
                        drawLine(gCol, Offset(size.width / 3f, 0f), Offset(size.width / 3f, size.height), 1f)
                        drawLine(gCol, Offset(size.width * 2f / 3f, 0f), Offset(size.width * 2f / 3f, size.height), 1f)
                        drawLine(gCol, Offset(0f, size.height / 3f), Offset(size.width, size.height / 3f), 1f)
                        drawLine(gCol, Offset(0f, size.height * 2f / 3f), Offset(size.width, size.height * 2f / 3f), 1f)
                    }
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val isFlat = abs(horizonReading.rollDeg) < 1.0
                    val horizonColor = if (isFlat) Emerald else Cyan.copy(alpha = 0.75f)
                    drawLine(horizonColor, Offset(cx - 32f, cy), Offset(cx + 32f, cy), strokeWidth = 2f)
                    drawLine(horizonColor, Offset(cx, cy - 26f), Offset(cx, cy + 26f), strokeWidth = 2f)
                    drawCircle(horizonColor, radius = 16f, center = Offset(cx, cy), style = Stroke(width = 2f))

                    if (detectEnabled && detectionFrame.imageWidth > 0 && detectionFrame.imageHeight > 0) {
                        val sx = size.width / detectionFrame.imageWidth.toFloat()
                        val sy = size.height / detectionFrame.imageHeight.toFloat()
                        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.argb(215, 12, 18, 28) }
                        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = android.graphics.Color.rgb(255, 193, 69)
                            textSize = 34f
                            isFakeBoldText = true
                        }
                        detectionFrame.items.forEach { item ->
                            val left = item.left * sx
                            val top = item.top * sy
                            val right = item.right * sx
                            val bottom = item.bottom * sy
                            drawRect(
                                color = Gold,
                                topLeft = Offset(left, top),
                                size = Size((right - left).coerceAtLeast(4f), (bottom - top).coerceAtLeast(4f)),
                                style = Stroke(width = 4f)
                            )
                            val pct = (item.confidence * 100).toInt()
                            val labelText = if (pct > 0) "${item.label} $pct%" else item.label
                            val tw = textPaint.measureText(labelText)
                            val pillTop = (top - 48f).coerceAtLeast(8f)
                            drawContext.canvas.nativeCanvas.drawRoundRect(
                                left, pillTop, left + tw + 24f, pillTop + 44f, 12f, 12f, bgPaint
                            )
                            drawContext.canvas.nativeCanvas.drawText(labelText, left + 12f, pillTop + 32f, textPaint)
                        }
                    }
                }

                // Clean 2-row frosted control bar (no clipped buttons)
                Column(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Obsidian.copy(alpha = 0.86f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = detectEnabled,
                            onClick = { detectEnabled = !detectEnabled },
                            label = { Text(if (detectEnabled) strings.camFrameOn else strings.camFrameOff, fontSize = 11.sp, maxLines = 1) }
                        )
                        FilterChip(
                            selected = torchOn,
                            onClick = { torchOn = !torchOn },
                            label = { Text(strings.camTorch, fontSize = 11.sp, maxLines = 1) }
                        )
                        FilterChip(
                            selected = zoom2x,
                            onClick = { zoom2x = !zoom2x },
                            label = { Text(if (zoom2x) "2×" else "1×", fontSize = 11.sp, maxLines = 1) }
                        )
                        FilterChip(
                            selected = gridOn,
                            onClick = { gridOn = !gridOn },
                            label = { Text(strings.camGrid, fontSize = 11.sp, maxLines = 1) }
                        )
                    }
                    Button(
                        enabled = !visionBusy,
                        onClick = {
                            val bmp = previewViewRef?.bitmap
                            if (bmp == null) {
                                visionAnswer = "Кадр камеры ещё не готов. Попробуй через секунду."
                            } else {
                                visionBusy = true
                                visionAnswer = null
                                visionScope.launch {
                                    visionAnswer = try {
                                        val maxDim = 960
                                        val scale = minOf(maxDim.toFloat() / bmp.width, maxDim.toFloat() / bmp.height, 1f)
                                        val scaled = if (scale < 1f) {
                                            Bitmap.createScaledBitmap(bmp, (bmp.width * scale).toInt(), (bmp.height * scale).toInt(), true)
                                        } else bmp
                                        val out = ByteArrayOutputStream()
                                        scaled.compress(Bitmap.CompressFormat.JPEG, 78, out)
                                        val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                                        GeminiGateway.askWithImage(
                                            endpoint = geminiEndpoint,
                                            prompt = "Что точно на этом фото (название предмета, бренд, модель, деталь, узел авто или код ошибки на экране)? Ответь кратко и конкретно по-русски.",
                                            imageBase64 = b64,
                                            lang = lang.code
                                        )
                                    } catch (e: Exception) {
                                        "Не удалось распознать через AI: ${e.message}"
                                    } finally {
                                        visionBusy = false
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    ) {
                        if (visionBusy) {
                            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = Obsidian)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.camAnalyzing, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.camAiBtn, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            visionAnswer?.let { resp ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardGlass),
                    border = BorderStroke(1.dp, Gold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(strings.camVisionTitle, color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(resp, color = Color.White, fontSize = 12.sp, lineHeight = 17.sp)
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { copyToClipboard(context, "Instro PRO Vision", resp) }) {
                                Text(strings.camCopy, color = Cyan, fontSize = 11.sp)
                            }
                            TextButton(onClick = { visionAnswer = null }) {
                                Text(strings.camClose, color = TextMuted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
            val statusText = when {
                !detectEnabled -> "Анализ поставлен на паузу."
                detectionFrame.items.isEmpty() -> "Наведи на предмет и нажми «Что это?» для точного ответа Gemini Vision."
                else -> "ML Kit: " + detectionFrame.items.joinToString(" · ") {
                    "${it.label} ${(it.confidence * 100).toInt()}%"
                }
            }
            Text(statusText, color = TextMuted, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
        }
    }
}

@Composable
private fun MeasureScreen(
    initialTab: Int,
    strings: UiStrings,
    prefs: AppPrefs,
    onSave: (String) -> Unit,
    onSaveCalibration: (Double, Double) -> Unit
) {
    var mode by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    val modes = listOf(strings.tabRoom, strings.tabLevel, strings.tabRuler)

    Column(Modifier.fillMaxSize()) {
        BrandTopBar(strings.measureTitle, strings.measureSub)
        PrimaryTabRow(selectedTabIndex = mode, containerColor = SurfaceDark, contentColor = Cyan) {
            modes.forEachIndexed { idx, label ->
                Tab(selected = mode == idx, onClick = { mode = idx }, text = { Text(label, fontSize = 13.sp) })
            }
        }
        when (mode) {
            0 -> RoomMeasureTab(onSave)
            1 -> DigitalLevelTab(prefs, onSaveCalibration, onSave)
            2 -> ArRulerOrFallbackTab(onSave)
        }
    }
}

@Composable
private fun RoomMeasureTab(onSave: (String) -> Unit) {
    var length by remember { mutableStateOf("4,0") }
    var width by remember { mutableStateOf("5,0") }
    var height by remember { mutableStateOf("2,8") }
    var openings by remember { mutableStateOf("4,5") }

    val l = Calculations.parseDecimal(length) ?: 0.0
    val w = Calculations.parseDecimal(width) ?: 0.0
    val h = Calculations.parseDecimal(height) ?: 0.0
    val o = Calculations.parseDecimal(openings) ?: 0.0

    val area = Calculations.area(l, w)
    val perimeter = Calculations.perimeter(l, w)
    val wallGross = Calculations.wallArea(l, w, h)
    val wallNet = Calculations.wallAreaNet(l, w, h, o)
    val volume = Calculations.volume(l, w, h)
    val diagonal = Calculations.diagonal(l, w)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f)) { NumberField("Длина (м)", length) { length = it } }
            Box(Modifier.weight(1f)) { NumberField("Ширина (м)", width) { width = it } }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f)) { NumberField("Высота (м)", height) { height = it } }
            Box(Modifier.weight(1f)) { NumberField("Проёмы (м²)", openings) { openings = it } }
        }

        // KPI hero row
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiCard("ПОЛ", "%.2f м²".format(area), Cyan, Modifier.weight(1f))
            KpiCard("СТЕНЫ ЧИСТ.", "%.2f м²".format(wallNet), Gold, Modifier.weight(1f))
        }
        ResultCard("Периметр (плинтус)", "%.2f м".format(perimeter))
        ResultCard("Стены (без вычета проёмов)", "%.2f м²".format(wallGross))
        ResultCard("Объём помещения", "%.2f м³".format(volume))
        ResultCard("Диагональ (проверка 90°)", "%.3f м".format(diagonal))
        val laminateM2 = Calculations.withWaste(area, 10.0)
        val bars = Calculations.baseboardBars(perimeter)
        val primerL = Calculations.paintLiters(wallNet, 8.5, 1, 5.0) ?: 0.0
        val paint2L = Calculations.paintLiters(wallNet, 10.0, 2, 10.0) ?: 0.0
        ResultCard("Ламинат / линолеум (+10%)", "%.2f м²".format(laminateM2))
        ResultCard("Плинтус 2.5 м (минус дверь)", "$bars шт")
        ResultCard("Грунт / краска (2 слоя)", "%.1f л / %.1f л".format(primerL, paint2L))

        Button(
            onClick = {
                onSave("Помещение ${"%.2f".format(l)}×${"%.2f".format(w)}×${"%.2f".format(h)} м | пол ${"%.2f".format(area)} м² | стены чист. ${"%.2f".format(wallNet)} м² | диаг. ${"%.3f".format(diagonal)} м")
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Default.Save, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Сохранить расчёт", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DigitalLevelTab(
    prefs: AppPrefs,
    onSaveCalibration: (Double, Double) -> Unit,
    onSave: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current
    val sensor = remember { DigitalLevelSensor(context) }
    var reading by remember { mutableStateOf(LevelReading()) }
    var frozen by remember { mutableStateOf(false) }
    var wasLevel by remember { mutableStateOf(false) }
    var cameraBg by remember { mutableStateOf(true) }
    var levelMode by remember { mutableStateOf("Оба") } // "Горизонт", "Вертикаль", "Оба"
    var camGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val camPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        camGranted = it
        if (it) cameraBg = true
    }

    DisposableEffect(Unit) {
        sensor.start { r -> if (!frozen) reading = r }
        onDispose { sensor.stop() }
    }

    val pitch = reading.pitchDeg - prefs.levelOffsetPitchDeg
    val roll = reading.rollDeg - prefs.levelOffsetRollDeg
    val isLevel = abs(pitch) < 0.5 && abs(roll) < 0.5

    LaunchedEffect(isLevel) {
        if (isLevel && !wasLevel && !frozen) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        wasLevel = isLevel
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!reading.hasSensor) {
            ResultCard("Акселерометр", "Датчик недоступен на устройстве")
            return@Column
        }

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = cameraBg && camGranted,
                onClick = {
                    if (!camGranted) camPermLauncher.launch(Manifest.permission.CAMERA)
                    else cameraBg = !cameraBg
                },
                label = { Text(if (cameraBg && camGranted) "Камера ВКЛ" else "Камера ВЫКЛ", fontSize = 11.sp) }
            )
            listOf("Оба", "Горизонт", "Вертикаль").forEach { m ->
                FilterChip(
                    selected = levelMode == m,
                    onClick = { levelMode = m },
                    label = { Text(m, fontSize = 11.sp) }
                )
            }
        }

        val showH = levelMode == "Оба" || levelMode == "Горизонт"
        val showV = levelMode == "Оба" || levelMode == "Вертикаль"
        val horizOk = abs(roll) < 0.5
        val vertOk = abs(pitch) < 0.5
        val activeOk = when (levelMode) {
            "Горизонт" -> horizOk
            "Вертикаль" -> vertOk
            else -> isLevel
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.radialGradient(listOf(CardElevated, Obsidian)))
                .border(2.5.dp, if (activeOk) Emerald else Cyan.copy(alpha = 0.7f), RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (cameraBg && camGranted) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        val future = ProcessCameraProvider.getInstance(ctx)
                        future.addListener({
                            try {
                                val provider = future.get()
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                provider.unbindAll()
                                provider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview
                                )
                            } catch (_: Exception) {
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    }
                )
            }
            Canvas(Modifier.fillMaxSize()) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(20f, 12f), 0f)
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = size.minDimension * 0.36f
                val maxTilt = 15.0
                val dx = ((roll.coerceIn(-maxTilt, maxTilt) / maxTilt) * (r * 0.85)).toFloat()
                val dy = ((pitch.coerceIn(-maxTilt, maxTilt) / maxTilt) * (r * 0.85)).toFloat()

                // Center dashed control line: HORIZONTAL (turns bright green at 0.0°!)
                if (showH) {
                    val hColor = if (horizOk) Emerald else Color.White.copy(alpha = 0.75f)
                    drawLine(
                        color = hColor,
                        start = Offset(0f, cy),
                        end = Offset(size.width, cy),
                        strokeWidth = if (horizOk) 5f else 3f,
                        pathEffect = dash
                    )
                }
                // Center dashed control line: VERTICAL (turns bright green at 0.0°!)
                if (showV) {
                    val vColor = if (vertOk) Emerald else Color.White.copy(alpha = 0.75f)
                    drawLine(
                        color = vColor,
                        start = Offset(cx, 0f),
                        end = Offset(cx, size.height),
                        strokeWidth = if (vertOk) 5f else 3f,
                        pathEffect = dash
                    )
                }

                // Target ring + glowing bubble (капля)
                drawCircle(Color.White.copy(alpha = 0.28f), radius = r, center = Offset(cx, cy), style = Stroke(2f))
                drawCircle(if (activeOk) Emerald else Color.White.copy(alpha = 0.55f), radius = 28f, center = Offset(cx, cy), style = Stroke(3f))
                drawCircle(
                    color = if (activeOk) Emerald else Gold,
                    radius = 20f,
                    center = Offset(cx + if (showH) dx else 0f, cy + if (showV) dy else 0f)
                )
            }
            // Crisp live angle HUD badge top-center
            Surface(
                color = Color(0xCC0C121C),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp)
            ) {
                Text(
                    text = if (activeOk) "0.0° · РОВНО!" else "X: %.1f°   Y: %.1f°".format(roll, pitch),
                    color = if (activeOk) Emerald else Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            KpiCard("PITCH (Y)", "%.1f°".format(pitch), if (isLevel) Emerald else Cyan, Modifier.weight(1f))
            KpiCard("ROLL (X)", "%.1f°".format(roll), if (isLevel) Emerald else Gold, Modifier.weight(1f))
        }
        val slopeDegMax = maxOf(abs(pitch), abs(roll))
        val slopePct = Calculations.angleToPercent(slopeDegMax)
        val slopeMm = Calculations.angleToMmPerM(slopeDegMax)
        ResultCard("Статус уровня", if (isLevel) "РОВНО (в допуске 0.5°)" else "Есть наклон")
        ResultCard("Уклон (% / мм на метр)", "%.1f%% · %.0f мм/м".format(slopePct, slopeMm))
        ResultCard("Канализация Ø110 / Ø50", "норма 20 / 30 мм/м")
        OutlinedButton(
            onClick = { onSave("Уровень: pitch %.1f°, roll %.1f° (уклон %.1f%% / %.0f мм/м)".format(pitch, roll, slopePct, slopeMm)) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Сохранить угол в историю", color = Cyan) }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { frozen = !frozen },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(46.dp)
            ) { Text(if (frozen) "Продолжить" else "Зафиксировать") }
            OutlinedButton(
                onClick = {
                    onSaveCalibration(reading.pitchDeg, reading.rollDeg)
                    Toast.makeText(context, "Ноль откалиброван", Toast.LENGTH_SHORT).show()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(46.dp)
            ) { Text("Задать 0°", color = Cyan) }
        }
        TextButton(onClick = { onSaveCalibration(0.0, 0.0) }) {
            Text("Сбросить калибровку", color = TextMuted)
        }
    }
}

@Composable
private fun ArCoreStatusTab() {
    val context = LocalContext.current
    var status by remember { mutableStateOf("Проверка ARCore…") }

    LaunchedEffect(Unit) {
        status = ArCoreCapabilities.availability(context)
    }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ResultCard("Статус ARCore", status)
        Button(
            onClick = { status = ArCoreCapabilities.availability(context) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp)
        ) { Text("Проверить повторно") }
        Card(
            colors = CardDefaults.cardColors(containerColor = CardGlass),
            border = BorderStroke(1.dp, Hairline)
        ) {
            Text(
                "Политика точности: для устройств без сертификации ARCore или Depth API всегда доступны точный ручной расчёт, цифровой уровень и Bluetooth-дальномеры.",
                color = TextMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Composable
private fun CalculatorsScreen(
    initialTab: Int,
    strings: UiStrings,
    lang: AppLang,
    onSave: (String, String) -> Unit,
    onAskGemini: (String) -> Unit
) {
    val isUz = lang == AppLang.UZ
    var tab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 9)) }
    val tabs = strings.calcTabs

    Column(Modifier.fillMaxSize()) {
        BrandTopBar(strings.calcTitle, strings.calcSub)
        PrimaryScrollableTabRow(
            selectedTabIndex = tab,
            containerColor = SurfaceDark,
            contentColor = Cyan,
            edgePadding = 12.dp
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(selected = tab == idx, onClick = { tab = idx }, text = { Text(label, fontSize = 13.sp) })
            }
        }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (tab) {
                0 -> SurfaceAndTileCalc(lang, onSave)
                1 -> ElectricalCalc(lang, onSave)
                2 -> WasherRepairTab(lang, onSave, onAskGemini)
                3 -> ApplianceRepairTab(
                    lang = lang,
                    categoryLabel = if (isUz) "Qozonlar" else "Котлы",
                    subtitle = if (isUz) "Ikki konturli gaz qozonlari: atmosferali, turbo, kondensatsion" else "Двухконтурные газовые: атмосферные, турбо, конденсационные",
                    safetyNote = if (isUz) BoilerCatalogUz.safetyNote else BoilerCatalog.safetyNote,
                    quickChecks = if (isUz) BoilerCatalogUz.quickChecks else BoilerCatalog.quickChecks,
                    brands = if (isUz) BoilerCatalogUz.brands else BoilerCatalog.brands,
                    searchHint = if (isUz) "Kod (E01, E10, 02, 501, F.28) yoki belgi (alanga yöq, bosim)…" else "Код (E01, E10, 02, 501, F.28) или симптом (нет розжига, давление)…",
                    onSave = onSave,
                    onAskGemini = onAskGemini
                )
                4 -> ApplianceRepairTab(
                    lang = lang,
                    categoryLabel = if (isUz) "Boylerlar" else "Бойлеры",
                    subtitle = if (isUz) "Elektr yiğuvçi va oqimli suv isitgiçlar" else "Электрические накопительные и проточные водонагреватели",
                    safetyNote = if (isUz) WaterHeaterCatalogUz.safetyNote else WaterHeaterCatalog.safetyNote,
                    quickChecks = if (isUz) WaterHeaterCatalogUz.universalDiagnostics else WaterHeaterCatalog.universalDiagnostics,
                    brands = if (isUz) WaterHeaterCatalogUz.brands else WaterHeaterCatalog.brands,
                    searchHint = if (isUz) "Kod (E1, E2, E3, UZO) yoki belgi (tok uradi, tomçilaydi, quyqa)…" else "Код (E1, E2, E3, УЗО) или симптом (бьёт током, капает, накипь)…",
                    onSave = onSave,
                    onAskGemini = onAskGemini
                )
                5 -> ApplianceRepairTab(
                    lang = lang,
                    categoryLabel = if (isUz) "Muzlatgiçlar" else "Холодильники",
                    subtitle = if (isUz) "No Frost, inverter va tomçili (Samsung, LG, Artel, Bosch, Atlant va b.)" else "No Frost, инверторные и капельные (Samsung, LG, Artel, Bosch, Atlant и др.)",
                    safetyNote = if (isUz) FridgeCatalogUz.safetyNote else FridgeCatalog.safetyNote,
                    quickChecks = if (isUz) FridgeCatalogUz.quickChecks else FridgeCatalog.quickChecks,
                    brands = if (isUz) FridgeCatalogUz.brands else FridgeCatalog.brands,
                    searchHint = if (isUz) "Kod (1E, 21E, Er FF, F1, E4) yoki belgi (sovutmaydi, muz, suv)…" else "Код (1E, 21E, Er FF, F1, E4) или симптом (не морозит, лёд, вода)…",
                    onSave = onSave,
                    onAskGemini = onAskGemini
                )
                6 -> ApplianceRepairTab(
                    lang = lang,
                    categoryLabel = if (isUz) "Konditsionerlar" else "Сплит-системы",
                    subtitle = if (isUz) "Split-tizimlar On/Off va Inverter (Artel, Gree, Midea, AUX, Samsung, LG, Daikin)" else "Кондиционеры On/Off и Inverter (Artel, Gree, Midea, AUX, Samsung, LG, Daikin)",
                    safetyNote = if (isUz) AirConditionerCatalogUz.safetyNote else AirConditionerCatalog.safetyNote,
                    quickChecks = if (isUz) AirConditionerCatalogUz.quickChecks else AirConditionerCatalog.quickChecks,
                    brands = if (isUz) AirConditionerCatalogUz.brands else AirConditionerCatalog.brands,
                    searchHint = if (isUz) "Kod (E1, E5, E6, CH05, H6, U4) yoki belgi (sovutmaydi, tomçilaydi, muzlagan)…" else "Код (E1, E5, E6, CH05, H6, U4) или симптом (не холодит, капает, обмёрз)…",
                    onSave = onSave,
                    onAskGemini = onAskGemini
                )
                7 -> EstimateTab(onSave, strings, lang)
                8 -> SquareAngleCalc(lang, onSave)
                9 -> ConverterTab(lang, onSave)
            }
        }
    }
}

@Composable
private fun SurfaceAndTileCalc(lang: AppLang, onSave: (String, String) -> Unit) {
    val isUz = lang == AppLang.UZ
    var areaText by remember { mutableStateOf("18") }
    var tileW by remember { mutableStateOf("60") }
    var tileL by remember { mutableStateOf("60") }
    var waste by remember { mutableStateOf("10") }
    var coverage by remember { mutableStateOf("10") }
    var coats by remember { mutableStateOf("2") }

    val area = Calculations.parseDecimal(areaText) ?: 0.0
    val w = Calculations.parseDecimal(tileW) ?: 0.0
    val l = Calculations.parseDecimal(tileL) ?: 0.0
    val wp = Calculations.parseDecimal(waste) ?: 0.0
    val cov = Calculations.parseDecimal(coverage) ?: 0.0
    val c = (Calculations.parseDecimal(coats) ?: 1.0).toInt().coerceAtLeast(1)

    val totalArea = Calculations.withWaste(area, wp)
    val tiles = Calculations.tilesNeeded(area, w, l, wp)
    val paint = Calculations.paintLiters(area, cov, c, wp)

    NumberField(if (isUz) "Yuzasi maydoni (m²)" else "Площадь поверхности (м²)", areaText) { areaText = it }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) { NumberField(if (isUz) "Kafel eni (sm)" else "Шир. плитки (см)", tileW) { tileW = it } }
        Box(Modifier.weight(1f)) { NumberField(if (isUz) "Kafel uz. (sm)" else "Дл. плитки (см)", tileL) { tileL = it } }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) { NumberField(if (isUz) "Zaxira (%)" else "Запас (%)", waste) { waste = it } }
        Box(Modifier.weight(1f)) { NumberField(if (isUz) "Sarf (m²/l)" else "Расход (м²/л)", coverage) { coverage = it } }
    }
    NumberField(if (isUz) "Böyoq qatlamlari soni" else "Количество слоёв краски", coats) { coats = it }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        KpiCard(if (isUz) "KAFEL" else "ПЛИТКА", tiles?.let { if (isUz) "$it dona" else "$it шт" } ?: "—", Cyan, Modifier.weight(1f))
        KpiCard(if (isUz) "BÖYOQ" else "КРАСКА", paint?.let { if (isUz) "%.2f l".format(it) else "%.2f л".format(it) } ?: "—", Gold, Modifier.weight(1f))
    }
    ResultCard(if (isUz) "Zaxirali maydon" else "Площадь с запасом", if (isUz) "%.2f m²".format(totalArea) else "%.2f м²".format(totalArea))

    Button(
        onClick = {
            if (isUz) onSave("Materiallar", "Maydon ${"%.2f".format(totalArea)} m² | kafel ${tiles ?: 0} dona | böyoq ${paint?.let { "%.2f".format(it) } ?: "0"} l")
            else onSave("Материалы", "Площадь ${"%.2f".format(totalArea)} м² | плитка ${tiles ?: 0} шт | краска ${paint?.let { "%.2f".format(it) } ?: "0"} л")
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp)
    ) { Text(if (isUz) "Hisobni saqlaş" else "Сохранить расчёт", fontWeight = FontWeight.Bold) }
}

@Composable
private fun ElectricalCalc(lang: AppLang, onSave: (String, String) -> Unit) {
    val isUz = lang == AppLang.UZ
    var threePhase by remember { mutableStateOf(false) }
    var powerW by remember { mutableStateOf("3500") }
    var voltageV by remember { mutableStateOf("230") }
    var cosPhi by remember { mutableStateOf("0,95") }
    var lengthM by remember { mutableStateOf("25") }

    val p = Calculations.parseDecimal(powerW) ?: 0.0
    val v = Calculations.parseDecimal(voltageV) ?: if (threePhase) 380.0 else 230.0
    val pf = Calculations.parseDecimal(cosPhi) ?: 1.0
    val len = Calculations.parseDecimal(lengthM) ?: 0.0

    val current = (if (threePhase) Calculations.cableCurrentThreePhase(p, v, pf) else Calculations.cableCurrent(p, v, pf)) ?: 0.0
    val section = Calculations.recommendedCopperSectionMm2(current)
    val breaker = Calculations.recommendedBreakerLabel(section)
    val res = Calculations.copperResistanceOhmPerKm(section) ?: 0.0
    val vDrop = if (threePhase) Calculations.voltageDropThreePhase(current, len, res) else Calculations.voltageDropSinglePhase(current, len, res)
    val vDropPct = if (v > 0) (vDrop / v) * 100.0 else 0.0
    val dropStatus = when {
        vDropPct <= 3.0 -> if (isUz) "ME’YOR (≤ 3%)" else "НОРМА (≤ 3%)"
        vDropPct <= 5.0 -> if (isUz) "RUXSAT (3–5%)" else "ДОПУСТИМО (3–5%)"
        else -> if (isUz) "KÖP (> 5%) — kesimni oşiring" else "МНОГО (> 5%) — увеличь сечение"
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = !threePhase,
            onClick = { threePhase = false; voltageV = "230" },
            label = { Text(if (isUz) "1 faza (230 V)" else "1 фаза (230 В)") }
        )
        FilterChip(
            selected = threePhase,
            onClick = { threePhase = true; voltageV = "380" },
            label = { Text(if (isUz) "3 faza (380 V)" else "3 фазы (380 В)") }
        )
    }
    NumberField(if (isUz) "Yuklama quvvati (Vt)" else "Мощность нагрузки (Вт)", powerW) { powerW = it }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) { NumberField(if (isUz) "Kuçlaniş (V)" else "Напряжение (В)", voltageV) { voltageV = it } }
        Box(Modifier.weight(1f)) { NumberField("cos φ", cosPhi) { cosPhi = it } }
    }
    NumberField(if (isUz) "Liniya uzunligi (m)" else "Длина линии (м)", lengthM) { lengthM = it }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        KpiCard(if (isUz) "TOK" else "ТОК", if (isUz) "%.2f A".format(current) else "%.2f А".format(current), Cyan, Modifier.weight(1f))
        KpiCard(if (isUz) "MIS" else "МЕДЬ", if (isUz) "$section mm²" else "$section мм²", Gold, Modifier.weight(1f))
    }
    ResultCard(if (isUz) "Tavsiya avtomat" else "Рекоменд. автомат", breaker)
    ResultCard(if (isUz) "Kuçlaniş tuşişi" else "Падение напряжения", if (isUz) "%.2f V (%.2f%%)".format(vDrop, vDropPct) else "%.2f В (%.2f%%)".format(vDrop, vDropPct))
    ResultCard(if (isUz) "Yöqotiş bahosi" else "Оценка потерь", dropStatus)

    Text(
        if (isUz) "Mis kabel liniyasi uçun ma’lumotnoma hisobi. Ötkaziş usuli va avtomat nominalini PUE böyiça tekşiring."
        else "Справочный расчёт для медной линии. Проверяй способ прокладки и номинал автомата по ПУЭ.",
        color = Gold,
        fontSize = 11.sp
    )
    Button(
        onClick = {
            if (isUz) onSave("Elektrika", "${"%.0f".format(p)} Vt / ${"%.0f".format(v)} V | tok ${"%.2f".format(current)} A | mis $section mm² | ΔU ${"%.2f".format(vDropPct)}%")
            else onSave("Электрика", "${"%.0f".format(p)} Вт / ${"%.0f".format(v)} В | ток ${"%.2f".format(current)} А | медь $section мм² | ΔU ${"%.2f".format(vDropPct)}%")
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp)
    ) { Text(if (isUz) "Hisobni saqlaş" else "Сохранить расчёт", fontWeight = FontWeight.Bold) }
}

@Composable
private fun WasherRepairTab(
    lang: AppLang,
    onSave: (String, String) -> Unit,
    onAskGemini: (String) -> Unit
) {
    val isUz = lang == AppLang.UZ
    val brands = if (isUz) WasherCatalogUz.brands else WasherCatalog.brands
    val photoTips = if (isUz) WasherCatalogUz.universalPhotoTips else WasherCatalog.universalPhotoTips

    var mode by remember { mutableIntStateOf(0) } // 0 = Ошибки, 1 = Узнать по фото
    var selectedBrandId by remember { mutableStateOf("all") }
    var search by remember { mutableStateOf("") }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = mode == 0,
            onClick = { mode = 0 },
            label = { Text(if (isUz) "Xatolar va ta’mir" else "Ошибки и ремонт", fontSize = 12.sp) }
        )
        FilterChip(
            selected = mode == 1,
            onClick = { mode = 1 },
            label = { Text(if (isUz) "Foto böyiça aniqlaş" else "Узнать марку по фото", fontSize = 12.sp) }
        )
    }

    Text(
        if (isUz) "Faqat frontal yuklama (vertikallarsiz). ${brands.size} ta brend guruhi — 100% oflayn."
        else "Только фронтальная загрузка (без вертикальных). ${brands.size} групп брендов — 100% офлайн.",
        color = Gold,
        fontSize = 11.sp
    )

    if (mode == 1) {
        Text(
            if (isUz) "FOTO BÖYIÇA MARKANI QANDAY ANIQLAŞ" else "КАК ОПРЕДЕЛИТЬ МАРКУ ПО ФОТО",
            color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp
        )
        photoTips.forEach { (title, tip) ->
            Surface(
                color = CardGlass,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(tip, color = Color.White, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            if (isUz) "BRENDLAR BÖYIÇA FARQLOVÇI BELGILAR" else "ОТЛИЧИТЕЛЬНЫЕ ПРИЗНАКИ ПО БРЕНДАМ",
            color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp
        )
        brands.forEach { brand ->
            Surface(
                color = CardGlass,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Hairline),
                modifier = Modifier.fillMaxWidth().clickable {
                    selectedBrandId = brand.id
                    mode = 0
                }
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(brand.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Text(if (isUz) "Xatolar →" else "Ошибки →", color = Cyan, fontSize = 11.sp)
                    }
                    Text(if (isUz) "Foto belgilari: ${brand.photoSign}" else "Фото-признаки: ${brand.photoSign}", color = TextMuted, fontSize = 12.sp)
                    Text(if (isUz) "Zaif joylari: ${brand.commonWeakness}" else "Слабые места: ${brand.commonWeakness}", color = Gold, fontSize = 11.sp)
                }
            }
        }
    } else {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = {
                Text(
                    if (isUz) "Kod (OE, E18, 4E, F05) yoki belgi (suv tökmayapti)…"
                    else "Код (OE, E18, 4E, F05) или симптом (не сливает)…",
                    fontSize = 12.sp
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedBrandId == "all",
                onClick = { selectedBrandId = "all" },
                label = { Text(if (isUz) "Hammasi" else "Все", fontSize = 11.sp) }
            )
            brands.forEach { brand ->
                FilterChip(
                    selected = selectedBrandId == brand.id,
                    onClick = { selectedBrandId = brand.id },
                    label = { Text(brand.name, fontSize = 11.sp) }
                )
            }
        }

        val matches = brands
            .filter { selectedBrandId == "all" || it.id == selectedBrandId }
            .flatMap { brand ->
                brand.errors.mapNotNull { err ->
                    val hay = "${brand.name} ${err.code} ${err.title} ${err.symptoms} ${err.cause} ${err.howToFix}".lowercase()
                    if (search.isBlank() || hay.contains(search.trim().lowercase())) brand to err else null
                }
            }

        Text(if (isUz) "Topilgan xatolar: ${matches.size}" else "Найдено ошибок: ${matches.size}", color = TextMuted, fontSize = 11.sp)

        matches.forEach { (brand: WasherBrand, err: WasherError) ->
            Surface(
                color = CardGlass,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniBadge(err.code, Gold)
                        Text(brand.name, color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    }
                    Text(err.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(if (isUz) "Belgilar: ${err.symptoms}" else "Симптомы: ${err.symptoms}", color = TextMuted, fontSize = 12.sp)
                    Text(if (isUz) "Sabab: ${err.cause}" else "Причина: ${err.cause}", color = Color.White, fontSize = 12.sp)
                    Text(if (isUz) "Birinçi tekşiring: ${err.checkFirst}" else "Проверить первым: ${err.checkFirst}", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text(if (isUz) "Qanday tuzatiş: ${err.howToFix}" else "Как починить: ${err.howToFix}", color = Emerald, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = {
                            onSave(if (isUz) "Kir yuvish maş." else "Стиралки", "${brand.name} ${err.code} — ${err.title} | ${err.howToFix}")
                        }) { Text(if (isUz) "Saqlaş" else "Сохранить", color = Cyan, fontSize = 11.sp) }
                        TextButton(onClick = {
                            val prompt = if (isUz) {
                                "Frontal kir yuvish maşinasi ${brand.name}, ${err.code} xatosi (${err.title}). Qadam-baqadam diagnostika va multimetr bilan nimani tekşirişni ayt."
                            } else {
                                "Фронтальная стиральная машина ${brand.name}, ошибка ${err.code} (${err.title}). Подскажи пошаговую диагностику и что проверить мультиметром."
                            }
                            onAskGemini(prompt)
                        }) { Text(if (isUz) "AI dan söraş" else "Спросить AI", color = Gold, fontSize = 11.sp) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ApplianceRepairTab(
    lang: AppLang,
    categoryLabel: String,
    subtitle: String,
    safetyNote: String,
    quickChecks: List<Pair<String, String>>,
    brands: List<ApplianceBrand>,
    searchHint: String,
    onSave: (String, String) -> Unit,
    onAskGemini: (String) -> Unit
) {
    val isUz = lang == AppLang.UZ
    var mode by remember { mutableIntStateOf(0) } // 0 = Ошибки, 1 = Экспресс-диагностика
    var selectedBrandId by remember { mutableStateOf("all") }
    var search by remember { mutableStateOf("") }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = mode == 0,
            onClick = { mode = 0 },
            label = { Text(if (isUz) "Xatolar (${brands.size} brend)" else "Ошибки (${brands.size} брендов)", fontSize = 12.sp) }
        )
        FilterChip(
            selected = mode == 1,
            onClick = { mode = 1 },
            label = { Text(if (isUz) "Tez ma’lumot" else "Шпаргалка", fontSize = 12.sp) }
        )
    }
    Text(subtitle, color = TextMuted, fontSize = 11.sp)
    Surface(
        color = GoldSoft,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(safetyNote, color = Gold, fontSize = 11.sp, modifier = Modifier.padding(10.dp))
    }

    if (mode == 1) {
        quickChecks.forEach { (title, desc) ->
            Surface(
                color = CardGlass,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, color = Cyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(desc, color = Color.White, fontSize = 12.sp)
                }
            }
        }
        brands.forEach { brand ->
            Surface(
                color = CardGlass,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Hairline),
                modifier = Modifier.fillMaxWidth().clickable {
                    selectedBrandId = brand.id
                    mode = 0
                }
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(brand.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(brand.typesNote, color = TextMuted, fontSize = 11.sp)
                    }
                    Text(if (isUz) "Kodlar →" else "Коды →", color = Cyan, fontSize = 11.sp)
                }
            }
        }
    } else {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text(searchHint, fontSize = 12.sp) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedBrandId == "all",
                onClick = { selectedBrandId = "all" },
                label = { Text(if (isUz) "Hammasi" else "Все", fontSize = 11.sp) }
            )
            brands.forEach { brand ->
                FilterChip(
                    selected = selectedBrandId == brand.id,
                    onClick = { selectedBrandId = brand.id },
                    label = { Text(brand.name, fontSize = 11.sp) }
                )
            }
        }

        val matches = brands
            .filter { selectedBrandId == "all" || it.id == selectedBrandId }
            .flatMap { brand ->
                brand.errors.mapNotNull { err ->
                    val hay = "${brand.name} ${err.code} ${err.title} ${err.symptoms} ${err.cause} ${err.howToFix}".lowercase()
                    if (search.isBlank() || hay.contains(search.trim().lowercase())) brand to err else null
                }
            }

        Text(if (isUz) "Topilgan yozuvlar: ${matches.size}" else "Найдено записей: ${matches.size}", color = TextMuted, fontSize = 11.sp)

        matches.forEach { (brand: ApplianceBrand, err: ApplianceError) ->
            Surface(
                color = CardGlass,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniBadge(err.code, Gold)
                        Text(brand.name, color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    }
                    Text(err.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(if (isUz) "Belgilar: ${err.symptoms}" else "Симптомы: ${err.symptoms}", color = TextMuted, fontSize = 12.sp)
                    Text(if (isUz) "Sabab: ${err.cause}" else "Причина: ${err.cause}", color = Color.White, fontSize = 12.sp)
                    Text(if (isUz) "Birinçi tekşiring: ${err.checkFirst}" else "Проверить первым: ${err.checkFirst}", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text(if (isUz) "Qanday tuzatiş: ${err.howToFix}" else "Как починить: ${err.howToFix}", color = Emerald, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = {
                            onSave(categoryLabel, "${brand.name} ${err.code} — ${err.title} | ${err.howToFix}")
                        }) { Text(if (isUz) "Saqlaş" else "Сохранить", color = Cyan, fontSize = 11.sp) }
                        TextButton(onClick = {
                            val prompt = if (isUz) {
                                "$categoryLabel ${brand.name}, ${err.code} xatosi (${err.title}). Qadam-baqadam diagnostika va xavfsiz ta’mirlashni ayt."
                            } else {
                                "$categoryLabel ${brand.name}, ошибка ${err.code} (${err.title}). Подскажи пошаговую диагностику и безопасный ремонт."
                            }
                            onAskGemini(prompt)
                        }) { Text(if (isUz) "AI dan söraş" else "Спросить AI", color = Gold, fontSize = 11.sp) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SquareAngleCalc(lang: AppLang, onSave: (String, String) -> Unit) {
    val isUz = lang == AppLang.UZ
    var lenText by remember { mutableStateOf("3,0") }
    var widText by remember { mutableStateOf("4,0") }
    var measuredText by remember { mutableStateOf("5,00") }

    val l = Calculations.parseDecimal(lenText) ?: 0.0
    val w = Calculations.parseDecimal(widText) ?: 0.0
    val expected = Calculations.diagonal(l, w)
    val measured = Calculations.parseDecimal(measuredText) ?: expected
    val diffMm = Calculations.diagonalDeviationMm(expected, measured)

    NumberField(if (isUz) "Tomon A (m)" else "Сторона A (м)", lenText) { lenText = it }
    NumberField(if (isUz) "Tomon B (m)" else "Сторона B (м)", widText) { widText = it }
    NumberField(if (isUz) "Haqiqiy diagonal (m)" else "Фактическая диагональ (м)", measuredText) { measuredText = it }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        KpiCard(if (isUz) "ETALON 90°" else "ЭТАЛОН 90°", if (isUz) "%.3f m".format(expected) else "%.3f м".format(expected), Cyan, Modifier.weight(1f))
        KpiCard(if (isUz) "OĞİŞ" else "ОТКЛОНЕНИЕ", if (isUz) "%.1f mm".format(diffMm) else "%.1f мм".format(diffMm), if (diffMm <= 5.0) Emerald else Gold, Modifier.weight(1f))
    }

    Button(
        onClick = {
            if (isUz) onSave("Burçak 90°", "A=${"%.2f".format(l)} m, B=${"%.2f".format(w)} m | etalon ${"%.3f".format(expected)} m | oğiş ${"%.1f".format(diffMm)} mm")
            else onSave("Угол 90°", "A=${"%.2f".format(l)} м, B=${"%.2f".format(w)} м | эталон ${"%.3f".format(expected)} м | откл. ${"%.1f".format(diffMm)} мм")
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp)
    ) { Text(if (isUz) "Hisobni saqlaş" else "Сохранить расчёт", fontWeight = FontWeight.Bold) }
}

@Composable
private fun ConverterTab(lang: AppLang, onSave: (String, String) -> Unit) {
    val isUz = lang == AppLang.UZ
    var category by remember { mutableStateOf(ConverterCategory.LENGTH) }
    var rawValue by remember { mutableStateOf("1,0") }
    val value = Calculations.parseDecimal(rawValue) ?: 0.0
    val results = UnitConverter.convert(category, value, isUz)

    fun catTitle(c: ConverterCategory): String = if (!isUz) c.title else when (c) {
        ConverterCategory.LENGTH -> "Uzunlik"
        ConverterCategory.AREA -> "Maydon"
        ConverterCategory.TEMP -> "Harorat"
        ConverterCategory.POWER -> "Quvvat"
        ConverterCategory.PRESSURE -> "Bosim"
    }
    fun catHint(c: ConverterCategory): String = if (!isUz) c.hint else when (c) {
        ConverterCategory.LENGTH -> "Metr (m)"
        ConverterCategory.AREA -> "Kvadrat metr (m²)"
        ConverterCategory.TEMP -> "Harorat (°C)"
        ConverterCategory.POWER -> "Kilovatt (kVt)"
        ConverterCategory.PRESSURE -> "Bar (bar)"
    }

    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ConverterCategory.entries.forEach { cat ->
            FilterChip(
                selected = category == cat,
                onClick = { category = cat },
                label = { Text(catTitle(cat), fontSize = 12.sp) }
            )
        }
    }
    NumberField(catHint(category), rawValue) { rawValue = it }
    results.forEach { line ->
        ResultCard(line.label, line.value)
    }
    Button(
        onClick = {
            val summary = "${catTitle(category)}: $rawValue → " + results.joinToString(" | ") { "${it.label}: ${it.value}" }
            onSave(if (isUz) "Konverter" else "Конвертер", summary)
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp)
    ) { Text(if (isUz) "Natijani saqlaş" else "Сохранить результат", fontWeight = FontWeight.Bold) }
}

@Composable
private fun AiScreen(
    prefs: AppPrefs,
    strings: UiStrings,
    lang: AppLang,
    initialPrompt: String,
    onConsumePrompt: () -> Unit,
    onSaveEndpoint: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var endpoint by remember(prefs.geminiEndpoint) { mutableStateOf(prefs.geminiEndpoint) }
    var prompt by remember { mutableStateOf("") }
    var answer by remember(lang) { mutableStateOf(strings.aiDefaultAnswer) }
    var busy by remember { mutableStateOf(false) }
    var showServerSettings by remember { mutableStateOf(false) }

    LaunchedEffect(initialPrompt) {
        if (initialPrompt.isNotBlank()) {
            prompt = initialPrompt
            onConsumePrompt()
        }
    }

    val quickPrompts = strings.aiQuickPrompts

    Column(Modifier.fillMaxSize()) {
        BrandTopBar(strings.aiTitle, strings.aiSub)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(strings.aiServerConnected, color = Emerald, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                TextButton(onClick = { showServerSettings = !showServerSettings }) {
                    Icon(Icons.Default.Settings, null, tint = TextMuted, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (showServerSettings) strings.aiHide else strings.aiServerSettings, color = TextMuted, fontSize = 11.sp)
                }
            }
            if (showServerSettings) {
                OutlinedTextField(
                    value = endpoint,
                    onValueChange = { endpoint = it },
                    label = { Text("Адрес HTTPS-прокси Gemini (Cloudflare Worker)") },
                    placeholder = { Text("https://ustaka-proxy.workers.dev") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedButton(
                    onClick = {
                        if (endpoint.isNotBlank()) {
                            onSaveEndpoint(endpoint)
                            busy = true
                            scope.launch {
                                answer = try {
                                    GeminiGateway.checkHealth(endpoint)
                                } catch (e: Exception) {
                                    "Проверка не прошла: ${e.message}"
                                }
                                busy = false
                            }
                        } else {
                            answer = "Сначала вставь HTTPS-адрес твоего Cloudflare Worker."
                        }
                    },
                    enabled = !busy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) { Text(strings.aiCheckWorker, color = Cyan, fontSize = 12.sp) }
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                quickPrompts.forEach { qp ->
                    AssistChip(onClick = { prompt = qp }, label = { Text(qp, fontSize = 11.sp) })
                }
            }
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                label = { Text(strings.aiPromptLabel) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            Button(
                onClick = {
                    if (endpoint.isNotBlank() && prompt.isNotBlank()) {
                        onSaveEndpoint(endpoint)
                        busy = true
                        scope.launch {
                            answer = try {
                                GeminiGateway.ask(endpoint, prompt, lang = lang.code)
                            } catch (e: Exception) {
                                "Ошибка: ${e.message}"
                            }
                            busy = false
                        }
                    } else {
                        answer = "Укажи HTTPS-адрес своего Gemini Worker и введи вопрос."
                    }
                },
                enabled = !busy,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Obsidian)
                else Icon(Icons.AutoMirrored.Filled.Send, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.aiSendBtn, fontWeight = FontWeight.Bold)
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = CardGlass),
                border = BorderStroke(1.dp, Hairline)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(answer, color = Color.White, fontSize = 14.sp, lineHeight = 20.sp)
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { copyToClipboard(context, "Instro PRO AI", answer) }) {
                            Text("Копировать", color = Cyan)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DevicesScreen(
    lang: AppLang,
    onBack: () -> Unit,
    onSave: (String) -> Unit,
    onAskGemini: (String) -> Unit
) {
    val isUz = lang == AppLang.UZ
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val elmClient = remember { Elm327Client() }

    var scanResult by remember { mutableStateOf<BluetoothScanResult?>(null) }
    var status by remember(isUz) { mutableStateOf(if (isUz) "Bluetooth hali tekşirilmagan" else "Bluetooth ещё не проверен") }
    var connectedName by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var terminalLog by remember { mutableStateOf("") }
    var customCmd by remember { mutableStateOf("ATRV") }
    var dtcCodes by remember { mutableStateOf<List<String>>(emptyList()) }
    var showClearDialog by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { elmClient.close() }
    }

    val permissions = if (Build.VERSION.SDK_INT >= 31) {
        arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
    } else {
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.all { it }) {
            val found = BluetoothTools.pairedDevices(context)
            scanResult = found
            status = when (found.state) {
                BluetoothState.UNAVAILABLE -> if (isUz) "Qurilmada Bluetooth adapteri yöq" else "На устройстве нет адаптера Bluetooth"
                BluetoothState.DISABLED -> if (isUz) "Bluetooth öçirilgan — sozlamalarda yoqing" else "Bluetooth выключен — включи его в настройках"
                BluetoothState.READY -> if (isUz) "Topilgan ulangan qurilmalar: ${found.devices.size}" else "Найдено сопряжённых устройств: ${found.devices.size}"
            }
        } else {
            status = if (isUz) "Bluetooth ruxsatlari berilmagan" else "Нет разрешений Bluetooth"
        }
    }

    fun sendPid(label: String, command: String, decoder: (String) -> String) {
        busy = true
        scope.launch {
            try {
                val raw = elmClient.send(command)
                val decoded = decoder(raw)
                val line = "$label ($command): $decoded  [raw: $raw]"
                terminalLog = if (terminalLog.isBlank()) line else "$line\n$terminalLog"
            } catch (e: Exception) {
                status = if (isUz) "Buyruq xatosi: ${e.message}" else "Ошибка команды: ${e.message}"
            } finally {
                busy = false
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        BrandTopBar("OBD-II / Bluetooth", if (isUz) "ELM327 · jonli PID · DTC izohi" else "ELM327 · живые PID · расшифровка DTC", onBack = onBack)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { launcher.launch(permissions) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.BluetoothSearching, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (isUz) "Ulangan qurilmalarni topiş" else "Найти сопряжённые устройства", fontWeight = FontWeight.Bold)
            }

            ResultCard(if (isUz) "Holat" else "Статус", status)

            scanResult?.devices.orEmpty().forEach { paired: PairedDevice ->
                Surface(
                    color = if (connectedName == paired.name) CardElevated else CardGlass,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (paired.isLikelyObd) Gold.copy(alpha = 0.45f) else Hairline),
                    modifier = Modifier.fillMaxWidth().clickable {
                        busy = true
                        status = if (isUz) "${paired.name} ga ulanilmoqda…" else "Подключение к ${paired.name}…"
                        scope.launch {
                            try {
                                val hello = elmClient.connect(context, paired.device)
                                connectedName = paired.name
                                status = if (isUz) "Ulandi: ${paired.name} ($hello)" else "Подключено: ${paired.name} ($hello)"
                            } catch (e: Exception) {
                                status = if (isUz) "Ulanib bölmadi: ${e.message}" else "Не удалось подключиться: ${e.message}"
                            } finally {
                                busy = false
                            }
                        }
                    }
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (paired.isLikelyObd) Icons.Default.DirectionsCar else Icons.Default.Bluetooth,
                            null,
                            tint = if (paired.isLikelyObd) Gold else Cyan
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(paired.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text(paired.address, color = TextMuted, fontSize = 11.sp)
                        }
                        if (paired.isLikelyObd) MiniBadge("OBD", Gold)
                    }
                }
            }

            if (connectedName != null) {
                Text(if (isUz) "CHEVROLET / GM DVIGATEL" else "ЧЕВРОЛЕТ / GM ДВИГАТЕЛЬ", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = { sendPid(if (isUz) "Oborot" else "Обороты", "010C") { ObdDecoder.parseRpm(it)?.let { r -> "$r rpm" } ?: "n/a" } }, label = { Text("RPM") })
                    AssistChip(onClick = { sendPid(if (isUz) "Tezlik" else "Скорость", "010D") { ObdDecoder.parseSpeedKmh(it)?.let { s -> if (isUz) "$s km/s" else "$s км/ч" } ?: "n/a" } }, label = { Text(if (isUz) "Tezlik" else "Скорость") })
                    AssistChip(onClick = { sendPid(if (isUz) "Harorat" else "ОЖ", "0105") { ObdDecoder.parseCoolantTempC(it)?.let { t -> "$t °C" } ?: "n/a" } }, label = { Text(if (isUz) "Suyuq. har." else "Темп. ОЖ") })
                    AssistChip(onClick = { sendPid("AKB", "ATRV") { ObdDecoder.parseBatteryVoltage(it) ?: it } }, label = { Text(if (isUz) "AKB" else "АКБ") })
                    AssistChip(onClick = { sendPid(if (isUz) "Protokol" else "Протокол", "ATDPN") { ObdDecoder.parseProtocolCode(it) } }, label = { Text(if (isUz) "Protokol" else "Протокол") })
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = { sendPid("STFT", "0106") { ObdDecoder.parseStftPercent(it)?.let { v -> "%.1f%%".format(v) } ?: "n/a" } }, label = { Text("STFT %") })
                    AssistChip(onClick = { sendPid("LTFT", "0107") { ObdDecoder.parseLtftPercent(it)?.let { v -> "%.1f%%".format(v) } ?: "n/a" } }, label = { Text("LTFT %") })
                    AssistChip(onClick = { sendPid("MAP", "010B") { ObdDecoder.parseMapKpa(it)?.let { v -> "$v kPa" } ?: "n/a" } }, label = { Text("MAP kPa") })
                    AssistChip(onClick = { sendPid(if (isUz) "Drossel" else "Дроссель", "0111") { ObdDecoder.parseThrottlePercent(it)?.let { v -> "$v%" } ?: "n/a" } }, label = { Text(if (isUz) "Drossel" else "Дроссель") })
                    AssistChip(onClick = { sendPid(if (isUz) "Yuklama" else "Нагрузка", "0104") { ObdDecoder.parseEngineLoadPercent(it)?.let { v -> "$v%" } ?: "n/a" } }, label = { Text(if (isUz) "Yuklama" else "Нагрузка") })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        enabled = !busy,
                        onClick = {
                            busy = true
                            scope.launch {
                                try {
                                    val proto = ObdDecoder.parseProtocolCode(elmClient.send("ATDPN"))
                                    val volt = ObdDecoder.parseBatteryVoltage(elmClient.send("ATRV")) ?: "н/д"
                                    val rpm = ObdDecoder.parseRpm(elmClient.send("010C"))?.let { "$it об/мин" } ?: "н/д"
                                    val ect = ObdDecoder.parseCoolantTempC(elmClient.send("0105"))?.let { "$it °C" } ?: "н/д"
                                    val stft = ObdDecoder.parseStftPercent(elmClient.send("0106"))?.let { "%.1f%%".format(it) } ?: "н/д"
                                    val ltft = ObdDecoder.parseLtftPercent(elmClient.send("0107"))?.let { "%.1f%%".format(it) } ?: "н/д"
                                    val codes = ObdDecoder.parseDtcCodes(elmClient.send("03"))
                                    dtcCodes = codes
                                    val report = "AVTOSKAN: $proto | AKB $volt | RPM $rpm | ECT $ect | STFT $stft | LTFT $ltft | DTC: ${if (codes.isEmpty()) "yöq" else codes.joinToString()}"
                                    terminalLog = if (terminalLog.isBlank()) report else "$report\n$terminalLog"
                                    status = if (isUz) "Avtoskan tugadi" else "Автоскан завершён"
                                } catch (e: Exception) {
                                    status = if (isUz) "Avtoskan xatosi: ${e.message}" else "Ошибка автоскана: ${e.message}"
                                } finally {
                                    busy = false
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text(if (isUz) "Avtoskan" else "Автоскан", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    OutlinedButton(
                        enabled = !busy,
                        onClick = {
                            sendPid("DTC (03)", "03") { raw ->
                                val codes = ObdDecoder.parseDtcCodes(raw)
                                dtcCodes = codes
                                if (codes.isEmpty()) (if (isUz) "Xatolar yöq" else "Ошибок нет") else codes.joinToString(", ")
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("DTC (03)", color = Cyan, fontSize = 12.sp) }
                    OutlinedButton(
                        enabled = !busy,
                        onClick = { showClearDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Coral.copy(alpha = 0.6f))
                    ) { Text(if (isUz) "Tozalaş (04)" else "Сброс (04)", color = Coral, fontSize = 12.sp) }
                }
                if (dtcCodes.isNotEmpty()) {
                    dtcCodes.forEach { code ->
                        Surface(
                            color = CardGlass,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Gold.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    MiniBadge(code, Gold)
                                    Spacer(Modifier.weight(1f))
                                    TextButton(onClick = {
                                        val desc = if (isUz) GmDtcCatalogUz.describe(code) else GmDtcCatalog.describe(code)
                                        val prompt = if (isUz) {
                                            "Chevrolet/GM avtomobili (Özbekiston). OBD-II $code xatosi ($desc). Keng tarqalgan sabablar va tekşiriş tartibini ayt."
                                        } else {
                                            "Автомобиль Chevrolet/GM (Узбекистан). Ошибка OBD-II $code ($desc). Подскажи частые причины и порядок проверки."
                                        }
                                        onAskGemini(prompt)
                                    }) { Text(if (isUz) "AI dan söraş" else "Спросить AI", color = Cyan, fontSize = 11.sp) }
                                }
                                Text(if (isUz) GmDtcCatalogUz.describe(code) else GmDtcCatalog.describe(code), color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = customCmd,
                        onValueChange = { customCmd = it.uppercase() },
                        label = { Text(if (isUz) "AT / PID buyruq" else "AT / PID команда") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(enabled = !busy, onClick = { sendPid("CMD", customCmd) { it } }, shape = RoundedCornerShape(12.dp)) {
                        Text("OK")
                    }
                }

                OutlinedButton(
                    onClick = {
                        elmClient.close()
                        connectedName = null
                        status = if (isUz) "Adapter uzildi" else "Адаптер отключён"
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (isUz) "ELM327 ni uziş" else "Отключить ELM327", color = Coral) }
            }

            if (showClearDialog) {
                AlertDialog(
                    onDismissRequest = { showClearDialog = false },
                    containerColor = SurfaceDark,
                    title = { Text(if (isUz) "EBU xatolarini tozalaş (04)?" else "Сбросить ошибки ЭБУ (04)?", color = Color.White) },
                    text = {
                        Text(
                            if (isUz) "Avval xato kodlarini saqlang. Öt oldiriş yoqilgan, dvigatel esa öçirilgan bölişi kerak."
                            else "Сначала сохрани коды ошибок. Зажигание должно быть включено, двигатель — заглушен.",
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            showClearDialog = false
                            dtcCodes = emptyList()
                            sendPid(if (isUz) "DTC tozalaş" else "Сброс DTC", "04") { if (isUz) "04 buyruği yuborildi" else "Команда 04 отправлена" }
                        }) { Text(if (isUz) "Tozalaş" else "Сбросить", color = Coral, fontWeight = FontWeight.Bold) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showClearDialog = false }) { Text(if (isUz) "Bekor" else "Отмена", color = Cyan) }
                    }
                )
            }
            if (terminalLog.isNotBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF060A14)),
                    border = BorderStroke(1.dp, Emerald.copy(alpha = 0.25f))
                ) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(terminalLog, color = Emerald, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { onSave(terminalLog.take(300)) }) { Text(if (isUz) "Logni saqlaş" else "Сохранить лог", color = Cyan) }
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            UzAutoHubSection(
                onSave = onSave,
                onAskGemini = onAskGemini,
                lang = lang
            )
        }
    }
}

@Composable
private fun ProfessionsScreen(
    lang: AppLang,
    onBack: () -> Unit,
    onOpenCalculator: (Int) -> Unit,
    onAskGemini: (String) -> Unit
) {
    val isUz = lang == AppLang.UZ
    val itemsList = if (isUz) ProfessionsCatalogUz.items else ProfessionsCatalog.items
    var expandedId by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize()) {
        BrandTopBar(
            if (isUz) "12 ta kasb" else "12 профессий",
            if (isUz) "Ma’lumotnoma, xavfsizlik va tez işga tuşiriş" else "Справочник, безопасность и быстрый запуск",
            onBack = onBack
        )
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(itemsList, key = { it.id }) { guide: ProfessionGuide ->
                val expanded = expandedId == guide.id
                Surface(
                    color = if (expanded) CardElevated else CardGlass,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, if (expanded) Cyan.copy(alpha = 0.4f) else Hairline),
                    modifier = Modifier.fillMaxWidth().clickable { expandedId = if (expanded) null else guide.id }
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(CyanSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Handyman, null, tint = Cyan, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(guide.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(guide.summary, color = TextMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = Gold)
                        }
                        if (expanded) {
                            Text(if (isUz) "Qoida: ${guide.keyRule}" else "Правило: ${guide.keyRule}", color = Color.White, fontSize = 13.sp)
                            Text(if (isUz) "Xavfsizlik: ${guide.safetyNote}" else "Безопасность: ${guide.safetyNote}", color = Gold, fontSize = 12.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onOpenCalculator(guide.calculatorTab) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                                    Text(if (isUz) "Kalkulyator" else "Калькулятор", fontSize = 12.sp)
                                }
                                OutlinedButton(onClick = { onAskGemini(guide.samplePrompt) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                                    Text(if (isUz) "AI dan söraş" else "Спросить AI", color = Cyan, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryScreen(
    lang: AppLang,
    history: List<HistoryEntry>,
    onBack: () -> Unit,
    onDelete: (Long) -> Unit,
    onClearAll: () -> Unit
) {
    val isUz = lang == AppLang.UZ
    val allLabel = if (isUz) "Hammasi" else "Все"
    val context = LocalContext.current
    val fmt = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember(allLabel) { mutableStateOf(allLabel) }
    val categories = remember(history, allLabel) { listOf(allLabel) + history.map { it.category }.distinct().sorted() }
    val filtered = remember(history, search, selectedCategory, allLabel) {
        history.filter { entry ->
            (selectedCategory == allLabel || entry.category == selectedCategory) &&
                (search.isBlank() || entry.text.contains(search, ignoreCase = true) || entry.category.contains(search, ignoreCase = true))
        }
    }

    Column(Modifier.fillMaxSize()) {
        BrandTopBar(
            title = if (isUz) "Hisoblar tarixi" else "История расчётов",
            subtitle = if (isUz) "Lokal saqlanadi (DataStore) · ${history.size} ta yozuv" else "Сохраняется локально (DataStore) · ${history.size} записей",
            onBack = onBack,
            actions = {
                if (history.isNotEmpty()) {
                    IconButton(onClick = {
                        val report = buildString {
                            appendLine(if (isUz) "Instro PRO — Hisoblar hisoboti" else "Instro PRO — Отчёт по расчётам")
                            appendLine()
                            history.forEach { entry ->
                                appendLine("[${entry.category}] ${fmt.format(Date(entry.timestampMs))}")
                                appendLine(entry.text)
                                appendLine()
                            }
                        }
                        shareText(context, report)
                    }) {
                        Icon(Icons.Default.Share, if (isUz) "Hisobotni ulaşiş" else "Экспорт отчёта", tint = Cyan)
                    }
                }
            }
        )
        if (history.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(if (isUz) "Hozirça saqlangan hisoblar yöq" else "Пока нет сохранённых расчётов", color = TextMuted)
            }
        } else {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(if (isUz) "Tarix böyiça izlaş…" else "Поиск по истории…", fontSize = 12.sp) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
            )
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 11.sp) }
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isUz) "Topildi: ${filtered.size}" else "Найдено: ${filtered.size}", color = TextMuted, fontSize = 11.sp)
                TextButton(onClick = onClearAll) {
                    Text(if (isUz) "Hammasini tozalaş" else "Очистить всё", color = Coral, fontSize = 12.sp)
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    Surface(
                        color = CardGlass,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Hairline)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MiniBadge(item.category.uppercase(), Gold)
                                Spacer(Modifier.weight(1f))
                                Text(fmt.format(Date(item.timestampMs)), color = TextMuted, fontSize = 10.sp)
                            }
                            Text(item.text, color = Color.White, fontSize = 13.sp)
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { copyToClipboard(context, item.category, item.text) }) {
                                    Text(if (isUz) "Nusxa oliş" else "Копировать", color = Cyan, fontSize = 12.sp)
                                }
                                TextButton(onClick = { shareText(context, "${item.category}\n${item.text}") }) {
                                    Text(if (isUz) "Ulaşiş" else "Поделиться", color = Cyan, fontSize = 12.sp)
                                }
                                TextButton(onClick = { onDelete(item.id) }) {
                                    Text(if (isUz) "Öçiriş" else "Удалить", color = Coral, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        color = CardGlass,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
            Text(value, color = accent, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun NumberField(label: String, value: String, onValue: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        label = { Text(label, fontSize = 12.sp) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true
    )
}

@Composable
private fun ResultCard(label: String, value: String) {
    Surface(
        color = CardGlass,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Hairline)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = TextMuted, modifier = Modifier.weight(1f), fontSize = 13.sp)
            Text(value, color = Cyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cb.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "Скопировано", Toast.LENGTH_SHORT).show()
}

private fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Поделиться расчётом"))
}
