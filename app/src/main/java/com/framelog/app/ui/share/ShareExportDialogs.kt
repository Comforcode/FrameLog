package com.framelog.app.ui.share

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.framelog.app.data.MediaDetailData
import com.framelog.app.data.MediaStorageHelper
import com.framelog.app.data.ReplaySourceData
import com.framelog.app.ui.theme.AuraLime
import com.framelog.app.ui.theme.BentoMint
import com.framelog.app.ui.theme.CardDark
import com.framelog.app.ui.theme.CardElevated
import com.framelog.app.ui.theme.InkDark
import com.framelog.app.ui.theme.MonoFont
import com.framelog.app.ui.theme.TextMuted
import com.framelog.app.ui.theme.TextPrimary
import com.framelog.app.ui.theme.TextSecondary
import com.framelog.app.ui.theme.VoidBlack
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

/**
 * Screen 03 (Single-Work Mode):
 * Live 1080px 35mm Film Critique Poster Preview + Save to Gallery / Share Sheet.
 */
@Composable
fun SingleWorkShareDialog(
    detail: MediaDetailData,
    storageHelper: MediaStorageHelper,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val textNotes = remember(detail.notes) {
        detail.notes.filter { it.content.isNotBlank() }
    }
    val allStills = remember(detail.notes) {
        detail.notes.flatMap { storageHelper.parseImagePaths(it.imagePaths) }.distinct()
    }

    val selectedNoteIds = remember(detail.item.id) {
        mutableStateListOf<Long>().apply {
            textNotes.take(2).forEach { add(it.id) }
        }
    }
    var includeFilmStrip by remember { mutableStateOf(true) }
    var renderedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val chosenNotes = textNotes.filter { it.id in selectedNoteIds }
    val chosenStills = if (includeFilmStrip) allStills.take(3) else emptyList()

    LaunchedEffect(detail, chosenNotes, chosenStills) {
        renderedBitmap = ShareCardGenerator.renderSingleWorkFilmCard(
            context = context,
            detail = detail,
            selectedNotes = chosenNotes,
            stillPaths = chosenStills
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(VoidBlack)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "35mm 胶片评鉴卡导出",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "1080P 超清直出 · 《${detail.item.title}》",
                        fontSize = 11.sp,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "关闭", tint = TextPrimary)
                }
            }

            // Optional Note & Film Strip Toggle Row
            if (textNotes.size > 1 || allStills.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    if (allStills.isNotEmpty()) {
                        item {
                            val active = includeFilmStrip
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (active) AuraLime else CardDark)
                                    .border(1.dp, if (active) AuraLime else Color.White.copy(alpha = 0.12f), CircleShape)
                                    .clickable { includeFilmStrip = !includeFilmStrip }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (active) "35mm 胶片条 ✓" else "+ 显示胶片条",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) InkDark else TextSecondary
                                )
                            }
                        }
                    }

                    items(textNotes, key = { it.id }) { note ->
                        val picked = note.id in selectedNoteIds
                        val code = if (note.seasonNumber != null && note.episodeNumber != null) {
                            "S%02dE%02d ".format(note.seasonNumber, note.episodeNumber)
                        } else ""
                        val label = code + note.content.take(8)
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (picked) Color.White else CardDark)
                                .border(1.dp, if (picked) Color.White else Color.White.copy(alpha = 0.10f), CircleShape)
                                .clickable {
                                    if (picked) {
                                        selectedNoteIds.remove(note.id)
                                    } else if (selectedNoteIds.size < 3) {
                                        selectedNoteIds.add(note.id)
                                    } else {
                                        Toast.makeText(context, "最多精选 3 条随笔上墙", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .padding(horizontal = 11.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (picked) "✓ $label" else label,
                                fontSize = 11.sp,
                                fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium,
                                color = if (picked) InkDark else TextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Viewfinder Framed Scrollable Poster Preview
            PosterViewfinderFrame(
                bitmap = renderedBitmap,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            statusBanner?.let { msg ->
                Spacer(Modifier.height(8.dp))
                Text(
                    text = msg,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoMint,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            Spacer(Modifier.height(12.dp))

            // Bottom Save & Share Action Row
            ExportBottomActionRow(
                enabled = renderedBitmap != null && !isSaving,
                onSaveClick = {
                    val bmp = renderedBitmap ?: return@ExportBottomActionRow
                    isSaving = true
                    scope.launch {
                        val ok = ShareCardGenerator.saveBitmapToGallery(
                            context = context,
                            bitmap = bmp,
                            fileNamePrefix = "FrameLog_FilmCard"
                        )
                        isSaving = false
                        statusBanner = if (ok) "✓ 已保存高清长图到系统相册 (Pictures/FrameLog)" else "保存失败，请重试"
                    }
                },
                onShareClick = {
                    val bmp = renderedBitmap ?: return@ExportBottomActionRow
                    scope.launch {
                        ShareCardGenerator.shareBitmapExternally(
                            context = context,
                            bitmap = bmp,
                            fileNamePrefix = "FrameLog_FilmCard"
                        )
                    }
                }
            )
        }
    }
}

/**
 * Screen 03 (Monthly / Annual / Archive Aurora Replay Mode):
 * Live 1080px Aurora Replay Poster Preview with Period & Medium Switchers.
 */
@Composable
fun AuroraReplayShareDialog(
    source: ReplaySourceData,
    initialMediumFilter: ReplayMediumFilter = ReplayMediumFilter.ALL,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val nowDate = remember { LocalDate.now() }
    val smartInitialYear = remember(source) {
        val curY = nowDate.year
        val curPrefix = "%04d".format(curY)
        val prevPrefix = "%04d".format(curY - 1)
        val hasCur = source.episodes.any { it.watchedDate?.startsWith(curPrefix) == true } ||
            source.items.any { it.completedDate?.startsWith(curPrefix) == true }
        val hasPrev = source.episodes.any { it.watchedDate?.startsWith(prevPrefix) == true } ||
            source.items.any { it.completedDate?.startsWith(prevPrefix) == true }
        if (!hasCur && hasPrev) curY - 1 else curY
    }
    val smartInitialMonth = remember(source) {
        val curM = YearMonth.from(nowDate)
        val prevM = curM.minusMonths(1)
        val hasCur = source.episodes.any { it.watchedDate?.startsWith(curM.toString()) == true } ||
            source.items.any { it.completedDate?.startsWith(curM.toString()) == true }
        val hasPrev = source.episodes.any { it.watchedDate?.startsWith(prevM.toString()) == true } ||
            source.items.any { it.completedDate?.startsWith(prevM.toString()) == true }
        if (!hasCur && hasPrev) prevM else curM
    }

    var periodMode by remember { mutableStateOf(ReplayPeriodMode.YEAR) }
    var selectedYear by remember(smartInitialYear) { mutableIntStateOf(smartInitialYear) }
    var selectedMonth by remember(smartInitialMonth) { mutableStateOf(smartInitialMonth) }
    var mediumFilter by remember { mutableStateOf(initialMediumFilter) }

    var renderedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val summary = remember(source, periodMode, selectedYear, selectedMonth, mediumFilter) {
        ShareCardGenerator.computeReplaySummary(
            source = source,
            periodMode = periodMode,
            year = selectedYear,
            yearMonth = selectedMonth,
            mediumFilter = mediumFilter
        )
    }

    LaunchedEffect(summary) {
        renderedBitmap = ShareCardGenerator.renderAuroraReplayCard(
            context = context,
            summary = summary
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(VoidBlack)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            // Top Title + Close
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "极光观影报告预览",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "1080P 超清长图 · 支持任意年份 / 月份 / 全馆藏",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "关闭", tint = TextPrimary)
                }
            }

            Spacer(Modifier.height(8.dp))

            // Top Segmented Switcher matching Nano Banana Screen 03 ([ 年度报告 ] [ 本月小结 ] [ 全馆藏 ])
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Color(0xFF14141C))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    ReplayPeriodMode.YEAR to "年度报告",
                    ReplayPeriodMode.MONTH to "月度小结",
                    ReplayPeriodMode.ALL_TIME to "全馆藏(含不记日期)"
                ).forEach { (mode, title) ->
                    val sel = periodMode == mode
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (sel) Color.White else Color.Transparent)
                            .clickable { periodMode = mode }
                            .padding(vertical = 7.dp, horizontal = 4.dp)
                    ) {
                        Text(
                            text = title,
                            fontSize = 11.sp,
                            fontWeight = if (sel) FontWeight.Black else FontWeight.SemiBold,
                            color = if (sel) InkDark else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Period Stepper + Medium Filter Pills Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (periodMode != ReplayPeriodMode.ALL_TIME) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CardDark)
                            .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "上一期",
                            tint = TextPrimary,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .clickable {
                                    if (periodMode == ReplayPeriodMode.YEAR) selectedYear--
                                    else selectedMonth = selectedMonth.minusMonths(1)
                                }
                        )
                        Text(
                            text = if (periodMode == ReplayPeriodMode.YEAR) "$selectedYear 年" else selectedMonth.toString(),
                            fontFamily = MonoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = AuraLime,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "下一期",
                            tint = TextPrimary,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .clickable {
                                    if (periodMode == ReplayPeriodMode.YEAR) selectedYear++
                                    else selectedMonth = selectedMonth.plusMonths(1)
                                }
                        )
                    }
                } else {
                    Text(
                        text = "汇总片单全部作品",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        ReplayMediumFilter.ALL to "全部",
                        ReplayMediumFilter.TV_ONLY to "剧集",
                        ReplayMediumFilter.MOVIE_ONLY to "电影"
                    ).forEach { (flt, lbl) ->
                        val sel = mediumFilter == flt
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (sel) AuraLime else CardDark)
                                .border(1.dp, if (sel) AuraLime else Color.White.copy(alpha = 0.10f), CircleShape)
                                .clickable { mediumFilter = flt }
                                .padding(horizontal = 11.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = lbl,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (sel) InkDark else TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Viewfinder Framed Poster Preview
            PosterViewfinderFrame(
                bitmap = renderedBitmap,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            statusBanner?.let { msg ->
                Spacer(Modifier.height(8.dp))
                Text(
                    text = msg,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoMint,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            Spacer(Modifier.height(12.dp))

            // Bottom Save & Share Action Row
            ExportBottomActionRow(
                enabled = renderedBitmap != null && !isSaving,
                onSaveClick = {
                    val bmp = renderedBitmap ?: return@ExportBottomActionRow
                    isSaving = true
                    scope.launch {
                        val ok = ShareCardGenerator.saveBitmapToGallery(
                            context = context,
                            bitmap = bmp,
                            fileNamePrefix = "FrameLog_Replay"
                        )
                        isSaving = false
                        statusBanner = if (ok) "✓ 已保存高清长图到系统相册 (Pictures/FrameLog)" else "保存失败，请重试"
                    }
                },
                onShareClick = {
                    val bmp = renderedBitmap ?: return@ExportBottomActionRow
                    scope.launch {
                        ShareCardGenerator.shareBitmapExternally(
                            context = context,
                            bitmap = bmp,
                            fileNamePrefix = "FrameLog_Replay"
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun PosterViewfinderFrame(
    bitmap: Bitmap?,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .padding(horizontal = 6.dp)
    ) {
        // 4 Architectural Viewfinder Corner Brackets (matching Screen 03 of Nano Banana render!)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val len = 18.dp.toPx()
            val sw = 1.6.dp.toPx()
            val col = Color.White.copy(alpha = 0.42f)
            val w = size.width
            val h = size.height

            // Top-Left
            drawLine(col, Offset(0f, 0f), Offset(len, 0f), sw)
            drawLine(col, Offset(0f, 0f), Offset(0f, len), sw)
            // Top-Right
            drawLine(col, Offset(w - len, 0f), Offset(w, 0f), sw)
            drawLine(col, Offset(w, 0f), Offset(w, len), sw)
            // Bottom-Left
            drawLine(col, Offset(0f, h - len), Offset(0f, h), sw)
            drawLine(col, Offset(0f, h), Offset(len, h), sw)
            // Bottom-Right
            drawLine(col, Offset(w - len, h), Offset(w, h), sw)
            drawLine(col, Offset(w, h - len), Offset(w, h), sw)
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF0C0C12))
                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(22.dp))
        ) {
            if (bitmap != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "海报预览",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                    )
                }
            } else {
                CircularProgressIndicator(color = AuraLime, modifier = Modifier.size(32.dp))
            }
        }
    }
}

@Composable
private fun ExportBottomActionRow(
    enabled: Boolean,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        // Primary White Pill: 保存高清长图到相册
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .weight(1.45f)
                .height(50.dp)
                .clip(CircleShape)
                .background(if (enabled) Color.White else CardElevated)
                .clickable(enabled = enabled) { onSaveClick() }
                .padding(horizontal = 14.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Download,
                contentDescription = null,
                tint = if (enabled) InkDark else TextMuted,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "保存高清长图到相册",
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = if (enabled) InkDark else TextMuted,
                maxLines = 1
            )
        }

        // Secondary Dark Pill: 分享给好友
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .clip(CircleShape)
                .background(CardDark)
                .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                .clickable(enabled = enabled) { onShareClick() }
                .padding(horizontal = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Share,
                contentDescription = null,
                tint = if (enabled) TextPrimary else TextMuted,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "分享给好友",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (enabled) TextPrimary else TextMuted,
                maxLines = 1
            )
        }
    }
}
