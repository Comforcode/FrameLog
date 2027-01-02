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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.ui.platform.LocalDensity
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
import com.framelog.app.ui.components.NanoStarMoodGrid
import com.framelog.app.ui.components.NanoStarStyle
import com.framelog.app.ui.components.P3RetroBevelButton
import com.framelog.app.ui.components.RevolverDrumEpisodePicker
import com.framelog.app.ui.share.SingleWorkShareDialog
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
    onUpdateSeasonMood: (SeasonEntity, String) -> Unit,
    onSetEpisodeMood: (seasonNumber: Int, episodeNumber: Int, moodTag: String) -> Unit,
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
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val detailListState = rememberLazyListState()
    val seasonRowState = rememberLazyListState()

    val isUnfinishedTv = item.mediaType == MediaType.TV_SHOW && item.watchStatus != WatchStatus.COMPLETED
    val latestWatchedPair = detail.latestWatchedPair
    val initialResumePair = remember(item.id) {
        if (isUnfinishedTv) detail.latestWatchedPair else null
    }

    var selectedSeasonNumber by remember(item.id) {
        val resumeSeason = initialResumePair?.first?.takeIf { sNum ->
            seasons.any { it.seasonNumber == sNum }
        }
        mutableIntStateOf(resumeSeason ?: seasons.firstOrNull()?.seasonNumber ?: 1)
    }
    LaunchedEffect(seasons) {
        if (seasons.isNotEmpty() && seasons.none { it.seasonNumber == selectedSeasonNumber }) {
            selectedSeasonNumber = seasons.first().seasonNumber
        }
    }

    // Automatically jump to the latest watched season & scroll right to the latest watched episode row on open!
    LaunchedEffect(item.id) {
        val resume = initialResumePair ?: return@LaunchedEffect
        val sIdx = seasons.indexOfFirst { it.seasonNumber == resume.first }
        if (sIdx > 0) {
            seasonRowState.scrollToItem((sIdx - 1).coerceAtLeast(0))
        }
        val rowIdx = (resume.second - 1) / 6
        if (rowIdx >= 1) {
            val offsetPx = with(density) {
                if (rowIdx == 1) 104.dp.roundToPx()
                else (142.dp + ((rowIdx - 1) * 58).dp).roundToPx()
            }
            detailListState.scrollToItem(index = 1, scrollOffset = offsetPx)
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
    var seasonPendingMood by remember { mutableStateOf<SeasonEntity?>(null) }
    var showReviewDialog by remember { mutableStateOf(false) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var doubleTapEpisodeTarget by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var editingNote by remember { mutableStateOf<DiaryNoteEntity?>(null) }
    var notePendingDelete by remember { mutableStateOf<DiaryNoteEntity?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showShareCardDialog by remember { mutableStateOf(false) }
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
    val moodsInCurrentSeason = remember(detail.episodeMoodMap, selectedSeasonNumber) {
        detail.episodeMoodMap.entries
            .filter { it.key.first == selectedSeasonNumber }
            .associate { it.key.second to it.value }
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
        state = detailListState,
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
                    FrostedCircleIconButton(onClick = { showShareCardDialog = true }) {
                        Icon(Icons.Rounded.Share, contentDescription = "生成胶片评鉴卡", tint = AuraLime, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(8.dp))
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
                        state = seasonRowState,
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
                            val seasonStar = NanoStarStyle.fromMood(season.moodTag)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color.White else Color.Transparent)
                                    .clickable {
                                        if (isSelected) {
                                            seasonPendingMood = season
                                        } else {
                                            selectedSeasonNumber = season.seasonNumber
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "S${season.seasonNumber}",
                                    fontFamily = MonoFont,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    color = if (isSelected) InkDark else TextSecondary
                                )
                                if (seasonStar != null) {
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "✦",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (isSelected) InkDark else seasonStar.accent
                                    )
                                }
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

                    if (latestWatchedPair != null) {
                        val latestS = latestWatchedPair.first
                        val latestE = latestWatchedPair.second
                        val latestSeasonObj = seasons.firstOrNull { it.seasonNumber == latestS }
                        val isLatestSeasonFull = latestSeasonObj != null &&
                            (1..latestSeasonObj.episodeCount).all { ep -> (latestS to ep) in detail.watchedMap }
                        val nextUnfinishedSeason = if (isLatestSeasonFull) {
                            seasons.firstOrNull { s ->
                                s.seasonNumber > latestS &&
                                    (1..s.episodeCount).any { ep -> (s.seasonNumber to ep) !in detail.watchedMap }
                            }
                        } else null

                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                                    .clickable {
                                        selectedSeasonNumber = latestS
                                        scope.launch {
                                            val sIdx = seasons.indexOfFirst { it.seasonNumber == latestS }
                                            if (sIdx >= 0) seasonRowState.animateScrollToItem((sIdx - 1).coerceAtLeast(0))
                                            val rowIdx = (latestE - 1) / 6
                                            val offsetPx = with(density) {
                                                if (rowIdx <= 0) 0
                                                else if (rowIdx == 1) 104.dp.roundToPx()
                                                else (142.dp + ((rowIdx - 1) * 58).dp).roundToPx()
                                            }
                                            detailListState.animateScrollToItem(
                                                index = if (rowIdx <= 0) 0 else 1,
                                                scrollOffset = offsetPx
                                            )
                                        }
                                    }
                                    .padding(horizontal = 11.dp, vertical = 5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(AuraLime)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "上次看到 S%02dE%02d（白圈标记）".format(latestS, latestE),
                                    fontFamily = MonoFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                            }

                            if (nextUnfinishedSeason != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(BentoMint)
                                        .clickable {
                                            selectedSeasonNumber = nextUnfinishedSeason.seasonNumber
                                            scope.launch {
                                                val sIdx = seasons.indexOfFirst { it.seasonNumber == nextUnfinishedSeason.seasonNumber }
                                                if (sIdx >= 0) seasonRowState.animateScrollToItem((sIdx - 1).coerceAtLeast(0))
                                            }
                                        }
                                        .padding(horizontal = 11.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "继续 S%02d →".format(nextUnfinishedSeason.seasonNumber),
                                        fontFamily = MonoFont,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = InkDark
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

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
                                EpisodeDateLogMode.TODAY -> "轻点计入今日 · 双击圆圈贴单集星标 · 再点当前季评本季"
                                EpisodeDateLogMode.UNDATED -> "不计入日期（深灰绿框）· 双击圆圈贴单集星标"
                                EpisodeDateLogMode.CUSTOM_DATE -> "补记到 $customLogDate · 双击圆圈贴单集星标"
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
                            latestWatchedEpisode = if (currentSeason.seasonNumber == latestWatchedPair?.first) {
                                latestWatchedPair.second
                            } else null,
                            episodeMoods = moodsInCurrentSeason,
                            dateAssignMode = dateLogMode != EpisodeDateLogMode.TODAY,
                            directDragMode = directDragMode,
                            onBatchSetWatched = { eps, watched ->
                                onBatchSetEpisodes(
                                    currentSeason.seasonNumber,
                                    eps,
                                    watched,
                                    activeTargetDate
                                )
                            },
                            onEpisodeDoubleTap = { tappedEp ->
                                doubleTapEpisodeTarget = currentSeason.seasonNumber to tappedEp
                                showAddNoteDialog = true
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

        // 3. 3D Glowing Nano Banana 8-Star Mood Grid (4 Positive + 4 Intense/Negative!)
        item {
            Spacer(Modifier.height(14.dp))
            NanoStarMoodGrid(
                selectedMood = item.moodTag,
                onSelectMood = { star ->
                    val nextMood = if (item.moodTag == star.moodLabel) "" else star.moodLabel
                    onUpdateMedia(item.copy(moodTag = nextMood), false)
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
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
            val epMood = if (note.seasonNumber != null && note.episodeNumber != null) {
                detail.episodeMoodMap[note.seasonNumber to note.episodeNumber]
            } else null
            DiaryNoteCard(
                note = note,
                episodeMoodTag = epMood,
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

    // Season-Level 3D Mood Star Picker (triggered by tapping the active Season capsule!)
    seasonPendingMood?.let { targetSeason ->
        val liveSeason = seasons.firstOrNull { it.id == targetSeason.id } ?: targetSeason
        AlertDialog(
            onDismissRequest = { seasonPendingMood = null },
            containerColor = CardDark,
            title = {
                Column {
                    Text("第 ${liveSeason.seasonNumber} 季 · 本季星标", color = TextPrimary)
                    Text(
                        text = if (liveSeason.moodTag.isNotBlank()) "当前：✦ ${liveSeason.moodTag}（再点一次可取消）" else "点亮一颗代表这一季观感的 3D 星体",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            },
            text = {
                NanoStarMoodGrid(
                    selectedMood = liveSeason.moodTag,
                    onSelectMood = { star ->
                        val next = if (liveSeason.moodTag == star.moodLabel) "" else star.moodLabel
                        onUpdateSeasonMood(liveSeason, next)
                        seasonPendingMood = null
                    }
                )
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { seasonPendingMood = null }) { Text("关闭", color = TextSecondary) }
            }
        )
    }

    // Add New Diary Note OR Single-Episode Star Tag (via "写一条想法" or Double-Tapping an episode circle!)
    if (showAddNoteDialog) {
        val latestWatched = detail.latestWatchedPair
        val targetPair = doubleTapEpisodeTarget ?: latestWatched
        AddNoteDialog(
            isTvShow = item.mediaType == MediaType.TV_SHOW,
            seasons = seasons,
            latestWatchedPair = latestWatched,
            episodeMoodMap = detail.episodeMoodMap,
            defaultSeason = targetPair?.first ?: selectedSeasonNumber,
            defaultEpisode = targetPair?.second ?: watchedInCurrentSeason.maxOrNull(),
            openedViaEpisodeDoubleTap = doubleTapEpisodeTarget != null,
            initialNote = null,
            storageHelper = storageHelper,
            onDismiss = {
                showAddNoteDialog = false
                doubleTapEpisodeTarget = null
            },
            onSaveEpisodeMoodOnly = { sNum, epNum, mood ->
                onSetEpisodeMood(sNum, epNum, mood)
                showAddNoteDialog = false
                doubleTapEpisodeTarget = null
            },
            onSave = { content, seasonNum, epNum, images, epMood ->
                if (seasonNum != null && epNum != null && epMood != null) {
                    onSetEpisodeMood(seasonNum, epNum, epMood)
                }
                onAddNote(content, seasonNum, epNum, images)
                showAddNoteDialog = false
                doubleTapEpisodeTarget = null
            }
        )
    }

    // Edit Existing Diary Note
    editingNote?.let { targetNote ->
        AddNoteDialog(
            isTvShow = item.mediaType == MediaType.TV_SHOW,
            seasons = seasons,
            latestWatchedPair = detail.latestWatchedPair,
            episodeMoodMap = detail.episodeMoodMap,
            defaultSeason = targetNote.seasonNumber ?: selectedSeasonNumber,
            defaultEpisode = targetNote.episodeNumber,
            initialNote = targetNote,
            storageHelper = storageHelper,
            onDismiss = { editingNote = null },
            onSaveEpisodeMoodOnly = { sNum, epNum, mood ->
                onSetEpisodeMood(sNum, epNum, mood)
                editingNote = null
            },
            onSave = { content, seasonNum, epNum, images, epMood ->
                if (seasonNum != null && epNum != null && epMood != null) {
                    onSetEpisodeMood(seasonNum, epNum, epMood)
                }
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

    if (showShareCardDialog) {
        SingleWorkShareDialog(
            detail = detail,
            storageHelper = storageHelper,
            onDismiss = { showShareCardDialog = false }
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
    episodeMoodTag: String? = null,
    imagePaths: List<String>,
    onImageClick: (String) -> Unit,
    onEdit: () -> Unit,
    onRequestDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val epStar = episodeMoodTag?.let { NanoStarStyle.fromMood(it) }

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
                if (epStar != null) {
                    Spacer(Modifier.width(6.dp))
                    NanoStarBadgeImage(
                        style = epStar,
                        cornerRadius = 6.dp,
                        modifier = Modifier.size(18.dp)
                    )
                }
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
    seasons: List<SeasonEntity> = emptyList(),
    latestWatchedPair: Pair<Int, Int>? = null,
    episodeMoodMap: Map<Pair<Int, Int>, String> = emptyMap(),
    defaultSeason: Int,
    defaultEpisode: Int?,
    openedViaEpisodeDoubleTap: Boolean = false,
    initialNote: DiaryNoteEntity? = null,
    storageHelper: MediaStorageHelper,
    onDismiss: () -> Unit,
    onSaveEpisodeMoodOnly: ((seasonNumber: Int, episodeNumber: Int, moodTag: String) -> Unit)? = null,
    onSave: (
        content: String,
        seasonNumber: Int?,
        episodeNumber: Int?,
        imagePaths: List<String>,
        episodeMoodTag: String?
    ) -> Unit
) {
    val scope = rememberCoroutineScope()
    val isEdit = initialNote != null
    var content by remember(initialNote?.id) { mutableStateOf(initialNote?.content ?: "") }
    var linkEpisode by remember(initialNote?.id) {
        mutableStateOf(
            if (isEdit) initialNote?.seasonNumber != null
            else isTvShow
        )
    }
    var selectedSeason by remember(initialNote?.id, defaultSeason) {
        mutableIntStateOf(initialNote?.seasonNumber ?: defaultSeason)
    }
    var selectedEpisode by remember(initialNote?.id, defaultEpisode) {
        mutableIntStateOf(initialNote?.episodeNumber ?: defaultEpisode ?: 1)
    }

    val existingEpMood = episodeMoodMap[selectedSeason to selectedEpisode] ?: ""
    var selectedEpisodeMood by remember(selectedSeason, selectedEpisode, existingEpMood) {
        mutableStateOf(existingEpMood)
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

    val hasNotePayload = content.isNotBlank() || pickedImages.isNotEmpty()
    val hasMoodChangeOnly = !isEdit && isTvShow && linkEpisode &&
        !hasNotePayload &&
        onSaveEpisodeMoodOnly != null &&
        selectedEpisodeMood != existingEpMood

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = {
            Text(
                text = when {
                    isEdit -> "编辑观影碎碎念"
                    openedViaEpisodeDoubleTap -> "单集星标与随笔"
                    else -> "冲印观影碎碎念"
                },
                color = TextPrimary
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState())
            ) {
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
                                .padding(horizontal = 11.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (linkEpisode) "关联具体集数 ✓" else "+ 关联到具体集数",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (linkEpisode) InkDark else TextSecondary
                            )
                        }
                        if (linkEpisode && latestWatchedPair != null &&
                            (selectedSeason != latestWatchedPair.first || selectedEpisode != latestWatchedPair.second)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(CardElevated)
                                    .clickable {
                                        selectedSeason = latestWatchedPair.first
                                        selectedEpisode = latestWatchedPair.second
                                    }
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "跳到最近 S%02dE%02d".format(latestWatchedPair.first, latestWatchedPair.second),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AuraLime
                                )
                            }
                        }
                    }

                    if (linkEpisode) {
                        RevolverDrumEpisodePicker(
                            seasons = seasons,
                            selectedSeason = selectedSeason,
                            selectedEpisode = selectedEpisode,
                            latestWatchedPair = latestWatchedPair,
                            onSelectionChanged = { s, e ->
                                selectedSeason = s
                                selectedEpisode = e
                            }
                        )

                        // Compact Single-Episode 8-Star Strip (supports star-only without writing text!)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "本集 3D 星标（选填，不写文字也能单独保存）：",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(NanoStarStyle.entries) { star ->
                                    val sel = selectedEpisodeMood == star.moodLabel
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .width(56.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (sel) star.accent.copy(alpha = 0.16f) else CardElevated)
                                            .border(
                                                width = if (sel) 1.8.dp else 1.dp,
                                                color = if (sel) star.accent else Color.White.copy(alpha = 0.06f),
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable {
                                                selectedEpisodeMood = if (sel) "" else star.moodLabel
                                            }
                                            .padding(vertical = 6.dp, horizontal = 4.dp)
                                    ) {
                                        NanoStarBadgeImage(
                                            style = star,
                                            cornerRadius = 10.dp,
                                            modifier = Modifier.size(38.dp)
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = star.moodLabel,
                                            fontSize = 10.sp,
                                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                            color = if (sel) star.accent else TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = { Text("随手记一句想法（选填，只点上面星星也可直接保存）...", color = TextMuted) },
                    minLines = 2,
                    maxLines = 5,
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
                        text = if (pickedImages.isEmpty()) "贴剧照截图（选填）" else "已选 ${pickedImages.size} 张剧照（轻点缩略图可移除）",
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
                enabled = hasNotePayload || hasMoodChangeOnly,
                onClick = {
                    if (hasMoodChangeOnly && onSaveEpisodeMoodOnly != null) {
                        onSaveEpisodeMoodOnly(selectedSeason, selectedEpisode, selectedEpisodeMood)
                    } else {
                        onSave(
                            content,
                            if (isTvShow && linkEpisode) selectedSeason else null,
                            if (isTvShow && linkEpisode) selectedEpisode else null,
                            pickedImages.toList(),
                            if (isTvShow && linkEpisode) selectedEpisodeMood else null
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = InkDark)
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = when {
                        hasMoodChangeOnly -> "保存星标"
                        isEdit -> "保存修改"
                        else -> "发布"
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = TextSecondary) }
        }
    )
}
