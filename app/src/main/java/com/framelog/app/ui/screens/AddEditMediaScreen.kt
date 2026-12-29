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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.framelog.app.data.MediaDetailData
import com.framelog.app.data.MediaStorageHelper
import com.framelog.app.data.TmdbClient
import com.framelog.app.data.TmdbSearchResult
import com.framelog.app.data.local.MediaItemEntity
import com.framelog.app.data.local.MediaType
import com.framelog.app.data.local.WatchStatus
import com.framelog.app.ui.components.NanoStarBadgeImage
import com.framelog.app.ui.components.NanoStarStyle
import com.framelog.app.ui.components.P3DitherHeaderBanner
import com.framelog.app.ui.components.PosterImage
import com.framelog.app.ui.theme.AuraCoral
import com.framelog.app.ui.theme.AuraGold
import com.framelog.app.ui.theme.AuraLime
import com.framelog.app.ui.theme.BentoCream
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
import kotlinx.coroutines.launch

/**
 * Screen 06: Geek Retro-Bento Add/Edit Screen (matches Nano Banana Board 2 Right Phone!).
 */
@Composable
fun AddEditMediaScreen(
    existing: MediaDetailData?,
    tmdbApiKey: String,
    storageHelper: MediaStorageHelper,
    onBack: () -> Unit,
    onSaveNew: (
        title: String,
        originalTitle: String,
        mediaType: MediaType,
        watchStatus: WatchStatus,
        posterPath: String,
        releaseYear: Int?,
        rating: Float,
        tags: String,
        moodTag: String,
        seasonCounts: List<Int>,
        tmdbId: Int?
    ) -> Unit,
    onSaveEdit: (MediaItemEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val isEditing = existing != null

    var title by remember { mutableStateOf(existing?.item?.title ?: "") }
    var originalTitle by remember { mutableStateOf(existing?.item?.originalTitle ?: "") }
    var mediaType by remember { mutableStateOf(existing?.item?.mediaType ?: MediaType.TV_SHOW) }
    var watchStatus by remember { mutableStateOf(existing?.item?.watchStatus ?: WatchStatus.WATCHING) }
    var posterPath by remember { mutableStateOf(existing?.item?.posterPath ?: "") }
    var yearText by remember { mutableStateOf(existing?.item?.releaseYear?.toString() ?: "") }
    var rating by remember { mutableFloatStateOf(existing?.item?.rating ?: 0f) }
    var tags by remember { mutableStateOf(existing?.item?.tags ?: "") }
    var moodTag by remember { mutableStateOf(existing?.item?.moodTag ?: "") }
    var tmdbId by remember { mutableStateOf(existing?.item?.tmdbId) }

    var customSeasonsText by remember { mutableStateOf("6") }
    var customEpsText by remember { mutableStateOf("24") }
    val seasonEpisodeCounts = remember { mutableStateListOf(24) }
    var showCustomBatchRow by remember { mutableStateOf(false) }

    LaunchedEffect(existing?.item?.id) {
        if (existing != null) {
            title = existing.item.title
            originalTitle = existing.item.originalTitle
            mediaType = existing.item.mediaType
            watchStatus = existing.item.watchStatus
            posterPath = existing.item.posterPath
            yearText = existing.item.releaseYear?.toString() ?: ""
            rating = existing.item.rating
            tags = existing.item.tags
            moodTag = existing.item.moodTag
            tmdbId = existing.item.tmdbId
        }
    }

    var showTmdbDialog by remember { mutableStateOf(false) }

    val posterPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                storageHelper.copyPosterFromUri(uri)?.let { saved ->
                    posterPath = saved
                }
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 44.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        // 1. p3 Halftone-Dithered Rainbow Header Banner ("NEW ENTRY · 添加剧集")
        item {
            P3DitherHeaderBanner(
                title = if (isEditing) "EDIT ENTRY · 编辑作品" else "NEW ENTRY · 添加剧集",
                onClose = onBack
            )
        }

        if (!isEditing && tmdbApiKey.isNotBlank()) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CardDark)
                        .border(1.dp, AuraLime.copy(alpha = 0.45f), CircleShape)
                        .clickable { showTmdbDialog = true }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = AuraLime, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("从 TMDB 搜索自动填海报与季集数", style = MaterialTheme.typography.labelMedium, color = AuraLime)
                }
            }
        }

        // 2. Title + Poster Row
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(78.dp)
                        .height(108.dp)
                        .clickable {
                            posterPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                ) {
                    PosterImage(
                        posterPath = posterPath,
                        title = title.ifBlank { "海报" },
                        accentIndex = title.hashCode(),
                        cornerRadius = 14.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(5.dp)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.AddPhotoAlternate,
                            contentDescription = "选海报",
                            tint = InkDark,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("剧集 / 电影名称：", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = { Text("例如：怪奇物语 / 摩登家庭", color = TextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = entryFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = yearText,
                            onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                            placeholder = { Text("年份", color = TextMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = entryFieldColors(),
                            modifier = Modifier.width(96.dp)
                        )
                        OutlinedTextField(
                            value = tags,
                            onValueChange = { tags = it },
                            placeholder = { Text("标签 (悬疑,下饭)", color = TextMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = entryFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 3. p6 Pastel Quick-Preset Blocks (Board 2 Right Phone: 6季×24集 | 1季×12集 | 电影·单片)
        if (!isEditing) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("快速预设", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = if (showCustomBatchRow) "收起自定义批量" else "自定义几季×几集",
                            style = MaterialTheme.typography.labelMedium,
                            color = AuraLime,
                            modifier = Modifier.clickable { showCustomBatchRow = !showCustomBatchRow }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Mint Preset: 6季 × 24集
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(BentoMint)
                                .clickable {
                                    mediaType = MediaType.TV_SHOW
                                    seasonEpisodeCounts.clear()
                                    repeat(6) { seasonEpisodeCounts.add(24) }
                                }
                                .padding(6.dp)
                        ) {
                            Text("6季 × 24集", fontWeight = FontWeight.Black, fontSize = 13.sp, color = InkDark)
                            Text("一键生成", fontSize = 10.sp, color = InkDark.copy(alpha = 0.7f))
                        }

                        // Lilac Preset: 1季 × 12集
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(BentoLilac)
                                .clickable {
                                    mediaType = MediaType.TV_SHOW
                                    seasonEpisodeCounts.clear()
                                    seasonEpisodeCounts.add(12)
                                }
                                .padding(6.dp)
                        ) {
                            Text("1季 × 12集", fontWeight = FontWeight.Black, fontSize = 13.sp, color = InkDark)
                            Text("短剧 / 番剧", fontSize = 10.sp, color = InkDark.copy(alpha = 0.7f))
                        }

                        // Cream Preset: 电影 · 单片
                        val isMovie = mediaType == MediaType.MOVIE
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(BentoCream)
                                .border(
                                    width = if (isMovie) 2.5.dp else 0.dp,
                                    color = if (isMovie) AuraLime else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { mediaType = MediaType.MOVIE }
                                .padding(6.dp)
                        ) {
                            Text("电影 · 单片", fontWeight = FontWeight.Black, fontSize = 13.sp, color = InkDark)
                            Text(if (isMovie) "当前已选 ✓" else "院线 / 长片", fontSize = 10.sp, color = InkDark.copy(alpha = 0.7f))
                        }
                    }

                    if (showCustomBatchRow && mediaType == MediaType.TV_SHOW) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = customSeasonsText,
                                onValueChange = { customSeasonsText = it.filter(Char::isDigit).take(2) },
                                label = { Text("共几季") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = entryFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = customEpsText,
                                onValueChange = { customEpsText = it.filter(Char::isDigit).take(3) },
                                label = { Text("每季集数") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = entryFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val s = (customSeasonsText.toIntOrNull() ?: 1).coerceIn(1, 30)
                                    val e = (customEpsText.toIntOrNull() ?: 24).coerceIn(1, 500)
                                    seasonEpisodeCounts.clear()
                                    repeat(s) { seasonEpisodeCounts.add(e) }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AuraLime, contentColor = InkDark)
                            ) { Text("批量生成", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }

        // 4. Per-Season Episode Stepper List (Board 2 Right Phone: S01 · 24集  [-] 24 [+])
        if (!isEditing && mediaType == MediaType.TV_SHOW) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "各季集数微调（共 ${seasonEpisodeCounts.size} 季 · ${seasonEpisodeCounts.sum()} 集）",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(CardElevated)
                                .clickable {
                                    seasonEpisodeCounts.add(seasonEpisodeCounts.lastOrNull()?.coerceAtLeast(1) ?: 24)
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = BentoMint, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("加一季", style = MaterialTheme.typography.labelMedium, color = BentoMint)
                        }
                    }

                    seasonEpisodeCounts.forEachIndexed { idx, epCount ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CardDark)
                                .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "S%02d · %d集".format(idx + 1, epCount),
                                fontFamily = MonoFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )

                            // Stepper [- count +]
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CardElevated)
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "减1集",
                                    tint = TextPrimary,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable {
                                            if (epCount > 1) seasonEpisodeCounts[idx] = epCount - 1
                                        }
                                )
                                Text(
                                    text = epCount.toString(),
                                    fontFamily = MonoFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = AuraLime
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "加1集",
                                    tint = TextPrimary,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable {
                                            if (epCount < 500) seasonEpisodeCounts[idx] = epCount + 1
                                        }
                                )
                            }

                            if (seasonEpisodeCounts.size > 1) {
                                Spacer(Modifier.width(6.dp))
                                IconButton(
                                    onClick = { seasonEpisodeCounts.removeAt(idx) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "删除季", tint = TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Watch Status & Rating
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("状态与评分", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = if (rating > 0f) "★ %.1f / 10".format(rating) else "暂未评分",
                        fontFamily = MonoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = AuraGold
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(WatchStatus.entries) { status ->
                        val selected = watchStatus == status
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (selected) Color.White else CardDark)
                                .border(1.dp, if (selected) Color.White else BorderSubtle, CircleShape)
                                .clickable { watchStatus = status }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = status.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) InkDark else TextSecondary
                            )
                        }
                    }
                }
                Slider(
                    value = rating,
                    onValueChange = { rating = (it * 2).toInt() / 2f },
                    valueRange = 0f..10f,
                    steps = 19,
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = AuraLime)
                )
            }
        }

        // 6. 3D Nano Banana Mood Star Sticker Picker (Board 2 Right Phone!)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("3D 电波星标贴纸：", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NanoStarStyle.entries.forEach { star ->
                        val selected = moodTag == star.moodLabel
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(CardDark)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) star.accent else BorderSubtle,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable {
                                    moodTag = if (selected) "" else star.moodLabel
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp)
                        ) {
                            NanoStarBadgeImage(
                                style = star,
                                cornerRadius = 14.dp,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = star.moodLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) star.accent else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // 7. Crisp Full-Width White Confirm Pill ("确认收录")
        item {
            Button(
                enabled = title.isNotBlank(),
                onClick = {
                    if (isEditing && existing != null) {
                        onSaveEdit(
                            existing.item.copy(
                                title = title.trim(),
                                originalTitle = originalTitle.trim(),
                                watchStatus = watchStatus,
                                posterPath = posterPath,
                                releaseYear = yearText.toIntOrNull(),
                                rating = rating,
                                tags = tags.trim(),
                                moodTag = moodTag
                            )
                        )
                    } else {
                        onSaveNew(
                            title,
                            originalTitle,
                            mediaType,
                            watchStatus,
                            posterPath,
                            yearText.toIntOrNull(),
                            rating,
                            tags,
                            moodTag,
                            seasonEpisodeCounts.map { it.coerceAtLeast(1) },
                            tmdbId
                        )
                    }
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = InkDark,
                    disabledContainerColor = CardElevated,
                    disabledContentColor = TextMuted
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = if (isEditing) "保存修改" else "确认收录",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }

    if (showTmdbDialog) {
        TmdbSearchDialog(
            apiKey = tmdbApiKey,
            onDismiss = { showTmdbDialog = false },
            onSelected = { result, tvSeasonCounts ->
                title = result.title
                originalTitle = result.originalTitle
                mediaType = result.mediaType
                posterPath = result.posterUrl
                yearText = result.releaseYear?.toString() ?: ""
                tmdbId = result.id
                if (result.mediaType == MediaType.TV_SHOW && tvSeasonCounts.isNotEmpty()) {
                    seasonEpisodeCounts.clear()
                    seasonEpisodeCounts.addAll(tvSeasonCounts)
                }
                showTmdbDialog = false
            }
        )
    }
}

@Composable
private fun TmdbSearchDialog(
    apiKey: String,
    onDismiss: () -> Unit,
    onSelected: (TmdbSearchResult, List<Int>) -> Unit
) {
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var results by remember { mutableStateOf<List<TmdbSearchResult>>(emptyList()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = { Text("TMDB 搜索影片/剧集", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("输入中/英文片名", color = TextMuted) },
                        singleLine = true,
                        colors = entryFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        enabled = query.isNotBlank() && !isLoading,
                        onClick = {
                            scope.launch {
                                isLoading = true
                                errorMsg = null
                                runCatching { TmdbClient.searchMulti(apiKey, query) }
                                    .onSuccess { results = it }
                                    .onFailure { errorMsg = it.message ?: "搜索失败，请检查网络或 Key" }
                                isLoading = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = InkDark)
                    ) { Text("搜") }
                }

                if (isLoading) {
                    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AuraLime, modifier = Modifier.size(26.dp))
                    }
                }
                errorMsg?.let { Text(it, color = AuraCoral, style = MaterialTheme.typography.bodyMedium) }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(260.dp)
                ) {
                    items(results) { res ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CardElevated)
                                .clickable {
                                    scope.launch {
                                        isLoading = true
                                        val seasonCounts = if (res.mediaType == MediaType.TV_SHOW) {
                                            runCatching { TmdbClient.fetchTvSeasonEpisodeCounts(apiKey, res.id) }
                                                .getOrDefault(emptyList())
                                        } else emptyList()
                                        isLoading = false
                                        onSelected(res, seasonCounts)
                                    }
                                }
                                .padding(8.dp)
                        ) {
                            PosterImage(
                                posterPath = res.posterUrl,
                                title = res.title,
                                accentIndex = res.id,
                                cornerRadius = 8.dp,
                                modifier = Modifier.width(42.dp).height(60.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(res.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1)
                                Text(
                                    text = "${if (res.mediaType == MediaType.TV_SHOW) "剧集" else "电影"} · ${res.releaseYear ?: "未知年份"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("关闭", color = TextSecondary) }
        }
    )
}

@Composable
private fun entryFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Color.White,
    unfocusedBorderColor = BorderSubtle,
    focusedContainerColor = SurfaceDark,
    unfocusedContainerColor = SurfaceDark,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = Color.White,
    unfocusedLabelColor = TextSecondary
)
