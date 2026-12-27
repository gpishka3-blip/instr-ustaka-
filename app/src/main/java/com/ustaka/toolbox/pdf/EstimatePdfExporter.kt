package com.ustaka.toolbox.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.ustaka.toolbox.domain.EstimateCalc
import com.ustaka.toolbox.domain.EstimateItem
import com.ustaka.toolbox.ui.AppLang
import com.ustaka.toolbox.ui.AppStrings
import com.ustaka.toolbox.ui.UiStrings
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Commercial A4 multi-page PDF quote/receipt generator (счёт-смета / kvitansiya)
 * with document numbering, deposit/balance tracking, branded Instro PRO header,
 * and one-tap Telegram/WhatsApp text sharing.
 */
object EstimatePdfExporter {

    private fun buildDocNumber(now: Date): String {
        val stamp = SimpleDateFormat("yyMMdd-HHmm", Locale.US).format(now)
        return "IP-$stamp"
    }

    fun shareAsText(
        context: Context,
        clientName: String,
        clientPhone: String,
        objectAddress: String,
        masterName: String,
        currency: String,
        discountPercent: Double,
        depositAmount: Double,
        warrantyNote: String,
        items: List<EstimateItem>,
        lang: AppLang = AppLang.RU
    ) {
        val isUz = lang == AppLang.UZ
        val now = Date()
        val docNo = buildDocNumber(now)
        val dateText = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(now)
        val summary = EstimateCalc.summarize(items, discountPercent, depositAmount)

        val text = buildString {
            appendLine(if (isUz) "Instro PRO — SMETA / KVITANSIYA № $docNo" else "Instro PRO — СМЕТА / КВИТАНЦИЯ № $docNo")
            appendLine(if (isUz) "Sana: $dateText" else "Дата: $dateText")
            appendLine(if (isUz) "Usta: ${masterName.ifBlank { "Instro PRO" }}" else "Мастер: ${masterName.ifBlank { "Instro PRO" }}")
            if (clientName.isNotBlank() || clientPhone.isNotBlank()) {
                appendLine(if (isUz) "Mijoz: ${clientName.ifBlank { "—" }} ${clientPhone.ifBlank { "" }}".trim() else "Клиент: ${clientName.ifBlank { "—" }} ${clientPhone.ifBlank { "" }}".trim())
            }
            if (objectAddress.isNotBlank()) {
                appendLine(if (isUz) "Manzil: $objectAddress" else "Адрес: $objectAddress")
            }
            appendLine()
            items.forEachIndexed { idx, item ->
                val qStr = if (item.qty % 1.0 == 0.0) item.qty.toInt().toString() else "%.1f".format(item.qty)
                appendLine("${idx + 1}. ${item.title} — $qStr ${item.unit} × ${EstimateCalc.formatMoney(item.unitPrice, "")} = ${EstimateCalc.formatMoney(item.lineTotal, currency)}")
            }
            appendLine()
            appendLine((if (isUz) "Oraliq jami: " else "Подытог: ") + EstimateCalc.formatMoney(summary.subtotal, currency))
            if (summary.discountPercent > 0.0) {
                appendLine((if (isUz) "Çegirma ${summary.discountPercent.toInt()}%: -" else "Скидка ${summary.discountPercent.toInt()}%: -") + EstimateCalc.formatMoney(summary.discountAmount, currency))
            }
            appendLine((if (isUz) "JAMI: " else "ИТОГО: ") + EstimateCalc.formatMoney(summary.total, currency))
            if (summary.depositAmount > 0.0) {
                appendLine((if (isUz) "Oldindan tölov (avans): " else "Аванс / предоплата: ") + EstimateCalc.formatMoney(summary.depositAmount, currency))
                appendLine((if (isUz) "Qoldiq tölov: " else "Остаток к оплате: ") + EstimateCalc.formatMoney(summary.balanceDue, currency))
            }
            if (warrantyNote.isNotBlank()) {
                appendLine()
                appendLine(warrantyNote)
            }
        }

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Instro PRO — $docNo")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(
            Intent.createChooser(
                shareIntent,
                if (isUz) "Smetani yuboriş (Telegram / WhatsApp)" else "Отправить смету (Telegram / WhatsApp)"
            )
        )
    }

    fun generateAndShare(
        context: Context,
        clientName: String,
        clientPhone: String,
        objectAddress: String,
        masterName: String,
        currency: String,
        discountPercent: Double,
        warrantyNote: String,
        items: List<EstimateItem>,
        strings: UiStrings = AppStrings.get(AppLang.RU),
        depositAmount: Double = 0.0,
        lang: AppLang = AppLang.RU
    ): File {
        val isUz = lang == AppLang.UZ
        require(items.isNotEmpty()) {
            if (isUz) "Smetaga kamida bitta pozitsiya qöşing" else "Добавь хотя бы одну позицию в смету"
        }

        val now = Date()
        val docNo = buildDocNumber(now)
        val dateText = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(now)

        val dir = File(context.cacheDir, "quotes").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(now)
        val pdfFile = File(dir, "instro_smeta_$stamp.pdf")

        val pageWidth = 595 // A4 points
        val pageHeight = 842
        val doc = PdfDocument()

        val bgHeader = Paint().apply { color = Color.rgb(11, 17, 29) }
        val accentPaint = Paint().apply { color = Color.rgb(0, 209, 255) }
        val goldPaint = Paint().apply { color = Color.rgb(255, 193, 69) }
        val lightRow = Paint().apply { color = Color.rgb(244, 247, 251) }
        val summaryBg = Paint().apply { color = Color.rgb(15, 24, 39) }
        val borderPaint = Paint().apply {
            color = Color.rgb(210, 218, 230)
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 21f
            isFakeBoldText = true
        }
        val docBadgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 193, 69)
            textSize = 11f
            isFakeBoldText = true
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(180, 215, 230)
            textSize = 10.5f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(90, 102, 118)
            textSize = 9.5f
            isFakeBoldText = true
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(22, 30, 42)
            textSize = 10.5f
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 23, 35)
            textSize = 11f
            isFakeBoldText = true
        }
        val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 11f
        }
        val whiteBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(0, 209, 255)
            textSize = 15f
            isFakeBoldText = true
        }
        val goldBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 193, 69)
            textSize = 12.5f
            isFakeBoldText = true
        }
        val th = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 10f
            isFakeBoldText = true
        }

        // Paginate items (first page fits 18 rows comfortably with header & summary, continuation pages fit 24)
        val rowHeight = 23f
        val chunks = mutableListOf<List<Pair<Int, EstimateItem>>>()
        val indexed = items.mapIndexed { idx, item -> (idx + 1) to item }
        var offset = 0
        while (offset < indexed.size) {
            val cap = if (offset == 0) 17 else 24
            val end = (offset + cap).coerceAtMost(indexed.size)
            chunks.add(indexed.subList(offset, end))
            offset = end
        }
        val totalPages = chunks.size

        val summary = EstimateCalc.summarize(items, discountPercent, depositAmount)

        fun drawTableHeader(c: android.graphics.Canvas, topY: Float): Float {
            c.drawRect(36f, topY, pageWidth - 36f, topY + 25f, bgHeader)
            c.drawText("№", 44f, topY + 16f, th)
            c.drawText(strings.pdfColItem, 68f, topY + 16f, th)
            c.drawText(strings.pdfColQty, 316f, topY + 16f, th)
            c.drawText(strings.pdfColPrice, 386f, topY + 16f, th)
            c.drawText(strings.pdfColSum, 472f, topY + 16f, th)
            return topY + 25f
        }

        chunks.forEachIndexed { pageIdx, pageItems ->
            val pageNum = pageIdx + 1
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
            val page = doc.startPage(pageInfo)
            val c = page.canvas

            // Top branded header
            val headerH = if (pageNum == 1) 96f else 62f
            c.drawRect(0f, 0f, pageWidth.toFloat(), headerH, bgHeader)
            c.drawRect(0f, headerH - 4f, pageWidth.toFloat(), headerH, accentPaint)
            c.drawText(strings.pdfTitle, 36f, if (pageNum == 1) 44f else 34f, titlePaint)
            c.drawText("№ $docNo   •   $pageNum / $totalPages", 435f, if (pageNum == 1) 42f else 33f, docBadgePaint)
            if (pageNum == 1) {
                c.drawText("${strings.pdfDate}: $dateText   •   ${strings.pdfMaster}: ${masterName.ifBlank { "Instro PRO" }}", 36f, 68f, subPaint)
            } else {
                c.drawText("${strings.pdfMaster}: ${masterName.ifBlank { "Instro PRO" }}   •   $dateText", 36f, 50f, subPaint)
            }

            var y = headerH + 22f
            if (pageNum == 1) {
                c.drawText(strings.pdfClientBlock, 36f, y, labelPaint)
                y += 16f
                c.drawText("${strings.pdfClient}: ${clientName.ifBlank { "—" }}   ${strings.pdfPhone}: ${clientPhone.ifBlank { "—" }}", 36f, y, textPaint)
                y += 15f
                c.drawText("${strings.pdfObject}: ${objectAddress.ifBlank { "—" }}", 36f, y, textPaint)
                y += 22f
            }

            y = drawTableHeader(c, y)

            pageItems.forEachIndexed { rowIdx, (num, item) ->
                if (rowIdx % 2 == 1) {
                    c.drawRect(36f, y, pageWidth - 36f, y + rowHeight, lightRow)
                }
                c.drawRect(36f, y, pageWidth - 36f, y + rowHeight, borderPaint)
                c.drawText("$num", 44f, y + 15f, textPaint)
                c.drawText(item.title.take(36), 68f, y + 15f, textPaint)
                val qtyStr = if (item.qty % 1.0 == 0.0) item.qty.toInt().toString() else "%.1f".format(item.qty)
                c.drawText("$qtyStr ${item.unit}", 316f, y + 15f, textPaint)
                c.drawText(EstimateCalc.formatMoney(item.unitPrice, ""), 386f, y + 15f, textPaint)
                c.drawText(EstimateCalc.formatMoney(item.lineTotal, ""), 472f, y + 15f, boldPaint)
                y += rowHeight
            }

            // Summary KPI box on final page
            if (pageNum == totalPages) {
                val boxTop = (y + 18f).coerceAtMost(pageHeight - 210f)
                val boxHeight = if (summary.depositAmount > 0.0 || summary.discountPercent > 0.0) 114f else 78f
                c.drawRect(280f, boxTop, pageWidth - 36f, boxTop + boxHeight, summaryBg)
                c.drawRect(280f, boxTop, 285f, boxTop + boxHeight, goldPaint)

                var sy = boxTop + 20f
                c.drawText("${strings.pdfSubtotal}:", 296f, sy, whitePaint)
                c.drawText(EstimateCalc.formatMoney(summary.subtotal, currency), 432f, sy, whitePaint)

                if (summary.discountPercent > 0.0) {
                    sy += 18f
                    c.drawText("${strings.pdfDiscount} (${summary.discountPercent.toInt()}%):", 296f, sy, whitePaint)
                    c.drawText("-${EstimateCalc.formatMoney(summary.discountAmount, currency)}", 432f, sy, goldBoldPaint)
                }

                sy += 24f
                c.drawText("${strings.pdfTotal}:", 296f, sy, whiteBoldPaint)
                c.drawText(EstimateCalc.formatMoney(summary.total, currency), 412f, sy, whiteBoldPaint)

                if (summary.depositAmount > 0.0) {
                    sy += 18f
                    c.drawText(if (isUz) "Avans:" else "Аванс:", 296f, sy, whitePaint)
                    c.drawText(EstimateCalc.formatMoney(summary.depositAmount, currency), 432f, sy, whitePaint)
                    sy += 18f
                    c.drawText(if (isUz) "Qoldiq:" else "Остаток:", 296f, sy, goldBoldPaint)
                    c.drawText(EstimateCalc.formatMoney(summary.balanceDue, currency), 432f, sy, goldBoldPaint)
                }

                // Warranty / notes block on the left of the summary box
                var wy = boxTop + 14f
                c.drawText(strings.pdfNoteTitle, 36f, wy, labelPaint)
                wy += 15f
                val defaultNote = if (isUz) {
                    "Bajarilgan işlarga kafolat obyekt topşirilayotganda kelişiladi."
                } else {
                    "Гарантия на выполненные работы обсуждается при сдаче объекта."
                }
                warrantyNote.ifBlank { defaultNote }.chunked(38).take(5).forEach { line ->
                    c.drawText(line, 36f, wy, textPaint)
                    wy += 14f
                }
            }

            // Signatures & footer
            val sigY = (pageHeight - 52).toFloat()
            if (pageNum == totalPages) {
                c.drawText(strings.pdfSignatures, 36f, sigY, labelPaint)
            }
            c.drawText("${strings.pdfFooter}   •   № $docNo   •   $pageNum / $totalPages", 36f, (pageHeight - 26).toFloat(), labelPaint)
            doc.finishPage(page)
        }

        FileOutputStream(pdfFile).use { doc.writeTo(it) }
        doc.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Instro PRO — $docNo")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(
                shareIntent,
                if (isUz) "PDF smetani yuboriş" else "Отправить PDF-смету"
            )
        )
        return pdfFile
    }
}
