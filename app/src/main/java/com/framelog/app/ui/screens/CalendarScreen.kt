package com.framelog.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.framelog.app.data.CalendarDayActivity
import com.framelog.app.data.MediaDetailData
import com.framelog.app.data.MediaSummary
import com.framelog.app.data.local.MediaItemEntity
import com.framelog.app.data.local.MediaType
import com.framelog.app.data.local.WatchStatus
import com.framelog.app.ui.components.EpisodeDragGrid
import com.framelog.app.ui.components.PosterImage
import com.framelog.app.ui.theme.AuraCoral
import com.framelog.app.ui.theme.AuraLime
import com.framelog.app.ui.theme.AuraViolet
import com.framelog.app.ui.theme.BentoMint
import com.framelog.app.ui.theme.CardDark
import com.framelog.app.ui.theme.CardElevated
import com.framelog.app.ui.theme.InkDark
import com.framelog.app.ui.theme.MonoFont
import com.framelog.app.ui.theme.TextMuted
import com.framelog.app.ui.theme.TextPrimary
import com.framelog.app.ui.theme.TextSecondary
import com.framelog.app.ui.theme.VoidBlack
import com.framelog.app.ui.theme.accentForIndex
import kotlinx.coroutines.flow.Flow
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private val WeekHeaders = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")

