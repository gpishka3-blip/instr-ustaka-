package com.ustaka.toolbox.domain.uz

import com.ustaka.toolbox.domain.WasherBrand
import com.ustaka.toolbox.domain.WasherError

/**
 * FRONT-LOADING washing machines offline database in reformed Uzbek (Ğ Ö Ş Ç).
 * Strictly front-loaders only (no top-loaders).
 */
object WasherCatalogUz {
    val universalPhotoTips: List<Pair<String, String>> = listOf(
        "Model yorliği (şildik)" to "Lyuk oçilişi içida (bak çetida) yoki orqa devorda qarang. Model kodi seriya, yuklama va aylanish tezligini aniq körsatadi.",
        "Displey şakli va LED rangi" to "Qizil/zarg’aldoq raqamlar — köpinça Samsung/Indesit/Artel; oq/havorang halqali — LG; qahrabo/törtburçak — Bosch/Siemens.",
        "Lyuk çeti va tutqiçi" to "Katta qoraytirilgan oyna va yaşirin oyma — LG Direct Drive / Haier. Qöşimça yuklaş oynaçasi AddWash — Samsung. Burçakli xrom tutqiç — Indesit/Ariston.",
        "Kukun idişi va selektor" to "Atrofida kök/qizil çiroqli silliq aylana selektor — LG/Beko. Öngda qat’iy yassi tugmalar — Bosch/Miele.",
        "Korpusdagi yozuvlar" to "Direct Drive / AI DD — LG; EcoBubble / Digital Inverter — Samsung; EcoSilence / VarioPerfect — Bosch; Direct Motion — Haier."
    )

