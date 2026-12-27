package com.ustaka.toolbox.domain.uz

import com.ustaka.toolbox.domain.ProfessionGuide

/**
 * Professions quick-reference guide in reformed Uzbek (Ğ Ö Ş Ç).
 */
object ProfessionsCatalogUz {
    val items: List<ProfessionGuide> = listOf(
        ProfessionGuide(
            id = "electrician",
            title = "Elektrik",
            summary = "Yuklama toki, kabel kesimi, kuçlaniş tuşişi, avtomatlar",
            keyRule = "I = P / (U · cos φ). 2.5 mm² mis kabel uçun tipik avtomat çegarasi — 16 A.",
            safetyNote = "Şçit bilan işlaşdan oldin avtomatni öçiring va indikatorda kuçlaniş yöqligini tekşiring.",
            calculatorTab = 1,
            samplePrompt = "3.5 kVt, 230 V, uzunligi 25 m liniya uçun mis kabel kesimi va avtomat tanlaşda yordam ber."
        ),
        ProfessionGuide(
            id = "builder",
            title = "Quruvçi",
            summary = "Xona maydoni, 90° diagonal, beton hajmi, oyna/eşiksiz devorlar",
            keyRule = "Töğri burçakni tekşiriş: törtburçakning ikki diagonali teng bölişi kerak (farq 3–5 mm gaça).",
            safetyNote = "Yuk kötaruvçi devorlar va peremiçkalar konstruktiv hisob-kitobni talab qiladi.",
            calculatorTab = 0,
            samplePrompt = "6x8 m fundament geometriyasini diagonallar böyiça qanday tekşiriş va qorişma zaxirasini hisoblaş mumkin?"
        ),
        ProfessionGuide(
            id = "plumber",
            title = "Santexnik",
            summary = "Kanalizatsiya qiyaligi, truba hajmi, fitinglar va bosim sinovi",
            keyRule = "Tipik kanalizatsiya qiyaligi: Ø50 mm — 3 sm/m, Ø110 mm — 2 sm/m.",
            safetyNote = "Montajdan söng korobni yopişdan oldin bosim bilan germetiklikni tekşiring.",
            calculatorTab = 0,
            samplePrompt = "Uzunligi 7 metr bölgan 110 mm truba uçun qanday qiyalik kerak?"
        ),
        ProfessionGuide(
            id = "hvac",
            title = "Konditsioner va ventilyatsiya",
            summary = "BTU quvvatini tanlaş, xona hajmi, havo almaşinuvi",
            keyRule = "Sovuqlik böyiça möljal: ≈ 100 Vt har 1 m² ga (şift 3 m gaça va örtaça oynada).",
            safetyNote = "Freon kranlarini oçişdan oldin trassani vakuumlaş şart.",
            calculatorTab = 0,
            samplePrompt = "Şifti 2.9 m va quyoshli tomonda joylaşgan 28 m² xona uçun split-tizim quvvatini tanla."
        ),
        ProfessionGuide(
            id = "auto",
            title = "Avtomexanik",
            summary = "ELM327 OBD-II diagnostika, oborotlar, harorat, DTC xatolari",
            keyRule = "Öçirilgan AKB kuçlaniş me’yori ≈ 12.6 V, işlayotgan dvigatelda — 13.8–14.4 V.",
            safetyNote = "Stop-kadrni qayd etmasdan va sababini tuşunmasdan xatolarni öçirmang.",
            calculatorTab = 0,
            samplePrompt = "OBD-II P0171 xatosining ehtimoliy sabablarini izohla va tekşiruvni nimadan başlaş kerak?"
        ),
        ProfessionGuide(
            id = "welder",
            title = "Payvandçi",
            summary = "Elektrodga tok tanlaş, metall qalinligi, elektrod sarfi",
            keyRule = "MMA toki möljali: elektrod diametrining har bir mm ga 30–40 A (Ø3 mm ≈ 90–120 A).",
            safetyNote = "Xameleon niqob, qölqop va şamollatiş şart (ayniqsa ruxlangan metallda).",
            calculatorTab = 3,
            samplePrompt = "Devor qalinligi 2 mm profil trubani payvandlaş uçun qanday tok va elektrod tanlaş kerak?"
        ),
        ProfessionGuide(
            id = "carpenter",
            title = "Duradgor va mebelçi",
            summary = "Biçiş, karkas diagonallari, qöşimçalar va böyoq sarfi",
            keyRule = "Eşiklar ideal turişi uçun korpus diagonallari 1 mm dan ortiq farq qilmasligi kerak.",
            safetyNote = "Arra va frezer bilan işlaganda köz va quloq himoyasini taqing.",
            calculatorTab = 3,
            samplePrompt = "2750x1830 mm LDSP ni biçişda çiqindini qanday kamaytiriş mumkin?"
        ),
        ProfessionGuide(
            id = "painter",
            title = "Böyoqçi",
            summary = "Devorning sof maydoni, gruntovka va 2 qatlam böyoq sarfi",
            keyRule = "Doimo oyna/eşik maydonini ayiring va faktura uçun 10% zaxira qöşing.",
            safetyNote = "Böyaşdan oldin şamollatişni ta’minlang va devor namligini tekşiring.",
            calculatorTab = 0,
            samplePrompt = "65 m² devorga 2 qatlam böyaş uçun neça litr böyoq va gruntovka kerak?"
        ),
        ProfessionGuide(
            id = "tiler",
            title = "Kafelçi",
            summary = "Kesim zaxirasi bilan kafel va yelim miqdori",
            keyRule = "Kafel zaxirasi: töğri teriş +10%, diagonal yoki arça +15%.",
            safetyNote = "Qoplaşdan oldin nam zonalarda gidroizolyatsiya bajaring.",
            calculatorTab = 0,
            samplePrompt = "18 m² pol uçun 60x60 sm kafelni töğri terişda kafel va yelimni hisobla."
        ),
        ProfessionGuide(
            id = "doors",
            title = "Eşik va qulflar",
            summary = "Korobka oraliqlari, vertikal uroven, ilgak öyish",
            keyRule = "Tipik oraliqlar: yonlari va tepadan 2–3 mm, pastdan şamollatiş uçun 8–10 mm.",
            safetyNote = "Korobka vertikalligini ikki tekislikda raqamli uroven bilan tekşiring.",
            calculatorTab = 3,
            samplePrompt = "Xonalararo eşik örnatishda qanday oraliqlar qoldiriş va qança pena ketişini ayt."
        ),
        ProfessionGuide(
            id = "solar",
            title = "Quyosh paneli montajçisi",
            summary = "Tom qiyaligi, DC kuçlaniş tuşişi, kabel kesimi",
            keyRule = "Toşkent uçun optimal yillik örtaça panel qiyaligi taxminan ~35–41°.",
            safetyNote = "Quyosh panellari DC zanjiri har qanday yoruğlikda tok ostida — maxsus raz’yom işlating.",
            calculatorTab = 1,
            samplePrompt = "18 m trassada quyosh panellari va invertor ortasidagi DC kabel yuqotişlarini qanday kamaytiriş mumkin?"
        ),
        ProfessionGuide(
            id = "washer",
            title = "Kir yuviş maşinalari",
            summary = "Frontal maşinalar xatolari, ta’miri va markasini aniqlaş (vertikal yuklamasiz)",
            keyRule = "80% buzuqliklar: tökiş filtri/pompa, TEN (quyqa), şçyotkalar, UBL qulfi yoki amortizatorlar.",
            safetyNote = "Qismlarga ajratişdan oldin vilkani rozetkadan uzib, suv kranini yoping!",
            calculatorTab = 2,
            samplePrompt = "Frontal LG kir yuviş maşinasi OE xatosini körsatyapti va suv tökmayapti. Nimalarni qadam-baqadam tekşiriş kerak?"
        )
    )
}
