package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.FinancialCalculators
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CoralLoss
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MintGain
import com.example.ui.theme.SageMutedText
import com.example.ui.theme.WarmIvory

data class AllocationSlice(
    val label: String,
    val amountInr: Double,
    val color: Color
)

@Composable
fun PortfolioGrowthLineChart(
    points: List<Double>,
    labels: List<String>,
    modifier: Modifier = Modifier
) {
    val safePoints = if (points.size >= 2) points else listOf(1000.0, 1080.0, 1170.0, 1265.0, 1370.0, 1485.0)
    val safeLabels = if (labels.size == safePoints.size) labels else List(safePoints.size) { "M${it + 1}" }

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            val w = size.width
            val h = size.height
            val padTop = 12.dp.toPx()
            val padBottom = 10.dp.toPx()
            val usableHeight = (h - padTop - padBottom).coerceAtLeast(10f)

            val minVal = safePoints.minOrNull() ?: 0.0
            val maxVal = (safePoints.maxOrNull() ?: 1.0).coerceAtLeast(minVal + 1.0)
            val range = maxVal - minVal

            val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            for (i in 0..3) {
                val y = padTop + usableHeight * (i / 3f)
                drawLine(
                    color = EmeraldBorder.copy(alpha = 0.55f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dash
                )
            }

            val coords = safePoints.mapIndexed { index, value ->
                val x = if (safePoints.size == 1) w / 2f else (index.toFloat() / (safePoints.size - 1)) * w
                val norm = ((value - minVal) / range).toFloat()
                val y = padTop + usableHeight * (1f - norm)
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 1 until coords.size) {
                    val prev = coords[i - 1]
                    val curr = coords[i]
                    val midX = (prev.x + curr.x) / 2f
                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, h)
                lineTo(coords.first().x, h)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        LuxuryGold.copy(alpha = 0.34f),
                        MintGain.copy(alpha = 0.06f),
                        Color.Transparent
                    )
                )
            )

            drawPath(
                path = linePath,
                brush = Brush.horizontalGradient(listOf(MintGain, LuxuryGold, ChampagneGold)),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            coords.forEachIndexed { idx, pt ->
                drawCircle(
                    color = if (idx == coords.lastIndex) ChampagneGold else LuxuryGold,
                    radius = if (idx == coords.lastIndex) 5.dp.toPx() else 3.5.dp.toPx(),
                    center = pt
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            safeLabels.forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = SageMutedText
                )
            }
        }
    }
}

@Composable
fun AllocationDonutChart(
    slices: List<AllocationSlice>,
    centerTitle: String,
    centerSubtitle: String,
    modifier: Modifier = Modifier
) {
    val total = slices.sumOf { it.amountInr }.coerceAtLeast(1.0)
    val palette = listOf(LuxuryGold, MintGain, ChampagneGold, EmeraldBright, BurnishedGold)
    val safeSlices = if (slices.isNotEmpty() && slices.sumOf { it.amountInr } > 0.0) {
        slices
    } else {
        listOf(AllocationSlice("No Active Plans", 1.0, EmeraldBorder))
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            modifier = Modifier.size(144.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(144.dp)) {
                val strokeWidth = 20.dp.toPx()
                val inset = strokeWidth / 2f
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                var startAngle = -90f
                safeSlices.forEachIndexed { idx, slice ->
                    val sweep = ((slice.amountInr / total) * 360.0).toFloat().coerceAtLeast(4f)
                    val color = if (slice.color != Color.Unspecified) slice.color else palette[idx % palette.size]
                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = (sweep - 2f).coerceAtLeast(2f),
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    startAngle += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = centerTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = centerSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = SageMutedText
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            safeSlices.forEach { slice ->
                val pct = if (slices.isNotEmpty()) (slice.amountInr / total) * 100.0 else 0.0
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(slice.color)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = slice.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmIvory
                        )
                    }
                    Text(
                        text = if (slices.isNotEmpty()) "${String.format("%.0f", pct)}%" else "0%",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                }
            }
        }
    }
}

@Composable
fun PrincipalVsGainBar(
    principalInr: Double,
    gainInr: Double,
    isLoss: Boolean = false,
    modifier: Modifier = Modifier
) {
    val safePrincipal = principalInr.coerceAtLeast(1.0)
    val safeAbsGain = kotlin.math.abs(gainInr)
    val total = (safePrincipal + safeAbsGain).coerceAtLeast(1.0)
    val principalFraction = (safePrincipal / total).toFloat().coerceIn(0.05f, 0.95f)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(8.dp))
        ) {
            val splitX = size.width * principalFraction
            drawRoundRect(
                color = LuxuryGold,
                topLeft = Offset.Zero,
                size = Size(splitX, size.height),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            )
            drawRoundRect(
                color = if (isLoss) CoralLoss else MintGain,
                topLeft = Offset(splitX + 3.dp.toPx(), 0f),
                size = Size((size.width - splitX - 3.dp.toPx()).coerceAtLeast(0f), size.height),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Principal: ${FinancialCalculators.formatInr(principalInr)}",
                style = MaterialTheme.typography.labelSmall,
                color = ChampagneGold
            )
            Text(
                text = "${if (isLoss) "Loss" else "Gain"}: ${FinancialCalculators.formatInr(safeAbsGain)}",
                style = MaterialTheme.typography.labelSmall,
                color = if (isLoss) CoralLoss else MintGain
            )
        }
    }
}
