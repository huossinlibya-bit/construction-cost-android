package com.construction.costcalculator.model

import java.util.UUID

enum class CurrencyOption(val arabicName: String, val symbol: String) {
    LYD("دينار ليبي", "د.ل"),
    SAR("ريال سعودي", "ر.س"),
    EGP("جنيه مصري", "ج.م"),
    AED("درهم إماراتي", "د.إ"),
    USD("دولار أمريكي", "$"),
    EUR("يورو", "€")
}

enum class LibyaRegion(val arabicName: String) {
    LIBYA_AVG("متوسط السوق الليبي"),
    TRIPOLI("طرابلس والمنطقة الغربية"),
    MISRATA("مصراتة والوسطى"),
    BENGHAZI("بنغازي والمنطقة الشرقية"),
    SABHA("سبها والمنطقة الجنوبية")
}

enum class FinishingLevel(
    val arabicName: String,
    val description: String,
    val multiplier: Double,
    val includesFinishing: Boolean
) {
    SKELETON_ONLY("عظم فقط", "هيكل خرساني ومباني بدون تشطيب", 0.0, false),
    ECONOMY("تشطيب اقتصادي", "تشطيب عملي بمواد اقتصادية", 1.0, true),
    MEDIUM("تشطيب متوسط (لوكس)", "توازن بين الجودة والسعر", 1.35, true),
    LUXURY("تشطيب فاخر (سوبر لوكس)", "مواد عالية الجودة وديكورات حديثة", 1.85, true)
}

enum class FoundationType(
    val arabicName: String,
    val concreteFactor: Double,
    val steelKgPerCubicMeter: Double
) {
    ISOLATED_FOOTINGS("قواعد منفصلة وسملات", 0.22, 85.0),
    RAFT("لبشة مسلحة (حصيرة)", 0.38, 105.0)
}

enum class SlabType(
    val arabicName: String,
    val concreteThicknessM: Double,
    val steelKgPerCubicMeter: Double
) {
    SOLID_SLAB("سقف خرسانة مصمتة", 0.16, 105.0),
    HOLLOW_BLOCK("سقف هوردي (بلوك مفرغ)", 0.20, 98.0),
    FLAT_SLAB("سقف فلات سلاب", 0.22, 120.0)
}

data class MaterialPrices(
    val steelPricePerTon: Double = 6050.0,
    val cementPricePerBag: Double = 41.0,
    val sandPricePerCubicMeter: Double = 85.0,
    val gravelPricePerCubicMeter: Double = 115.0,
    val blockPricePerThousand: Double = 2600.0,
    val skeletonLaborPerSqm: Double = 280.0,
    val excavationPerCubicMeter: Double = 35.0,
    val waterproofingPerSqm: Double = 55.0
) {
    companion object {
        fun defaultForLibyaRegion(region: LibyaRegion): MaterialPrices = when (region) {
            LibyaRegion.LIBYA_AVG -> MaterialPrices(6050.0, 41.0, 85.0, 115.0, 2600.0, 280.0, 35.0, 55.0)
            LibyaRegion.TRIPOLI -> MaterialPrices(6150.0, 41.0, 90.0, 120.0, 2650.0, 295.0, 38.0, 58.0)
            LibyaRegion.MISRATA -> MaterialPrices(5950.0, 40.0, 80.0, 110.0, 2500.0, 270.0, 32.0, 52.0)
            LibyaRegion.BENGHAZI -> MaterialPrices(6100.0, 42.0, 85.0, 115.0, 2600.0, 285.0, 35.0, 55.0)
            LibyaRegion.SABHA -> MaterialPrices(6400.0, 46.0, 75.0, 130.0, 2800.0, 275.0, 32.0, 60.0)
        }

        fun defaultFor(currency: CurrencyOption): MaterialPrices = when (currency) {
            CurrencyOption.LYD -> defaultForLibyaRegion(LibyaRegion.LIBYA_AVG)
            CurrencyOption.SAR -> MaterialPrices(2700.0, 16.0, 55.0, 65.0, 1800.0, 180.0, 20.0, 35.0)
            CurrencyOption.EGP -> MaterialPrices(40000.0, 200.0, 240.0, 340.0, 2900.0, 900.0, 95.0, 190.0)
            CurrencyOption.AED -> MaterialPrices(2650.0, 18.0, 60.0, 70.0, 1900.0, 200.0, 22.0, 40.0)
            CurrencyOption.USD -> MaterialPrices(750.0, 7.0, 20.0, 25.0, 550.0, 60.0, 8.0, 12.0)
            CurrencyOption.EUR -> MaterialPrices(720.0, 6.5, 19.0, 24.0, 520.0, 58.0, 7.5, 11.0)
        }
    }
}

