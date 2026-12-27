package com.ustaka.toolbox.domain.uz

import com.ustaka.toolbox.domain.ApplianceBrand
import com.ustaka.toolbox.domain.ApplianceError

/**
 * Water heaters / boilers offline database in reformed Uzbek (Ğ Ö Ş Ç).
 */
object WaterHeaterCatalogUz {
    val safetyNote = "TEN, termostat va platani tekşirişdan oldin avtomatni öçiring va bakdagi suvni töking! Yerga ulanişsiz va UZO (30 mA) siz boylerni işlatiş xavfli."

    val universalDiagnostics: List<Pair<String, String>> = listOf(
        "Suvni qizdirmayapti (indikator yoniq)" to "Kuygan TEN (qarşilik ∞) yoki termostat himoyasi öçib qolgan. Quvvatni öçirib TEN va himoya knopkasini tekşiring.",
        "Suv tok uryapti / UZO öçib qolmoqda" to "TEN korpusi teşilib suvga tok ötkazyapti (izolyatsiya megaommetr bilan tekşiriladi). Zudlik bilan almaştiring!",
        "Suv qaynaydi va taşqariga otiladi" to "Termostat yopişib qolgan yoki TEN ga quyqa (nakip) qattiq örnaşgan. Bakni tozalang, termostat va magniy anodini almaştiring.",
        "Saqlovçi klapandan suv tomçilaydi" to "Qizdirişda biroz tomçilaş me’yor. Doimiy oqsa — tarmoqda bosim yuqori (>4–5 bar), bosim reduktori örnating.",
        "Tez-tez quyqa / hid çiqadi" to "Har 1–1.5 yilda bir marta magniy anodini almaştiriş va içini tozalab yuviş şart."
    )

    val brands: List<ApplianceBrand> = listOf(
        ApplianceBrand(
            id = "wh_ariston",
            name = "Ariston",
            typesNote = "ABS VLS / Lydos / Blu / Pro (elektr, yassi va silindr)",
            errors = listOf(
                ApplianceError("E1 / E2", "Qurumda qizib ketiş / suv yöq", "Isitiş bölmayapti, displey öçib-yonadi.", "Bakda suv yöq, quyqa, termodatçik.", "Bakni suvga töldiring, TEN va termostatni tekşiring, quyqadan tozalang.", "Suv borligi va TEN"),
                ApplianceError("E3 / E4", "NTC harorat datçigi xatosi", "Harorat notöğri körsatiladi.", "Datçik uzilişi yoki qisqa tutaşuv.", "NTC qarşiligini öçang (~10 kOm), kontaktlarni tozalang.", "NTC raz’yomi"),
                ApplianceError("E10 / E11 / E12", "Quvvat platasi / rele nosozligi", "Boyler yoqilmaydi yoki öçadi.", "Kuygan kondensator, rele yoki kuçlaniş sakraşi.", "Stabilizator orqali ulang, platadagi rele va kontsentorlarni tekşiring.", "Plata quvvati"),
                ApplianceError("UZO öçadi", "TEN dan tok qaçişi", "Avtomat yoki şnur UZO öçiradi.", "TEN korpusi teşilgan.", "TEN qarşiligini korpusga tekşiring va almaştiring.", "TEN izolyatsiyasi")
            )
        ),
        ApplianceBrand(
            id = "wh_thermex",
            name = "Thermex",
            typesNote = "IF / ID / Champion / Flat (yassi zanglamaydigan bak)",
            errors = listOf(
                ApplianceError("E1", "Suv yöq / haddan taşqari qiziş", "Qizil çiroq, qizdiriş töxtaydi.", "Havo tiqilgan, quyqa yoki quruq yoqiliş.", "Havo çiqaring, TEN va termodatçikni tekşiring.", "Bakda suv va quyqa"),
                ApplianceError("E2", "TEN uzilişi yoki harorat datçigi", "Displeyda E2, suv sovuq.", "Kuygan TEN yoki NTC datçik.", "TEN va datçikni multimetr bilan tekşiring.", "TEN va NTC"),
                ApplianceError("E3", "Himoya termostati öçgan", "Suv qizimaydi.", "Qaynaş, quyqa, termostat nosozligi.", "Qayta yoqiş knopkasini tekşiring, TEN ni tozalang.", "Himoya tugmasi")
            )
        ),
        ApplianceBrand(
            id = "wh_artel_shivaki",
            name = "Artel / Shivaki",
            typesNote = "Mahalliy bozorda eng köp tarqalgan elektr boylerlar",
            errors = listOf(
                ApplianceError("E1 / E2", "Harorat datçigi / qizib ketiş", "Isitmaydi yoki öçib qoladi.", "Quyqa, datçik uzilişi, termostat.", "Bakni tozalang, NTC va termostatni tekşiring.", "Datçik va quyqa"),
                ApplianceError("Oqiş (flanets)", "Pastdan suv tomçilaydi", "TEN tagida namlik.", "Flanets rezinkasi eskirgan yoki bak teşilgan.", "Bolt va rezinkani almaştiring, bak yorilmaganini tekşiring.", "Flanets rezinkasi"),
                ApplianceError("Tok uradi", "Kran yoki korpusda tok", "UZO öçadi, sanchiq uradi.", "TEN qobiği yorilgan, yerga ulaniş yöq.", "TEN ni almaştiring va yerga ulanişni tekşiring.", "TEN izolyatsiyasi")
            )
        ),
        ApplianceBrand(
            id = "wh_atlantic",
            name = "Atlantic",
            typesNote = "Steatite (quruq TEN) / O’Pro / Ego",
            errors = listOf(
                ApplianceError("Isitmaydi", "Çiroq yoniq, suv sovuq", "Steatit TEN kuygan yoki termostat uzilgan.", "Kuygan quruq TEN yoki termostat.", "TEN qarşiligini öçang (~25–50 Om) va termostatni tekşiring.", "Steatit TEN"),
                ApplianceError("Tez soriydi", "Issiq suv kam çiqadi", "Quyqa, notöğri harorat yoki aralaştirgiç.", "Quyqali kolba, singan trubka.", "Kolbani tozalang, magniy anodini yangilang.", "Magniy anodi")
            )
        ),
        ApplianceBrand(
            id = "wh_electrolux",
            name = "Electrolux / Haier / Gorenje",
            typesNote = "Formax / Royal / Centurio / EWH",
            errors = listOf(
                ApplianceError("E1 / E2 / E3", "NTC datçigi / qizib ketiş xatosi", "Ekran xatolik körsatadi.", "Datçik, quyqa, termostat.", "NTC va TEN ni tekşiring, içini tozalang.", "NTC va TEN"),
                ApplianceError("UZO sakraydi", "Zudlik bilan öçadi", "TEN qisqa tutaşuvi.", "TEN korpusi teşilgan.", "TEN ni almaştiring.", "TEN izolyatsiyasi")
            )
        ),
        ApplianceBrand(
            id = "wh_bosch",
            name = "Bosch / Ballu / Zanussi / Oasis",
            typesNote = "Tronic / Smart / Smalto",
            errors = listOf(
                ApplianceError("E1 / E2", "Harorat datçigi / quruq yoqiliş", "Isitmaydi, signal beradi.", "Datçik, quyqa yoki havo.", "Bakni töldiring, NTC va TEN ni tekşiring.", "Suv va datçik"),
                ApplianceError("H1 / HI", "Haddan taşqari qiziş (>90°C)", "Qaynaş ovozi.", "Termostat yopişgan yoki quyqa.", "Termostat va magniy anodini almaştiring.", "Termostat")
            )
        )
    )
}
