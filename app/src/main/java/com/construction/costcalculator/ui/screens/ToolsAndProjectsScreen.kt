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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.construction.costcalculator.engine.ConstructionCalculator
import com.construction.costcalculator.model.ProjectInput
import com.construction.costcalculator.ui.components.NumberInputField
import com.construction.costcalculator.ui.components.SectionCard
import com.construction.costcalculator.ui.components.formatDecimal
import com.construction.costcalculator.ui.components.formatInt
import com.construction.costcalculator.ui.components.formatMoney
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

@Composable
fun ToolsAndProjectsScreen(
    savedProjects: List<ProjectInput>,
    onNewProject: () -> Unit,
    onLoadProject: (ProjectInput) -> Unit,
    onDeleteProject: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Saved Projects Section
        SectionCard(title = "المشاريع المحفوظة (${savedProjects.size})") {
            Button(
                onClick = onNewProject,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("بدء مشروع جديد")
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (savedProjects.isEmpty()) {
                Text(
                    text = "لا توجد مشاريع محفوظة بعد. يمكنك حفظ أي مشروع من شاشة التكلفة.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    savedProjects.forEach { proj ->
                        val res = remember(proj) { ConstructionCalculator.calculate(proj) }
                        val dateStr = remember(proj.updatedAtMillis) {
                            SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date(proj.updatedAtMillis))
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = proj.projectName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${formatMoney(res.grandTotalCost)} ${proj.currency.symbol} • ${formatDecimal(res.totalBuiltAreaSqm)} م² • $dateStr",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onLoadProject(proj) }) {
                                    Icon(
                                        Icons.Default.FolderOpen,
                                        contentDescription = "فتح",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { onDeleteProject(proj.id) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "حذف",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Concrete Calculator
        SectionCard(title = "حاسبة الخرسانة السريعة (نسبة 1:2:4)") {
            var concreteVolText by remember { mutableStateOf("10") }
            val vol = concreteVolText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            val cementBags = ceil(vol * 7.0)
            val sandVol = vol * 0.45
            val gravelVol = vol * 0.85

            NumberInputField(
                label = "حجم الخرسانة المطلوب",
                value = concreteVolText,
                onValueChange = { concreteVolText = it },
                suffix = "م³"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "• الأسمنت (350 كجم/م³): ${formatInt(cementBags)} كيس (50 كجم)\n" +
                    "• الرمل: ${formatDecimal(sandVol)} م³\n" +
                    "• الزلط / الكري: ${formatDecimal(gravelVol)} م³",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Quick Bricks/Blocks Calculator
        SectionCard(title = "حاسبة الطوب والبلوك للجدران") {
            var wallLength by remember { mutableStateOf("10") }
            var wallHeight by remember { mutableStateOf("3") }
            val area = (wallLength.toDoubleOrNull() ?: 0.0) * (wallHeight.toDoubleOrNull() ?: 0.0)
            val blocksNeeded = ceil(area * 13.5 * 1.05) // 5% waste
            val mortarCement = ceil(area * 0.03 * 6.0)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NumberInputField(
                    label = "طول الجدار",
                    value = wallLength,
                    onValueChange = { wallLength = it },
                    suffix = "م",
                    modifier = Modifier.weight(1f)
                )
                NumberInputField(
                    label = "ارتفاع الجدار",
                    value = wallHeight,
                    onValueChange = { wallHeight = it },
                    suffix = "م",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "المساحة: ${formatDecimal(area)} م²\n" +
                    "• عدد البلوك (شامل 5% هالك): ${formatInt(blocksNeeded)} بلوكة\n" +
                    "• أسمنت المونة التقريبي: ${formatInt(mortarCement)} كيس",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Quick Tiles & Paint Calculator
        SectionCard(title = "حاسبة السيراميك والدهان") {
            var roomAreaText by remember { mutableStateOf("20") }
            val roomArea = roomAreaText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            val tilesWithWaste = roomArea * 1.10
            val paintLiters = (roomArea * 2.5) / 10.0 // 2 coats approx

            NumberInputField(
                label = "مساحة الأرضية أو الجدران",
                value = roomAreaText,
                onValueChange = { roomAreaText = it },
                suffix = "م²"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "• السيراميك/البلاط المطلوب (مع 10% هالك): ${formatDecimal(tilesWithWaste)} م²\n" +
                    "• الدهان التقديري (وجهين): ${formatDecimal(paintLiters)} لتر",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
