package com.construction.costcalculator.model

enum class ArchitecturalViewMode(val arabicName: String) {
    PLAN("منظور أفقي (المخطط)"),
    FRONT("منظور أمامي (الواجهة)"),
    SIDE("منظور جانبي")
}

data class BlueprintRoom(
    val name: String,
    val xRatio: Float,      // 0f..1f relative to building width
    val yRatio: Float,      // 0f..1f relative to building length
    val widthRatio: Float,  // 0f..1f
    val heightRatio: Float, // 0f..1f
    val colorHex: Long = 0xFF1E3A34
)

data class BuildingBlueprint(
    val projectName: String = "منزل دور أرضي 150 م²",
    val landAreaSqm: Double = 250.0,
    val widthMeters: Double = 12.5,
    val lengthMeters: Double = 12.0,
    val floorsCount: Int = 1,
    val hasBasement: Boolean = false,
    val floorHeightMeters: Double = 3.2,
    val foundationType: FoundationType = FoundationType.ISOLATED_FOOTINGS,
    val slabType: SlabType = SlabType.HOLLOW_BLOCK,
    val finishingLevel: FinishingLevel = FinishingLevel.MEDIUM,
    val rooms: List<BlueprintRoom> = defaultRooms150()
) {
    val footprintSqm: Double get() = widthMeters * lengthMeters

    companion object {
        fun defaultRooms150(): List<BlueprintRoom> = listOf(
            BlueprintRoom("مربوعة / ضيوف", 0.0f, 0.0f, 0.45f, 0.40f, 0xFF0F6B5D),
            BlueprintRoom("صالة معيشة", 0.45f, 0.0f, 0.55f, 0.45f, 0xFF1D4ED8),
            BlueprintRoom("مطبخ", 0.60f, 0.45f, 0.40f, 0.28f, 0xFFD97706),
            BlueprintRoom("حمام", 0.45f, 0.45f, 0.15f, 0.28f, 0xFF0284C7),
            BlueprintRoom("غرفة نوم رئيسية", 0.0f, 0.40f, 0.45f, 0.35f, 0xFF7C3AED),
            BlueprintRoom("غرفة نوم 2", 0.0f, 0.75f, 0.50f, 0.25f, 0xFF059669),
            BlueprintRoom("غرفة نوم 3", 0.50f, 0.73f, 0.50f, 0.27f, 0xFF0D9488)
        )
    }
}

sealed class ParsedCodeResult {
    data class Blueprint(val blueprint: BuildingBlueprint) : ParsedCodeResult()
    data class HtmlDocument(val html: String, val extractedTitle: String?) : ParsedCodeResult()
    data class Error(val message: String) : ParsedCodeResult()
}
