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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.construction.costcalculator.model.CurrencyOption
import com.construction.costcalculator.model.LibyaRegion
import com.construction.costcalculator.model.ProjectInput
import com.construction.costcalculator.ui.components.NumberInputField
import com.construction.costcalculator.ui.components.SectionCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PricesScreen(
    input: ProjectInput,
    isSyncing: Boolean,
    lastUpdated: String,
    isLiveSynced: Boolean,
    onUpdateInput: ((ProjectInput) -> ProjectInput) -> Unit,
    onRegionChange: (LibyaRegion) -> Unit,
    onToggleAutoSync: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sym = input.currency.symbol
    val prices = input.prices
    val rates = input.finishingRates
    val priceKeyPrefix = "${input.id}_${input.currency.name}_${input.libyaRegion.name}_${prices.steelPricePerTon}_${prices.cementPricePerBag}"

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (input.currency == CurrencyOption.LYD) {
            SectionCard(title = "التحديث التلقائي لأسعار السوق الليبي", icon = Icons.Default.CloudSync) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isLiveSynced) "متصل بمؤشر السوق الليبي" else "أسعار السوق الليبي المرجعية",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "آخر تحديث: $lastUpdated • ${input.libyaRegion.arabicName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                            Switch(
                                checked = input.autoSyncLibyaPrices,
                                onCheckedChange = onToggleAutoSync
                            )
                        }

                        Text(
                            text = "عند تفعيل التحديث التلقائي، يجلب التطبيق أحدث أسعار الحديد والأسمنت ومواد البناء في ليبيا فور فتح البرنامج.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("اختر المنطقة في ليبيا:", style = MaterialTheme.typography.labelLarge)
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

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onSyncNow,
                    enabled = !isSyncing,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("جاري تحديث الأسعار من السوق الليبي...")
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("تحديث أسعار السوق الليبي الآن")
                    }
                }
            }
        } else {
            OutlinedButton(
                onClick = onResetDefaults,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.RestartAlt, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("استعادة الأسعار الافتراضية (${input.currency.arabicName})")
            }
        }

        SectionCard(title = "أسعار مواد العظم والعمالة ($sym)", icon = Icons.Default.Construction) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PriceField("سعر طن حديد التسليح", prices.steelPricePerTon, "$sym / طن", priceKeyPrefix + "steel") { v ->
                    onUpdateInput { it.copy(prices = it.prices.copy(steelPricePerTon = v)) }
                }
                PriceField("سعر كيس الأسمنت (50 كجم)", prices.cementPricePerBag, "$sym / كيس", priceKeyPrefix + "cement") { v ->
                    onUpdateInput { it.copy(prices = it.prices.copy(cementPricePerBag = v)) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PriceField("سعر متر الرمل", prices.sandPricePerCubicMeter, "$sym / م³", priceKeyPrefix + "sand", Modifier.weight(1f)) { v ->
                        onUpdateInput { it.copy(prices = it.prices.copy(sandPricePerCubicMeter = v)) }
                    }
                    PriceField("سعر متر الزلط", prices.gravelPricePerCubicMeter, "$sym / م³", priceKeyPrefix + "gravel", Modifier.weight(1f)) { v ->
                        onUpdateInput { it.copy(prices = it.prices.copy(gravelPricePerCubicMeter = v)) }
                    }
                }
                PriceField("سعر 1000 بلوكة / طوبة", prices.blockPricePerThousand, "$sym / ألف", priceKeyPrefix + "block") { v ->
                    onUpdateInput { it.copy(prices = it.prices.copy(blockPricePerThousand = v)) }
                }
                PriceField("مصنعية العظم (للمتر المربع)", prices.skeletonLaborPerSqm, "$sym / م²", priceKeyPrefix + "labor") { v ->
                    onUpdateInput { it.copy(prices = it.prices.copy(skeletonLaborPerSqm = v)) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PriceField("سعر الحفر", prices.excavationPerCubicMeter, "$sym / م³", priceKeyPrefix + "exc", Modifier.weight(1f)) { v ->
                        onUpdateInput { it.copy(prices = it.prices.copy(excavationPerCubicMeter = v)) }
                    }
                    PriceField("عزل الأساسات", prices.waterproofingPerSqm, "$sym / م²", priceKeyPrefix + "wp", Modifier.weight(1f)) { v ->
                        onUpdateInput { it.copy(prices = it.prices.copy(waterproofingPerSqm = v)) }
                    }
                }
            }
        }

        SectionCard(title = "تكلفة التشطيب للمتر المربع ($sym)", icon = Icons.Default.FormatPaint) {
            Text(
                text = "تُضرب هذه القيم تلقائياً في معامل مستوى التشطيب المختار (${input.finishingLevel.arabicName}).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PriceField("اللياسة (المحارة)", rates.plasteringPerSqm, "$sym / م²", priceKeyPrefix + "plaster") { v ->
                    onUpdateInput { it.copy(finishingRates = it.finishingRates.copy(plasteringPerSqm = v)) }
                }
                PriceField("السباكة والتأسيس الصحي", rates.plumbingPerSqm, "$sym / م²", priceKeyPrefix + "plumb") { v ->
                    onUpdateInput { it.copy(finishingRates = it.finishingRates.copy(plumbingPerSqm = v)) }
                }
                PriceField("الكهرباء والتأسيس", rates.electricalPerSqm, "$sym / م²", priceKeyPrefix + "elec") { v ->
                    onUpdateInput { it.copy(finishingRates = it.finishingRates.copy(electricalPerSqm = v)) }
                }
                PriceField("الأرضيات والسيراميك", rates.flooringPerSqm, "$sym / م²", priceKeyPrefix + "floor") { v ->
                    onUpdateInput { it.copy(finishingRates = it.finishingRates.copy(flooringPerSqm = v)) }
                }
                PriceField("الدهانات والديكورات", rates.paintingPerSqm, "$sym / م²", priceKeyPrefix + "paint") { v ->
                    onUpdateInput { it.copy(finishingRates = it.finishingRates.copy(paintingPerSqm = v)) }
                }
                PriceField("الأبواب والشبابيك", rates.carpentryAndAluminumPerSqm, "$sym / م²", priceKeyPrefix + "carp") { v ->
                    onUpdateInput { it.copy(finishingRates = it.finishingRates.copy(carpentryAndAluminumPerSqm = v)) }
                }
                PriceField("عزل السطح النهائي", rates.roofInsulationPerSqm, "$sym / م²", priceKeyPrefix + "roof") { v ->
                    onUpdateInput { it.copy(finishingRates = it.finishingRates.copy(roofInsulationPerSqm = v)) }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun PriceField(
    label: String,
    initialValue: Double,
    suffix: String,
    resetKey: String,
    modifier: Modifier = Modifier,
    onValueParsed: (Double) -> Unit
) {
    var text by remember(resetKey) {
        mutableStateOf(
            if (initialValue % 1.0 == 0.0) initialValue.toInt().toString() else initialValue.toString()
        )
    }
    NumberInputField(
        label = label,
        value = text,
        onValueChange = { next ->
            text = next
            next.toDoubleOrNull()?.let { parsed ->
                if (parsed >= 0) onValueParsed(parsed)
            }
        },
        suffix = suffix,
        modifier = modifier
    )
}
