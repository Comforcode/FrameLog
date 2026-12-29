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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.framelog.app.data.MediaSummary
import com.framelog.app.data.local.MediaType
import com.framelog.app.data.local.WatchStatus
import com.framelog.app.ui.components.AuraGlowHeaderBackdrop
import com.framelog.app.ui.components.AuraMoodBadge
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
import java.time.LocalDate

@Composable
fun HomeScreen(
    summaries: List<MediaSummary>,
    isGridMode: Boolean,
    onToggleGridMode: (Boolean) -> Unit,
    onOpenDetail: (Long) -> Unit,
    onQuickPlusOne: (Long) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedStatus by remember { mutableStateOf<WatchStatus?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }

    val filtered = remember(summaries, selectedStatus, searchQuery) {
        summaries.filter { s ->
            val matchStatus = selectedStatus == null || s.item.watchStatus == selectedStatus
            val matchQuery = searchQuery.isBlank() ||
                s.item.title.contains(searchQuery, ignoreCase = true) ||
                s.item.tags.contains(searchQuery, ignoreCase = true) ||
                s.item.moodTag.contains(searchQuery, ignoreCase = true)
            matchStatus && matchQuery
        }
    }

    val currentYear = remember { LocalDate.now().year.toString() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        AuraGlowHeaderBackdrop(
            primaryColor = AuraLime,
            secondaryColor = AuraCoral,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Editorial header (p1 + p6)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "FRAMELOG",
                            fontFamily = MonoFont,
                            fontWeight = FontWeight.Black,
                            fontSize = 24.sp,
                            letterSpacing = 1.sp,
                            color = TextPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        MonoMetricPill(text = currentYear, accent = AuraCoral)
                    }
                    Text(
                        text = "${summaries.size} 部片单 · 正在追 ${summaries.count { it.item.watchStatus == WatchStatus.WATCHING }} 部",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                IconButton(onClick = { showSearch = !showSearch; if (!showSearch) searchQuery = "" }) {
                    Icon(
                        imageVector = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                        contentDescription = "搜索",
                        tint = TextPrimary
                    )
                }
                IconButton(onClick = { onToggleGridMode(!isGridMode) }) {
                    Icon(
                        imageVector = if (isGridMode) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                        contentDescription = "切换视图",
                        tint = AuraLime
                    )
                }
            }

            if (showSearch) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("搜片名、标签或情绪...", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AuraLime,
                        unfocusedBorderColor = BorderSubtle,
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }

            // Status filter pills
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterPill(
                        label = "全部 ${summaries.size}",
                        selected = selectedStatus == null,
                        onClick = { selectedStatus = null }
                    )
                }
                items(WatchStatus.entries) { status ->
                    val count = summaries.count { it.item.watchStatus == status }
                    FilterPill(
                        label = "${status.label} $count",
                        selected = selectedStatus == status,
                        onClick = { selectedStatus = status }
                    )
                }
            }

            if (filtered.isEmpty()) {
                EmptyLibraryState(
                    hasAnyData = summaries.isNotEmpty(),
                    onAddClick = onAddClick,
                    modifier = Modifier.weight(1f)
                )
            } else if (isGridMode) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filtered, key = { it.item.id }) { summary ->
                        PosterGridCard(
                            summary = summary,
                            onClick = { onOpenDetail(summary.item.id) }
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filtered, key = { it.item.id }) { summary ->
                        BentoMediaCard(
                            summary = summary,
                            onClick = { onOpenDetail(summary.item.id) },
                            onQuickPlusOne = { onQuickPlusOne(summary.item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) AuraLime else CardDark)
            .border(1.dp, if (selected) AuraLime else BorderSubtle, CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) VoidBlack else TextSecondary
        )
    }
}

@Composable
private fun BentoMediaCard(
    summary: MediaSummary,
    onClick: () -> Unit,
    onQuickPlusOne: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val item = summary.item
    val isTv = item.mediaType == MediaType.TV_SHOW
    val canPlusOne = isTv && summary.totalEpisodes > 0 && summary.watchedEpisodes < summary.totalEpisodes

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardDark)
            .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PosterImage(
            posterPath = item.posterPath,
            title = item.title,
            accentIndex = item.accentColorIndex,
            modifier = Modifier
                .width(74.dp)
                .height(106.dp)
        )

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (item.releaseYear != null) {
                    Text(
                        text = item.releaseYear.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MonoMetricPill(
                    text = summary.progressBadgeText,
                    accent = when (item.watchStatus) {
                        WatchStatus.WATCHING -> AuraLime
                        WatchStatus.COMPLETED -> AuraCoral
                        WatchStatus.PLAN_TO_WATCH -> AuraPink
                        WatchStatus.DROPPED -> TextSecondary
                    }
                )

                if (item.rating > 0f) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = AuraGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "%.1f".format(item.rating),
                            style = MaterialTheme.typography.labelLarge,
                            color = AuraGold
                        )
                    }
                }

                if (item.moodTag.isNotBlank()) {
                    AuraMoodBadge(mood = item.moodTag)
                }
            }

            if (isTv && summary.totalEpisodes > 0) {
                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        LinearProgressIndicator(
                            progress = { summary.progressFraction },
                            color = if (summary.progressFraction >= 1f) AuraCoral else AuraLime,
                            trackColor = CardElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "总进度 ${summary.watchedEpisodes}/${summary.totalEpisodes} 集 · ${summary.noteCount} 条碎碎念",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }

                    if (canPlusOne) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(AuraLime)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onQuickPlusOne()
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "+1集",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Black,
                                color = VoidBlack
                            )
                        }
                    }
                }
            } else {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (item.overallReview.isNotBlank()) {
                        item.overallReview
                    } else {
                        "${if (isTv) "剧集" else "电影"} · ${summary.noteCount} 条观影碎碎念"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PosterGridCard(
    summary: MediaSummary,
    onClick: () -> Unit
) {
    val item = summary.item
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.68f)
        ) {
            PosterImage(
                posterPath = item.posterPath,
                title = item.title,
                accentIndex = item.accentColorIndex,
                modifier = Modifier.fillMaxSize()
            )
            // Bottom gradient pill overlay
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, VoidBlack.copy(alpha = 0.88f))
                        )
                    )
                    .padding(6.dp)
            ) {
                Text(
                    text = summary.progressBadgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = AuraLime,
                    maxLines = 1
                )
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EmptyLibraryState(
    hasAnyData: Boolean,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = if (hasAnyData) "没有匹配的片单" else "你的放映厅还空着",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (hasAnyData) "换个筛选状态或搜索词试试" else "点右下角 + 添加第一部正在追的剧或电影\n支持多季集数与滑动多选打卡",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            if (!hasAnyData) {
                Spacer(Modifier.height(18.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(AuraLime)
                        .clickable { onAddClick() }
                        .padding(horizontal = 20.dp, vertical = 11.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = VoidBlack)
                    Spacer(Modifier.width(6.dp))
                    Text("添加第一部作品", style = MaterialTheme.typography.labelLarge, color = VoidBlack)
                }
            }
        }
    }
}
