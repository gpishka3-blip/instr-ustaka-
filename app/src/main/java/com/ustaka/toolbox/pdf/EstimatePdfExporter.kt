package com.ustaka.toolbox.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.ustaka.toolbox.domain.EstimateCalc
import com.ustaka.toolbox.domain.EstimateItem
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates an A4 branded PDF quote/receipt (смета / чек) using Android's built-in PdfDocument
 * and opens the system share sheet via FileProvider (Telegram, WhatsApp, Gmail, Print).
 */
object EstimatePdfExporter {
    fun generateAndShare(
        context: Context,
        clientName: String,
        clientPhone: String,
        objectAddress: String,
        masterName: String,
        currency: String,
        discountPercent: Double,
        warrantyNote: String,
        items: List<EstimateItem>
    ): File {
        require(items.isNotEmpty()) { "Добавь хотя бы одну позицию в смету" }

        val dir = File(context.cacheDir, "quotes").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val pdfFile = File(dir, "ustaka_smeta_$stamp.pdf")

        val pageWidth = 595 // A4 points
        val pageHeight = 842
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = doc.startPage(pageInfo)
        val c = page.canvas

        val bgHeader = Paint().apply { color = Color.rgb(12, 18, 28) }
        val accentPaint = Paint().apply { color = Color.rgb(0, 209, 255) }
        val lightRow = Paint().apply { color = Color.rgb(244, 247, 251) }
        val borderPaint = Paint().apply {
            color = Color.rgb(210, 218, 230)
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 22f
            isFakeBoldText = true
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(180, 215, 230)
            textSize = 11f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(90, 102, 118)
            textSize = 10f
            isFakeBoldText = true
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(22, 30, 42)
            textSize = 11f
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 23, 35)
            textSize = 11.5f
            isFakeBoldText = true
        }
        val totalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(0, 128, 165)
            textSize = 16f
            isFakeBoldText = true
        }

        // Header banner
        c.drawRect(0f, 0f, pageWidth.toFloat(), 96f, bgHeader)
        c.drawRect(0f, 92f, pageWidth.toFloat(), 96f, accentPaint)
        c.drawText("USTAKA TOOLBOX — СМЕТА / ЧЕК", 36f, 46f, titlePaint)
        val dateText = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
        c.drawText("Дата: $dateText   •   Мастер: ${masterName.ifBlank { "USTAKA PRO" }}", 36f, 70f, subPaint)

        // Client block
        var y = 126f
        c.drawText("КЛИЕНТ И ОБЪЕКТ", 36f, y, labelPaint)
        y += 18f
        c.drawText("Клиент: ${clientName.ifBlank { "Не указан" }}   Тел.: ${clientPhone.ifBlank { "—" }}", 36f, y, textPaint)
        y += 16f
        c.drawText("Адрес / авто / техника: ${objectAddress.ifBlank { "—" }}", 36f, y, textPaint)

        // Table header
        y += 28f
        c.drawRect(36f, y, pageWidth - 36f, y + 26f, bgHeader)
        val th = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 10.5f
            isFakeBoldText = true
        }
        c.drawText("№", 44f, y + 17f, th)
        c.drawText("Работа / запчасть", 68f, y + 17f, th)
        c.drawText("Кол-во", 320f, y + 17f, th)
        c.drawText("Цена", 390f, y + 17f, th)
        c.drawText("Сумма", 475f, y + 17f, th)
        y += 26f

        items.take(22).forEachIndexed { idx, item ->
            val rowTop = y
            val rowH = 24f
            if (idx % 2 == 1) {
                c.drawRect(36f, rowTop, pageWidth - 36f, rowTop + rowH, lightRow)
            }
            c.drawRect(36f, rowTop, pageWidth - 36f, rowTop + rowH, borderPaint)
            c.drawText("${idx + 1}", 44f, rowTop + 16f, textPaint)
            c.drawText(item.title.take(36), 68f, rowTop + 16f, textPaint)
            val qtyStr = if (item.qty % 1.0 == 0.0) item.qty.toInt().toString() else "%.1f".format(item.qty)
            c.drawText("$qtyStr ${item.unit}", 320f, rowTop + 16f, textPaint)
            c.drawText(EstimateCalc.formatMoney(item.unitPrice, ""), 390f, rowTop + 16f, textPaint)
            c.drawText(EstimateCalc.formatMoney(item.lineTotal, ""), 475f, rowTop + 16f, boldPaint)
            y += rowH
        }

        // Totals
        val summary = EstimateCalc.summarize(items, discountPercent)
        y += 24f
        c.drawText("Подытог:", 340f, y, textPaint)
        c.drawText(EstimateCalc.formatMoney(summary.subtotal, currency), 450f, y, boldPaint)
        if (summary.discountPercent > 0.0) {
            y += 18f
            c.drawText("Скидка (${summary.discountPercent.toInt()}%):", 340f, y, textPaint)
            c.drawText("-${EstimateCalc.formatMoney(summary.discountAmount, currency)}", 450f, y, textPaint)
        }
        y += 26f
        c.drawText("ИТОГО:", 340f, y, totalPaint)
        c.drawText(EstimateCalc.formatMoney(summary.total, currency), 430f, y, totalPaint)

        // Warranty footer
        y += 38f
        c.drawText("ПРИМЕЧАНИЕ / ГАРАНТИЯ", 36f, y, labelPaint)
        y += 16f
        val noteLines = warrantyNote.ifBlank { "Гарантия на выполненные работы обсуждается при сдаче объекта." }.chunked(82)
        noteLines.take(4).forEach { line ->
            c.drawText(line, 36f, y, textPaint)
            y += 15f
        }

        // Signature line
        val sigY = (pageHeight - 54).toFloat()
        c.drawText("Подпись мастера: _____________________     Подпись клиента: _____________________", 36f, sigY, labelPaint)
        c.drawText("Сформировано в приложении USTAKA TOOLBOX", 36f, (pageHeight - 28).toFloat(), labelPaint)

        doc.finishPage(page)
        FileOutputStream(pdfFile).use { doc.writeTo(it) }
        doc.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Смета USTAKA TOOLBOX — ${clientName.ifBlank { "клиент" }}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Отправить PDF-смету"))
        return pdfFile
    }
}
