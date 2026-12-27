package com.ustaka.toolbox.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ustaka.toolbox.domain.TapeMath
import com.ustaka.toolbox.measurement.ArCoreCapabilities
import com.ustaka.toolbox.measurement.DigitalLevelSensor
import com.ustaka.toolbox.measurement.LevelReading

private val RulerCard = Color(0xFF131B2A)
private val RulerCyan = Color(0xFF00D1FF)
private val RulerGold = Color(0xFFFFC145)
private val RulerGreen = Color(0xFF2EE59D)
private val RulerMuted = Color(0xFF94A3B8)
private val RulerHairline = Color(0x26FFFFFF)

/**
 * Live camera-assisted inclinometer ruler + ARCore availability status.
 * Works on every Android phone (even without ARCore Depth) by aiming the camera crosshair
 * at Point A (bottom) and Point B (top) using live accelerometer pitch.
 */
@Composable
fun SmartRulerAndArTab(
    onSave: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var cameraGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        cameraGranted = it
    }

    var arStatus by remember { mutableStateOf("Проверка ARCore…") }
    var reading by remember { mutableStateOf(LevelReading(0.0, 0.0, true)) }

    var mode by remember { mutableStateOf("Высота (A→B)") }
    var distanceStr by remember { mutableStateOf("3.0") }
    var eyeHeightStr by remember { mutableStateOf("1.55") }
    var angleA by remember { mutableDoubleStateOf(0.0) }
    var angleB by remember { mutableDoubleStateOf(0.0) }
    var hasA by remember { mutableStateOf(false) }
    var hasB by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        arStatus = ArCoreCapabilities.availability(context)
    }

    DisposableEffect(context) {
        val sensor = DigitalLevelSensor(context)
        sensor.start { reading = it }
        onDispose { sensor.stop() }
    }

    val livePitch = reading.pitchDeg
    val distanceM = distanceStr.replace(',', '.').toDoubleOrNull() ?: 3.0
    val eyeH = eyeHeightStr.replace(',', '.').toDoubleOrNull() ?: 1.55
    val heightM = if (hasA && hasB) TapeMath.heightBetweenAnglesMeters(distanceM, angleA, angleB) else null
    val floorDistM = TapeMath.floorDistanceFromEyeHeightMeters(eyeH, livePitch)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = mode == "Высота (A→B)", onClick = { mode = "Высота (A→B)" }, label = { Text("Высота объекта") })
            FilterChip(selected = mode == "До пола", onClick = { mode = "До пола" }, label = { Text("Расстояние до точки") })
        }

        // Live Camera Viewfinder with Crosshair & Angle HUD
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF0A0F18))
                .border(1.dp, RulerCyan.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
        ) {
            if (cameraGranted) {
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
                Canvas(Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val crossColor = if (hasA && hasB && mode == "Высота (A→B)") RulerGreen else RulerGold
                    drawLine(crossColor, Offset(cx - 38f, cy), Offset(cx + 38f, cy), strokeWidth = 3f)
                    drawLine(crossColor, Offset(cx, cy - 38f), Offset(cx, cy + 38f), strokeWidth = 3f)
                    drawCircle(crossColor, radius = 22f, center = Offset(cx, cy), style = Stroke(width = 2.5f))
                    drawCircle(RulerCyan, radius = 4f, center = Offset(cx, cy))
                }
                // Angle HUD badge top-left
                Surface(
                    color = Color(0xCC0C121C),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                ) {
                    Text(
                        "Угол: %.1f°".format(livePitch),
                        color = RulerCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                // Live measurement badge top-right
                val badgeText = if (mode == "Высота (A→B)") {
                    heightM?.let { "H ≈ %.2f м".format(it) } ?: "Наведи на точку"
                } else {
                    "≈ %.2f м".format(floorDistM)
                }
                Surface(
                    color = Color(0xCC0C121C),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                ) {
                    Text(
                        badgeText,
                        color = if (heightM != null || mode == "До пола") RulerGreen else RulerGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            } else {
                Column(
                    Modifier.fillMaxSize().padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Включи камеру, чтобы наводить прицел на точки", color = Color.White, fontSize = 13.sp)
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { permLauncher.launch(Manifest.permission.CAMERA) }, shape = RoundedCornerShape(12.dp)) {
                        Text("Разрешить камеру")
                    }
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = RulerCard),
            border = BorderStroke(1.dp, RulerCyan.copy(alpha = 0.35f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (mode == "Высота (A→B)") {
                    OutlinedTextField(
                        value = distanceStr,
                        onValueChange = { distanceStr = it },
                        label = { Text("Расстояние до объекта, м") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "Наведи прицел (+) на низ объекта → «Точка A», затем на верх → «Точка B».",
                        color = RulerMuted,
                        fontSize = 12.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { angleA = livePitch; hasA = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) { Text(if (hasA) "A: %.1f°".format(angleA) else "Точка A (низ)", fontSize = 12.sp) }
                        Button(
                            onClick = { angleB = livePitch; hasB = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) { Text(if (hasB) "B: %.1f°".format(angleB) else "Точка B (верх)", fontSize = 12.sp) }
                    }
                    if (hasA || hasB) {
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { hasA = false; hasB = false },
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("Сбросить точки", fontSize = 11.sp) }
                        }
                    }
                    if (heightM != null) {
                        Spacer(Modifier.height(2.dp))
                        Text("Расчётная высота: %.2f м".format(heightM), color = RulerGreen, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        OutlinedButton(
                            onClick = { onSave("Камера-рулетка (высота): %.2f м (дист. %.1f м, A=%.1f°, B=%.1f°)".format(heightM, distanceM, angleA, angleB)) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Сохранить высоту в историю") }
                    }
                } else {
                    OutlinedTextField(
                        value = eyeHeightStr,
                        onValueChange = { eyeHeightStr = it },
                        label = { Text("Высота камеры от пола, м") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "Наведи прицел (+) на точку на полу перед объектом (телефон наклонён вниз).",
                        color = RulerMuted,
                        fontSize = 12.sp
                    )
                    Text("Оценочное расстояние: %.2f м".format(floorDistM), color = RulerGold, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    OutlinedButton(
                        onClick = { onSave("Камера-рулетка (до точки): %.2f м (высота %.2f м, угол %.1f°)".format(floorDistM, eyeH, livePitch)) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Сохранить расстояние в историю") }
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = RulerCard),
            border = BorderStroke(1.dp, RulerHairline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Статус ARCore", color = RulerCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(arStatus, color = Color.White, fontSize = 13.sp)
                OutlinedButton(
                    onClick = { arStatus = ArCoreCapabilities.availability(context) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Проверить повторно") }
                Text(
                    "Камера-рулетка с прицелом выше работает на любом Android-смартфоне даже без Google Play Services for AR.",
                    color = RulerMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }
    }
}
