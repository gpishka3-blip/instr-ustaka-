package com.ustaka.toolbox.domain

import com.ustaka.toolbox.bluetooth.GmDtcCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UltimateV35Test {
    @Test
    fun fridgeAndAcCatalogsArePopulated() {
        assertTrue(FridgeCatalog.brands.size >= 10)
        assertTrue(FridgeCatalog.brands.all { it.errors.isNotEmpty() })
        assertTrue(AirConditionerCatalog.brands.size >= 10)
        assertTrue(AirConditionerCatalog.brands.all { it.errors.isNotEmpty() })
    }

    @Test
    fun uzAutoCatalogCoversFullLineup() {
        val ids = UzAutoCatalog.models.map { it.id }.toSet()
        listOf("cobalt", "gentra_lacetti", "spark", "nexia3", "onix", "tracker2", "malibu2", "equinox", "captiva", "nexia2", "matiz_damas_labo").forEach {
            assertTrue("Missing UzAuto model $it", it in ids)
        }
        assertTrue(UzAutoCatalog.models.all { it.commonIssues.isNotEmpty() && it.fuseQuickNotes.isNotEmpty() })
    }

    @Test
    fun gmDtcCatalogIncludesTurboAndVvtCodes() {
        assertTrue(GmDtcCatalog.isKnown("P0299"))
        assertTrue(GmDtcCatalog.isKnown("P0011"))
        assertTrue(GmDtcCatalog.isKnown("P0016"))
        assertTrue(GmDtcCatalog.isKnown("U0100"))
        assertTrue(GmDtcCatalog.search("турбо").isNotEmpty())
    }

    @Test
    fun autoElectricCalcIsAccurate() {
        // 2 * 10A * 5m * 0.0175 / 2.5mm^2 = 0.7V
        assertEquals(0.7, AutoElectricCalc.voltageDropV(10.0, 5.0, 2.5), 0.001)
        assertEquals(15, AutoElectricCalc.recommendedFuseA(12.0))
        assertTrue(AutoElectricCalc.recommendedSectionMm2(12.0, 20.0, 4.0) >= 4.0)
    }

    @Test
    fun estimateCalcComputesDiscountAndFormatting() {
        val items = listOf(
            EstimateItem(1L, "A", 2.0, "шт", 100000.0),
            EstimateItem(2L, "B", 1.0, "усл.", 50000.0)
        )
        val summary = EstimateCalc.summarize(items, 10.0)
        assertEquals(250000.0, summary.subtotal, 0.01)
        assertEquals(25000.0, summary.discountAmount, 0.01)
        assertEquals(225000.0, summary.total, 0.01)
        assertEquals("225 000 сум", EstimateCalc.formatMoney(summary.total, "сум"))
    }

    @Test
    fun tapeMathCalculatesHeightAndFloorDistance() {
        // Distance 4m, aim horizontal (0°) to +45° -> height = 4.0 m
        assertEquals(4.0, TapeMath.heightBetweenAnglesMeters(4.0, 0.0, 45.0), 0.01)
        // Eye height 1.5m, down angle 45° -> distance = 1.5 m
        assertEquals(1.5, TapeMath.floorDistanceFromEyeHeightMeters(1.5, -45.0), 0.01)
    }
}
