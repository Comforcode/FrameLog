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
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.framelog.app.data.EpisodeMoodHighlight
import com.framelog.app.data.SpectrumSlice
import com.framelog.app.data.WatchStats
import com.framelog.app.ui.components.NanoStarBadgeImage
import com.framelog.app.ui.components.NanoStarStyle
import com.framelog.app.ui.theme.AuraLime
import com.framelog.app.ui.theme.CardDark
import com.framelog.app.ui.theme.CardElevated
import com.framelog.app.ui.theme.CoralCapsule
import com.framelog.app.ui.theme.InkDark
import com.framelog.app.ui.theme.MonoFont
import com.framelog.app.ui.theme.StarAssetBg
import com.framelog.app.ui.theme.TextMuted
import com.framelog.app.ui.theme.TextPrimary
import com.framelog.app.ui.theme.TextSecondary
import com.framelog.app.ui.theme.VoidBlack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val WeekdayLabels = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")

/**
 * Screen 05 (v1.5.0 Concept B):
 * Magnitude-Matched Bento Spectrum Gallery!
 * - Top Hero Card: Full-bleed p2 silky aura gradient + Swiss geometric crosshair reticle for Whole Works (1 work = 1 vote).
 * - Middle Dual Bento Cards:
 *     Left  -> Season Impressions (3D glowing Nano Banana star + rounded capsule bars, 1 season = 1 vote).
 *     Right -> Episode Highlights (p3 cyber-funk pixel-dot matrix spectrum + clickable starred episode chips, 1 episode = 1 vote).
 * - Bottom Card: p7 Weekly Binge Capsule Pillars & Overall Completion Ring.
 */
@Composable
fun SpectrumStatsScreen(
    stats: WatchStats,
    onOpenMedia: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bentoSpectrum")
    val driftPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "driftPhase"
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

    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        // 1. Macro Tier: Whole-Works Full-Bleed p2 Aura Mesh Card
        item {
            val workSlices = stats.workSpectrumSlices.ifEmpty { stats.spectrumSlices }
            WorksAuraHeroCard(
                slices = workSlices,
                workStarCount = stats.workStarCount,
                hasWorkMoods = stats.hasWorkMoods,
                thisMonthEpisodes = stats.thisMonthEpisodes,
                driftPhase = driftPhase
            )
        }

        // 2. Meso & Micro Tiers: Side-by-Side Dual Bento Cards (Seasons + Episodes)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SeasonImpressionBentoCard(
                    seasonSlices = stats.seasonSpectrumSlices,
                    seasonStarCount = stats.seasonStarCount,
                    dominantMood = stats.dominantSeasonMood,
                    pulsePhase = pulsePhase,
                    modifier = Modifier
                        .weight(1f)
                        .height(242.dp)
                )

                EpisodeHighlightBentoCard(
                    episodeSlices = stats.episodeSpectrumSlices,
                    episodeStarCount = stats.episodeStarCount,
                    highlights = stats.episodeHighlights,
                    pulsePhase = pulsePhase,
                    onOpenMedia = onOpenMedia,
                    modifier = Modifier
                        .weight(1f)
                        .height(242.dp)
                )
            }
        }

        // 3. Weekly Capsule Pillars + Library Completion Progress Ring
        item {
            WeeklyAbundanceCard(stats = stats)
        }
    }
}

