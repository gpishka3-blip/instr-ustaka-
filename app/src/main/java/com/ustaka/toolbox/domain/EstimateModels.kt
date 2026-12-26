package com.ustaka.toolbox.domain

import kotlin.math.roundToLong

data class EstimateItem(
    val id: Long,
    val title: String,
    val qty: Double,
    val unit: String,
    val unitPrice: Double
) {
    val lineTotal: Double get() = qty * unitPrice
}

data class EstimateSummary(
    val subtotal: Double,
    val discountPercent: Double,
    val discountAmount: Double,
    val total: Double
)

object EstimateCalc {
    fun summarize(items: List<EstimateItem>, discountPercent: Double): EstimateSummary {
        val subtotal = items.sumOf { (it.qty * it.unitPrice).coerceAtLeast(0.0) }
        val clampedDiscount = discountPercent.coerceIn(0.0, 90.0)
        val discountAmount = subtotal * (clampedDiscount / 100.0)
        val total = (subtotal - discountAmount).coerceAtLeast(0.0)
        return EstimateSummary(
            subtotal = subtotal,
            discountPercent = clampedDiscount,
            discountAmount = discountAmount,
            total = total
        )
    }

    fun formatMoney(amount: Double, currency: String): String {
        val rounded = amount.roundToLong()
        val formatted = rounded.toString()
            .reversed()
            .chunked(3)
            .joinToString(" ")
            .reversed()
        return "$formatted $currency"
    }
}
