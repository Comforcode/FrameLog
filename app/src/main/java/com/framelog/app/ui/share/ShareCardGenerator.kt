package com.framelog.app.ui.share

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.framelog.app.data.MediaDetailData
import com.framelog.app.data.ReplaySourceData
import com.framelog.app.data.SpectrumSlice
import com.framelog.app.data.local.DiaryNoteEntity
import com.framelog.app.data.local.MediaItemEntity
import com.framelog.app.data.local.MediaType
import com.framelog.app.data.local.WatchStatus
import com.framelog.app.ui.components.NanoStarStyle
import com.framelog.app.ui.components.buildRawSeasonStarBitmaps
import com.framelog.app.ui.components.loadSeasonStarBaseAssets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

enum class ReplayPeriodMode {
    YEAR,
    MONTH,
    ALL_TIME
}

enum class ReplayMediumFilter {
    ALL,
    TV_ONLY,
    MOVIE_ONLY
}

data class ReplayPosterItem(
    val title: String,
    val posterPath: String,
    val rating: Float,
    val moodTag: String,
    val accentIndex: Int
)

data class ReplayReportSummary(
    val periodHeadline: String,
    val dominantSlice: SpectrumSlice,
    val slices: List<SpectrumSlice>,
    val personalInsight: String,
    val episodesWatched: Int,
    val moviesWatched: Int,
    val notesCount: Int,
    val bestDayEpisodes: Int,
    val totalStarsLit: Int,
    val topWorks: List<ReplayPosterItem>,
    val hasRealMoods: Boolean
)

object ShareCardGenerator {

    private val WeekdayNames = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")

