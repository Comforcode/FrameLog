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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.framelog.app.data.WatchStats
import com.framelog.app.data.local.MediaType
import com.framelog.app.data.local.WatchStatus
import com.framelog.app.ui.components.NanoStarBadgeImage
import com.framelog.app.ui.components.NanoStarStyle
import com.framelog.app.ui.components.P2AuraHeroContainer
import com.framelog.app.ui.components.PosterImage
import com.framelog.app.ui.theme.AuraGold
import com.framelog.app.ui.theme.AuraLime
import com.framelog.app.ui.theme.BentoLilac
import com.framelog.app.ui.theme.BentoMint
import com.framelog.app.ui.theme.BorderSubtle
import com.framelog.app.ui.theme.CardDark
import com.framelog.app.ui.theme.CardElevated
import com.framelog.app.ui.theme.InkDark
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
    stats: WatchStats,
    mascotStarIndex: Int,
    onCycleMascotStar: () -> Unit,
    isGridMode: Boolean,
    onToggleGridMode: (Boolean) -> Unit,
    onOpenDetail: (Long) -> Unit,
    onQuickPlusOne: (Long) -> Unit,
    onAddClick: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var selectedStatus by remember { mutableStateOf<WatchStatus?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }

    val featuredWatching = remember(summaries) {
        summaries.firstOrNull { it.item.watchStatus == WatchStatus.WATCHING && it.item.mediaType == MediaType.TV_SHOW }
            ?: summaries.firstOrNull { it.item.watchStatus == WatchStatus.WATCHING }
            ?: summaries.firstOrNull()
    }

    val filtered = remember(summaries, selectedStatus, searchQuery) {
        summaries.filter { s ->
            val matchStatus = selectedStatus == null || s.item.watchStatus == selectedStatus
            val matchQuery = searchQuery.isBlank() ||
                s.item.title.contains(searchQuery, ignoreCase = true) ||
                s.item.tags.contains(searchQuery, ignoreCase = true) ||
                s.item.moodTag.contains(searchQuery, ignoreCase = true) ||
                s.findSubMatches(searchQuery).isNotEmpty()
            matchStatus && matchQuery
        }
    }

    val currentYear = remember { LocalDate.now().year.toString() }
    val mascotStyle = NanoStarStyle.fromIndex(mascotStarIndex)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        // Top Header (matches Nano Banana Board 1 Screen 01!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 16.dp, top = 14.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "FRAMELOG",
                    fontWeight = FontWeight.Black,
                    fontSize = 23.sp,
                    lineHeight = 25.sp,
                    letterSpacing = 0.5.sp,
                    color = TextPrimary
                )
                Text(
                    text = currentYear,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    lineHeight = 24.sp,
                    color = TextPrimary
                )
            }

            IconButton(onClick = { showSearch = !showSearch; if (!showSearch) searchQuery = "" }) {
                Icon(
                    imageVector = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                    contentDescription = "搜索",
                    tint = TextSecondary
                )
            }
            IconButton(onClick = { onToggleGridMode(!isGridMode) }) {
                Icon(
                    imageVector = if (isGridMode) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                    contentDescription = "视图切换",
                    tint = TextSecondary
                )
            }
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "设置与更新",
                    tint = TextSecondary
                )
            }

            Spacer(Modifier.width(4.dp))

            // 3D Nano Banana Star Mascot (tap to cycle through all 4 3D stars!)
            NanoStarBadgeImage(
                style = mascotStyle,
                cornerRadius = 16.dp,
                modifier = Modifier
                    .size(50.dp)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onCycleMascotStar()
                    }
            )
        }

        if (showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("搜索片名、标签或情绪...", color = TextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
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

        if (isGridMode && summaries.isNotEmpty()) {
            // Compact status pills + 3-column poster wall
            StatusFilterRow(
                summaries = summaries,
                selectedStatus = selectedStatus,
                onSelect = { selectedStatus = it }
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.item.id }) { summary ->
                    PosterWallTile(
                        summary = summary,
                        onClick = { onOpenDetail(summary.item.id) }
                    )
                }
            }
        } else {
            // Main Bento Editorial Stream (Nano Banana Board 1 Screen 01!)
            LazyColumn(
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                // 1. p2 Vibrant Aura Mesh Hero Card
                item {
                    if (featuredWatching != null) {
                        val pct = (featuredWatching.activeSeasonFraction * 100).toInt()
                        val heroCode = if (featuredWatching.item.mediaType == MediaType.TV_SHOW) {
                            "S%02d · %d%%".format(featuredWatching.activeSeasonNumber, pct)
                        } else {
                            featuredWatching.item.watchStatus.label
                        }

                        P2AuraHeroContainer(
                            cornerRadius = 26.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(172.dp)
                                .clickable { onOpenDetail(featuredWatching.item.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.Bottom,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                ) {
                                    Text(
                                        text = heroCode,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 27.sp,
                                        letterSpacing = (-0.5).sp,
                                        color = InkDark
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(InkDark.copy(alpha = 0.16f))
                                            .padding(horizontal = 12.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = "${featuredWatching.item.watchStatus.label} · ${featuredWatching.item.title}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = InkDark,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(Modifier.width(12.dp))

                                PosterImage(
                                    posterPath = featuredWatching.item.posterPath,
                                    title = featuredWatching.item.title,
                                    accentIndex = featuredWatching.item.accentColorIndex,
                                    cornerRadius = 18.dp,
                                    modifier = Modifier
                                        .width(96.dp)
                                        .height(136.dp)
                                )
                            }
                        }
                    } else {
                        // First-launch Aura Welcome Hero
                        P2AuraHeroContainer(
                            cornerRadius = 26.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp)
                                .clickable { onAddClick() }
                        ) {
                            Column(
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp)
                            ) {
                                Text(
                                    text = "点亮你的私人放映室",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 23.sp,
                                    color = InkDark
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(InkDark)
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "+ 收录第一部剧集或电影",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AuraLime
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. p6 Signature Pastel Mint & Lilac-Pink Bento Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Mint Card: 今日已刷 X集 + [+1集]
                        Column(
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .weight(1f)
                                .height(130.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(BentoMint)
                                .padding(14.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(InkDark)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LiveTv,
                                    contentDescription = null,
                                    tint = BentoMint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.Bottom,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "今日已刷",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InkDark.copy(alpha = 0.72f)
                                    )
                                    Text(
                                        text = "${stats.todayEpisodesWatched}集",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 26.sp,
                                        lineHeight = 28.sp,
                                        color = InkDark
                                    )
                                }

                                if (featuredWatching != null &&
                                    featuredWatching.item.mediaType == MediaType.TV_SHOW &&
                                    featuredWatching.watchedEpisodes < featuredWatching.totalEpisodes
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(InkDark.copy(alpha = 0.14f))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onQuickPlusOne(featuredWatching.item.id)
                                            }
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = "+1集",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = InkDark
                                        )
                                    }
                                }
                            }
                        }

                        // Lilac-Pink Card: 想看清单 X部
                        val wishActive = selectedStatus == WatchStatus.PLAN_TO_WATCH
                        Column(
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .weight(1f)
                                .height(130.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(BentoLilac)
                                .border(
                                    width = if (wishActive) 2.5.dp else 0.dp,
                                    color = if (wishActive) Color.White else Color.Transparent,
                                    shape = RoundedCornerShape(24.dp)
                                )
                                .clickable {
                                    selectedStatus = if (wishActive) null else WatchStatus.PLAN_TO_WATCH
                                }
                                .padding(14.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(InkDark)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BookmarkBorder,
                                    contentDescription = null,
                                    tint = BentoLilac,
                                    modifier = Modifier.size(19.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = "想看清单",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkDark.copy(alpha = 0.72f)
                                )
                                Text(
                                    text = "${stats.planToWatchCount}部",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 26.sp,
                                    lineHeight = 28.sp,
                                    color = InkDark
                                )
                            }
                        }
                    }
                }

                // 3. Status Filter Strip
                if (summaries.isNotEmpty()) {
                    item {
                        StatusFilterRow(
                            summaries = summaries,
                            selectedStatus = selectedStatus,
                            onSelect = { selectedStatus = it },
                            horizontalPadding = 0.dp
                        )
                    }
                }

                // 4. Dark Media List Rows (Board 1 Left Phone bottom cards!)
                items(filtered, key = { it.item.id }) { summary ->
                    DarkShowRowCard(
                        summary = summary,
                        activeSearchQuery = searchQuery,
                        onClick = { onOpenDetail(summary.item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusFilterRow(
    summaries: List<MediaSummary>,
    selectedStatus: WatchStatus?,
    onSelect: (WatchStatus?) -> Unit,
    horizontalPadding: androidx.compose.ui.unit.Dp = 18.dp
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            val sel = selectedStatus == null
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (sel) Color.White else CardDark)
                    .clickable { onSelect(null) }
                    .padding(horizontal = 13.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "全部 ${summaries.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (sel) InkDark else TextSecondary
                )
            }
        }
        items(WatchStatus.entries) { st ->
            val sel = selectedStatus == st
            val c = summaries.count { it.item.watchStatus == st }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (sel) Color.White else CardDark)
                    .clickable { onSelect(st) }
                    .padding(horizontal = 13.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${st.label} $c",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (sel) InkDark else TextSecondary
                )
            }
        }
    }
}

@Composable
private fun DarkShowRowCard(
    summary: MediaSummary,
    activeSearchQuery: String = "",
    onClick: () -> Unit
) {
    val item = summary.item
    val starMood = NanoStarStyle.fromMood(item.moodTag)
    val searchHits = remember(summary, activeSearchQuery) {
        summary.findSubMatches(activeSearchQuery)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardDark)
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PosterImage(
            posterPath = item.posterPath,
            title = item.title,
            accentIndex = item.accentColorIndex,
            cornerRadius = 12.dp,
            modifier = Modifier
                .width(50.dp)
                .height(68.dp)
        )

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (starMood != null) {
                    Spacer(Modifier.width(6.dp))
                    NanoStarBadgeImage(
                        style = starMood,
                        cornerRadius = 7.dp,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CardElevated)
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = item.watchStatus.label,
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (item.mediaType == MediaType.TV_SHOW) {
                        val subCountSuffix = if (summary.subMoodTags.isNotEmpty()) {
                            " · ${summary.subMoodTags.size}处星标"
                        } else ""
                        "${summary.progressBadgeText} · 共 ${summary.watchedEpisodes}/${summary.totalEpisodes} 集$subCountSuffix"
                    } else {
                        listOfNotNull(
                            item.releaseYear?.toString(),
                            "电影",
                            item.moodTag.takeIf { it.isNotBlank() }
                        ).joinToString(" · ")
                    },
                    fontFamily = MonoFont,
                    fontSize = 11.sp,
                    color = TextMuted
                )

                if (item.rating > 0f) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = AuraGold,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "%.1f".format(item.rating),
                            fontFamily = MonoFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AuraGold
                        )
                    }
                }
            }

            if (searchHits.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    searchHits.forEach { hit ->
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(AuraLime.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = hit,
                                fontFamily = MonoFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AuraLime
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Sleek slim progress track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(CardElevated)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(summary.progressFraction.coerceIn(0.02f, 1f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            if (summary.progressFraction >= 1f) BentoMint else Color.White.copy(alpha = 0.78f)
                        )
                )
            }
        }
    }
}

@Composable
private fun PosterWallTile(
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
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, VoidBlack.copy(alpha = 0.9f))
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