private fun liftToSilkTone(colorHex: Long): Color {
    val raw = Color(colorHex)
    return lerp(raw, Color.White, 0.18f)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorksAuraHeroCard(
    slices: List<SpectrumSlice>,
    workStarCount: Int,
    hasWorkMoods: Boolean,
    thisMonthEpisodes: Int,
    driftPhase: Float,
    modifier: Modifier = Modifier
) {
    val primary = slices.firstOrNull() ?: SpectrumSlice("神作", 58, 0xFF62D8FF)
    val animatedPrimaryPct by animateFloatAsState(
        targetValue = primary.percent.toFloat(),
        animationSpec = tween(durationMillis = 650),
        label = "primaryWorkPct"
    )

    // Build 4 harmonious p2 corner colors driven by user's real whole-work slices!
    val cPrimary = liftToSilkTone(primary.colorHex)
    val cTopLeft = slices.getOrNull(1)?.let { liftToSilkTone(it.colorHex) } ?: Color(0xFFFF59B8)
    val cTopRight = slices.getOrNull(2)?.let { liftToSilkTone(it.colorHex) } ?: Color(0xFFFFA84C)
    val cBottomRight = slices.getOrNull(3)?.let { liftToSilkTone(it.colorHex) } ?: Color(0xFFE6FA68)

    val p0Frac = (primary.percent / 100f).coerceIn(0.20f, 1f)
    val p1Frac = ((slices.getOrNull(1)?.percent ?: 30) / 100f).coerceIn(0.15f, 0.85f)
    val p2Frac = ((slices.getOrNull(2)?.percent ?: 22) / 100f).coerceIn(0.15f, 0.80f)
    val p3Frac = ((slices.getOrNull(3)?.percent ?: 20) / 100f).coerceIn(0.15f, 0.80f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(252.dp)
            .clip(RoundedCornerShape(28.dp))
            .drawBehind {
                // Silky bright pastel undercoat so overlapping radial blooms stay luminous with zero muddy gaps
                drawRect(color = Color(0xFFF3CAE0))

                val maxDim = size.maxDimension
                val ox = sin(driftPhase) * size.width * 0.05f
                val oy = cos(driftPhase) * size.height * 0.05f

                // Top-Left Bloom
                val tlCenter = Offset(size.width * 0.14f + ox, size.height * 0.16f + oy)
                val tlRadius = maxDim * (0.58f + 0.30f * p1Frac)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(cTopLeft, cTopLeft.copy(alpha = 0.55f), Color.Transparent),
                        center = tlCenter,
                        radius = tlRadius
                    ),
                    radius = tlRadius,
                    center = tlCenter
                )

                // Top-Right Bloom
                val trCenter = Offset(size.width * 0.88f - oy, size.height * 0.18f + ox)
                val trRadius = maxDim * (0.56f + 0.28f * p2Frac)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(cTopRight, cTopRight.copy(alpha = 0.50f), Color.Transparent),
                        center = trCenter,
                        radius = trRadius
                    ),
                    radius = trRadius,
                    center = trCenter
                )

                // Bottom-Right Bloom
                val brCenter = Offset(size.width * 0.86f - ox, size.height * 0.88f - oy)
                val brRadius = maxDim * (0.60f + 0.28f * p3Frac)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(cBottomRight, cBottomRight.copy(alpha = 0.55f), Color.Transparent),
                        center = brCenter,
                        radius = brRadius
                    ),
                    radius = brRadius,
                    center = brCenter
                )

                // Primary Dominant Whole-Work Bloom (sweeps across Bottom-Left to Center proportionally!)
                val blCenter = Offset(size.width * 0.22f + oy, size.height * 0.84f - ox)
                val blRadius = maxDim * (0.66f + 0.44f * p0Frac)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(cPrimary, cPrimary.copy(alpha = 0.65f), Color.Transparent),
                        center = blCenter,
                        radius = blRadius
                    ),
                    radius = blRadius,
                    center = blCenter
                )
            }
            .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(28.dp))
    ) {
        // p2 Swiss Geometric Reticle Overlay (Center Circle + Axis Hairlines + 4 Corner '+' Marks)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.48f
            val r = size.minDimension * 0.25f
            val lineCol = Color.White.copy(alpha = 0.54f)
            val shadowCol = InkDark.copy(alpha = 0.12f)
            val strokePx = 1.dp.toPx()

            // Subtle contrast ring + crisp white circle
            drawCircle(
                color = shadowCol,
                radius = r + 0.8.dp.toPx(),
                center = Offset(cx, cy),
                style = Stroke(width = strokePx)
            )
            drawCircle(
                color = lineCol,
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = strokePx)
            )

            // Horizontal & Vertical extended axis hairlines
            val span = r * 1.48f
            drawLine(
                color = lineCol,
                start = Offset(cx - span, cy),
                end = Offset(cx + span, cy),
                strokeWidth = strokePx
            )
            drawLine(
                color = lineCol,
                start = Offset(cx, cy - span),
                end = Offset(cx, cy + span),
                strokeWidth = strokePx
            )

            // 4 Swiss '+' registration marks around the reticle corners
            val crossOffset = r * 0.86f
            val arm = 4.5.dp.toPx()
            val corners = listOf(
                Offset(cx - crossOffset, cy - crossOffset),
                Offset(cx + crossOffset, cy - crossOffset),
                Offset(cx - crossOffset, cy + crossOffset),
                Offset(cx + crossOffset, cy + crossOffset)
            )
            corners.forEach { pt ->
                drawLine(lineCol, Offset(pt.x - arm, pt.y), Offset(pt.x + arm, pt.y), strokeWidth = strokePx)
                drawLine(lineCol, Offset(pt.x, pt.y - arm), Offset(pt.x, pt.y + arm), strokeWidth = strokePx)
            }
        }

        // Editorial Content Overlay
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            // Top Header Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "整部作品光谱 · WORKS",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.3.sp,
                    color = InkDark.copy(alpha = 0.86f),
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(InkDark.copy(alpha = 0.13f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (hasWorkMoods) "${workStarCount} 部作品 · 本月${thisMonthEpisodes}集"
                        else "按状态 · 本月${thisMonthEpisodes}集",
                        fontFamily = MonoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = InkDark.copy(alpha = 0.84f)
                    )
                }
            }

            // Bottom Dominant Metric + Secondary Slice Pills
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${animatedPrimaryPct.toInt()}%",
                        fontFamily = MonoFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 42.sp,
                        lineHeight = 44.sp,
                        color = InkDark
                    )
                    Text(
                        text = primary.label,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = InkDark,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                if (slices.size > 1) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        slices.drop(1).take(4).forEach { slice ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(InkDark.copy(alpha = 0.12f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color(slice.colorHex))
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${slice.percent}% ${slice.label}",
                                    fontFamily = MonoFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = InkDark.copy(alpha = 0.88f)
                                )
                            }
                        }
                    }
                } else if (!hasWorkMoods) {
                    Text(
                        text = "给电影或整部剧集点亮 3D 星标即可生成专属极光",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkDark.copy(alpha = 0.68f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SeasonImpressionBentoCard(
    seasonSlices: List<SpectrumSlice>,
    seasonStarCount: Int,
    dominantMood: String,
    pulsePhase: Float,
    modifier: Modifier = Modifier
) {
    val starStyle = remember(dominantMood) {
        NanoStarStyle.fromMood(dominantMood) ?: NanoStarStyle.FROSTED
    }
    val breathScale = 1f + sin(pulsePhase) * 0.04f

    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(StarAssetBg)
            .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(24.dp))
            .padding(14.dp)
    ) {
        Text(
            text = "单季印象 · ${seasonStarCount}季",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // Floating 3D Nano Banana Star with radial aura halo
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .drawBehind {
                    val glowAlpha = if (seasonStarCount > 0) 0.24f else 0.10f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                starStyle.accent.copy(alpha = glowAlpha),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension * 0.56f
                        ),
                        radius = size.minDimension * 0.56f,
                        center = center
                    )
                }
        ) {
            NanoStarBadgeImage(
                style = starStyle,
                cornerRadius = 20.dp,
                modifier = Modifier
                    .size(78.dp)
                    .graphicsLayer {
                        scaleX = breathScale
                        scaleY = breathScale
                        alpha = if (seasonStarCount > 0) 1f else 0.52f
                    }
            )
        }

        // Rounded Capsule Progress Bars (matching Nano Banana Screen 02 bottom-left!)
        if (seasonSlices.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                seasonSlices.take(3).forEach { slice ->
                    val fillFrac = (slice.percent / 100f).coerceIn(0.12f, 1f)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = slice.label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary,
                            maxLines = 1,
                            modifier = Modifier.width(26.dp)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1B1B24))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(fillFrac)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(slice.colorHex),
                                                liftToSilkTone(slice.colorHex)
                                            )
                                        )
                                    )
                            )
                        }
                        Text(
                            text = "${slice.percent}%",
                            fontFamily = MonoFont,
                            fontSize = 10.sp,
                            color = TextMuted,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(28.dp)
                        )
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0.64f, 0.38f).forEach { w ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF171720))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(w)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                        )
                    }
                }
                Text(
                    text = "详情页点「第X季」可评星",
                    fontSize = 10.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EpisodeHighlightBentoCard(
    episodeSlices: List<SpectrumSlice>,
    episodeStarCount: Int,
    highlights: List<EpisodeMoodHighlight>,
    pulsePhase: Float,
    onOpenMedia: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val matrixSlices = remember(episodeSlices) {
        episodeSlices.ifEmpty {
            listOf(
                SpectrumSlice("神作", 36, 0xFF62D8FF),
                SpectrumSlice("烧脑", 34, 0xFF5AFF6C),
                SpectrumSlice("上头", 30, 0xFFFF4DB8)
            )
        }
    }

    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(StarAssetBg)
            .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(24.dp))
            .padding(14.dp)
    ) {
        Text(
            text = "单集高光 · ${episodeStarCount}集",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // p3 Cyber-Funk Pixel-Dot Spectrum Matrix + Floating Starred Episode Chips
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 6.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cols = 15
                val rows = 11
                val stepX = size.width / cols.toFloat()
                val stepY = size.height / rows.toFloat()
                val dotR = (minOf(stepX, stepY) * 0.27f).coerceIn(1.5.dp.toPx(), 2.6.dp.toPx())

                // Build cumulative color stops [0..1] from real episode percentage shares
                val totalPct = matrixSlices.sumOf { it.percent }.coerceAtLeast(1)
                var acc = 0f
                val thresholds = matrixSlices.map { s ->
                    acc += s.percent.toFloat() / totalPct.toFloat()
                    acc to Color(s.colorHex)
                }

                val basePresence = if (episodeStarCount > 0) 0.90f else 0.42f

                for (r in 0 until rows) {
                    val ny = (r + 0.5f) / rows.toFloat()
                    for (c in 0 until cols) {
                        val nx = (c + 0.5f) / cols.toFloat()

                        // Soft radial vignette so outer pixel dots melt into #09090B obsidian
                        val dx = (nx - 0.5f) * 2f
                        val dy = (ny - 0.5f) * 2f
                        val dist = hypot(dx, dy)
                        val vignette = (1.18f - dist * 0.78f).coerceIn(0.08f, 1f)

                        // Map diagonal position to episode mood color share
                        val diag = (nx * 0.62f + ny * 0.38f).coerceIn(0f, 1f)
                        val dotColor = thresholds.firstOrNull { diag <= it.first }?.second
                            ?: thresholds.last().second

                        val wave = 0.72f + 0.28f * sin(pulsePhase + c * 0.48f + r * 0.36f)
                        val alpha = (basePresence * vignette * wave).coerceIn(0.05f, 0.95f)

                        drawCircle(
                            color = dotColor.copy(alpha = alpha),
                            radius = dotR,
                            center = Offset(nx * size.width, ny * size.height)
                        )
                    }
                }
            }

            if (highlights.isNotEmpty()) {
                val first = highlights[0]
                EpisodeCalloutChip(
                    highlight = first,
                    onClick = { onOpenMedia(first.mediaId) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 2.dp)
                )

                val second = highlights.getOrNull(1)
                if (second != null) {
                    EpisodeCalloutChip(
                        highlight = second,
                        onClick = { onOpenMedia(second.mediaId) },
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(bottom = 4.dp, start = 2.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF12121A).copy(alpha = 0.88f))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "双击单集圆圈 ✦ 点亮",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )
                }
            }
        }

        // Compact bottom percentage readout for Episode tier
        if (episodeSlices.isNotEmpty()) {
            val summaryText = episodeSlices.take(2).joinToString(" · ") { "${it.percent}% ${it.label}" }
            Text(
                text = summaryText,
                fontFamily = MonoFont,
                fontSize = 10.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            Text(
                text = "记录单集高能与踩雷瞬间",
                fontSize = 10.sp,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EpisodeCalloutChip(
    highlight: EpisodeMoodHighlight,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(highlight.colorHex)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF101018).copy(alpha = 0.90f))
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "✦",
                fontSize = 10.sp,
                color = accent
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = highlight.code,
                fontFamily = MonoFont,
                fontWeight = FontWeight.Black,
                fontSize = 11.sp,
                color = TextPrimary
            )
        }
        Text(
            text = "${highlight.mediaTitle.take(4)} · ${highlight.moodLabel}",
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WeeklyAbundanceCard(
    stats: WatchStats,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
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
