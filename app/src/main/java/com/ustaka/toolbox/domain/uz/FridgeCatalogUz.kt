package com.ustaka.toolbox.domain.uz

import com.ustaka.toolbox.domain.ApplianceBrand
import com.ustaka.toolbox.domain.ApplianceError

/**
 * Refrigerators & freezers offline database in reformed Uzbek (Ğ Ö Ş Ç).
 */
object FridgeCatalogUz {
    val safetyNote = "Ta’mirdan oldin muzlatgiçni 220 V tarmoqdan uzing! Inverter modellarida kondensatorlar 5–10 daqiqa razryadlanadi. R600a freoni yonuvçan — payvandlaş va tizim oçişni shamollatiş bilan bajaring."

    val quickChecks: List<Pair<String, String>> = listOf(
        "Kompressor 2–5 daqiqada şirqillab öçadi" to "PTC rele va tarmoq kuçlanişini tekşiring (<190 V da işlamaydi — stabilizator kerak). Söng kompressor çulğamlarini ölçang.",
        "Muzxona yaxşi muzlatadi, tepasi issiq (No Frost)" to "90% hollarda muz qoplab ketgan (defrost TEN, predoxranitel, datçik yoki ventilyator işlamayapti).",
        "Sabzavot yaçiklari tagida suv yiğiladi" to "Drenaj teşigi tiqilib qolgan. Iliq suv va şprits bilan yuvib oçing.",
        "Tinmay işlaydi, öçmaydi" to "Eşik rezinkasi yomon, kapillyar tiqilgan, freon oqib ketgan yoki harorat datçigi adashyapti."
    )