    val brands: List<WasherBrand> = listOf(
        WasherBrand(
            id = "lg",
            name = "LG",
            photoSign = "«Direct Drive» yoki «AI DD» yozuvi, katta yumaloq qora lyuk oynasi, yorug’ halqali aylana selektor, oq yoki havorang LED-displey.",
            commonWeakness = "Suv çiqariş nasosi (pompa, 4–6 yildan söng), Xoll datçigi (taxodatçik), ortiqça yuklamada bak podşipnigi va salnik, UBL simlari.",
            errors = listOf(
                WasherError("OE", "Suv tökilmayapti", "Suv barabanda qoladi, siqiş işga tuşmaydi, pastdan g’ovur eşitiladi.", "Filtr/patrubok/kanalizatsiya tiqilgan, pompa qisilgan yoki kuygan, pressostat yopişgan.", "Avariya şlangi orqali suvni töking, filtr va pompa parragini tozalang. Pompada 220 V va qarşilikni (≈150–250 Om) tekşiring. Uziliş bölsa almaştiring.", "Pastki öngdagi suv tökiş filtri"),
                WasherError("IE", "Suv tölmayapti", "Baraban töxtagan, klapan sekin g’uvillaydi, yuviş başlanmaydi.", "Kran yopiq, kiriş filtri setkasi tiqilgan, bosim yöq, KEN klapani kuygan.", "Kranni oçing, şlangni yechib setkani yuving. KEN katuşkalari qarşiligini ölçang (≈3–4.5 kOm). Nosoz klapanni almaştiring.", "Suv krani va şlang setkasi"),
                WasherError("LE", "Dvigatel blokirovkasi", "Baraban silkinadi yoki töxtaydi, sikl töxtaydi.", "Kiyim ortiqça, yot buyum tiqilgan, Xoll datçigi, stator yoki modul simistori.", "Kiyimning yarmini olib qayta yoqing. Baraban qöl bilan yengil aylanişini tekşiring. Stator Xoll datçigi va şleyfni tekşiring.", "Ortiqça yuklama / yot buyum"),
                WasherError("dE / dE1", "Lyuk eşigi yopilmagan", "Qulflaniş çiqillama eştilmaydi, yuviş başlanmaydi.", "Lyuk töliq yopilmagan, tutqiç tili singan, UBL termistori kuygan, simlar yoki qulf relesi.", "Lyuk ilgagi va tilini tekşiring. UBL ni yechib kuygan joyini qarang; nosoz bölsa almaştiring.", "Lyuk ilgagi va tilçasi"),
                WasherError("UE", "Kiyim muvozanati buzilgan", "Past tezlikda uzoq aylantiradi, keyin siqişdan oldin töxtaydi.", "Kiyim bitta joyga töplangan, maşina tekis turmagan, amortizatorlar yeyilgan.", "Kiyimni yoyib çiqing, 1–2 soçiq qöşing. Oyoqçalarni uroven bilan tekislang. Bak qattiq ursa — amortizatorlarni almaştiring.", "Oyoqçalar va kiyim joylaşuvi"),
                WasherError("PE", "Pressostat xatosi", "Suv sathini körmaydi, toşirib yuboradi yoki yuvişni başlamaydi.", "Sath şlangi tiqilgan/çiqib ketgan, suv sathi datçigi nosoz yoki ulagiç oksidlangan.", "Pressostat nayçasi va kamerani puflang. Kontaktlarni tekşiring; xato bölsa pressostatni almaştiring.", "Sath datçigi nayçasi"),
                WasherError("FE", "Suv toşib ketişi", "Suv me’yordan köp, avariya tökiş yoqilişi mumkin.", "Suv klapani yopilmayapti (qum zarraçasi), pressostat buzilgan, platada rele yopişgan.", "Kranni yoping. Rozetkadan uzilgan holda klapan suv ötkazmasligini tekşiring. KEN yoki pressostatni almaştiring.", "Suv beriş klapani"),
                WasherError("tE", "Isitiş / harorat datçigi xatosi", "Suv qizimaydi yoki haddan taşqari qiziydi, sikl qotadi.", "TEN uzilgan/korpusga teşilgan, NTC termistori nosoz (≈40–50 kOm 20°C da), sim uzilişi.", "TEN qarşiligini (≈25–30 Om) va korpusga oqiqni tekşiring. NTC va raz’yomni tekşiring.", "TEN va harorat datçigi"),
                WasherError("CE", "Tok böyiça ortiqça yuklama", "Aylanişga urinişda maşina töxtaydi.", "Motor öramida qisqa tutaşuv yoki platada inverter IPM-moduli teşilgan.", "Stator öramlari qarşiligini va şleyfni tekşiring. Drayver kuygan bölsa — plata ta’miri/almaştiriş.", "Dvigatel şleyfi")
            )
        ),
        WasherBrand(
            id = "samsung",
            name = "Samsung",
            photoSign = "Odatda qizil/kök raqamli LED, köpinça «EcoBubble» yoki «Digital Inverter» yozuvi, köp modellarda lyuk oynasida qöşimça «AddWash» eşikçasi.",
            commonWeakness = "TEN (quyqa), qattiq suvda baraban krestovinasi korroziyasi, kollektorli modellarda şçyotkalar, UBL.",
            errors = listOf(
                WasherError("4E / 4C", "Suv töliş xatosi", "Belgilangan vaqtda suv töldirmaydi.", "Kran yopiq, setka tiqilgan, şlang egilgan, KEN yoki sath datçigi nosoz.", "Suv bosimini tekşiring, kiriş setkasini yuving, KEN katuşkalarini ölçang (3–4.5 kOm).", "Kran va kiriş filtri"),
                WasherError("5E / 5C", "Suv tökiş xatosi", "Suv bakda qoladi, siqiş bölmaydi.", "Filtr, parrak yoki kanalizatsiya tiqilgan, pompa kuygan, platadan tok yöq.", "Filtrni tozalang va parrak bemalol aylanişini tekşiring. Pompa va simlarni tekşiring.", "Nasos filtri"),
                WasherError("UE / Ub", "Siqişda disbalans", "Aylanişni taşlaydi, vaqt körsatib siqmaydi.", "Kiyim töplangan, korpus qiyşaygan, amortizator/prujinalar yeyilgan.", "Kiyimni teng taqsimlang, tekis qöying. Bak taqillasa — amortizatorlarni almaştiring.", "Oyoqçalar va amortizatorlar"),
                WasherError("dE / dC", "Lyuk qulfi xatosi", "Eşik qulflanmaydi yoki yopilganini körmaydi.", "Krikçak singan, ilgak qiyşaygan, UBL qulfi işdan çiqgan, simlar.", "Eşikni mahkam yoping, ilgak boşliğni tekşiring. Çiqillama va 220 V yöq bölsa UBL ni almaştiring.", "Krikçak va UBL qulfi"),
                WasherError("HE / H1 / H2 / HC", "Isitiş (TEN) xatosi", "Qizişda töxtaydi yoki sovuq suvda yuvadi.", "TEN kuygan, NTC nosoz, platada TEN relesi yopişgan.", "TEN (≈25–30 Om) va NTC ni tekşiring. Korpusga teşiliş yöqligiga işonç hosil qiling.", "TEN va harorat datçigi"),
                WasherError("3E / 3C", "Dvigatel / taxodatçik xatosi", "Baraban aylanmaydi yoki 1 marta silkinadi.", "Şçyotkalar yeyilgan, taxodatçik nosoz, sim uzilişi, platada sovuq payka.", "Kollektorli modellarda şçyotka uzunligini tekşiring (<1.5 sm — almaştiriş). Taxo va motor raz’yomini tekşiring.", "Dvigatel şçyotkalari"),
                WasherError("LE / LC", "Suv oqiqi (AquaStop)", "Darhol tökişni yoqadi, ekranda LE/LC.", "Taglikka suv tuşgan (patrubok, manjeta, salnik oqadi).", "Orqa/pastki qopqoqni oçib taglikni quriting va sinov tölişida oqiq joyini toping.", "Taglik va lyuk manjetasi")
            )
        ),
        WasherBrand(
            id = "bosch",
            name = "Bosch / Siemens",
            photoSign = "Qat’iy nemis dizayni: çapda kvadrat kukun idişi, qahrabo/oq raqamli dörtburçak displey, «Serie 4/6/8», «Maxx», «EcoSilence Drive» (Bosch) yoki «iQ300/500/700» (Siemens).",
            commonWeakness = "Eski Maxx da şçyotkalar yeyilişi, pompa (E18), akvastop (E15), TEN va platadagi isitiş relesi.",
            errors = listOf(
                WasherError("E18 / F18", "Suv tökilmayapti", "Bakda suv bor, E18 miltillaydi.", "Filtr/patrubok tiqilgan, pompada yot buyum, nasos kuygan.", "Filtrni burab oçing, tanga/kirni oling, parrak va pompa qarşiligini tekşiring.", "Tökiş filtri"),
                WasherError("E17 / F17", "Suv tölmayapti", "Uzoq başlanmaydi, sekin g’uvur.", "Bosim past, setka tiqilgan, kiriş klapani yoki AquaStop nosoz.", "Şlang setkasini tozalang. Truba bosimi va KEN katuşkalarini tekşiring.", "Kiriş filtri va AquaStop"),
                WasherError("E15", "AquaStop işga tuşdi (oqiq)", "Pompa töxtamay işlaydi, tugmalarga javob bermaydi.", "Taglikda suv, manjeta teşilgan, patrubok yoki bak yorilgan.", "Tokdan uzib, taglikdagi suvni töking, oqiq joyini topib bartaraf eting.", "Poplavokli taglik"),
                WasherError("F21 / E21", "Dvigatel nosozligi", "Baraban aylanmaydi, xato qolib ketişi mumkin.", "Kömür şçyotkalari yeyilgan (<10–15 mm), taxodatçik, revers relesi.", "Motor şçyotkalarini juft qilib almaştiring, keyin servis reset qiling.", "Şçyotkalar va motor ulagiçi"),
                WasherError("F16 / E16", "Lyuk yopilmagan", "Start tugmasi miltillaydi, yuviş başlanmaydi.", "UBL qulfi, ilgak, tilça yeyilişi yoki kontakt yöq.", "Eşik qulflanişini tekşiring va nosoz bölsa UBL ni almaştiring.", "UBL va tilça"),
                WasherError("E23", "AquaStop / pompa xatosi", "Avariya töxtaşi va doimiy tökiş.", "Taglikda suv yoki oqiq datçigi uzilgan.", "Taglikni quriting, poplavok mikro-kaliçini tekşiring.", "Taglik poplavogi")
            )
        ),
        WasherBrand(
            id = "indesit",
            name = "Indesit / Hotpoint-Ariston",
            photoSign = "Yumşoq yumaloq oq plastik, katta «Indesit» yoki «Hotpoint» yozuvi, lyukda burçakli tutqiç, yuqori qatorda yumaloq yaşil/qizil indikatorlar.",
            commonWeakness = "Ajralmaydigan payvandlangan bak (podşipnik almaştiriş qiyinroq), pompa (F05), TEN (F07/F08), şçyotkalar (F01/F02), plata BP kondensatorlari.",
            errors = listOf(
                WasherError("F01 / F02", "Dvigatel / taxodatçik", "Baraban aylanmaydi yoki silkinadi.", "Şçyotkalar, motor simistori, taxodatçik yoki kolodkada namlik.", "Taxoni tekşiring (≈60–180 Om), şçyotka va motor kolodkasini oksidlanişga qarang.", "Şçyotkalar va motor kolodkasi"),
                WasherError("F05", "Tökiş yöq / pressostat xatosi", "Suv barabanda, pompa g’uvillaydi.", "Tökiş tiqilgan, pompa kuygan, pressostat «töla» da yopişgan.", "Filtr, gofra patrubok va parrakni tozalang. Pressostat nayçasini puflang.", "Filtr va tökiş pompasi"),
                WasherError("F06", "Tugmalar / UBL xatosi", "Panel çiroqlari miltillaydi, yoqilmaydi.", "Lyuk qulfi (yangilarda), tugma yopişgan yoki panel şleyfi.", "UBL va indikatsiya platasi şleyfini tekşiring.", "UBL qulfi"),
                WasherError("F07 / F08", "TEN / yopişgan isitiş relesi", "Avtomat öçiradi yoki sovuq yuvadi.", "TEN korpusga teşilgan (juda tez-tez!), simda oqiq, rele.", "Darhol TEN ni korpusga oqiqqa tekşiring! Oqiq bölsa almaştiring.", "TEN (korpusga teşiliş)"),
                WasherError("F12", "Platalar ortasida aloqa yöq", "Tugmalarga javob bermaydi yoki hamma lampa miltillaydi.", "Plata quvvat kondensatorlari, oksidlangan şleyf, proşivka uçgan.", "Şleyfni qayta ulang, quvvat platasidagi şişgan kondensatorlarni tekşiring.", "Modullar ortasidagi şleyf")
            )
        ),
        WasherBrand(
            id = "beko",
            name = "Beko / Grundig",
            photoSign = "Ixçam lakonik front, lyuk atrofida kumuşrang yoki qora çet, çapda ixçam kukun idişi, oq/havorang raqamli displey.",
            commonWeakness = "TEN (quyqa), pompa, noinverter modellarda dvigatel şçyotkalari, UBL.",
            errors = listOf(
                WasherError("E01 / H1", "NTC harorat datçigi", "Qizdirmaydi yoki ortiqça qizdiradi.", "Sim uzilişi yoki NTC buzilişi.", "NTC qarşiligini ölçang va TEN dan platagacha simni tekşiring.", "NTC datçigi"),
                WasherError("E02 / H2", "TEN nosoz", "Sovuq suvda yuvadi.", "TEN spirali uzilgan yoki isitiş relesi kuygan.", "TEN ni tekşiring (≈25–30 Om), uzilişda almaştiring.", "TEN"),
                WasherError("E05 / H5", "Suv tökilmayapti", "Suv ketmaydi, sikl töxtagan.", "Filtr/şlang tiqilgan, pompa kuygan.", "Filtrni tozalang, parrak va pompadagi 220 V ni tekşiring.", "Nasos filtri"),
                WasherError("E07 / H7", "Sath / pressostat xatosi", "Suv olmaydi yoki toşiradi.", "Pressostat kamerasi/şlangi tiqilgan yoki datçik xatosi.", "Sath nayçasini puflang, ulagiçni tekşiring.", "Pressostat şlangi"),
                WasherError("E08 / H8", "Dvigatel aylanmaydi", "Baraban joyida turadi.", "Şçyotkalar, kamar, taxodatçik yoki simistor.", "Kamar va şçyotkalar uzunligini tekşiring.", "Kamar va şçyotkalar"),
                WasherError("E17", "Ortiqça köpik", "Köpik köp, siqmaydi.", "Ortiqça yoki qölda yuviş kukuni.", "Kukunsiz çayiş rejimini qöying, miqdorini kamaytiring.", "Kir yuviş kukuni")
            )
        ),
        WasherBrand(
            id = "artel",
            name = "Artel",
            photoSign = "Özbekistonda ommabop frontal modellar: katta «Artel» logotipi, kontrast qora lyuk (köpinça xrom yoki qora çetli), yorqin LED displey.",
            commonWeakness = "Köpinça Midea/OEM bazasida — zaif joylari: pompa, UBL, pressostat, kiriş klapani.",
            errors = listOf(
                WasherError("E10 / E1", "Suv tölmayapti", "Suv olmaydi, çirillaydi.", "Kran yopiq, setka tiqilgan, KEN kuygan.", "Kiriş setkasini yuving, bosim va klapan katuşkasini tekşiring.", "Kran va setka"),
                WasherError("E21 / E2", "Suv tökilmayapti", "Suv bakda qolgan.", "Filtr/şlang tiqilgan, pompa nosoz.", "Suvni töking, filtr va parrakni tozalang, pompani tekşiring.", "Tökiş filtri"),
                WasherError("E30 / E3", "Eşik qulflanmagan", "Yoqilmaydi, qulf belgisi miltillaydi.", "Lyuk yopilmagan, UBL singan.", "Çiqillagunça yoping, nosoz bölsa UBL ni almaştiring.", "UBL qulfi"),
                WasherError("E60 / E6", "Isitiş yöq / TEN", "Sovuq yuviş yoki töxtaş.", "TEN yoki NTC uzilgan.", "TEN (25–30 Om) va NTC ni ölçang.", "TEN"),
                WasherError("E12", "Toşiş / oqiq", "Avariya tökiş, ekranda xato.", "Klapan suv ötkazyapti yoki taglikda suv.", "Kranni yoping, klapan va taglik quruqligini tekşiring.", "Suv klapani")
            )
        ),
        WasherBrand(
            id = "shivaki",
            name = "Shivaki / Avalon",
            photoSign = "Özbekistonda keng tarqalgan modellar: katta qora lyuk çeti, kukun idişi öngida «SHIVAKI» yoki «AVALON» logotipi, oq/havorang displey.",
            commonWeakness = "OEM platformalarga (Midea/TCL) öxşaş: filtr va pompa, UBL qulfi, qattiq suvdan TEN quyqasi.",
            errors = listOf(
                WasherError("E10 / E01", "Suv töliş xatosi", "Sekin töldiradi yoki başlanmaydi.", "Bosim past, setka tiqilgan, KEN nosoz.", "Kiriş setkasini yuving, bosim va klapan qarşiligini tekşiring.", "Kiriş filtri"),
                WasherError("E21 / E03", "Suv tökiş xatosi", "Suv bakdan ketmaydi.", "Filtr/parrak tiqilgan, pompa kuygan.", "Pastki filtrni tozalang, pompani multimetrda tekşiring.", "Pompa va filtr"),
                WasherError("E30 / E04", "Lyuk yopilmagan (UBL)", "Yuvish başlanmaydi.", "Ilgak boşliği, UBL qulfi işlamaydi.", "Lyuk tilçasi va qulf raz’yomini tekşiring.", "UBL"),
                WasherError("E60 / E05", "Isitiş buzilişi", "Suv sovuq qoladi.", "TEN yoki NTC harorat datçigi.", "TEN ni uziliş/teşilişga va NTC ni tekşiring.", "TEN va NTC")
            )
        ),
        WasherBrand(
            id = "haier_candy",
            name = "Haier / Candy",
            photoSign = "Haier da — keng yaltiroq qora lyuk, «Direct Motion» yoki «i-Pro» yozuvi. Candy da — ixçam oq korpus, yumaloq kumuşrang tutqiç va «Candy» / «Smart Touch».",
            commonWeakness = "Candy da — şçyotkalar (E08), tökiş (E03) va UBL (E01). Haier da — sath datçigi, pompa, amortizatorlar.",
            errors = listOf(
                WasherError("E1 / E01", "Lyuk qulfi xatosi", "Sikl başlanmaydi, qulf miltillaydi.", "Eşik yopilmagan yoki UBL işdan çiqgan.", "Tilça, 220 V quvvatni tekşiring va UBL ni almaştiring.", "UBL qulfi"),
                WasherError("E2 / E02", "Suv töliş xatosi", "Baraban böş, sikl töxtagan.", "Kran yopiq, setka tiqilgan, KEN nosoz.", "Filtr setkasini tozalang va suv klapanini tekşiring.", "Kiriş filtri"),
                WasherError("E3 / E03", "Tökiş xatosi", "Suv bakda qolgan.", "Filtr, şlang tiqilgan yoki pompa nosoz.", "Filtrni tozalang, parrak va pompa simlarini tekşiring.", "Tökiş filtri"),
                WasherError("E4 / E04", "Toşiş / pressostat", "Suv haddan köp.", "Klapan uşlamaydi yoki pressostat xatosi.", "Klapan oqmasligini va pressostat nayçasini tekşiring.", "Pressostat va KEN"),
                WasherError("E8 / E08", "Dvigatel / taxo xatosi", "Baraban aylanmaydi.", "Şçyotkalar, taxodatçik, sim uzilişi.", "Şçyotkalarni almaştiring, taxo va şleyfni tekşiring.", "Şçyotkalar / taxodatçik"),
                WasherError("FC1 / FC2", "Haier: platada aloqa yöq", "Yoqiliş bilanoq ekranda xato.", "Şleyf yoki indikatsiya/quvvat platasi muammosi.", "Şleyfni qayta ulang, platani oksidlanişga tekşiring.", "Platalararo şleyf")
            )
        ),
        WasherBrand(
            id = "electrolux",
            name = "Electrolux / Zanussi / AEG",
            photoSign = "Qat’iy skandinaviya paneli, markazdan öngroqda katta selektor, «TimeCare», «SensiCare», «ProSense» (AEG). Zanussi da — yorqin oq yoki kumuşrang lyuk çeti.",
            commonWeakness = "TEN (korpusga oqiq — E60/E66), pressostat, pompa (E20/E21), kamroq şçyotkalar (E52).",
            errors = listOf(
                WasherError("E10 / E11", "Suv tölmayapti", "G’uvur eştiladi, suv kelmaydi.", "Kran, setka, KEN yoki bosim past.", "Kiriş setkasini tozalang, KEN ni tekşiring.", "Kran va setka"),
                WasherError("E20 / E21", "Suv tökilmayapti", "Siqişdan oldin töxtaş.", "Tökiş/filtr tiqilgan yoki pompa buzilgan.", "Filtrni tozalang va nosoz pompani almaştiring.", "Tökiş filtri"),
                WasherError("E40 / E41", "Lyuk yopilmagan", "Yuvish başlanmaydi.", "Tutqiç/ilgak singan yoki UBL nosoz.", "Yopilişini tekşiring va UBL ni almaştiring.", "UBL qulfi"),
                WasherError("E50 / E52", "Taxo signali yöq / motor", "Baraban aylanmaydi.", "Şçyotkalar, taxo magniti, sim uzilişi.", "Şçyotkalarni va motor validagi taxo magnitini tekşiring.", "Taxodatçik va şçyotkalar"),
                WasherError("E60 / E66", "Isitiş / TEN nosoz", "Sovuq yuviş yoki UZO öçiradi.", "TEN teşilgan/uzilgan, isitiş relesi.", "TEN ni uziliş va korpusga oqiqqa tekşiring.", "TEN")
            )
        ),
        WasherBrand(
            id = "atlant",
            name = "Atlant",
            photoSign = "Belarus klassikasi: keng yumaloq dastur selektori, tutqiç atrofida aniq yozuvlar, yaşil/qizil indikatorlar va dörtburçak displey.",
            commonWeakness = "Tökiş nasosi (F4), UBL qulfi (Door), motor şçyotkalari (F9), TEN (F5/F12).",
            errors = listOf(
                WasherError("F3", "TEN / NTC xatosi", "Suvni qizdirmaydi.", "TEN yoki harorat datçigi uzilgan.", "TEN va NTC qarşiligini tekşiring.", "TEN"),
                WasherError("F4", "Tökiş xatosi", "Bakda suv, siqiş yöq.", "Filtr tiqilgan yoki pompa nosoz.", "Pastki filtrni tozalang, pompani tekşiring.", "Tökiş filtri"),
                WasherError("F5", "Suv tölmayapti / bir vaqtda tökiladi", "Sath yiğmaydi.", "Bosim past yoki sifon effekti (şlang pastda).", "Şlangni 60–90 sm balandlikka kötaring va setkani tekşiring.", "Tökiş şlangi balandligi"),
                WasherError("F9", "Taxo / dvigatel xatosi", "Töxtaş, baraban aylanmaydi.", "Şçyotka yeyilişi, kamar, taxodatçik.", "Kamar va dvigatel şçyotkalarini tekşiring.", "Kamar va şçyotkalar"),
                WasherError("door", "Lyuk yopilmagan", "Eşikni qulflamaydi.", "UBL yoki krikçak singan.", "Mahkam yoping yoki qulfni almaştiring.", "UBL qulfi")
            )
        ),
        WasherBrand(
            id = "gorenje",
            name = "Hisense / Gorenje",
            photoSign = "Gorenje da — yupqa qora çetli minimalistik lyuk va «WaveActive» yozuvi. Hisense da — qora yaltiroq çet va katta oq raqamli LED-ekran.",
            commonWeakness = "Pompa, pressostat, harorat datçiklari va UBL qulfi.",
            errors = listOf(
                WasherError("E01 / F01", "Harorat datçigi xatosi", "Qizdirmaydi yoki ortiqça qizdiradi.", "NTC yoki simlar.", "NTC ni ölçang (xona haroratida ≈10–20 kOm).", "NTC datçigi"),
                WasherError("E02 / F02", "Suv töliş xatosi", "Suv olmaydi.", "Kran, setka, suv klapani.", "Filtr setkasini yuving, KEN ni tekşiring.", "Kiriş filtri"),
                WasherError("E03 / F03", "Tökiş xatosi", "Suv bakda qolgan.", "Filtr tiqilgan yoki pompa kuygan.", "Filtrni tozalang, parrak va pompani tekşiring.", "Nasos filtri"),
                WasherError("E07 / F07", "Lyuk yopilmagan", "Yuvish başlanmaydi.", "UBL nosoz.", "Tilçani tekşiring va UBL ni almaştiring.", "UBL qulfi")
            )
        ),
        WasherBrand(
            id = "midea",
            name = "Midea / TCL",
            photoSign = "Katta qora lyuk oynasi, kumuşrang hoshiya, markazda aylana selektor va oq/zarg’aldoq displey raqamlari.",
            commonWeakness = "Filtr/pompa (E21), UBL (E30), pressostat (E12), TEN (E60).",
            errors = listOf(
                WasherError("E10", "Suv tölmayapti", "Suv olmaydi.", "Kran, setka yoki KEN klapani.", "Filtr setkasini yuving, bosimni tekşiring.", "Kran va setka"),
                WasherError("E21", "Suv tökilmayapti", "Bakda suv bor.", "Tökiş tiqilgan yoki pompa.", "Filtrni tozalang, pompa parragini tekşiring.", "Tökiş filtri"),
                WasherError("E30", "Lyuk qulflanmagan", "Yoqilmaydi.", "UBL qulfi.", "Eşikni yoping, nosoz bölsa UBL ni almaştiring.", "UBL"),
                WasherError("E60", "Isitiş xatosi", "Sovuq suv.", "TEN yoki NTC datçigi.", "TEN va NTC ni tekşiring.", "TEN")
            )
        ),
        WasherBrand(
            id = "whirlpool",
            name = "Whirlpool (frontal)",
            photoSign = "Kumuşrang qöşilmali katta yumaloq lyuk, «6th Sense» yozuvi va qulay markaziy dastur tutqiçi.",
            commonWeakness = "Tökiş pompasi (F03), motor şçyotkalari (F06), TEN (F08), lyuk qulfi (F13).",
            errors = listOf(
                WasherError("F02", "Oqiq / AquaStop", "Avariya tökiş işga tuşadi.", "Taglikda suv.", "Taglikni quriting va oqiqni toping.", "Taglik"),
                WasherError("F03 / F05", "Tökiş yöq / NTC", "Suv barabanda.", "Tökiş tiqilgan yoki pompa.", "Filtrni tozalang va pompani tekşiring.", "Filtr"),
                WasherError("F06", "Taxo signali yöq", "Baraban aylanmaydi.", "Şçyotkalar yoki taxodatçik.", "Şçyotkalar uzunligi va raz’yomni tekşiring.", "Motor şçyotkalari"),
                WasherError("F08", "TEN nosoz", "Suvni qizdirmaydi.", "TEN uzilgan/teşilgan.", "TEN ni uziliş va oqiqqa tekşiring.", "TEN")
            )
        ),
        WasherBrand(
            id = "hansa",
            name = "Hansa",
            photoSign = "Töğri korpus çiziqlari, lyuk tutqiçining 45° yuqoriga siljişi («Hansa»), oq/qizil raqamli qora yaltiroq displey.",
            commonWeakness = "Tökiş pompasi (E03), UBL qulfi (E01), TEN (E05).",
            errors = listOf(
                WasherError("E01", "Lyuk qulflanmagan", "Sikl başlanmaydi.", "UBL yoki tilça nosoz.", "Yopilişini tekşiring va UBL ni almaştiring.", "UBL qulfi"),
                WasherError("E02", "Suv tölmayapti", "Baraban böş.", "Kran, setka, KEN.", "Setkani yuving, klapanni tekşiring.", "Filtr setkasi"),
                WasherError("E03", "Tökiş yöq", "Suv ketmaydi.", "Filtr tiqilgan yoki pompa kuygan.", "Filtr va parrakni tozalang.", "Filtr"),
                WasherError("E05", "Isitiş xatosi", "Suvni qizdirmaydi.", "TEN yoki NTC.", "TEN va NTC qarşiligini tekşiring.", "TEN")
            )
        ),
        WasherBrand(
            id = "miele",
            name = "Miele",
            photoSign = "Premium qalin metall korpus, emallangan old panel, og’ir xrom lyuk va qat’iy oq/sariq OLED-ekran.",
            commonWeakness = "Juda işonçli; köpinça WaterProof (oqiq), tökiş filtri (F11) va 8–12 yildan söng amortizatorlar uçraydi.",
            errors = listOf(
                WasherError("F10", "Suv töliş xatosi", "Suv sekin keladi.", "Filtr tiqilgan yoki WPS klapani işga tuşgan.", "Bosim va kiriş setkasini tekşiring.", "Kiriş filtri"),
                WasherError("F11", "Tökiş xatosi", "Suv barabandan ketmaydi.", "Filtr, klapan yoki pompa tiqilgan.", "Pastki çap filtrni tozalang va teskari klapanni tekşiring.", "Filtr va pompa"),
                WasherError("F20", "Isitiş nosozligi", "Belgilangan haroratga qizdirmaydi.", "TEN, isitiş relesi yoki NTC.", "TEN va harorat datçigini tekşiring.", "TEN va NTC"),
                WasherError("F138 / WP", "Oqiqdan himoya işga tuşdi", "Pompa doimiy işlaydi.", "Taglikda suv.", "Tokdan uzing, taglik suvini töking, oqiq joyini toping.", "Taglik")
            )
        ),
        WasherBrand(
            id = "daewoo_toshiba",
            name = "Daewoo / Toshiba / Hyundai",
            photoSign = "Ixçam frontal korpuslar, Toshiba da «GreatWaves» yozuvi va keng qora çet, Daewoo da — «Air Bubble» pufakli baraban.",
            commonWeakness = "Tökiş nasosi, lyuk datçigi, pressostat va TEN da quyqa.",
            errors = listOf(
                WasherError("IE / E10", "Suv tölmayapti", "Töliş başlanmaydi.", "Kran, setka, suv klapani.", "Filtr setkasini tozalang va KEN ni tekşiring.", "Kran va setka"),
                WasherError("OE / E21", "Suv tökilmayapti", "Suv barabanda turibdi.", "Filtr tiqilgan yoki pompa buzilgan.", "Filtrni tozalang va pompani tekşiring.", "Tökiş filtri"),
                WasherError("LE / E30", "Eşik yopilmagan", "Yuvish başlanmaydi.", "Lyuk yoki UBL qulfi.", "Tilçani tekşiring va UBL ni almaştiring.", "UBL"),
                WasherError("H2 / E60", "Isitiş xatosi", "Sovuq yuviş.", "TEN yoki NTC.", "TEN va harorat datçigini tekşiring.", "TEN")
            )
        )
    )
}
