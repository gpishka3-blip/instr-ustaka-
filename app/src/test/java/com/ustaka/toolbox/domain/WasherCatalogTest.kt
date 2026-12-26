package com.ustaka.toolbox.domain

import org.junit.Assert.assertTrue
import org.junit.Test

class WasherCatalogTest {
    @Test fun hasAllMajorFrontLoadBrandsAndErrors() {
        assertTrue(WasherCatalog.brands.size >= 15)
        assertTrue(WasherCatalog.brands.any { it.id == "lg" })
        assertTrue(WasherCatalog.brands.any { it.id == "samsung" })
        assertTrue(WasherCatalog.brands.any { it.id == "artel" })
        assertTrue(WasherCatalog.brands.any { it.id == "shivaki" })
        assertTrue(WasherCatalog.brands.all { it.errors.isNotEmpty() && it.photoSign.isNotBlank() })
    }
}