    val brands: List<ApplianceBrand> = listOf(
        ApplianceBrand(
            id = "fridge_samsung",
            name = "Samsung",
            typesNote = "No Frost / Digital Inverter / Twin Cooling",
            errors = listOf(
                ApplianceError("1E / 5E", "Defrost / isparitel datçigi xatosi", "Muzlatib yuboradi yoki tepasi issiq.", "Datçik uzilişi yoki namlik.", "NTC qarşiligini ölçang (Samsung da 25°C da ~5 kOm) va almaştiring.", "NTC datçik"),
                ApplianceError("2E / 4E", "Sovutiş kamerasi datçigi", "Harorat notöğri.", "Datçik yoki şleyf uzilişi.", "Kontaktlarni va datçikni tekşiring.", "Raz’yom"),
                ApplianceError("21E / 22E", "Ventilyator xatosi", "Havo aylanmaydi, şovqin.", "Muz qoplagan yoki motor kuygan.", "24 soat eriting, 12 V quvvatni tekşiring.", "Ventilyator"),
                ApplianceError("24E / 25E", "Eritiş (Defrost) tizimi xatosi", "Isparitelda qalin muz.", "TEN, termopredoxranitel yoki plata relesi.", "TEN (200–400 Om) va predoxranitelni tekşiring.", "TEN va predoxranitel"),
                ApplianceError("83E / 84E / 85E", "Inverter / kuçlaniş xatosi", "Kompressor yurgizilmaydi.", "Tarmoq sakraşi yoki inverter moduli.", "Stabilizator orqali ulang, 220 V ni tekşiring.", "Tarmoq kuçlanişi")
            )
        ),
        ApplianceBrand(
            id = "fridge_lg",
            name = "LG",
            typesNote = "No Frost / Linear Inverter / DoorCooling+",
            errors = listOf(
                ApplianceError("Er rF / Er FF", "Ventilyator xatosi (sovitgiç / muzxona)", "Zaif sovutiş, şovqin.", "Muz, motor yoki Holl datçigi.", "Eriting, 12 V va aylanishni tekşiring.", "Ventilyator"),
                ApplianceError("Er dH / Er dS", "Eritiş (Defrost) xatosi", "Isparitel muzlagan.", "TEN, predoxranitel, datçik.", "Zanjirni multimetr bilan tekşiring.", "TEN va predoxranitel"),
                ApplianceError("Er rS / Er FS", "Kamera harorat datçigi", "Harorat sakraydi.", "NTC datçigi işdan çiqqan.", "Qarşilikni tekşiring (~10 kOm) va almaştiring.", "NTC raz’yomi"),
                ApplianceError("Er CO", "Platalar orasida aloqa yöq", "Displey javob bermaydi.", "Eşik petlyasidagi sim uzilgan.", "Petlya qopqoğini oçib simlarni tiklang.", "Eşik petlyasi")
            )
        ),
        ApplianceBrand(
            id = "fridge_artel_shivaki",
            name = "Artel / Shivaki",
            typesNote = "HD / HS / Eco / No Frost (Özbekistonda eng köp)",
            errors = listOf(
                ApplianceError("E1 / F1", "Yuqori kamera datçigi", "Tinmay işlaydi yoki issiq.", "NTC uzilişi.", "Datçikni ölçang va almaştiring.", "Datçik"),
                ApplianceError("E2 / F2", "Muzxona datçigi", "Muzxona harorati buzilgan.", "NTC nosoz.", "Almashtiring.", "Muzxona datçigi"),
                ApplianceError("E3 / E4", "Defrost tizimi xatosi", "Muz bosib ketadi.", "TEN, predoxranitel, datçik.", "Eritiş zanjirini va drenajni tekşiring.", "Defrost zanjiri"),
                ApplianceError("E5 / E6", "Displey bilan aloqa yöq", "Ekran öçgan.", "Eşik petlyasida sim uzilgan.", "Simlarni ulang.", "Eşik petlyasi"),
                ApplianceError("Rele şirqillaydi", "Kompressor yurgizilmaydi", "3 sek işlab öçadi.", "Past kuçlaniş, PTC rele yoki klin.", "220 V va releni tekşiring.", "Kuçlaniş va rele")
            )
        ),
        ApplianceBrand(
            id = "fridge_bosch",
            name = "Bosch / Siemens",
            typesNote = "NoFrost / VitaFresh / KGN",
            errors = listOf(
                ApplianceError("E01–E03", "Harorat datçiklari xatosi", "Alarm yonadi.", "NTC datçigi uzilgan.", "Qarşilikni tekşiring va almaştiring.", "NTC"),
                ApplianceError("AL / qizil belgi", "Muzxonada harorat yuqori", "Ogohlantiriş ovozi.", "Eşik oçiq, freon oqişi yoki defrost.", "Rezinka va kondensatorni tekşiring.", "Eşik rezinkasi")
            )
        ),
        ApplianceBrand(
            id = "fridge_indesit",
            name = "Indesit / Hotpoint-Ariston",
            typesNote = "Tomçili va Total No Frost",
            errors = listOf(
                ApplianceError("F01 / A1", "Kompressor relesi / past kuçlaniş", "Sovutmaydi.", "Rele yoki tarmoq.", "220 V va rele blokini tekşiring.", "Rele"),
                ApplianceError("F02 / F03", "Datçik xatosi", "Harorat buzilgan.", "NTC nosoz.", "Ölçang va almaştiring.", "Datçiklar"),
                ApplianceError("F06 / F07", "Defrost xatosi", "Muz bosadi.", "TEN yoki predoxranitel.", "Eritiş qismlarini tekşiring.", "Predoxranitel")
            )
        ),
        ApplianceBrand(
            id = "fridge_beko",
            name = "Beko / Grundig",
            typesNote = "NeoFrost / HarvestFresh",
            errors = listOf(
                ApplianceError("E0–E3", "Kamera / isparitel datçigi", "Qizil (!) belgisi.", "NTC uzilgan.", "Almashtiring.", "NTC"),
                ApplianceError("E4", "Defrost qizdirgiçi", "Muzlagan.", "TEN / predoxranitel.", "Tekşiring va almaştiring.", "TEN")
            )
        ),
        ApplianceBrand(
            id = "fridge_haier",
            name = "Haier",
            typesNote = "Total No Frost / Multi-Door",
            errors = listOf(
                ApplianceError("F1–F3", "NTC datçik xatolari", "Harorat sakraydi.", "Datçik yoki sim.", "Tekşiring va almaştiring.", "Datçiklar"),
                ApplianceError("F4 / F5", "Defrost / ventilyator", "Tepada sovuq yöq.", "TEN yoki ventilyator.", "Ölçang va almaştiring.", "Isparitel")
            )
        ),
        ApplianceBrand(
            id = "fridge_atlant",
            name = "Atlant",
            typesNote = "XM-40xx / XM-44xx",
            errors = listOf(
                ApplianceError("F1–F3", "Datçiklar xatosi", "Kod miltillaydi.", "NTC nosoz.", "Almashtiring.", "NTC"),
                ApplianceError("F4 / F5", "Kuçlaniş <175 V yoki >255 V", "Himoya öçirdi.", "Tarmoq yomon.", "Stabilizator qöying.", "Tarmoq")
            )
        ),
        ApplianceBrand(
            id = "fridge_liebherr",
            name = "Liebherr",
            typesNote = "BioFresh / NoFrost",
            errors = listOf(
                ApplianceError("F0–F5", "Harorat datçiklari", "Alarm ovozi.", "NTC adashgan.", "Original datçik qöying.", "NTC"),
                ApplianceError("FE", "Korpus içida namlik / freon oqişi", "Orqa devor şişgan.", "Isparitel oqişi.", "Usta-xolodilşçik orqali ta’mirlang.", "Orqa devor")
            )
        ),
        ApplianceBrand(
            id = "fridge_hisense",
            name = "Hisense / Gorenje / Midea",
            typesNote = "Total No Frost / Side-by-Side",
            errors = listOf(
                ApplianceError("E1–E3", "NTC datçiklar", "Sovutiş buzilgan.", "Uziliş.", "Almashtiring.", "NTC"),
                ApplianceError("E5 / dF", "Eritiş xatosi", "Muz bosgan.", "TEN/predoxranitel.", "Tekşiring.", "Defrost")
            )
        )
    )
}