    fun computeReplaySummary(
        source: ReplaySourceData,
        periodMode: ReplayPeriodMode,
        year: Int,
        yearMonth: YearMonth,
        mediumFilter: ReplayMediumFilter
    ): ReplayReportSummary {
        val prefix: String? = when (periodMode) {
            ReplayPeriodMode.YEAR -> "%04d".format(year)
            ReplayPeriodMode.MONTH -> yearMonth.toString() // YYYY-MM
            ReplayPeriodMode.ALL_TIME -> null
        }

        val filteredItems = source.items.filter { item ->
            when (mediumFilter) {
                ReplayMediumFilter.ALL -> true
                ReplayMediumFilter.TV_ONLY -> item.mediaType == MediaType.TV_SHOW
                ReplayMediumFilter.MOVIE_ONLY -> item.mediaType == MediaType.MOVIE
            }
        }
        val itemMap = filteredItems.associateBy { it.id }

        // Episodes watched in period
        val watchedEpsInPeriod = source.episodes.filter { ep ->
            ep.isWatched && ep.mediaId in itemMap &&
                (prefix == null || ep.watchedDate?.startsWith(prefix) == true)
        }

        // Movies completed in period
        val moviesInPeriod = filteredItems.filter { item ->
            item.mediaType == MediaType.MOVIE &&
                item.watchStatus == WatchStatus.COMPLETED &&
                (prefix == null || item.completedDate?.startsWith(prefix) == true)
        }

        // Notes written in period
        val notesInPeriod = source.notes.filter { note ->
            note.mediaId in itemMap &&
                (prefix == null || note.noteDate.startsWith(prefix))
        }

        // Active media IDs touched in this period (via episode watch, movie completion, note, or created/updated in period)
        val activeMediaIds = buildSet {
            if (prefix == null) {
                addAll(itemMap.keys)
            } else {
                watchedEpsInPeriod.forEach { add(it.mediaId) }
                moviesInPeriod.forEach { add(it.id) }
                notesInPeriod.forEach { add(it.mediaId) }
                filteredItems.forEach { item ->
                    val createdDate = runCatching {
                        java.time.Instant.ofEpochMilli(item.createdAt)
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate()
                            .toString()
                    }.getOrNull()
                    if (createdDate?.startsWith(prefix) == true) add(item.id)
                }
            }
        }
        val activeItems = activeMediaIds.mapNotNull { itemMap[it] }

        fun resolveItemMood(item: MediaItemEntity): String {
            if (item.moodTag.isNotBlank()) return item.moodTag
            if (item.tags.isNotBlank()) {
                item.tags.split(',', '，', ' ', '、', '/', '|')
                    .map { it.trim() }
                    .firstOrNull { NanoStarStyle.fromMood(it) != null }
                    ?.let { return it }
            }
            return ""
        }

        // Collect relevant mood stars for this period & medium filter
        val workMoods = activeItems.mapNotNull { resolveItemMood(it).takeIf(String::isNotBlank) }
        val seasonMoods = if (mediumFilter == ReplayMediumFilter.MOVIE_ONLY) {
            emptyList()
        } else {
            val activeSeasons = if (prefix == null) {
                source.seasons.filter { it.mediaId in itemMap && it.moodTag.isNotBlank() }
            } else {
                val watchedSeasonPairs = watchedEpsInPeriod.map { it.mediaId to it.seasonNumber }.toSet()
                source.seasons.filter { s ->
                    s.moodTag.isNotBlank() && s.mediaId in activeMediaIds &&
                        ((s.mediaId to s.seasonNumber) in watchedSeasonPairs || watchedSeasonPairs.none { it.first == s.mediaId })
                }
            }
            activeSeasons.map { it.moodTag }
        }
        val epMoods = if (mediumFilter == ReplayMediumFilter.MOVIE_ONLY) {
            emptyList()
        } else {
            source.episodes.filter { ep ->
                ep.moodTag.isNotBlank() && ep.mediaId in itemMap &&
                    (prefix == null || ep.watchedDate?.startsWith(prefix) == true ||
                        (ep.watchedDate == null && ep.mediaId in activeMediaIds))
            }.map { it.moodTag }
        }

        // Primary slices prefer whole-work moods (1 work = 1 vote), supplemented by season/ep stars if no whole-work stars lit yet
        val primaryPool = workMoods.ifEmpty { seasonMoods + epMoods }
        val totalStarsLit = workMoods.size + seasonMoods.size + epMoods.size
        val hasRealMoods = primaryPool.isNotEmpty()

        val slices = if (hasRealMoods) {
            val entries = primaryPool.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(5)
            val sum = entries.sumOf { it.value }.coerceAtLeast(1)
            val pcts = entries.map { (it.value * 100f / sum).toInt() }.toMutableList()
            val diff = 100 - pcts.sum()
            if (pcts.isNotEmpty()) pcts[0] = (pcts[0] + diff).coerceAtLeast(1)
            entries.mapIndexed { idx, e ->
                SpectrumSlice(
                    label = e.key,
                    percent = pcts[idx],
                    colorHex = NanoStarStyle.fromMood(e.key)?.colorHex ?: 0xFF62D8FF
                )
            }
        } else if (activeItems.isNotEmpty()) {
            val pairs = listOf(
                Triple("已看", activeItems.count { it.watchStatus == WatchStatus.COMPLETED }, 0xFF62D8FF),
                Triple("在看", activeItems.count { it.watchStatus == WatchStatus.WATCHING }, 0xFFFF9A3C),
                Triple("想看", activeItems.count { it.watchStatus == WatchStatus.PLAN_TO_WATCH }, 0xFFC77DFF)
            ).filter { it.second > 0 }
            val sum = pairs.sumOf { it.second }.coerceAtLeast(1)
            val pcts = pairs.map { (it.second * 100f / sum).toInt() }.toMutableList()
            val diff = 100 - pcts.sum()
            if (pcts.isNotEmpty()) pcts[0] = (pcts[0] + diff).coerceAtLeast(1)
            pairs.mapIndexed { i, t -> SpectrumSlice(t.first, pcts[i], t.third) }
        } else {
            listOf(
                SpectrumSlice("神作", 58, 0xFF62D8FF),
                SpectrumSlice("上头", 25, 0xFFFF9A3C),
                SpectrumSlice("治愈", 17, 0xFFC77DFF)
            )
        }

        // Compute authentic personal insight subtitle
        val allDates = watchedEpsInPeriod.mapNotNull { it.watchedDate } +
            moviesInPeriod.mapNotNull { it.completedDate }
        val bestDay = allDates.groupingBy { it }.eachCount().values.maxOrNull() ?: 0

        val weekdayCounts = IntArray(7)
        allDates.forEach { ds ->
            runCatching { LocalDate.parse(ds) }.getOrNull()?.let { d ->
                weekdayCounts[(d.dayOfWeek.value - 1).coerceIn(0, 6)]++
            }
        }
        val favDayIdx = weekdayCounts.indices.maxByOrNull { weekdayCounts[it] } ?: 5
        val hasDatedLogs = weekdayCounts.any { it > 0 }

        val insight = when {
            hasDatedLogs && totalStarsLit > 0 ->
                "最常在${WeekdayNames[favDayIdx]}观影 · 累计点亮 $totalStarsLit 颗情绪星标"
            hasDatedLogs ->
                "最常在${WeekdayNames[favDayIdx]}观影 · 收录 ${activeItems.size} 部心水作品"
            activeItems.isNotEmpty() ->
                "私人片单共收录 ${activeItems.size} 部作品 · 点亮 $totalStarsLit 颗星标"
            else ->
                "私人影像档案馆 · 记录每一帧心动时刻"
        }

        // Top 4 rated / starred posters for the Fanned Poker Stack
        val candidateWorks = (activeItems.ifEmpty { filteredItems })
            .sortedWith(
                compareByDescending<MediaItemEntity> { it.rating }
                    .thenByDescending { resolveItemMood(it).isNotBlank() }
                    .thenByDescending { it.posterPath.isNotBlank() }
                    .thenByDescending { it.updatedAt }
            )
            .take(4)
            .map { m ->
                ReplayPosterItem(
                    title = m.title,
                    posterPath = m.posterPath,
                    rating = m.rating,
                    moodTag = resolveItemMood(m),
                    accentIndex = m.accentColorIndex
                )
            }

        val mediumSuffix = when (mediumFilter) {
            ReplayMediumFilter.ALL -> ""
            ReplayMediumFilter.TV_ONLY -> " · 剧集篇"
            ReplayMediumFilter.MOVIE_ONLY -> " · 电影篇"
        }
        val headline = when (periodMode) {
            ReplayPeriodMode.YEAR -> "$year REPLAY · 年度观影报告$mediumSuffix"
            ReplayPeriodMode.MONTH -> "%04d.%02d REPLAY · 月度观影小结$mediumSuffix".format(yearMonth.year, yearMonth.monthValue)
            ReplayPeriodMode.ALL_TIME -> "ARCHIVE REPLAY · 全馆藏观影报告$mediumSuffix"
        }

        return ReplayReportSummary(
            periodHeadline = headline,
            dominantSlice = slices.first(),
            slices = slices,
            personalInsight = insight,
            episodesWatched = watchedEpsInPeriod.size,
            moviesWatched = moviesInPeriod.size,
            notesCount = notesInPeriod.size,
            bestDayEpisodes = bestDay,
            totalStarsLit = totalStarsLit,
            topWorks = candidateWorks,
            hasRealMoods = hasRealMoods
        )
    }

