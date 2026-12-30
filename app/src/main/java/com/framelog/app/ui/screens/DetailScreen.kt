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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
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
import com.framelog.app.ui.components.EpisodeDragGrid
import com.framelog.app.ui.components.FilmStripGallery
import com.framelog.app.ui.components.MonoMetricPill
import com.framelog.app.ui.components.NanoStarBadgeImage
import com.framelog.app.ui.components.NanoStarStyle
import com.framelog.app.ui.components.P3RetroBevelButton
import com.framelog.app.ui.theme.AuraCoral
import com.framelog.app.ui.theme.AuraCyan
import com.framelog.app.ui.theme.AuraGold
import com.framelog.app.ui.theme.AuraLime
import com.framelog.app.ui.theme.AuraPink
import com.framelog.app.ui.theme.BentoMint
import com.framelog.app.ui.theme.BorderSubtle
import com.framelog.app.ui.theme.CardDark
import com.framelog.app.ui.theme.CardElevated
import com.framelog.app.ui.theme.InkDark
import com.framelog.app.ui.theme.MonoFont
import com.framelog.app.ui.theme.TextMuted
import com.framelog.app.ui.theme.TextPrimary
import com.framelog.app.ui.theme.TextSecondary
import com.framelog.app.ui.theme.VoidBlack
import kotlinx.coroutines.launch
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private enum class EpisodeDateLogMode {
    TODAY,
    UNDATED,
    CUSTOM_DATE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    detail: MediaDetailData?,
    storageHelper: MediaStorageHelper,
    onBack: () -> Unit,
    onEditMedia: (Long) -> Unit,
    onDeleteMedia: (Long) -> Unit,
    onUpdateMedia: (item: MediaItemEntity, preserveExactCompletedDate: Boolean) -> Unit,
    onBatchSetEpisodes: (seasonNumber: Int, episodes: Set<Int>, watched: Boolean, watchedDate: LocalDate?) -> Unit,
    onConvertSeasonWatchedDate: (seasonNumber: Int, newDate: LocalDate?) -> Unit,
    onAddSeason: (episodeCount: Int) -> Unit,
    onUpdateSeasonCount: (SeasonEntity, Int) -> Unit,
    onDeleteSeason: (SeasonEntity) -> Unit,
    onAddNote: (content: String, seasonNumber: Int?, episodeNumber: Int?, imagePaths: List<String>) -> Unit,
    onUpdateNote: (note: DiaryNoteEntity, content: String, seasonNumber: Int?, episodeNumber: Int?, imagePaths: List<String>) -> Unit,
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

    var directDragMode by remember { mutableStateOf(false) }
    var dateLogMode by remember { mutableStateOf(EpisodeDateLogMode.TODAY) }
    var customLogDate by remember { mutableStateOf(LocalDate.now().minusDays(1)) }
    var showEpisodeDatePicker by remember { mutableStateOf(false) }
    var showMovieDatePicker by remember { mutableStateOf(false) }

    var showAddSeasonDialog by remember { mutableStateOf(false) }
    var showEditSeasonDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<DiaryNoteEntity?>(null) }
    var notePendingDelete by remember { mutableStateOf<DiaryNoteEntity?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showStatusMenu by remember { mutableStateOf(false) }
    var fullScreenImagePath by remember { mutableStateOf<String?>(null) }

    val activeTargetDate: LocalDate? = when (dateLogMode) {
        EpisodeDateLogMode.TODAY -> LocalDate.now()
        EpisodeDateLogMode.UNDATED -> null
        EpisodeDateLogMode.CUSTOM_DATE -> customLogDate
    }

    val seasonEntries = remember(detail.watchedMap, selectedSeasonNumber) {
        detail.watchedMap.entries
            .filter { it.key.first == selectedSeasonNumber }
            .associate { it.key.second to it.value }
    }
    val watchedInCurrentSeason = remember(seasonEntries) { seasonEntries.keys }
    val undatedInCurrentSeason = remember(seasonEntries) {
        seasonEntries.filter { it.value.watchedDate == null }.keys
    }
    val datedInCurrentSeasonCount = watchedInCurrentSeason.size - undatedInCurrentSeason.size

    // In UNDATED or CUSTOM_DATE mode, episodes matching the target date are considered "already in target state",
    // so tapping/dragging episodes watched on a DIFFERENT date converts them to the target date first!
    val highlightedTargetEpisodes = remember(seasonEntries, dateLogMode, customLogDate) {
        when (dateLogMode) {
            EpisodeDateLogMode.TODAY -> emptySet()
            EpisodeDateLogMode.UNDATED -> undatedInCurrentSeason
            EpisodeDateLogMode.CUSTOM_DATE -> {
                val targetStr = customLogDate.toString()
                seasonEntries.filter { it.value.watchedDate == targetStr }.keys
            }
        }
    }

    val heroModel: Any? = remember(item.posterPath) {
        when {
            item.posterPath.isBlank() -> null
            item.posterPath.startsWith("http://") || item.posterPath.startsWith("https://") -> item.posterPath
            else -> File(item.posterPath).takeIf { it.exists() } ?: item.posterPath
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 52.dp),
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        // 1. Full-Bleed Cinema Hero
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp)
                    .drawWithContent {
                        drawContent()
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    AuraCoral.copy(alpha = 0.55f),
                                    AuraPink.copy(alpha = 0.38f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.85f, size.height * 0.9f),
                                radius = size.width * 0.65f
                            ),
                            radius = size.width * 0.65f,
                            center = Offset(size.width * 0.85f, size.height * 0.9f)
                        )
                        drawRect(
                            brush = Brush.verticalGradient(
                                0.0f to VoidBlack.copy(alpha = 0.38f),
                                0.45f to Color.Transparent,
                                0.82f to VoidBlack.copy(alpha = 0.72f),
                                1.0f to VoidBlack
                            )
                        )
                    }
            ) {
                if (heroModel != null) {
                    AsyncImage(
                        model = heroModel,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF28203E), Color(0xFF4F2248), Color(0xFF1A1524))
                                )
                            )
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FrostedCircleIconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.weight(1f))
                    FrostedCircleIconButton(onClick = { onEditMedia(item.id) }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "编辑", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    FrostedCircleIconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "删除", tint = AuraCoral, modifier = Modifier.size(18.dp))
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = if (item.mediaType == MediaType.TV_SHOW && currentSeason != null) {
                            "${item.title} S%02d".format(currentSeason.seasonNumber)
                        } else {
                            item.title
                        },
                        fontWeight = FontWeight.Black,
                        fontSize = 25.sp,
                        lineHeight = 30.sp,
                        color = Color.White
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.52f))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                                .clickable { showStatusMenu = !showStatusMenu }
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = item.watchStatus.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }

                        if (item.rating > 0f) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.52f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = AuraGold, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "%.1f".format(item.rating),
                                    fontFamily = MonoFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = AuraGold
                                )
                            }
                        }

                        item.releaseYear?.let { yr ->
                            Text(
                                text = yr.toString(),
                                fontFamily = MonoFont,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }

                    if (showStatusMenu) {
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            WatchStatus.entries.forEach { st ->
                                val sel = item.watchStatus == st
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (sel) Color.White else CardDark)
                                        .clickable {
                                            onUpdateMedia(item.copy(watchStatus = st), false)
                                            showStatusMenu = false
                                        }
                                        .padding(horizontal = 11.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = st.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (sel) InkDark else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Optional Movie Watch Date selector when Movie is marked COMPLETED
        if (item.mediaType == MediaType.MOVIE && item.watchStatus == WatchStatus.COMPLETED) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(CardDark)
                        .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (item.completedDate != null) "观影日期：${item.completedDate}" else "观影日期：以前看过 (不记日期)",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CardElevated)
                            .clickable { showMovieDatePicker = true }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("选日期", style = MaterialTheme.typography.labelSmall, color = AuraLime)
                    }
                    if (item.completedDate != null) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(CardElevated)
                                .clickable {
                                    onUpdateMedia(item.copy(completedDate = null), true)
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("不记日期", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }

        // 2. TV Show Season Track + Date Log Mode Selector + Drag-to-Select Matrix
        if (item.mediaType == MediaType.TV_SHOW) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(CardDark)
                        .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(28.dp))
                        .padding(16.dp)
                ) {
                    // Season selector track
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(Color(0xFF1F1F27))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(seasons, key = { it.id }) { season ->
                            val isSelected = season.seasonNumber == selectedSeasonNumber
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color.White else Color.Transparent)
                                    .clickable { selectedSeasonNumber = season.seasonNumber }
                                    .padding(horizontal = 18.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "S${season.seasonNumber}",
                                    fontFamily = MonoFont,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    color = if (isSelected) InkDark else TextSecondary
                                )
                            }
                        }
                        item {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { showAddSeasonDialog = true }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "+季",
                                    fontFamily = MonoFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = AuraCoral
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // NEW: 3-way Watch Date Mode Selector (今日打卡 / 以前看过·不记日期 / 补卡选日期)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DateModeChip(
                            label = "今日打卡",
                            icon = Icons.Rounded.Today,
                            selected = dateLogMode == EpisodeDateLogMode.TODAY,
                            activeColor = BentoMint,
                            onClick = { dateLogMode = EpisodeDateLogMode.TODAY },
                            modifier = Modifier.weight(1f)
                        )
                        DateModeChip(
                            label = "以前看过",
                            icon = Icons.Rounded.History,
                            selected = dateLogMode == EpisodeDateLogMode.UNDATED,
                            activeColor = AuraLime,
                            onClick = { dateLogMode = EpisodeDateLogMode.UNDATED },
                            modifier = Modifier.weight(1f)
                        )
                        DateModeChip(
                            label = if (dateLogMode == EpisodeDateLogMode.CUSTOM_DATE) {
                                customLogDate.toString().substring(5) // MM-DD
                            } else {
                                "指定日期"
                            },
                            icon = Icons.Rounded.CalendarMonth,
                            selected = dateLogMode == EpisodeDateLogMode.CUSTOM_DATE,
                            activeColor = AuraCoral,
                            onClick = {
                                dateLogMode = EpisodeDateLogMode.CUSTOM_DATE
                                showEpisodeDatePicker = true
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    // Contextual explanation + 1-tap retroactive batch fix if episodes already marked!
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = when (dateLogMode) {
                                EpisodeDateLogMode.TODAY -> "当前点选将计入今日观影月历"
                                EpisodeDateLogMode.UNDATED -> "只算已看进度，不计入任何日期（深灰绿框圆圈）"
                                EpisodeDateLogMode.CUSTOM_DATE -> "当前点选将补记到 $customLogDate（点上方可换日期）"
                            },
                            fontSize = 11.sp,
                            color = TextMuted,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (dateLogMode == EpisodeDateLogMode.UNDATED && datedInCurrentSeasonCount > 0 && currentSeason != null) {
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(AuraLime.copy(alpha = 0.14f))
                                .border(1.dp, AuraLime.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .clickable {
                                    onConvertSeasonWatchedDate(currentSeason.seasonNumber, null)
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "一键把本季已标日期的 $datedInCurrentSeasonCount 集全部改为「以前看过(不记日期)」",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AuraLime
                            )
                        }
                    } else if (dateLogMode == EpisodeDateLogMode.CUSTOM_DATE &&
                        watchedInCurrentSeason.isNotEmpty() &&
                        highlightedTargetEpisodes.size < watchedInCurrentSeason.size &&
                        currentSeason != null
                    ) {
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(AuraCoral.copy(alpha = 0.14f))
                                .border(1.dp, AuraCoral.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .clickable {
                                    onConvertSeasonWatchedDate(currentSeason.seasonNumber, customLogDate)
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "一键把本季已看 ${watchedInCurrentSeason.size} 集全部改到 $customLogDate",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AuraCoral
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    if (currentSeason != null) {
                        EpisodeDragGrid(
                            episodeCount = currentSeason.episodeCount,
                            watchedEpisodes = watchedInCurrentSeason,
                            undatedWatchedEpisodes = undatedInCurrentSeason,
                            highlightedDateEpisodes = highlightedTargetEpisodes,
                            dateAssignMode = dateLogMode != EpisodeDateLogMode.TODAY,
                            directDragMode = directDragMode,
                            onBatchSetWatched = { eps, watched ->
                                onBatchSetEpisodes(
                                    currentSeason.seasonNumber,
                                    eps,
                                    watched,
                                    activeTargetDate
                                )
                            }
                        )

                        Spacer(Modifier.height(14.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${watchedInCurrentSeason.size}/${currentSeason.episodeCount} 集",
                                fontFamily = MonoFont,
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                            Spacer(Modifier.weight(1f))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (directDragMode) AuraCoral else CardElevated)
                                    .clickable { directDragMode = !directDragMode }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Swipe,
                                    contentDescription = null,
                                    tint = if (directDragMode) InkDark else AuraCoral,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (directDragMode) "免长按连选" else "滑动连选",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (directDragMode) InkDark else TextPrimary
                                )
                            }

                            val allWatched = watchedInCurrentSeason.size >= currentSeason.episodeCount
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(CardElevated)
                                    .clickable {
                                        val all = (1..currentSeason.episodeCount).toSet()
                                        onBatchSetEpisodes(
                                            currentSeason.seasonNumber,
                                            all,
                                            !allWatched,
                                            activeTargetDate
                                        )
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = if (allWatched) "清空" else "全选",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AuraLime
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(CardElevated)
                                    .clickable { showEditSeasonDialog = true }
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Icon(Icons.Rounded.Tune, contentDescription = "改集数", tint = TextSecondary, modifier = Modifier.size(13.dp))
                            }
                        }
                    }
                }
            }
        }

        // 3. 3D Glowing Nano Banana Star Mood Cards Row
        item {
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NanoStarStyle.entries.forEach { star ->
                    val selected = item.moodTag == star.moodLabel
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(CardDark)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) star.accent else Color.White.copy(alpha = 0.07f),
                                shape = RoundedCornerShape(22.dp)
                            )
                            .clickable {
                                val nextMood = if (selected) "" else star.moodLabel
                                onUpdateMedia(item.copy(moodTag = nextMood), false)
                            }
                            .padding(vertical = 10.dp, horizontal = 4.dp)
                    ) {
                        NanoStarBadgeImage(
                            style = star,
                            cornerRadius = 14.dp,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = star.moodLabel,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) star.accent else TextSecondary
                        )
                    }
                }
            }
        }

        // 4. Overall Review Card
        item {
            Spacer(Modifier.height(14.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(CardDark)
                    .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(22.dp))
                    .clickable { showReviewDialog = true }
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("总评与打分", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.weight(1f))
                    Text("编辑 ✎", style = MaterialTheme.typography.labelMedium, color = AuraLime)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = item.overallReview.ifBlank { "点此写下你对整部作品的总评与打分..." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (item.overallReview.isBlank()) TextMuted else TextPrimary
                )
            }
        }

        // 5. Diary Notes & p3 Retro Bevelled "写一条想法" Button
        item {
            Spacer(Modifier.height(18.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                P3RetroBevelButton(
                    text = "写一条想法",
                    onClick = { showAddNoteDialog = true }
                )
            }
        }

        items(detail.notes, key = { it.id }) { note ->
            DiaryNoteCard(
                note = note,
                imagePaths = storageHelper.parseImagePaths(note.imagePaths),
                onImageClick = { fullScreenImagePath = it },
                onEdit = { editingNote = note },
                onRequestDelete = { notePendingDelete = note },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }
    }

    // Episode Custom Backdate Picker
    if (showEpisodeDatePicker) {
        val initialMillis = remember(customLogDate) {
            customLogDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showEpisodeDatePicker = false },
            confirmButton = {
                Button(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            customLogDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            dateLogMode = EpisodeDateLogMode.CUSTOM_DATE
                        }
                        showEpisodeDatePicker = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = InkDark)
                ) { Text("确定日期") }
            },
            dismissButton = {
                TextButton(onClick = { showEpisodeDatePicker = false }) { Text("取消", color = TextSecondary) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    // Movie Completed Date Picker
    if (showMovieDatePicker) {
        val curDate = item.completedDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: LocalDate.now()
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = curDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showMovieDatePicker = false },
            confirmButton = {
                Button(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            onUpdateMedia(item.copy(completedDate = picked.toString()), true)
                        }
                        showMovieDatePicker = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = InkDark)
                ) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showMovieDatePicker = false }) { Text("取消", color = TextSecondary) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showAddSeasonDialog) {
        var epCountText by remember { mutableStateOf((currentSeason?.episodeCount ?: 24).toString()) }
        AlertDialog(
            onDismissRequest = { showAddSeasonDialog = false },
            containerColor = CardDark,
            title = { Text("添加第 ${seasons.size + 1} 季", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = epCountText,
                    onValueChange = { epCountText = it.filter(Char::isDigit) },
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
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = InkDark)
                ) { Text("添加") }
            },
            dismissButton = {
                TextButton(onClick = { showAddSeasonDialog = false }) { Text("取消", color = TextSecondary) }
            }
        )
    }

    if (showEditSeasonDialog && currentSeason != null) {
        var epCountText by remember(currentSeason.id) { mutableStateOf(currentSeason.episodeCount.toString()) }
        AlertDialog(
            onDismissRequest = { showEditSeasonDialog = false },
            containerColor = CardDark,
            title = { Text("编辑第 ${currentSeason.seasonNumber} 季", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = epCountText,
                        onValueChange = { epCountText = it.filter(Char::isDigit) },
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
                        ) { Text("删除这一季", color = AuraCoral) }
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
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = InkDark)
                ) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { showEditSeasonDialog = false }) { Text("取消", color = TextSecondary) }
            }
        )
    }

    if (showReviewDialog) {
        var reviewText by remember(item.id) { mutableStateOf(item.overallReview) }
        var ratingVal by remember(item.id) { mutableFloatStateOf(item.rating) }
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
                        colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = AuraLime)
                    )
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
                        onUpdateMedia(item.copy(overallReview = reviewText.trim(), rating = ratingVal), false)
                        showReviewDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = InkDark)
                ) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) { Text("取消", color = TextSecondary) }
            }
        )
    }

    // Add New Diary Note
    if (showAddNoteDialog) {
        AddNoteDialog(
            isTvShow = item.mediaType == MediaType.TV_SHOW,
            defaultSeason = selectedSeasonNumber,
            defaultEpisode = watchedInCurrentSeason.maxOrNull(),
            initialNote = null,
            storageHelper = storageHelper,
            onDismiss = { showAddNoteDialog = false },
            onSave = { content, seasonNum, epNum, images ->
                onAddNote(content, seasonNum, epNum, images)
                showAddNoteDialog = false
            }
        )
    }

    // Edit Existing Diary Note
    editingNote?.let { targetNote ->
        AddNoteDialog(
            isTvShow = item.mediaType == MediaType.TV_SHOW,
            defaultSeason = targetNote.seasonNumber ?: selectedSeasonNumber,
            defaultEpisode = targetNote.episodeNumber,
            initialNote = targetNote,
            storageHelper = storageHelper,
            onDismiss = { editingNote = null },
            onSave = { content, seasonNum, epNum, images ->
                onUpdateNote(targetNote, content, seasonNum, epNum, images)
                editingNote = null
            }
        )
    }

    // Mandatory Confirmation Dialog before Deleting a Diary Note!
    notePendingDelete?.let { noteToDelete ->
        AlertDialog(
            onDismissRequest = { notePendingDelete = null },
            containerColor = CardDark,
            title = { Text("确认删除这条想法？", color = TextPrimary) },
            text = {
                Text(
                    text = "删除后这条碎碎念与附带的剧照记录将无法恢复。",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteNote(noteToDelete.id)
                        notePendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuraCoral, contentColor = InkDark)
                ) { Text("确认删除", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { notePendingDelete = null }) { Text("保留", color = TextPrimary) }
            }
        )
    }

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
                    colors = ButtonDefaults.buttonColors(containerColor = AuraCoral, contentColor = InkDark)
                ) { Text("确认删除") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("取消", color = TextSecondary) }
            }
        )
    }

    fullScreenImagePath?.let { path ->
        Dialog(
            onDismissRequest = { fullScreenImagePath = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.96f))
                    .clickable { fullScreenImagePath = null },
                contentAlignment = Alignment.Center
            ) {
                val model: Any = File(path).takeIf { it.exists() } ?: path
                AsyncImage(
                    model = model,
                    contentDescription = "剧照大图",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun DateModeChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) activeColor else CardElevated)
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 7.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) InkDark else TextSecondary,
            modifier = Modifier.size(13.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Black else FontWeight.Medium,
            color = if (selected) InkDark else TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun FrostedCircleIconButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.48f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
            .clickable { onClick() }
    ) {
        content()
    }
}

