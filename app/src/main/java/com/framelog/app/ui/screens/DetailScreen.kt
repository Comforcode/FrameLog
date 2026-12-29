package com.framelog.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.framelog.app.data.MediaDetailData
import com.framelog.app.data.MediaStorageHelper
import com.framelog.app.data.local.DiaryNoteEntity
import com.framelog.app.data.local.MediaItemEntity
import com.framelog.app.data.local.MediaType
import com.framelog.app.data.local.SeasonEntity
import com.framelog.app.data.local.WatchStatus
import com.framelog.app.ui.components.AuraGlowHeaderBackdrop
import com.framelog.app.ui.components.AuraMoodBadge
import com.framelog.app.ui.components.EpisodeDragGrid
import com.framelog.app.ui.components.FilmStripGallery
import com.framelog.app.ui.components.MonoMetricPill
import com.framelog.app.ui.components.PosterImage
import com.framelog.app.ui.theme.AuraCoral
import com.framelog.app.ui.theme.AuraGold
import com.framelog.app.ui.theme.AuraLime
import com.framelog.app.ui.theme.AuraPink
import com.framelog.app.ui.theme.BorderSubtle
import com.framelog.app.ui.theme.CardDark
import com.framelog.app.ui.theme.CardElevated
import com.framelog.app.ui.theme.MonoFont
import com.framelog.app.ui.theme.SurfaceDark
import com.framelog.app.ui.theme.TextMuted
import com.framelog.app.ui.theme.TextPrimary
import com.framelog.app.ui.theme.TextSecondary
import com.framelog.app.ui.theme.VoidBlack
import com.framelog.app.ui.theme.accentForIndex
import kotlinx.coroutines.launch
import java.io.File

private val PresetMoods = listOf("神作", "上头", "治愈", "下饭", "烧脑", "emo")

