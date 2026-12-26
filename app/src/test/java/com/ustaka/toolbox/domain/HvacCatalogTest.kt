package com.ustaka.toolbox.domain

import org.junit.Assert.assertTrue
import org.junit.Test

class HvacCatalogTest {
    @Test fun boilerCatalogIsPopulated() {
        assertTrue(BoilerCatalog.brands.size >= 10)
        assertTrue(BoilerCatalog.brands.any { it.id == "baxi" })
        assertTrue(BoilerCatalog.brands.any { it.id == "navien" })
        assertTrue(BoilerCatalog.brands.all { it.errors.isNotEmpty() })
    }

    @Test fun waterHeaterCatalogIsPopulated() {
        assertTrue(WaterHeaterCatalog.brands.size >= 5)
        assertTrue(WaterHeaterCatalog.brands.any { it.id == "ariston_wh" })
        assertTrue(WaterHeaterCatalog.brands.any { it.id == "thermex" })
        assertTrue(WaterHeaterCatalog.brands.all { it.errors.isNotEmpty() })
    }
}
