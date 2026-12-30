package com.framelog.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.framelog.app.data.DiaryNoteWithMedia
import com.framelog.app.data.MediaStorageHelper
import com.framelog.app.data.MediaSummary
import com.framelog.app.data.local.DiaryNoteEntity
import com.framelog.app.data.local.MediaType
import com.framelog.app.ui.components.P3RetroBevelButton
import com.framelog.app.ui.components.PosterImage
import com.framelog.app.ui.theme.AuraCoral
import com.framelog.app.ui.theme.AuraCyan
import com.framelog.app.ui.theme.CardDark
import com.framelog.app.ui.theme.CardElevated
import com.framelog.app.ui.theme.InkDark
import com.framelog.app.ui.theme.MonoFont
import com.framelog.app.ui.theme.TextMuted
import com.framelog.app.ui.theme.TextPrimary
import com.framelog.app.ui.theme.TextSecondary
import com.framelog.app.ui.theme.VoidBlack
import java.io.File

@Composable
fun FilmRollScreen(
    allNotes: List<DiaryNoteWithMedia>,
    summaries: List<MediaSummary>,
    storageHelper: MediaStorageHelper,
    onOpenMedia: (Long) -> Unit,
    onSetEpisodeMood: (mediaId: Long, seasonNumber: Int, episodeNumber: Int, moodTag: String) -> Unit,
    onQuickAddNote: (mediaId: Long, content: String, seasonNumber: Int?, episodeNumber: Int?, imagePaths: List<String>) -> Unit,
    onUpdateNote: (note: DiaryNoteEntity, content: String, seasonNumber: Int?, episodeNumber: Int?, imagePaths: List<String>) -> Unit,
    onDeleteNote: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var fullScreenImage by remember { mutableStateOf<String?>(null) }
    var showPickShowDialog by remember { mutableStateOf(false) }
    var targetSummaryForNote by remember { mutableStateOf<MediaSummary?>(null) }
    var editingItem by remember { mutableStateOf<DiaryNoteWithMedia?>(null) }
    var pendingDeleteNote by remember { mutableStateOf<DiaryNoteWithMedia?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 12.dp)
            ) {
                Text(
                    text = "观影碎碎念",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "35MM CONTACT SHEET // ${1080 + allNotes.size}",
                    fontFamily = MonoFont,
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp,
                    color = TextMuted
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.08f))
            )

            if (allNotes.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(32.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "胶片暗房里还没有冲印记录",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "点下方复古按钮，写下追剧时的吐槽或贴上名场面剧照",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 14.dp, top = 8.dp, bottom = 176.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    itemsIndexed(allNotes, key = { _, it -> it.note.id }) { index, item ->
                        val stills = storageHelper.parseImagePaths(item.note.imagePaths)
                        val frameImage = stills.firstOrNull() ?: item.posterPath
                        val epCode = item.note.seasonNumber?.let { s ->
                            if (item.note.episodeNumber != null) "S%02dE%02d".format(s, item.note.episodeNumber)
                            else "S%02d".format(s)
                        }
                        ContactSheetRow(
                            index = index,
                            item = item,
                            frameImagePath = frameImage,
                            extraStillCount = (stills.size - 1).coerceAtLeast(0),
                            episodeCode = epCode,
                            hasChalkCircle = index % 2 == 0,
                            onFrameClick = {
                                if (frameImage.isNotBlank()) fullScreenImage = frameImage
                                else onOpenMedia(item.note.mediaId)
                            },
                            onRowClick = { onOpenMedia(item.note.mediaId) },
                            onEditClick = { editingItem = item },
                            onDeleteClick = { pendingDeleteNote = item }
                        )
                    }
                }
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 76.dp)
        ) {
            P3RetroBevelButton(
                text = "写一条想法",
                onClick = {
                    if (summaries.size == 1) {
                        targetSummaryForNote = summaries.first()
                    } else if (summaries.isNotEmpty()) {
                        showPickShowDialog = true
                    }
                }
            )
        }
    }

    if (showPickShowDialog) {
        AlertDialog(
            onDismissRequest = { showPickShowDialog = false },
            containerColor = CardDark,
            title = { Text("选择要记录碎碎念的作品", color = TextPrimary) },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(260.dp)
                ) {
                    items(summaries, key = { it.item.id }) { s ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CardElevated)
                                .clickable {
                                    showPickShowDialog = false
                                    targetSummaryForNote = s
                                }
                                .padding(10.dp)
                        ) {
                            PosterImage(
                                posterPath = s.item.posterPath,
                                title = s.item.title,
                                accentIndex = s.item.accentColorIndex,
                                cornerRadius = 8.dp,
                                modifier = Modifier.width(34.dp).height(48.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(s.item.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1)
                                Text(s.progressBadgeText, fontFamily = MonoFont, fontSize = 11.sp, color = AuraCoral)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPickShowDialog = false }) { Text("取消", color = TextSecondary) }
            }
        )
    }

    targetSummaryForNote?.let { target ->
        val latestPair = if (target.latestWatchedSeason != null && target.latestWatchedEpisode != null) {
            target.latestWatchedSeason to target.latestWatchedEpisode
        } else null
        AddNoteDialog(
            isTvShow = target.item.mediaType == MediaType.TV_SHOW,
            seasons = target.seasons,
            latestWatchedPair = latestPair,
            defaultSeason = latestPair?.first ?: target.activeSeasonNumber,
            defaultEpisode = latestPair?.second ?: target.activeSeasonWatched.takeIf { it > 0 },
            initialNote = null,
            storageHelper = storageHelper,
            onDismiss = { targetSummaryForNote = null },
            onSaveEpisodeMoodOnly = { sNum, epNum, mood ->
                onSetEpisodeMood(target.item.id, sNum, epNum, mood)
                targetSummaryForNote = null
            },
            onSave = { content, seasonNum, epNum, images, epMood ->
                if (seasonNum != null && epNum != null && !epMood.isNullOrBlank()) {
                    onSetEpisodeMood(target.item.id, seasonNum, epNum, epMood)
                }
                onQuickAddNote(target.item.id, content, seasonNum, epNum, images)
                targetSummaryForNote = null
            }
        )
    }

    // Edit existing note from FilmRoll
    editingItem?.let { targetItem ->
        val matchedSummary = summaries.firstOrNull { it.item.id == targetItem.note.mediaId }
        val latestPair = if (matchedSummary?.latestWatchedSeason != null && matchedSummary.latestWatchedEpisode != null) {
            matchedSummary.latestWatchedSeason to matchedSummary.latestWatchedEpisode
        } else null
        AddNoteDialog(
            isTvShow = matchedSummary?.item?.mediaType != MediaType.MOVIE,
            seasons = matchedSummary?.seasons.orEmpty(),
            latestWatchedPair = latestPair,
            defaultSeason = targetItem.note.seasonNumber ?: 1,
            defaultEpisode = targetItem.note.episodeNumber,
            initialNote = targetItem.note,
            storageHelper = storageHelper,
            onDismiss = { editingItem = null },
            onSave = { content, seasonNum, epNum, images, epMood ->
                if (seasonNum != null && epNum != null && !epMood.isNullOrBlank()) {
                    onSetEpisodeMood(targetItem.note.mediaId, seasonNum, epNum, epMood)
                }
                onUpdateNote(targetItem.note, content, seasonNum, epNum, images)
                editingItem = null
            }
        )
    }

    // Mandatory delete confirmation dialog
    pendingDeleteNote?.let { itemToDelete ->
        AlertDialog(
            onDismissRequest = { pendingDeleteNote = null },
            containerColor = CardDark,
            title = { Text("确认删除这条想法？", color = TextPrimary) },
            text = {
                Text(
                    text = "《${itemToDelete.mediaTitle}》的这条碎碎念及关联剧照记录删除后无法恢复。",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteNote(itemToDelete.note.id)
                        pendingDeleteNote = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuraCoral, contentColor = InkDark)
                ) { Text("确认删除", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteNote = null }) { Text("保留", color = TextPrimary) }
            }
        )
    }

    fullScreenImage?.let { path ->
        Dialog(
            onDismissRequest = { fullScreenImage = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.96f))
                    .clickable { fullScreenImage = null },
                contentAlignment = Alignment.Center
            ) {
                val model: Any = File(path).takeIf { it.exists() } ?: path
                AsyncImage(
                    model = model,
                    contentDescription = "胶片大图",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun ContactSheetRow(
    index: Int,
    item: DiaryNoteWithMedia,
    frameImagePath: String,
    extraStillCount: Int,
    episodeCode: String?,
    hasChalkCircle: Boolean,
    onFrameClick: () -> Unit,
    onRowClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        // Left 35mm Celluloid Film Strip Segment
        Box(
            modifier = Modifier
                .width(156.dp)
                .background(Color(0xFF0E0D0C))
                .padding(vertical = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                VerticalSprocketRail(frameCode = "${24 + index}A")

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(96.dp)
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF1A1918))
                        .clickable { onFrameClick() }
                ) {
                    if (frameImagePath.isNotBlank()) {
                        val model: Any = File(frameImagePath).takeIf { it.exists() } ?: frameImagePath
                        AsyncImage(
                            model = model,
                            contentDescription = item.mediaTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        PosterImage(
                            posterPath = "",
                            title = item.mediaTitle,
                            accentIndex = item.accentColorIndex,
                            cornerRadius = 3.dp,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    if (episodeCode != null) {
                        Text(
                            text = episodeCode,
                            fontFamily = MonoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = AuraCoral,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }

                    if (extraStillCount > 0) {
                        Text(
                            text = "+$extraStillCount",
                            fontFamily = MonoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = InkDark,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.88f))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }

                VerticalSprocketRail(frameCode = "KODAK")
            }

            if (hasChalkCircle) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    rotate(degrees = -5f) {
                        drawOval(
                            color = Color(0xFFFFF8EA).copy(alpha = 0.86f),
                            topLeft = Offset(4.dp.toPx(), 6.dp.toPx()),
                            size = Size(size.width - 8.dp.toPx(), size.height - 12.dp.toPx()),
                            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawOval(
                            color = Color(0xFFFFF8EA).copy(alpha = 0.35f),
                            topLeft = Offset(6.dp.toPx(), 4.dp.toPx()),
                            size = Size(size.width - 11.dp.toPx(), size.height - 10.dp.toPx()),
                            style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.width(12.dp))

        // Right Editorial Note Column with Safe More (...) Menu
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable { onRowClick() }
                .padding(vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.mediaTitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AuraCoral,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Box {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .clickable { menuOpen = true }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreHoriz,
                            contentDescription = "更多",
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false },
                        modifier = Modifier.background(CardElevated)
                    ) {
                        DropdownMenuItem(
                            text = { Text("编辑想法", color = TextPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null, tint = AuraCyan, modifier = Modifier.size(16.dp)) },
                            onClick = {
                                menuOpen = false
                                onEditClick()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("删除想法", color = AuraCoral) },
                            leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = AuraCoral, modifier = Modifier.size(16.dp)) },
                            onClick = {
                                menuOpen = false
                                onDeleteClick()
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(2.dp))
            Text(
                text = item.note.content.ifBlank { "（剧照珍藏帧）" },
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = TextPrimary,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.note.noteDate.replace('-', '.'),
                    fontFamily = MonoFont,
                    fontSize = 10.sp,
                    color = TextMuted
                )
                if (!hasChalkCircle) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "✓ OK",
                        fontFamily = MonoFont,
                        fontSize = 10.sp,
                        color = Color(0xFFFFF8EA).copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
private fun VerticalSprocketRail(frameCode: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(16.dp)
            .height(104.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Canvas(
            modifier = Modifier
                .width(10.dp)
                .weight(1f)
        ) {
            val holeW = 6.dp.toPx()
            val holeH = 4.5.dp.toPx()
            val step = 11.dp.toPx()
            var y = 4.dp.toPx()
            while (y + holeH <= size.height) {
                drawRoundRect(
                    color = Color(0xFF332E29),
                    topLeft = Offset((size.width - holeW) / 2f, y),
                    size = Size(holeW, holeH),
                    cornerRadius = CornerRadius(1.2.dp.toPx(), 1.2.dp.toPx())
                )
                y += step
            }
        }
        Text(
            text = frameCode.take(3),
            fontFamily = MonoFont,
            fontSize = 6.sp,
            color = Color(0xFFD69845).copy(alpha = 0.75f)
        )
    }
}
