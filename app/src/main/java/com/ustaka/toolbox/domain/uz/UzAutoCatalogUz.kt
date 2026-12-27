package com.ustaka.toolbox.domain.uz

import com.ustaka.toolbox.domain.UzAutoModel

/**
 * 100% UzAuto Motors / GM Uzbekistan / Chevrolet lineup (2009–2025) technical reference
 * in reformed Uzbek (Ğ Ö Ş Ç).
 */
object UzAutoCatalogUz {
    val hardwareNote = "Skaner böyiça muhim: 2010–2025 yillardagi 16-pin OBD-II (CAN 500k) modellari oddiy ELM327 v1.5 bilan dvigatel böyiça (Mode 01/03/04) a’lo öqiladi. Eski Matiz / Damas / Nexia (12-pin ALDL) uçun perexodnik/K-Line, ABS/SRS/TCM/BCM bloklari uçun esa GM dasturlari (GDS2 / MDI / Launch) kerak."

    val models: List<UzAutoModel> = listOf(
        UzAutoModel(
            id = "cobalt",
            name = "Chevrolet Cobalt",
            years = "2012–2025",
            engines = "1.5L B15D2 (DOHC, zanjir, 106 o.k., benzin/metan GBO)",
            ecu = "ACDelco E83 / Delphi MT60",
            obdLocation = "Rul ustuni ostida çapda (16-pin OBD-II, oçiq joy)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ELM327 da ATSP6 buyruği",
            elmCompatible = true,
            commonIssues = listOf(
                "P0171 / P0172 — kambağal/boy aralaşma (köpinça metan/propan GBO yoki kiriş prokladkasidan havo sörilişi)",
                "P0300–P0304 — öt oldiriş ötkazib yuboriş (modul, şamlar, gazda oraliq 0.7–0.8 mm)",
                "P0128 — termostat oçiq qolib ketgan (sovutiş suyuqligi qizimaydi, sarf yuqori)",
                "P0420 — katalizator samaradorligi past",
                "P0506 / P0507 — salt yuriş oborotlari öynaşi (drossel tozalaş va adaptatsiya)"
            ),
            fuseQuickNotes = listOf(
                "Salon bloki (ruldan çapda): F10 (prikurivatel 15A), F19 (priborka), F23 (OBD-II 7.5A)",
                "Kapot ostida: yonilği nasosi 15A/20A, sovutiş ventilyatori 30A/40A, starter 30A, öt oldiriş relesi"
            )
        ),
        UzAutoModel(
            id = "gentra_lacetti",
            name = "Chevrolet Lacetti / Gentra",
            years = "2009–2024",
            engines = "1.6L F16D3 / 1.8L F18D3 (Lacetti) • 1.5L B15D2 (Gentra)",
            ecu = "Sirius D42 (F16D3/F18D3) • Delphi MT60 (Gentra B15D2)",
            obdLocation = "Rul ustuni ostida çapda (16-pin OBD-II)",
            protocolHint = "Lacetti: KWP2000 (ATSP5) • Gentra: CAN 11bit 500k (ATSP6)",
            elmCompatible = true,
            commonIssues = listOf(
                "P0171 / P0131 / P0135 — kambağal aralaşma, lyambda-zond 1 (köpinça isitgiçi uziladi)",
                "P0300–P0304 — öt oldiriş ötkazib yuboriş (F16D3 da simlar/katuşka, B15D2 da modul)",
                "P0401 / P0404 — EGR klapani (Lacetti F16D3 da qurum bilan yopişadi)",
                "P0505 / P0507 — salt yuriş regulyatori / drossel (gaz taşlaganda silkinadi)",
                "P0106 — MAP absolyut bosim datçigi (havo sörilişi)"
            ),
            fuseQuickNotes = listOf(
                "Salonda (panel çap çeti): Ef17 (OBD diagnostika raz’yomi), F14 (prikurivatel 15A), F16 (audio)",
                "Kapot ostida: Ef4 (EBU), Ef19 (benzonasos 15A), ventilyator relesi (1/2 tezlik)"
            )
        ),
        UzAutoModel(
            id = "spark",
            name = "Chevrolet Spark (M300)",
            years = "2010–2022",
            engines = "1.0L B10D1 / 1.25L B12D1 (DOHC, zanjir)",
            ecu = "Continental SIM2K-D51 / Delphi MT80",
            obdLocation = "Rul ustuni ostida çapda (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0300–P0304 — öt oldiriş ötkazib yuboriş (şam izolyatori yoriği, katuşka, GBO oraliği)",
                "P0171 — kambağal aralaşma (kiriş gofrasidan havo sörilişi — Spark ning asosiy kasalligi!)",
                "P0135 / P0141 — lyambda-zond 1/2 isitgiçi uzilgan",
                "P0128 — termostat oçiq qolgan (plastik korpus köpinça oqadi)",
                "P0700 / P0717 — AKPP oborot datçigi (4AT)"
            ),
            fuseQuickNotes = listOf(
                "Salonda (rul ostida): F2 (OBD-II 7.5A), F15 (prikurivatel 15A), F20 (oyna kötargiçlar)",
                "Kapot ostida: benzonasos 15A, radiator ventilyatori 30A, asosiy EBU relesi"
            )
        ),
        UzAutoModel(
            id = "nexia3",
            name = "Chevrolet Nexia 3 (Ravon R3)",
            years = "2015–2024",
            engines = "1.5L B15D2 (DOHC, zanjir, 106 o.k.)",
            ecu = "Delphi MT60 / ACDelco E83",
            obdLocation = "Rul ustuni ostida çapda (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0171 / P0172 — GBO (metan/propan) kalibrovkasi, forsunka rezinkasidan havo sörilişi",
                "P0300–P0304 — şamlar va öt oldiriş moduli",
                "P0118 / P0117 — sovutiş suyuqligi harorat datçigi (fişka kontakti yomon)",
                "P0420 — katalizator (>100 ming km yurganda)",
                "P0507 — salt yuriş oborotlari yuqori (drossel kir)"
            ),
            fuseQuickNotes = listOf(
                "Salon (çapda pastda): prikurivatel 15A, OBD-II 7.5A, priborka 10A",
                "Kapot ostida: EBU 15A, benzonasos 15A, ventilyator 30A, konditsioner kompressori 10A"
            )
        ),
        UzAutoModel(
            id = "onix",
            name = "Chevrolet Onix (GEM)",
            years = "2022–2025",
            engines = "1.2L LIH (atmo 90 o.k.) • 1.2T L4H CSS Prime (turbo 132 o.k., 3 sil.)",
            ecu = "Bosch MG1 / ACDelco E90 (CAN)",
            obdLocation = "Torpedo ostida ruldan çapda (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0299 — turbina bosimi kam (1.2T da: interkuler patruboklari, vestgeyt, N75 klapani)",
                "P0011 / P0014 / P0016 — fazoregulyatorlar va OCV klapanlari (qat’iy dexos1 Gen 3 moy!)",
                "P0300–P0303 — öt oldiriş ötkazib yuboriş (AI-92/95 benzin va şamlarga sezgir)",
                "P0171 — kambağal aralaşma (karter ventilyatsiyasi PCV, kiriş patruboki)",
                "U0100 / U0121 — AKB kuçlanişi tuşişi CAN şinasida yolğon xatolar beradi"
            ),
            fuseQuickNotes = listOf(
                "Salon (çapda panel ostida): OBD-II 10A, 12V rozetka 20A, multimedia 15A",
                "Kapot ostida: ventilyator relesi, yonilği nasosi 20A, ABS 30A/40A"
            )
        ),
        UzAutoModel(
            id = "tracker2",
            name = "Chevrolet Tracker 2 (GEM)",
            years = "2021–2025",
            engines = "1.0T L3T / 1.2T L4H CSS Prime (turbo, 3 sil., 6AT)",
            ecu = "Bosch MG1 / ACDelco E90",
            obdLocation = "Rul ostida çapda (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0299 / P0234 — turbina bosimi kam / ortiqça (patruboklar, aktuator)",
                "P0011 / P0014 — GRM fazalari (moy sifati va sathi)",
                "P0300–P0303 — yomon yonilği yoki yeyilgan şamlarda ötkazib yuboriş",
                "P0442 / P0455 — EVAP adsorber klapani",
                "U0101 / U0121 — zaif AKB da aloqa yöqolişi (işga tuşişda <11.8 V)"
            ),
            fuseQuickNotes = listOf(
                "Salon: OBD diagnostika 10A, USB/rozetka 20A, kamera/multimedia 15A",
                "Kapot ostida: dvigatel başqaruv moduli, benzonasos 20A, ventilyator"
            )
        ),
        UzAutoModel(
            id = "malibu2",
            name = "Chevrolet Malibu 2 (E2XX)",
            years = "2017–2025",
            engines = "1.5T LFV • 2.0T LTG • 2.5L LCV (6AT / 9AT)",
            ecu = "ACDelco E80 / E92 / E98",
            obdLocation = "Rul ustuni ostida çapda (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0299 — 1.5T/2.0T turbina bosimi kam (patrubok yoriqlari, klapan, aktuator)",
                "P0171 / P0172 — TNVD, GDI töğridan-töğri purkaş forsunlari, EVAP klapani",
                "P0011 / P0014 / P0016 — fazoregulyatorlar (moy sathi juda muhim)",
                "P0300–P0304 — katuşkalar va şamlar (qat’iy moment va töğri oraliq bilan)",
                "P0606 / U0100 — kuzov massalari va AKB klemmlarini tekşiring"
            ),
            fuseQuickNotes = listOf(
                "Salon (çap qopqoq ostida): OBD-II 10A, prikurivatel 20A, lyuk/örindiqlar",
                "Kapot ostida: yonilği moduli, ventilyator, TNVD/öt oldiriş bloki"
            )
        ),
        UzAutoModel(
            id = "malibu1",
            name = "Chevrolet Malibu 1 (V300)",
            years = "2012–2016",
            engines = "2.4L LE9 / 2.0T LTG (6AT)",
            ecu = "ACDelco E39 / E92",
            obdLocation = "Rul ostida çapda (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0010 / P0011 / P0013 / P0014 — VVT faza klapanlari (2.4L ning tipik kasalligi!)",
                "P0171 / P0420 — kiriş, katalizator, lyambda-zondlar",
                "P0300–P0304 — öt oldiriş katuşkalari",
                "P0700 / P0741 — 6T40/6T45 AKPP gidroblok solenoidlari"
            ),
            fuseQuickNotes = listOf(
                "Salon: prikurivatel 20A, OBD 10A, klimat 10A",
                "Kapot ostida: EBU, benzonasos 20A, radiator ventilyatori"
            )
        ),
        UzAutoModel(
            id = "equinox",
            name = "Chevrolet Equinox",
            years = "2020–2025",
            engines = "2.0T LSY / LTG (9AT, AWD/FWD)",
            ecu = "ACDelco E98 / E99",
            obdLocation = "Rul ustuni ostida çapda (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0299 — nadduv yöqolişi (patruboklar, klapan)",
                "P0442 / P0455 — EVAP tizimi germetikligi (bak qopqoği, klapan)",
                "P0171 / P0172 — GDI töğri purkaş, TNVD, kiriş klapanlarida qurum",
                "P0011 / P0014 — VVT klapanlari"
            ),
            fuseQuickNotes = listOf(
                "Salon: rozetka 20A, OBD 10A, multimedia 15A",
                "Kapot ostida: TNVD, yonilği moduli, ventilyator, ABS"
            )
        ),
        UzAutoModel(
            id = "tracker1",
            name = "Chevrolet Tracker 1 (Gamma II)",
            years = "2018–2020",
            engines = "1.8L F18D4 (atmo, 140 o.k., 5MT / 6AT)",
            ecu = "ACDelco E83",
            obdLocation = "Rul ostida çapda (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0597 / P0599 — elektron termostat isitgiçi (F18D4 da tez-tez işdan çiqadi!)",
                "P0011 / P0014 — faza (VVT) klapanlari va şesternyalari",
                "P0171 — klapan qopqoğidagi karter ventilyatsiyasi (KVKG) membranasi",
                "P0300–P0304 — öt oldiriş moduli (rezina qalpoqça teşilişi)"
            ),
            fuseQuickNotes = listOf(
                "Salon: OBD 7.5A, prikurivatel 20A",
                "Kapot ostida: ventilyator, benzonasos, öt oldiriş relesi"
            )
        ),
        UzAutoModel(
            id = "captiva",
            name = "Chevrolet Captiva (C100 / C140)",
            years = "2009–2018",
            engines = "2.4L LE5 / 3.0L LF1 / 3.2L LU1",
            ecu = "ACDelco E37 / E39 / E83",
            obdLocation = "Rul ostida çapda (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0016 / P0017 / P0008 — GRM zanjiri çözilişi (3.2L va 3.0L ga xos!)",
                "P0171 / P0174 — havo sörilişi, kambağal aralaşma (Bank 1 va 2)",
                "P0300–P0306 — katuşkalar va şamlar (V6 orqa qator)",
                "P0420 / P0430 — Bank 1/2 katalizatorlari",
                "P0700 / P0717 — 6T40/6T45 AKPP datçigi/gidrobloki"
            ),
            fuseQuickNotes = listOf(
                "Salon (çap oyoq tomonda): OBD 10A, prikurivatellar 20A",
                "Kapot ostida: benzonasos 20A, ventilyatorlar 40A, ABS"
            )
        ),
        UzAutoModel(
            id = "orlando",
            name = "Chevrolet Orlando (J309)",
            years = "2013–2018",
            engines = "1.8L F18D4 (141 o.k., 6AT)",
            ecu = "ACDelco E83",
            obdLocation = "Rul ustuni ostida çapda (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0597 / P0598 — boşqariladigan termostat (F18D4 klassikasi)",
                "P0171 — klapan qopqoğidagi KVKG membranasi",
                "P0300–P0304 — öt oldiriş moduli",
                "P0011 / P0014 — fazoregulyatorlar"
            ),
            fuseQuickNotes = listOf(
                "Salon: OBD 7.5A, rozetkalar 20A",
                "Kapot ostida: benzonasos, ventilyatorlar, starter"
            )
        ),
        UzAutoModel(
            id = "epica",
            name = "Chevrolet Epica (V250)",
            years = "2009–2011",
            engines = "2.0L X20D1 / 2.5L X25D1 (qatorli 6-silindr R6)",
            ecu = "Siemens Simtec 76",
            obdLocation = "Rul ostida çapda (16-pin OBD-II)",
            protocolHint = "CAN 500k (ATSP6) yoki KWP2000 (ATSP5)",
            elmCompatible = true,
            commonIssues = listOf(
                "P0300–P0306 — katuşkalar va şamlar (6 silindr)",
                "P0420 / P0430 — tiqilgan katalizatorlar (silindr blokiga xavfli!)",
                "P0171 / P0174 — kirişda havo sörilişi",
                "P0135 / P0155 — lyambda-zond isitgiçlari"
            ),
            fuseQuickNotes = listOf(
                "Salon (panel çeti): OBD, prikurivatel 15A",
                "Kapot ostida: EBU, benzonasos, ventilyatorlar"
            )
        ),
        UzAutoModel(
            id = "traverse_tahoe",
            name = "Chevrolet Traverse / Tahoe",
            years = "2019–2025",
            engines = "3.6L LFY (Traverse) • 5.3L L84 / 6.2L L87 (Tahoe)",
            ecu = "ACDelco E90 / E99",
            obdLocation = "Rul ostida çapda (16-pin OBD-II)",
            protocolHint = "ISO 15765-4 CAN (11 bit, 500 kbaud) — ATSP6",
            elmCompatible = true,
            commonIssues = listOf(
                "P0300–P0308 — öt oldiriş ötkazib yuboriş (katuşkalar, simlar, şamlar)",
                "P0442 / P0455 — EVAP tizimi",
                "P0171 / P0174 — ikkala bank böyiça kambağal aralaşma",
                "P0700 — AKPP umumiy xatosi (çuqur tekşiruv uçun GDS2 kerak)"
            ),
            fuseQuickNotes = listOf(
                "Salon: 12V rozetkalar, multimedia, OBD 10A",
                "Kapot ostida: ventilyatorlar, ABS, starter kuç predoxranitellari"
            )
        ),
        UzAutoModel(
            id = "nexia2",
            name = "Daewoo Nexia 2 (N150)",
            years = "2009–2016",
            engines = "1.5L SOHC A15SMS • 1.6L DOHC F16D3",
            ecu = "Delphi MR-140 (A15SMS) • Sirius D42 (F16D3)",
            obdLocation = "Öngda pastda yölovçi oyog’i yonida (12-pin GM ALDL yoki perexodnik)",
            protocolHint = "K-Line / GM ALDL 8192 baud (oddiy ELM327 16-pin perexodniksiz TUŞMAYDI!)",
            elmCompatible = false,
            commonIssues = listOf(
                "Drossel holat datçigi (DPDZ) va salt yuriş regulyatori (RXX) — oborot öynaydi",
                "Yuqori voltli simlar va katuşka — gaz/benzinda uçta silindrda işlaş",
                "Tezlik datçigi (DSS) — stsepleniyeni bosganda öçib qoladi",
                "Kuzov va dvigatel massalari — priborlarda harorat baland körsatadi"
            ),
            fuseQuickNotes = listOf(
                "Salon bloki (çapda pastda): F1 (priborka), F5 (prikurivatel/soat 15A), F10 (peçka ventilyatori)",
                "Benzonasos relesi (öngda kik-panel ortida) va sovutiş ventilyatori relesi"
            )
        ),
        UzAutoModel(
            id = "matiz_damas_labo",
            name = "Matiz / Damas / Labo",
            years = "2009–2025",
            engines = "0.8L F8CV (Matiz/Damas/Labo) • 1.0L B10S1 (Matiz Best)",
            ecu = "Fenox/Sirius D3/D4 (Euro 2/3) • Delphi MT60 (yangi Euro 4/5 Labo/Damas)",
            obdLocation = "Matiz: bardaçok/yölovçi oyog’ida (12-pin ALDL) • Yangi Euro 4/5: 16-pin OBD-II",
            protocolHint = "12-pin ALDL: K-Line adapter kerak • 16-pin Euro 4/5: KWP2000 (ATSP5) / CAN",
            elmCompatible = false,
            commonIssues = listOf(
                "Tramblyor / optik datçik (Matiz 0.8L) — öt olmaydi yoki issiqda öçadi",
                "RXX va DPDZ — beqaror salt yuriş, tortiş yöqolişi",
                "Öt oldiriş qulfi kontakt guruhi va fara relesi kuyişi (Damas/Labo)",
                "Yangi GBO li Damas/Labo da — P0171 kambağal aralaşma, şamlar va klapan oraliqlari"
            ),
            fuseQuickNotes = listOf(
                "Dvigatel kuç massasi, benzonasos relesi va radiator ventilyator kolodkasini tekşiring",
                "Damas/Labo da köpinça H4 lampa raz’yomi va peçka predoxraniteli eriydi"
            )
        )
    )
}