@Composable
fun DetailScreen(
    detail: MediaDetailData?,
    storageHelper: MediaStorageHelper,
    onBack: () -> Unit,
    onEditMedia: (Long) -> Unit,
    onDeleteMedia: (Long) -> Unit,
    onUpdateMedia: (MediaItemEntity) -> Unit,
    onBatchSetEpisodes: (seasonNumber: Int, episodes: Set<Int>, watched: Boolean) -> Unit,
    onAddSeason: (episodeCount: Int) -> Unit,
    onUpdateSeasonCount: (SeasonEntity, Int) -> Unit,
    onDeleteSeason: (SeasonEntity) -> Unit,
    onAddNote: (content: String, seasonNumber: Int?, episodeNumber: Int?, imagePaths: List<String>) -> Unit,
    onDeleteNote: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    if (detail == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(VoidBlack),
            contentAlignment = Alignment.Center
        ) {
            Text("加载中...", color = TextSecondary)
        }
        return
    }

    val item = detail.item
    val seasons = detail.seasons
    var selectedSeasonNumber by remember(item.id) {
        mutableIntStateOf(seasons.firstOrNull()?.seasonNumber ?: 1)
    }
    LaunchedEffect(seasons) {
        if (seasons.isNotEmpty() && seasons.none { it.seasonNumber == selectedSeasonNumber }) {
            selectedSeasonNumber = seasons.first().seasonNumber
        }
    }
    val currentSeason = seasons.firstOrNull { it.seasonNumber == selectedSeasonNumber }

    // Direct drag mode lets the user sweep across episodes without even long-pressing
    var directDragMode by remember { mutableStateOf(false) }

    // Dialog states
    var showAddSeasonDialog by remember { mutableStateOf(false) }
    var showEditSeasonDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var fullScreenImagePath by remember { mutableStateOf<String?>(null) }

    val watchedInCurrentSeason = remember(detail.watchedMap, selectedSeasonNumber) {
        detail.watchedMap.keys
            .filter { it.first == selectedSeasonNumber }
            .map { it.second }
            .toSet()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        AuraGlowHeaderBackdrop(
            primaryColor = accentForIndex(item.accentColorIndex),
            secondaryColor = AuraPink,
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        )

        LazyColumn(
            contentPadding = PaddingValues(bottom = 64.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Top App Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "返回",
                            tint = TextPrimary
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { onEditMedia(item.id) }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "编辑", tint = TextPrimary)
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "删除", tint = AuraCoral)
                    }
                }
            }

            // Hero Info Card
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    PosterImage(
                        posterPath = item.posterPath,
                        title = item.title,
                        accentIndex = item.accentColorIndex,
                        cornerRadius = 18.dp,
                        modifier = Modifier
                            .width(108.dp)
                            .height(156.dp)
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        if (item.originalTitle.isNotBlank()) {
                            Text(
                                text = item.originalTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MonoMetricPill(
                                text = if (item.mediaType == MediaType.TV_SHOW) "剧集" else "电影",
                                accent = AuraLime
                            )
                            item.releaseYear?.let {
                                MonoMetricPill(text = it.toString(), accent = TextSecondary)
                            }
                            if (item.rating > 0f) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = AuraGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(2.dp))
                                    Text(
                                        text = "%.1f".format(item.rating),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AuraGold
                                    )
                                }
                            }
                        }

                        if (item.moodTag.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            AuraMoodBadge(mood = item.moodTag)
                        }

                        if (item.tags.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = item.tags.split(",", "，").filter { it.isNotBlank() }.joinToString("  ") { "#${it.trim()}" },
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Quick Watch Status Strip
            item {
                Spacer(Modifier.height(16.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(WatchStatus.entries) { status ->
                        val selected = item.watchStatus == status
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (selected) AuraLime else CardDark)
                                .border(1.dp, if (selected) AuraLime else BorderSubtle, CircleShape)
                                .clickable {
                                    onUpdateMedia(item.copy(watchStatus = status))
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = status.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) VoidBlack else TextSecondary
                            )
                        }
                    }
                }
            }

            // TV Show Multi-Season + Drag-to-Select Episode Matrix
            if (item.mediaType == MediaType.TV_SHOW) {
                item {
                    Spacer(Modifier.height(20.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(CardDark)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(24.dp))
                            .padding(16.dp)
                    ) {
                        // Season Tabs Row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "剧集进度",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            if (currentSeason != null) {
                                MonoMetricPill(
                                    text = "${watchedInCurrentSeason.size}/${currentSeason.episodeCount}",
                                    accent = AuraLime
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            // Toggle Direct Swipe Multi-Select Mode
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (directDragMode) AuraCoral else CardElevated)
                                    .border(
                                        1.dp,
                                        if (directDragMode) AuraCoral else BorderSubtle,
                                        CircleShape
                                    )
                                    .clickable { directDragMode = !directDragMode }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Swipe,
                                    contentDescription = null,
                                    tint = if (directDragMode) VoidBlack else AuraCoral,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (directDragMode) "连选已开" else "滑动连选",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (directDragMode) VoidBlack else TextPrimary
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (directDragMode) {
                                "直接按住格子左右/上下滑过即可连续勾选或取消"
                            } else {
                                "轻点单集打卡 · 长按后滑动连选（或点右上角开启免长按滑动）"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )

                        Spacer(Modifier.height(12.dp))

                        // Season Selector Pills
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(seasons, key = { it.id }) { season ->
                                val isSelected = season.seasonNumber == selectedSeasonNumber
                                val sWatched = detail.watchedMap.keys.count { it.first == season.seasonNumber }
                                val isSeasonDone = sWatched >= season.episodeCount && season.episodeCount > 0
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isSelected -> AuraLime
                                                isSeasonDone -> AuraLime.copy(alpha = 0.16f)
                                                else -> CardElevated
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) AuraLime else BorderSubtle,
                                            CircleShape
                                        )
                                        .clickable { selectedSeasonNumber = season.seasonNumber }
                                        .padding(horizontal = 13.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "S%02d (%d/%d)".format(season.seasonNumber, sWatched, season.episodeCount),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) VoidBlack else TextPrimary
                                    )
                                }
                            }
                            item {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(CardElevated)
                                        .border(1.dp, BorderSubtle, CircleShape)
                                        .clickable { showAddSeasonDialog = true }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "+ 新季",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AuraCoral
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // Episode Drag-to-Select Circular Grid!
                        if (currentSeason != null) {
                            EpisodeDragGrid(
                                episodeCount = currentSeason.episodeCount,
                                watchedEpisodes = watchedInCurrentSeason,
                                directDragMode = directDragMode,
                                onBatchSetWatched = { eps, watched ->
                                    onBatchSetEpisodes(currentSeason.seasonNumber, eps, watched)
                                }
                            )

                            Spacer(Modifier.height(14.dp))

                            // Quick Season Actions
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val allWatched = watchedInCurrentSeason.size >= currentSeason.episodeCount
                                SmallActionChip(
                                    label = if (allWatched) "清空本季" else "全选本季",
                                    accent = if (allWatched) TextSecondary else AuraLime,
                                    onClick = {
                                        val all = (1..currentSeason.episodeCount).toSet()
                                        onBatchSetEpisodes(currentSeason.seasonNumber, all, !allWatched)
                                    }
                                )
                                SmallActionChip(
                                    label = "改集数 (${currentSeason.episodeCount}集)",
                                    icon = Icons.Rounded.Tune,
                                    accent = TextPrimary,
                                    onClick = { showEditSeasonDialog = true }
                                )
                            }
                        }
                    }
                }
            }

            // Overall Review Card (总评区)
            item {
                Spacer(Modifier.height(18.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(CardDark)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(22.dp))
                        .clickable { showReviewDialog = true }
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "总评与打分",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "点击编辑",
                            style = MaterialTheme.typography.labelMedium,
                            color = AuraLime
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = item.overallReview.ifBlank { "写下你对这部作品的整体印象、评分或推荐理由..." },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (item.overallReview.isBlank()) TextMuted else TextPrimary
                    )
                }
            }

            // Diary Notes Header
            item {
                Spacer(Modifier.height(22.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "观影碎碎念",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "${detail.notes.size} 条记录 · 支持贴剧照生成胶片条",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(AuraLime)
                            .clickable { showAddNoteDialog = true }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = null,
                            tint = VoidBlack,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "记一条",
                            style = MaterialTheme.typography.labelLarge,
                            color = VoidBlack
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            if (detail.notes.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(SurfaceDark)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                            .clickable { showAddNoteDialog = true }
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "看到哪一集有想吐槽的？点这里随时记一条 + 贴剧照",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                }
            } else {
                items(detail.notes, key = { it.id }) { note ->
                    DiaryNoteCard(
                        note = note,
                        imagePaths = storageHelper.parseImagePaths(note.imagePaths),
                        onImageClick = { fullScreenImagePath = it },
                        onDelete = { onDeleteNote(note.id) },
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }

    // Add Season Dialog
    if (showAddSeasonDialog) {
        var epCountText by remember {
            mutableStateOf((currentSeason?.episodeCount ?: 24).toString())
        }
        AlertDialog(
            onDismissRequest = { showAddSeasonDialog = false },
            containerColor = CardDark,
            title = { Text("添加第 ${seasons.size + 1} 季", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = epCountText,
                    onValueChange = { epCountText = it.filter { c -> c.isDigit() } },
                    label = { Text("本季集数") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val count = epCountText.toIntOrNull()?.coerceIn(1, 500) ?: 12
                        onAddSeason(count)
                        showAddSeasonDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuraLime, contentColor = VoidBlack)
                ) { Text("添加") }
            },
            dismissButton = {
                TextButton(onClick = { showAddSeasonDialog = false }) { Text("取消", color = TextSecondary) }
            }
        )
    }

    // Edit Season Episode Count / Delete Season Dialog
    if (showEditSeasonDialog && currentSeason != null) {
        var epCountText by remember(currentSeason.id) {
            mutableStateOf(currentSeason.episodeCount.toString())
        }
        AlertDialog(
            onDismissRequest = { showEditSeasonDialog = false },
            containerColor = CardDark,
            title = { Text("编辑第 ${currentSeason.seasonNumber} 季", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = epCountText,
                        onValueChange = { epCountText = it.filter { c -> c.isDigit() } },
                        label = { Text("集数 (1~500)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    if (seasons.size > 1) {
                        TextButton(
                            onClick = {
                                onDeleteSeason(currentSeason)
                                showEditSeasonDialog = false
                            }
                        ) {
                            Text("删除这一季", color = AuraCoral)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val count = epCountText.toIntOrNull()?.coerceIn(1, 500) ?: currentSeason.episodeCount
                        onUpdateSeasonCount(currentSeason, count)
                        showEditSeasonDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuraLime, contentColor = VoidBlack)
                ) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { showEditSeasonDialog = false }) { Text("取消", color = TextSecondary) }
            }
        )
    }

    // Edit Overall Review & Rating Dialog
    if (showReviewDialog) {
        var reviewText by remember(item.id) { mutableStateOf(item.overallReview) }
        var ratingVal by remember(item.id) { mutableFloatStateOf(item.rating) }
        var moodVal by remember(item.id) { mutableStateOf(item.moodTag) }
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            containerColor = CardDark,
            title = { Text("总评与打分", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("评分：", color = TextSecondary)
                        Text(
                            text = if (ratingVal > 0f) "%.1f / 10".format(ratingVal) else "未评分",
                            fontFamily = MonoFont,
                            fontWeight = FontWeight.Bold,
                            color = AuraGold
                        )
                    }
                    Slider(
                        value = ratingVal,
                        onValueChange = { ratingVal = (it * 2).toInt() / 2f },
                        valueRange = 0f..10f,
                        steps = 19,
                        colors = SliderDefaults.colors(thumbColor = AuraLime, activeTrackColor = AuraLime)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PresetMoods) { mood ->
                            val selected = moodVal == mood
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (selected) AuraPink else CardElevated)
                                    .clickable { moodVal = if (selected) "" else mood }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = mood,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) VoidBlack else TextPrimary
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = reviewText,
                        onValueChange = { reviewText = it },
                        label = { Text("写下总评") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateMedia(
                            item.copy(
                                overallReview = reviewText.trim(),
                                rating = ratingVal,
                                moodTag = moodVal
                            )
                        )
                        showReviewDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuraLime, contentColor = VoidBlack)
                ) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) { Text("取消", color = TextSecondary) }
            }
        )
    }

    // Add Diary Note Dialog (with multi-photo still picker!)
    if (showAddNoteDialog) {
        AddNoteDialog(
            isTvShow = item.mediaType == MediaType.TV_SHOW,
            defaultSeason = selectedSeasonNumber,
            defaultEpisode = watchedInCurrentSeason.maxOrNull(),
            storageHelper = storageHelper,
            onDismiss = { showAddNoteDialog = false },
            onSave = { content, seasonNum, epNum, images ->
                onAddNote(content, seasonNum, epNum, images)
                showAddNoteDialog = false
            }
        )
    }

    // Delete Media Confirmation
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = CardDark,
            title = { Text("删除《${item.title}》？", color = TextPrimary) },
            text = { Text("将同时删除该作品的追剧进度和所有碎碎念，无法撤销。", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteMedia(item.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuraCoral, contentColor = VoidBlack)
                ) { Text("确认删除") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("取消", color = TextSecondary) }
            }
        )
    }

    // Full-screen still viewer
    fullScreenImagePath?.let { path ->
        Dialog(
            onDismissRequest = { fullScreenImagePath = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.95f))
                    .clickable { fullScreenImagePath = null },
                contentAlignment = Alignment.Center
            ) {
                val model: Any = File(path).takeIf { it.exists() } ?: path
                AsyncImage(
                    model = model,
                    contentDescription = "剧照大图",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun SmallActionChip(
    label: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(CircleShape)
            .background(CardElevated)
            .border(1.dp, BorderSubtle, CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = accent)
    }
}

@Composable
private fun DiaryNoteCard(
    note: DiaryNoteEntity,
    imagePaths: List<String>,
    onImageClick: (String) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardDark)
            .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = note.noteDate,
                fontFamily = MonoFont,
                fontSize = 11.sp,
                color = TextMuted
            )
            if (note.seasonNumber != null) {
                Spacer(Modifier.width(8.dp))
                val epLabel = if (note.episodeNumber != null) {
                    "S%02dE%02d".format(note.seasonNumber, note.episodeNumber)
                } else {
                    "S%02d".format(note.seasonNumber)
                }
                MonoMetricPill(text = epLabel, accent = AuraCoral)
            }
            Spacer(Modifier.weight(1f))
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "删除碎碎念",
                tint = TextMuted,
                modifier = Modifier
                    .size(16.dp)
                    .clickable { onDelete() }
            )
        }
        if (note.content.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary
            )
        }
        if (imagePaths.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            FilmStripGallery(
                imagePaths = imagePaths,
                onImageClick = onImageClick
            )
        }
    }
}

