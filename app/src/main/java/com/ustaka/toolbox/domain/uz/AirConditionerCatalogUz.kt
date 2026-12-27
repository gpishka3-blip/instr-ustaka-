package com.ustaka.toolbox.domain.uz

import com.ustaka.toolbox.domain.ApplianceBrand
import com.ustaka.toolbox.domain.ApplianceError

/**
 * Split-system air conditioners offline database in reformed Uzbek (Ğ Ö Ş Ç).
 */
object AirConditionerCatalogUz {
    val safetyNote = "Blokni oçişdan oldin avtomatni öçiring! Inverter platasida 300–350 V DC saqlanadi. R410A / R32 freonlari (R32 yonuvçan!) bilan faqat manometr va vakuum nasos orqali işlang."

    val quickChecks: List<Pair<String, String>> = listOf(
        "Puflaydi, lekin sovutmaydi" to "1) Taşqi blok kompressori işlayaptimi tekşiring; 2) Filtrlarni yuvib tozalang; 3) Ingiçka trubka muzlaganmi va freon bosimi qandayligini köring.",
        "Içki blokdan xonaga suv tomçilaydi" to "Drenaj trubkasi tiqilgan, şlangda qiyalik yöq yoki filtrlar kir bölib isparitel muzlagan.",
        "Ingiçka trubka muzlaydi" to "Freon kam (valtsovkada oqiş!) yoki trassa sinib qolgan. Sababini topmay turib zapravka qilmang.",
        "Taşqi blok işlamayapti" to "On/Off da — puşkovoy kondensator (25–50 mkF). Inverterda — datçik, IPM modul yoki <190 V past kuçlaniş."
    )

