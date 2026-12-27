package com.ustaka.toolbox.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ustaka.toolbox.domain.EstimateCalc
import com.ustaka.toolbox.domain.EstimateItem
import com.ustaka.toolbox.pdf.EstimatePdfExporter

private val EstCardBg = Color(0xFF131B2A)
private val EstCyan = Color(0xFF00D1FF)
private val EstGold = Color(0xFFFFC145)
private val EstCoral = Color(0xFFFF6B6B)
private val EstMuted = Color(0xFF94A3B8)
private val EstHairline = Color(0x26FFFFFF)

@Composable
fun EstimateTab(onSave: (String, String) -> Unit, strings: UiStrings = AppStrings.get(AppLang.RU)) {
    val context = LocalContext.current
    var nextId by remember { mutableLongStateOf(3L) }
    val items = remember {
        mutableStateListOf(
            EstimateItem(1L, "Диагностика и поиск неисправности", 1.0, "усл.", 150000.0),
            EstimateItem(2L, "Ремонт / замена детали", 1.0, "усл.", 250000.0)
        )
    }

    var clientName by remember { mutableStateOf("") }
    var clientPhone by remember { mutableStateOf("") }
    var objectAddress by remember { mutableStateOf("") }
    var masterName by remember { mutableStateOf("Instro PRO") }
    var currency by remember { mutableStateOf("сум") }
    var discountInput by remember { mutableStateOf("0") }
    var warrantyNote by remember { mutableStateOf("Гарантия на выполненную работу — 3 месяца (при соблюдении правил эксплуатации).") }

    var newTitle by remember { mutableStateOf("") }
    var newQty by remember { mutableStateOf("1") }
    var newUnit by remember { mutableStateOf("шт") }
    var newPrice by remember { mutableStateOf("") }

    val discount = discountInput.replace(',', '.').toDoubleOrNull() ?: 0.0
    val summary = EstimateCalc.summarize(items, discount)

    val quickTemplates = listOf(
        Triple("OBD-II диагностика (GM)", "усл.", 100000.0),
        Triple("Ремонт стиралки (выезд)", "усл.", 150000.0),
        Triple("Чистка котла / ТО", "усл.", 250000.0),
        Triple("Чистка бойлера + анод", "усл.", 220000.0),
        Triple("Заправка кондиционера", "усл.", 350000.0)
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = EstCardBg),
            border = BorderStroke(1.dp, EstCyan.copy(alpha = 0.35f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Данные для PDF-сметы", color = EstCyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                OutlinedTextField(
                    value = clientName,
                    onValueChange = { clientName = it },
                    label = { Text("Имя клиента") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = clientPhone,
                        onValueChange = { clientPhone = it },
                        label = { Text("Телефон") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = masterName,
                        onValueChange = { masterName = it },
                        label = { Text("Мастер") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = objectAddress,
                    onValueChange = { objectAddress = it },
                    label = { Text("Адрес / авто / техника") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Валюта:", color = EstMuted, fontSize = 12.sp)
                    listOf("сум", "$", "₽").forEach { cur ->
                        FilterChip(
                            selected = currency == cur,
                            onClick = { currency = cur },
                            label = { Text(cur, fontSize = 12.sp) }
                        )
                    }
                }
            }
        }

        Text("Быстрое добавление работ", color = EstMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            quickTemplates.forEach { (title, unit, price) ->
                AssistChip(
                    onClick = {
                        items.add(EstimateItem(nextId++, title, 1.0, unit, price))
                    },
                    label = { Text("+ $title", fontSize = 11.sp) }
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = EstCardBg),
            border = BorderStroke(1.dp, EstHairline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Добавить позицию", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text("Работа или запчасть") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newQty,
                        onValueChange = { newQty = it },
                        label = { Text("Кол-во") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                    OutlinedTextField(
                        value = newUnit,
                        onValueChange = { newUnit = it },
                        label = { Text("Ед.") },
                        singleLine = true,
                        modifier = Modifier.weight(0.7f)
                    )
                    OutlinedTextField(
                        value = newPrice,
                        onValueChange = { newPrice = it },
                        label = { Text("Цена") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                }
                OutlinedButton(
                    onClick = {
                        val qty = newQty.replace(',', '.').toDoubleOrNull() ?: 1.0
                        val price = newPrice.replace(',', '.').toDoubleOrNull() ?: 0.0
                        if (newTitle.isNotBlank() && price > 0.0) {
                            items.add(EstimateItem(nextId++, newTitle.trim(), qty, newUnit.ifBlank { "шт" }, price))
                            newTitle = ""
                            newQty = "1"
                            newPrice = ""
                        } else {
                            Toast.makeText(context, "Укажи название и цену больше 0", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Добавить в смету")
                }
            }
        }

        // Items list
        items.forEach { item ->
            Surface(
                color = EstCardBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, EstHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(item.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        val qStr = if (item.qty % 1.0 == 0.0) item.qty.toInt().toString() else "%.1f".format(item.qty)
                        Text(
                            "$qStr ${item.unit} × ${EstimateCalc.formatMoney(item.unitPrice, currency)}",
                            color = EstMuted,
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        EstimateCalc.formatMoney(item.lineTotal, currency),
                        color = EstGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    IconButton(onClick = { items.remove(item) }) {
                        Icon(Icons.Default.Delete, "Удалить", tint = EstCoral, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = discountInput,
                onValueChange = { discountInput = it },
                label = { Text("Скидка %") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = warrantyNote,
                onValueChange = { warrantyNote = it },
                label = { Text("Гарантия / примечание") },
                modifier = Modifier.weight(2f)
            )
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1B2B)),
            border = BorderStroke(1.dp, EstGold.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Подытог: ${EstimateCalc.formatMoney(summary.subtotal, currency)}", color = EstMuted, fontSize = 12.sp)
                if (summary.discountPercent > 0) {
                    Text(
                        "Скидка ${summary.discountPercent.toInt()}%: -${EstimateCalc.formatMoney(summary.discountAmount, currency)}",
                        color = EstCoral,
                        fontSize = 12.sp
                    )
                }
                Text(
                    "ИТОГО: ${EstimateCalc.formatMoney(summary.total, currency)}",
                    color = EstGold,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(4.dp))
                Button(
                    enabled = items.isNotEmpty(),
                    onClick = {
                        try {
                            EstimatePdfExporter.generateAndShare(
                                context = context,
                                clientName = clientName,
                                clientPhone = clientPhone,
                                objectAddress = objectAddress,
                                masterName = masterName,
                                currency = currency,
                                discountPercent = discount,
                                warrantyNote = warrantyNote,
                                items = items.toList(),
                                strings = strings
                            )
                            onSave("Смета", "${clientName.ifBlank { "Клиент" }}: ${items.size} поз., итого ${EstimateCalc.formatMoney(summary.total, currency)}")
                        } catch (e: Exception) {
                            Toast.makeText(context, "Ошибка PDF: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Сформировать PDF и отправить", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
