package com.construction.costcalculator.engine

import com.construction.costcalculator.model.BlueprintRoom
import com.construction.costcalculator.model.BuildingBlueprint
import com.construction.costcalculator.model.FinishingLevel
import com.construction.costcalculator.model.FoundationType
import com.construction.costcalculator.model.ParsedCodeResult
import com.construction.costcalculator.model.SlabType
import org.json.JSONObject

object BlueprintParser {

    fun parse(rawCode: String): ParsedCodeResult {
        val trimmed = rawCode.trim()
        if (trimmed.isEmpty()) {
            return ParsedCodeResult.Error("يرجى لصق كود المبنى (JSON أو HTML) أولاً.")
        }

        // 1. Check if it is an HTML document
        if (trimmed.startsWith("<!DOCTYPE", ignoreCase = true) ||
            trimmed.startsWith("<html", ignoreCase = true) ||
            trimmed.contains("<svg", ignoreCase = true) ||
            trimmed.contains("<body", ignoreCase = true)
        ) {
            val titleMatch = Regex("<title>(.*?)</title>", RegexOption.IGNORE_CASE).find(trimmed)
            val title = titleMatch?.groupValues?.getOrNull(1)?.trim()
            return ParsedCodeResult.HtmlDocument(html = trimmed, extractedTitle = title)
        }

        // 2. Try parsing JSON blueprint (strip markdown fences if user copied ```json ... ```)
        val jsonText = trimmed
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        return try {
            val obj = JSONObject(jsonText)
            val width = obj.optDouble("widthMeters", 12.5).coerceAtLeast(4.0)
            val length = obj.optDouble("lengthMeters", 12.0).coerceAtLeast(4.0)
            val roomsArray = obj.optJSONArray("rooms")
            val rooms = if (roomsArray != null && roomsArray.length() > 0) {
                buildList {
                    for (i in 0 until roomsArray.length()) {
                        val r = roomsArray.getJSONObject(i)
                        add(
                            BlueprintRoom(
                                name = r.optString("name", "غرفة ${i + 1}"),
                                xRatio = r.optDouble("x", 0.0).toFloat().coerceIn(0f, 1f),
                                yRatio = r.optDouble("y", 0.0).toFloat().coerceIn(0f, 1f),
                                widthRatio = r.optDouble("w", 0.4).toFloat().coerceIn(0.05f, 1f),
                                heightRatio = r.optDouble("h", 0.4).toFloat().coerceIn(0.05f, 1f),
                                colorHex = parseColor(r.optString("color", "#0F6B5D"))
                            )
                        )
                    }
                }
            } else {
                BuildingBlueprint.defaultRooms150()
            }

            val blueprint = BuildingBlueprint(
                projectName = obj.optString("projectName", "مبنى من الكود"),
                landAreaSqm = obj.optDouble("landAreaSqm", width * length * 1.5),
                widthMeters = width,
                lengthMeters = length,
                floorsCount = obj.optInt("floorsCount", 1).coerceIn(1, 15),
                hasBasement = obj.optBoolean("hasBasement", false),
                floorHeightMeters = obj.optDouble("floorHeightMeters", 3.2).coerceIn(2.6, 5.0),
                foundationType = runCatching {
                    FoundationType.valueOf(obj.optString("foundationType", FoundationType.ISOLATED_FOOTINGS.name))
                }.getOrDefault(FoundationType.ISOLATED_FOOTINGS),
                slabType = runCatching {
                    SlabType.valueOf(obj.optString("slabType", SlabType.HOLLOW_BLOCK.name))
                }.getOrDefault(SlabType.HOLLOW_BLOCK),
                finishingLevel = runCatching {
                    FinishingLevel.valueOf(obj.optString("finishingLevel", FinishingLevel.MEDIUM.name))
                }.getOrDefault(FinishingLevel.MEDIUM),
                rooms = rooms
            )
            ParsedCodeResult.Blueprint(blueprint)
        } catch (e: Exception) {
            ParsedCodeResult.Error("تعذر قراءة الكود. تأكد من نسخ كود JSON أو HTML كامل وصحيح.")
        }
    }

    fun toSampleJsonCode(): String = """
{
  "projectName": "فيلا عصرية 150 م²",
  "landAreaSqm": 250,
  "widthMeters": 12.5,
  "lengthMeters": 12.0,
  "floorsCount": 2,
  "hasBasement": false,
  "floorHeightMeters": 3.2,
  "foundationType": "ISOLATED_FOOTINGS",
  "slabType": "HOLLOW_BLOCK",
  "finishingLevel": "MEDIUM",
  "rooms": [
    {"name": "مربوعة ضيوف", "x": 0.0, "y": 0.0, "w": 0.45, "h": 0.40, "color": "#0F6B5D"},
    {"name": "صالة معيشة", "x": 0.45, "y": 0.0, "w": 0.55, "h": 0.45, "color": "#1D4ED8"},
    {"name": "مطبخ", "x": 0.60, "y": 0.45, "w": 0.40, "h": 0.28, "color": "#D97706"},
    {"name": "حمام", "x": 0.45, "y": 0.45, "w": 0.15, "h": 0.28, "color": "#0284C7"},
    {"name": "نوم رئيسية", "x": 0.0, "y": 0.40, "w": 0.45, "h": 0.35, "color": "#7C3AED"},
    {"name": "نوم 2", "x": 0.0, "y": 0.75, "w": 0.50, "h": 0.25, "color": "#059669"},
    {"name": "نوم 3", "x": 0.50, "y": 0.73, "w": 0.50, "h": 0.27, "color": "#0D9488"}
  ]
}
    """.trimIndent()

    private fun parseColor(hex: String): Long {
        return try {
            val clean = hex.removePrefix("#")
            if (clean.length == 6) {
                ("FF$clean").toLong(16)
            } else {
                0xFF0F6B5D
            }
        } catch (_: Exception) {
            0xFF0F6B5D
        }
    }
}
