package com.construction.costcalculator.data

import android.content.Context
import com.construction.costcalculator.model.CurrencyOption
import com.construction.costcalculator.model.FinishingLevel
import com.construction.costcalculator.model.FinishingRates
import com.construction.costcalculator.model.FoundationType
import com.construction.costcalculator.model.LibyaRegion
import com.construction.costcalculator.model.MaterialPrices
import com.construction.costcalculator.model.ProjectInput
import com.construction.costcalculator.model.SlabType
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class ProjectRepository(private val context: Context) {

    private val storageFile: File
        get() = File(context.filesDir, "saved_projects.json")

    fun loadProjects(): List<ProjectInput> {
        if (!storageFile.exists()) return emptyList()
        return try {
            val raw = storageFile.readText()
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    add(fromJson(arr.getJSONObject(i)))
                }
            }.sortedByDescending { it.updatedAtMillis }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveProject(project: ProjectInput): List<ProjectInput> {
        val current = loadProjects().toMutableList()
        val updated = project.copy(updatedAtMillis = System.currentTimeMillis())
        val idx = current.indexOfFirst { it.id == updated.id }
        if (idx >= 0) {
            current[idx] = updated
        } else {
            current.add(0, updated)
        }
        persist(current)
        return current.sortedByDescending { it.updatedAtMillis }
    }

    fun deleteProject(projectId: String): List<ProjectInput> {
        val current = loadProjects().filterNot { it.id == projectId }
        persist(current)
        return current
    }

    private fun persist(projects: List<ProjectInput>) {
        val arr = JSONArray()
        projects.forEach { arr.put(toJson(it)) }
        storageFile.writeText(arr.toString())
    }

    private fun toJson(p: ProjectInput): JSONObject = JSONObject().apply {
        put("id", p.id)
        put("projectName", p.projectName)
        put("landAreaSqm", p.landAreaSqm)
        put("buildingFootprintSqm", p.buildingFootprintSqm)
        put("floorsCount", p.floorsCount)
        put("hasBasement", p.hasBasement)
        put("floorHeightMeters", p.floorHeightMeters)
        put("foundationType", p.foundationType.name)
        put("slabType", p.slabType.name)
        put("finishingLevel", p.finishingLevel.name)
        put("currency", p.currency.name)
        put("libyaRegion", p.libyaRegion.name)
        put("autoSyncLibyaPrices", p.autoSyncLibyaPrices)
        put("contingencyPercent", p.contingencyPercent)
        put("updatedAtMillis", p.updatedAtMillis)
        put("prices", JSONObject().apply {
            put("steelPricePerTon", p.prices.steelPricePerTon)
            put("cementPricePerBag", p.prices.cementPricePerBag)
            put("sandPricePerCubicMeter", p.prices.sandPricePerCubicMeter)
            put("gravelPricePerCubicMeter", p.prices.gravelPricePerCubicMeter)
            put("blockPricePerThousand", p.prices.blockPricePerThousand)
            put("skeletonLaborPerSqm", p.prices.skeletonLaborPerSqm)
            put("excavationPerCubicMeter", p.prices.excavationPerCubicMeter)
            put("waterproofingPerSqm", p.prices.waterproofingPerSqm)
        })
        put("finishingRates", JSONObject().apply {
            put("plasteringPerSqm", p.finishingRates.plasteringPerSqm)
            put("plumbingPerSqm", p.finishingRates.plumbingPerSqm)
            put("electricalPerSqm", p.finishingRates.electricalPerSqm)
            put("flooringPerSqm", p.finishingRates.flooringPerSqm)
            put("paintingPerSqm", p.finishingRates.paintingPerSqm)
            put("carpentryAndAluminumPerSqm", p.finishingRates.carpentryAndAluminumPerSqm)
            put("roofInsulationPerSqm", p.finishingRates.roofInsulationPerSqm)
        })
    }

    private fun fromJson(obj: JSONObject): ProjectInput {
        val currency = runCatching { CurrencyOption.valueOf(obj.getString("currency")) }
            .getOrDefault(CurrencyOption.LYD)
        val pricesObj = obj.optJSONObject("prices")
        val ratesObj = obj.optJSONObject("finishingRates")

        val defaultPrices = MaterialPrices.defaultFor(currency)
        val defaultRates = FinishingRates.defaultFor(currency)

        val prices = if (pricesObj != null) {
            MaterialPrices(
                steelPricePerTon = pricesObj.optDouble("steelPricePerTon", defaultPrices.steelPricePerTon),
                cementPricePerBag = pricesObj.optDouble("cementPricePerBag", defaultPrices.cementPricePerBag),
                sandPricePerCubicMeter = pricesObj.optDouble("sandPricePerCubicMeter", defaultPrices.sandPricePerCubicMeter),
                gravelPricePerCubicMeter = pricesObj.optDouble("gravelPricePerCubicMeter", defaultPrices.gravelPricePerCubicMeter),
                blockPricePerThousand = pricesObj.optDouble("blockPricePerThousand", defaultPrices.blockPricePerThousand),
                skeletonLaborPerSqm = pricesObj.optDouble("skeletonLaborPerSqm", defaultPrices.skeletonLaborPerSqm),
                excavationPerCubicMeter = pricesObj.optDouble("excavationPerCubicMeter", defaultPrices.excavationPerCubicMeter),
                waterproofingPerSqm = pricesObj.optDouble("waterproofingPerSqm", defaultPrices.waterproofingPerSqm)
            )
        } else defaultPrices

        val rates = if (ratesObj != null) {
            FinishingRates(
                plasteringPerSqm = ratesObj.optDouble("plasteringPerSqm", defaultRates.plasteringPerSqm),
                plumbingPerSqm = ratesObj.optDouble("plumbingPerSqm", defaultRates.plumbingPerSqm),
                electricalPerSqm = ratesObj.optDouble("electricalPerSqm", defaultRates.electricalPerSqm),
                flooringPerSqm = ratesObj.optDouble("flooringPerSqm", defaultRates.flooringPerSqm),
                paintingPerSqm = ratesObj.optDouble("paintingPerSqm", defaultRates.paintingPerSqm),
                carpentryAndAluminumPerSqm = ratesObj.optDouble("carpentryAndAluminumPerSqm", defaultRates.carpentryAndAluminumPerSqm),
                roofInsulationPerSqm = ratesObj.optDouble("roofInsulationPerSqm", defaultRates.roofInsulationPerSqm)
            )
        } else defaultRates

        return ProjectInput(
            id = obj.getString("id"),
            projectName = obj.optString("projectName", "مشروع"),
            landAreaSqm = obj.optDouble("landAreaSqm", 250.0),
            buildingFootprintSqm = obj.optDouble("buildingFootprintSqm", 160.0),
            floorsCount = obj.optInt("floorsCount", 2),
            hasBasement = obj.optBoolean("hasBasement", false),
            floorHeightMeters = obj.optDouble("floorHeightMeters", 3.2),
            foundationType = runCatching { FoundationType.valueOf(obj.getString("foundationType")) }
                .getOrDefault(FoundationType.ISOLATED_FOOTINGS),
            slabType = runCatching { SlabType.valueOf(obj.getString("slabType")) }
                .getOrDefault(SlabType.HOLLOW_BLOCK),
            finishingLevel = runCatching { FinishingLevel.valueOf(obj.getString("finishingLevel")) }
                .getOrDefault(FinishingLevel.MEDIUM),
            currency = currency,
            libyaRegion = runCatching { LibyaRegion.valueOf(obj.optString("libyaRegion", LibyaRegion.LIBYA_AVG.name)) }
                .getOrDefault(LibyaRegion.LIBYA_AVG),
            autoSyncLibyaPrices = obj.optBoolean("autoSyncLibyaPrices", true),
            contingencyPercent = obj.optDouble("contingencyPercent", 10.0),
            prices = prices,
            finishingRates = rates,
            updatedAtMillis = obj.optLong("updatedAtMillis", System.currentTimeMillis())
        )
    }
}
