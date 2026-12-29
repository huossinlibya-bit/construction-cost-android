package com.construction.costcalculator.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebSettings
import android.webkit.WebView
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.construction.costcalculator.engine.BlueprintParser
import com.construction.costcalculator.model.ArchitecturalViewMode
import com.construction.costcalculator.model.BuildingBlueprint
import com.construction.costcalculator.model.CalculationResult
import com.construction.costcalculator.model.ProjectInput
import com.construction.costcalculator.ui.components.ArchitecturalViewsCanvas
import com.construction.costcalculator.ui.components.HeroGradientBanner
import com.construction.costcalculator.ui.components.SectionCard
import com.construction.costcalculator.ui.components.formatDecimal
import com.construction.costcalculator.ui.components.formatMoney

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlueprintCodeScreen(
    codeText: String,
    activeBlueprint: BuildingBlueprint,
    activeHtmlDocument: String?,
    input: ProjectInput,
    result: CalculationResult,
    onCodeTextChange: (String) -> Unit,
    onApplyCode: (String) -> Unit,
    onViewFullResults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var viewMode by remember { mutableStateOf(ArchitecturalViewMode.PLAN) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionCard(title = "خانة كود المبنى والمخطط (JSON أو HTML)", icon = Icons.Default.Code) {
            Text(
                text = "انسخ كود التصميم الإنشائي الذي أُنشئ لك وضعه هنا ليتم حساب التكلفة وعرض المنظور الأفقي والأمامي والجانبي تلقائياً.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = codeText,
                onValueChange = onCodeTextChange,
                label = { Text("الصق كود المبنى هنا") },
                placeholder = { Text("{ \"projectName\": \"...\" } أو <!DOCTYPE html>...") },
                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                minLines = 4,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = {
                        val clip = clipboard.getText()?.text
                        if (!clip.isNullOrBlank()) {
                            onCodeTextChange(clip)
                            onApplyCode(clip)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.ContentPaste, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("لصق وتشغيل")
                }

                OutlinedButton(
                    onClick = {
                        val sample = BlueprintParser.toSampleJsonCode()
                        onCodeTextChange(sample)
                        onApplyCode(sample)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("نموذج 150م²")
                }

                OutlinedButton(
                    onClick = { onCodeTextChange("") },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Clear, contentDescription = "مسح")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { onApplyCode(codeText) },
                enabled = codeText.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("تطبيق الكود وعرض المخطط والتكلفة", fontWeight = FontWeight.Bold)
            }
        }

        if (activeHtmlDocument != null) {
            SectionCard(title = "المعاينة التفاعلية لكود HTML", icon = Icons.Default.Visibility) {
                HtmlBlueprintWebView(html = activeHtmlDocument)
            }
        } else {
            HeroGradientBanner(
                title = activeBlueprint.projectName,
                mainValue = "${formatMoney(result.grandTotalCost)} ${input.currency.symbol}",
                badgeText = "${activeBlueprint.floorsCount} أدوار • ${formatDecimal(activeBlueprint.widthMeters)}×${formatDecimal(activeBlueprint.lengthMeters)} م",
                pills = listOf(
                    "المساحة الكلية" to "${formatDecimal(result.totalBuiltAreaSqm)} م²",
                    "تكلفة المتر" to "${formatMoney(result.costPerSqm)} ${input.currency.symbol}",
                    "تكلفة العظم" to "${formatMoney(result.totalSkeletonCost)} ${input.currency.symbol}"
                )
            )

            SectionCard(title = "المناظير الهندسية للمبنى", icon = Icons.Default.Architecture) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ArchitecturalViewMode.entries.forEach { mode ->
                        FilterChip(
                            selected = viewMode == mode,
                            onClick = { viewMode = mode },
                            label = { Text(mode.arabicName, fontWeight = FontWeight.SemiBold) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                ArchitecturalViewsCanvas(
                    blueprint = activeBlueprint,
                    viewMode = viewMode
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onViewFullResults,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("عرض التفصيل المالي والكميات الكاملة")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun HtmlBlueprintWebView(html: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(520.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp)),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.builtInZoomControls = true
                    settings.displayZoomControls = false
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = true
                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                    loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                }
            },
            update = { webView ->
                webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            }
        )
    }
}
