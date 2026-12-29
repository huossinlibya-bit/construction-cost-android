package com.construction.costcalculator.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.construction.costcalculator.model.CalculationResult
import com.construction.costcalculator.model.CurrencyOption
import com.construction.costcalculator.model.FinishingLevel
import com.construction.costcalculator.model.FoundationType
import com.construction.costcalculator.model.LibyaRegion
import com.construction.costcalculator.model.ProjectInput
import com.construction.costcalculator.model.SlabType
import com.construction.costcalculator.ui.components.HeroGradientBanner
import com.construction.costcalculator.ui.components.NumberInputField
import com.construction.costcalculator.ui.components.SectionCard
import com.construction.costcalculator.ui.components.formatDecimal
import com.construction.costcalculator.ui.components.formatMoney
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProjectInputScreen(
    input: ProjectInput,
    result: CalculationResult,
    onUpdateInput: ((ProjectInput) -> ProjectInput) -> Unit,
    onCurrencyChange: (CurrencyOption, Boolean) -> Unit,
    onRegionChange: (LibyaRegion) -> Unit,
    onViewResults: () -> Unit,
    modifier: Modifier = Modifier
) {
    var landText by remember(input.id) { mutableStateOf(input.landAreaSqm.toInt().toString()) }
    var footprintText by remember(input.id) { mutableStateOf(input.buildingFootprintSqm.toInt().toString()) }

    val marketBadge = if (input.currency == CurrencyOption.LYD && input.autoSyncLibyaPrices) {
        "السوق الليبي • ${input.libyaRegion.arabicName}"
    } else null

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        HeroGradientBanner(
            title = "التكلفة التقديرية الإجمالية",
            mainValue = "${formatMoney(result.grandTotalCost)} ${input.currency.symbol}",
            badgeText = marketBadge,
            pills = listOf(
                "المساحة الكلية" to "${formatDecimal(result.totalBuiltAreaSqm)} م²",
                "سعر المتر" to "${formatMoney(result.costPerSqm)} ${input.currency.symbol}",
                "متر العظم" to "${formatMoney(result.skeletonCostPerSqm)} ${input.currency.symbol}"
            )
        )

        SectionCard(title = "بيانات المشروع الأساسية", icon = Icons.Default.Apartment) {
            OutlinedTextField(
                value = input.projectName,
                onValueChange = { name -> onUpdateInput { it.copy(projectName = name) } },
                label = { Text("اسم المشروع") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NumberInputField(
                    label = "مساحة الأرض",
                    value = landText,
                    onValueChange = { txt ->
                        landText = txt
                        txt.toDoubleOrNull()?.let { v ->
                            if (v > 0) onUpdateInput { it.copy(landAreaSqm = v) }
                        }
                    },
                    suffix = "م²",
                    modifier = Modifier.weight(1f)
                )
                NumberInputField(
                    label = "مساحة البناء للدور",
                    value = footprintText,
                    onValueChange = { txt ->
                        footprintText = txt
                        txt.toDoubleOrNull()?.let { v ->
                            if (v >= 10) onUpdateInput { it.copy(buildingFootprintSqm = v) }
                        }
                    },
                    suffix = "م²",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "عدد الأدوار (فوق الأرض)",
                    style = MaterialTheme.typography.bodyLarge
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            if (input.floorsCount > 1) {
                                onUpdateInput { it.copy(floorsCount = it.floorsCount - 1) }
                            }
                        }
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "إنقاص")
                    }
                    Text(
                        text = "${input.floorsCount}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    FilledTonalIconButton(
                        onClick = {
                            if (input.floorsCount < 15) {
                                onUpdateInput { it.copy(floorsCount = it.floorsCount + 1) }
                            }
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "زيادة")
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("وجود بدروم / قبو أرضي", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "يضيف دور تحت الأرض مع زيادة الحفر والعزل",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = input.hasBasement,
                    onCheckedChange = { checked -> onUpdateInput { it.copy(hasBasement = checked) } }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "ارتفاع الدور: ${formatDecimal(input.floorHeightMeters)} متر",
                style = MaterialTheme.typography.bodyMedium
            )
            Slider(
                value = input.floorHeightMeters.toFloat(),
                onValueChange = { v ->
                    val rounded = (v * 10f).roundToInt() / 10.0
                    onUpdateInput { it.copy(floorHeightMeters = rounded) }
                },
                valueRange = 2.8f..4.5f,
                steps = 16
            )
        }

        SectionCard(title = "النظام الإنشائي", icon = Icons.Default.Engineering) {
            Text("نوع الأساسات", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FoundationType.entries.forEach { type ->
                    FilterChip(
                        selected = input.foundationType == type,
                        onClick = { onUpdateInput { it.copy(foundationType = type) } },
                        label = { Text(type.arabicName) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("نوع الأسقف", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SlabType.entries.forEach { slab ->
                    FilterChip(
                        selected = input.slabType == slab,
                        onClick = { onUpdateInput { it.copy(slabType = slab) } },
                        label = { Text(slab.arabicName) }
                    )
                }
            }
        }

        SectionCard(title = "مستوى التشطيب", icon = Icons.Default.Brush) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FinishingLevel.entries.forEach { level ->
                    FilterChip(
                        selected = input.finishingLevel == level,
                        onClick = { onUpdateInput { it.copy(finishingLevel = level) } },
                        label = {
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Text(level.arabicName, fontWeight = FontWeight.SemiBold)
                                Text(
                                    level.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        SectionCard(title = "السوق الليبي، العملة، والاحتياطي", icon = Icons.Default.Public) {
            Text("العملة", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CurrencyOption.entries.forEach { cur ->
                    FilterChip(
                        selected = input.currency == cur,
                        onClick = { onCurrencyChange(cur, true) },
                        label = { Text("${cur.arabicName} (${cur.symbol})") }
                    )
                }
            }

            if (input.currency == CurrencyOption.LYD) {
                Spacer(modifier = Modifier.height(12.dp))
                Text("المنطقة في ليبيا (لتحديد أسعار السوق تلقائياً)", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LibyaRegion.entries.forEach { region ->
                        FilterChip(
                            selected = input.libyaRegion == region,
                            onClick = { onRegionChange(region) },
                            label = { Text(region.arabicName) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "نسبة احتياطي الطوارئ: ${input.contingencyPercent.toInt()}%",
                style = MaterialTheme.typography.bodyMedium
            )
            Slider(
                value = input.contingencyPercent.toFloat(),
                onValueChange = { v ->
                    onUpdateInput { it.copy(contingencyPercent = v.roundToInt().toDouble()) }
                },
                valueRange = 0f..25f,
                steps = 24
            )
        }

        Button(
            onClick = onViewResults,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.Calculate, contentDescription = null)
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            Text("عرض التفاصيل والكميات والتقرير", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