@Composable
private fun AddNoteDialog(
    isTvShow: Boolean,
    defaultSeason: Int,
    defaultEpisode: Int?,
    storageHelper: MediaStorageHelper,
    onDismiss: () -> Unit,
    onSave: (content: String, seasonNumber: Int?, episodeNumber: Int?, imagePaths: List<String>) -> Unit
) {
    val scope = rememberCoroutineScope()
    var content by remember { mutableStateOf("") }
    var linkEpisode by remember { mutableStateOf(isTvShow && defaultEpisode != null) }
    var seasonText by remember { mutableStateOf(defaultSeason.toString()) }
    var episodeText by remember { mutableStateOf((defaultEpisode ?: 1).toString()) }
    val pickedImages = remember { mutableStateListOf<String>() }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 6)
    ) { uris: List<Uri> ->
        scope.launch {
            uris.forEach { uri ->
                storageHelper.copyStillFromUri(uri)?.let { savedPath ->
                    pickedImages.add(savedPath)
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = { Text("记一条观影碎碎念", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (isTvShow) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (linkEpisode) AuraCoral else CardElevated)
                                .clickable { linkEpisode = !linkEpisode }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (linkEpisode) "关联集数 ✓" else "+ 关联到具体集数",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (linkEpisode) VoidBlack else TextSecondary
                            )
                        }
                        if (linkEpisode) {
                            OutlinedTextField(
                                value = seasonText,
                                onValueChange = { seasonText = it.filter(Char::isDigit) },
                                label = { Text("季") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(64.dp)
                            )
                            OutlinedTextField(
                                value = episodeText,
                                onValueChange = { episodeText = it.filter(Char::isDigit) },
                                label = { Text("集") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(72.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = { Text("这集太上头了！写下此刻的想法...", color = TextMuted) },
                    minLines = 3,
                    maxLines = 6,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AuraLime,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardElevated)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        Icons.Rounded.AddPhotoAlternate,
                        contentDescription = null,
                        tint = AuraLime,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (pickedImages.isEmpty()) "贴剧照截图（自动排成胶片条）" else "已选 ${pickedImages.size} 张剧照（点此继续添加）",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                }

                if (pickedImages.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(pickedImages) { path ->
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { pickedImages.remove(path) }
                            ) {
                                AsyncImage(
                                    model = File(path),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = content.isNotBlank() || pickedImages.isNotEmpty(),
                onClick = {
                    onSave(
                        content,
                        if (isTvShow && linkEpisode) seasonText.toIntOrNull() else null,
                        if (isTvShow && linkEpisode) episodeText.toIntOrNull() else null,
                        pickedImages.toList()
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = AuraLime, contentColor = VoidBlack)
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("发布")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = TextSecondary) }
        }
    )
}
