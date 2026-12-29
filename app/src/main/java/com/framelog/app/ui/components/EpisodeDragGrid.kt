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
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.framelog.app.ui.theme.AuraCoral
import com.framelog.app.ui.theme.AuraLime
import com.framelog.app.ui.theme.BorderSubtle
import com.framelog.app.ui.theme.CardElevated
import com.framelog.app.ui.theme.MonoFont
import com.framelog.app.ui.theme.TextSecondary
import com.framelog.app.ui.theme.VoidBlack

/**
 * Circular episode matrix inspired by p6 & p7 with WeChat-style drag-to-select!
 *
 * - Tap any episode circle to toggle watched/unwatched.
 * - Long-press and slide (or slide directly when [directDragMode] is enabled)
 *   to batch-mark or batch-unmark every episode your finger sweeps across.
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

    // Active drag preview state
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
        // Range-select from anchor to current episode (just like WeChat photo picker!)
        // so sliding diagonally across rows selects every episode in between cleanly.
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
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowEpisodes.forEach { epNum ->
                    val inDragSelection = isDragging && epNum in dragHoveredSet
                    val effectiveWatched = if (inDragSelection) {
                        dragTargetWatched
                    } else {
                        epNum in watchedEpisodes
                    }

                    EpisodeCircleCell(
                        episodeNumber = epNum,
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
                // Fill remaining columns to keep uniform circle sizing on the last row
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
    isWatched: Boolean,
    isActivelyDragged: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            isActivelyDragged && isWatched -> AuraCoral
            isActivelyDragged && !isWatched -> CardElevated
            isWatched -> AuraLime
            else -> CardElevated
        },
        label = "epBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isWatched) VoidBlack else TextSecondary,
        label = "epText"
    )
    val borderColor = when {
        isActivelyDragged -> AuraCoral
        isWatched -> AuraLime
        else -> BorderSubtle
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bgColor)
            .border(width = if (isActivelyDragged) 2.dp else 1.dp, color = borderColor, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = episodeNumber.toString(),
            fontFamily = MonoFont,
            fontWeight = if (isWatched) FontWeight.Black else FontWeight.Medium,
            fontSize = if (episodeNumber >= 100) 11.sp else 13.sp,
            color = textColor
        )
    }
}