    /**
     * Renders Card 01: Single-Work 35mm Film Critique Poster at crisp 1080px width!
     */
    suspend fun renderSingleWorkFilmCard(
        context: Context,
        detail: MediaDetailData,
        selectedNotes: List<DiaryNoteEntity>,
        stillPaths: List<String>
    ): Bitmap = withContext(Dispatchers.Default) {
        val W = 1080
        val pad = 48f
        val innerW = W - pad * 2f

        val item = detail.item
        val posterBmp = loadBitmapAny(context, item.posterPath, reqSize = 960)
        val loadedStills = stillPaths.take(3).mapNotNull { loadBitmapAny(context, it, reqSize = 520) }

        // Prepare mood slices for 3D star badge on the poster
        val starSlices: List<SpectrumSlice> = when {
            item.moodTag.isNotBlank() -> {
                val c = NanoStarStyle.fromMood(item.moodTag)?.colorHex ?: 0xFF62D8FF
                listOf(SpectrumSlice(item.moodTag, 100, c))
            }
            detail.seasons.any { it.moodTag.isNotBlank() } || detail.episodeMoodMap.isNotEmpty() -> {
                val pool = detail.seasons.mapNotNull { it.moodTag.takeIf(String::isNotBlank) } +
                    detail.episodeMoodMap.values.filter { it.isNotBlank() }
                val grouped = pool.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(3)
                val sum = grouped.sumOf { it.value }.coerceAtLeast(1)
                grouped.map { e ->
                    SpectrumSlice(
                        label = e.key,
                        percent = ((e.value * 100f) / sum).toInt().coerceAtLeast(1),
                        colorHex = NanoStarStyle.fromMood(e.key)?.colorHex ?: 0xFF62D8FF
                    )
                }
            }
            else -> emptyList()
        }
        val starBadgeLabel = starSlices.firstOrNull()?.label ?: ""
        val accentInt = ((starSlices.firstOrNull()?.colorHex ?: 0xFFE2F868L) or 0xFF000000L).toInt()

        // Measure editorial text layouts before allocating exact canvas height!
        val quoteTextWidth = (innerW - 56f).toInt()
        val noteHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF6F6F8.toInt()
            textSize = 31f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val noteBodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFB8B8C8.toInt()
            textSize = 27f
            typeface = Typeface.DEFAULT
        }

        data class PreparedBlock(
            val headlineLayout: StaticLayout?,
            val bodyLayout: StaticLayout?
        )

        val blocks = mutableListOf<PreparedBlock>()
        selectedNotes.take(3).forEach { n ->
            if (n.content.isBlank()) return@forEach
            val code = when {
                n.seasonNumber != null && n.episodeNumber != null -> "S%02dE%02d".format(n.seasonNumber, n.episodeNumber)
                n.seasonNumber != null -> "S%02d".format(n.seasonNumber)
                else -> n.noteDate
            }
            val epMood = if (n.seasonNumber != null && n.episodeNumber != null) {
                detail.episodeMoodMap[n.seasonNumber to n.episodeNumber]?.takeIf { it.isNotBlank() }
            } else null
            val prefix = if (epMood != null) "$code ✦ $epMood — " else "$code — "
            val lines = n.content.trim()
            val fullHead = prefix + lines.lineSequence().first().take(42)
            val rest = if (lines.length > lines.lineSequence().first().take(42).length) {
                lines.drop(lines.lineSequence().first().take(42).length).trim()
            } else ""

            val hl = buildStaticLayout(fullHead, noteHeaderPaint, quoteTextWidth)
            val bl = if (rest.isNotBlank()) buildStaticLayout(rest, noteBodyPaint, quoteTextWidth) else null
            blocks.add(PreparedBlock(hl, bl))
        }

        if (item.overallReview.isNotBlank()) {
            val reviewHead = if (blocks.isEmpty()) "总评 — ${item.title}" else null
            val hl = reviewHead?.let { buildStaticLayout(it, noteHeaderPaint, quoteTextWidth) }
            val bl = buildStaticLayout(item.overallReview.trim(), noteBodyPaint, quoteTextWidth)
            blocks.add(PreparedBlock(hl, bl))
        }

        if (blocks.isEmpty()) {
            val fallbackHead = buildStaticLayout(
                "${item.watchStatus.label} · 私人观影档案收录",
                noteHeaderPaint,
                quoteTextWidth
            )
            val fallbackSub = if (item.tags.isNotBlank()) {
                buildStaticLayout("印象标签：${item.tags}", noteBodyPaint, quoteTextWidth)
            } else null
            blocks.add(PreparedBlock(fallbackHead, fallbackSub))
        }

        val heroH = 760f
        var quotesH = 0f
        blocks.forEachIndexed { i, b ->
            if (i > 0) quotesH += 28f
            quotesH += (b.headlineLayout?.height ?: 0)
            if (b.headlineLayout != null && b.bodyLayout != null) quotesH += 12f
            quotesH += (b.bodyLayout?.height ?: 0)
        }
        val filmStripH = if (loadedStills.isNotEmpty()) 336f else 0f
        val footerH = 112f

        val totalH = (pad + heroH + 44f + quotesH + (if (filmStripH > 0f) 46f + filmStripH else 0f) + footerH + 24f).toInt()
        val bmp = Bitmap.createBitmap(W, totalH, Bitmap.Config.ARGB_8888)
        val cv = Canvas(bmp)

