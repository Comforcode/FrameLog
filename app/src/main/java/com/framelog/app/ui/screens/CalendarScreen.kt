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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.framelog.app.data.CalendarDayActivity
import com.framelog.app.data.DiaryNoteWithMedia
import com.framelog.app.data.MediaStorageHelper
import com.framelog.app.data.WatchStats
import com.framelog.app.ui.components.AuraGlowHeaderBackdrop
import com.framelog.app.ui.components.FilmStripGallery
import com.framelog.app.ui.components.MonoMetricPill
import com.framelog.app.ui.components.PosterImage
import com.framelog.app.ui.theme.AuraCoral
import com.framelog.app.ui.theme.AuraCyan
import com.framelog.app.ui.theme.AuraLime
import com.framelog.app.ui.theme.AuraPink
import com.framelog.app.ui.theme.AuraViolet
import com.framelog.app.ui.theme.BorderSubtle
import com.framelog.app.ui.theme.CardDark
import com.framelog.app.ui.theme.CardElevated
import com.framelog.app.ui.theme.MonoFont
import com.framelog.app.ui.theme.SurfaceDark
import com.framelog.app.ui.theme.TextMuted
import com.framelog.app.ui.theme.TextPrimary
import com.framelog.app.ui.theme.TextSecondary
import com.framelog.app.ui.theme.VoidBlack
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
    stats: WatchStats,
    allNotes: List<DiaryNoteWithMedia>,
    storageHelper: MediaStorageHelper,
    onOpenMedia: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = 海报日历, 1 = 碎碎念胶片墙
    var selectedDate by remember(yearMonth) {
        val today = LocalDate.now()
        mutableStateOf(
            if (YearMonth.from(today) == yearMonth) today else yearMonth.atDay(1)
        )
    }
    var fullScreenImage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        AuraGlowHeaderBackdrop(
            primaryColor = AuraPink,
            secondaryColor = AuraCyan,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Header + Segmented Switch
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "观影博物馆",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "记录每一次爆肝刷剧与心动瞬间",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CardDark)
                            .border(1.dp, BorderSubtle, CircleShape)
                            .padding(3.dp)
                    ) {
                        SegmentButton("月历", selectedTab == 0) { selectedTab = 0 }
                        SegmentButton("碎碎念", selectedTab == 1) { selectedTab = 1 }
                    }
                }
            }

            // Aura Stats Bento Cards (p2 + p7)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatBentoCard(
                        label = "本月刷剧",
                        value = "${stats.thisMonthEpisodes}",
                        unit = "集",
                        accent = AuraLime,
                        modifier = Modifier.weight(1f)
                    )
                    StatBentoCard(
                        label = "单日最高",
                        value = "${stats.bestDayEpisodeCount}",
                        unit = "集",
                        accent = AuraCoral,
                        modifier = Modifier.weight(1f)
                    )
                    StatBentoCard(
                        label = "累计剧集",
                        value = "${stats.totalEpisodesWatched}",
                        unit = "集",
                        accent = AuraPink,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (selectedTab == 0) {
                // p9-style Poster Monthly Calendar
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(SurfaceDark)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(24.dp))
                            .padding(14.dp)
                    ) {
                        // Month Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${yearMonth.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)} ${yearMonth.year}",
                                fontFamily = MonoFont,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onChangeMonth(yearMonth.minusMonths(1)) }) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "上个月", tint = TextPrimary)
                            }
                            IconButton(onClick = { onChangeMonth(yearMonth.plusMonths(1)) }) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "下个月", tint = TextPrimary)
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        // Weekday headers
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

                        // Calendar Grid
                        val firstDayOfMonth = yearMonth.atDay(1)
                        val startOffset = firstDayOfMonth.dayOfWeek.value % 7 // Sunday = 0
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
                                                    .aspectRatio(0.82f)
                                            )
                                        } else {
                                            Spacer(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(0.82f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Selected Day Detail Panel (p4 Today's Board)
                item {
                    val dayActivity = calendarData[selectedDate]
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(CardDark)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(22.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = selectedDate.toString(),
                                fontFamily = MonoFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = AuraCoral
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (dayActivity != null) "共记录 ${dayActivity.totalCount} 集/部" else "这天没有观影记录",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }

                        if (dayActivity != null) {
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
                                        modifier = Modifier.width(38.dp).height(54.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(entry.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Spacer(Modifier.height(2.dp))
                                        MonoMetricPill(text = entry.summaryLabel, accent = AuraLime)
                                    }
                                }
                            }

                            dayActivity.notes.forEach { noteItem ->
                                val imgs = storageHelper.parseImagePaths(noteItem.note.imagePaths)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(SurfaceDark)
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "《${noteItem.mediaTitle}》的碎碎念",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AuraPink
                                    )
                                    if (noteItem.note.content.isNotBlank()) {
                                        Text(noteItem.note.content, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    }
                                    if (imgs.isNotEmpty()) {
                                        FilmStripGallery(imagePaths = imgs, onImageClick = { fullScreenImage = it })
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // All Diary Notes Timeline (p4 + p10 Film Strip Wall)
                if (allNotes.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(CardDark)
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("还没有写过碎碎念，点进任意影片即可记录 + 贴剧照", color = TextMuted)
                        }
                    }
                } else {
                    items(allNotes, key = { it.note.id }) { item ->
                        val imgs = storageHelper.parseImagePaths(item.note.imagePaths)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(CardDark)
                                .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
                                .clickable { onOpenMedia(item.note.mediaId) }
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PosterImage(
                                    posterPath = item.posterPath,
                                    title = item.mediaTitle,
                                    accentIndex = item.accentColorIndex,
                                    cornerRadius = 6.dp,
                                    modifier = Modifier.width(28.dp).height(40.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(item.mediaTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(item.note.noteDate, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                if (item.note.seasonNumber != null) {
                                    val tag = if (item.note.episodeNumber != null) {
                                        "S%02dE%02d".format(item.note.seasonNumber, item.note.episodeNumber)
                                    } else "S%02d".format(item.note.seasonNumber)
                                    MonoMetricPill(text = tag, accent = AuraCoral)
                                }
                            }
                            if (item.note.content.isNotBlank()) {
                                Text(item.note.content, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                            }
                            if (imgs.isNotEmpty()) {
                                FilmStripGallery(imagePaths = imgs, onImageClick = { fullScreenImage = it })
                            }
                        }
                    }
                }
            }
        }
    }

    fullScreenImage?.let { path ->
        Dialog(
            onDismissRequest = { fullScreenImage = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.95f))
                    .clickable { fullScreenImage = null },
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

/**
 * Iconic p9-inspired calendar day tile:
 * Rounded poster thumbnail + bold warm-orange date number + crisp white top-right count badge (e.g. "6")!
 */
@Composable
private fun PosterCalendarCell(
    dayNumber: Int,
    activity: CalendarDayActivity?,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    val borderColor = when {
        isSelected -> Color.White
        isToday -> AuraLime
        activity != null -> BorderSubtle
        else -> Color.Transparent
    }

    Box(modifier = modifier.clickable { onClick() }) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(if (activity != null) CardElevated else CardDark.copy(alpha = 0.55f))
                .border(width = if (isSelected || isToday) 1.5.dp else 1.dp, color = borderColor, shape = shape),
            contentAlignment = Alignment.Center
        ) {
            if (activity != null && activity.primaryPosterPath.isNotBlank()) {
                val model: Any = File(activity.primaryPosterPath).takeIf { it.exists() }
                    ?: activity.primaryPosterPath
                AsyncImage(
                    model = model,
                    contentDescription = activity.primaryTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Dark scrim so date number stays super legible
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.42f))
                )
            } else if (activity != null) {
                // Fallback aura tint when no poster was set
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(AuraViolet.copy(alpha = 0.45f), AuraCoral.copy(alpha = 0.35f))
                            )
                        )
                )
            }

            Text(
                text = dayNumber.toString(),
                fontFamily = MonoFont,
                fontWeight = if (activity != null || isToday) FontWeight.Black else FontWeight.Medium,
                fontSize = 13.sp,
                color = if (activity != null) AuraCoral else if (isToday) AuraLime else TextMuted
            )
        }

        // White top-right circular count badge (p9 signature!)
        if (activity != null && activity.totalCount > 1) {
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
                    color = VoidBlack
                )
            }
        }
    }
}

@Composable
private fun StatBentoCard(
    label: String,
    value: String,
    unit: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(accent.copy(alpha = 0.16f), CardDark)
                )
            )
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            .padding(12.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                fontFamily = MonoFont,
                fontWeight = FontWeight.Black,
                fontSize = 24.sp,
                color = accent
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = unit,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
    }
}

@Composable
private fun SegmentButton(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) AuraLime else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) VoidBlack else TextSecondary
        )
    }
}
