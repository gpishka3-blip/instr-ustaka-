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
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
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
import com.ustaka.toolbox.bluetooth.ObdDecoder
import com.ustaka.toolbox.bluetooth.PairedDevice
import com.ustaka.toolbox.data.AppPreferencesStore
import com.ustaka.toolbox.data.AppPrefs
import com.ustaka.toolbox.data.HistoryEntry
import com.ustaka.toolbox.domain.Calculations
import com.ustaka.toolbox.domain.ProfessionGuide
import com.ustaka.toolbox.domain.ProfessionsCatalog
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

private val Navy = Color(0xFF10172B)
private val Panel = Color(0xFF1C2948)
private val PanelElevated = Color(0xFF24365D)
private val Cyan = Color(0xFF22C7E8)
private val Gold = Color(0xFFFFC65C)
private val GreenOk = Color(0xFF39D98A)
private val RedWarn = Color(0xFFFF6B6B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UpdateCheckWorker.schedule(applicationContext, enabled = true)
        setContent { UstakaApp() }
    }
}

private enum class Page { HOME, CAMERA, MEASURE, CALCULATORS, AI, DEVICES, PROFESSIONS, HISTORY }

@Composable
private fun UstakaApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs by AppPreferencesStore.observe(context).collectAsState(initial = AppPrefs())

    var page by remember { mutableStateOf(Page.HOME) }
    var calculatorInitialTab by remember { mutableIntStateOf(0) }
    var aiDraftPrompt by remember { mutableStateOf("") }

    val saveHistory: (String, String) -> Unit = { category, text ->
        scope.launch {
            AppPreferencesStore.addHistory(context, category, text)
            Toast.makeText(context, "Сохранено в историю", Toast.LENGTH_SHORT).show()
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Cyan,
            secondary = Gold,
            background = Navy,
            surface = Panel,
            onPrimary = Navy,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Navy,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    val navItems = listOf(
                        Page.HOME to ("Главная" to Icons.Default.Home),
                        Page.CAMERA to ("Камера" to Icons.Default.CameraAlt),
                        Page.MEASURE to ("Замеры" to Icons.Default.Straighten),
                        Page.AI to ("Gemini" to Icons.Default.AutoAwesome)
                    )
                    navItems.forEach { (target, meta) ->
                        NavigationBarItem(
                            selected = page == target,
                            onClick = { page = target },
                            icon = { Icon(meta.second, contentDescription = meta.first) },
                            label = { Text(meta.first, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                when (page) {
                    Page.HOME -> HomeScreen(
                        prefs = prefs,
                        onOpen = { page = it },
                        onOpenCalculatorTab = { tab ->
                            calculatorInitialTab = tab
                            page = Page.CALCULATORS
                        }
                    )
                    Page.CAMERA -> CameraScreen(
                        onAskGemini = { hint ->
                            aiDraftPrompt = hint
                            page = Page.AI
                        }
                    )
                    Page.MEASURE -> MeasureScreen(
                        prefs = prefs,
                        onSave = { saveHistory("Замеры", it) },
                        onSaveCalibration = { pitch, roll ->
                            scope.launch { AppPreferencesStore.setLevelCalibration(context, pitch, roll) }
                        }
                    )
                    Page.CALCULATORS -> CalculatorsScreen(
                        initialTab = calculatorInitialTab,
                        onBack = { page = Page.HOME },
                        onSave = { cat, text -> saveHistory(cat, text) }
                    )
                    Page.AI -> AiScreen(
                        prefs = prefs,
                        initialPrompt = aiDraftPrompt,
                        onConsumePrompt = { aiDraftPrompt = "" },
                        onSaveEndpoint = { url -> scope.launch { AppPreferencesStore.setGeminiEndpoint(context, url) } }
                    )
                    Page.DEVICES -> DevicesScreen(
                        onBack = { page = Page.HOME },
                        onSave = { saveHistory("OBD-II", it) }
                    )
                    Page.PROFESSIONS -> ProfessionsScreen(
                        onBack = { page = Page.HOME },
                        onOpenCalculator = { tab ->
                            calculatorInitialTab = tab
                            page = Page.CALCULATORS
                        },
                        onAskGemini = { prompt ->
                            aiDraftPrompt = prompt
                            page = Page.AI
                        }
                    )
                    Page.HISTORY -> HistoryScreen(
                        history = prefs.history,
                        onBack = { page = Page.HOME },
                        onDelete = { id -> scope.launch { AppPreferencesStore.deleteHistoryItem(context, id) } },
                        onClearAll = { scope.launch { AppPreferencesStore.clearHistory(context) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun Header(
    title: String,
    subtitle: String = "Личная мастерская мастера",
    onBack: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = Cyan)
            }
            Spacer(Modifier.width(4.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                "USTAKA TOOLBOX · v${BuildConfig.VERSION_NAME}",
                color = Cyan,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                fontSize = 11.sp
            )
            Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color.LightGray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun HomeScreen(
    prefs: AppPrefs,
    onOpen: (Page) -> Unit,
    onOpenCalculatorTab: (Int) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Header("Твой цифровой чемодан", "Измеряй · Распознавай · Рассчитывай · Спрашивай")

        Card(
            colors = CardDefaults.cardColors(containerColor = PanelElevated),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("AI-ПОМОЩНИК И СКАНЕР", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("Что будем делать сегодня?", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Живое распознавание объектов ML Kit, цифровой уровень, OBD-II и автообновления из GitHub.",
                    color = Color.LightGray,
                    fontSize = 13.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { onOpen(Page.CAMERA) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Камера")
                    }
                    OutlinedButton(onClick = { onOpenCalculatorTab(1) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Bolt, null, tint = Gold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Электрика", color = Gold)
                    }
                }
            }
        }

        UpdateCard(prefs = prefs)

        Text("ИНСТРУМЕНТЫ", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp)
        val tiles = listOf(
            Triple("Замеры и уровень", Icons.Default.Straighten, Page.MEASURE),
            Triple("Умная камера", Icons.Default.CameraAlt, Page.CAMERA),
            Triple("Калькуляторы (4)", Icons.Default.Calculate, Page.CALCULATORS),
            Triple("Gemini AI", Icons.Default.AutoAwesome, Page.AI),
            Triple("Bluetooth / OBD-II", Icons.Default.Bluetooth, Page.DEVICES),
            Triple("12 профессий", Icons.Default.Handyman, Page.PROFESSIONS),
            Triple("История (${prefs.history.size})", Icons.Default.History, Page.HISTORY)
        )
        tiles.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { tile ->
                    Card(
                        Modifier.weight(1f).clickable { onOpen(tile.third) },
                        colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(tile.second, null, tint = Cyan, modifier = Modifier.size(28.dp))
                            Text(tile.first, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        Text(
            "Офлайн-модули (расчёты, уровень, ML Kit, OBD-II, история) работают без интернета.",
            color = Color.LightGray,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun UpdateCard(prefs: AppPrefs) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}

    var checking by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Автопроверка GitHub Releases включена") }
    var available by remember { mutableStateOf<AppUpdate?>(null) }
    var downloadProgress by remember { mutableStateOf<Int?>(null) }
    var downloadedApk by remember { mutableStateOf<File?>(null) }
    var shaVerified by remember { mutableStateOf<Boolean?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var repoDraft by remember { mutableStateOf(prefs.githubRepository) }
    var tokenDraft by remember { mutableStateOf(prefs.githubToken) }

    val activeRepo = UpdateManager.resolveRepository(prefs.githubRepository)

    LaunchedEffect(prefs.githubRepository, prefs.githubToken) {
        repoDraft = prefs.githubRepository
        tokenDraft = prefs.githubToken
    }

    fun runCheck() {
        checking = true
        message = "Проверяем GitHub Releases…"
        scope.launch {
            try {
                val update = UpdateManager.check(prefs.githubRepository, prefs.githubToken)
                AppPreferencesStore.setLastUpdateCheckMs(context, System.currentTimeMillis())
                available = update
                downloadedApk = null
                shaVerified = null
                message = if (update == null) {
                    "Установлена актуальная версия (${BuildConfig.VERSION_NAME})."
                } else {
                    "Найдена новая версия ${update.version}"
                }
            } catch (e: Exception) {
                message = e.message ?: "Не удалось проверить обновления."
            } finally {
                checking = false
            }
        }
    }

    LaunchedEffect(activeRepo) {
        if (prefs.autoUpdateEnabled && UpdateManager.isRepositoryConfigured(activeRepo)) {
            runCheck()
        } else if (!UpdateManager.isRepositoryConfigured(activeRepo)) {
            message = "Укажи GitHub-репозиторий (user/USTAKA-TOOLBOX) для автообновлений."
        }
    }

    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SystemUpdate, null, tint = Cyan)
                Spacer(Modifier.width(8.dp))
                Text("Обновления с GitHub", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = { showSettings = !showSettings }) {
                    Icon(Icons.Default.Settings, contentDescription = "Настройки GitHub", tint = Gold)
                }
            }

            Text(message, color = Color.LightGray, fontSize = 12.sp)
            if (UpdateManager.isRepositoryConfigured(activeRepo)) {
                Text("Репозиторий: $activeRepo", color = Cyan, fontSize = 11.sp)
            }

            if (showSettings) {
                OutlinedTextField(
                    value = repoDraft,
                    onValueChange = { repoDraft = it },
                    label = { Text("GitHub repo (owner/name)") },
                    placeholder = { Text("username/USTAKA-TOOLBOX") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tokenDraft,
                    onValueChange = { tokenDraft = it },
                    label = { Text("Токен для приватного репо (опционально)") },
                    placeholder = { Text("github_pat_... (Contents: Read-only)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Оставь пустым для публичного репо. Для приватного создай Fine-Grained token только на этот репозиторий с правом Contents: Read-only.",
                    color = Color.LightGray,
                    fontSize = 11.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Фоновая автопроверка (12 ч)", color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    Switch(
                        checked = prefs.autoUpdateEnabled,
                        onCheckedChange = { enabled ->
                            scope.launch {
                                AppPreferencesStore.setAutoUpdateEnabled(context, enabled)
                                UpdateCheckWorker.schedule(context, enabled)
                            }
                            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    )
                }
                Button(
                    onClick = {
                        scope.launch {
                            AppPreferencesStore.setGithubRepository(context, repoDraft)
                            AppPreferencesStore.setGithubToken(context, tokenDraft)
                            showSettings = false
                            runCheck()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Сохранить репозиторий и проверить") }
            }

            Button(
                enabled = !checking && downloadProgress == null,
                onClick = { runCheck() },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (checking) "Проверка…" else "Проверить обновления") }

            downloadProgress?.let { pct ->
                LinearProgressIndicator(
                    progress = { pct / 100f },
                    modifier = Modifier.fillMaxWidth(),
                    color = Cyan
                )
                Text("Скачивание APK: $pct%", color = Cyan, fontSize = 12.sp)
            }

            available?.let { update ->
                if (update.notes.isNotBlank()) {
                    Text(update.notes.take(400), color = Color.LightGray, fontSize = 12.sp)
                }
                val apkFile = downloadedApk
                if (apkFile == null) {
                    Button(
                        enabled = downloadProgress == null,
                        onClick = {
                            scope.launch {
                                UpdateManager.downloadApk(context, update, prefs.githubToken).collect { state ->
                                    when (state) {
                                        is DownloadState.Progress -> downloadProgress = state.percent
                                        is DownloadState.Completed -> {
                                            downloadProgress = null
                                            downloadedApk = state.file
                                            shaVerified = state.shaVerified
                                            message = when (state.shaVerified) {
                                                true -> "APK скачан и проверен по SHA-256."
                                                else -> "APK скачан. Готов к установке."
                                            }
                                            UpdateManager.installApk(context, state.file)
                                        }
                                        is DownloadState.Error -> {
                                            downloadProgress = null
                                            message = state.message
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Скачать и установить ${update.version}") }
                } else {
                    Button(
                        onClick = {
                            val launched = UpdateManager.installApk(context, apkFile)
                            if (!launched) {
                                message = "Разреши установку из этого приложения в настройках Android, затем нажми снова."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val badge = if (shaVerified == true) " (SHA-256 OK)" else ""
                        Text("Установить ${update.version}$badge")
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraScreen(onAskGemini: (String) -> Unit) {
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
    var detectionFrame by remember { mutableStateOf(DetectionFrame(emptyList(), 0, 0)) }
    var cameraRef by remember { mutableStateOf<Camera?>(null) }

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
        Header("Умная камера AI", "CameraX + ML Kit распознавание объектов в реальном времени")
        if (!granted) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.CameraAlt, null, tint = Cyan, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(12.dp))
                Text("Разреши доступ к камере для анализа и прицела", color = Color.White)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) { Text("Разрешить камеру") }
            }
        } else {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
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

                // Bounding box & crosshair overlay
                Canvas(Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    drawLine(Cyan.copy(alpha = 0.7f), Offset(cx - 24f, cy), Offset(cx + 24f, cy), strokeWidth = 2f)
                    drawLine(Cyan.copy(alpha = 0.7f), Offset(cx, cy - 24f), Offset(cx, cy + 24f), strokeWidth = 2f)
                    drawCircle(Cyan.copy(alpha = 0.5f), radius = 14f, center = Offset(cx, cy), style = Stroke(width = 2f))

                    if (detectEnabled && detectionFrame.imageWidth > 0 && detectionFrame.imageHeight > 0) {
                        val sx = size.width / detectionFrame.imageWidth.toFloat()
                        val sy = size.height / detectionFrame.imageHeight.toFloat()
                        detectionFrame.items.forEach { item ->
                            drawRect(
                                color = Gold,
                                topLeft = Offset(item.left * sx, item.top * sy),
                                size = Size((item.right - item.left) * sx, (item.bottom - item.top) * sy),
                                style = Stroke(width = 3f)
                            )
                        }
                    }
                }

                // Controls overlay
                Row(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Navy.copy(alpha = 0.78f))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = detectEnabled,
                        onClick = { detectEnabled = !detectEnabled },
                        label = { Text(if (detectEnabled) "ML ВКЛ" else "ML ПАУЗА") }
                    )
                    FilterChip(
                        selected = torchOn,
                        onClick = { torchOn = !torchOn },
                        label = { Text("Фонарь") }
                    )
                    FilterChip(
                        selected = zoom2x,
                        onClick = { zoom2x = !zoom2x },
                        label = { Text(if (zoom2x) "2×" else "1×") }
                    )
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = {
                        val summary = if (detectionFrame.items.isEmpty()) {
                            "Опиши порядок проверки объекта на строительном участке."
                        } else {
                            val labels = detectionFrame.items.joinToString { "${it.label} (${(it.confidence * 100).toInt()}%)" }
                            "Камера обнаружила: $labels. Подскажи, на что обратить внимание при работе."
                        }
                        onAskGemini(summary)
                    }) {
                        Text("Спросить AI", color = Cyan)
                    }
                }
            }

            val statusText = if (!detectEnabled) {
                "Анализ поставлен на паузу."
            } else if (detectionFrame.items.isEmpty()) {
                "Объекты не найдены — наведи камеру на хорошо освещённый предмет."
            } else {
                "Найдено: " + detectionFrame.items.joinToString(" · ") {
                    "${it.label} ${(it.confidence * 100).toInt()}%"
                }
            }
            Text(statusText, color = Color.LightGray, fontSize = 12.sp, modifier = Modifier.padding(14.dp))
        }
    }
}

@Composable
private fun MeasureScreen(
    prefs: AppPrefs,
    onSave: (String) -> Unit,
    onSaveCalibration: (Double, Double) -> Unit
) {
    var mode by remember { mutableIntStateOf(0) }
    val modes = listOf("Помещение", "Уровень", "ARCore")

    Column(Modifier.fillMaxSize()) {
        Header("Замеры и уровень", "Геометрия комнат · цифровой уровень · диагностика ARCore")
        TabRow(selectedTabIndex = mode, containerColor = Panel, contentColor = Cyan) {
            modes.forEachIndexed { idx, label ->
                Tab(selected = mode == idx, onClick = { mode = idx }, text = { Text(label) })
            }
        }
        when (mode) {
            0 -> RoomMeasureTab(onSave)
            1 -> DigitalLevelTab(prefs, onSaveCalibration)
            2 -> ArCoreStatusTab()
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
        NumberField("Длина помещения (м)", length) { length = it }
        NumberField("Ширина помещения (м)", width) { width = it }
        NumberField("Высота потолка (м)", height) { height = it }
        NumberField("Площадь окон и дверей (м²)", openings) { openings = it }

        ResultCard("Площадь пола / потолка", "%.2f м²".format(area))
        ResultCard("Периметр (плинтус)", "%.2f м".format(perimeter))
        ResultCard("Стены (без вычета проёмов)", "%.2f м²".format(wallGross))
        ResultCard("Стены чистовые (с вычетом)", "%.2f м²".format(wallNet))
        ResultCard("Объём помещения", "%.2f м³".format(volume))
        ResultCard("Диагональ (проверка 90°)", "%.3f м".format(diagonal))

        Button(
            onClick = {
                onSave("Помещение ${"%.2f".format(l)}×${"%.2f".format(w)}×${"%.2f".format(h)} м | пол ${"%.2f".format(area)} м² | стены чист. ${"%.2f".format(wallNet)} м² | диаг. ${"%.3f".format(diagonal)} м")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Save, null)
            Spacer(Modifier.width(8.dp))
            Text("Сохранить расчёт")
        }
    }
}

@Composable
private fun DigitalLevelTab(
    prefs: AppPrefs,
    onSaveCalibration: (Double, Double) -> Unit
) {
    val context = LocalContext.current
    val sensor = remember { DigitalLevelSensor(context) }
    var reading by remember { mutableStateOf(LevelReading()) }
    var frozen by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        sensor.start { r -> if (!frozen) reading = r }
        onDispose { sensor.stop() }
    }

    val pitch = reading.pitchDeg - prefs.levelOffsetPitchDeg
    val roll = reading.rollDeg - prefs.levelOffsetRollDeg
    val isLevel = abs(pitch) < 0.5 && abs(roll) < 0.5

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!reading.hasSensor) {
            ResultCard("Акселерометр", "Датчик недоступен на устройстве")
            return@Column
        }

        Box(
            modifier = Modifier
                .size(210.dp)
                .background(Panel, CircleShape)
                .border(3.dp, if (isLevel) GreenOk else Cyan, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val r = size.minDimension / 2f
                val maxTilt = 15.0
                val dx = ((roll.coerceIn(-maxTilt, maxTilt) / maxTilt) * (r * 0.68)).toFloat()
                val dy = ((pitch.coerceIn(-maxTilt, maxTilt) / maxTilt) * (r * 0.68)).toFloat()
                drawCircle(Color.White.copy(alpha = 0.2f), radius = 26f, style = Stroke(2f))
                drawCircle(if (isLevel) GreenOk else Gold, radius = 20f, center = Offset(center.x + dx, center.y + dy))
            }
        }

        ResultCard("Статус уровня", if (isLevel) "РОВНО (в допуске 0.5°)" else "Есть наклон")
        ResultCard("Тангаж (Pitch / Y)", "%.1f°".format(pitch))
        ResultCard("Крен (Roll / X)", "%.1f°".format(roll))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { frozen = !frozen },
                modifier = Modifier.weight(1f)
            ) { Text(if (frozen) "Продолжить" else "Зафиксировать") }
            OutlinedButton(
                onClick = {
                    onSaveCalibration(reading.pitchDeg, reading.rollDeg)
                    Toast.makeText(context, "Ноль откалиброван", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.weight(1f)
            ) { Text("Задать 0°", color = Cyan) }
        }
        TextButton(onClick = { onSaveCalibration(0.0, 0.0) }) {
            Text("Сбросить калибровку", color = Color.LightGray)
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
            modifier = Modifier.fillMaxWidth()
        ) { Text("Проверить повторно") }
        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
            Text(
                "Политика точности: для устройств без сертификации ARCore или Depth API всегда доступны точный ручной расчёт, цифровой уровень и Bluetooth-дальномеры.",
                color = Color.LightGray,
                fontSize = 12.sp,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Composable
private fun CalculatorsScreen(
    initialTab: Int,
    onBack: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var tab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    val tabs = listOf("Плитка/краска", "Электрика", "Крыша", "Угол 90°")

    Column(Modifier.fillMaxSize()) {
        Header("Инженерные калькуляторы", "Работают офлайн · поддерживают запятую и точку", onBack = onBack)
        ScrollableTabRow(selectedTabIndex = tab, containerColor = Panel, contentColor = Cyan, edgePadding = 8.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(selected = tab == idx, onClick = { tab = idx }, text = { Text(label) })
            }
        }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (tab) {
                0 -> SurfaceAndTileCalc(onSave)
                1 -> ElectricalCalc(onSave)
                2 -> RoofCalc(onSave)
                3 -> SquareAngleCalc(onSave)
            }
        }
    }
}

@Composable
private fun SurfaceAndTileCalc(onSave: (String, String) -> Unit) {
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

    NumberField("Площадь поверхности (м²)", areaText) { areaText = it }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) { NumberField("Шир. плитки (см)", tileW) { tileW = it } }
        Box(Modifier.weight(1f)) { NumberField("Дл. плитки (см)", tileL) { tileL = it } }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) { NumberField("Запас (%)", waste) { waste = it } }
        Box(Modifier.weight(1f)) { NumberField("Расход (м²/л)", coverage) { coverage = it } }
    }
    NumberField("Количество слоёв краски", coats) { coats = it }

    ResultCard("Площадь с запасом", "%.2f м²".format(totalArea))
    ResultCard("Плитка (с запасом)", tiles?.let { "$it шт" } ?: "—")
    ResultCard("Краска (ориентир)", paint?.let { "%.2f л".format(it) } ?: "—")

    Button(
        onClick = { onSave("Материалы", "Площадь ${"%.2f".format(totalArea)} м² | плитка ${tiles ?: 0} шт | краска ${paint?.let { "%.2f".format(it) } ?: "0"} л") },
        modifier = Modifier.fillMaxWidth()
    ) { Text("Сохранить расчёт") }
}

@Composable
private fun ElectricalCalc(onSave: (String, String) -> Unit) {
    var powerW by remember { mutableStateOf("3500") }
    var voltageV by remember { mutableStateOf("230") }
    var cosPhi by remember { mutableStateOf("0,95") }
    var lengthM by remember { mutableStateOf("25") }

    val p = Calculations.parseDecimal(powerW) ?: 0.0
    val v = Calculations.parseDecimal(voltageV) ?: 230.0
    val pf = Calculations.parseDecimal(cosPhi) ?: 1.0
    val len = Calculations.parseDecimal(lengthM) ?: 0.0

    val current = Calculations.cableCurrent(p, v, pf) ?: 0.0
    val section = Calculations.recommendedCopperSectionMm2(current)
    val res = Calculations.copperResistanceOhmPerKm(section) ?: 0.0
    val vDrop = Calculations.voltageDropSinglePhase(current, len, res)
    val vDropPct = if (v > 0) (vDrop / v) * 100.0 else 0.0

    NumberField("Мощность нагрузки (Вт)", powerW) { powerW = it }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) { NumberField("Напряжение (В)", voltageV) { voltageV = it } }
        Box(Modifier.weight(1f)) { NumberField("cos φ", cosPhi) { cosPhi = it } }
    }
    NumberField("Длина линии (м)", lengthM) { lengthM = it }

    ResultCard("Расчётный ток", "%.2f А".format(current))
    ResultCard("Рекоменд. сечение (медь)", "$section мм²")
    ResultCard("Падение напряжения", "%.2f В (%.2f%%)".format(vDrop, vDropPct))

    Text(
        "Справочный расчёт для однофазной медной линии. Проверяй способ прокладки и номинал автомата по ПУЭ.",
        color = Gold,
        fontSize = 11.sp
    )
    Button(
        onClick = { onSave("Электрика", "${"%.0f".format(p)} Вт / ${"%.0f".format(v)} В | ток ${"%.2f".format(current)} А | медь $section мм² | ΔU ${"%.2f".format(vDropPct)}%") },
        modifier = Modifier.fillMaxWidth()
    ) { Text("Сохранить расчёт") }
}

@Composable
private fun RoofCalc(onSave: (String, String) -> Unit) {
    var rise by remember { mutableStateOf("2,1") }
    var run by remember { mutableStateOf("4,0") }
    var overhang by remember { mutableStateOf("0,5") }

    val r = Calculations.parseDecimal(rise) ?: 0.0
    val h = Calculations.parseDecimal(run) ?: 0.0
    val ov = Calculations.parseDecimal(overhang) ?: 0.0

    val slopeDeg = Calculations.roofSlopeDegrees(r, h)
    val rafter = Calculations.rafterLength(r, h, ov)

    NumberField("Подъём конька (м)", rise) { rise = it }
    NumberField("Горизонтальный пролёт (м)", run) { run = it }
    NumberField("Свес карниза (м)", overhang) { overhang = it }

    ResultCard("Угол наклона крыши", slopeDeg?.let { "%.1f°".format(it) } ?: "—")
    ResultCard("Длина стропила (со свесом)", "%.2f м".format(rafter))

    Button(
        onClick = { onSave("Крыша", "Подъём ${"%.2f".format(r)} м, пролёт ${"%.2f".format(h)} м | угол ${slopeDeg?.let { "%.1f".format(it) } ?: "0"}° | стропило ${"%.2f".format(rafter)} м") },
        modifier = Modifier.fillMaxWidth()
    ) { Text("Сохранить расчёт") }
}

@Composable
private fun SquareAngleCalc(onSave: (String, String) -> Unit) {
    var lenText by remember { mutableStateOf("3,0") }
    var widText by remember { mutableStateOf("4,0") }
    var measuredText by remember { mutableStateOf("5,00") }

    val l = Calculations.parseDecimal(lenText) ?: 0.0
    val w = Calculations.parseDecimal(widText) ?: 0.0
    val expected = Calculations.diagonal(l, w)
    val measured = Calculations.parseDecimal(measuredText) ?: expected
    val diffMm = Calculations.diagonalDeviationMm(expected, measured)

    NumberField("Сторона A (м)", lenText) { lenText = it }
    NumberField("Сторона B (м)", widText) { widText = it }
    NumberField("Фактическая диагональ (м)", measuredText) { measuredText = it }

    ResultCard("Эталонная диагональ (90°)", "%.3f м".format(expected))
    ResultCard("Отклонение", "%.1f мм".format(diffMm))

    Button(
        onClick = { onSave("Угол 90°", "A=${"%.2f".format(l)} м, B=${"%.2f".format(w)} м | эталон ${"%.3f".format(expected)} м | откл. ${"%.1f".format(diffMm)} мм") },
        modifier = Modifier.fillMaxWidth()
    ) { Text("Сохранить расчёт") }
}

@Composable
private fun AiScreen(
    prefs: AppPrefs,
    initialPrompt: String,
    onConsumePrompt: () -> Unit,
    onSaveEndpoint: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var endpoint by remember(prefs.geminiEndpoint) { mutableStateOf(prefs.geminiEndpoint) }
    var prompt by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("Gemini подключается через твой защищённый HTTPS-сервер (см. backend/cloudflare-worker/worker.js). Ключ в APK не хранится.") }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(initialPrompt) {
        if (initialPrompt.isNotBlank()) {
            prompt = initialPrompt
            onConsumePrompt()
        }
    }

    val quickPrompts = listOf(
        "Какой автомат нужен на 3.5 кВт?",
        "Уклон канализации 110 мм",
        "Расшифруй OBD P0171"
    )

    Column(Modifier.fillMaxSize()) {
        Header("Gemini AI", "Облачный помощник · URL сохраняется автоматически")
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = endpoint,
                onValueChange = { endpoint = it },
                label = { Text("Адрес HTTPS-прокси Gemini") },
                placeholder = { Text("https://ustaka-proxy.workers.dev") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            TextButton(onClick = {
                onSaveEndpoint(endpoint)
                Toast.makeText(context, "Адрес сохранён", Toast.LENGTH_SHORT).show()
            }) { Text("Сохранить адрес", color = Cyan) }

            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                quickPrompts.forEach { qp ->
                    AssistChip(onClick = { prompt = qp }, label = { Text(qp, fontSize = 11.sp) })
                }
            }

            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                label = { Text("Вопрос мастера") },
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
                                GeminiGateway.ask(endpoint, prompt)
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
                modifier = Modifier.fillMaxWidth()
            ) {
                if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Navy)
                else Icon(Icons.Default.Send, null)
                Spacer(Modifier.width(8.dp))
                Text("Отправить запрос")
            }

            Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(answer, color = Color.White, fontSize = 14.sp)
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { copyToClipboard(context, "USTAKA Gemini", answer) }) {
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
    onBack: () -> Unit,
    onSave: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val elmClient = remember { Elm327Client() }

    var scanResult by remember { mutableStateOf<BluetoothScanResult?>(null) }
    var status by remember { mutableStateOf("Bluetooth ещё не проверен") }
    var connectedName by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var terminalLog by remember { mutableStateOf("") }
    var customCmd by remember { mutableStateOf("ATRV") }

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
                BluetoothState.UNAVAILABLE -> "На устройстве нет адаптера Bluetooth"
                BluetoothState.DISABLED -> "Bluetooth выключен — включи его в настройках"
                BluetoothState.READY -> "Найдено сопряжённых устройств: ${found.devices.size}"
            }
        } else {
            status = "Нет разрешений Bluetooth"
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
                status = "Ошибка команды: ${e.message}"
            } finally {
                busy = false
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Header("Bluetooth / ELM327 OBD-II", "Выбор адаптера · живые PID · расшифровка ошибок DTC", onBack = onBack)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(onClick = { launcher.launch(permissions) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.BluetoothSearching, null)
                Spacer(Modifier.width(8.dp))
                Text("Найти сопряжённые устройства")
            }

            ResultCard("Статус", status)

            scanResult?.devices.orEmpty().forEach { paired: PairedDevice ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (connectedName == paired.name) PanelElevated else Panel),
                    modifier = Modifier.fillMaxWidth().clickable {
                        busy = true
                        status = "Подключение к ${paired.name}…"
                        scope.launch {
                            try {
                                val hello = elmClient.connect(context, paired.device)
                                connectedName = paired.name
                                status = "Подключено: ${paired.name} ($hello)"
                            } catch (e: Exception) {
                                status = "Не удалось подключиться: ${e.message}"
                            } finally {
                                busy = false
                            }
                        }
                    }
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (paired.isLikelyObd) Icons.Default.DirectionsCar else Icons.Default.Bluetooth, null, tint = if (paired.isLikelyObd) Gold else Cyan)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(paired.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text(paired.address, color = Color.LightGray, fontSize = 11.sp)
                        }
                        if (paired.isLikelyObd) Text("OBD", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (connectedName != null) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = { sendPid("Обороты", "010C") { ObdDecoder.parseRpm(it)?.let { r -> "$r об/мин" } ?: "н/д" } }, label = { Text("RPM") })
                    AssistChip(onClick = { sendPid("Скорость", "010D") { ObdDecoder.parseSpeedKmh(it)?.let { s -> "$s км/ч" } ?: "н/д" } }, label = { Text("Скорость") })
                    AssistChip(onClick = { sendPid("ОЖ", "0105") { ObdDecoder.parseCoolantTempC(it)?.let { t -> "$t °C" } ?: "н/д" } }, label = { Text("Темп. ОЖ") })
                    AssistChip(onClick = { sendPid("АКБ", "ATRV") { ObdDecoder.parseBatteryVoltage(it) ?: it } }, label = { Text("АКБ") })
                    AssistChip(onClick = {
                        sendPid("Ошибки DTC", "03") { raw ->
                            val codes = ObdDecoder.parseDtcCodes(raw)
                            if (codes.isEmpty()) "Ошибок нет" else codes.joinToString(", ")
                        }
                    }, label = { Text("DTC (03)") })
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = customCmd,
                        onValueChange = { customCmd = it.uppercase() },
                        label = { Text("AT / PID команда") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(enabled = !busy, onClick = { sendPid("CMD", customCmd) { it } }) {
                        Text("OK")
                    }
                }

                OutlinedButton(
                    onClick = {
                        elmClient.close()
                        connectedName = null
                        status = "Адаптер отключён"
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Отключить ELM327", color = RedWarn) }
            }

            if (terminalLog.isNotBlank()) {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0F1E))) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(terminalLog, color = GreenOk, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { onSave(terminalLog.take(300)) }) { Text("Сохранить лог", color = Cyan) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfessionsScreen(
    onBack: () -> Unit,
    onOpenCalculator: (Int) -> Unit,
    onAskGemini: (String) -> Unit
) {
    var expandedId by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize()) {
        Header("12 профессий", "Нажми на специальность для справочника и быстрого запуска", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ProfessionsCatalog.items, key = { it.id }) { guide: ProfessionGuide ->
                val expanded = expandedId == guide.id
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (expanded) PanelElevated else Panel),
                    modifier = Modifier.fillMaxWidth().clickable { expandedId = if (expanded) null else guide.id }
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Handyman, null, tint = Cyan)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(guide.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text(guide.summary, color = Color.LightGray, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = Gold)
                        }
                        if (expanded) {
                            Text("Правило: ${guide.keyRule}", color = Color.White, fontSize = 13.sp)
                            Text("Безопасность: ${guide.safetyNote}", color = Gold, fontSize = 12.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onOpenCalculator(guide.calculatorTab) }, modifier = Modifier.weight(1f)) {
                                    Text("Калькулятор", fontSize = 12.sp)
                                }
                                OutlinedButton(onClick = { onAskGemini(guide.samplePrompt) }, modifier = Modifier.weight(1f)) {
                                    Text("Спросить AI", color = Cyan, fontSize = 12.sp)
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
    history: List<HistoryEntry>,
    onBack: () -> Unit,
    onDelete: (Long) -> Unit,
    onClearAll: () -> Unit
) {
    val context = LocalContext.current
    val fmt = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }

    Column(Modifier.fillMaxSize()) {
        Header("История расчётов", "Сохраняется на устройстве (DataStore)", onBack = onBack)
        if (history.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Пока нет сохранённых расчётов", color = Color.LightGray)
            }
        } else {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onClearAll) {
                    Text("Очистить всё", color = RedWarn)
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(history, key = { it.id }) { item ->
                    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(item.category, color = Gold, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                Text(fmt.format(Date(item.timestampMs)), color = Color.LightGray, fontSize = 10.sp)
                            }
                            Text(item.text, color = Color.White, fontSize = 13.sp)
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { copyToClipboard(context, item.category, item.text) }) {
                                    Text("Копировать", color = Cyan, fontSize = 12.sp)
                                }
                                TextButton(onClick = { shareText(context, "${item.category}\n${item.text}") }) {
                                    Text("Поделиться", color = Cyan, fontSize = 12.sp)
                                }
                                TextButton(onClick = { onDelete(item.id) }) {
                                    Text("Удалить", color = RedWarn, fontSize = 12.sp)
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
private fun NumberField(label: String, value: String, onValue: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true
    )
}

@Composable
private fun ResultCard(label: String, value: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = Color.LightGray, modifier = Modifier.weight(1f), fontSize = 13.sp)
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
