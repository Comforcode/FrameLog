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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.framelog.app.data.CalendarDayActivity
import com.framelog.app.ui.components.PosterImage
import com.framelog.app.ui.theme.AuraCoral
import com.framelog.app.ui.theme.AuraLime
import com.framelog.app.ui.theme.AuraViolet
import com.framelog.app.ui.theme.CardDark
import com.framelog.app.ui.theme.CardElevated
import com.framelog.app.ui.theme.InkDark
import com.framelog.app.ui.theme.MonoFont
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

/**
 * Screen 04: Full-Bleed Poster Monthly Calendar + Today's Board
 * (matches Nano Banana Board 2 Left Phone!).
 */
@Composable
fun CalendarScreen(
    yearMonth: YearMonth,
    onChangeMonth: (YearMonth) -> Unit,
    calendarData: Map<LocalDate, CalendarDayActivity>,
    onOpenMedia: (Long) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDate by remember(yearMonth) {
        val today = LocalDate.now()
        mutableStateOf(
            if (YearMonth.from(today) == yearMonth) today else yearMonth.atDay(1)
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        // Editorial Month Header ("June 2026 / 观影月历")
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
                        text = "观影月历",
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

        // Bottom "当日观影 · Today's Board" Card (Board 2 Left Phone bottom!)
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
                    Text(
                        text = "当日观影 · Today's Board",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = selectedDate.toString(),
                        fontFamily = MonoFont,
                        fontSize = 11.sp,
                        color = AuraCoral
                    )
                }

                if (dayActivity == null || (dayActivity.entries.isEmpty() && dayActivity.notes.isEmpty())) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "这天暂无打卡记录，去刷一集吧",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(CardElevated)
                                .clickable { onAddClick() }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "添加", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                } else {
                    dayActivity.entries.forEach { entry ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenMedia(entry.mediaId) }
                        ) {
                            PosterImage(
                                posterPath = entry.posterPath,
                                title = entry.title,
                                accentIndex = entry.mediaId.toInt(),
                                cornerRadius = 10.dp,
                                modifier = Modifier.width(42.dp).height(56.dp)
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
                                    color = TextSecondary
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(CardElevated)
                                    .clickable { onOpenMedia(entry.mediaId) }
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "进入", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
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
    val shape = RoundedCornerShape(10.dp)

    Box(modifier = modifier.clickable { onClick() }) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(if (activity != null) CardElevated else Color(0xFF111115))
                .then(
                    when {
                        isSelected -> Modifier.border(2.dp, Color.White, shape)
                        isToday -> Modifier.border(1.5.dp, AuraLime, shape)
                        else -> Modifier
                    }
                ),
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
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.36f))
                )
            } else if (activity != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(AuraViolet.copy(alpha = 0.48f), AuraCoral.copy(alpha = 0.38f))
                            )
                        )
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

        // Crisp white circular count badge in top-right (p9 & Board 2 Left Phone!)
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
