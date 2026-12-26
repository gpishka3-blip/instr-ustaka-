package com.ustaka.toolbox.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
 * Smart inclinometer tape ruler + ARCore availability status.
 * Works on every Android phone (even without ARCore Depth) using live accelerometer pitch.
 */
@Composable
fun SmartRulerAndArTab(
    onSave: (String) -> Unit
) {
    val context = LocalContext.current
    var arStatus by remember { mutableStateOf("Проверка ARCore…") }
    var reading by remember { mutableStateOf(LevelReading(0.0, 0.0, 0.0, true)) }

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
        val sensor = DigitalLevelSensor(context) { reading = it }
        sensor.start()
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

        Card(
            colors = CardDefaults.cardColors(containerColor = RulerCard),
            border = BorderStroke(1.dp, RulerCyan.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Текущий угол наклона телефона", color = RulerMuted, fontSize = 12.sp)
                Text("%.1f°".format(livePitch), color = RulerCyan, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)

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
                        "Наведи верхний торец телефона на низ (A) → нажми «Точка A», затем на верх (B) → «Точка B».",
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
                    if (heightM != null) {
                        Spacer(Modifier.height(4.dp))
                        Text("Расчётная высота: %.2f м".format(heightM), color = RulerGreen, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        OutlinedButton(
                            onClick = { onSave("Умная рулетка (высота): %.2f м (дист. %.1f м, A=%.1f°, B=%.1f°)".format(heightM, distanceM, angleA, angleB)) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Сохранить высоту в историю") }
                    }
                } else {
                    OutlinedTextField(
                        value = eyeHeightStr,
                        onValueChange = { eyeHeightStr = it },
                        label = { Text("Высота телефона от пола, м") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "Наведи верхний край на точку на полу перед объектом (телефон наклонён вниз).",
                        color = RulerMuted,
                        fontSize = 12.sp
                    )
                    Text("Оценочное расстояние: %.2f м".format(floorDistM), color = RulerGold, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    OutlinedButton(
                        onClick = { onSave("Умная рулетка (до точки): %.2f м (высота %.2f м, угол %.1f°)".format(floorDistM, eyeH, livePitch)) },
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
                    "Примечание: угловая рулетка выше работает на любом Android-смартфоне даже без Google Play Services for AR. Точная 3D-фиксация точек в пространстве через ARCore требует сертифицированного устройства и установленного ARCore.",
                    color = RulerMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }
    }
}