data class FinishingRates(
    val plasteringPerSqm: Double = 85.0,
    val plumbingPerSqm: Double = 115.0,
    val electricalPerSqm: Double = 105.0,
    val flooringPerSqm: Double = 165.0,
    val paintingPerSqm: Double = 90.0,
    val carpentryAndAluminumPerSqm: Double = 145.0,
    val roofInsulationPerSqm: Double = 55.0
) {
    companion object {
        fun defaultForLibyaRegion(region: LibyaRegion): FinishingRates = when (region) {
            LibyaRegion.LIBYA_AVG -> FinishingRates(85.0, 115.0, 105.0, 165.0, 90.0, 145.0, 55.0)
            LibyaRegion.TRIPOLI -> FinishingRates(90.0, 120.0, 110.0, 175.0, 95.0, 155.0, 58.0)
            LibyaRegion.MISRATA -> FinishingRates(82.0, 110.0, 100.0, 160.0, 88.0, 140.0, 52.0)
            LibyaRegion.BENGHAZI -> FinishingRates(85.0, 115.0, 105.0, 165.0, 90.0, 145.0, 55.0)
            LibyaRegion.SABHA -> FinishingRates(85.0, 120.0, 110.0, 175.0, 95.0, 150.0, 60.0)
        }

        fun defaultFor(currency: CurrencyOption): FinishingRates = when (currency) {
            CurrencyOption.LYD -> defaultForLibyaRegion(LibyaRegion.LIBYA_AVG)
            CurrencyOption.SAR -> FinishingRates(55.0, 75.0, 70.0, 115.0, 60.0, 95.0, 40.0)
            CurrencyOption.EGP -> FinishingRates(280.0, 360.0, 340.0, 550.0, 300.0, 450.0, 180.0)
            CurrencyOption.AED -> FinishingRates(60.0, 80.0, 75.0, 125.0, 65.0, 100.0, 45.0)
            CurrencyOption.USD -> FinishingRates(18.0, 24.0, 22.0, 35.0, 20.0, 30.0, 12.0)
            CurrencyOption.EUR -> FinishingRates(17.0, 22.0, 20.0, 33.0, 19.0, 28.0, 11.0)
        }
    }
}

data class ProjectInput(
    val id: String = UUID.randomUUID().toString(),
    val projectName: String = "منزل جديد",
    val landAreaSqm: Double = 250.0,
    val buildingFootprintSqm: Double = 160.0,
    val floorsCount: Int = 2,
    val hasBasement: Boolean = false,
    val floorHeightMeters: Double = 3.2,
    val foundationType: FoundationType = FoundationType.ISOLATED_FOOTINGS,
    val slabType: SlabType = SlabType.HOLLOW_BLOCK,
    val finishingLevel: FinishingLevel = FinishingLevel.MEDIUM,
    val currency: CurrencyOption = CurrencyOption.LYD,
    val libyaRegion: LibyaRegion = LibyaRegion.LIBYA_AVG,
    val autoSyncLibyaPrices: Boolean = true,
    val contingencyPercent: Double = 10.0,
    val prices: MaterialPrices = MaterialPrices.defaultForLibyaRegion(LibyaRegion.LIBYA_AVG),
    val finishingRates: FinishingRates = FinishingRates.defaultForLibyaRegion(LibyaRegion.LIBYA_AVG),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class MaterialQuantities(
    val excavationCubicMeters: Double,
    val concreteCubicMeters: Double,
    val steelTons: Double,
    val cementBags: Double,
    val sandCubicMeters: Double,
    val gravelCubicMeters: Double,
    val blocksCount: Double
)

enum class CostGroup(val arabicName: String) {
    FOUNDATION("الحفر والأساسات"),
    SKELETON("الهيكل الخرساني"),
    MASONRY("المباني والطوب"),
    FINISHING("التشطيبات"),
    CONTINGENCY("الاحتياطي والطوارئ")
}

data class CostCategoryItem(
    val title: String,
    val group: CostGroup,
    val cost: Double,
    val details: String
)

data class CalculationResult(
    val totalBuiltAreaSqm: Double,
    val effectiveFloors: Int,
    val totalSkeletonCost: Double,
    val totalFinishingCost: Double,
    val subtotalCost: Double,
    val contingencyCost: Double,
    val grandTotalCost: Double,
    val costPerSqm: Double,
    val skeletonCostPerSqm: Double,
    val quantities: MaterialQuantities,
    val breakdown: List<CostCategoryItem>
)
