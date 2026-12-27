package com.ustaka.toolbox.domain.uz

import com.ustaka.toolbox.domain.ApplianceBrand
import com.ustaka.toolbox.domain.ApplianceError

/**
 * Dual-circuit gas boilers offline database in reformed Uzbek (Ğ Ö Ş Ç).
 */
object BoilerCatalogUz {
    val safetyNote = "Gaz armaturasi, klapan va yoniş kamerasini faqat gaz xavfsizligi qoidalariga rioya qilgan holda va gaz kranini yopib tekşiring!"

    val quickChecks: List<Pair<String, String>> = listOf(
        "Tizimdagi bosim (sovuq qozon)" to "Me’yor: 1.2–1.5 bar. 0.8 dan past — bosim xatosi (töldiriş krani bilan qöşing). 3.0 dan yuqori — saqlovçi klapan suv tökadi.",
        "Kengayiş baki (agar bosim sakrasa)" to "Qozondan suvni 0 bar gaça töking va bak nippelini tekşiring: 0.8–1.0 bar havo bölişi kerak. Agar nippeldan suv oqsa — membrana yirtilgan.",
        "Uç yölli klapan (batareya issiq, GVS sovuq yoki aksinça)" to "Ştok qisilib qolgan yoki servoprivod kuygan. Issiq suv kranini oçganda ştok harakatini va 220 V kuçlanişni tekşiring.",
        "Issiq suv kranini oçganda issiq suv kelmaydi" to "Oqim datçigi (krilçatka/gerkon GVS), sovuq suv filtri va ikkilamçi issiqlik almaştirgiçdagi quyqani tekşiring."
    )

