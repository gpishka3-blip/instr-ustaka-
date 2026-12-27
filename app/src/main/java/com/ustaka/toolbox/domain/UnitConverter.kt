package com.ustaka.toolbox.domain

data class ConversionLine(val label: String, val value: String)

enum class ConverterCategory(val title: String, val hint: String) {
    LENGTH("Длина", "Значение в метрах (м)"),
    POWER("Мощность", "Значение в киловаттах (кВт)"),
    PRESSURE("Давление", "Значение в барах (бар)"),
    AREA("Площадь", "Значение в м²"),
    TEMP("Темп.", "Значение в °C")
}

object UnitConverter {
    fun convert(category: ConverterCategory, input: Double, isUz: Boolean = false): List<ConversionLine> = when (category) {
        ConverterCategory.LENGTH -> listOf(
            ConversionLine(if (isUz) "Millimetrlar (mm)" else "Миллиметры (мм)", "%.1f".format(input * 1000.0)),
            ConversionLine(if (isUz) "Santimetrlar (sm)" else "Сантиметры (см)", "%.2f".format(input * 100.0)),
            ConversionLine(if (isUz) "Metrlar (m)" else "Метры (м)", "%.3f".format(input)),
            ConversionLine(if (isUz) "Dyuym (in)" else "Дюймы (in)", "%.2f".format(input * 39.3700787)),
            ConversionLine(if (isUz) "Fut (ft)" else "Футы (ft)", "%.2f".format(input * 3.2808399))
        )
        ConverterCategory.POWER -> listOf(
            ConversionLine(if (isUz) "Vatt (Vt)" else "Ватты (Вт)", "%.0f".format(input * 1000.0)),
            ConversionLine(if (isUz) "Kilovatt (kVt)" else "Киловатты (кВт)", "%.3f".format(input)),
            ConversionLine(if (isUz) "BTU/soat (sovutiş)" else "BTU/ч (холод)", "%.0f".format(input * 3412.142)),
            ConversionLine(if (isUz) "Ot kuçi (o.k.)" else "Лошадиные силы (л.с.)", "%.2f".format(input * 1.35962)),
            ConversionLine(if (isUz) "230 V da tok (cos φ=1)" else "Ток при 230 В (cos φ=1)", if (isUz) "%.2f A".format(input * 1000.0 / 230.0) else "%.2f А".format(input * 1000.0 / 230.0))
        )
        ConverterCategory.PRESSURE -> listOf(
            ConversionLine(if (isUz) "Bar (bar)" else "Бар (bar)", "%.3f".format(input)),
            ConversionLine("PSI", "%.2f".format(input * 14.50377)),
            ConversionLine(if (isUz) "MPa" else "МПа (MPa)", "%.4f".format(input * 0.1)),
            ConversionLine(if (isUz) "kPa" else "кПа (kPa)", "%.1f".format(input * 100.0)),
            ConversionLine(if (isUz) "atm" else "атм (atm)", "%.3f".format(input * 0.986923))
        )
        ConverterCategory.AREA -> listOf(
            ConversionLine(if (isUz) "Kvadrat metr (m²)" else "Квадратные метры (м²)", "%.2f".format(input)),
            ConversionLine(if (isUz) "Sotix" else "Сотки", "%.4f".format(input / 100.0)),
            ConversionLine(if (isUz) "Gektar (ga)" else "Гектары (га)", "%.5f".format(input / 10000.0)),
            ConversionLine(if (isUz) "Kv. fut (ft²)" else "Кв. футы (ft²)", "%.2f".format(input * 10.76391))
        )
        ConverterCategory.TEMP -> listOf(
            ConversionLine(if (isUz) "Selsiy (°C)" else "Цельсий (°C)", "%.1f".format(input)),
            ConversionLine(if (isUz) "Farengeyt (°F)" else "Фаренгейт (°F)", "%.1f".format(input * 9.0 / 5.0 + 32.0)),
            ConversionLine(if (isUz) "Kelvin (K)" else "Кельвин (K)", "%.2f".format(input + 273.15))
        )
    }
}
