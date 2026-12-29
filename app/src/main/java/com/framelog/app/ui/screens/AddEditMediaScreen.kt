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
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.framelog.app.data.MediaDetailData
import com.framelog.app.data.MediaStorageHelper
import com.framelog.app.data.TmdbClient
import com.framelog.app.data.TmdbSearchResult
import com.framelog.app.data.local.MediaItemEntity
import com.framelog.app.data.local.MediaType
import com.framelog.app.data.local.WatchStatus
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
import kotlinx.coroutines.launch

private val MoodOptions = listOf("神作", "上头", "治愈", "下饭", "烧脑", "emo")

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

    // Season configuration for new TV shows (e.g., 6 seasons x 24 eps)
    var quickSeasonCount by remember { mutableStateOf("1") }
    var quickEpisodePerSeason by remember { mutableStateOf("24") }
    val seasonEpisodeCounts = remember { mutableStateListOf(24) }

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

    // TMDB search dialog state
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回", tint = TextPrimary)
            }
            Text(
                text = if (isEditing) "编辑作品信息" else "添加到片单",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(Modifier.weight(1f))
            if (!isEditing && tmdbApiKey.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CardElevated)
                        .border(1.dp, AuraLime.copy(alpha = 0.5f), CircleShape)
                        .clickable { showTmdbDialog = true }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = AuraLime, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("TMDB搜剧", style = MaterialTheme.typography.labelMedium, color = AuraLime)
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            // Poster + Type row
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(138.dp)
                            .clickable {
                                posterPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                    ) {
                        PosterImage(
                            posterPath = posterPath,
                            title = title.ifBlank { "选海报" },
                            accentIndex = title.hashCode(),
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(AuraLime),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.AddPhotoAlternate,
                                contentDescription = "选海报",
                                tint = VoidBlack,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (!isEditing) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TypeChip(
                                    label = "剧集 / 番剧",
                                    selected = mediaType == MediaType.TV_SHOW,
                                    onClick = { mediaType = MediaType.TV_SHOW }
                                )
                                TypeChip(
                                    label = "电影",
                                    selected = mediaType == MediaType.MOVIE,
                                    onClick = { mediaType = MediaType.MOVIE }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("片名 *") },
                            singleLine = true,
                            colors = fieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = yearText,
                            onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                            label = { Text("年份（可选）") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = fieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Status Selector
            item {
                Text("观影状态", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(WatchStatus.entries) { status ->
                        val selected = watchStatus == status
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (selected) AuraLime else CardDark)
                                .border(1.dp, if (selected) AuraLime else BorderSubtle, CircleShape)
                                .clickable { watchStatus = status }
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

            // Season & Episode Configurator (for new TV shows)
            if (!isEditing && mediaType == MediaType.TV_SHOW) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(CardDark)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("季数与集数设置", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            text = "长剧可一键生成（如 6 季 × 24 集），也可以单独调整每一季的集数",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = quickSeasonCount,
                                onValueChange = { quickSeasonCount = it.filter(Char::isDigit).take(2) },
                                label = { Text("共几季") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = fieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = quickEpisodePerSeason,
                                onValueChange = { quickEpisodePerSeason = it.filter(Char::isDigit).take(3) },
                                label = { Text("每季集数") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = fieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AuraCoral)
                                    .clickable {
                                        val sCount = (quickSeasonCount.toIntOrNull() ?: 1).coerceIn(1, 30)
                                        val eCount = (quickEpisodePerSeason.toIntOrNull() ?: 24).coerceIn(1, 500)
                                        seasonEpisodeCounts.clear()
                                        repeat(sCount) { seasonEpisodeCounts.add(eCount) }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = VoidBlack, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("生成", style = MaterialTheme.typography.labelLarge, color = VoidBlack)
                                }
                            }
                        }

                        // Per-season individual adjustment
                        seasonEpisodeCounts.forEachIndexed { idx, epCount ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CardElevated)
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "S%02d · 第 %d 季".format(idx + 1, idx + 1),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AuraLime,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = epCount.toString(),
                                    onValueChange = { v ->
                                        val num = v.filter(Char::isDigit).toIntOrNull() ?: 0
                                        seasonEpisodeCounts[idx] = num.coerceIn(0, 500)
                                    },
                                    suffix = { Text("集", color = TextSecondary) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = fieldColors(),
                                    modifier = Modifier.width(104.dp)
                                )
                                if (seasonEpisodeCounts.size > 1) {
                                    IconButton(
                                        onClick = { seasonEpisodeCounts.removeAt(idx) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "移除", tint = TextMuted)
                                    }
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(CardElevated)
                                .clickable {
                                    seasonEpisodeCounts.add(seasonEpisodeCounts.lastOrNull()?.coerceAtLeast(1) ?: 24)
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = AuraLime, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("添加第 ${seasonEpisodeCounts.size + 1} 季", style = MaterialTheme.typography.labelMedium, color = AuraLime)
                        }
                    }
                }
            }

            // Rating & Mood
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(CardDark)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("评分", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (rating > 0f) "%.1f / 10".format(rating) else "暂不打分",
                            fontFamily = MonoFont,
                            fontWeight = FontWeight.Bold,
                            color = AuraGold
                        )
                    }
                    Slider(
                        value = rating,
                        onValueChange = { rating = (it * 2).toInt() / 2f },
                        valueRange = 0f..10f,
                        steps = 19,
                        colors = SliderDefaults.colors(thumbColor = AuraLime, activeTrackColor = AuraLime)
                    )
                    Text("情绪徽章", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MoodOptions) { mood ->
                            val selected = moodTag == mood
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (selected) AuraPink else CardElevated)
                                    .clickable { moodTag = if (selected) "" else mood }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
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
                        value = tags,
                        onValueChange = { tags = it },
                        label = { Text("自定义标签（逗号分隔，如：美剧,悬疑,二刷）") },
                        singleLine = true,
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Save Button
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
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AuraLime, contentColor = VoidBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = if (isEditing) "保存修改" else "加入片单",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black
                    )
                }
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
                    quickSeasonCount = tvSeasonCounts.size.toString()
                    quickEpisodePerSeason = (tvSeasonCounts.firstOrNull() ?: 12).toString()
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
                        colors = fieldColors(),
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
                        colors = ButtonDefaults.buttonColors(containerColor = AuraLime, contentColor = VoidBlack)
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
private fun TypeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) AuraLime else CardDark)
            .border(1.dp, if (selected) AuraLime else BorderSubtle, CircleShape)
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

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AuraLime,
    unfocusedBorderColor = BorderSubtle,
    focusedContainerColor = SurfaceDark,
    unfocusedContainerColor = SurfaceDark,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = AuraLime,
    unfocusedLabelColor = TextSecondary
)