        // Outer obsidian background + hairline card border
        cv.drawColor(0xFF09090D.toInt())
        val outerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = 0x22FFFFFF
        }
        cv.drawRoundRect(RectF(18f, 18f, W - 18f, totalH - 18f), 54f, 54f, outerBorderPaint)

        // 1. Hero Poster Frame
        val heroRect = RectF(pad, pad, W - pad, pad + heroH)
        cv.save()
        val heroClip = Path().apply { addRoundRect(heroRect, 44f, 44f, Path.Direction.CW) }
        cv.clipPath(heroClip)

        if (posterBmp != null) {
            drawCenterCropBitmap(cv, posterBmp, heroRect)
        } else {
            val fallbackGrad = LinearGradient(
                heroRect.left, heroRect.top, heroRect.right, heroRect.bottom,
                intArrayOf(0xFF28203E.toInt(), 0xFF56254E.toInt(), 0xFF14131D.toInt()),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
            cv.drawRect(heroRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = fallbackGrad })
        }

        // Smooth cinema gradient scrim over poster bottom
        val scrimGrad = LinearGradient(
            0f, heroRect.top, 0f, heroRect.bottom,
            intArrayOf(0x1809090D, 0x1009090D, 0xB809090D.toInt(), 0xF209090D.toInt()),
            floatArrayOf(0f, 0.42f, 0.76f, 1f),
            Shader.TileMode.CLAMP
        )
        cv.drawRect(heroRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = scrimGrad })
        cv.restore()

        // Subtle inner border around poster frame
        cv.drawRoundRect(
            heroRect, 44f, 44f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = 0x26FFFFFF
            }
        )

        // Title, subtitle & rating/progress pills inside bottom-left of Hero
        val textMaxLeftW = if (starSlices.isNotEmpty()) innerW - 250f else innerW - 72f
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val titleLayout = buildStaticLayout(item.title, titlePaint, textMaxLeftW.toInt())

        val subParts = buildList {
            if (item.originalTitle.isNotBlank() && item.originalTitle != item.title) add(item.originalTitle)
            if (item.mediaType == MediaType.TV_SHOW && detail.seasons.isNotEmpty()) {
                if (detail.seasons.size == 1) add("S01")
                else add("S01-S%02d".format(detail.seasons.maxOf { it.seasonNumber }))
            }
            item.releaseYear?.let { add(it.toString()) }
        }
        val subtitleText = subParts.joinToString(" · ")

        val pillBottomY = heroRect.bottom - 38f
        val pillH = 50f
        val pillTopY = pillBottomY - pillH
        var pillX = heroRect.left + 36f

        if (item.rating > 0f) {
            val scoreStr = "★ %.1f".format(Locale.US, item.rating)
            val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFC857.toInt()
                textSize = 25f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            val sw = sp.measureText(scoreStr) + 42f
            val r = RectF(pillX, pillTopY, pillX + sw, pillBottomY)
            cv.drawRoundRect(r, 25f, 25f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x883A2810.toInt() })
            cv.drawRoundRect(r, 25f, 25f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = 1.5f; color = 0x66FFC857
            })
            val ty = r.centerY() - (sp.descent() + sp.ascent()) / 2f
            cv.drawText(scoreStr, r.left + 21f, ty, sp)
            pillX += sw + 14f
        }

        val progStr = if (item.mediaType == MediaType.TV_SHOW) {
            val totalEps = detail.seasons.sumOf { it.episodeCount }
            val watchedEps = detail.watchedMap.size
            if (totalEps > 0 && watchedEps >= totalEps) "${detail.seasons.size}季 · ${totalEps}集已看完"
            else "${detail.seasons.size}季 · 已看${watchedEps}/${totalEps}集"
        } else {
            if (item.completedDate != null) "${item.watchStatus.label} · ${item.completedDate}"
            else "电影 · ${item.watchStatus.label}"
        }
        val pp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFE6E6F0.toInt()
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val pw = pp.measureText(progStr) + 44f
        val pr = RectF(pillX, pillTopY, pillX + pw, pillBottomY)
        cv.drawRoundRect(pr, 25f, 25f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x7A1C1C26 })
        cv.drawRoundRect(pr, 25f, 25f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 1.5f; color = 0x30FFFFFF
        })
        cv.drawText(progStr, pr.left + 22f, pr.centerY() - (pp.descent() + pp.ascent()) / 2f, pp)

        var textBottomCursor = pillTopY - 18f
        if (subtitleText.isNotBlank()) {
            val subP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xCCDFE0EC.toInt()
                textSize = 27f
                typeface = Typeface.DEFAULT
            }
            cv.drawText(subtitleText, heroRect.left + 36f, textBottomCursor - 4f, subP)
            textBottomCursor -= 40f
        }

        cv.save()
        cv.translate(heroRect.left + 36f, textBottomCursor - titleLayout.height)
        titleLayout.draw(cv)
        cv.restore()

        // 3D Matte-Frosted Star Badge floating at bottom-right of Hero!
        if (starSlices.isNotEmpty()) {
            val baseAssets = loadSeasonStarBaseAssets(context)
            val starRaw = buildRawSeasonStarBitmaps(baseAssets, starSlices)
            val starCx = heroRect.right - 112f
            val starCy = heroRect.bottom - 108f
            val glowHalf = 115f
            val starHalf = 84f
            cv.drawBitmap(
                starRaw.glowBitmap,
                null,
                RectF(starCx - glowHalf, starCy - glowHalf, starCx + glowHalf, starCy + glowHalf),
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = 155 }
            )
            cv.drawBitmap(
                starRaw.starBitmap,
                null,
                RectF(starCx - starHalf, starCy - starHalf, starCx + starHalf, starCy + starHalf),
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            )
            if (starBadgeLabel.isNotBlank()) {
                val lp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFFFFFFF.toInt()
                    textSize = 25f
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    setShadowLayer(8f, 0f, 2f, 0xCC000000.toInt())
                }
                cv.drawText(starBadgeLabel, starCx, starCy + 9f, lp)
            }
        }

        // 2. Editorial Quote / Notes Section with left vertical accent bar
        var cursorY = heroRect.bottom + 44f
        val barTop = cursorY + 4f
        val barBottom = cursorY + quotesH - 4f
        cv.drawRoundRect(
            RectF(pad + 6f, barTop, pad + 12f, barBottom),
            3f, 3f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentInt }
        )

        val quoteX = pad + 36f
        blocks.forEachIndexed { idx, b ->
            if (idx > 0) cursorY += 28f
            b.headlineLayout?.let { hl ->
                cv.save()
                cv.translate(quoteX, cursorY)
                hl.draw(cv)
                cv.restore()
                cursorY += hl.height
            }
            if (b.headlineLayout != null && b.bodyLayout != null) cursorY += 12f
            b.bodyLayout?.let { bl ->
                cv.save()
                cv.translate(quoteX, cursorY)
                bl.draw(cv)
                cv.restore()
                cursorY += bl.height
            }
        }

        // 3. Authentic 35mm Kodak Perforated Contact Strip (when stills exist!)
        if (loadedStills.isNotEmpty()) {
            cursorY += 46f
            val stripRect = RectF(0f, cursorY, W.toFloat(), cursorY + filmStripH)
            cv.drawRect(stripRect, Paint().apply { color = 0xFF14110E.toInt() })

            val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFD99B4E.toInt()
                textSize = 18f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            cv.drawText("35MM  ·  24FPS  ·  FRAMELOG     KODAK 5219", pad, stripRect.top + 24f, edgePaint)
            cv.drawText("31                32                33", pad + 110f, stripRect.bottom - 12f, edgePaint)

            // Sprocket holes (top & bottom rows)
            val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF070709.toInt() }
            val holeRim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = 1f; color = 0x33D99B4E
            }
            var hx = 24f
            while (hx + 24f < W) {
                val topHole = RectF(hx, stripRect.top + 34f, hx + 22f, stripRect.top + 50f)
                val botHole = RectF(hx, stripRect.bottom - 52f, hx + 22f, stripRect.bottom - 36f)
                cv.drawRoundRect(topHole, 4f, 4f, holePaint)
                cv.drawRoundRect(topHole, 4f, 4f, holeRim)
                cv.drawRoundRect(botHole, 4f, 4f, holePaint)
                cv.drawRoundRect(botHole, 4f, 4f, holeRim)
                hx += 42f
            }

            // Still frames
            val frameTop = stripRect.top + 62f
            val frameBottom = stripRect.bottom - 64f
            val gap = 16f
            val count = loadedStills.size
            val frameW = (W - pad * 2f - gap * (count - 1)) / count.toFloat()
            loadedStills.forEachIndexed { idx, sBmp ->
                val fl = pad + idx * (frameW + gap)
                val fr = RectF(fl, frameTop, fl + frameW, frameBottom)
                cv.save()
                val fp = Path().apply { addRoundRect(fr, 8f, 8f, Path.Direction.CW) }
                cv.clipPath(fp)
                drawCenterCropBitmap(cv, sBmp, fr)
                cv.restore()
                cv.drawRoundRect(fr, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE; strokeWidth = 1.5f; color = 0x33FFFFFF
                })
            }
            cursorY = stripRect.bottom
        }

        // 4. Museum Colophon Footer
        val lineY = cursorY + 46f
        cv.drawLine(
            pad, lineY, W - pad, lineY,
            Paint().apply { strokeWidth = 1.5f; color = 0x1AFFFFFF }
        )
        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x78A2A2B4
            textSize = 21f
            letterSpacing = 0.14f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val yr = LocalDate.now().year
        cv.drawText("FRAMELOG ARCHIVE  ·  $yr EDITION", W * 0.5f, lineY + 44f, footPaint)

        bmp
    }

    /**
     * Renders Card 02: Monthly / Annual Aurora Replay Poster at crisp 1080px width!
     * Matches Center Panel of Nano Banana UI Board:
     * - Top Full-Bleed p2 Aura Mesh + Swiss Crosshairs + Giant Dominant %
     * - Middle Dual Bento Tiles (Left: Version A 3D Proportional Star; Right: Milestones)
     * - Bottom Fanned Poker-Card Top Works Showcase
     */
    suspend fun renderAuroraReplayCard(
        context: Context,
        summary: ReplayReportSummary
    ): Bitmap = withContext(Dispatchers.Default) {
        val W = 1080
        val pad = 48f
        val innerW = W - pad * 2f

        val loadedPosters = summary.topWorks.map { w ->
            w to loadBitmapAny(context, w.posterPath, reqSize = 480)
        }

        val heroH = 490f
        val bentoH = 472f
        val hasPokerSection = summary.topWorks.isNotEmpty()
        val pokerH = if (hasPokerSection) 456f else 0f
        val footerH = 106f

        val totalH = (pad + heroH + 28f + bentoH + (if (hasPokerSection) 28f + pokerH else 0f) + footerH + 24f).toInt()
        val bmp = Bitmap.createBitmap(W, totalH, Bitmap.Config.ARGB_8888)
        val cv = Canvas(bmp)

        cv.drawColor(0xFF09090D.toInt())
        cv.drawRoundRect(
            RectF(18f, 18f, W - 18f, totalH - 18f),
            54f, 54f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = 2f; color = 0x22FFFFFF
            }
        )

        // 1. Top Full-Bleed p2 Silky Aura Mesh Card
        val heroRect = RectF(pad, pad, W - pad, pad + heroH)
        cv.save()
        val heroPath = Path().apply { addRoundRect(heroRect, 46f, 46f, Path.Direction.CW) }
        cv.clipPath(heroPath)

        // Silky pastel undercoat
        cv.drawRect(heroRect, Paint().apply { color = 0xFFF3CAE0.toInt() })

        val slices = summary.slices
        fun liftedArgb(hex: Long, alpha: Int = 255): Int {
            val r = (((hex shr 16) and 0xFFL) * 0.82f + 255f * 0.18f).toInt().coerceIn(0, 255)
            val g = (((hex shr 8) and 0xFFL) * 0.82f + 255f * 0.18f).toInt().coerceIn(0, 255)
            val b = ((hex and 0xFFL) * 0.82f + 255f * 0.18f).toInt().coerceIn(0, 255)
            return (alpha shl 24) or (r shl 16) or (g shl 8) or b
        }

        val cDom = slices.firstOrNull()?.colorHex ?: 0xFF62D8FFL
        val cTl = slices.getOrNull(1)?.colorHex ?: 0xFFFF59B8L
        val cTr = slices.getOrNull(2)?.colorHex ?: 0xFFFFA84CL
        val cBr = slices.getOrNull(3)?.colorHex ?: 0xFFE6FA68L
        val maxDim = maxOf(heroRect.width(), heroRect.height())

        fun paintBloom(cx: Float, cy: Float, radius: Float, hex: Long) {
            val rg = RadialGradient(
                cx, cy, radius,
                intArrayOf(liftedArgb(hex, 255), liftedArgb(hex, 155), liftedArgb(hex, 0)),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
            cv.drawCircle(cx, cy, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = rg })
        }

        paintBloom(heroRect.left + heroRect.width() * 0.14f, heroRect.top + heroRect.height() * 0.18f, maxDim * 0.72f, cTl)
        paintBloom(heroRect.left + heroRect.width() * 0.88f, heroRect.top + heroRect.height() * 0.18f, maxDim * 0.68f, cTr)
        paintBloom(heroRect.left + heroRect.width() * 0.86f, heroRect.top + heroRect.height() * 0.88f, maxDim * 0.72f, cBr)
        val domFrac = (summary.dominantSlice.percent / 100f).coerceIn(0.25f, 1f)
        paintBloom(heroRect.left + heroRect.width() * 0.24f, heroRect.top + heroRect.height() * 0.86f, maxDim * (0.72f + 0.36f * domFrac), cDom)

        // p2 Swiss Geometric Reticle (Circle + Axis Lines + Corner '+' Crosshairs)
        val rcx = heroRect.centerX()
        val rcy = heroRect.centerY()
        val rr = heroRect.height() * 0.42f
        val retPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = 0x7AFFFFFF
        }
        cv.drawCircle(rcx, rcy, rr, retPaint)
        cv.drawLine(heroRect.left + 40f, rcy, heroRect.right - 40f, rcy, retPaint)
        cv.drawLine(rcx, heroRect.top + 32f, rcx, heroRect.bottom - 32f, retPaint)

        val corners = listOf(
            (heroRect.left + 76f) to (heroRect.top + 76f),
            (heroRect.right - 76f) to (heroRect.top + 76f),
            (heroRect.left + 76f) to (heroRect.bottom - 76f),
            (heroRect.right - 76f) to (heroRect.bottom - 76f)
        )
        corners.forEach { (px, py) ->
            cv.drawLine(px - 14f, py, px + 14f, py, retPaint)
            cv.drawLine(px, py - 14f, px, py + 14f, retPaint)
        }
        cv.restore()

        cv.drawRoundRect(heroRect, 46f, 46f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 2f; color = 0x45FFFFFF
        })

        // Centered Hero Typography matching Nano Banana Center Panel
        val subHeadP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xDB0B0B0E.toInt()
            textSize = 27f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        cv.drawText(summary.periodHeadline, heroRect.centerX(), heroRect.top + 148f, subHeadP)

        val mainMetricP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF0B0B0E.toInt()
            textSize = 98f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        cv.drawText(
            "${summary.dominantSlice.percent}% ${summary.dominantSlice.label}",
            heroRect.centerX(),
            heroRect.top + 276f,
            mainMetricP
        )

        val insightP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xBA0B0B0E.toInt()
            textSize = 25f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        cv.drawText(summary.personalInsight, heroRect.centerX(), heroRect.top + 344f, insightP)

        // 2. Middle Dual Bento Tiles
        val bentoTop = heroRect.bottom + 28f
        val gap = 24f
        val tileW = (innerW - gap) * 0.5f
        val leftTile = RectF(pad, bentoTop, pad + tileW, bentoTop + bentoH)
        val rightTile = RectF(pad + tileW + gap, bentoTop, W - pad, bentoTop + bentoH)

        val tileBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0E0E14.toInt() }
        val tileStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 2f; color = 0x1FFFFFFF
        }
        cv.drawRoundRect(leftTile, 40f, 40f, tileBgPaint)
        cv.drawRoundRect(leftTile, 40f, 40f, tileStrokePaint)
        cv.drawRoundRect(rightTile, 40f, 40f, tileBgPaint)
        cv.drawRoundRect(rightTile, 40f, 40f, tileStrokePaint)

        val tileHeaderP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF6F6F8.toInt()
            textSize = 29f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        cv.drawText("情绪星体", leftTile.left + 34f, leftTile.top + 56f, tileHeaderP)
        cv.drawText("观影里程碑", rightTile.left + 34f, rightTile.top + 56f, tileHeaderP)

        // Left Bento: Version A 3D Matte-Frosted Proportional Star + Top 3 Mood Columns
        val baseAssets = loadSeasonStarBaseAssets(context)
        val starRaw = buildRawSeasonStarBitmaps(baseAssets, slices)
        val starCx = leftTile.centerX()
        val starCy = leftTile.top + 224f
        cv.drawBitmap(
            starRaw.glowBitmap,
            null,
            RectF(starCx - 165f, starCy - 165f, starCx + 165f, starCy + 165f),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = 148 }
        )
        cv.drawBitmap(
            starRaw.starBitmap,
            null,
            RectF(starCx - 122f, starCy - 122f, starCx + 122f, starCy + 122f),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        )

        // Subtle 4-point micro sparkles flanking the 3D star (matching Center Panel!)
        val sparkP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x66FFFFFF
            textSize = 24f
            textAlign = Paint.Align.CENTER
        }
        cv.drawText("✦", starCx - 132f, starCy - 72f, sparkP)
        cv.drawText("✦", starCx + 132f, starCy - 64f, sparkP)

        val top3 = slices.take(3)
        if (top3.isNotEmpty()) {
            val colW = (leftTile.width() - 52f) / top3.size.toFloat()
            val lblP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFA2A2B4.toInt()
                textSize = 23f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            top3.forEachIndexed { i, sl ->
                val cxCol = leftTile.left + 26f + colW * (i + 0.5f)
                cv.drawText(sl.label, cxCol, leftTile.bottom - 72f, lblP)
                val pctP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = (sl.colorHex or 0xFF000000L).toInt()
                    textSize = 28f
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                }
                cv.drawText("${sl.percent}%", cxCol, leftTile.bottom - 34f, pctP)
            }
        }

        // Right Bento: Stacked Monospace Milestones (Lime / Coral / Rose + Peak Day)
        val metrics = listOf(
            Triple(summary.episodesWatched.toString(), "集剧集", 0xFFE2F868.toInt()),
            Triple(summary.moviesWatched.toString(), "部电影", 0xFFFF8A4C.toInt()),
            Triple(summary.notesCount.toString(), "条随笔", 0xFFF58D8E.toInt())
        )
        var my = rightTile.top + 148f
        val unitP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFA2A2B4.toInt()
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        metrics.forEach { (numStr, unitStr, col) ->
            val np = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = col
                textSize = 62f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            cv.drawText(numStr, rightTile.left + 36f, my, np)
            val nw = np.measureText(numStr)
            cv.drawText(unitStr, rightTile.left + 36f + nw + 16f, my - 6f, unitP)
            my += 92f
        }

        cv.drawLine(
            rightTile.left + 34f, rightTile.bottom - 88f,
            rightTile.right - 34f, rightTile.bottom - 88f,
            Paint().apply { strokeWidth = 1.5f; color = 0x1AFFFFFF }
        )
        val peakP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFA2A2B4.toInt()
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val peakPrefix = "单日最高峰值 "
        cv.drawText(peakPrefix, rightTile.left + 36f, rightTile.bottom - 38f, peakP)
        val pw = peakP.measureText(peakPrefix)
        val peakValP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFF8A4C.toInt()
            textSize = 26f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        cv.drawText("${summary.bestDayEpisodes} 集/部", rightTile.left + 36f + pw, rightTile.bottom - 38f, peakValP)

        var cursorBottom = leftTile.bottom

        // 3. Bottom Fanned Poker-Card Top Works Showcase
        if (hasPokerSection) {
            val pokerTile = RectF(pad, cursorBottom + 28f, W - pad, cursorBottom + 28f + pokerH)
            cv.drawRoundRect(pokerTile, 40f, 40f, tileBgPaint)
            cv.drawRoundRect(pokerTile, 40f, 40f, tileStrokePaint)
            cv.drawText("高分佳片扑克叠牌", pokerTile.left + 34f, pokerTile.top + 56f, tileHeaderP)

            val count = loadedPosters.size
            val cardW = 204f
            val cardH = 292f
            val stepX = if (count > 1) minOf(202f, (pokerTile.width() - 120f - cardW) / (count - 1).toFloat()) else 0f
            val totalRowW = cardW + stepX * (count - 1)
            val startX = pokerTile.centerX() - totalRowW * 0.5f
            val baseCardTop = pokerTile.top + 104f
            val angles = when (count) {
                1 -> listOf(0f)
                2 -> listOf(-4.5f, 4.5f)
                3 -> listOf(-6f, 0f, 6f)
                else -> listOf(-7f, -2.2f, 2.4f, 7.2f)
            }
            val yOffsets = when (count) {
                1 -> listOf(0f)
                2 -> listOf(4f, 4f)
                3 -> listOf(10f, 0f, 10f)
                else -> listOf(14f, 2f, 2f, 14f)
            }

            val paletteCols = intArrayOf(
                0xFFE2F868.toInt(), 0xFFFF8A4C.toInt(), 0xFFFF4DB8.toInt(),
                0xFF6CE5FF.toInt(), 0xFF6B66FF.toInt(), 0xFFA6EEA2.toInt()
            )

            loadedPosters.forEachIndexed { idx, (work, pBmp) ->
                val cl = startX + idx * stepX
                val ct = baseCardTop + yOffsets.getOrElse(idx) { 0f }
                val cardRect = RectF(cl, ct, cl + cardW, ct + cardH)
                val ang = angles.getOrElse(idx) { 0f }

                cv.save()
                cv.rotate(ang, cardRect.centerX(), cardRect.centerY())

                // Soft dark drop shadow behind each poker card
                val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xAA000000.toInt()
                    setShadowLayer(22f, 0f, 10f, 0xCC000000.toInt())
                }
                cv.drawRoundRect(cardRect, 24f, 24f, shadowPaint)

                cv.save()
                val cp = Path().apply { addRoundRect(cardRect, 24f, 24f, Path.Direction.CW) }
                cv.clipPath(cp)
                if (pBmp != null) {
                    drawCenterCropBitmap(cv, pBmp, cardRect)
                } else {
                    val ac = paletteCols[(work.accentIndex and 0x7FFFFFFF) % paletteCols.size]
                    val fg = LinearGradient(
                        cardRect.left, cardRect.top, cardRect.right, cardRect.bottom,
                        intArrayOf(ac, 0xFF1D1B2A.toInt()),
                        null,
                        Shader.TileMode.CLAMP
                    )
                    cv.drawRect(cardRect, Paint().apply { shader = fg })
                }
                val cardScrim = LinearGradient(
                    0f, cardRect.top, 0f, cardRect.bottom,
                    intArrayOf(0x00000000, 0x22000000, 0xCC08080C.toInt()),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
                cv.drawRect(cardRect, Paint().apply { shader = cardScrim })

                // Title at bottom of poker card
                val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFFFFFFF.toInt()
                    textSize = 21f
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val shortTitle = if (work.title.length > 7) work.title.take(6) + "…" else work.title
                cv.drawText(shortTitle, cardRect.centerX(), cardRect.bottom - 18f, tp)

                // Rating / mood badge at top-right of poker card
                val badgeStr = when {
                    work.rating > 0f -> "★ %.1f".format(Locale.US, work.rating)
                    work.moodTag.isNotBlank() -> "✦ ${work.moodTag}"
                    else -> ""
                }
                if (badgeStr.isNotBlank()) {
                    val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = 0xFFFFD166.toInt()
                        textSize = 18f
                        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    }
                    val bw = bp.measureText(badgeStr) + 22f
                    val br = RectF(cardRect.right - bw - 12f, cardRect.top + 12f, cardRect.right - 12f, cardRect.top + 42f)
                    cv.drawRoundRect(br, 15f, 15f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCC0E0E14.toInt() })
                    cv.drawText(badgeStr, br.left + 11f, br.centerY() - (bp.descent() + bp.ascent()) / 2f, bp)
                }
                cv.restore()

                // Crisp poker card border rim
                cv.drawRoundRect(cardRect, 24f, 24f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE; strokeWidth = 2.5f; color = 0x52FFFFFF
                })
                cv.restore()
            }

            cursorBottom = pokerTile.bottom
        }

        // 4. Museum Colophon Footer
        val lineY = cursorBottom + 44f
        cv.drawLine(pad, lineY, W - pad, lineY, Paint().apply { strokeWidth = 1.5f; color = 0x1AFFFFFF })
        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x78A2A2B4
            textSize = 21f
            letterSpacing = 0.14f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        cv.drawText("FRAMELOG REPLAY  ·  PERSONAL CINEMA ARCHIVE", W * 0.5f, lineY + 42f, footPaint)

        bmp
    }

    /**
     * Saves the rendered 1080px PNG into system Gallery (Pictures/FrameLog) with zero permissions!
     */
    suspend fun saveBitmapToGallery(
        context: Context,
        bitmap: Bitmap,
        fileNamePrefix: String
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = "${fileNamePrefix}_${System.currentTimeMillis()}.png"
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/FrameLog")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return@withContext false

            val ok = resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            } ?: false

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val done = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
                resolver.update(uri, done, null, null)
            }
            ok
        }.getOrDefault(false)
    }

    /**
     * Shares the rendered 1080px PNG via Android system Share Sheet (WeChat / Xiaohongshu / Friends).
     */
    suspend fun shareBitmapExternally(
        context: Context,
        bitmap: Bitmap,
        fileNamePrefix: String
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "share_cards").apply { mkdirs() }
            // Clean up old cached share PNGs (> 5 files)
            dir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(5)?.forEach { it.delete() }

            val outFile = File(dir, "${fileNamePrefix}_${System.currentTimeMillis()}.png")
            outFile.outputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            withContext(Dispatchers.Main) {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(sendIntent, "分享观影海报").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
            }
            true
        }.getOrDefault(false)
    }

    private fun buildStaticLayout(text: String, paint: TextPaint, width: Int): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(100))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, 1.38f)
            .setIncludePad(false)
            .build()
    }

    private fun drawCenterCropBitmap(canvas: Canvas, bitmap: Bitmap, dst: RectF) {
        val bw = bitmap.width.toFloat().coerceAtLeast(1f)
        val bh = bitmap.height.toFloat().coerceAtLeast(1f)
        val scale = maxOf(dst.width() / bw, dst.height() / bh)
        val dx = dst.left + (dst.width() - bw * scale) * 0.5f
        val dy = dst.top + (dst.height() - bh * scale) * 0.5f
        val matrix = Matrix().apply {
            setScale(scale, scale)
            postTranslate(dx, dy)
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(bitmap, matrix, paint)
    }

    private suspend fun loadBitmapAny(context: Context, path: String, reqSize: Int): Bitmap? =
        withContext(Dispatchers.IO) {
            if (path.isBlank()) return@withContext null
            runCatching {
                if (path.startsWith("http://") || path.startsWith("https://")) {
                    val loader = ImageLoader(context)
                    val req = ImageRequest.Builder(context)
                        .data(path)
                        .allowHardware(false)
                        .size(reqSize)
                        .build()
                    val res = loader.execute(req)
                    if (res is SuccessResult) {
                        (res.drawable as? BitmapDrawable)?.bitmap
                    } else null
                } else {
                    val file = File(path)
                    if (!file.exists()) return@withContext null
                    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(file.absolutePath, boundsOpts)
                    var sample = 1
                    val maxSide = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
                    while (maxSide / (sample * 2) >= reqSize) {
                        sample *= 2
                    }
                    val decodeOpts = BitmapFactory.Options().apply {
                        inSampleSize = sample
                        inPreferredConfig = Bitmap.Config.ARGB_8888
                    }
                    BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
                }
            }.getOrNull()
        }
}
