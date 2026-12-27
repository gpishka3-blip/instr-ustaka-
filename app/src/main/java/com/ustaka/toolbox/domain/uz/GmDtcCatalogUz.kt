package com.ustaka.toolbox.domain.uz

/**
 * Full UzAuto Motors / Chevrolet / GM DTC dictionary in the new reformed Uzbek Latin alphabet:
 * Gʻ/gʻ -> Ğ/ğ, Oʻ/oʻ -> Ö/ö, Sh/sh -> Ş/ş, Ch/ch -> Ç/ç
 */
object GmDtcCatalogUz {
    val descriptions: Map<String, String> = mapOf(
        // Turbo, VVT, Timing (Onix, Tracker 2, Malibu 2, Equinox, Captiva)
        "P0008" to "GRM zanjiri çözilişi / vallar mos kelmasligi (Captiva 3.0/3.2 da köp uçraydi)",
        "P0010" to "Kiriş fazaregulyatori klapani (Bank 1): zanjir nosozligi",
        "P0011" to "Kiriş fazaregulyatori (Bank 1): vaqtidan oldin suriliş (moy / OCV klapan)",
        "P0013" to "Çiqiş fazaregulyatori klapani (Bank 1): zanjir nosozligi",
        "P0014" to "Çiqiş fazaregulyatori (Bank 1): vaqtidan oldin suriliş (moy / OCV klapan)",
        "P0016" to "Tirsakli va kiriş taqsimlaç val datçiklari mos kelmasligi (GRM belgilari)",
        "P0017" to "Tirsakli va çiqiş taqsimlaç val datçiklari mos kelmasligi (GRM belgilari)",

        // Fuel & Air (petrol & CNG/LPG GBO)
        "P0101" to "Havo sarfi datçigi (MAF): signal me’yordan taşqarida",
        "P0102" to "MAF datçigi: past signal darajasi",
        "P0103" to "MAF datçigi: yuqori signal darajasi",
        "P0105" to "Kiriş bosimi datçigi (MAP): zanjir nosozligi",
        "P0106" to "MAP datçigi: signal diapazondan taşqarida / havo sörilişi",
        "P0107" to "MAP datçigi: past signal",
        "P0108" to "MAP datçigi: yuqori signal",
        "P0110" to "Kiriş havosi harorati datçigi (IAT): zanjir nosozligi",
        "P0112" to "IAT: past kuçlaniş (qisqa tutaşuv ehtimoli)",
        "P0113" to "IAT: yuqori kuçlaniş (uziliş ehtimoli)",
        "P0115" to "Sovutiş suyuqligi harorati datçigi (ECT): zanjir nosozligi",
        "P0117" to "ECT: past signal darajasi",
        "P0118" to "ECT: yuqori signal darajasi (uziliş / kontakt)",
        "P0120" to "Drossel holati datçigi (TPS): zanjir nosozligi",
        "P0121" to "TPS: signal me’yordan taşqarida",
        "P0122" to "TPS: past kuçlaniş",
        "P0123" to "TPS: yuqori kuçlaniş",
        "P0128" to "Sovutiş harorati me’yordan past (termostat oçiq qotgan)",
        "P0130" to "Lyambda-zond 1 (katalizatordan oldin): zanjir nosozligi",
        "P0131" to "Lyambda-zond 1: past kuçlaniş (kambagal aralashma)",
        "P0132" to "Lyambda-zond 1: yuqori kuçlaniş (boy aralashma)",
        "P0133" to "Lyambda-zond 1: sekin javob",
        "P0134" to "Lyambda-zond 1: faollik yöq (uziliş / isitilmağan)",
        "P0135" to "Lyambda-zond 1: qizdirgiç zanjiri nosozligi",
        "P0136" to "Lyambda-zond 2 (katalizatordan keyin): zanjir nosozligi",
        "P0137" to "Lyambda-zond 2: past kuçlaniş",
        "P0138" to "Lyambda-zond 2: yuqori kuçlaniş",
        "P0140" to "Lyambda-zond 2: faollik yöq",
        "P0141" to "Lyambda-zond 2: qizdirgiç nosozligi",
        "P0155" to "Lyambda-zond 1 (Bank 2): qizdirgiç nosozligi",
        "P0171" to "Kambagal aralashma (Bank 1): havo sörilişi, yonilği bosimi va GBO ni tekşiring",
        "P0172" to "Boy aralashma (Bank 1): forsunkalar, bosim regulyatori, GBO sozlamasi",
        "P0174" to "Kambagal aralashma (Bank 2): havo sörilişi / yonilği bosimi",

        // Injectors & Turbo
        "P0201" to "1-silindr forsunkasi: zanjir nosozligi",
        "P0202" to "2-silindr forsunkasi: zanjir nosozligi",
        "P0203" to "3-silindr forsunkasi: zanjir nosozligi",
        "P0204" to "4-silindr forsunkasi: zanjir nosozligi",
        "P0234" to "Turbo: ortiqça bosim (aktuator, vestgeyt, N75 klapan)",
        "P0261" to "1-forsunka: past kuçlaniş",
        "P0264" to "2-forsunka: past kuçlaniş",
        "P0267" to "3-forsunka: past kuçlaniş",
        "P0270" to "4-forsunka: past kuçlaniş",
        "P0299" to "Turbo: bosim yetişmayapti (patrubok yorilişi, interkuler, vestgeyt)",

        // Ignition & Misfires
        "P0300" to "Tasodifiy/köp silindrli yondiriş qoldiriş (şveçalar, modul, GBO aralashma)",
        "P0301" to "1-silindrda yondiriş qoldiriş (misfire)",
        "P0302" to "2-silindrda yondiriş qoldiriş (misfire)",
        "P0303" to "3-silindrda yondiriş qoldiriş (misfire)",
        "P0304" to "4-silindrda yondiriş qoldiriş (misfire)",
        "P0305" to "5-silindrda yondiriş qoldiriş",
        "P0306" to "6-silindrda yondiriş qoldiriş",
        "P0307" to "7-silindrda yondiriş qoldiriş",
        "P0308" to "8-silindrda yondiriş qoldiriş",
        "P0325" to "Detonatsiya datçigi (Knock): zanjir nosozligi",
        "P0335" to "Tirsakli val datçigi (DPKV): signal yöq",
        "P0336" to "DPKV: notöğri yoki şovqinli signal",
        "P0340" to "Taqsimlaç val datçigi (DPRV): zanjir nosozligi",
        "P0341" to "DPRV: signal me’yordan taşqarida / GRM belgilari",
        "P0351" to "Yondiriş katuşka/moduli A (1/4): zanjir xatosi",
        "P0352" to "Yondiriş katuşka/moduli B (2/3): zanjir xatosi",

        // Catalyst, EGR, EVAP
        "P0400" to "EGR klapani: gaz oqimi buzilişi",
        "P0401" to "EGR klapani: yetarli oqim yöq",
        "P0404" to "EGR klapani: qotib qoliş / me’yordan çiqiş",
        "P0420" to "Katalizator samaradorligi past (Bank 1)",
        "P0430" to "Katalizator samaradorligi past (Bank 2)",
        "P0441" to "EVAP (bak shamollatiş): notöğri oqim",
        "P0442" to "EVAP: kiçik bug‘ oqişi",
        "P0443" to "EVAP adsorber klapani: zanjir nosozligi",
        "P0446" to "EVAP: ventilyatsiya boşqaruvi nosozligi",
        "P0455" to "EVAP: katta oqiş (köpinça bak qopqoği)",
        "P0480" to "Sovutiş ventilyatori 1-relesi: zanjir xatosi",
        "P0481" to "Sovutiş ventilyatori 2-relesi: zanjir xatosi",

        // Speed, Idle, Voltage, Thermostat
        "P0500" to "Avtomobil tezligi datçigi (VSS): signal yöq",
        "P0505" to "Salt yuriş tizimi: boşqaruv xatosi",
        "P0506" to "Salt yuriş aylanışı past (drosselni tozalang)",
        "P0507" to "Salt yuriş aylanışı yuqori (havo sörilişi)",
        "P0560" to "Bort tarmoği kuçlanişi beqaror",
        "P0562" to "Past kuçlaniş (AKB / generator)",
        "P0563" to "Yuqori kuçlaniş (generator rele-regulyatori)",
        "P0597" to "Elektron termostat qizdirgiçi: uziliş (GM da köp uçraydi)",
        "P0598" to "Elektron termostat: past kuçlaniş (qisqa tutaşuv)",
        "P0599" to "Elektron termostat: yuqori kuçlaniş (uziliş)",

        // ECU, Transmission, CAN
        "P0601" to "EBU: xotira nazorat summasi xatosi",
        "P0606" to "EBU: protsessor içki xatosi (avval massa va quvvatni tekşiring)",
        "P0700" to "AKPP blokidan MIL sörovi (TCM diagnostikasi kerak)",
        "P0715" to "AKPP: kiriş vali tezligi datçigi",
        "P0717" to "AKPP: kiriş vali signal yöq (6T40/6T45/Spark)",
        "P0718" to "AKPP: kiriş vali signali uzilib-uzilib keladi",
        "P0720" to "AKPP: çiqiş vali tezligi datçigi",
        "P0722" to "AKPP: çiqiş vali signali yöq",
        "P0741" to "AKPP: gidrotransformator blokirovkasi işlamayapti",
        "P0751" to "AKPP: A solenoidi qotgan / javob bermayapti",
        "P0756" to "AKPP: B solenoidi qotgan / javob bermayapti",
        "P0842" to "AKPP: moy bosimi datçigi past kuçlaniş",
        "U0073" to "CAN şinasi öçgan (massa, raz’yom, simlarni tekşiring)",
        "U0100" to "Dvigatel EBU (ECM) bilan aloqa yöq",
        "U0101" to "AKPP bloki (TCM) bilan aloqa yöq",
        "U0121" to "ABS bloki bilan aloqa yöq"
    )

    fun describe(code: String): String =
        descriptions[code.uppercase()] ?: "Umumiy/zavod xato kodi. «AI dan söraş» tugmasini bosing."

    fun isKnown(code: String): Boolean = descriptions.containsKey(code.uppercase())

    fun allEntries(): List<Pair<String, String>> = descriptions.entries.map { it.key to it.value }

    fun search(query: String): List<Pair<String, String>> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return allEntries()
        return descriptions.entries
            .filter { it.key.lowercase().contains(q) || it.value.lowercase().contains(q) }
            .map { it.key to it.value }
    }
}
