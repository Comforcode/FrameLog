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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.framelog.app.ui.theme.VoidBlack
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val GlowStopLime = Color(0xFFD6FF57)
private val GlowStopGold = Color(0xFFF6D95C)
private val GlowStopCoral = Color(0xFFFF884D)
private val UndatedWatchedBg = Color(0xFF343846)
private val UndatedWatchedBorder = Color(0xFF9FB86A)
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
 * Glowing circular episode matrix supporting:
 * - Single tap -> toggle watched/unwatched
 * - Double tap on same episode -> open single-episode 3D mood star & note sheet (without altering watched state!)
 * - Hold & drag (or direct drag) -> batch swipe multi-select
 * - Colored top-right star jewel indicator when an individual episode has a 3D mood star!
 */
@Composable
fun EpisodeDragGrid(
    episodeCount: Int,
    watchedEpisodes: Set<Int>,
    undatedWatchedEpisodes: Set<Int> = emptySet(),
    highlightedDateEpisodes: Set<Int> = emptySet(),
    latestWatchedEpisode: Int? = null,
    episodeMoods: Map<Int, String> = emptyMap(),
    dateAssignMode: Boolean = false,
    directDragMode: Boolean,
    onBatchSetWatched: (episodes: Set<Int>, watched: Boolean) -> Unit,
    onEpisodeDoubleTap: ((episodeNumber: Int) -> Unit)? = null,
    modifier: Modifier = Modifier,
    columns: Int = 6
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val latestWatched by rememberUpdatedState(watchedEpisodes)
    val latestHighlighted by rememberUpdatedState(highlightedDateEpisodes)
    val latestDateAssignMode by rememberUpdatedState(dateAssignMode)
    val latestCallback by rememberUpdatedState(onBatchSetWatched)
    val latestDoubleTap by rememberUpdatedState(onEpisodeDoubleTap)

    val cellBoundsInRoot = remember(episodeCount) { mutableStateMapOf<Int, Rect>() }
    var gridOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    val pendingSingleTapJobs = remember { mutableMapOf<Int, Job>() }

    var isDragging by remember { mutableStateOf(false) }
    var dragTargetWatched by remember { mutableStateOf(true) }
    var dragStartEp by remember { mutableStateOf<Int?>(null) }
    var dragHoveredSet by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var lastHitEp by remember { mutableStateOf<Int?>(null) }

    fun findEpisodeAtLocal(localPos: Offset): Int? {
        val rootPoint = gridOriginInRoot + localPos
        return cellBoundsInRoot.entries.firstOrNull { (_, rect) -> rect.contains(rootPoint) }?.key
    }

    fun shouldTurnOn(ep: Int): Boolean {
        return if (latestDateAssignMode) {
            ep !in latestHighlighted
        } else {
            ep !in latestWatched
        }
    }

    fun startDragAt(localPos: Offset) {
        val startEp = findEpisodeAtLocal(localPos) ?: return
        pendingSingleTapJobs.values.forEach { it.cancel() }
        pendingSingleTapJobs.clear()
        isDragging = true
        dragStartEp = startEp
        lastHitEp = startEp
        dragTargetWatched = shouldTurnOn(startEp)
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
                        val doubleTapHandler = latestDoubleTap
                        if (doubleTapHandler == null) {
                            val target = shouldTurnOn(ep)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            latestCallback(setOf(ep), target)
                        } else {
                            val existingJob = pendingSingleTapJobs[ep]
                            if (existingJob != null && existingJob.isActive) {
                                // Second tap on the SAME episode circle within 230ms -> Double Tap!
                                existingJob.cancel()
                                pendingSingleTapJobs.remove(ep)
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                doubleTapHandler(ep)
                            } else {
                                pendingSingleTapJobs[ep] = scope.launch {
                                    delay(230L)
                                    pendingSingleTapJobs.remove(ep)
                                    val target = shouldTurnOn(ep)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    latestCallback(setOf(ep), target)
                                }
                            }
                        }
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
                    val isUndated = !inDragSelection && epNum in undatedWatchedEpisodes
                    val isOnTargetDate = epNum in highlightedDateEpisodes
                    val moodStar = episodeMoods[epNum]?.let { NanoStarStyle.fromMood(it) }
                    val colFrac = if (columns > 1) colIdx.toFloat() / (columns - 1).toFloat() else 0f

                    EpisodeCircleCell(
                        episodeNumber = epNum,
                        colFraction = colFrac,
                        isWatched = effectiveWatched,
                        isUndated = isUndated,
                        isOnTargetDate = isOnTargetDate,
                        isLatestWatched = epNum == latestWatchedEpisode,
                        isActivelyDragged = inDragSelection,
                        moodStar = moodStar,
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
    isUndated: Boolean,
    isOnTargetDate: Boolean,
    isLatestWatched: Boolean,
    isActivelyDragged: Boolean,
    moodStar: NanoStarStyle?,
    modifier: Modifier = Modifier
) {
    val activeGlow = remember(colFraction) { episodeGradientColor(colFraction) }
    val bgColor by animateColorAsState(
        targetValue = when {
            !isWatched -> UnwatchedCircle
            isUndated -> UndatedWatchedBg
            else -> activeGlow
        },
        label = "epBg"
    )
    val textColor by animateColorAsState(
        targetValue = when {
            !isWatched -> UnwatchedText
            isUndated -> GlowStopLime
            else -> InkDark
        },
        label = "epText"
    )

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    if (isWatched && !isUndated) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    activeGlow.copy(alpha = if (isActivelyDragged) 0.55f else 0.32f),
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
                    when {
                        isActivelyDragged -> Modifier.border(2.dp, Color.White, CircleShape)
                        isOnTargetDate -> Modifier.border(2.dp, Color.White, CircleShape)
                        isLatestWatched -> Modifier.border(2.dp, Color.White, CircleShape)
                        isWatched && isUndated -> Modifier.border(1.5.dp, UndatedWatchedBorder, CircleShape)
                        else -> Modifier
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
            if (isWatched && !isUndated) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                        .size(3.5.dp)
                        .clip(CircleShape)
                        .background(InkDark.copy(alpha = 0.55f))
                )
            }
        }

        // Crisp colored star jewel indicator at top-right when this episode has a 3D mood star!
        if (moodStar != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-2).dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(moodStar.accent)
                    .border(1.5.dp, VoidBlack, CircleShape)
            ) {
                Text(
                    text = "✦",
                    fontSize = 7.sp,
                    lineHeight = 8.sp,
                    fontWeight = FontWeight.Black,
                    color = InkDark
                )
            }
        }
    }
}
