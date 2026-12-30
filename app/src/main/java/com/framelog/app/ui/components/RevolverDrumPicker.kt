package com.framelog.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.framelog.app.data.local.SeasonEntity
import com.framelog.app.ui.theme.AuraCoral
import com.framelog.app.ui.theme.AuraLime
import com.framelog.app.ui.theme.CardElevated
import com.framelog.app.ui.theme.InkDark
import com.framelog.app.ui.theme.MonoFont
import com.framelog.app.ui.theme.TextMuted
import com.framelog.app.ui.theme.TextPrimary
import com.framelog.app.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * 3D Mechanical Drum Wheel Picker (形态 B) for linking a Diary Note to Season & Episode!
 * Defaults straight to the user's most recently watched episode and clicks mechanically on each notch.
 */
@Composable
fun RevolverDrumEpisodePicker(
    seasons: List<SeasonEntity>,
    selectedSeason: Int,
    selectedEpisode: Int,
    latestWatchedPair: Pair<Int, Int>?,
    onSelectionChanged: (seasonNumber: Int, episodeNumber: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val seasonList = remember(seasons) {
        if (seasons.isNotEmpty()) seasons.sortedBy { it.seasonNumber }
        else (1..6).map { SeasonEntity(mediaId = 0, seasonNumber = it, episodeCount = 24) }
    }

    val seasonNumbers = remember(seasonList) { seasonList.map { it.seasonNumber } }
    val currentSeasonEntity = seasonList.firstOrNull { it.seasonNumber == selectedSeason } ?: seasonList.first()
    val maxEpisodes = currentSeasonEntity.episodeCount.coerceAtLeast(1)
    val episodeNumbers = remember(maxEpisodes) { (1..maxEpisodes).toList() }

    val isLatestWatched = latestWatchedPair != null &&
        latestWatchedPair.first == selectedSeason &&
        latestWatchedPair.second == selectedEpisode

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF0E0E13))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(18.dp))
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "上下拨动滚轮切换集数",
                fontSize = 11.sp,
                color = TextMuted,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (isLatestWatched) AuraCoral else CardElevated)
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Text(
                    text = if (isLatestWatched) {
                        "S%02dE%02d · 最近刚看".format(selectedSeason, selectedEpisode)
                    } else {
                        "S%02dE%02d".format(selectedSeason, selectedEpisode)
                    },
                    fontFamily = MonoFont,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    color = if (isLatestWatched) InkDark else AuraLime
                )
            }
        }

        // Dual 3D Mechanical Drum Chamber
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(134.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF08080B))
                .drawWithContent {
                    drawContent()
                    // Top & Bottom 3D cylindrical shadow vignette
                    drawRect(
                        brush = Brush.verticalGradient(
                            0.0f to Color(0xFF08080B),
                            0.26f to Color.Transparent,
                            0.74f to Color.Transparent,
                            1.0f to Color(0xFF08080B)
                        )
                    )
                }
        ) {
            // Center glowing aiming chamber bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .height(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AuraLime.copy(alpha = 0.12f))
                    .border(1.5.dp, AuraLime.copy(alpha = 0.72f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp)
            ) {
                Text("▸", fontFamily = MonoFont, fontSize = 12.sp, color = AuraLime)
                Spacer(Modifier.weight(1f))
                Text("◂", fontFamily = MonoFont, fontSize = 12.sp, color = AuraLime)
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Drum: Season (S01, S02...)
                val sIdx = seasonNumbers.indexOf(selectedSeason).coerceAtLeast(0)
                MechanicalDrumWheel(
                    items = seasonNumbers,
                    selectedIndex = sIdx,
                    formatItem = { "S%02d".format(it) },
                    onIndexSelected = { newIdx ->
                        val newSeason = seasonNumbers.getOrElse(newIdx) { 1 }
                        val newMaxEp = (seasonList.firstOrNull { it.seasonNumber == newSeason }?.episodeCount ?: 24)
                            .coerceAtLeast(1)
                        onSelectionChanged(newSeason, selectedEpisode.coerceIn(1, newMaxEp))
                    },
                    modifier = Modifier
                        .weight(0.42f)
                        .fillMaxHeight()
                )

                // Subtle vertical divider axle
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(84.dp)
                        .background(Color.White.copy(alpha = 0.08f))
                )

                // Right Drum: Episode (第 01 集 .. 第 24 集)
                val eIdx = (selectedEpisode - 1).coerceIn(0, episodeNumbers.lastIndex)
                MechanicalDrumWheel(
                    items = episodeNumbers,
                    selectedIndex = eIdx,
                    formatItem = { "第 %02d 集".format(it) },
                    onIndexSelected = { newIdx ->
                        val newEp = episodeNumbers.getOrElse(newIdx) { 1 }
                        onSelectionChanged(selectedSeason, newEp)
                    },
                    modifier = Modifier
                        .weight(0.58f)
                        .fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun <T> MechanicalDrumWheel(
    items: List<T>,
    selectedIndex: Int,
    formatItem: (T) -> String,
    onIndexSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val latestOnSelect by rememberUpdatedState(onIndexSelected)
    val latestItemsSize by rememberUpdatedState(items.size)

    val itemPitchPx = with(density) { 32.dp.toPx() }
    val cylinderRadiusPx = with(density) { 56.dp.toPx() }

    val scrollIndex = remember { Animatable(selectedIndex.toFloat()) }
    var lastTickIndex by remember { mutableIntStateOf(selectedIndex) }

    // Sync external changes (e.g. season changed clamping episode index)
    LaunchedEffect(selectedIndex, items.size) {
        val clamped = selectedIndex.coerceIn(0, items.lastIndex)
        if (!scrollIndex.isRunning && abs(scrollIndex.value - clamped) > 0.05f) {
            scrollIndex.snapTo(clamped.toFloat())
            lastTickIndex = clamped
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .pointerInput(items.size) {
                detectTapGestures { tapOffset ->
                    val centerY = size.height / 2f
                    val delta = if (tapOffset.y < centerY - itemPitchPx * 0.45f) -1
                    else if (tapOffset.y > centerY + itemPitchPx * 0.45f) 1
                    else 0
                    if (delta != 0) {
                        val next = (scrollIndex.value.roundToInt() + delta).coerceIn(0, latestItemsSize - 1)
                        scope.launch {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            lastTickIndex = next
                            latestOnSelect(next)
                            scrollIndex.animateTo(
                                targetValue = next.toFloat(),
                                animationSpec = spring(
                                    dampingRatio = 0.78f,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                    }
                }
            }
            .pointerInput(items.size) {
                val velocityTracker = VelocityTracker()
                detectVerticalDragGestures(
                    onDragStart = {
                        velocityTracker.resetTracking()
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                        val maxIdx = (latestItemsSize - 1).coerceAtLeast(0).toFloat()
                        val nextVal = (scrollIndex.value - dragAmount / itemPitchPx).coerceIn(0f, maxIdx)
                        scope.launch {
                            scrollIndex.snapTo(nextVal)
                            val rounded = nextVal.roundToInt()
                            if (rounded != lastTickIndex) {
                                lastTickIndex = rounded
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                latestOnSelect(rounded)
                            }
                        }
                    },
                    onDragEnd = {
                        val velPxPerSec = velocityTracker.calculateVelocity().y
                        val projectedDelta = -(velPxPerSec / itemPitchPx) * 0.16f
                        val maxIdx = (latestItemsSize - 1).coerceAtLeast(0)
                        val target = (scrollIndex.value + projectedDelta).roundToInt().coerceIn(0, maxIdx)
                        scope.launch {
                            if (target != lastTickIndex) {
                                lastTickIndex = target
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            latestOnSelect(target)
                            scrollIndex.animateTo(
                                targetValue = target.toFloat(),
                                animationSpec = spring(
                                    dampingRatio = 0.76f,
                                    stiffness = 380f
                                )
                            )
                        }
                    },
                    onDragCancel = {
                        val maxIdx = (latestItemsSize - 1).coerceAtLeast(0)
                        val target = scrollIndex.value.roundToInt().coerceIn(0, maxIdx)
                        scope.launch {
                            latestOnSelect(target)
                            scrollIndex.animateTo(target.toFloat())
                        }
                    }
                )
            }
    ) {
        val currentCenter = scrollIndex.value
        val minVisible = (currentCenter - 3f).toInt().coerceAtLeast(0)
        val maxVisible = (currentCenter + 3f).toInt().coerceAtMost(items.lastIndex)

        for (i in minVisible..maxVisible) {
            val diff = i - currentCenter // in item slots
            val angleRad = (diff * 0.44f).toDouble()
            if (abs(angleRad) >= PI / 2) continue

            val yOffsetPx = (sin(angleRad) * cylinderRadiusPx).toFloat()
            val depthCos = cos(angleRad).toFloat().coerceIn(0f, 1f)
            val isLocked = abs(diff) < 0.45f

            Text(
                text = formatItem(items[i]),
                fontFamily = MonoFont,
                fontWeight = if (isLocked) FontWeight.Black else FontWeight.SemiBold,
                fontSize = if (isLocked) 15.sp else 13.sp,
                color = if (isLocked) AuraLime else TextSecondary,
                maxLines = 1,
                modifier = Modifier
                    .offset { IntOffset(0, yOffsetPx.roundToInt()) }
                    .graphicsLayer {
                        scaleY = 0.65f + 0.35f * depthCos
                        scaleX = 0.82f + 0.18f * depthCos
                        alpha = (depthCos * depthCos).coerceIn(0.12f, 1f)
                        rotationX = (-diff * 22f).coerceIn(-65f, 65f)
                    }
            )
        }
    }
}
