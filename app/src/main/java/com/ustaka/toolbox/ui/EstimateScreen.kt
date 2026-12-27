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
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.material3.TextButton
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
private val EstGreen = Color(0xFF2EE59D)
private val EstCoral = Color(0xFFFF6B6B)
private val EstMuted = Color(0xFF94A3B8)
private val EstHairline = Color(0x26FFFFFF)

@Composable
fun EstimateTab(
    onSave: (String, String) -> Unit,
    strings: UiStrings = AppStrings.get(AppLang.RU),
    lang: AppLang = AppLang.RU
) {
    val isUz = lang == AppLang.UZ
    val context = LocalContext.current
    var nextId by remember { mutableLongStateOf(3L) }
    val items = remember {
        mutableStateListOf(
            EstimateItem(
                1L,
                if (isUz) "Diagnostika va nosozlikni qidiriş" else "Диагностика и поиск неисправности",
                1.0,
                if (isUz) "xizm." else "усл.",
                150000.0
            ),
            EstimateItem(
                2L,
                if (isUz) "Ta’mirlash / detal almaştiriş" else "Ремонт / замена детали",
                1.0,
                if (isUz) "xizm." else "усл.",
                250000.0
            )
        )
    }

    var clientName by remember { mutableStateOf("") }
    var clientPhone by remember { mutableStateOf("") }
    var objectAddress by remember { mutableStateOf("") }
    var masterName by remember { mutableStateOf("Instro PRO") }
    var currency by remember(isUz) { mutableStateOf(if (isUz) "söm" else "сум") }
    var discountInput by remember { mutableStateOf("0") }
    var depositInput by remember { mutableStateOf("0") }
    var warrantyNote by remember(isUz) {
        mutableStateOf(
            if (isUz) "Bajarilgan işga kafolat — 3 oy (foydalaniş qoidalariga rioya qilinganda)."
            else "Гарантия на выполненную работу — 3 месяца (при соблюдении правил эксплуатации)."
        )
    }

    var newTitle by remember { mutableStateOf("") }
    var newQty by remember { mutableStateOf("1") }
    var newUnit by remember(isUz) { mutableStateOf(if (isUz) "dona" else "шт") }
    var newPrice by remember { mutableStateOf("") }

    val discount = discountInput.replace(',', '.').toDoubleOrNull() ?: 0.0
    val deposit = depositInput.replace(',', '.').toDoubleOrNull() ?: 0.0
    val summary = EstimateCalc.summarize(items, discount, deposit)

    val quickTemplates = if (isUz) {
        listOf(
            Triple("OBD-II diagnostika (GM)", "xizm.", 100000.0),
            Triple("Kir yuvish maş. ta’miri", "xizm.", 150000.0),
            Triple("Pompa / TEN almaştiriş", "xizm.", 200000.0),
            Triple("Gaz qozoni tozalaş / TO", "xizm.", 250000.0),
            Triple("Boyler tozalaş + anod", "xizm.", 220000.0),
            Triple("Konditsioner freon quyiş", "xizm.", 350000.0),
            Triple("Elektrika nuqta montaji", "nuqta", 45000.0),
            Triple("Kafel teriş", "m²", 110000.0)
        )
    } else {
        listOf(
            Triple("OBD-II диагностика (GM)", "усл.", 100000.0),
            Triple("Ремонт стиралки (выезд)", "усл.", 150000.0),
            Triple("Замена помпы / ТЭНа", "усл.", 200000.0),
            Triple("Чистка котла / ТО", "усл.", 250000.0),
            Triple("Чистка бойлера + анод", "усл.", 220000.0),
            Triple("Заправка кондиционера", "усл.", 350000.0),
            Triple("Монтаж электроточки", "точ.", 45000.0),
            Triple("Укладка плитки", "м²", 110000.0)
        )
    }

    val currencyOptions = if (isUz) listOf("söm", "USD", "RUB") else listOf("сум", "USD", "RUB")

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = EstCardBg),
            border = BorderStroke(1.dp, EstCyan.copy(alpha = 0.35f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (isUz) "PDF smeta ma’lumotlari" else "Данные для PDF-сметы",
                        color = EstCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = {
                        items.clear()
                        clientName = ""
                        clientPhone = ""
                        objectAddress = ""
                        discountInput = "0"
                        depositInput = "0"
                    }) {
                        Text(if (isUz) "Yangi smeta" else "Очистить", color = EstCoral, fontSize = 11.sp)
                    }
                }
                OutlinedTextField(
                    value = clientName,
                    onValueChange = { clientName = it },
                    label = { Text(if (isUz) "Mijoz ismi" else "Имя клиента") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = clientPhone,
                        onValueChange = { clientPhone = it },
                        label = { Text(if (isUz) "Telefon" else "Телефон") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = masterName,
                        onValueChange = { masterName = it },
                        label = { Text(if (isUz) "Usta" else "Мастер") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = objectAddress,
                    onValueChange = { objectAddress = it },
                    label = { Text(if (isUz) "Obyekt / manzil" else "Объект / адрес") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    currencyOptions.forEach { cur ->
                        FilterChip(
                            selected = currency == cur,
                            onClick = { currency = cur },
                            label = { Text(cur, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }

        Text(
            if (isUz) "Tez şablonlar (bir bosişda qöşiş):" else "Быстрые шаблоны (в 1 клик):",
            color = EstMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            quickTemplates.forEach { (title, unit, price) ->
                AssistChip(
                    onClick = {
                        items.add(EstimateItem(nextId++, title, 1.0, unit, price))
                    },
                    label = { Text(title, fontSize = 11.sp) }
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = EstCardBg),
            border = BorderStroke(1.dp, EstHairline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (isUz) "Pozitsiya qöşiş" else "Добавить позицию",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text(if (isUz) "Iş yoki material nomi" else "Название работы или материала") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newQty,
                        onValueChange = { newQty = it },
                        label = { Text(if (isUz) "Miqd." else "Кол-во") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = newUnit,
                        onValueChange = { newUnit = it },
                        label = { Text(if (isUz) "Birlik" else "Ед.") },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                    OutlinedTextField(
                        value = newPrice,
                        onValueChange = { newPrice = it },
                        label = { Text(if (isUz) "Narx" else "Цена") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1.4f)
                    )
                }
                OutlinedButton(
                    onClick = {
                        val qtyVal = newQty.replace(',', '.').toDoubleOrNull() ?: 1.0
                        val priceVal = newPrice.replace(',', '.').replace(" ", "").toDoubleOrNull() ?: 0.0
                        if (newTitle.isNotBlank() && priceVal > 0.0) {
                            items.add(EstimateItem(nextId++, newTitle.trim(), qtyVal, newUnit.ifBlank { if (isUz) "dona" else "шт" }, priceVal))
                            newTitle = ""
                            newPrice = ""
                        } else {
                            Toast.makeText(
                                context,
                                if (isUz) "Nomi va narxini kiriting" else "Укажи название и цену",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isUz) "Smetaga qöşiş" else "Добавить в смету")
                }
            }
        }

        items.forEach { item ->
            Surface(
                color = EstCardBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, EstHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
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
                        Icon(Icons.Default.Delete, if (isUz) "Öçiriş" else "Удалить", tint = EstCoral, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = discountInput,
                onValueChange = { discountInput = it },
                label = { Text(if (isUz) "Çegirma %" else "Скидка %") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = depositInput,
                onValueChange = { depositInput = it },
                label = { Text(if (isUz) "Avans ($currency)" else "Аванс ($currency)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1.4f)
            )
        }
        OutlinedTextField(
            value = warrantyNote,
            onValueChange = { warrantyNote = it },
            label = { Text(if (isUz) "Kafolat / izoh" else "Гарантия / примечание") },
            modifier = Modifier.fillMaxWidth()
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1B2B)),
            border = BorderStroke(1.dp, EstGold.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    (if (isUz) "Oraliq jami: " else "Подытог: ") + EstimateCalc.formatMoney(summary.subtotal, currency),
                    color = EstMuted,
                    fontSize = 12.sp
                )
                if (summary.discountPercent > 0) {
                    Text(
                        (if (isUz) "Çegirma ${summary.discountPercent.toInt()}%: -" else "Скидка ${summary.discountPercent.toInt()}%: -") +
                            EstimateCalc.formatMoney(summary.discountAmount, currency),
                        color = EstCoral,
                        fontSize = 12.sp
                    )
                }
                Text(
                    (if (isUz) "JAMI: " else "ИТОГО: ") + EstimateCalc.formatMoney(summary.total, currency),
                    color = EstGold,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                if (summary.depositAmount > 0.0) {
                    Text(
                        (if (isUz) "Avans: " else "Аванс: ") + EstimateCalc.formatMoney(summary.depositAmount, currency) +
                            "   •   " +
                            (if (isUz) "Qoldiq: " else "Остаток: ") + EstimateCalc.formatMoney(summary.balanceDue, currency),
                        color = EstGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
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
                                    strings = strings,
                                    depositAmount = deposit,
                                    lang = lang
                                )
                                onSave(
                                    if (isUz) "Smeta PDF" else "Смета PDF",
                                    "${clientName.ifBlank { if (isUz) "Mijoz" else "Клиент" }}: ${items.size} poz., jami ${EstimateCalc.formatMoney(summary.total, currency)}"
                                )
                            } catch (e: Exception) {
                                Toast.makeText(context, "PDF: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.25f).height(48.dp)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isUz) "PDF yuboriş" else "PDF и отправить", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        enabled = items.isNotEmpty(),
                        onClick = {
                            EstimatePdfExporter.shareAsText(
                                context = context,
                                clientName = clientName,
                                clientPhone = clientPhone,
                                objectAddress = objectAddress,
                                masterName = masterName,
                                currency = currency,
                                discountPercent = discount,
                                depositAmount = deposit,
                                warrantyNote = warrantyNote,
                                items = items.toList(),
                                lang = lang
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, EstCyan.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.Share, null, tint = EstCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isUz) "Matn / TG" else "Текст / TG", color = EstCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
