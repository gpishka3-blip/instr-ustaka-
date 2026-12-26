package com.ustaka.toolbox

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.ustaka.toolbox.ai.GeminiGateway
import com.ustaka.toolbox.bluetooth.BluetoothTools
import com.ustaka.toolbox.domain.Calculations
import com.ustaka.toolbox.update.AppUpdate
import com.ustaka.toolbox.update.UpdateManager
import kotlinx.coroutines.launch

private val Navy = Color(0xFF10172B)
private val Panel = Color(0xFF1C2948)
private val Cyan = Color(0xFF22C7E8)
private val Gold = Color(0xFFFFC65C)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { UstakaApp() }
    }
}

private enum class Page { HOME, CAMERA, MEASURE, CALCULATORS, AI, DEVICES, PROFESSIONS, HISTORY }

@Composable
private fun UstakaApp() {
    var page by remember { mutableStateOf(Page.HOME) }
    var history by remember { mutableStateOf(listOf<String>()) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Cyan, secondary = Gold, background = Navy, surface = Panel)) {
        Scaffold(containerColor = Navy, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf(Page.HOME to ("Главная" to Icons.Default.Home), Page.CAMERA to ("Камера" to Icons.Default.CameraAlt), Page.MEASURE to ("Замеры" to Icons.Default.Straighten), Page.AI to ("Gemini" to Icons.Default.AutoAwesome)).forEach { (p, pair) ->
                    NavigationBarItem(selected = page == p, onClick = { page = p }, icon = { Icon(pair.second, null) }, label = { Text(pair.first, fontSize = 10.sp) })
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                when (page) {
                    Page.HOME -> HomeScreen(onOpen = { page = it })
                    Page.CAMERA -> CameraScreen()
                    Page.MEASURE -> MeasureScreen(onSave = { history = listOf(it) + history })
                    Page.CALCULATORS -> CalculatorsScreen(onSave = { history = listOf(it) + history })
                    Page.AI -> AiScreen()
                    Page.DEVICES -> DevicesScreen()
                    Page.PROFESSIONS -> ProfessionsScreen()
                    Page.HISTORY -> HistoryScreen(history)
                }
            }
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String = "Личная мастерская мастера") {
    Column(Modifier.fillMaxWidth().background(Panel).padding(18.dp)) {
        Text("USTAKA TOOLBOX", color = Cyan, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, fontSize = 12.sp)
        Text(title, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Color.LightGray, fontSize = 12.sp)
    }
}

@Composable
private fun HomeScreen(onOpen: (Page) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Header("Твой цифровой чемодан", "Измеряй · Распознавай · Рассчитывай · Спрашивай")
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF24365D)), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("AI-ПОМОЩНИК", color = Cyan, fontWeight = FontWeight.Bold)
                Text("Что будем делать сегодня?", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Сфотографируй объект или опиши задачу Gemini.", color = Color.LightGray)
                Button(onClick = { onOpen(Page.CAMERA) }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.CameraAlt, null); Spacer(Modifier.width(8.dp)); Text("Открыть AI-камеру") }
            }
        }
        UpdateCard()
        Text("ИНСТРУМЕНТЫ", color = Color.White, fontWeight = FontWeight.Bold)
        val tiles = listOf(
            Triple("AR / рулетка", Icons.Default.Straighten, Page.MEASURE), Triple("Камера", Icons.Default.CameraAlt, Page.CAMERA),
            Triple("Калькуляторы", Icons.Default.Calculate, Page.CALCULATORS), Triple("Gemini AI", Icons.Default.AutoAwesome, Page.AI),
            Triple("Bluetooth / OBD-II", Icons.Default.Bluetooth, Page.DEVICES), Triple("Профессии", Icons.Default.Handyman, Page.PROFESSIONS),
            Triple("История", Icons.Default.History, Page.HISTORY)
        )
        tiles.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { tile ->
                    Card(Modifier.weight(1f).clickable { onOpen(tile.third) }, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(tile.second, null, tint = Cyan, modifier = Modifier.size(28.dp))
                            Text(tile.first, color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Text("Режимы: локальные инструменты работают без интернета; Gemini требует подключения.", color = Color.LightGray, fontSize = 12.sp)
    }
}

@Composable
private fun UpdateCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Проверяй новые версии USTAKA TOOLBOX") }
    var available by remember { mutableStateOf<AppUpdate?>(null) }

    LaunchedEffect(Unit) {
        checking = true
        try {
            val update = UpdateManager.check()
            available = update
            message = if (update == null) "Установлена актуальная версия." else "Доступна версия ${update.version}"
        } catch (e: Exception) {
            message = e.message ?: "Не удалось проверить обновления."
        } finally {
            checking = false
        }
    }

    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SystemUpdate, null, tint = Cyan)
                Spacer(Modifier.width(8.dp))
                Text("Обновление приложения", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Text(message, color = Color.LightGray, fontSize = 12.sp)
            Button(
                enabled = !checking,
                onClick = {
                    checking = true
                    message = "Проверяем GitHub Releases…"
                    scope.launch {
                        try {
                            val update = UpdateManager.check()
                            available = update
                            message = if (update == null) "Установлена актуальная версия." else "Доступна версия ${update.version}"
                        } catch (e: Exception) {
                            message = e.message ?: "Не удалось проверить обновления."
                        } finally {
                            checking = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (checking) "Проверка…" else "Проверить обновления") }
            available?.let { update ->
                if (update.notes.isNotBlank()) Text(update.notes.take(500), color = Color.LightGray, fontSize = 12.sp)
                Button(onClick = { UpdateManager.openDownload(context, update) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Скачать ${update.version}")
                }
                Text("После скачивания открой APK и подтверди установку Android.", color = Color.LightGray, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun CameraScreen() {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    Column(Modifier.fillMaxSize()) {
        Header("Умная камера", "Камера-просмотр готов; анализ изображения подключается следующим шагом")
        if (!granted) {
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.CameraAlt, null, tint = Cyan, modifier = Modifier.size(56.dp))
                Text("Разреши доступ к камере", color = Color.White)
                Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) { Text("Разрешить камеру") }
            }
        } else {
            CameraPreview(Modifier.weight(1f).fillMaxWidth())
            Text("Подсказка: наведи камеру на хорошо освещённый объект. Не используй визуальную оценку как точный измерительный прибор.", color = Color.LightGray, modifier = Modifier.padding(16.dp), fontSize = 12.sp)
        }
    }
}

@Composable
private fun CameraPreview(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    AndroidView(modifier = modifier, factory = { ctx ->
        val previewView = PreviewView(ctx)
        val future = ProcessCameraProvider.getInstance(ctx)
        future.addListener({
            val provider = future.get()
            val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
            try { provider.unbindAll(); provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview) } catch (_: Exception) { }
        }, ContextCompat.getMainExecutor(ctx))
        previewView
    })
}

@Composable
private fun MeasureScreen(onSave: (String) -> Unit) {
    var length by remember { mutableStateOf("4") }
    var width by remember { mutableStateOf("5") }
    var height by remember { mutableStateOf("2.8") }
    val l = length.toDoubleOrNull() ?: 0.0
    val w = width.toDoubleOrNull() ?: 0.0
    val h = height.toDoubleOrNull() ?: 0.0
    val area = Calculations.area(l, w)
    val wallArea = Calculations.wallArea(l, w, h)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header("Измерения и помещения", "Ручной расчёт сейчас · ARCore подключается после проверки устройства")
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NumberField("Длина помещения (м)", length) { length = it }
            NumberField("Ширина помещения (м)", width) { width = it }
            NumberField("Высота (м)", height) { height = it }
            ResultCard("Площадь пола", "%.2f м²".format(area))
            ResultCard("Площадь стен без вычета проёмов", "%.2f м²".format(wallArea))
            ResultCard("Объём помещения", "%.2f м³".format(Calculations.volume(l, w, h)))
            Button(onClick = { onSave("Помещение: ${l}×${w}×${h} м; пол ${"%.2f".format(area)} м²; стены ${"%.2f".format(wallArea)} м²") }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Save, null); Spacer(Modifier.width(8.dp)); Text("Сохранить расчёт") }
            Text("Для точного AR-замера нужны поддержка ARCore, калибровка и контрольная рулетка. Этот экран пока выполняет геометрические расчёты по введённым размерам.", color = Color.LightGray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun CalculatorsScreen(onSave: (String) -> Unit) {
    var a by remember { mutableStateOf("20") }; var b by remember { mutableStateOf("10") }; var waste by remember { mutableStateOf("10") }
    val area = (a.toDoubleOrNull() ?: 0.0) * (b.toDoubleOrNull() ?: 0.0)
    val total = Calculations.withWaste(area, waste.toDoubleOrNull() ?: 0.0)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header("Универсальные калькуляторы", "Площадь, объём и запас материалов")
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Площадь поверхности", color = Color.White, fontWeight = FontWeight.Bold)
            NumberField("Длина (м)", a) { a = it }; NumberField("Ширина (м)", b) { b = it }; NumberField("Запас (%)", waste) { waste = it }
            ResultCard("Чистая площадь", "%.2f м²".format(area)); ResultCard("С запасом", "%.2f м²".format(total))
            Button(onClick = { onSave("Площадь ${"%.2f".format(area)} м²; с запасом ${"%.2f".format(total)} м²") }, modifier = Modifier.fillMaxWidth()) { Text("Сохранить расчёт") }
            HorizontalDivider(color = Color.DarkGray)
            Text("Другие формулы доступны в доменном модуле и будут вынесены в отдельные карточки: кабель, падение напряжения, плитка, краска, трубы, раскрой.", color = Color.LightGray)
        }
    }
}

@Composable
private fun AiScreen() {
    var endpoint by remember { mutableStateOf("") }
    var prompt by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("Gemini подключается через твой защищённый серверный адрес. API-ключ в APK не помещаем.") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize()) {
        Header("Gemini AI", "Облачный эксперт · ключ хранится на сервере")
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(endpoint, { endpoint = it }, label = { Text("Адрес защищённого API") }, placeholder = { Text("https://your-worker.example.com/v1/chat") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(prompt, { prompt = it }, label = { Text("Вопрос мастера") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            Button(onClick = {
                if (endpoint.isNotBlank() && prompt.isNotBlank()) {
                    busy = true
                    scope.launch { answer = try { GeminiGateway.ask(endpoint, prompt) } catch (e: Exception) { "Ошибка: ${e.message}" }; busy = false }
                } else answer = "Укажи адрес своего защищённого Gemini API и вопрос."
            }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Icon(Icons.Default.Send, null); Spacer(Modifier.width(8.dp)); Text("Отправить запрос") }
            Card(colors = CardDefaults.cardColors(containerColor = Panel)) { Text(answer, color = Color.White, modifier = Modifier.padding(16.dp)) }
            Text("Офлайн-подсказки и калькуляторы работают на устройстве. Облачный Gemini включится после настройки backend.", color = Color.LightGray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun DevicesScreen() {
    val context = LocalContext.current
    var status by remember { mutableStateOf("Bluetooth ещё не проверен") }
    var names by remember { mutableStateOf(listOf<String>()) }
    val permissions = if (Build.VERSION.SDK_INT >= 31) arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT) else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.all { it }) {
            val found = BluetoothTools.pairedDevices(context)
            names = found
            status = "Найдено сопряжённых устройств: ${found.size}"
        } else status = "Нет разрешений Bluetooth"
    }
    Column(Modifier.fillMaxSize()) {
        Header("Bluetooth-инструменты", "Лазерная рулетка · ELM327 OBD-II")
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Поддерживаются сопряжённые Bluetooth Classic устройства (например, многие ELM327) и отдельный BLE-сканер в следующей итерации.", color = Color.LightGray)
            Button(onClick = { launcher.launch(permissions) }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.BluetoothSearching, null); Spacer(Modifier.width(8.dp)); Text("Проверить сопряжённые устройства") }
            ResultCard("Статус", status)
            names.forEach { Text("• $it", color = Color.White) }
            Text("Протоколы лазерных дальномеров различаются у производителей. Для реального чтения измерений потребуется модель и протокол конкретного устройства.", color = Color.LightGray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ProfessionsScreen() {
    val list = listOf("Электрик", "Строитель", "Сантехник", "Кондиционеры и вентиляция", "Автомеханик", "Сварщик", "Столяр и мебельщик", "Маляр", "Плиточник", "Двери и замки", "Монтажник солнечных панелей", "Кровельщик")
    Column(Modifier.fillMaxSize()) {
        Header("Профессиональные модули", "Единая мастерская для 12 специальностей")
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(list) { name -> Card(colors = CardDefaults.cardColors(containerColor = Panel)) { Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Handyman, null, tint = Cyan); Spacer(Modifier.width(12.dp)); Text(name, color = Color.White, fontWeight = FontWeight.SemiBold); Spacer(Modifier.weight(1f)); Text("Модуль", color = Gold, fontSize = 11.sp) } } }
        }
    }
}

@Composable
private fun HistoryScreen(history: List<String>) {
    Column(Modifier.fillMaxSize()) {
        Header("История расчётов", "Временная история текущего сеанса")
        if (history.isEmpty()) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Пока нет сохранённых расчётов", color = Color.LightGray) }
        else LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { items(history) { Card(colors = CardDefaults.cardColors(containerColor = Panel)) { Text(it, color = Color.White, modifier = Modifier.padding(16.dp)) } } }
    }
}

@Composable
private fun NumberField(label: String, value: String, onValue: (String) -> Unit) {
    OutlinedTextField(value, onValue, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
}

@Composable
private fun ResultCard(label: String, value: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = Color.LightGray, modifier = Modifier.weight(1f)); Text(value, color = Cyan, fontWeight = FontWeight.Bold)
        }
    }
}
