package com.framelog.app.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.runtime.getValue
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
import com.framelog.app.ui.theme.AuraLime
import com.framelog.app.ui.theme.CardDark
import com.framelog.app.ui.theme.CardElevated
import com.framelog.app.ui.theme.CoralCapsule
import com.framelog.app.ui.theme.MonoFont
import com.framelog.app.ui.theme.TextMuted
import com.framelog.app.ui.theme.TextPrimary
import com.framelog.app.ui.theme.TextSecondary
import com.framelog.app.ui.theme.VoidBlack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private val WeekdayLabels = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")

/**
 * Screen 05: Living, Breathing, Percentage-Scaled Dynamic Aurora Spectrum + Capsule Pillars!
 * Every glowing aura orb's radius, core intensity, and outward reach scale strictly with its real percentage!
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpectrumStatsScreen(
    stats: WatchStats,
    modifier: Modifier = Modifier
) {
    // Continuous 60fps organic aurora breathing & slow orbital drift
    val infiniteTransition = rememberInfiniteTransition(label = "auroraBreath")
    val orbitPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitPhase"
    )
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulsePhase"
    )

    val slices = stats.spectrumSlices
    // Smoothly animate percentage transitions whenever user tags more shows
    val animatedPercents = slices.mapIndexed { idx, slice ->
        animateFloatAsState(
            targetValue = slice.percent.toFloat(),
            animationSpec = tween(durationMillis = 700),
            label = "slicePct$idx"
        ).value
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        // 1. Top Card: Living Percentage-Scaled Dynamic Watch Aurora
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "动态观影光谱",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (stats.isUsingMoodSpectrum) {
                                "汇集 ${stats.totalMoodStarCount} 颗整剧/单季/单集星标 · 光团大小对应百分比"
                            } else {
                                "按片单状态分布 · 给整剧/单季/单集点亮星标即可生成情绪极光"
                            },
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                    Text(
                        text = "本月 ${stats.thisMonthEpisodes} 集",
                        fontFamily = MonoFont,
                        fontSize = 12.sp,
                        color = AuraLime
                    )
                }

                // Living Percentage-Scaled Multi-Lobe Aurora Canvas
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(226.dp)
                ) {
                    Canvas(modifier = Modifier.size(220.dp)) {
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.5f

                        // Delicate concentric radar rings (25%, 50%, 75% scale guides!)
                        listOf(0.46f, 0.32f, 0.18f).forEach { rFrac ->
                            drawCircle(
                                color = Color.White.copy(alpha = 0.06f),
                                radius = size.minDimension * rFrac,
                                center = Offset(cx, cy),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }

                        val count = slices.size.coerceAtLeast(1)
                        slices.forEachIndexed { idx, slice ->
                            val pct = animatedPercents.getOrElse(idx) { slice.percent.toFloat() }
                                .coerceIn(2f, 100f)
                            val frac = pct / 100f
                            val lobeColor = Color(slice.colorHex)

                            // Base angle evenly distributed + gentle organic breathing wobble
                            val baseAngle = -PI.toFloat() / 2f +
                                (idx * (2f * PI.toFloat() / count)) +
                                sin(orbitPhase + idx * 1.7f) * 0.18f

                            val breathScale = 1f + sin(pulsePhase + idx * 2.1f) * 0.055f

                            // STRICT PERCENTAGE-LINKED SIZE & REACH:
                            // - A 5% slice has ~24dp glow radius & sits compactly near center
                            // - A 70% slice blooms to ~96dp glow radius & reaches boldly outward!
                            val glowRadiusPx = (20.dp.toPx() + (sqrt(frac) * 52.dp.toPx()) + (frac * 32.dp.toPx())) * breathScale
                            val reachPx = if (count == 1) {
                                4.dp.toPx() * sin(orbitPhase)
                            } else {
                                (10.dp.toPx() + frac * 34.dp.toPx()) + cos(pulsePhase + idx * 1.3f) * 4.dp.toPx()
                            }

                            val lx = cx + cos(baseAngle) * reachPx
                            val ly = cy + sin(baseAngle) * reachPx

                            // 1) Wide atmospheric outer aura bloom
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        lobeColor.copy(alpha = (0.45f + 0.42f * frac).coerceAtMost(0.9f)),
                                        lobeColor.copy(alpha = 0.22f + 0.18f * frac),
                                        Color.Transparent
                                    ),
                                    center = Offset(lx, ly),
                                    radius = glowRadiusPx
                                ),
                                radius = glowRadiusPx,
                                center = Offset(lx, ly)
                            )

                            // 2) Luminous inner core strictly scaled by percentage
                            val coreRadiusPx = (glowRadiusPx * (0.34f + 0.18f * frac)).coerceAtLeast(8.dp.toPx())
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.55f * frac + 0.2f),
                                        lobeColor.copy(alpha = 0.88f),
                                        Color.Transparent
                                    ),
                                    center = Offset(lx, ly),
                                    radius = coreRadiusPx
                                ),
                                radius = coreRadiusPx,
                                center = Offset(lx, ly)
                            )

                            // 3) Crisp percentage-sized star anchor dot at lobe peak
                            val dotRadiusPx = (2.2.dp.toPx() + frac * 4.5.dp.toPx())
                            drawCircle(
                                color = Color.White.copy(alpha = 0.92f),
                                radius = dotRadiusPx,
                                center = Offset(lx, ly)
                            )
                        }
                    }
                }

                // Responsive Wrapping Legend Row showing every active slice's exact % and color dot
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    slices.forEach { slice ->
                        val dotCol = Color(slice.colorHex)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(dotCol)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "${slice.percent}% ${slice.label}",
                                fontFamily = MonoFont,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // 2. Bottom Card: p7 Vertical Rounded Capsule Pillars + Completion Progress Ring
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