    val brands: List<ApplianceBrand> = listOf(
        ApplianceBrand(
            id = "baxi",
            name = "Baxi",
            typesNote = "Eco Four / Main Four / Eco Nova / Luna-3 (atmosferali, turbo, kondensatsion)",
            errors = listOf(
                ApplianceError("E01", "Alanga yöq / öçib qoliş", "Qozon uçqun çiqaradi, gaz oçiladi, lekin alanga yöq yoki öçadi.", "Gaz yöq, vilka teskari (fazaga boğliq!), ionizatsiya elektrodi kir, gaz klapani nosoz.", "Gaz beri-lişini tekşiring va rozetkadagi vilkani aylantirib ulang. Ionizatsiya elektrodini tozalang, oraliqni (3–4 mm) va klapan katuşkasini tekşiring.", "Rozetka fazasi va gaz krani"),
                ApplianceError("E02", "Issiqlik almaştirgiç qizib ketişi", "Harorat keskin kötarilib avariya holatida töxtaydi.", "Aylaniş yöq (havo, filtr, nasos), issiqlik almaştirgiç quyqa bilan tölib qolgan.", "Havoni çiqaring, teskari liniyadagi qiya filtrni yuving, nasos vali aylanişini va qiziş datçigini tekşiring.", "Qiya filtr va nasos"),
                ApplianceError("E03", "Torta / tutun yöli pressostati xatosi", "Ventilyator aylanyapti (yoki töxtagan), alanga yonmayapti.", "Koaksial truba muzlagan, pressostat nayçalarida kondensat, pressostat yopişgan, ventilyatorda tok yöq.", "Tutun yölini taşqaridan tekşiring, pressostat silikon nayçalarini puflab quriting, kontaktlarni tekşiring.", "Tutun yöli va pressostat nayçalari"),
                ApplianceError("E05 / E06", "NTC datçigi xatosi (isitiş / GVS)", "Harorat notöğri körsatiladi yoki isitmaydi.", "Sim uzilişi/oksidlaniş yoki datçik qarşiligi özgargan (me’yor ~10 kOm 25°C da).", "Multimetr bilan NTC qarşiligini ölçang, klemmlarni tozalang, xato bölsa almaştiring.", "NTC datçik ulagiçi"),
                ApplianceError("E10", "Suv bosimi past", "Manometrda < 0.8 bar, qozon bloklangan.", "Tizimda oqiq, bosim tuşgan, kengayiş bakidan havo çiqib ketgan, bosim datçigi nosoz.", "Tizimni 1.3–1.5 bar gaça töldiring. Yana tuşsa — oqiqni qidiring va kengayiş bakidagi havoni tekşiring.", "Manometr va oqiqlar"),
                ApplianceError("E25 / E26", "Suv aylanişi yetarli emas", "Gorelka yoqilişida harorat tez sakraydi.", "Nasos qisilgan, filtr tölib qolgan yoki konturda havo bor.", "Nasos valini otvyortka bilan aylantiring, filtrni tozalang, havoni çiqaring.", "Nasos vali va filtr"),
                ApplianceError("E35", "Soxta alanga (parazit)", "Gaz yopiq bölsa ham alangani köradi.", "Platada/elektrodda namlik, ionizatsiya simi teşilgan.", "Elektrod va platani quriting, sim izolyatsiyasi va yerga ulanişni tekşiring.", "Elektrod va yerga ulaniş")
            )
        ),
        ApplianceBrand(
            id = "navien",
            name = "Navien",
            typesNote = "Deluxe / Ace / Coaxial / Atmo (turbo va atmosferali, Özbekistonda juda ommabop)",
            errors = listOf(
                ApplianceError("02 / E002", "Suv bosimi / sathi past", "Öt oldiriş başlanmaydi, 02 miltillaydi.", "Tizimda havo, bosim me’yordan past, isitiş oqim datçigi (flajok) qisilgan.", "1.2–1.5 bar gaça töldiring, havoni çiqaring. Isitiş oqim datçigini tekşirib tozalang.", "Bosim va oqim datçigi"),
                ApplianceError("03 / E003", "Alanga signali yöq", "3 marta öt oldirişga urinadi va xatoga ötadi.", "Gaz, alanga datçigi kir, öt oldiriş transformatori nosoz, gaz klapani qisilgan.", "Gaz kelayotganini tekşiring, elektrod va datçikni tozalang, gaz bosimini va klapan katuşkalarini tekşiring.", "Gaz krani va elektrodlar"),
                ApplianceError("04 / E004", "Soxta alanga / datçik KZ", "Yoqiliş bilanoq avariyaga tuşadi.", "Alanga datçigida qurum/teşiliş, platada namlik.", "Alanga datçigini tekşiring/almaştiring, platani közdan keçiring.", "Alanga datçigi"),
                ApplianceError("10 / E010", "Tutun yöli / APS nosozligi", "Ventilyator şovqin soladi yoki töxtagan, 10 xatosi.", "Koaksial tutun yölida tiqiliş/muz, APS (havo datçigi) nayçalarida kondensat, kuchsiz ventilyator.", "Tutun yölini tozalang, APS nayçalarini yechib quriting, ventilyator parragini tekşiring.", "APS nayçalari va tutun yöli"),
                ApplianceError("12 / E012", "İş vaqtida alanga yöqolişi", "Yonadi va bir neça soniyadan söng öçadi.", "Gaz bosimi beqaror, gorelka kir, elektrod kir, DIP-kaliçlar notöğri.", "Gaz bosimini (ayniqsa qişda!) tekşiring, gorelka va ionizatsiya elektrodini tozalang.", "Gaz bosimi va gorelka"),
                ApplianceError("13 / E013", "Isitiş oqim datçigi KZ", "Yoqiliş bilanoq xato beradi.", "Oqim datçigi flajogi yuqori holatda (kir tufayli) qisilib qolgan.", "Qozondan suvni töking, isitiş oqim datçigini yechib yuving.", "Isitiş oqim datçigi"),
                ApplianceError("16 / E016", "Qozon qizib ketişi", "Harorat 95–100°C dan yuqori, issiqlik almaştirgiçda taqillaş.", "Birlamçi issiqlik almaştirgiç tiqilgan, nasos işdan çiqgan, uç yölli klapan qisilgan.", "Filtr, nasos va uç yölli klapanni tekşiring; şovqin bölsa almaştirgiçni yuving.", "Nasos va uç yölli klapan")
            )
        ),
        ApplianceBrand(
            id = "ariston",
            name = "Ariston",
            typesNote = "Clas X / Genus / Cares X / Egis Plus (turbo, atmo, kondensatsion)",
            errors = listOf(
                ApplianceError("101", "Birlamçi kontur qizib ketişi", "Yuqori harorat tufayli öçiş.", "Aylaniş yöq, havo, filtr yoki almaştirgiç tiqilgan.", "Havoni çiqaring, filtrni tozalang, nasosni tekşiring.", "Filtr va nasos"),
                ApplianceError("108", "Suv bosimi yetarli emas", "Ekranda 108, suv qöşişni talab qiladi.", "Bosim < 0.8 bar, oqiq, bosim datçigi nosoz.", "1.2–1.5 bar gaça töldiring; kengayiş bakini tekşiring.", "Manometr"),
                ApplianceError("501", "Öt oldirişda alanga yöq", "Uçqun çiqadi, keyin 501 xatosi.", "Gaz yöq, vilka fazasi, ionizatsiya elektrodi, gaz klapani.", "Vilkani aylantirib ulang, gazni tekşiring, elektrodni tozalang.", "Rozetka fazasi va gaz"),
                ApplianceError("601 / 607", "Torta / pressostat xatosi", "Ventilyator kerakli rejimga çiqmayapti yoki nayçalarda suv.", "Tutun yöli, pressostat nayçalarida kondensat, ventilyator relesi.", "Nayçalarni puflang, tutun yöli va pressostat kontaktlarini tekşiring.", "Pressostat nayçalari"),
                ApplianceError("201 / 205", "NTC nosozligi (OV / GVS)", "Haroratni notöğri öqiydi.", "NTC datçigi uzilişi yoki qisqa tutaşuv.", "Qarşilikni ölçang (~10 kOm 25°C da) va almaştiring.", "NTC datçigi")
            )
        ),
        ApplianceBrand(
            id = "vaillant",
            name = "Vaillant",
            typesNote = "turboTEC / atmoTEC / ecoTEC (pro / plus)",
            errors = listOf(
                ApplianceError("F.22", "Suv yöq / quruq işlaş", "İşga tuşmaydi, F.22 miltillaydi.", "Bosim < 0.6 bar, havo, bosim datçigi xatosi.", "1.3–1.5 bar gaça töldiring, oqiq va bakni tekşiring.", "Manometr"),
                ApplianceError("F.28", "Öt oldiriş muvaffaqiyatsiz", "Urinadi va F.28 da töxtaydi.", "Gaz, gaz klapani, ionizatsiya elektrodi, past kuçlaniş, yerga ulaniş.", "Gaz va kuçlanişni (stabilizator!) tekşiring, elektrodlarni tozalang.", "Stabilizator va gaz"),
                ApplianceError("F.29", "İş vaqtida alanga öçdi", "Qiziş paytida öçadi.", "Ionizatsiya yöqolişi, gaz bosimi tuşişi, tutun yöli.", "Gaz bosimi va yerga ulanişni tekşiring, elektrodni tozalang.", "Elektrod va gaz"),
                ApplianceError("F.75", "Nasos yoqilganda bosim sakraşi yöq", "5 marta urinadi, keyin F.75.", "Suv bosim datçigi tiqilgan, havo, kuchsiz nasos.", "Bosim datçigini tozalang yoki almaştiring, havoni çiqaring.", "Bosim datçigi"),
                ApplianceError("F.32 / F.33", "Ventilyator / pressostat xatosi", "Tortani körmayapti.", "Tutun yöli, nayçalarda kondensat, ventilyator.", "Tutun yöli va pressostat nayçalarini tozalang.", "Tutun yöli")
            )
        ),
        ApplianceBrand(
            id = "protherm",
            name = "Protherm",
            typesNote = "Panther (Pantera) / Gepard / Lynx (Rys)",
            errors = listOf(
                ApplianceError("F.22", "Bosim past", "İşga tuşmaydi.", "Oqiq yoki havo, bosim < 0.8 bar.", "1.3–1.5 bar gaça töldiring, kengayiş bakini tekşiring.", "Manometr"),
                ApplianceError("F.28", "Alanga yöq", "Çiqillaydi va xatoga ötadi.", "Gaz yöq, ionizatsiya elektrodi, kuçlaniş pasayişi.", "Gazni tekşiring, elektrodni tozalang, stabilizator işlating.", "Gaz va stabilizator"),
                ApplianceError("F.20", "Qizib ketiş", "Avariya termostati işga tuşadi.", "Aylaniş yöq, havo, issiqlik almaştirgiç tiqilgan.", "Filtr, nasos va tizimdagi havoni tekşiring.", "Filtr va nasos"),
                ApplianceError("F.75", "Bosim datçigidan signal yöq", "Nasos yoqilganda töxtaydi.", "Bosim datçigi tiqilgan yoki havo.", "Havoni çiqaring, bosim datçigini tozalang/almaştiring.", "Bosim datçigi")
            )
        ),
        ApplianceBrand(
            id = "bosch_buderus",
            name = "Bosch / Buderus",
            typesNote = "Bosch Gaz 6000 W / Condens · Buderus Logamax U072",
            errors = listOf(
                ApplianceError("EA", "Alanga / ionizatsiya yöq", "Öt oldiriş yöq, ekranda EA.", "Gaz, ionizatsiya elektrodi, faza teskari, sifon tiqilgan (kondensatsion).", "Gaz va fazani tekşiring, elektrodni tozalang va klapanni tekşiring.", "Gaz va faza"),
                ApplianceError("C6 / C7", "Ventilyator / pressostat", "Torta signali yöq.", "Tutun yöli, nayçalarda kondensat, ventilyator bosqiçi notöğri.", "Nayçalarni quriting, tutun yöli va ventilyator sozlamasini tekşiring.", "Pressostat nayçalari"),
                ApplianceError("CE", "Suv bosimi past", "Bosim < 0.8 bar.", "Suv kam yoki oqiq.", "Tizimni 1.3–1.5 bar gaça töldiring.", "Manometr"),
                ApplianceError("A7 / C1 / 3Y", "GVS datçigi / torta xatosi", "GVS harorati yoki tutun yöli buzilişi.", "NTC GVS yoki pressostat.", "NTC GVS ni tekşiring (~10 kOm 25°C da) va ulagiçlarni tekşiring.", "NTC GVS datçigi")
            )
        ),
        ApplianceBrand(
            id = "rinnai",
            name = "Rinnai",
            typesNote = "RB-EMF / GMF / RMF (majburiy havo berişli ikki konturli)",
            errors = listOf(
                ApplianceError("11", "Alanga yöq", "Gorelka yonmaydi.", "Gaz, elektrod, gaz klapani.", "Gazni tekşiring va öt oldiriş/ionizatsiya elektrodlarini tozalang.", "Gaz krani"),
                ApplianceError("12", "Alanga yöqolişi", "Yonadi va öçadi.", "Gaz bosimi, kir gorelka, alanga datçigi.", "Gaz bosimini tekşiring va gorelkani tozalang.", "Gaz bosimi"),
                ApplianceError("14", "Qizib ketiş (saqlovçi)", "Avariya töxtaşi.", "Aylaniş yöq, quyqa, nasos.", "Filtr, nasos va suv sathini tekşiring.", "Nasos va filtr"),
                ApplianceError("16", "Almaştirgiç harorati oşişi", "Qaynaşdan himoya.", "Almaştirgiç tiqilishi yoki datçik xatosi.", "Aylaniş va harorat datçigini tekşiring.", "Filtr va NTC"),
                ApplianceError("43", "Suv bosimi past", "Suv qöşiş kerak.", "Suv yöq yoki oqiq.", "Tizimni me’yor gaça töldiring.", "Töldiriş krani"),
                ApplianceError("99", "Kamera / tutun yöli tölib qolgan", "Yoniş böyiça töxtaş.", "Tutun yöli, parrak, kamerada çang.", "Tutun yöli va yoniş kamerasini tozalang.", "Tutun yöli")
            )
        ),
        ApplianceBrand(
            id = "viessmann",
            name = "Viessmann",
            typesNote = "Vitopend 100-W / Vitodens 100-W",
            errors = listOf(
                ApplianceError("F4", "Alanga signali yöq", "Öt oldirişda töxtaydi.", "Gaz yöq, ionizatsiya elektrodi, gaz klapani.", "Gaz, elektrod, yerga ulaniş va klapanni tekşiring.", "Gaz va elektrod"),
                ApplianceError("F5", "Havo bosim relesi (pressostat)", "Ventilyator yoqilganda tutaşmaydi.", "Tutun yöli, nayçalarda kondensat, pressostat.", "Pressostat nayçalarini puflang, tutun yölini tekşiring.", "Pressostat nayçalari"),
                ApplianceError("F2", "Qizib ketiş", "Harorat çegaralovçisi işga tuşgan.", "Tizimda havo, nasos, tiqiliş.", "Havoni çiqaring, nasos va filtrni tekşiring.", "Nasos"),
                ApplianceError("F38", "Qozon harorat datçigi xatosi", "Harorat körsatilmaydi.", "NTC uzilişi / KZ.", "Ulagiç va datçik qarşiligini tekşiring.", "NTC datçigi")
            )
        ),
        ApplianceBrand(
            id = "immergas",
            name = "Immergas",
            typesNote = "Eolo Star / Eolo Mythos / Nike Star",
            errors = listOf(
                ApplianceError("01", "Öt oldiriş blokirovkasi", "Yonmaydi.", "Gaz, faza, ionizatsiya elektrodi.", "Vilkani aylantiring, gazni tekşiring, elektrodni tozalang.", "Faza va gaz"),
                ApplianceError("02", "Qizib ketiş", "Termostat töxtatdi.", "Nasos, filtr, havo.", "Aylaniş va filtrni tekşiring.", "Filtr"),
                ApplianceError("03", "Torta yöq / pressostat", "Tutun yöli xatosi.", "Nayçalarda kondensat, trubada muz.", "Nayçalarni quriting, tutun yölini tozalang.", "Tutun yöli"),
                ApplianceError("10", "Suv bosimi past", "Bosim < 0.8 bar.", "Oqiq yoki havo.", "1.2–1.5 bar gaça töldiring.", "Manometr")
            )
        ),
        ApplianceBrand(
            id = "ferroli",
            name = "Ferroli",
            typesNote = "Divabel / Fortuna / Domiproject",
            errors = listOf(
                ApplianceError("A01", "Alanga yöq", "Alangani körmaydi.", "Gaz, elektrod, fazirovka.", "Gaz, elektrod va vilkani tekşiring.", "Gaz va faza"),
                ApplianceError("A03", "Issiqlik almaştirgiç qizib ketişi", "Tez qiziş va töxtaş.", "Aylaniş yöq, quyqa.", "Nasos va teskari filtrni tekşiring.", "Filtr"),
                ApplianceError("F05", "Ventilyator / pressostat xatosi", "Gorelkani yoqmaydi.", "Tutun yöli, pressostat nayçalari.", "Nayçalarni puflang, tortani tekşiring.", "Nayçalar"),
                ApplianceError("F37", "Bosim past", "0.8 bar dan kam.", "Oqiq, kengayiş baki.", "1.3–1.5 bar gaça töldiring.", "Manometr")
            )
        ),
        ApplianceBrand(
            id = "daewoo_kiturami",
            name = "Daewoo Gasboiler / Kiturami",
            typesNote = "Daewoo DGB · Kiturami World Alpha / Twin Alpha",
            errors = listOf(
                ApplianceError("E1 / 01", "Alanga / öt oldiriş yöq", "Urinadi va töxtaydi.", "Gaz, fotodatçik / alanga elektrodi.", "Gazni tekşiring, fotodatçik yoki elektrodni tozalang.", "Gaz va alanga datçigi"),
                ApplianceError("E2 / 02", "Oqiq / qizib ketiş", "Himoya işga tuşadi.", "Aylaniş yöq yoki datçik nosoz.", "Nasos, filtr va havoni tekşiring.", "Aylaniş"),
                ApplianceError("E4 / 04", "Harorat datçigi xatosi", "Notöğri körsatkiç.", "Isitiş / GVS NTC.", "Simni tekşiring va NTC ni almaştiring.", "NTC"),
                ApplianceError("E8 / 08", "Torta yöq / ventilyator", "Tutun çiqiş buzilişi.", "Tutun yöli yoki havo datçigi.", "Truba va datçik nayçalarini tozalang.", "Tutun yöli")
            )
        ),
        ApplianceBrand(
            id = "hubert_airfel",
            name = "Hubert / Airfel / Demrad / Mizudo",
            typesNote = "Ommabop byudjet turbirlangan ikki konturli qozonlar",
            errors = listOf(
                ApplianceError("E1 / E01", "Alanga yöq", "Gorelka yonmaydi.", "Gaz, faza, ionizatsiya elektrodi.", "Gaz, faza va elektrodni tekşiring.", "Gaz va elektrod"),
                ApplianceError("E2 / E02", "Qizib ketiş", "Avariya töxtaşi.", "Aylaniş yöq, havo.", "Havoni çiqaring, filtrni tozalang.", "Filtr"),
                ApplianceError("E3 / E03", "Tutun yöli / pressostat", "Torta signali yöq.", "Tutun yöli yoki nayçalarda kondensat.", "Nayçalarni puflang va tutun yölini tozalang.", "Nayçalar"),
                ApplianceError("E4 / E04", "Suv bosimi past", "Suv qöşiş talab qilinadi.", "Oqiq yoki havo.", "1.2–1.5 bar gaça töldiring.", "Manometr")
            )
        )
    )
}
