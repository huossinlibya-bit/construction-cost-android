package com.construction.costcalculator.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.construction.costcalculator.export.PdfExporter
import com.construction.costcalculator.model.CalculationResult
import com.construction.costcalculator.model.CostGroup
import com.construction.costcalculator.model.ProjectInput
import com.construction.costcalculator.ui.components.ChartSlice
import com.construction.costcalculator.ui.components.CostDonutChart
import com.construction.costcalculator.ui.components.HeroGradientBanner
import com.construction.costcalculator.ui.components.SectionCard
import com.construction.costcalculator.ui.components.formatDecimal
import com.construction.costcalculator.ui.components.formatInt
import com.construction.costcalculator.ui.components.formatMoney

@Composable
fun ResultsScreen(
    input: ProjectInput,
    result: CalculationResult,
    onSaveProject: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sym = input.currency.symbol

    val groupTotals = CostGroup.entries.map { grp ->
        grp to result.breakdown.filter { it.group == grp }.sumOf { it.cost }
    }

    val chartSlices = listOf(
        ChartSlice("الحفر والأساسات", groupTotals.first { it.first == CostGroup.FOUNDATION }.second, Color(0xFF0F6B5D)),
        ChartSlice("الهيكل الخرساني", groupTotals.first { it.first == CostGroup.SKELETON }.second, Color(0xFF2563EB)),
        ChartSlice("المباني والطوب", groupTotals.first { it.first == CostGroup.MASONRY }.second, Color(0xFFD97706)),
        ChartSlice("التشطيبات", groupTotals.first { it.first == CostGroup.FINISHING }.second, Color(0xFF7C3AED)),
        ChartSlice("الاحتياطي", groupTotals.first { it.first == CostGroup.CONTINGENCY }.second, Color(0xFF64748B))
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        HeroGradientBanner(
            title = input.projectName,
            mainValue = "${formatMoney(result.grandTotalCost)} $sym",
            badgeText = input.finishingLevel.arabicName,
            pills = listOf(
                "المساحة الكلية" to "${formatDecimal(result.totalBuiltAreaSqm)} م²",
                "تكلفة المتر" to "${formatMoney(result.costPerSqm)} $sym",
                "متر العظم" to "${formatMoney(result.skeletonCostPerSqm)} $sym"
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onSaveProject,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("حفظ")
            }
            FilledTonalButton(
                onClick = { PdfExporter.exportAndSharePdf(context, input, result) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("PDF")
            }
            OutlinedButton(
                onClick = { PdfExporter.shareTextReport(context, input, result) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("مشاركة")
            }
        }

        SectionCard(title = "توزيع التكاليف بالنسب المئوية", icon = Icons.Default.PieChart) {
            CostDonutChart(slices = chartSlices, currencySymbol = sym)
        }

        SectionCard(title = "الكميات التقديرية للمواد", icon = Icons.Default.Inventory2) {
            val q = result.quantities
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuantityBox("حديد التسليح", "${formatDecimal(q.steelTons)} طن", Modifier.weight(1f))
                    QuantityBox("الأسمنت", "${formatInt(q.cementBags)} كيس", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuantityBox("الخرسانة", "${formatDecimal(q.concreteCubicMeters)} م³", Modifier.weight(1f))
                    QuantityBox("البلوك / الطوب", "${formatInt(q.blocksCount)} وحدة", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuantityBox("الرمل", "${formatDecimal(q.sandCubicMeters)} م³", Modifier.weight(1f))
                    QuantityBox("الزلط / الكري", "${formatDecimal(q.gravelCubicMeters)} م³", Modifier.weight(1f))
                }
                QuantityBox("إجمالي الحفر التقديري", "${formatDecimal(q.excavationCubicMeters)} م³", Modifier.fillMaxWidth())
            }
        }

        SectionCard(title = "التفصيل المالي لكل مرحلة", icon = Icons.Default.ListAlt) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                result.breakdown.forEachIndexed { index, item ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${formatMoney(item.cost)} $sym",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.details,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (index < result.breakdown.lastIndex) {
                        HorizontalDivider(modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun QuantityBox(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
