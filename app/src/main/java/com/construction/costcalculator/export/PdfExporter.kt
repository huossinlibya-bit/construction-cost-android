package com.construction.costcalculator.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.construction.costcalculator.model.CalculationResult
import com.construction.costcalculator.model.ProjectInput
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {

    fun buildShareText(input: ProjectInput, result: CalculationResult): String {
        val sym = input.currency.symbol
        return buildString {
            appendLine("🏗️ تقرير تقدير تكلفة البناء")
            appendLine("المشروع: ${input.projectName}")
            appendLine("إجمالي المساحة المبنية: ${formatDecimal(result.totalBuiltAreaSqm)} م² (${result.effectiveFloors} أدوار)")
            appendLine("نوع الأساسات: ${input.foundationType.arabicName}")
            appendLine("نوع الأسقف: ${input.slabType.arabicName}")
            appendLine("مستوى التشطيب: ${input.finishingLevel.arabicName}")
            appendLine("────────────────────")
            appendLine("💰 التكلفة الإجمالية التقديرية: ${formatMoney(result.grandTotalCost)} $sym")
            appendLine("📐 متوسط تكلفة المتر المربع: ${formatMoney(result.costPerSqm)} $sym/م²")
            appendLine("🧱 تكلفة العظم: ${formatMoney(result.totalSkeletonCost)} $sym")
            if (result.totalFinishingCost > 0) {
                appendLine("🎨 تكلفة التشطيب: ${formatMoney(result.totalFinishingCost)} $sym")
            }
            if (result.contingencyCost > 0) {
                appendLine("🛡️ احتياطي الطوارئ: ${formatMoney(result.contingencyCost)} $sym")
            }
            appendLine("────────────────────")
            appendLine("📦 الكميات التقريبية للمواد:")
            appendLine("• حديد التسليح: ${formatDecimal(result.quantities.steelTons)} طن")
            appendLine("• الأسمنت: ${formatInt(result.quantities.cementBags)} كيس (50 كجم)")
            appendLine("• الخرسانة: ${formatDecimal(result.quantities.concreteCubicMeters)} م³")
            appendLine("• الرمل: ${formatDecimal(result.quantities.sandCubicMeters)} م³")
            appendLine("• الزلط/الكري: ${formatDecimal(result.quantities.gravelCubicMeters)} م³")
            appendLine("• البلوك/الطوب: ${formatInt(result.quantities.blocksCount)} وحدة")
        }
    }

    fun shareTextReport(context: Context, input: ProjectInput, result: CalculationResult) {
        val text = buildShareText(input, result)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "تقرير تكلفة البناء - ${input.projectName}")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة التقرير عبر"))
    }

    fun exportAndSharePdf(context: Context, input: ProjectInput, result: CalculationResult) {
        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = input.projectName.replace(Regex("[^\\p{L}\\p{N}_-]"), "_").ifBlank { "project" }
        val pdfFile = File(exportsDir, "تقرير_البناء_$safeName.pdf")

        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 40f
        val contentWidth = (pageWidth - margin * 2).toInt()

        var pageNumber = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas
        var y = 45f

        val headerBgPaint = Paint().apply { color = Color.parseColor("#0F6B5D") }
        val titlePaint = TextPaint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subtitlePaint = TextPaint().apply {
            color = Color.parseColor("#E0F2FE")
            textSize = 12f
            isAntiAlias = true
        }
        val sectionPaint = TextPaint().apply {
            color = Color.parseColor("#0F6B5D")
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = TextPaint().apply {
            color = Color.parseColor("#1E293B")
            textSize = 12.5f
            isAntiAlias = true
        }
        val boldBodyPaint = TextPaint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }

        // Header Banner
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 95f, headerBgPaint)
        y = drawRtlText(canvas, "تقرير تقدير تكلفة البناء", margin, 22f, contentWidth, titlePaint)
        val dateStr = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date())
        drawRtlText(canvas, "المشروع: ${input.projectName}  |  التاريخ: $dateStr", margin, y + 6f, contentWidth, subtitlePaint)
        y = 118f

        fun ensureSpace(needed: Float) {
            if (y + needed > pageHeight - 40f) {
                doc.finishPage(page)
                pageNumber++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                y = 45f
            }
        }

        val sym = input.currency.symbol

        // Summary Section
        y = drawRtlText(canvas, "1. ملخص التكلفة والمواصفات", margin, y, contentWidth, sectionPaint) + 8f
        val summaryLines = listOf(
            "إجمالي المساحة المبنية: ${formatDecimal(result.totalBuiltAreaSqm)} م² (${result.effectiveFloors} أدوار)",
            "مساحة الأرض: ${formatDecimal(input.landAreaSqm)} م²  |  مساحة الدور: ${formatDecimal(input.buildingFootprintSqm)} م²",
            "الأساسات: ${input.foundationType.arabicName}  |  الأسقف: ${input.slabType.arabicName}",
            "مستوى التشطيب: ${input.finishingLevel.arabicName}",
            "تكلفة العظم: ${formatMoney(result.totalSkeletonCost)} $sym (${formatMoney(result.skeletonCostPerSqm)} $sym/م²)",
            "تكلفة التشطيبات: ${formatMoney(result.totalFinishingCost)} $sym",
            "احتياطي الطوارئ (${formatDecimal(input.contingencyPercent)}%): ${formatMoney(result.contingencyCost)} $sym"
        )
        for (line in summaryLines) {
            ensureSpace(22f)
            y = drawRtlText(canvas, line, margin, y, contentWidth, bodyPaint) + 4f
        }
        ensureSpace(28f)
        y = drawRtlText(
            canvas,
            "الإجمالي النهائي التقديري: ${formatMoney(result.grandTotalCost)} $sym (متوسط ${formatMoney(result.costPerSqm)} $sym/م²)",
            margin,
            y + 4f,
            contentWidth,
            boldBodyPaint
        ) + 12f
        canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
        y += 14f

        // Quantities Section
        ensureSpace(40f)
        y = drawRtlText(canvas, "2. الكميات التقديرية للمواد الأساسية", margin, y, contentWidth, sectionPaint) + 8f
        val qtyLines = listOf(
            "• حديد التسليح: ${formatDecimal(result.quantities.steelTons)} طن",
            "• الأسمنت (50 كجم): ${formatInt(result.quantities.cementBags)} كيس",
            "• الخرسانة الإجمالية: ${formatDecimal(result.quantities.concreteCubicMeters)} م³",
            "• الرمل: ${formatDecimal(result.quantities.sandCubicMeters)} م³",
            "• الزلط / الكري: ${formatDecimal(result.quantities.gravelCubicMeters)} م³",
            "• البلوك / الطوب: ${formatInt(result.quantities.blocksCount)} وحدة",
            "• أعمال الحفر: ${formatDecimal(result.quantities.excavationCubicMeters)} م³"
        )
        for (line in qtyLines) {
            ensureSpace(20f)
            y = drawRtlText(canvas, line, margin, y, contentWidth, bodyPaint) + 3f
        }
        y += 10f
        canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
        y += 14f

        // Detailed Breakdown
        ensureSpace(40f)
        y = drawRtlText(canvas, "3. التفصيل المالي حسب مراحل البناء", margin, y, contentWidth, sectionPaint) + 8f
        for (item in result.breakdown) {
            ensureSpace(38f)
            val titleLine = "${item.title}: ${formatMoney(item.cost)} $sym"
            y = drawRtlText(canvas, titleLine, margin, y, contentWidth, boldBodyPaint) + 2f
            y = drawRtlText(canvas, item.details, margin, y, contentWidth, bodyPaint) + 8f
        }

        doc.finishPage(page)
        FileOutputStream(pdfFile).use { out ->
            doc.writeTo(out)
        }
        doc.close()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "تقرير تكلفة البناء - ${input.projectName}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "مشاركة ملف PDF"))
    }

    private fun drawRtlText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        width: Int,
        paint: TextPaint
    ): Float {
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
            .setLineSpacing(0f, 1.15f)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return y + layout.height
    }

    private fun formatMoney(v: Double): String = String.format(Locale.US, "%,.0f", v)
    private fun formatDecimal(v: Double): String = String.format(Locale.US, "%.1f", v)
    private fun formatInt(v: Double): String = String.format(Locale.US, "%,d", v.toLong())
}
