package com.framelog.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.framelog.app.data.WatchStats
import com.framelog.app.ui.theme.AuraCoral
import com.framelog.app.ui.theme.AuraCyan
import com.framelog.app.ui.theme.AuraLime
import com.framelog.app.ui.theme.AuraPink
import com.framelog.app.ui.theme.CardDark
import com.framelog.app.ui.theme.CardElevated
import com.framelog.app.ui.theme.CoralCapsule
import com.framelog.app.ui.theme.MonoFont
import com.framelog.app.ui.theme.TextMuted
import com.framelog.app.ui.theme.TextPrimary
import com.framelog.app.ui.theme.TextSecondary
import com.framelog.app.ui.theme.VoidBlack

private val WeekdayLabels = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
private val LegendColors = listOf(AuraCyan, AuraPink, AuraCoral)

/**
 * Screen 05: p2 Glowing Multi-Lobe Aura Spectrum + p7 Vertical Capsule Pillars & Ring
 * (matches Nano Banana Board 2 Center Phone!).
 */
@Composable
fun SpectrumStatsScreen(
    stats: WatchStats,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        // 1. Top Card: p2 "本月观影光谱" Organic Glowing Multi-Lobe Aura Metaball
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(CardDark)
                    .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(28.dp))
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "本月观影光谱",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "本月 ${stats.thisMonthEpisodes} 集",
                        fontFamily = MonoFont,
                        fontSize = 12.sp,
                        color = AuraLime
                    )
                }

                // Multi-lobe glowing p2 Aura Canvas
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                ) {
                    Canvas(modifier = Modifier.size(200.dp)) {
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.5f

                        // Subtle concentric radar rings
                        listOf(0.46f, 0.33f).forEach { rFrac ->
                            drawCircle(
                                color = Color.White.copy(alpha = 0.06f),
                                radius = size.minDimension * rFrac,
                                center = Offset(cx, cy),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }

                        // Top-center hot pink lobe
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFF3DA8), Color(0xFFFF3DA8).copy(alpha = 0.25f), Color.Transparent),
                                center = Offset(cx + 2.dp.toPx(), cy - 42.dp.toPx()),
                                radius = 56.dp.toPx()
                            ),
                            radius = 56.dp.toPx(),
                            center = Offset(cx + 2.dp.toPx(), cy - 42.dp.toPx())
                        )
                        // Left magenta-coral lobe
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFF5E8E), Color(0xFFFF8A4C).copy(alpha = 0.3f), Color.Transparent),
                                center = Offset(cx - 38.dp.toPx(), cy - 8.dp.toPx()),
                                radius = 58.dp.toPx()
                            ),
                            radius = 58.dp.toPx(),
                            center = Offset(cx - 38.dp.toPx(), cy - 8.dp.toPx())
                        )
                        // Center-bottom warm golden-lime bridge
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFE8FF5A), Color(0xFFFFB84D).copy(alpha = 0.38f), Color.Transparent),
                                center = Offset(cx + 8.dp.toPx(), cy + 34.dp.toPx()),
                                radius = 62.dp.toPx()
                            ),
                            radius = 62.dp.toPx(),
                            center = Offset(cx + 8.dp.toPx(), cy + 34.dp.toPx())
                        )
                        // Right ice-cyan lobe
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF62E6FF), Color(0xFF62E6FF).copy(alpha = 0.22f), Color.Transparent),
                                center = Offset(cx + 46.dp.toPx(), cy + 2.dp.toPx()),
                                radius = 48.dp.toPx()
                            ),
                            radius = 48.dp.toPx(),
                            center = Offset(cx + 46.dp.toPx(), cy + 2.dp.toPx())
                        )
                    }
                }

                // Bottom legend row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    stats.spectrumBreakdown.take(3).forEachIndexed { idx, (label, pct) ->
                        val dotCol = LegendColors.getOrElse(idx) { AuraLime }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(dotCol)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "$pct% $label",
                                fontFamily = MonoFont,
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // 2. Bottom Card: p7 Vertical Rounded Capsule Pillars + 85% Circular Progress Ring
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(CardDark)
                    .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(28.dp))
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "每周刷剧丰度指数",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "单日峰值 ${stats.bestDayEpisodeCount} 集",
                        fontFamily = MonoFont,
                        fontSize = 11.sp,
                        color = CoralCapsule
                    )
                }

                Spacer(Modifier.height(18.dp))

                val maxCount = (stats.weekdayCounts.maxOrNull() ?: 1).coerceAtLeast(1)
                val hasAny = stats.weekdayCounts.any { it > 0 }
                // Fallback preview rhythm only when zero episodes watched yet
                val demoHeights = listOf(0.45f, 0.28f, 0.78f, 0.48f, 0.64f, 0.34f, 0.48f)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(138.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (i in 0..6) {
                        val raw = stats.weekdayCounts.getOrElse(i) { 0 }
                        val fillFrac = if (hasAny) {
                            (raw.toFloat() / maxCount.toFloat()).coerceIn(0.12f, 1f)
                        } else {
                            demoHeights[i]
                        }
                        val barColor = when {
                            i == 6 -> Color.White
                            i % 2 == 0 -> AuraLime
                            else -> CoralCapsule
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Box(
                                contentAlignment = Alignment.BottomCenter,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .background(CardElevated)
                            ) {
                                if (!hasAny || raw > 0) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight(fillFrac)
                                            .clip(CircleShape)
                                            .background(barColor)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = WeekdayLabels[i],
                                fontSize = 10.sp,
                                color = TextMuted
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.07f))
                )

                Spacer(Modifier.height(16.dp))

                // Circular Progress Ring + Total Metrics (Board 2 Center Phone bottom!)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val ringSweep = (stats.completionPercent / 100f) * 360f
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(54.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 6.dp.toPx()
                            drawArc(
                                color = Color(0xFF252530),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokeW)
                            )
                            drawArc(
                                color = AuraLime,
                                startAngle = -90f,
                                sweepAngle = ringSweep.coerceAtLeast(18f),
                                useCenter = false,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }
                    }

                    Spacer(Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${stats.completionPercent}%",
                            fontFamily = MonoFont,
                            fontWeight = FontWeight.Black,
                            fontSize = 26.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = "片单总完成度 · 累计已刷 ${stats.totalEpisodesWatched} 集 · 看完电影 ${stats.totalMoviesCompleted} 部",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
