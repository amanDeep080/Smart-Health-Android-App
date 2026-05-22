package com.example.smarthealthtracker.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.*
import com.example.smarthealthtracker.ui.components.*
import com.example.smarthealthtracker.utils.*
import com.example.smarthealthtracker.viewmodel.HealthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(healthViewModel: HealthViewModel) {
    val allBP     by healthViewModel.allBP.collectAsState()
    val allSugar  by healthViewModel.allSugar.collectAsState()
    val allMeds   by healthViewModel.allMedicines.collectAsState()
    val latestBP  by healthViewModel.latestBP.collectAsState()
    val latestSugar by healthViewModel.latestSugar.collectAsState()

    val bpAnalysis    = remember(allBP)    { HealthCalculator.analyseBPHistory(allBP) }
    val sugarAnalysis = remember(allSugar) { HealthCalculator.analyseSugarHistory(allSugar) }

    val healthScore = HealthCalculator.computeHealthScore(
        latestBP, latestSugar,
        allMeds.count { it.isActive }, allMeds.size
    )
    val tip = HealthCalculator.getPersonalisedTip(
        latestBP?.let { ValidationUtils.getBPStatus(it.systolic, it.diastolic) },
        latestSugar?.let { ValidationUtils.getSugarStatus(it.sugarLevel.toFloat(), it.type) }
    )

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "BP", "Sugar", "BMI")

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Header
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(Color(0xFF1565C0), Color(0xFF0288D1))))
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Health Analytics", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Deep dive into your health data", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                }
                CircularHealthGauge(score = healthScore, size = 80.dp, strokeWidth = 10f)
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 16.dp
        ) {
            tabs.forEachIndexed { idx, tab ->
                Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(tab) })
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedTab) {

                // ── Overview Tab ───────────────────────────────────────────
                0 -> {
                    item {
                        InfoBanner(tip, type = when {
                            latestBP?.let { it.systolic >= 140 || it.diastolic >= 90 } == true -> BannerType.ERROR
                            latestSugar?.let { it.sugarLevel >= 180 } == true -> BannerType.WARNING
                            else -> BannerType.SUCCESS
                        })
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            val bpStatus = latestBP?.let { ValidationUtils.getBPStatus(it.systolic, it.diastolic) }
                            VitalSignTile(
                                "Blood Pressure",
                                latestBP?.let { "${it.systolic}/${it.diastolic}" } ?: "--",
                                "mmHg",
                                Icons.Filled.Favorite,
                                bpStatus?.let { Color(it.colorHex) } ?: Color(0xFF9E9E9E),
                                modifier = Modifier.weight(1f)
                            )
                            val sugarStatus = latestSugar?.let { ValidationUtils.getSugarStatus(it.sugarLevel.toFloat(), it.type) }
                            VitalSignTile(
                                "Blood Sugar",
                                latestSugar?.sugarLevel?.let { "%.0f".format(it) } ?: "--",
                                "mg/dL",
                                Icons.Filled.WaterDrop,
                                sugarStatus?.let { Color(it.colorHex) } ?: Color(0xFF9E9E9E),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            ComplianceRing(
                                percent = bpAnalysis?.compliancePercent ?: 0,
                                label = "BP\nNormal",
                                modifier = Modifier.weight(1f)
                            )
                            ComplianceRing(
                                percent = sugarAnalysis?.compliancePercent ?: 0,
                                label = "Sugar\nNormal",
                                modifier = Modifier.weight(1f)
                            )
                            ComplianceRing(
                                percent = if (allMeds.isEmpty()) 0
                                else ((allMeds.count { it.isActive }.toFloat() / allMeds.size) * 100).toInt(),
                                label = "Meds\nActive",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    
                    // 🏆 Gamification: Badges
                    item {
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(0.3f))) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.WorkspacePremium, null, tint = Color(0xFFE91E63))
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("Unlocking: Healthy Hero", fontWeight = FontWeight.Bold)
                                    Text("Track viltals for 2 more days to earn this badge.", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    item {
                        MedicineStreakCard(
                            takenCount = allMeds.count { it.isActive },
                            totalCount = allMeds.size
                        )
                    }
                }

                // ── BP Tab ─────────────────────────────────────────────────
                1 -> {
                    if (bpAnalysis == null) {
                        item { EmptyState("Add BP readings to see analytics.", Icons.Filled.Favorite) }
                    } else {
                        item {
                            Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(3.dp)) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("BP Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(12.dp))
                                    StatRow("Average", "${bpAnalysis.averageSystolic}/${bpAnalysis.averageDiastolic} mmHg")
                                    StatRow("Highest Systolic", "${bpAnalysis.maxSystolic} mmHg")
                                    StatRow("Lowest Systolic", "${bpAnalysis.minSystolic} mmHg")
                                    StatRow("Average Pulse", "${bpAnalysis.averagePulse} bpm")
                                    StatRow("High Readings", "${bpAnalysis.highReadingsCount}")
                                    StatRow("Normal Readings", "${bpAnalysis.normalReadingsCount}")
                                    StatRow("Overall Status", bpAnalysis.overallStatus.label)

                                    Spacer(Modifier.height(12.dp))
                                    Text("Normal Compliance", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(6.dp))
                                    AnimatedProgressBar(
                                        progress = bpAnalysis.compliancePercent / 100f,
                                        color = Color(bpAnalysis.overallStatus.colorHex)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text("${bpAnalysis.compliancePercent}% of readings are in normal range",
                                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        // Pulse Pressure for latest
                        latestBP?.let { bp ->
                            item {
                                val pp = HealthCalculator.pulsePressure(bp.systolic, bp.diastolic)
                                val (ppLabel, ppColorHex) = HealthCalculator.pulsePressureStatus(pp)
                                val map = HealthCalculator.meanArterialPressure(bp.systolic, bp.diastolic)
                                Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("Advanced BP Metrics", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            InfoMetricBox("Pulse\nPressure", "$pp mmHg", ppLabel, Color(ppColorHex), Modifier.weight(1f))
                                            InfoMetricBox("Mean Arterial\nPressure", "$map mmHg", if (map in 70..100) "Normal" else "Check", if (map in 70..100) Color(0xFF2E7D32) else Color(0xFFD32F2F), Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }

                        if (bpAnalysis.weeklyTrend.isNotEmpty()) {
                            item {
                                SectionHeader("Weekly Systolic Trend")
                                Spacer(Modifier.height(8.dp))
                                SimpleBarChart(
                                    data = bpAnalysis.weeklyTrend.map { (d, v) -> d to v.toFloat() },
                                    color = Color(0xFF1565C0),
                                    unit = "Systolic (mmHg)"
                                )
                            }
                        }
                    }
                }

                // ── Sugar Tab ──────────────────────────────────────────────
                2 -> {
                    if (sugarAnalysis == null) {
                        item { EmptyState("Add sugar readings to see analytics.", Icons.Filled.WaterDrop) }
                    } else {
                        item {
                            Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(3.dp)) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Sugar Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(12.dp))
                                    StatRow("Average Level", "${"%.1f".format(sugarAnalysis.averageLevel)} mg/dL")
                                    StatRow("Highest", "${"%.1f".format(sugarAnalysis.maxLevel)} mg/dL")
                                    StatRow("Lowest",  "${"%.1f".format(sugarAnalysis.minLevel)} mg/dL")
                                    StatRow("Est. HbA1c", "${"%.1f".format(sugarAnalysis.hba1cEstimate)}%")
                                    StatRow("High Readings", "${sugarAnalysis.highReadingsCount}")
                                    StatRow("Normal Readings", "${sugarAnalysis.normalReadingsCount}")
                                    StatRow("Overall Status", sugarAnalysis.overallStatus.label)

                                    Spacer(Modifier.height(12.dp))
                                    InfoBanner(
                                        "Estimated HbA1c: ${"%.1f".format(sugarAnalysis.hba1cEstimate)}% " +
                                                when {
                                                    sugarAnalysis.hba1cEstimate < 5.7f -> "(Normal — below 5.7%)"
                                                    sugarAnalysis.hba1cEstimate < 6.5f -> "(Pre-Diabetic — 5.7–6.4%)"
                                                    else                                -> "(Diabetic — 6.5% and above)"
                                                },
                                        type = when {
                                            sugarAnalysis.hba1cEstimate >= 6.5f -> BannerType.ERROR
                                            sugarAnalysis.hba1cEstimate >= 5.7f -> BannerType.WARNING
                                            else                                 -> BannerType.SUCCESS
                                        }
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text("Normal Compliance", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(6.dp))
                                    AnimatedProgressBar(
                                        progress = sugarAnalysis.compliancePercent / 100f,
                                        color = Color(sugarAnalysis.overallStatus.colorHex)
                                    )
                                }
                            }
                        }

                        if (sugarAnalysis.weeklyTrend.isNotEmpty()) {
                            item {
                                SectionHeader("Weekly Sugar Trend")
                                Spacer(Modifier.height(8.dp))
                                SimpleBarChart(
                                    data = sugarAnalysis.weeklyTrend.map { (d, v) -> d to v.toFloat() },
                                    color = Color(0xFF2E7D32),
                                    unit = "Blood Sugar (mg/dL)"
                                )
                            }
                        }
                    }
                }

                // ── BMI Calculator Tab ─────────────────────────────────────
                3 -> {
                    item { BMICalculatorCard() }
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
}

@Composable
private fun InfoMetricBox(title: String, value: String, status: String, color: Color, modifier: Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = color.copy(0.08f))) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
            StatusChip(status, color)
        }
    }
}

// ── BMI Calculator Card ────────────────────────────────────────────────────
@Composable
private fun BMICalculatorCard() {
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<HealthCalculator.BMIResult?>(null) }

    Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.MonitorWeight, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Text("BMI Calculator", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Weight") },
                    suffix = { Text("kg") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = height,
                    onValueChange = { height = it },
                    label = { Text("Height") },
                    suffix = { Text("cm") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    val w = weight.toFloatOrNull()
                    val h = height.toFloatOrNull()
                    if (w != null && h != null && w > 0 && h > 0) {
                        result = HealthCalculator.calculateBMI(w, h)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Calculate BMI") }

            result?.let { r ->
                Spacer(Modifier.height(16.dp))
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(r.colorHex).copy(0.08f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Your BMI", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        Text("${"%.1f".format(r.bmi)}", style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.ExtraBold, color = Color(r.colorHex))
                        Spacer(Modifier.height(4.dp))
                        StatusChip(r.category, Color(r.colorHex))
                        Spacer(Modifier.height(12.dp))
                        Text(r.advice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)

                        Spacer(Modifier.height(12.dp))
                        Text("BMI Reference", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        listOf(
                            "Underweight" to Pair("< 18.5", Color(0xFFFFBF00)),
                            "Normal"      to Pair("18.5 – 24.9", Color(0xFF2E7D32)),
                            "Overweight"  to Pair("25 – 29.9", Color(0xFFF57C00)),
                            "Obese"       to Pair("≥ 30", Color(0xFFD32F2F))
                        ).forEach { (cat, pair) ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(cat, style = MaterialTheme.typography.bodySmall)
                                StatusChip(pair.first, pair.second)
                            }
                        }
                    }
                }
            }
        }
    }
}
