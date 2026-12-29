package com.construction.costcalculator

import com.construction.costcalculator.engine.ConstructionCalculator
import com.construction.costcalculator.model.CurrencyOption
import com.construction.costcalculator.model.FinishingLevel
import com.construction.costcalculator.model.ProjectInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConstructionCalculatorTest {

    @Test
    fun `skeleton only has zero finishing cost`() {
        val input = ProjectInput(
            buildingFootprintSqm = 150.0,
            floorsCount = 2,
            hasBasement = false,
            finishingLevel = FinishingLevel.SKELETON_ONLY,
            currency = CurrencyOption.LYD
        )
        val result = ConstructionCalculator.calculate(input)

        assertEquals(300.0, result.totalBuiltAreaSqm, 0.01)
        assertEquals(0.0, result.totalFinishingCost, 0.01)
        assertTrue(result.totalSkeletonCost > 0.0)
        assertTrue(result.quantities.steelTons > 0.0)
        assertTrue(result.quantities.cementBags > 0.0)
    }

    @Test
    fun `basement increases effective floors and excavation`() {
        val withoutBasement = ProjectInput(
            buildingFootprintSqm = 150.0,
            floorsCount = 2,
            hasBasement = false
        )
        val withBasement = withoutBasement.copy(hasBasement = true)

        val res1 = ConstructionCalculator.calculate(withoutBasement)
        val res2 = ConstructionCalculator.calculate(withBasement)

        assertEquals(2, res1.effectiveFloors)
        assertEquals(3, res2.effectiveFloors)
        assertTrue(res2.quantities.excavationCubicMeters > res1.quantities.excavationCubicMeters)
        assertTrue(res2.grandTotalCost > res1.grandTotalCost)
    }

    @Test
    fun `luxury finishing costs more than economy finishing`() {
        val economy = ProjectInput(finishingLevel = FinishingLevel.ECONOMY)
        val luxury = economy.copy(finishingLevel = FinishingLevel.LUXURY)

        val resEco = ConstructionCalculator.calculate(economy)
        val resLux = ConstructionCalculator.calculate(luxury)

        assertTrue(resLux.totalFinishingCost > resEco.totalFinishingCost)
        assertEquals(resEco.totalSkeletonCost, resLux.totalSkeletonCost, 0.01)
    }

    @Test
    fun `blueprint parser parses sample json and html documents`() {
        val sampleJson = com.construction.costcalculator.engine.BlueprintParser.toSampleJsonCode()
        val jsonResult = com.construction.costcalculator.engine.BlueprintParser.parse(sampleJson)
        assertTrue(jsonResult is com.construction.costcalculator.model.ParsedCodeResult.Blueprint)
        val bp = (jsonResult as com.construction.costcalculator.model.ParsedCodeResult.Blueprint).blueprint
        assertEquals(150.0, bp.footprintSqm, 0.01)
        assertEquals(7, bp.rooms.size)

        val html = "<!DOCTYPE html><html lang=\"ar\" dir=\"rtl\"><head><title>مخطط 150م²</title></head><body></body></html>"
        val htmlResult = com.construction.costcalculator.engine.BlueprintParser.parse(html)
        assertTrue(htmlResult is com.construction.costcalculator.model.ParsedCodeResult.HtmlDocument)
    }
}
