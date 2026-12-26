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
    fun convert(category: ConverterCategory, input: Double): List<ConversionLine> = when (category) {
        ConverterCategory.LENGTH -> listOf(
            ConversionLine("Миллиметры (мм)", "%.1f".format(input * 1000.0)),
            ConversionLine("Сантиметры (см)", "%.2f".format(input * 100.0)),
            ConversionLine("Метры (м)", "%.3f".format(input)),
            ConversionLine("Дюймы (in)", "%.2f".format(input * 39.3700787)),
            ConversionLine("Футы (ft)", "%.2f".format(input * 3.2808399))
        )
        ConverterCategory.POWER -> listOf(
            ConversionLine("Ватты (Вт)", "%.0f".format(input * 1000.0)),
            ConversionLine("Киловатты (кВт)", "%.3f".format(input)),
            ConversionLine("BTU/ч (холод)", "%.0f".format(input * 3412.142)),
            ConversionLine("Лошадиные силы (л.с.)", "%.2f".format(input * 1.35962)),
            ConversionLine("Ток при 230 В (cos φ=1)", "%.2f А".format(input * 1000.0 / 230.0))
        )
        ConverterCategory.PRESSURE -> listOf(
            ConversionLine("Бар (bar)", "%.3f".format(input)),
            ConversionLine("PSI", "%.2f".format(input * 14.50377)),
            ConversionLine("МПа (MPa)", "%.4f".format(input * 0.1)),
            ConversionLine("кПа (kPa)", "%.1f".format(input * 100.0)),
            ConversionLine("атм (atm)", "%.3f".format(input * 0.986923))
        )
        ConverterCategory.AREA -> listOf(
            ConversionLine("Квадратные метры (м²)", "%.2f".format(input)),
            ConversionLine("Сотки", "%.4f".format(input / 100.0)),
            ConversionLine("Гектары (га)", "%.5f".format(input / 10000.0)),
            ConversionLine("Кв. футы (ft²)", "%.2f".format(input * 10.76391))
        )
        ConverterCategory.TEMP -> listOf(
            ConversionLine("Цельсий (°C)", "%.1f".format(input)),
            ConversionLine("Фаренгейт (°F)", "%.1f".format(input * 9.0 / 5.0 + 32.0)),
            ConversionLine("Кельвин (K)", "%.2f".format(input + 273.15))
        )
    }
}
