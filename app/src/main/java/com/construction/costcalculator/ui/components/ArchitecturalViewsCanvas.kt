package com.construction.costcalculator.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.construction.costcalculator.model.ArchitecturalViewMode
import com.construction.costcalculator.model.BuildingBlueprint
import java.util.Locale

@Composable
fun ArchitecturalViewsCanvas(
    blueprint: BuildingBlueprint,
    viewMode: ArchitecturalViewMode,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(320.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0B1320))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCadGrid()
            when (viewMode) {
                ArchitecturalViewMode.PLAN -> drawFloorPlan(blueprint)
                ArchitecturalViewMode.FRONT -> drawElevation(blueprint, isFront = true)
                ArchitecturalViewMode.SIDE -> drawElevation(blueprint, isFront = false)
            }
        }
    }
}

private fun DrawScope.drawCadGrid() {
    val step = 28.dp.toPx()
    val gridColor = Color(0xFF1E293B)
    var x = 0f
    while (x <= size.width) {
        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
        x += step
    }
    var y = 0f
    while (y <= size.height) {
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        y += step
    }
}

private fun DrawScope.drawFloorPlan(bp: BuildingBlueprint) {
    val padX = 48.dp.toPx()
    val padY = 44.dp.toPx()
    val availW = (size.width - padX * 2).coerceAtLeast(60f)
    val availH = (size.height - padY * 2).coerceAtLeast(60f)

    val aspect = (bp.widthMeters / bp.lengthMeters).toFloat().coerceIn(0.4f, 2.5f)
    val drawW: Float
    val drawH: Float
    if (availW / availH > aspect) {
        drawH = availH
        drawW = drawH * aspect
    } else {
        drawW = availW
        drawH = drawW / aspect
    }

    val startX = (size.width - drawW) / 2f
    val startY = (size.height - drawH) / 2f

    val labelPaint = Paint().apply {
        color = android.graphics.Color.WHITE
        textSize = 11.dp.toPx()
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }
    val dimPaint = Paint().apply {
        color = android.graphics.Color.parseColor("#38BDF8")
        textSize = 10.dp.toPx()
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    // Draw rooms
    bp.rooms.forEach { room ->
        val rx = startX + room.xRatio * drawW
        val ry = startY + room.yRatio * drawH
        val rw = room.widthRatio * drawW
        val rh = room.heightRatio * drawH

        drawRect(
            color = Color(room.colorHex).copy(alpha = 0.28f),
            topLeft = Offset(rx, ry),
            size = Size(rw, rh)
        )
        drawRect(
            color = Color(0xFF94A3B8),
            topLeft = Offset(rx, ry),
            size = Size(rw, rh),
            style = Stroke(width = 2.dp.toPx())
        )

        val roomW = bp.widthMeters * room.widthRatio
        val roomL = bp.lengthMeters * room.heightRatio
        val centerX = rx + rw / 2f
        val centerY = ry + rh / 2f

        drawContext.canvas.nativeCanvas.drawText(
            room.name,
            centerX,
            centerY - 2.dp.toPx(),
            labelPaint
        )
        drawContext.canvas.nativeCanvas.drawText(
            String.format(Locale.US, "%.1f×%.1fم", roomW, roomL),
            centerX,
            centerY + 12.dp.toPx(),
            dimPaint
        )
    }

    // Outer structural wall border
    drawRect(
        color = Color(0xFF2DD4BF),
        topLeft = Offset(startX, startY),
        size = Size(drawW, drawH),
        style = Stroke(width = 4.dp.toPx())
    )

    // Main Entrance marker at bottom-center
    val doorW = (drawW * 0.14f).coerceIn(22f, 44f)
    val doorX = startX + drawW * 0.5f - doorW / 2f
    drawLine(
        color = Color(0xFFF59E0B),
        start = Offset(doorX, startY + drawH),
        end = Offset(doorX + doorW, startY + drawH),
        strokeWidth = 5.dp.toPx()
    )

    // Width Dimension Line (Top)
    val dimTopY = startY - 16.dp.toPx()
    drawLine(Color(0xFF38BDF8), Offset(startX, dimTopY), Offset(startX + drawW, dimTopY), strokeWidth = 1.5f)
    drawContext.canvas.nativeCanvas.drawText(
        String.format(Locale.US, "العرض: %.1f م", bp.widthMeters),
        startX + drawW / 2f,
        dimTopY - 5.dp.toPx(),
        dimPaint
    )

    // Length Dimension Line (Left)
    val dimLeftX = startX - 18.dp.toPx()
    drawLine(Color(0xFF38BDF8), Offset(dimLeftX, startY), Offset(dimLeftX, startY + drawH), strokeWidth = 1.5f)
    drawContext.canvas.nativeCanvas.save()
    drawContext.canvas.nativeCanvas.rotate(-90f, dimLeftX - 5.dp.toPx(), startY + drawH / 2f)
    drawContext.canvas.nativeCanvas.drawText(
        String.format(Locale.US, "الطول: %.1f م", bp.lengthMeters),
        dimLeftX - 5.dp.toPx(),
        startY + drawH / 2f,
        dimPaint
    )
    drawContext.canvas.nativeCanvas.restore()
}

private fun DrawScope.drawElevation(bp: BuildingBlueprint, isFront: Boolean) {
    val spanMeters = if (isFront) bp.widthMeters else bp.lengthMeters
    val aboveFloors = bp.floorsCount.coerceIn(1, 15)
    val basementFloors = if (bp.hasBasement) 1 else 0
    val totalHeightMeters = (aboveFloors + basementFloors) * bp.floorHeightMeters + 1.0 // + parapet

    val padX = 52.dp.toPx()
    val padY = 38.dp.toPx()
    val availW = (size.width - padX * 2).coerceAtLeast(60f)
    val availH = (size.height - padY * 2).coerceAtLeast(60f)

    val aspect = (spanMeters / totalHeightMeters).toFloat().coerceIn(0.6f, 3.2f)
    val drawW: Float
    val drawH: Float
    if (availW / availH > aspect) {
        drawH = availH
        drawW = drawH * aspect
    } else {
        drawW = availW
        drawH = drawW / aspect
    }

    val startX = (size.width - drawW) / 2f
    val bottomY = size.height - padY
    val pxPerMeter = drawH / totalHeightMeters.toFloat()

    val groundY = bottomY - (basementFloors * bp.floorHeightMeters.toFloat() * pxPerMeter)
    val floorH = bp.floorHeightMeters.toFloat() * pxPerMeter
    val parapetH = 0.9f * pxPerMeter

    val labelPaint = Paint().apply {
        color = android.graphics.Color.WHITE
        textSize = 10.dp.toPx()
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }
    val dimPaint = Paint().apply {
        color = android.graphics.Color.parseColor("#38BDF8")
        textSize = 10.dp.toPx()
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    // Basement (dashed below ground)
    if (bp.hasBasement) {
        drawRect(
            color = Color(0xFF475569).copy(alpha = 0.35f),
            topLeft = Offset(startX, groundY),
            size = Size(drawW, floorH)
        )
        drawRect(
            color = Color(0xFF94A3B8),
            topLeft = Offset(startX, groundY),
            size = Size(drawW, floorH),
            style = Stroke(
                width = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            )
        )
        drawContext.canvas.nativeCanvas.drawText(
            "البدروم",
            startX + drawW / 2f,
            groundY + floorH / 2f + 4.dp.toPx(),
            labelPaint
        )
    }

    // Ground Line
    drawLine(
        color = Color(0xFF10B981),
        start = Offset(startX - 24.dp.toPx(), groundY),
        end = Offset(startX + drawW + 24.dp.toPx(), groundY),
        strokeWidth = 3.dp.toPx()
    )

    // Above-ground floors
    for (f in 0 until aboveFloors) {
        val topY = groundY - (f + 1) * floorH
        drawRect(
            color = Color(0xFF0F6B5D).copy(alpha = 0.25f),
            topLeft = Offset(startX, topY),
            size = Size(drawW, floorH)
        )
        drawRect(
            color = Color(0xFF2DD4BF),
            topLeft = Offset(startX, topY),
            size = Size(drawW, floorH),
            style = Stroke(width = 2.5f.dp.toPx())
        )

        // Floor Slab line
        drawRect(
            color = Color(0xFF38BDF8).copy(alpha = 0.4f),
            topLeft = Offset(startX, topY),
            size = Size(drawW, 4.dp.toPx())
        )

        // Windows & Entrance Door
        val winCount = if (isFront) 3 else 2
        val winW = drawW * 0.14f
        val winH = floorH * 0.42f
        val winY = topY + floorH * 0.26f

        for (w in 0 until winCount) {
            val wx = startX + drawW * ((w + 1f) / (winCount + 1f)) - winW / 2f
            if (isFront && f == 0 && w == 1) {
                // Main Door on Ground Floor Center
                val doorH = floorH * 0.72f
                val doorY = topY + floorH - doorH
                drawRect(
                    color = Color(0xFFF59E0B).copy(alpha = 0.45f),
                    topLeft = Offset(wx, doorY),
                    size = Size(winW * 1.1f, doorH)
                )
                drawRect(
                    color = Color(0xFFFBBF24),
                    topLeft = Offset(wx, doorY),
                    size = Size(winW * 1.1f, doorH),
                    style = Stroke(width = 2.dp.toPx())
                )
            } else {
                drawRect(
                    color = Color(0xFF38BDF8).copy(alpha = 0.35f),
                    topLeft = Offset(wx, winY),
                    size = Size(winW, winH)
                )
                drawRect(
                    color = Color(0xFF7DD3FC),
                    topLeft = Offset(wx, winY),
                    size = Size(winW, winH),
                    style = Stroke(width = 1.5f.dp.toPx())
                )
            }
        }
    }

    // Roof Parapet
    val roofTopY = groundY - aboveFloors * floorH - parapetH
    drawRect(
        color = Color(0xFF2DD4BF).copy(alpha = 0.18f),
        topLeft = Offset(startX, roofTopY),
        size = Size(drawW, parapetH)
    )
    drawRect(
        color = Color(0xFF2DD4BF),
        topLeft = Offset(startX, roofTopY),
        size = Size(drawW, parapetH),
        style = Stroke(width = 2.dp.toPx())
    )

    // Span label at top
    val spanTitle = if (isFront) "الواجهة الأمامية (العرض: %.1f م)" else "الواجهة الجانبية (العمق: %.1f م)"
    drawContext.canvas.nativeCanvas.drawText(
        String.format(Locale.US, spanTitle, spanMeters),
        startX + drawW / 2f,
        roofTopY - 10.dp.toPx(),
        dimPaint
    )

    // Total Height Dimension on Left
    val dimX = startX - 18.dp.toPx()
    val aboveHeight = aboveFloors * bp.floorHeightMeters + 0.9
    drawLine(Color(0xFF38BDF8), Offset(dimX, roofTopY), Offset(dimX, groundY), strokeWidth = 1.5f)
    drawContext.canvas.nativeCanvas.save()
    drawContext.canvas.nativeCanvas.rotate(-90f, dimX - 5.dp.toPx(), (roofTopY + groundY) / 2f)
    drawContext.canvas.nativeCanvas.drawText(
        String.format(Locale.US, "الارتفاع: %.1f م", aboveHeight),
        dimX - 5.dp.toPx(),
        (roofTopY + groundY) / 2f,
        dimPaint
    )
    drawContext.canvas.nativeCanvas.restore()
}
