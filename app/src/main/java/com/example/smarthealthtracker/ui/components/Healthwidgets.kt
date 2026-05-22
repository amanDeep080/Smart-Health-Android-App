package com.example.smarthealthtracker.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import kotlin.math.cos
import kotlin.math.sin

// ── Animated Linear Progress Bar ──────────────────────────────────────────
@Composable
fun AnimatedProgressBar(
    progress: Float,           // 0f..1f
    color: Color,
    modifier: Modifier = Modifier,
    backgroundColor: Color = color.copy(alpha = 0.15f),
    height: Dp = 10.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "progress"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(color)
        )
    }
}

// ── Circular Health Gauge ──────────────────────────────────────────────────
@Composable
fun CircularHealthGauge(
    score: Int,               // 0..100
    size: Dp = 140.dp,
    strokeWidth: Float = 18f,
    modifier: Modifier = Modifier
) {
    val color = when {
        score >= 80 -> Color(0xFF2E7D32)
        score >= 60 -> Color(0xFFF57C00)
        else        -> Color(0xFFD32F2F)
    }
    val animatedScore by animateFloatAsState(
        targetValue = score.toFloat(),
        animationSpec = tween(1200, easing = FastOutSlowInEasing),
        label = "gauge"
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val sweepAngle = (animatedScore / 100f) * 270f
            // Background arc
            drawArc(
                color      = color.copy(alpha = 0.15f),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter  = false,
                style      = Stroke(strokeWidth, cap = StrokeCap.Round)
            )
            // Foreground arc
            drawArc(
                color      = color,
                startAngle = 135f,
                sweepAngle = sweepAngle,
                useCenter  = false,
                style      = Stroke(strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "${animatedScore.toInt()}",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
            Text("/ 100", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ── Simple Bar Chart (for weekly trends) ──────────────────────────────────
@Composable
fun SimpleBarChart(
    data: List<Pair<String, Float>>,   // label to value
    color: Color,
    unit: String = "",
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) return
    val maxValue = data.maxOf { it.second }.takeIf { it > 0f } ?: 1f

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                data.forEach { (label, value) ->
                    val fraction = (value / maxValue).coerceIn(0.05f, 1f)
                    val animFraction by animateFloatAsState(
                        targetValue = fraction,
                        animationSpec = tween(800, easing = FastOutSlowInEasing),
                        label = "bar_$label"
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        // Value label on top of bar
                        Text(
                            if (value > 0) value.toInt().toString() else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(animFraction)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(
                                    Brush.verticalGradient(listOf(color.copy(alpha = 0.7f), color))
                                )
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            // X-axis labels
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                data.forEach { (label, _) ->
                    Text(
                        label,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (unit.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(unit, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ── Compliance Ring ────────────────────────────────────────────────────────
@Composable
fun ComplianceRing(
    percent: Int,
    label: String,
    size: Dp = 80.dp,
    strokeWidth: Float = 10f,
    modifier: Modifier = Modifier
) {
    val color = when {
        percent >= 80 -> Color(0xFF2E7D32)
        percent >= 50 -> Color(0xFFF57C00)
        else          -> Color(0xFFD32F2F)
    }
    val animPercent by animateFloatAsState(
        targetValue = percent.toFloat(),
        animationSpec = tween(900),
        label = "ring_$label"
    )

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(size)) {
                drawArc(color.copy(0.15f), 0f, 360f, false, style = Stroke(strokeWidth, cap = StrokeCap.Round))
                drawArc(color, -90f, (animPercent / 100f) * 360f, false, style = Stroke(strokeWidth, cap = StrokeCap.Round))
            }
            Text(
                "${animPercent.toInt()}%",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

// ── Medicine Streak Card ───────────────────────────────────────────────────
@Composable
fun MedicineStreakCard(takenCount: Int, totalCount: Int) {
    val percent = if (totalCount == 0) 0 else ((takenCount.toFloat() / totalCount) * 100).toInt()
    val color   = if (percent >= 80) Color(0xFF2E7D32) else if (percent >= 50) Color(0xFFF57C00) else Color(0xFFD32F2F)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(52.dp).background(color.copy(0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Medication, null, tint = color, modifier = Modifier.size(28.dp)) }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Medicine Compliance", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                AnimatedProgressBar(progress = percent / 100f, color = color)
                Spacer(Modifier.height(4.dp))
                Text("$takenCount of $totalCount medicines active", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(12.dp))
            Text("$percent%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = color)
        }
    }
}

// ── Water Intake Card ──────────────────────────────────────────────────────
@Composable
fun WaterIntakeCard(
    currentMl: Int,
    goalMl: Int = 2500,
    onAddWater: (Int) -> Unit
) {
    val percent = (currentMl.toFloat() / goalMl).coerceIn(0f, 1f)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocalDrink, "Water", tint = Color(0xFF0288D1))
                Spacer(Modifier.width(8.dp))
                Text("Water Intake", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("$currentMl / $goalMl ml", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(12.dp))
            AnimatedProgressBar(progress = percent, color = Color(0xFF0288D1))
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { onAddWater(250) },
                    label = { Text("+250ml") },
                    leadingIcon = { Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp)) },
                    shape = RoundedCornerShape(8.dp)
                )
                AssistChip(
                    onClick = { onAddWater(500) },
                    label = { Text("+500ml") },
                    leadingIcon = { Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp)) },
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
    }
}

// ── Vital Sign Tile ───────────────────────────────────────────────────────
@Composable
fun VitalSignTile(
    title: String,
    value: String,
    unit: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    trend: String = "",    // "↑ Higher" / "↓ Lower" / "→ Stable"
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(3.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(32.dp).background(color.copy(0.2f), CircleShape),
                    Alignment.Center
                ) { Icon(icon, null, tint = color, modifier = Modifier.size(18.dp)) }
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = color)
                Spacer(Modifier.width(4.dp))
                Text(unit, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 3.dp))
            }
            if (trend.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(trend, style = MaterialTheme.typography.labelSmall, color = color.copy(alpha = 0.8f))
            }
        }
    }
}

// ── Info Banner ────────────────────────────────────────────────────────────
@Composable
fun InfoBanner(
    message: String,
    type: BannerType = BannerType.INFO,
    onDismiss: (() -> Unit)? = null
) {
    val (bgColor, borderColor, icon) = when (type) {
        BannerType.SUCCESS -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), Icons.Filled.CheckCircle)
        BannerType.WARNING -> Triple(Color(0xFFFFF8E1), Color(0xFFF57C00), Icons.Filled.Warning)
        BannerType.ERROR   -> Triple(Color(0xFFFFEBEE), Color(0xFFD32F2F), Icons.Filled.Error)
        BannerType.INFO    -> Triple(Color(0xFFE3F2FD), Color(0xFF1565C0), Icons.Filled.Info)
    }
    val iconTint = borderColor

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.5f))
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(message, style = MaterialTheme.typography.bodySmall, color = iconTint, modifier = Modifier.weight(1f))
            if (onDismiss != null) {
                Spacer(Modifier.width(4.dp))
                IconButton(onClick = onDismiss, modifier = Modifier.size(20.dp)) {
                    Icon(Icons.Filled.Close, null, modifier = Modifier.size(14.dp), tint = iconTint)
                }
            }
        }
    }
}

enum class BannerType { SUCCESS, WARNING, ERROR, INFO }

// ── Loading Shimmer Card ───────────────────────────────────────────────────
@Composable
fun ShimmerCard(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shimmerAlpha by transition.animateFloat(
        initialValue = 0.3f, targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "shimmer_alpha"
    )
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(shimmerAlpha))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(Modifier.fillMaxWidth(0.5f).height(16.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.outline.copy(0.3f)))
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(40.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.outline.copy(0.2f)))
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth(0.7f).height(12.dp).clip(RoundedCornerShape(6.dp)).background(MaterialTheme.colorScheme.outline.copy(0.15f)))
        }
    }
}