@Composable
fun CalendarScreen(
    yearMonth: YearMonth,
    onChangeMonth: (YearMonth) -> Unit,
    calendarData: Map<LocalDate, CalendarDayActivity>,
    summaries: List<MediaSummary>,
    observeMediaDetail: (Long) -> Flow<MediaDetailData?>,
    onBatchSetEpisodesOnDate: (mediaId: Long, seasonNumber: Int, episodes: Set<Int>, watched: Boolean, date: LocalDate) -> Unit,
    onLogMovieOnDate: (item: MediaItemEntity, date: LocalDate) -> Unit,
    onOpenMedia: (Long) -> Unit,
    onAddNewMediaClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDate by remember(yearMonth) {
        val today = LocalDate.now()
        mutableStateOf(
            if (YearMonth.from(today) == yearMonth) today else yearMonth.atDay(1)
        )
    }
    var showLogOnDateDialog by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        // Editorial Month Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${yearMonth.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)} ${yearMonth.year}",
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "观影月历 · 点选任意日期可在下方补记集数",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }

                IconButton(onClick = { onChangeMonth(yearMonth.minusMonths(1)) }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "上月", tint = TextPrimary)
                }
                IconButton(onClick = { onChangeMonth(yearMonth.plusMonths(1)) }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "下月", tint = TextPrimary)
                }
            }
        }

        // p9 Full-Bleed Poster Calendar Grid
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    WeekHeaders.forEach { day ->
                        Text(
                            text = day,
                            fontFamily = MonoFont,
                            fontSize = 10.sp,
                            color = TextMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                val firstDayOfMonth = yearMonth.atDay(1)
                val startOffset = firstDayOfMonth.dayOfWeek.value % 7
                val daysInMonth = yearMonth.lengthOfMonth()
                val totalCells = ((startOffset + daysInMonth + 6) / 7) * 7

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (row in 0 until (totalCells / 7)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (col in 0..6) {
                                val cellIdx = row * 7 + col
                                val dayNum = cellIdx - startOffset + 1
                                if (dayNum in 1..daysInMonth) {
                                    val date = yearMonth.atDay(dayNum)
                                    val activity = calendarData[date]
                                    PosterCalendarCell(
                                        dayNumber = dayNum,
                                        activity = activity,
                                        isSelected = date == selectedDate,
                                        isToday = date == LocalDate.now(),
                                        onClick = { selectedDate = date },
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(0.76f)
                                    )
                                } else {
                                    Spacer(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(0.76f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom "当日观影 · Today's Board" Card — unified `+` logs existing shows OR adds new!
        item {
            val dayActivity = calendarData[selectedDate]
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(CardDark)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(26.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "当日观影 · Today's Board",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                        Text(
                            text = selectedDate.toString(),
                            fontFamily = MonoFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AuraCoral
                        )
                    }

                    // Always-accessible "+ 补记集数" pill button for the selected date!
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(BentoMint)
                            .clickable {
                                if (summaries.isEmpty()) {
                                    onAddNewMediaClick()
                                } else {
                                    showLogOnDateDialog = true
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "补记", tint = InkDark, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = if (selectedDate == LocalDate.now()) "记集数" else "补记这天",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = InkDark
                        )
                    }
                }

                if (dayActivity == null || (dayActivity.entries.isEmpty() && dayActivity.notes.isEmpty())) {
                    Text(
                        text = "这天还没有观影打卡，点右上角「+」可以直接把片单里已有剧集的集数记到这一天。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                } else {
                    dayActivity.entries.forEach { entry ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CardElevated)
                                .clickable { onOpenMedia(entry.mediaId) }
                                .padding(10.dp)
                        ) {
                            PosterImage(
                                posterPath = entry.posterPath,
                                title = entry.title,
                                accentIndex = entry.mediaId.toInt(),
                                cornerRadius = 8.dp,
                                modifier = Modifier.width(38.dp).height(52.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = entry.summaryLabel,
                                    fontFamily = MonoFont,
                                    fontSize = 12.sp,
                                    color = AuraLime
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "查看详情",
                                tint = TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLogOnDateDialog) {
        LogExistingMediaOnDateDialog(
            targetDate = selectedDate,
            summaries = summaries,
            observeMediaDetail = observeMediaDetail,
            onBatchSetEpisodesOnDate = onBatchSetEpisodesOnDate,
            onLogMovieOnDate = { movie ->
                onLogMovieOnDate(movie, selectedDate)
                showLogOnDateDialog = false
            },
            onCreateNewMedia = {
                showLogOnDateDialog = false
                onAddNewMediaClick()
            },
            onDismiss = { showLogOnDateDialog = false }
        )
    }
}

@Composable
private fun LogExistingMediaOnDateDialog(
    targetDate: LocalDate,
    summaries: List<MediaSummary>,
    observeMediaDetail: (Long) -> Flow<MediaDetailData?>,
    onBatchSetEpisodesOnDate: (mediaId: Long, seasonNumber: Int, episodes: Set<Int>, watched: Boolean, date: LocalDate) -> Unit,
    onLogMovieOnDate: (MediaItemEntity) -> Unit,
    onCreateNewMedia: () -> Unit,
    onDismiss: () -> Unit
) {
    var pickedSummary by remember { mutableStateOf<MediaSummary?>(null) }

    // Sort watching TV shows first so the show the user is actively catching up on is right at top
    val sortedSummaries = remember(summaries) {
        summaries.sortedWith(
            compareBy<MediaSummary> {
                when (it.item.watchStatus) {
                    WatchStatus.WATCHING -> 0
                    WatchStatus.PLAN_TO_WATCH -> 1
                    WatchStatus.COMPLETED -> 2
                    WatchStatus.DROPPED -> 3
                }
            }.thenByDescending { it.item.updatedAt }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (pickedSummary != null) {
                    IconButton(
                        onClick = { pickedSummary = null },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "重选作品", tint = TextPrimary, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                }
                Column {
                    Text(
                        text = pickedSummary?.item?.title ?: "选择要记入当天的作品",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "归属日期：$targetDate",
                        fontFamily = MonoFont,
                        fontSize = 11.sp,
                        color = AuraCoral
                    )
                }
            }
        },
        text = {
            val chosen = pickedSummary
            if (chosen == null) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.heightIn(max = 300.dp)
                    ) {
                        items(sortedSummaries, key = { it.item.id }) { s ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CardElevated)
                                    .clickable {
                                        if (s.item.mediaType == MediaType.MOVIE) {
                                            onLogMovieOnDate(s.item)
                                        } else {
                                            pickedSummary = s
                                        }
                                    }
                                    .padding(10.dp)
                            ) {
                                PosterImage(
                                    posterPath = s.item.posterPath,
                                    title = s.item.title,
                                    accentIndex = s.item.accentColorIndex,
                                    cornerRadius = 8.dp,
                                    modifier = Modifier.width(36.dp).height(50.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = s.item.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (s.item.mediaType == MediaType.TV_SHOW) {
                                            "剧集 · ${s.progressBadgeText}"
                                        } else {
                                            "电影 · 点此直接标为 $targetDate 看完"
                                        },
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Secondary entry to create a brand-new show if not in library yet
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, AuraLime.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .clickable { onCreateNewMedia() }
                            .padding(vertical = 10.dp)
                    ) {
                        Text(
                            text = "+ 片单里还没有？去收录新剧集/电影",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AuraLime
                        )
                    }
                }
            } else {
                // Step 2: Live Season & Drag-to-Select Episode Picker for chosen TV Show on targetDate!
                val detail by remember(chosen.item.id) {
                    observeMediaDetail(chosen.item.id)
                }.collectAsState(initial = null)

                var seasonNum by remember(chosen.item.id) {
                    mutableIntStateOf(chosen.activeSeasonNumber)
                }

                val currentDetail = detail
                if (currentDetail == null) {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("加载集数中...", color = TextSecondary)
                    }
                } else {
                    val seasons = currentDetail.seasons
                    val activeSeason = seasons.firstOrNull { it.seasonNumber == seasonNum } ?: seasons.firstOrNull()
                    val dateStr = targetDate.toString()

                    val seasonEntries = remember(currentDetail.watchedMap, activeSeason?.seasonNumber) {
                        val sNum = activeSeason?.seasonNumber ?: 1
                        currentDetail.watchedMap.entries
                            .filter { it.key.first == sNum }
                            .associate { it.key.second to it.value }
                    }
                    val watchedSet = remember(seasonEntries) { seasonEntries.keys }
                    val undatedSet = remember(seasonEntries) {
                        seasonEntries.filter { it.value.watchedDate == null }.keys
                    }
                    val onThisDateSet = remember(seasonEntries, dateStr) {
                        seasonEntries.filter { it.value.watchedDate == dateStr }.keys
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(seasons, key = { it.id }) { s ->
                                val sel = s.seasonNumber == activeSeason?.seasonNumber
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (sel) Color.White else CardElevated)
                                        .clickable { seasonNum = s.seasonNumber }
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "S${s.seasonNumber}",
                                        fontFamily = MonoFont,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp,
                                        color = if (sel) InkDark else TextSecondary
                                    )
                                }
                            }
                        }

                        Text(
                            text = "轻点或直接按住滑动连选当天看的集数（白框圆圈 = 已记在 $dateStr，本季当天已记 ${onThisDateSet.size} 集）",
                            fontSize = 11.sp,
                            color = TextMuted
                        )

                        if (activeSeason != null) {
                            EpisodeDragGrid(
                                episodeCount = activeSeason.episodeCount,
                                watchedEpisodes = watchedSet,
                                undatedWatchedEpisodes = undatedSet,
                                highlightedDateEpisodes = onThisDateSet,
                                dateAssignMode = true,
                                directDragMode = true, // Immediate swipe-to-select inside popup!
                                onBatchSetWatched = { eps, watched ->
                                    onBatchSetEpisodesOnDate(
                                        chosen.item.id,
                                        activeSeason.seasonNumber,
                                        eps,
                                        watched,
                                        targetDate
                                    )
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (pickedSummary != null) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = InkDark)
                ) { Text("完成", fontWeight = FontWeight.Bold) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("关闭", color = TextSecondary) }
        }
    )
}

@Composable
private fun PokerCardPosterSurface(
    posterPath: String,
    title: String,
    accentIndex: Int,
    scrimAlpha: Float,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        if (posterPath.isNotBlank()) {
            val model: Any = if (posterPath.startsWith("http://") || posterPath.startsWith("https://")) {
                posterPath
            } else {
                File(posterPath).takeIf { it.exists() } ?: posterPath
            }
            AsyncImage(
                model = model,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (scrimAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = scrimAlpha))
                )
            }
        } else {
            val c1 = accentForIndex(accentIndex)
            val c2 = accentForIndex(accentIndex + 2)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(c1.copy(alpha = 0.65f), c2.copy(alpha = 0.36f), CardDark)
                        )
                    )
            )
        }
    }
}

@Composable
private fun PosterCalendarCell(
    dayNumber: Int,
    activity: CalendarDayActivity?,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val singleShape = RoundedCornerShape(10.dp)
    val pokerShape = RoundedCornerShape(8.dp)
    val isMultiShow = activity != null && activity.distinctMediaCount >= 2 && activity.stackedCards.size >= 2

    Box(modifier = modifier.clickable { onClick() }) {
        if (isMultiShow && activity != null) {
            // Style A: Fanned Poker Card Stack (错落扑克牌叠放) for 2+ distinct movies/shows on the same day!
            val cards = activity.stackedCards

            // Optional 3rd back-most card
            if (cards.size >= 3) {
                val card3 = cards[2]
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp)
                        .graphicsLayer {
                            rotationZ = 10f
                            translationX = 3.dp.toPx()
                            translationY = (-2).dp.toPx()
                        }
                        .clip(pokerShape)
                        .background(CardElevated)
                        .border(0.9.dp, Color.White.copy(alpha = 0.36f), pokerShape)
                ) {
                    PokerCardPosterSurface(
                        posterPath = card3.posterPath,
                        title = card3.title,
                        accentIndex = card3.accentIndex + 4,
                        scrimAlpha = 0.16f,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // 2nd tilted poker card peeking out behind primary
            val card2 = cards[1]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp)
                    .graphicsLayer {
                        rotationZ = 6f
                        translationX = 2.dp.toPx()
                        translationY = (-1).dp.toPx()
                    }
                    .clip(pokerShape)
                    .background(CardElevated)
                    .border(1.dp, Color.White.copy(alpha = 0.55f), pokerShape)
            ) {
                PokerCardPosterSurface(
                    posterPath = card2.posterPath,
                    title = card2.title,
                    accentIndex = card2.accentIndex + 2,
                    scrimAlpha = 0.14f,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Front primary poker card tilted slightly left
            val card1 = cards[0]
            val frontBorderColor = when {
                isSelected -> Color.White
                isToday -> AuraLime
                else -> VoidBlack
            }
            val frontBorderWidth = if (isSelected) 2.dp else 1.5.dp

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp)
                    .graphicsLayer {
                        rotationZ = -4f
                        translationX = (-1.5).dp.toPx()
                        translationY = 1.dp.toPx()
                    }
                    .clip(pokerShape)
                    .background(CardElevated)
                    .border(frontBorderWidth, frontBorderColor, pokerShape),
                contentAlignment = Alignment.Center
            ) {
                PokerCardPosterSurface(
                    posterPath = card1.posterPath,
                    title = card1.title,
                    accentIndex = card1.accentIndex,
                    scrimAlpha = 0.38f,
                    modifier = Modifier.fillMaxSize()
                )

                if (!isSelected && !isToday) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(0.7.dp, Color.White.copy(alpha = 0.28f), pokerShape)
                    )
                }

                Text(
                    text = dayNumber.toString(),
                    fontFamily = MonoFont,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    color = AuraCoral
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 2.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.70f))
                        .padding(horizontal = 4.dp, vertical = 0.5.dp)
                ) {
                    Text(
                        text = "${activity.distinctMediaCount}部",
                        fontFamily = MonoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 7.sp,
                        lineHeight = 8.sp,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }
        } else {
            // Single-show (or empty) clean full-bleed tile
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(singleShape)
                    .background(if (activity != null) CardElevated else Color(0xFF111115))
                    .then(
                        when {
                            isSelected -> Modifier.border(2.dp, Color.White, singleShape)
                            isToday -> Modifier.border(1.5.dp, AuraLime, singleShape)
                            else -> Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (activity != null) {
                    PokerCardPosterSurface(
                        posterPath = activity.primaryPosterPath,
                        title = activity.primaryTitle,
                        accentIndex = activity.primaryAccentIndex,
                        scrimAlpha = 0.36f,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = dayNumber.toString(),
                    fontFamily = MonoFont,
                    fontWeight = if (activity != null || isSelected) FontWeight.Black else FontWeight.Medium,
                    fontSize = 13.sp,
                    color = when {
                        isSelected && activity == null -> Color.White
                        activity != null -> AuraCoral
                        isToday -> AuraLime
                        else -> TextMuted
                    }
                )
            }
        }

        if (activity != null && activity.totalCount >= 1) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 3.dp, y = (-3).dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (activity.totalCount > 99) "99" else activity.totalCount.toString(),
                    fontFamily = MonoFont,
                    fontWeight = FontWeight.Black,
                    fontSize = 9.sp,
                    color = InkDark
                )
            }
        }
    }
}
