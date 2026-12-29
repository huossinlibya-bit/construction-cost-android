package com.construction.costcalculator.engine

import com.construction.costcalculator.model.CalculationResult
import com.construction.costcalculator.model.CostCategoryItem
import com.construction.costcalculator.model.CostGroup
import com.construction.costcalculator.model.MaterialQuantities
import com.construction.costcalculator.model.ProjectInput
import kotlin.math.ceil
import kotlin.math.max

object ConstructionCalculator {

    fun calculate(input: ProjectInput): CalculationResult {
        val footprint = max(10.0, input.buildingFootprintSqm)
        val aboveFloors = max(1, input.floorsCount)
        val effectiveFloors = aboveFloors + if (input.hasBasement) 1 else 0
        val totalBuiltArea = footprint * effectiveFloors
        val heightFactor = (input.floorHeightMeters.coerceIn(2.6, 5.0)) / 3.2

        // 1. Excavation & Foundations
        val excavationDepth = if (input.hasBasement) 3.2 else 1.5
        val excavationVolume = footprint * 1.15 * excavationDepth
        val excavationCost = excavationVolume * input.prices.excavationPerCubicMeter

        // Plain concrete (lean concrete / نظافة) + Reinforced foundation concrete
        val leanConcreteVol = footprint * 0.10
        val foundationConcreteVol = footprint * input.foundationType.concreteFactor *
            (1.0 + (aboveFloors - 1) * 0.12)
        val foundationSteelTons = (foundationConcreteVol * input.foundationType.steelKgPerCubicMeter) / 1000.0
        val basementWallsConcreteVol = if (input.hasBasement) footprint * 0.18 else 0.0
        val basementWallsSteelTons = if (input.hasBasement) (basementWallsConcreteVol * 110.0) / 1000.0 else 0.0

        val totalFoundationConcrete = leanConcreteVol + foundationConcreteVol + basementWallsConcreteVol
        val totalFoundationSteel = foundationSteelTons + basementWallsSteelTons
        val foundationWaterproofingArea = footprint * (if (input.hasBasement) 1.8 else 0.65)
        val foundationWaterproofingCost = foundationWaterproofingArea * input.prices.waterproofingPerSqm

        // 2. Superstructure (Columns, Beams, Slabs, Stairs)
        // Columns ~ 0.075 m3/m2 per floor adjusted by height & floor count
        val columnsConcretePerFloor = footprint * 0.075 * heightFactor * (1.0 + (effectiveFloors - 1) * 0.05)
        val slabsConcretePerFloor = footprint * input.slabType.concreteThicknessM
        val stairsConcretePerFloor = 3.2 * heightFactor

        val superstructureConcrete = (columnsConcretePerFloor + slabsConcretePerFloor + stairsConcretePerFloor) * effectiveFloors
        val columnsSteelTons = (columnsConcretePerFloor * effectiveFloors * 135.0) / 1000.0
        val slabsSteelTons = ((slabsConcretePerFloor + stairsConcretePerFloor) * effectiveFloors * input.slabType.steelKgPerCubicMeter) / 1000.0
        val superstructureSteel = columnsSteelTons + slabsSteelTons

        // Total Structural Concrete & Materials (350 kg cement = 7 bags/m3, 0.45 m3 sand/m3, 0.85 m3 gravel/m3)
        val totalStructuralConcrete = totalFoundationConcrete + superstructureConcrete
        val totalSteelTons = totalFoundationSteel + superstructureSteel

        val concreteCementBags = totalStructuralConcrete * 7.0
        val concreteSandVol = totalStructuralConcrete * 0.45
        val concreteGravelVol = totalStructuralConcrete * 0.85

        // 3. Masonry (Walls & Partitions)
        // Typical wall area is ~1.15 * floor area * heightFactor
        val wallAreaTotal = totalBuiltArea * 1.15 * heightFactor
        val blocksPerSqm = 13.5 // standard 20x40x20cm block with mortar allowance
        val totalBlocks = ceil(wallAreaTotal * blocksPerSqm)
        // Mortar for masonry: ~0.03 m3/m2 wall, ~6 bags cement per m3 mortar
        val mortarVol = wallAreaTotal * 0.03
        val masonrySandVol = mortarVol * 1.05
        val masonryCementBags = mortarVol * 6.0

        val totalCementBags = concreteCementBags + masonryCementBags
        val totalSandVol = concreteSandVol + masonrySandVol
        val totalGravelVol = concreteGravelVol

        // Costs for Foundations, Skeleton, Masonry
        val foundationMaterialsCost = (totalFoundationConcrete * (7.0 * input.prices.cementPricePerBag +
            0.45 * input.prices.sandPricePerCubicMeter +
            0.85 * input.prices.gravelPricePerCubicMeter)) +
            (totalFoundationSteel * input.prices.steelPricePerTon)

        val foundationTotalCost = excavationCost + foundationMaterialsCost + foundationWaterproofingCost

        val superstructureMaterialsCost = (superstructureConcrete * (7.0 * input.prices.cementPricePerBag +
            0.45 * input.prices.sandPricePerCubicMeter +
            0.85 * input.prices.gravelPricePerCubicMeter)) +
            (superstructureSteel * input.prices.steelPricePerTon)

        val skeletonLaborCost = totalBuiltArea * input.prices.skeletonLaborPerSqm
        val skeletonTotalCost = superstructureMaterialsCost + skeletonLaborCost

        val masonryMaterialsCost = ((totalBlocks / 1000.0) * input.prices.blockPricePerThousand) +
            (masonryCementBags * input.prices.cementPricePerBag) +
            (masonrySandVol * input.prices.sandPricePerCubicMeter)

        val totalSkeletonStageCost = foundationTotalCost + skeletonTotalCost + masonryMaterialsCost

        val breakdown = mutableListOf(
            CostCategoryItem(
                title = "الحفر والأساسات والعزل",
                group = CostGroup.FOUNDATION,
                cost = foundationTotalCost,
                details = "حفر ${formatNum(excavationVolume)} م³ • خرسانة ${formatNum(totalFoundationConcrete)} م³ • حديد ${formatNum(totalFoundationSteel)} طن"
            ),
            CostCategoryItem(
                title = "الهيكل الخرساني والمصنعية",
                group = CostGroup.SKELETON,
                cost = skeletonTotalCost,
                details = "خرسانة ${formatNum(superstructureConcrete)} م³ • حديد ${formatNum(superstructureSteel)} طن • مصنعية ${formatNum(totalBuiltArea)} م²"
            ),
            CostCategoryItem(
                title = "أعمال المباني والطوب",
                group = CostGroup.MASONRY,
                cost = masonryMaterialsCost,
                details = "${formatInt(totalBlocks)} بلوكة/طوبة • أسمنت ${formatInt(masonryCementBags)} كيس"
            )
        )

        // 4. Finishing Stages
        var totalFinishingCost = 0.0
        if (input.finishingLevel.includesFinishing) {
            val mult = input.finishingLevel.multiplier
            val rates = input.finishingRates

            val plasterCost = totalBuiltArea * rates.plasteringPerSqm * mult
            val plumbingCost = totalBuiltArea * rates.plumbingPerSqm * mult
            val electricalCost = totalBuiltArea * rates.electricalPerSqm * mult
            val flooringCost = totalBuiltArea * rates.flooringPerSqm * mult
            val paintingCost = totalBuiltArea * rates.paintingPerSqm * mult
            val carpentryCost = totalBuiltArea * rates.carpentryAndAluminumPerSqm * mult
            val roofInsulationCost = footprint * rates.roofInsulationPerSqm * mult

            totalFinishingCost = plasterCost + plumbingCost + electricalCost +
                flooringCost + paintingCost + carpentryCost + roofInsulationCost

            breakdown.addAll(
                listOf(
                    CostCategoryItem(
                        title = "اللياسة (المحارة)",
                        group = CostGroup.FINISHING,
                        cost = plasterCost,
                        details = "مساحة البناء ${formatNum(totalBuiltArea)} م²"
                    ),
                    CostCategoryItem(
                        title = "السباكة والتأسيس الصحي",
                        group = CostGroup.FINISHING,
                        cost = plumbingCost,
                        details = "تمديدات ومواد صحية (${input.finishingLevel.arabicName})"
                    ),
                    CostCategoryItem(
                        title = "الكهرباء والتأسيس",
                        group = CostGroup.FINISHING,
                        cost = electricalCost,
                        details = "تمديدات ولوحات وإنارة"
                    ),
                    CostCategoryItem(
                        title = "الأرضيات والسيراميك",
                        group = CostGroup.FINISHING,
                        cost = flooringCost,
                        details = "بلاط وسيراميك ورخام"
                    ),
                    CostCategoryItem(
                        title = "الدهانات والديكورات",
                        group = CostGroup.FINISHING,
                        cost = paintingCost,
                        details = "معجون ودهان وأسقف"
                    ),
                    CostCategoryItem(
                        title = "الأبواب والشبابيك",
                        group = CostGroup.FINISHING,
                        cost = carpentryCost,
                        details = "نجارة وألمنيوم وزجاج"
                    ),
                    CostCategoryItem(
                        title = "عزل السطح النهائي",
                        group = CostGroup.FINISHING,
                        cost = roofInsulationCost,
                        details = "عزل مائي وحراري لمساحة ${formatNum(footprint)} م²"
                    )
                )
            )
        }

        val subtotal = totalSkeletonStageCost + totalFinishingCost
        val contingencyRate = input.contingencyPercent.coerceIn(0.0, 50.0) / 100.0
        val contingencyCost = subtotal * contingencyRate
        val grandTotal = subtotal + contingencyCost

        if (contingencyCost > 0.0) {
            breakdown.add(
                CostCategoryItem(
                    title = "احتياطي الطوارئ (${formatNum(input.contingencyPercent)}%)",
                    group = CostGroup.CONTINGENCY,
                    cost = contingencyCost,
                    details = "للتغيرات السعرية وأعمال غير متوقعة"
                )
            )
        }

        return CalculationResult(
            totalBuiltAreaSqm = totalBuiltArea,
            effectiveFloors = effectiveFloors,
            totalSkeletonCost = totalSkeletonStageCost,
            totalFinishingCost = totalFinishingCost,
            subtotalCost = subtotal,
            contingencyCost = contingencyCost,
            grandTotalCost = grandTotal,
            costPerSqm = grandTotal / totalBuiltArea,
            skeletonCostPerSqm = totalSkeletonStageCost / totalBuiltArea,
            quantities = MaterialQuantities(
                excavationCubicMeters = excavationVolume,
                concreteCubicMeters = totalStructuralConcrete,
                steelTons = totalSteelTons,
                cementBags = totalCementBags,
                sandCubicMeters = totalSandVol,
                gravelCubicMeters = totalGravelVol,
                blocksCount = totalBlocks
            ),
            breakdown = breakdown
        )
    }

    private fun formatNum(v: Double): String = String.format(java.util.Locale.US, "%.1f", v)
    private fun formatInt(v: Double): String = String.format(java.util.Locale.US, "%,d", v.toLong())
}