    val brands: List<ApplianceBrand> = listOf(
        ApplianceBrand(
            id = "ac_artel_shivaki",
            name = "Artel / Shivaki",
            typesNote = "Shahrisabz / Grand / Inverter (Özbekiston bozorida №1)",
            errors = listOf(
                ApplianceError("E1 / E2", "Içki blok NTC datçigi xatosi", "Sovutiş başlanmaydi.", "Datçik uzilgan yoki oksidlangan.", "Kontaktlarni va NTC qarşiligini (~5/10 kOm) tekşiring.", "Içki datçik"),
                ApplianceError("E3 / E4", "Muzlaşdan himoya / ventilyator xatosi", "Zaif puflaydi yoki öçadi.", "Filtr kir, freon kam, motor/Holl datçigi.", "Filtrlarni yuving, parrakni tekşiring.", "Filtr va ventilyator"),
                ApplianceError("E5 / E6", "Içki va taşqi blok orasida aloqa yöq", "Taşqi blok jim.", "Sim (S/L/N) uzilgan, plata kuygan.", "Klemmlarni va kabelni tekşiring, avtomatni 10 daqiqaga öçiring.", "Aloqa kabeli"),
                ApplianceError("F1–F3", "Taşqi blok datçiklari", "Kompressor töxtaydi.", "Truba/köça datçigi uzilgan.", "Taşqi platada datçiklarni tekşiring.", "Taşqi datçiklar"),
                ApplianceError("P0 / P1 / P4", "IPM / kuçlaniş / ortiqça yuklama", "30 sek işlab töxtaydi.", "Past kuçlaniş, taşqi radiator kir.", "220 V ni ölçang, taşqi blokni yuving.", "Kuçlaniş va radiator")
            )
        ),
        ApplianceBrand(
            id = "ac_gree",
            name = "Gree",
            typesNote = "Bora / Pular / G-Tech / Inverter",
            errors = listOf(
                ApplianceError("E1", "Tizimda yuqori bosim", "Issiqda öçadi.", "Taşqi blok kir, ventilyator töxtagan.", "Radiatorni yuvib tozalang.", "Taşqi radiator"),
                ApplianceError("E2", "Isparitel muzlaşi", "Içki blok töxtaydi.", "Filtr kir yoki freon kam.", "Filtrlarni yuving, bosimni tekşiring.", "Filtrlar"),
                ApplianceError("E4", "Kompressor qizib ketişi", "5–15 daqiqada öçadi.", "Freon oqişi, taşqi blok kir.", "Valtsovka va bosimni tekşiring.", "Bosim"),
                ApplianceError("E5", "Tok ortiqçaligi / past kuçlaniş", "Starda öçadi.", "Tarmoq <190 V, kondensator.", "Kuçlaniş va puşkovoy kondensatorni tekşiring.", "Tarmoq"),
                ApplianceError("E6", "Bloklar orasida aloqa xatosi", "6 marta miltillaydi.", "Kabel yoki predoxranitel.", "Simni va predoxranitelni tekşiring.", "Kabel"),
                ApplianceError("H6", "Içki ventilyator aylanmayapti", "30 sek da öçadi.", "Motor, Holl datçigi yoki 1.5–2 mkF kondensator.", "Kondensatorni almaştiring.", "Içki ventilyator"),
                ApplianceError("F0", "Freon oqişi", "Sovutmaydi.", "Oqiş joyi bor.", "Azot bilan tekşiring, vakuumlang va tarozida zapravka qiling.", "Valtsovkalar")
            )
        ),
        ApplianceBrand(
            id = "ac_midea",
            name = "Midea",
            typesNote = "Mission / Forest / Blanc / Inverter",
            errors = listOf(
                ApplianceError("E1", "Aloqa xatosi", "Taşqi blok işlamaydi.", "1(L), 2(N), S simlari.", "Klemmlarni tekşiring.", "Kabel"),
                ApplianceError("E3", "Içki ventilyator tezligi", "Puflamaydi.", "Motor/Holl datçigi.", "Quvvat va aylanishni tekşiring.", "Ventilyator"),
                ApplianceError("E4 / E5", "NTC datçiklar", "Notöğri işlaydi.", "Uziliş.", "Almashtiring.", "Datçiklar"),
                ApplianceError("EC", "Freon oqişi", "Sovutmaydi.", "Tizimda gaz kam.", "Oqişni topib zapravka qiling.", "Trassa"),
                ApplianceError("P0 / P1", "IPM / kuçlaniş", "Inverter işlamaydi.", "Tarmoq sakraşi.", "220 V va platani tekşiring.", "Plata")
            )
        ),
        ApplianceBrand(
            id = "ac_aux_ballu",
            name = "AUX / Ballu",
            typesNote = "On/Off va Inverter",
            errors = listOf(
                ApplianceError("E1–E3", "NTC datçik xatolari", "Kod miltillaydi.", "Kontakt/datçik.", "Tekşiring.", "Datçiklar"),
                ApplianceError("E4 / E5", "Ventilyator / aloqa xatosi", "İşlamaydi.", "Kabel yoki motor.", "Tekşiring.", "Kabel"),
                ApplianceError("DF", "Muz eritiş rejimi (BUZILIŞ EMAS!)", "Qişda issiqlikda 5–10 daqiqa jim bölib qoladi.", "Ştatli rejim.", "Mijozga tuşuntiring — 5–10 daqiqa kuting.", "Ştatli rejim")
            )
        ),
        ApplianceBrand(
            id = "ac_samsung",
            name = "Samsung",
            typesNote = "WindFree / AR / Triangle Inverter",
            errors = listOf(
                ApplianceError("E1 01 / E1 02", "Aloqa xatosi", "Taşqi blok javob bermaydi.", "F1/F2 simlari.", "Klemmlarni tekşiring.", "F1/F2"),
                ApplianceError("E1 21 / E1 22", "NTC datçiklar", "Harorat notöğri.", "Uziliş.", "Almashtiring.", "Datçiklar"),
                ApplianceError("E4 64 / E4 68", "IPM / kompressor ortiqça tok", "Öçadi.", "Kir radiator / tarmoq.", "Yuving va 220 V ni tekşiring.", "Plata"),
                ApplianceError("E5 54", "Freon oqişi", "Sovutmaydi.", "Gaz kam.", "Oqişni topib zapravka qiling.", "Valtsovka")
            )
        ),
        ApplianceBrand(
            id = "ac_lg",
            name = "LG",
            typesNote = "Dual Inverter / Artcool",
            errors = listOf(
                ApplianceError("CH01 / CH02", "Içki NTC datçiklar", "Miltillaydi.", "Uziliş.", "Almashtiring.", "Datçik"),
                ApplianceError("CH05", "Aloqa xatosi", "Taşqi blok töxtagan.", "Sim/plata.", "Kabelni tekşiring.", "Kabel"),
                ApplianceError("CH10", "Içki ventilyator", "Zaif oqim.", "Motor/kir.", "Tozalang va tekşiring.", "Ventilyator"),
                ApplianceError("CH21 / CH23", "Tok / DC kuçlaniş", "Starda öçadi.", "Tarmoq / inverter.", "Tekşiring.", "Plata"),
                ApplianceError("CH38", "Freon kam", "Sovutmayapti.", "Oqiş.", "Zapravka qiling.", "Trassa")
            )
        ),
        ApplianceBrand(
            id = "ac_haier",
            name = "Haier",
            typesNote = "Tundra / Coral / Flexis Inverter",
            errors = listOf(
                ApplianceError("E1 / E2", "NTC datçiklar", "Töxtaydi.", "Uziliş.", "Almashtiring.", "Datçik"),
                ApplianceError("E7", "Aloqa xatosi", "7 marta miltillaydi.", "Kabel/predoxranitel.", "Tekşiring.", "Kabel"),
                ApplianceError("E14", "Içki ventilyator", "Puflamaydi.", "Motor/kondensator.", "Tekşiring.", "Ventilyator")
            )
        ),
        ApplianceBrand(
            id = "ac_daikin",
            name = "Daikin",
            typesNote = "Sensira / Perfera / Stylish",
            errors = listOf(
                ApplianceError("U4", "Aloqa xatosi", "İşlamaydi.", "Kabel/plata.", "Tekşiring.", "Kabel"),
                ApplianceError("U0", "Freon kam", "Sovutmaydi.", "Oqiş.", "Tekşiring va zapravka qiling.", "Bosim"),
                ApplianceError("A6", "Içki ventilyator", "Töxtaydi.", "Motor.", "Tekşiring.", "Ventilyator"),
                ApplianceError("L5", "Inverter tok oşişi", "Kompressor öçadi.", "IPM / kompressor.", "Tekşiring.", "IPM")
            )
        ),
        ApplianceBrand(
            id = "ac_hisense_tcl",
            name = "Hisense / TCL",
            typesNote = "Fresh Master / Gentle Breeze",
            errors = listOf(
                ApplianceError("E1 / E2", "NTC datçiklar", "Xato.", "Uziliş.", "Almashtiring.", "Datçik"),
                ApplianceError("E7", "Aloqa yöq", "Taşqi blok jim.", "Kabel.", "Tekşiring.", "Kabel"),
                ApplianceError("E8", "Qizib ketiş / tok", "Issiqda öçadi.", "Kir radiator.", "Yuving.", "Taşqi blok")
            )
        ),
        ApplianceBrand(
            id = "ac_toshiba_mitsubishi",
            name = "Toshiba / Mitsubishi Electric",
            typesNote = "Seiya / Shorai / MSZ-AP",
            errors = listOf(
                ApplianceError("01 / E1 (P6)", "Aloqa / datçik", "Timer miltillaydi.", "Kabel / NTC.", "Tekşiring.", "Aloqa"),
                ApplianceError("03 / E6", "Freon kam / qizib ketiş", "Zaif sovuq.", "Oqiş.", "Tekşiring.", "Bosim"),
                ApplianceError("04 / P8", "IPM / DC quvvat", "Kompressor işlamaydi.", "Plata / tarmoq.", "Tekşiring.", "Plata")
            )
        )
    )
}
