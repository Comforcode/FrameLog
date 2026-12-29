package com.framelog.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.framelog.app.ui.theme.InkDark
import com.framelog.app.ui.theme.MonoFont

private val GlowStopLime = Color(0xFFD6FF57)
private val GlowStopGold = Color(0xFFF6D95C)
private val GlowStopCoral = Color(0xFFFF884D)
private val UnwatchedCircle = Color(0xFF22222B)
private val UnwatchedText = Color(0xFFA2A2B4)

private fun episodeGradientColor(colFraction: Float): Color {
    val t = colFraction.coerceIn(0f, 1f)
    return if (t < 0.5f) {
        lerp(GlowStopLime, GlowStopGold, t * 2f)
    } else {
        lerp(GlowStopGold, GlowStopCoral, (t - 0.5f) * 2f)
    }
}

/**
 * Glowing Lime -> Gold -> Tangerine circular episode matrix matching Nano Banana Board 1 Screen 02!
 */
@Composable
fun EpisodeDragGrid(
    episodeCount: Int,
    watchedEpisodes: Set<Int>,
    directDragMode: Boolean,
    onBatchSetWatched: (episodes: Set<Int>, watched: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = 6
) {
    val haptic = LocalHapticFeedback.current
    val latestWatched by rememberUpdatedState(watchedEpisodes)
    val latestCallback by rememberUpdatedState(onBatchSetWatched)

    val cellBoundsInRoot = remember(episodeCount) { mutableStateMapOf<Int, Rect>() }
    var gridOriginInRoot by remember { mutableStateOf(Offset.Zero) }

    var isDragging by remember { mutableStateOf(false) }
    var dragTargetWatched by remember { mutableStateOf(true) }
    var dragStartEp by remember { mutableStateOf<Int?>(null) }
    var dragHoveredSet by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var lastHitEp by remember { mutableStateOf<Int?>(null) }

    fun findEpisodeAtLocal(localPos: Offset): Int? {
        val rootPoint = gridOriginInRoot + localPos
        return cellBoundsInRoot.entries.firstOrNull { (_, rect) -> rect.contains(rootPoint) }?.key
    }

    fun startDragAt(localPos: Offset) {
        val startEp = findEpisodeAtLocal(localPos) ?: return
        isDragging = true
        dragStartEp = startEp
        lastHitEp = startEp
        dragTargetWatched = startEp !in latestWatched
        dragHoveredSet = setOf(startEp)
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun updateDragAt(localPos: Offset) {
        if (!isDragging) return
        val hitEp = findEpisodeAtLocal(localPos) ?: return
        if (hitEp != lastHitEp) {
            lastHitEp = hitEp
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        val anchor = dragStartEp
        dragHoveredSet = if (anchor != null) {
            val lo = minOf(anchor, hitEp)
            val hi = maxOf(anchor, hitEp)
            (lo..hi).toSet()
        } else {
            dragHoveredSet + hitEp
        }
    }

    fun commitDrag() {
        if (isDragging && dragHoveredSet.isNotEmpty()) {
            latestCallback(dragHoveredSet, dragTargetWatched)
        }
        isDragging = false
        dragStartEp = null
        lastHitEp = null
        dragHoveredSet = emptySet()
    }

    fun cancelDrag() {
        isDragging = false
        dragStartEp = null
        lastHitEp = null
        dragHoveredSet = emptySet()
    }

    val rows = remember(episodeCount, columns) {
        (1..episodeCount).chunked(columns)
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                val bounds = coords.boundsInRoot()
                gridOriginInRoot = Offset(bounds.left, bounds.top)
            }
            .pointerInput(episodeCount) {
                detectTapGestures(
                    onTap = { localPos ->
                        val ep = findEpisodeAtLocal(localPos) ?: return@detectTapGestures
                        val target = ep !in latestWatched
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        latestCallback(setOf(ep), target)
                    }
                )
            }
            .pointerInput(episodeCount, directDragMode) {
                if (directDragMode) {
                    detectDragGestures(
                        onDragStart = { startDragAt(it) },
                        onDrag = { change, _ ->
                            change.consume()
                            updateDragAt(change.position)
                        },
                        onDragEnd = { commitDrag() },
                        onDragCancel = { cancelDrag() }
                    )
                } else {
                    detectDragGesturesAfterLongPress(
                        onDragStart = { startDragAt(it) },
                        onDrag = { change, _ ->
                            change.consume()
                            updateDragAt(change.position)
                        },
                        onDragEnd = { commitDrag() },
                        onDragCancel = { cancelDrag() }
                    )
                }
            }
    ) {
        rows.forEach { rowEpisodes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                rowEpisodes.forEachIndexed { colIdx, epNum ->
                    val inDragSelection = isDragging && epNum in dragHoveredSet
                    val effectiveWatched = if (inDragSelection) {
                        dragTargetWatched
                    } else {
                        epNum in watchedEpisodes
                    }
                    val colFrac = if (columns > 1) colIdx.toFloat() / (columns - 1).toFloat() else 0f

                    EpisodeCircleCell(
                        episodeNumber = epNum,
                        colFraction = colFrac,
                        isWatched = effectiveWatched,
                        isActivelyDragged = inDragSelection,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .onGloballyPositioned { coords ->
                                cellBoundsInRoot[epNum] = coords.boundsInRoot()
                            }
                    )
                }
                repeat(columns - rowEpisodes.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun EpisodeCircleCell(
    episodeNumber: Int,
    colFraction: Float,
    isWatched: Boolean,
    isActivelyDragged: Boolean,
    modifier: Modifier = Modifier
) {
    val activeGlow = remember(colFraction) { episodeGradientColor(colFraction) }
    val bgColor by animateColorAsState(
        targetValue = if (isWatched) activeGlow else UnwatchedCircle,
        label = "epBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isWatched) InkDark else UnwatchedText,
        label = "epText"
    )

    Box(
        modifier = modifier
            .drawBehind {
                if (isWatched) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                activeGlow.copy(alpha = if (isActivelyDragged) 0.55f else 0.34f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension * 0.78f
                        ),
                        radius = size.minDimension * 0.78f,
                        center = center
                    )
                }
            }
            .clip(CircleShape)
            .background(bgColor)
            .then(
                if (isActivelyDragged) {
                    Modifier.border(2.dp, Color.White, CircleShape)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = episodeNumber.toString(),
            fontFamily = MonoFont,
            fontWeight = if (isWatched) FontWeight.Black else FontWeight.SemiBold,
            fontSize = if (episodeNumber >= 100) 11.sp else 13.sp,
            color = textColor
        )
    }
}
