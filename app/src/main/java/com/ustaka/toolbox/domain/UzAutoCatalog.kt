package com.ustaka.toolbox.domain

/**
 * 100% UzAuto Motors / GM Uzbekistan / Chevrolet lineup (2009–2025) technical reference:
 * engines, ECU types, OBD-II connector location, ELM327 protocol hints, common faults/DTCs
 * (including CNG/LPG ГБО specifics), and fuse/relay cheat sheets.
 */
data class UzAutoModel(
    val id: String,
    val name: String,
    val years: String,
    val engines: String,
    val ecu: String,
    val obdLocation: String,
    val protocolHint: String,
    val elmCompatible: Boolean,
    val commonIssues: List<String>,
    val fuseQuickNotes: List<String>
)

object UzAutoCatalog {
    val hardwareNote = "Важно по сканеру: модели 2010–2025 с 16-pin OBD-II (CAN 500k) отлично читаются обычным ELM327 v1.5 по двигателю (Mode 01/03/04). Ранние Matiz / Damas / Nexia (12-pin ALDL) требуют переходник/K-Line, а блоки ABS/SRS/TCM/BCM — GM-программы (GDS2 / MDI / Launch)."

    val models: List<UzAutoModel> = listOf(
        UzAutoModel(
            id = "cobalt",
            name = "Chevrolet Cobalt",
            years = "2012–2025",
            engines = "1.5L B15D2 (DOHC, цепь, 106 л.с., бензин/метан ГБО)",
            ecu = "ACDelco E83 / Delphi MT60",
            obdLocation = "Слева под рулевой колонкой (16-pin OBD-II, открытый доступ)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — в ELM327 команда ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0171 / P0172 — бедная/богатая смесь (часто на метане/пропане ГБО или подсос через прокладки впуска)",
                "P0300–P0304 — пропуски зажигания (модуль зажигания, свечи, зазор на газу 0.7–0.8 мм)",
                "P0128 — термостат завис открытым (недогрев ОЖ, высокий расход)",
                "P0420 — низкая эффективность катализатора",
                "P0506 / P0507 — плавающие обороты ХХ (чистка и адаптация дросселя)"
            ),
            fuseQuickNotes = listOf(
                "Блок в салоне (слева от руля): F10 (прикуриватель 15A), F19 (приборка), F23 (OBD-II 7.5A)",
                "Под капотом: топливный насос 15A/20A, вентилятор охлаждения 30A/40A, стартер 30A, реле зажигания"
            )
        ),
        UzAutoModel(
            id = "gentra_lacetti",
            name = "Chevrolet Lacetti / Gentra",
            years = "2009–2024",
            engines = "1.6L F16D3 / 1.8L F18D3 (Lacetti) • 1.5L B15D2 (Gentra)",
            ecu = "Sirius D42 (F16D3/F18D3) • Delphi MT60 (Gentra B15D2)",
            obdLocation = "Под рулевой колонкой слева (16-pin OBD-II)",
            protocolHint = "Lacetti: KWP2000 (ATSP5) • Gentra: CAN 11bit 500k (ATSP6)",
            elmCompatible = true,
            commonIssues = listOf(
                "P0171 / P0131 / P0135 — бедная смесь, лямбда-зонд 1 (часто обрыв подогревателя)",
                "P0300–P0304 — пропуски (бронепровода/катушка на F16D3, модуль на B15D2)",
                "P0401 / P0404 — клапан EGR (на Lacetti F16D3 закисает нагаром)",
                "P0505 / P0507 — регулятор ХХ / дроссель (дёргается при сбросе газа)",
                "P0106 — датчик абсолютного давления MAP (подсос воздуха)"
            ),
            fuseQuickNotes = listOf(
                "В салоне (торец панели слева): Ef17 (диагностический разъём OBD), F14 (прикуриватель 15A), F16 (аудио)",
                "Под капотом: Ef4 (ЭБУ), Ef19 (бензонасос 15A), реле вентилятора (1/2 скорость)"
            )
        ),
        UzAutoModel(
            id = "spark",
            name = "Chevrolet Spark (M300)",
            years = "2010–2022",
            engines = "1.0L B10D1 / 1.25L B12D1 (DOHC, цепь)",
            ecu = "Continental SIM2K-D51 / Delphi MT80",
            obdLocation = "Под рулевой колонкой слева (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0300–P0304 — пропуски (трещины изоляторов свечей, катушка, зазор на ГБО)",
                "P0171 — бедная смесь (подсос через гофру впуска — частая болезнь Spark!)",
                "P0135 / P0141 — обрыв нагревателя лямбда-зонда 1/2",
                "P0128 — термостат открыт (пластиковый корпус часто течёт)",
                "P0700 / P0717 — датчик оборотов АКПП (4AT)"
            ),
            fuseQuickNotes = listOf(
                "В салоне (под рулём): F2 (OBD-II 7.5A), F15 (прикуриватель 15A), F20 (стеклоподъёмники)",
                "Под капотом: бензонасос 15A, вентилятор радиатора 30A, главное реле ЭБУ"
            )
        ),
        UzAutoModel(
            id = "nexia3",
            name = "Chevrolet Nexia 3 (Ravon R3)",
            years = "2015–2024",
            engines = "1.5L B15D2 (DOHC, цепь, 106 л.с.)",
            ecu = "Delphi MT60 / ACDelco E83",
            obdLocation = "Слева под рулевой колонкой (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0171 / P0172 — калибровка ГБО (метан/пропан), подсос через уплотнения форсунок",
                "P0300–P0304 — свечи и модуль зажигания",
                "P0118 / P0117 — датчик температуры ОЖ (плохой контакт фишки)",
                "P0420 — катализатор (пробег >100 тыс. км)",
                "P0507 — завышенные обороты ХХ (грязь в дросселе)"
            ),
            fuseQuickNotes = listOf(
                "Салон (слева внизу): прикуриватель 15A, OBD-II 7.5A, панель приборов 10A",
                "Под капотом: ЭБУ 15A, бензонасос 15A, вентилятор 30A, компрессор кондиционера 10A"
            )
        ),
        UzAutoModel(
            id = "onix",
            name = "Chevrolet Onix (GEM)",
            years = "2022–2025",
            engines = "1.2L LIH (атмо 90 л.с.) • 1.2T L4H CSS Prime (турбо 132 л.с., 3 цил.)",
            ecu = "Bosch MG1 / ACDelco E90 (CAN)",
            obdLocation = "Под торпедо слева от руля (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0299 — недодув турбины (на 1.2T: патрубки интеркулера, вестгейт, клапан N75)",
                "P0011 / P0014 / P0016 — фазорегуляторы и клапаны OCV (строго масло dexos1 Gen 3!)",
                "P0300–P0303 — пропуски зажигания (чувствителен к бензину АИ-92/95 и свечам)",
                "P0171 — бедная смесь (вентиляция картера PCV, патрубок впуска)",
                "U0100 / U0121 — просадка АКБ вызывает ложные ошибки шины CAN"
            ),
            fuseQuickNotes = listOf(
                "Салон (слева под панелью): OBD-II 10A, розетка 12V 20A, мультимедиа 15A",
                "Под капотом: реле вентилятора, топливный насос 20A, ABS 30A/40A"
            )
        ),
        UzAutoModel(
            id = "tracker2",
            name = "Chevrolet Tracker 2 (GEM)",
            years = "2021–2025",
            engines = "1.0T L3T / 1.2T L4H CSS Prime (турбо, 3 цил., 6AT)",
            ecu = "Bosch MG1 / ACDelco E90",
            obdLocation = "Под рулём слева (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0299 / P0234 — недодув / передув турбины (патрубки, актуатор)",
                "P0011 / P0014 — фазы ГРМ (качество и уровень масла)",
                "P0300–P0303 — пропуски на плохом топливе или уставших свечах",
                "P0442 / P0455 — клапан продувки адсорбера EVAP",
                "U0101 / U0121 — потеря связи при слабой АКБ (<11.8 В на пуске)"
            ),
            fuseQuickNotes = listOf(
                "Салон: диагностика OBD 10A, USB/розетка 20A, камера/мультимедиа 15A",
                "Под капотом: модуль управления двигателем, бензонасос 20A, вентилятор"
            )
        ),
        UzAutoModel(
            id = "malibu2",
            name = "Chevrolet Malibu 2 (E2XX)",
            years = "2017–2025",
            engines = "1.5T LFV • 2.0T LTG • 2.5L LCV (6AT / 9AT)",
            ecu = "ACDelco E80 / E92 / E98",
            obdLocation = "Слева под рулевой колонкой (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0299 — недодув турбины 1.5T/2.0T (трещины патрубков, клапан сброса, актуатор)",
                "P0171 / P0172 — ТНВД, форсунки прямого впрыска GDI, клапан EVAP",
                "P0011 / P0014 / P0016 — фазорегуляторы (критичен уровень масла)",
                "P0300–P0304 — катушки и свечи (строго под момент и правильный зазор)",
                "P0606 / U0100 — проверка масс кузова и клемм АКБ"
            ),
            fuseQuickNotes = listOf(
                "Салон (под крышкой слева): OBD-II 10A, прикуриватель 20A, люк/сиденья",
                "Под капотом: топливный модуль, вентилятор, блок ТНВД/зажигания"
            )
        ),
        UzAutoModel(
            id = "malibu1",
            name = "Chevrolet Malibu 1 (V300)",
            years = "2012–2016",
            engines = "2.4L LE9 / 2.0T LTG (6AT)",
            ecu = "ACDelco E39 / E92",
            obdLocation = "Слева под рулём (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0010 / P0011 / P0013 / P0014 — электромагнитные клапаны фаз VVT (типичная болезнь 2.4L!)",
                "P0171 / P0420 — впуск, катализатор, лямбда-зонды",
                "P0300–P0304 — катушки зажигания",
                "P0700 / P0741 — соленоиды гидроблока АКПП 6T40/6T45"
            ),
            fuseQuickNotes = listOf(
                "Салон: прикуриватель 20A, OBD 10A, климат 10A",
                "Под капотом: ЭБУ, бензонасос 20A, вентилятор радиатора"
            )
        ),
        UzAutoModel(
            id = "equinox",
            name = "Chevrolet Equinox",
            years = "2020–2025",
            engines = "2.0T LSY / LTG (9AT, AWD/FWD)",
            ecu = "ACDelco E98 / E99",
            obdLocation = "Под рулевой колонкой слева (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0299 — потеря наддува (патрубки, перепускной клапан)",
                "P0442 / P0455 — герметичность системы EVAP (крышка бака, клапан)",
                "P0171 / P0172 — прямого впрыска GDI, ТНВД, нагар на впускных клапанах",
                "P0011 / P0014 — клапаны VVT"
            ),
            fuseQuickNotes = listOf(
                "Салон: розетка 20A, OBD 10A, мультимедиа 15A",
                "Под капотом: ТНВД, топливный модуль, вентилятор, ABS"
            )
        ),
        UzAutoModel(
            id = "tracker1",
            name = "Chevrolet Tracker 1 (Gamma II)",
            years = "2018–2020",
            engines = "1.8L F18D4 (атмо, 140 л.с., 5MT / 6AT)",
            ecu = "ACDelco E83",
            obdLocation = "Под рулём слева (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0597 / P0599 — нагреватель электронного термостата (часто уходит на F18D4!)",
                "P0011 / P0014 — клапаны и шестерни фаз (VVT)",
                "P0171 — мембрана клапана вентиляции картера (КВКГ) в клапанной крышке",
                "P0300–P0304 — модуль зажигания (пробой резинок колпачков)"
            ),
            fuseQuickNotes = listOf(
                "Салон: OBD 7.5A, прикуриватель 20A",
                "Под капотом: вентилятор, бензонасос, реле зажигания"
            )
        ),
        UzAutoModel(
            id = "captiva",
            name = "Chevrolet Captiva (C100 / C140)",
            years = "2009–2018",
            engines = "2.4L LE5 / 3.0L LF1 / 3.2L LU1",
            ecu = "ACDelco E37 / E39 / E83",
            obdLocation = "Под рулём слева (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0016 / P0017 / P0008 — растяжение цепей ГРМ (характерно для 3.2L и 3.0L!)",
                "P0171 / P0174 — подсос воздуха, бедная смесь (Банк 1 и 2)",
                "P0300–P0306 — катушки и свечи (задний ряд V6)",
                "P0420 / P0430 — катализаторы Банк 1/2",
                "P0700 / P0717 — датчик/гидроблок АКПП 6T40/6T45"
            ),
            fuseQuickNotes = listOf(
                "Салон (слева в ногах): OBD 10A, прикуриватели 20A",
                "Под капотом: бензонасос 20A, вентиляторы 40A, ABS"
            )
        ),
        UzAutoModel(
            id = "orlando",
            name = "Chevrolet Orlando (J309)",
            years = "2013–2018",
            engines = "1.8L F18D4 (141 л.с., 6AT)",
            ecu = "ACDelco E83",
            obdLocation = "Слева под рулевой колонкой (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0597 / P0598 — управляемый термостат (классика F18D4)",
                "P0171 — мембрана КВКГ в клапанной крышке",
                "P0300–P0304 — модуль зажигания",
                "P0011 / P0014 — фазорегуляторы"
            ),
            fuseQuickNotes = listOf(
                "Салон: OBD 7.5A, розетки 20A",
                "Под капотом: бензонасос, вентиляторы, стартер"
            )
        ),
        UzAutoModel(
            id = "epica",
            name = "Chevrolet Epica (V250)",
            years = "2009–2011",
            engines = "2.0L X20D1 / 2.5L X25D1 (рядная шестёрка R6)",
            ecu = "Siemens Simtec 76",
            obdLocation = "Слева под рулём (16-pin OBD-II)",
            protocolHint = "CAN 500k (ATSP6) или KWP2000 (ATSP5)",
            elmCompatible = true,
            commonIssues = listOf(
                "P0300–P0306 — катушки и свечи (6 цилиндров)",
                "P0420 / P0430 — забитые катализаторы (опасно для блока цилиндров!)",
                "P0171 / P0174 — подсос воздуха во впуске",
                "P0135 / P0155 — нагреватели лямбда-зондов"
            ),
            fuseQuickNotes = listOf(
                "Салон (торец панели): OBD, прикуриватель 15A",
                "Под капотом: ЭБУ, бензонасос, вентиляторы"
            )
        ),
        UzAutoModel(
            id = "traverse_tahoe",
            name = "Chevrolet Traverse / Tahoe",
            years = "2019–2025",
            engines = "3.6L LFY (Traverse) • 5.3L L84 / 6.2L L87 (Tahoe)",
            ecu = "ACDelco E90 / E99",
            obdLocation = "Под рулём слева (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0300–P0308 — пропуски зажигания (катушки, провода, свечи)",
                "P0442 / P0455 — система EVAP",
                "P0171 / P0174 — бедная смесь по двум банкам",
                "P0700 — общая ошибка АКПП (для глубокой проверки нужен GDS2)"
            ),
            fuseQuickNotes = listOf(
                "Салон: розетки 12V, мультимедиа, OBD 10A",
                "Под капотом: силовые предохранители вентиляторов, ABS, стартера"
            )
        ),
        UzAutoModel(
            id = "nexia2",
            name = "Daewoo Nexia 2 (N150)",
            years = "2009–2016",
            engines = "1.5L SOHC A15SMS • 1.6L DOHC F16D3",
            ecu = "Delphi MR-140 (A15SMS) • Sirius D42 (F16D3)",
            obdLocation = "Справа внизу у ног пассажира (12-pin GM ALDL или переходник)",
            protocolHint = "K-Line / GM ALDL 8192 baud (обычный ELM327 16-pin НЕ подойдёт без переходника/K-Line!)",
            elmCompatible = false,
            commonIssues = listOf(
                "Датчик положения дросселя (ДПДЗ) и регулятор ХХ (РХХ) — плавают обороты",
                "Высоковольтные провода и катушка — троение на газу/бензине",
                "Датчик скорости (ДСС) — глохнет при нажатии сцепления",
                "Массы на кузове и двигателе — завышенная температура на приборке"
            ),
            fuseQuickNotes = listOf(
                "Блок в салоне (слева внизу): F1 (приборка), F5 (прикуриватель/часы 15A), F10 (вентилятор печки)",
                "Реле бензонасоса (справа за кик-панелью) и реле вентилятора охлаждения"
            )
        ),
        UzAutoModel(
            id = "matiz_damas_labo",
            name = "Matiz / Damas / Labo",
            years = "2009–2025",
            engines = "0.8L F8CV (Matiz/Damas/Labo) • 1.0L B10S1 (Matiz Best)",
            ecu = "Fenox/Sirius D3/D4 (Euro 2/3) • Delphi MT60 (новые Euro 4/5 Labo/Damas)",
            obdLocation = "Matiz: у бардачка/ног пассажира (12-pin ALDL) • Новые Euro 4/5: 16-pin OBD-II",
            protocolHint = "12-pin ALDL: нужен K-Line адаптер • 16-pin Euro 4/5: KWP2000 (ATSP5) / CAN",
            elmCompatible = false,
            commonIssues = listOf(
                "Трамблёр / оптический датчик (Matiz 0.8L) — не заводится или глохнет на горячую",
                "РХХ и ДПДЗ — нестабильный холостой ход, провалы",
                "Подгорает контактная группа замка зажигания и реле фар (Damas/Labo)",
                "На новых Damas/Labo с ГБО — P0171 бедная смесь, свечи и зазоры клапанов"
            ),
            fuseQuickNotes = listOf(
                "Проверяй силовую массу двигателя, реле бензонасоса и колодку вентилятора радиатора",
                "На Damas/Labo часто плавится разъём ламп H4 и предохранитель печки"
            )
        )
    )
}
