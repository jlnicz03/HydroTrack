package com.hydrotrack.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hydrotrack.app.data.local.entity.NutrientLogEntity
import com.hydrotrack.app.domain.logic.GrowthStageCalculator
import com.hydrotrack.app.domain.model.GrowthStage
import com.hydrotrack.app.domain.model.PhStatus
import com.hydrotrack.app.ui.theme.HydroSemanticColors
import com.hydrotrack.app.util.DateTimeUtil
import java.time.Instant
import java.util.Locale

@Composable
fun StagePill(
    stage: GrowthStage,
    modifier: Modifier = Modifier
) {
    val accent = when (stage) {
        GrowthStage.GERMINATION -> HydroSemanticColors.StageGermination
        GrowthStage.SEEDLING -> HydroSemanticColors.StageSeedling
        GrowthStage.VEGETATIVE -> HydroSemanticColors.StageVegetative
        GrowthStage.HARVEST_READY -> HydroSemanticColors.StageHarvest
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.16f)
    ) {
        Text(
            text = stage.displayName,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = accent,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PhStatusBadge(
    ph: Double,
    modifier: Modifier = Modifier,
    showStatusLabel: Boolean = false
) {
    val status = GrowthStageCalculator.evaluatePh(ph)
    val dark = isSystemInDarkTheme()
    val (fg, bg) = when (status) {
        PhStatus.OPTIMAL -> if (dark) {
            HydroSemanticColors.OptimalGreenDark to HydroSemanticColors.OptimalGreenBgDark
        } else {
            HydroSemanticColors.OptimalGreenLight to HydroSemanticColors.OptimalGreenBgLight
        }
        PhStatus.WARNING -> if (dark) {
            HydroSemanticColors.WarningAmberDark to HydroSemanticColors.WarningAmberBgDark
        } else {
            HydroSemanticColors.WarningAmberLight to HydroSemanticColors.WarningAmberBgLight
        }
        PhStatus.CRITICAL -> if (dark) {
            HydroSemanticColors.CriticalRedDark to HydroSemanticColors.CriticalRedBgDark
        } else {
            HydroSemanticColors.CriticalRedLight to HydroSemanticColors.CriticalRedBgLight
        }
    }

    val text = if (showStatusLabel) {
        String.format(Locale.US, "pH %.2f • %s", ph, status.label)
    } else {
        String.format(Locale.US, "pH %.2f", ph)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun GerminationRateBadge(
    summary: com.hydrotrack.app.domain.logic.GerminationSummary,
    modifier: Modifier = Modifier,
    compact: Boolean = true
) {
    val dark = isSystemInDarkTheme()
    val (fg, bg) = when (summary.quality) {
        com.hydrotrack.app.domain.logic.GerminationQuality.EXCELLENT -> if (dark) {
            HydroSemanticColors.OptimalGreenDark to HydroSemanticColors.OptimalGreenBgDark
        } else {
            HydroSemanticColors.OptimalGreenLight to HydroSemanticColors.OptimalGreenBgLight
        }
        com.hydrotrack.app.domain.logic.GerminationQuality.FAIR -> if (dark) {
            HydroSemanticColors.WarningAmberDark to HydroSemanticColors.WarningAmberBgDark
        } else {
            HydroSemanticColors.WarningAmberLight to HydroSemanticColors.WarningAmberBgLight
        }
        com.hydrotrack.app.domain.logic.GerminationQuality.LOW -> if (dark) {
            HydroSemanticColors.CriticalRedDark to HydroSemanticColors.CriticalRedBgDark
        } else {
            HydroSemanticColors.CriticalRedLight to HydroSemanticColors.CriticalRedBgLight
        }
    }

    val label = if (compact) {
        String.format(
            Locale.US,
            "%.0f%% germ (%d/%d)",
            summary.ratePercent,
            summary.germinatedCount,
            summary.totalSeedsSown
        )
    } else {
        String.format(
            Locale.US,
            "%.1f%% • %s",
            summary.ratePercent,
            summary.quality.label
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SurvivalRateBadge(
    summary: com.hydrotrack.app.domain.logic.SurvivalSummary,
    modifier: Modifier = Modifier,
    compact: Boolean = true
) {
    val dark = isSystemInDarkTheme()
    val (fg, bg) = when (summary.quality) {
        com.hydrotrack.app.domain.logic.GerminationQuality.EXCELLENT -> if (dark) {
            HydroSemanticColors.OptimalGreenDark to HydroSemanticColors.OptimalGreenBgDark
        } else {
            HydroSemanticColors.OptimalGreenLight to HydroSemanticColors.OptimalGreenBgLight
        }
        com.hydrotrack.app.domain.logic.GerminationQuality.FAIR -> if (dark) {
            HydroSemanticColors.WarningAmberDark to HydroSemanticColors.WarningAmberBgDark
        } else {
            HydroSemanticColors.WarningAmberLight to HydroSemanticColors.WarningAmberBgLight
        }
        com.hydrotrack.app.domain.logic.GerminationQuality.LOW -> if (dark) {
            HydroSemanticColors.CriticalRedDark to HydroSemanticColors.CriticalRedBgDark
        } else {
            HydroSemanticColors.CriticalRedLight to HydroSemanticColors.CriticalRedBgLight
        }
    }

    val label = if (compact) {
        String.format(
            Locale.US,
            "%.0f%% surv (%d/%d)",
            summary.survivalRatePercent,
            summary.healthySeedlingsCount,
            summary.baseCount
        )
    } else {
        String.format(
            Locale.US,
            "%.1f%% • %s",
            summary.survivalRatePercent,
            summary.quality.label
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun GrowthStageProgressBar(
    stage: GrowthStage,
    progressFraction: Float,
    modifier: Modifier = Modifier
) {
    val clamped = progressFraction.coerceIn(0f, 1f)
    val fillColor = when (stage) {
        GrowthStage.GERMINATION -> HydroSemanticColors.StageGermination
        GrowthStage.SEEDLING -> HydroSemanticColors.StageSeedling
        GrowthStage.VEGETATIVE -> HydroSemanticColors.StageVegetative
        GrowthStage.HARVEST_READY -> HydroSemanticColors.StageHarvest
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped.coerceAtLeast(0.03f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(5.dp))
                    .background(fillColor)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            GrowthStage.entries.forEach { item ->
                val active = item.stageIndex <= stage.stageIndex
                Text(
                    text = item.shortLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (item == stage) FontWeight.Bold else FontWeight.Normal,
                    color = if (active) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    }
                )
            }
        }
    }
}

@Composable
fun PhTrendChart(
    logs: List<NutrientLogEntity>,
    modifier: Modifier = Modifier
) {
    val chronological = logs.sortedBy { it.loggedAtEpochMillis }.takeLast(12)
    val minY = 4.5
    val maxY = 7.5
    val rangeY = maxY - minY

    val targetBandColor = HydroSemanticColors.OptimalGreenLight.copy(alpha = 0.16f)
    val targetBorderColor = HydroSemanticColors.OptimalGreenLight.copy(alpha = 0.55f)
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val lineColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(34.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("7.5", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("6.5", style = MaterialTheme.typography.labelSmall, color = HydroSemanticColors.OptimalGreenLight, fontWeight = FontWeight.Bold)
                Text("5.5", style = MaterialTheme.typography.labelSmall, color = HydroSemanticColors.OptimalGreenLight, fontWeight = FontWeight.Bold)
                Text("4.5", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.width(6.dp))

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                val padY = 12.dp.toPx()
                val padX = 14.dp.toPx()
                val chartHeight = (size.height - padY * 2).coerceAtLeast(1f)
                val chartWidth = (size.width - padX * 2).coerceAtLeast(1f)

                fun yForPh(ph: Double): Float {
                    val clamped = ph.coerceIn(minY, maxY)
                    val ratio = ((maxY - clamped) / rangeY).toFloat()
                    return padY + ratio * chartHeight
                }

                // Target 5.5 - 6.5 band
                val yTopTarget = yForPh(GrowthStageCalculator.OPTIMAL_PH_MAX)
                val yBottomTarget = yForPh(GrowthStageCalculator.OPTIMAL_PH_MIN)
                drawRect(
                    color = targetBandColor,
                    topLeft = Offset(0f, yTopTarget),
                    size = Size(size.width, yBottomTarget - yTopTarget)
                )

                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                listOf(4.5, 5.5, 6.5, 7.5).forEach { level ->
                    val y = yForPh(level)
                    val isTargetBound = level == 5.5 || level == 6.5
                    drawLine(
                        color = if (isTargetBound) targetBorderColor else gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = if (isTargetBound) 2.5f else 1.5f,
                        pathEffect = if (isTargetBound) dashEffect else null
                    )
                }

                if (chronological.isNotEmpty()) {
                    val points = chronological.mapIndexed { index, entry ->
                        val x = if (chronological.size == 1) {
                            padX + chartWidth / 2f
                        } else {
                            padX + (index.toFloat() / (chronological.size - 1).toFloat()) * chartWidth
                        }
                        Offset(x, yForPh(entry.ph))
                    }

                    if (points.size > 1) {
                        val path = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) {
                                lineTo(points[i].x, points[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = lineColor,
                            style = Stroke(
                                width = 5f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    points.forEachIndexed { idx, offset ->
                        val status = GrowthStageCalculator.evaluatePh(chronological[idx].ph)
                        val dotColor = when (status) {
                            PhStatus.OPTIMAL -> HydroSemanticColors.OptimalGreenLight
                            PhStatus.WARNING -> HydroSemanticColors.WarningAmberLight
                            PhStatus.CRITICAL -> HydroSemanticColors.CriticalRedLight
                        }
                        drawCircle(color = surfaceColor, radius = 10f, center = offset)
                        drawCircle(color = dotColor, radius = 7f, center = offset)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (chronological.isNotEmpty()) {
            val firstDate = Instant.ofEpochMilli(chronological.first().loggedAtEpochMillis)
                .atZone(DateTimeUtil.MANILA_ZONE).toLocalDate()
            val lastDate = Instant.ofEpochMilli(chronological.last().loggedAtEpochMillis)
                .atZone(DateTimeUtil.MANILA_ZONE).toLocalDate()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 40.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = DateTimeUtil.formatShortDate(firstDate),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Target band: 5.5–6.5",
                    style = MaterialTheme.typography.labelSmall,
                    color = HydroSemanticColors.OptimalGreenLight,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = DateTimeUtil.formatShortDate(lastDate),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Text(
                text = "Add pH readings above to visualize your nutrient trend against the 5.5–6.5 target band.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
