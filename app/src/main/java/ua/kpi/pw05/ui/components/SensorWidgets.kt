package ua.kpi.pw05.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun SensorGauge(
    label: String,
    value: Float,
    maxValue: Float,
    unit: String,
    accent: Color,
    modifier: Modifier = Modifier,
    size: Dp = 140.dp
) {
    val progress = (value / maxValue.coerceAtLeast(0.01f)).coerceIn(0f, 1f)
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
            Canvas(modifier = Modifier.size(size)) {
                val stroke = 14.dp.toPx()
                val diameter = min(this.size.width, this.size.height) - stroke
                val topLeft = Offset(
                    (this.size.width - diameter) / 2f,
                    (this.size.height - diameter) / 2f
                )
                drawArc(
                    color = Color.LightGray.copy(alpha = 0.35f),
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(accent.copy(alpha = 0.5f), accent)),
                    startAngle = 135f,
                    sweepAngle = 270f * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                val angle = Math.toRadians((135.0 + 270.0 * progress))
                val radius = diameter / 2f
                val cx = this.size.width / 2f
                val cy = this.size.height / 2f
                val needleLen = radius * 0.72f
                drawLine(
                    color = accent,
                    start = Offset(cx, cy),
                    end = Offset(
                        cx + needleLen * cos(angle).toFloat(),
                        cy + needleLen * sin(angle).toFloat()
                    ),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(color = accent, radius = 6.dp.toPx(), center = Offset(cx, cy))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "%.1f".format(value),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(text = unit, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(text = label, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
fun LightLevelBar(
    lux: Float,
    maxLux: Float = 1000f,
    modifier: Modifier = Modifier
) {
    val progress = (lux / maxLux).coerceIn(0f, 1f)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Illuminance proxy", fontWeight = FontWeight.Medium)
            Text("%.0f lx".format(lux))
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
                .background(Color(0xFFE6E2DA), RoundedCornerShape(10.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(18.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFF5D76E), Color(0xFFF5A623), Color(0xFFE67E22))
                        ),
                        RoundedCornerShape(10.dp)
                    )
            )
        }
    }
}

@Composable
fun SensorChip(
    title: String,
    value: String,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(
                if (active) MaterialTheme.colorScheme.primary.copy(0.12f)
                else Color(0xFFEDEAE4),
                RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(
                    if (active) Color(0xFF27AE60) else Color.Gray,
                    CircleShape
                )
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.65f))
            Text(value, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    }
}

@Composable
fun LineChart(
    values: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = Color(0xFF1B3A4B),
    fillColor: Color = Color(0xFF4ECDC4).copy(alpha = 0.25f)
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        if (values.size < 2) return@Canvas
        val maxV = values.maxOrNull()?.coerceAtLeast(0.01f) ?: 1f
        val minV = values.minOrNull() ?: 0f
        val range = (maxV - minV).coerceAtLeast(0.01f)
        val stepX = size.width / (values.size - 1).toFloat()
        val points = values.mapIndexed { index, v ->
            Offset(
                x = index * stepX,
                y = size.height - ((v - minV) / range) * size.height
            )
        }
        for (i in 0 until points.lastIndex) {
            drawLine(
                color = fillColor,
                start = points[i],
                end = Offset(points[i].x, size.height),
                strokeWidth = stepX
            )
        }
        for (i in 0 until points.lastIndex) {
            drawLine(
                color = lineColor,
                start = points[i],
                end = points[i + 1],
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        points.lastOrNull()?.let {
            drawCircle(color = lineColor, radius = 6.dp.toPx(), center = it)
        }
    }
}

@Composable
fun BarChart(
    values: List<Float>,
    modifier: Modifier = Modifier,
    barColor: Color = Color(0xFFF5A623)
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        if (values.isEmpty()) return@Canvas
        val maxV = values.maxOrNull()?.coerceAtLeast(0.01f) ?: 1f
        val barWidth = size.width / (values.size * 1.4f)
        values.forEachIndexed { index, v ->
            val h = (v / maxV) * size.height
            val left = index * (barWidth * 1.4f)
            drawRoundRect(
                color = barColor.copy(alpha = 0.85f),
                topLeft = Offset(left, size.height - h),
                size = Size(barWidth, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
        }
    }
}