@Composable
private fun DiaryNoteCard(
    note: DiaryNoteEntity,
    imagePaths: List<String>,
    onImageClick: (String) -> Unit,
    onEdit: () -> Unit,
    onRequestDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardDark)
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(20.dp))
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

            // Safe More (...) menu instead of instant-delete X!
            Box {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable { menuExpanded = true }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = "更多操作",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(CardElevated)
                ) {
                    DropdownMenuItem(
                        text = { Text("编辑想法", color = TextPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = AuraCyan, modifier = Modifier.size(16.dp))
                        },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("删除想法", color = AuraCoral) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Delete, contentDescription = null, tint = AuraCoral, modifier = Modifier.size(16.dp))
                        },
                        onClick = {
                            menuExpanded = false
                            onRequestDelete()
                        }
                    )
                }
            }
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
fun AddNoteDialog(
    isTvShow: Boolean,
    defaultSeason: Int,
    defaultEpisode: Int?,
    initialNote: DiaryNoteEntity? = null,
    storageHelper: MediaStorageHelper,
    onDismiss: () -> Unit,
    onSave: (content: String, seasonNumber: Int?, episodeNumber: Int?, imagePaths: List<String>) -> Unit
) {
    val scope = rememberCoroutineScope()
    val isEdit = initialNote != null
    var content by remember(initialNote?.id) { mutableStateOf(initialNote?.content ?: "") }
    var linkEpisode by remember(initialNote?.id) {
        mutableStateOf(
            if (isEdit) initialNote?.seasonNumber != null
            else (isTvShow && defaultEpisode != null)
        )
    }
    var seasonText by remember(initialNote?.id) {
        mutableStateOf((initialNote?.seasonNumber ?: defaultSeason).toString())
    }
    var episodeText by remember(initialNote?.id) {
        mutableStateOf((initialNote?.episodeNumber ?: defaultEpisode ?: 1).toString())
    }
    val pickedImages = remember(initialNote?.id) {
        mutableStateListOf<String>().apply {
            if (initialNote != null) {
                addAll(storageHelper.parseImagePaths(initialNote.imagePaths))
            }
        }
    }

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
        title = { Text(if (isEdit) "编辑观影碎碎念" else "冲印一条观影碎碎念", color = TextPrimary) },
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
                                text = if (linkEpisode) "关联集数 ✓" else "+ 关联集数",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (linkEpisode) InkDark else TextSecondary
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
                    placeholder = { Text("这一集的配乐像深夜霓虹一样迷人...", color = TextMuted) },
                    minLines = 3,
                    maxLines = 6,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.White,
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
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = AuraLime, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (pickedImages.isEmpty()) "贴剧照截图（自动冲印进 35mm 胶片卷）" else "已选 ${pickedImages.size} 张剧照（轻点缩略图可移除）",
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
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = InkDark)
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (isEdit) "保存修改" else "发布")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = TextSecondary) }
        }
    )
}
