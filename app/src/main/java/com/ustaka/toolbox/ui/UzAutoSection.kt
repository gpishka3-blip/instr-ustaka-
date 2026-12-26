package com.ustaka.toolbox.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ustaka.toolbox.bluetooth.GmDtcCatalog
import com.ustaka.toolbox.domain.AutoElectricCalc
import com.ustaka.toolbox.domain.UzAutoCatalog

private val UzCard = Color(0xFF131B2A)
private val UzCyan = Color(0xFF00D1FF)
private val UzGold = Color(0xFFFFC145)
private val UzGreen = Color(0xFF2EE59D)
private val UzCoral = Color(0xFFFF6B6B)
private val UzMuted = Color(0xFF94A3B8)
private val UzHairline = Color(0x26FFFFFF)

/**
 * Full UzAuto Motors / Chevrolet / GM Uzbekistan (2009–2025) technical hub:
 * model directory + protocol/ECU/connector/fuse cheat sheets + 12V/24V auto-electric calculator
 * + searchable GM DTC dictionary.
 */
@Composable
fun UzAutoHubSection(
    onSave: (String) -> Unit,
    onAskGemini: (String) -> Unit
) {
    var mode by remember { mutableStateOf("Модели") }
    var selectedModelId by remember { mutableStateOf(UzAutoCatalog.models.first().id) }
    var dtcQuery by remember { mutableStateOf("") }

    var systemVolts by remember { mutableStateOf(12.0) }
    var currentStr by remember { mutableStateOf("15") }
    var lengthStr by remember { mutableStateOf("3.5") }
    var sectionStr by remember { mutableStateOf("2.5") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "UZAUTO MOTORS / CHEVROLET (2009–2025)",
            color = UzGold,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 1.1.sp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Модели", "Коды DTC", "Автоэлектрика").forEach { label ->
                FilterChip(selected = mode == label, onClick = { mode = label }, label = { Text(label, fontSize = 12.sp) })
            }
        }

        when (mode) {
            "Модели" -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1610)),
                    border = BorderStroke(1.dp, UzGold.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        UzAutoCatalog.hardwareNote,
                        color = UzGold,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UzAutoCatalog.models.forEach { m ->
                        FilterChip(
                            selected = selectedModelId == m.id,
                            onClick = { selectedModelId = m.id },
                            label = { Text(m.name.removePrefix("Chevrolet ").removePrefix("Daewoo "), fontSize = 11.sp) }
                        )
                    }
                }
                val model = UzAutoCatalog.models.first { it.id == selectedModelId }
                Card(
                    colors = CardDefaults.cardColors(containerColor = UzCard),
                    border = BorderStroke(1.dp, UzCyan.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(model.name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Surface(
                                color = (if (model.elmCompatible) UzGreen else UzCoral).copy(alpha = 0.16f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    if (model.elmCompatible) "ELM327 OK" else "ALDL / K-Line",
                                    color = if (model.elmCompatible) UzGreen else UzCoral,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text("Годы: ${model.years}", color = UzGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Двигатели: ${model.engines}", color = Color.White, fontSize = 12.sp)
                        Text("ЭБУ: ${model.ecu}", color = UzMuted, fontSize = 12.sp)
                        Text("Разъём OBD-II: ${model.obdLocation}", color = UzCyan, fontSize = 12.sp)
                        Text("Протокол: ${model.protocolHint}", color = UzMuted, fontSize = 12.sp)

                        Spacer(Modifier.height(2.dp))
                        Text("Частые проблемы / ошибки (вкл. ГБО):", color = UzGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        model.commonIssues.forEach { issue ->
                            Text("• $issue", color = Color.White, fontSize = 12.sp, lineHeight = 17.sp)
                        }

                        Spacer(Modifier.height(2.dp))
                        Text("Предохранители и реле (быстро):", color = UzCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        model.fuseQuickNotes.forEach { fn ->
                            Text("• $fn", color = UzMuted, fontSize = 12.sp, lineHeight = 17.sp)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    onAskGemini("Дай пошаговую карту диагностики для ${model.name} (${model.years}, ЭБУ ${model.ecu}, двигатели ${model.engines}) в условиях Узбекистана (бензин/метан ГБО).")
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("Спросить AI", color = UzCyan, fontSize = 12.sp) }
                            TextButton(onClick = { onSave("${model.name} (${model.years}) — ${model.ecu} | ${model.protocolHint}") }) {
                                Text("В историю", color = UzGold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            "Коды DTC" -> {
                OutlinedTextField(
                    value = dtcQuery,
                    onValueChange = { dtcQuery = it },
                    label = { Text("Поиск кода (P0299, P0171, U0100) или слова") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                val matches = remember(dtcQuery) { GmDtcCatalog.search(dtcQuery).take(35) }
                Text("Показано: ${matches.size} из ${GmDtcCatalog.allEntries().size} кодов GM/Chevrolet", color = UzMuted, fontSize = 11.sp)
                matches.forEach { (code, desc) ->
                    Surface(
                        color = UzCard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, UzHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(code, color = UzGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(desc, color = Color.White, fontSize = 12.sp)
                            }
                            TextButton(onClick = { onAskGemini("Ошибка GM/Chevrolet (UzAuto) $code ($desc). Как проверить датчики/проводку, типичные причины (учитывая ГБО метан/пропан)?") }) {
                                Text("AI", color = UzCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            "Автоэлектрика" -> {
                val iA = currentStr.replace(',', '.').toDoubleOrNull() ?: 0.0
                val lM = lengthStr.replace(',', '.').toDoubleOrNull() ?: 0.0
                val sMm2 = sectionStr.replace(',', '.').toDoubleOrNull() ?: 1.0
                val dropV = AutoElectricCalc.voltageDropV(iA, lM, sMm2)
                val dropPct = AutoElectricCalc.voltageDropPercent(systemVolts, dropV)
                val recSec = AutoElectricCalc.recommendedSectionMm2(systemVolts, iA, lM)
                val recFuse = AutoElectricCalc.recommendedFuseA(iA)

                Card(
                    colors = CardDefaults.cardColors(containerColor = UzCard),
                    border = BorderStroke(1.dp, UzHairline),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Калькулятор проводки 12 В / 24 В", color = UzCyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = systemVolts == 12.0, onClick = { systemVolts = 12.0 }, label = { Text("12 В (легковые)") })
                            FilterChip(selected = systemVolts == 24.0, onClick = { systemVolts = 24.0 }, label = { Text("24 В (грузовые)") })
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = currentStr,
                                onValueChange = { currentStr = it },
                                label = { Text("Ток, А") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = lengthStr,
                                onValueChange = { lengthStr = it },
                                label = { Text("Длина, м") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = sectionStr,
                                onValueChange = { sectionStr = it },
                                label = { Text("Сечение, мм²") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        val statusColor = if (dropPct <= 3.0) UzGreen else if (dropPct <= 5.0) UzGold else UzCoral
                        Text("Падение напряжения (туда+обратно): %.2f В (%.1f%%)".format(dropV, dropPct), color = statusColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Рекомендуемое сечение (≤3%): $recSec мм²", color = Color.White, fontSize = 13.sp)
                        Text("Предохранитель (~125%): $recFuse А", color = UzGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        OutlinedButton(
                            onClick = {
                                onSave("Автоэлектрика ${systemVolts.toInt()}В: $iA А, $lM м, $sMm2 мм² -> ΔU=%.2f В (%.1f%%), рек. $recSec мм², пред. $recFuse А".format(dropV, dropPct))
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Сохранить расчёт в историю") }
                    }
                }
            }
        }
    }
}
