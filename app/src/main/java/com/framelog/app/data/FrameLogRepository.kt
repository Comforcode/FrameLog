package com.framelog.app.data

import androidx.room.withTransaction
import com.framelog.app.data.local.DiaryNoteEntity
import com.framelog.app.data.local.EpisodeProgressEntity
import com.framelog.app.data.local.FrameLogDatabase
import com.framelog.app.data.local.MediaItemEntity
import com.framelog.app.data.local.MediaType
import com.framelog.app.data.local.SeasonEntity
import com.framelog.app.data.local.WatchStatus
import com.framelog.app.ui.components.NanoStarStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import java.time.YearMonth

data class SubTagMatch(
    val code: String, // e.g. "S01" or "S03E09"
    val label: String // e.g. "神作" or note snippet
)

data class MediaSummary(
    val item: MediaItemEntity,
    val seasons: List<SeasonEntity>,
    val watchedEpisodes: Int,
    val totalEpisodes: Int,
    val activeSeasonNumber: Int,
    val activeSeasonWatched: Int,
    val activeSeasonTotal: Int,
    val latestWatchedSeason: Int?,
    val latestWatchedEpisode: Int?,
    val noteCount: Int,
    val subMoodTags: List<SubTagMatch> = emptyList(),
    val noteSearchEntries: List<SubTagMatch> = emptyList()
) {
    val progressFraction: Float
        get() = when {
            item.mediaType == MediaType.MOVIE -> if (item.watchStatus == WatchStatus.COMPLETED) 1f else 0f
            totalEpisodes <= 0 -> 0f
            else -> (watchedEpisodes.toFloat() / totalEpisodes.toFloat()).coerceIn(0f, 1f)
        }

    val activeSeasonFraction: Float
        get() = when {
            item.mediaType == MediaType.MOVIE -> progressFraction
            activeSeasonTotal <= 0 -> 0f
            else -> (activeSeasonWatched.toFloat() / activeSeasonTotal.toFloat()).coerceIn(0f, 1f)
        }

    val progressBadgeText: String
        get() = when {
            item.mediaType == MediaType.MOVIE -> item.watchStatus.label
            seasons.isEmpty() -> "未设季集"
            else -> "S%02d · %d/%d".format(activeSeasonNumber, activeSeasonWatched, activeSeasonTotal)
        }

    fun findSubMatches(query: String): List<String> {
        val q = query.trim()
        if (q.isBlank()) return emptyList()
        val hits = mutableListOf<String>()
        subMoodTags.forEach { m ->
            if (m.label.contains(q, ignoreCase = true) || m.code.contains(q, ignoreCase = true)) {
                hits.add("${m.code} ✦${m.label}")
            }
        }
        noteSearchEntries.forEach { n ->
            if (n.label.contains(q, ignoreCase = true) || n.code.contains(q, ignoreCase = true)) {
                val snippet = n.label.take(8)
                hits.add(if (n.code.isNotBlank()) "${n.code}「$snippet」" else "随笔「$snippet」")
            }
        }
        return hits.distinct().take(4)
    }
}

data class MediaDetailData(
    val item: MediaItemEntity,
    val seasons: List<SeasonEntity>,
    val watchedMap: Map<Pair<Int, Int>, EpisodeProgressEntity>,
    val episodeMoodMap: Map<Pair<Int, Int>, String>,
    val notes: List<DiaryNoteEntity>
) {
    val latestWatchedPair: Pair<Int, Int>?
        get() = watchedMap.values
            .maxWithOrNull(
                compareBy<EpisodeProgressEntity> { it.watchedAt ?: 0L }
                    .thenBy { it.seasonNumber }
                    .thenBy { it.episodeNumber }
            )
            ?.let { it.seasonNumber to it.episodeNumber }
}

data class CalendarCardVisual(
    val mediaId: Long,
    val title: String,
    val posterPath: String,
    val accentIndex: Int
)

data class CalendarDayActivity(
    val date: LocalDate,
    val totalCount: Int,
    val primaryPosterPath: String,
    val primaryTitle: String,
    val primaryAccentIndex: Int,
    val distinctMediaCount: Int = 1,
    val stackedCards: List<CalendarCardVisual> = emptyList(),
    val entries: List<CalendarLogEntry>,
    val notes: List<DiaryNoteWithMedia>
)

data class CalendarLogEntry(
    val mediaId: Long,
    val title: String,
    val posterPath: String,
    val mediaType: MediaType,
    val summaryLabel: String,
    val episodeCount: Int
)

data class DiaryNoteWithMedia(
    val note: DiaryNoteEntity,
    val mediaTitle: String,
    val posterPath: String,
    val accentColorIndex: Int
)

data class SpectrumSlice(
    val label: String,
    val percent: Int,
    val colorHex: Long
)

data class EpisodeMoodHighlight(
    val mediaId: Long,
    val mediaTitle: String,
    val code: String,
    val moodLabel: String,
    val colorHex: Long
)

data class WatchStats(
    val totalMoviesCompleted: Int,
    val totalShowsCount: Int,
    val totalEpisodesWatched: Int,
    val todayEpisodesWatched: Int,
    val planToWatchCount: Int,
    val thisMonthEpisodes: Int,
    val thisYearItemsCompleted: Int,
    val totalNotesCount: Int,
    val bestDayEpisodeCount: Int,
    val weekdayCounts: List<Int>,
    val spectrumSlices: List<SpectrumSlice>,
    val isUsingMoodSpectrum: Boolean,
    val totalMoodStarCount: Int,
    val completionPercent: Int,
    // v1.5.0+ Concept B: Separated magnitude & medium tiers (TV Series vs Movies vs All)
    val workSpectrumSlices: List<SpectrumSlice> = emptyList(),
    val workStarCount: Int = 0,
    val hasWorkMoods: Boolean = false,
    val tvWorkSpectrumSlices: List<SpectrumSlice> = emptyList(),
    val tvWorkMoodOnlySlices: List<SpectrumSlice> = emptyList(),
    val tvWorkStarCount: Int = 0,
    val hasTvWorkMoods: Boolean = false,
    val totalMoviesCount: Int = 0,
    val thisMonthMovies: Int = 0,
    val movieSpectrumSlices: List<SpectrumSlice> = emptyList(),
    val movieMoodOnlySlices: List<SpectrumSlice> = emptyList(),
    val movieStarCount: Int = 0,
    val hasMovieMoods: Boolean = false,
    val movieHighlights: List<EpisodeMoodHighlight> = emptyList(),
    val seasonSpectrumSlices: List<SpectrumSlice> = emptyList(),
    val seasonStarCount: Int = 0,
    val dominantSeasonMood: String = "",
    val episodeSpectrumSlices: List<SpectrumSlice> = emptyList(),
    val episodeStarCount: Int = 0,
    val episodeHighlights: List<EpisodeMoodHighlight> = emptyList()
)

data class ReplaySourceData(
    val items: List<MediaItemEntity> = emptyList(),
    val seasons: List<SeasonEntity> = emptyList(),
    val episodes: List<EpisodeProgressEntity> = emptyList(),
    val notes: List<DiaryNoteEntity> = emptyList()
)

class FrameLogRepository(private val db: FrameLogDatabase) {

    private val mediaDao = db.mediaItemDao()
    private val seasonDao = db.seasonDao()
    private val episodeDao = db.episodeProgressDao()
    private val noteDao = db.diaryNoteDao()

    fun observeReplaySourceData(): Flow<ReplaySourceData> {
        return combine(
            mediaDao.observeAll(),
            seasonDao.observeAll(),
            episodeDao.observeAll(),
            noteDao.observeAll()
        ) { items, seasons, episodes, notes ->
            ReplaySourceData(
                items = items,
                seasons = seasons,
                episodes = episodes,
                notes = notes
            )
        }
    }

    fun observeMediaSummaries(): Flow<List<MediaSummary>> {
        return combine(
            mediaDao.observeAll(),
            seasonDao.observeAll(),
            episodeDao.observeAll(),
            noteDao.observeAll()
        ) { items, allSeasons, allEpisodes, allNotes ->
            val seasonsByMedia = allSeasons.groupBy { it.mediaId }
            val episodesByMedia = allEpisodes.groupBy { it.mediaId }
            val notesByMedia = allNotes.groupBy { it.mediaId }

            items.map { item ->
                val seasons = seasonsByMedia[item.id].orEmpty().sortedBy { it.seasonNumber }
                val mediaEpisodes = episodesByMedia[item.id].orEmpty()
                val watched = mediaEpisodes.filter { it.isWatched }
                val watchedSet = watched.map { it.seasonNumber to it.episodeNumber }.toSet()
                val totalEps = seasons.sumOf { it.episodeCount }
                val validWatchedCount = seasons.sumOf { season ->
                    (1..season.episodeCount).count { ep -> (season.seasonNumber to ep) in watchedSet }
                }

                val latestEp = watched.maxWithOrNull(
                    compareBy<EpisodeProgressEntity> { it.watchedAt ?: 0L }
                        .thenBy { it.seasonNumber }
                        .thenBy { it.episodeNumber }
                )

                val activeSeason = seasons.firstOrNull { season ->
                    val seasonWatched = (1..season.episodeCount).count { ep ->
                        (season.seasonNumber to ep) in watchedSet
                    }
                    seasonWatched < season.episodeCount
                } ?: seasons.lastOrNull()

                val activeSeasonNum = activeSeason?.seasonNumber ?: 1
                val activeSeasonTotal = activeSeason?.episodeCount ?: 0
                val activeSeasonWatched = if (activeSeason != null) {
                    (1..activeSeason.episodeCount).count { ep ->
                        (activeSeason.seasonNumber to ep) in watchedSet
                    }
                } else 0

                val subMoods = buildList {
                    seasons.filter { it.moodTag.isNotBlank() }.forEach { s ->
                        add(SubTagMatch("S%02d".format(s.seasonNumber), s.moodTag))
                    }
                    mediaEpisodes
                        .filter { it.moodTag.isNotBlank() }
                        .sortedWith(compareBy({ it.seasonNumber }, { it.episodeNumber }))
                        .forEach { ep ->
                            add(SubTagMatch("S%02dE%02d".format(ep.seasonNumber, ep.episodeNumber), ep.moodTag))
                        }
                }

                val mediaNotes = notesByMedia[item.id].orEmpty()
                val noteSearch = mediaNotes.filter { it.content.isNotBlank() }.map { n ->
                    val code = if (n.seasonNumber != null && n.episodeNumber != null) {
                        "S%02dE%02d".format(n.seasonNumber, n.episodeNumber)
                    } else if (n.seasonNumber != null) {
                        "S%02d".format(n.seasonNumber)
                    } else ""
                    SubTagMatch(code, n.content)
                }

                MediaSummary(
                    item = item,
                    seasons = seasons,
                    watchedEpisodes = validWatchedCount,
                    totalEpisodes = totalEps,
                    activeSeasonNumber = activeSeasonNum,
                    activeSeasonWatched = activeSeasonWatched,
                    activeSeasonTotal = activeSeasonTotal,
                    latestWatchedSeason = latestEp?.seasonNumber,
                    latestWatchedEpisode = latestEp?.episodeNumber,
                    noteCount = mediaNotes.size,
                    subMoodTags = subMoods,
                    noteSearchEntries = noteSearch
                )
            }
        }
    }

    fun observeMediaDetail(mediaId: Long): Flow<MediaDetailData?> {
        return combine(
            mediaDao.observeById(mediaId),
            seasonDao.observeForMedia(mediaId),
            episodeDao.observeForMedia(mediaId),
            noteDao.observeForMedia(mediaId)
        ) { item, seasons, episodes, notes ->
            item?.let {
                MediaDetailData(
                    item = it,
                    seasons = seasons.sortedBy { s -> s.seasonNumber },
                    watchedMap = episodes
                        .filter { ep -> ep.isWatched }
                        .associateBy { ep -> ep.seasonNumber to ep.episodeNumber },
                    episodeMoodMap = episodes
                        .filter { ep -> ep.moodTag.isNotBlank() }
                        .associate { ep -> (ep.seasonNumber to ep.episodeNumber) to ep.moodTag },
                    notes = notes
                )
            }
        }
    }

    fun observeAllNotesWithMedia(): Flow<List<DiaryNoteWithMedia>> {
        return combine(
            noteDao.observeAll(),
            mediaDao.observeAll()
        ) { notes, items ->
            val map = items.associateBy { it.id }
            notes.mapNotNull { note ->
                val media = map[note.mediaId] ?: return@mapNotNull null
                DiaryNoteWithMedia(
                    note = note,
                    mediaTitle = media.title,
                    posterPath = media.posterPath,
                    accentColorIndex = media.accentColorIndex
                )
            }
        }
    }

    fun observeCalendarMonth(yearMonth: YearMonth): Flow<Map<LocalDate, CalendarDayActivity>> {
        val monthPrefix = yearMonth.toString()
        return combine(
            mediaDao.observeAll(),
            episodeDao.observeWatchedInMonth(monthPrefix),
            noteDao.observeAll()
        ) { items, episodes, allNotes ->
            val mediaMap = items.associateBy { it.id }
            val monthNotes = allNotes.filter { it.noteDate.startsWith(monthPrefix) }
            val completedMovies = items.filter {
                it.mediaType == MediaType.MOVIE &&
                    it.watchStatus == WatchStatus.COMPLETED &&
                    it.completedDate?.startsWith(monthPrefix) == true
            }

            val dates = buildSet {
                episodes.mapNotNull { it.watchedDate }.forEach { runCatching { LocalDate.parse(it) }.getOrNull()?.let(::add) }
                completedMovies.mapNotNull { it.completedDate }.forEach { runCatching { LocalDate.parse(it) }.getOrNull()?.let(::add) }
                monthNotes.forEach { runCatching { LocalDate.parse(it.noteDate) }.getOrNull()?.let(::add) }
            }

            dates.associateWith { date ->
                val dateStr = date.toString()
                val dayEps = episodes.filter { it.watchedDate == dateStr }
                val dayMovies = completedMovies.filter { it.completedDate == dateStr }
                val dayNotes = monthNotes.filter { it.noteDate == dateStr }.mapNotNull { n ->
                    val m = mediaMap[n.mediaId] ?: return@mapNotNull null
                    DiaryNoteWithMedia(n, m.title, m.posterPath, m.accentColorIndex)
                }

                val entries = mutableListOf<CalendarLogEntry>()
                dayEps.groupBy { it.mediaId }.forEach { (mediaId, eps) ->
                    val media = mediaMap[mediaId] ?: return@forEach
                    val sorted = eps.sortedWith(compareBy({ it.seasonNumber }, { it.episodeNumber }))
                    val first = sorted.first()
                    val last = sorted.last()
                    val label = if (sorted.size == 1) {
                        "S%02dE%02d".format(first.seasonNumber, first.episodeNumber)
                    } else if (first.seasonNumber == last.seasonNumber) {
                        "S%02d E%02d-E%02d · %d集".format(first.seasonNumber, first.episodeNumber, last.episodeNumber, sorted.size)
                    } else {
                        "共刷 %d 集".format(sorted.size)
                    }
                    entries.add(
                        CalendarLogEntry(
                            mediaId = mediaId,
                            title = media.title,
                            posterPath = media.posterPath,
                            mediaType = media.mediaType,
                            summaryLabel = label,
                            episodeCount = sorted.size
                        )
                    )
                }

                dayMovies.forEach { movie ->
                    entries.add(
                        CalendarLogEntry(
                            mediaId = movie.id,
                            title = movie.title,
                            posterPath = movie.posterPath,
                            mediaType = MediaType.MOVIE,
                            summaryLabel = "看完电影",
                            episodeCount = 1
                        )
                    )
                }

                val sortedEntries = entries.sortedByDescending { it.episodeCount }
                val distinctWatchedMediaIds = sortedEntries.map { it.mediaId }.distinct()
                val stackedCards = if (distinctWatchedMediaIds.isNotEmpty()) {
                    distinctWatchedMediaIds.take(3).mapNotNull { id ->
                        val m = mediaMap[id] ?: return@mapNotNull null
                        CalendarCardVisual(
                            mediaId = m.id,
                            title = m.title,
                            posterPath = m.posterPath,
                            accentIndex = m.accentColorIndex
                        )
                    }
                } else {
                    dayNotes.map { it.note.mediaId }.distinct().take(3).mapNotNull { id ->
                        val m = mediaMap[id] ?: return@mapNotNull null
                        CalendarCardVisual(
                            mediaId = m.id,
                            title = m.title,
                            posterPath = m.posterPath,
                            accentIndex = m.accentColorIndex
                        )
                    }
                }

                val primaryEntry = sortedEntries.firstOrNull()
                val primaryMedia = primaryEntry?.let { mediaMap[it.mediaId] }
                    ?: dayNotes.firstOrNull()?.let { mediaMap[it.note.mediaId] }

                val totalCount = dayEps.size + dayMovies.size

                CalendarDayActivity(
                    date = date,
                    totalCount = totalCount.coerceAtLeast(if (dayNotes.isNotEmpty()) 1 else 0),
                    primaryPosterPath = primaryMedia?.posterPath ?: "",
                    primaryTitle = primaryMedia?.title ?: "",
                    primaryAccentIndex = primaryMedia?.accentColorIndex ?: 0,
                    distinctMediaCount = distinctWatchedMediaIds.size.coerceAtLeast(if (stackedCards.isNotEmpty()) 1 else 0),
                    stackedCards = stackedCards,
                    entries = sortedEntries,
                    notes = dayNotes
                )
            }
        }
    }

    fun observeStats(): Flow<WatchStats> {
        val todayStr = LocalDate.now().toString()
        val currentMonthPrefix = YearMonth.now().toString()
        val currentYearPrefix = LocalDate.now().year.toString()
        return combine(
            mediaDao.observeAll(),
            seasonDao.observeAll(),
            episodeDao.observeAll(),
            noteDao.observeAll()
        ) { items, seasons, episodes, notes ->
            val watchedEps = episodes.filter { it.isWatched }
            val todayCount = watchedEps.count { it.watchedDate == todayStr } +
                items.count { it.mediaType == MediaType.MOVIE && it.completedDate == todayStr }

            val completedDatedMovies = items.filter {
                it.mediaType == MediaType.MOVIE &&
                    it.watchStatus == WatchStatus.COMPLETED &&
                    !it.completedDate.isNullOrBlank()
            }

            val allActivityDates = watchedEps.mapNotNull { it.watchedDate } +
                completedDatedMovies.mapNotNull { it.completedDate }
            val bestDay = allActivityDates
                .groupingBy { it }
                .eachCount()
                .values
                .maxOrNull() ?: 0

            val weekBuckets = IntArray(7)
            allActivityDates.forEach { dateStr ->
                val d = runCatching { LocalDate.parse(dateStr) }.getOrNull()
                if (d != null) {
                    val idx = d.dayOfWeek.value - 1
                    if (idx in 0..6) weekBuckets[idx]++
                }
            }

            val mediaMap = items.associateBy { it.id }
            val tvItems = items.filter { it.mediaType == MediaType.TV_SHOW }
            val movieItems = items.filter { it.mediaType == MediaType.MOVIE }
            val tvMediaIds = tvItems.map { it.id }.toSet()

            fun resolveItemMoodTag(item: MediaItemEntity): String {
                if (item.moodTag.isNotBlank()) return item.moodTag
                if (item.tags.isNotBlank()) {
                    val tokens = item.tags.split(',', '，', ' ', '、', '/', '|')
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                    tokens.firstOrNull { NanoStarStyle.fromMood(it) != null }?.let { return it }
                }
                return ""
            }

            fun buildMoodSlices(tags: List<String>, limit: Int = 6): List<SpectrumSlice> {
                val entries = tags
                    .groupingBy { it }
                    .eachCount()
                    .entries
                    .sortedByDescending { it.value }
                    .take(limit)
                if (entries.isEmpty()) return emptyList()
                val sum = entries.sumOf { it.value }.coerceAtLeast(1)
                val rawPcts = entries.map { (it.value * 100f / sum).toInt() }.toMutableList()
                val diff = 100 - rawPcts.sum()
                if (rawPcts.isNotEmpty()) rawPcts[0] = (rawPcts[0] + diff).coerceAtLeast(1)
                return entries.mapIndexed { idx, entry ->
                    val starColor = NanoStarStyle.fromMood(entry.key)?.colorHex ?: 0xFFE2F868
                    SpectrumSlice(
                        label = entry.key,
                        percent = rawPcts[idx],
                        colorHex = starColor
                    )
                }
            }

            fun buildFallbackStatusSlices(subset: List<MediaItemEntity>, defaultSlices: List<SpectrumSlice>): List<SpectrumSlice> {
                if (subset.isEmpty()) return defaultSlices
                val statusPairs = listOf(
                    Triple("在看", subset.count { it.watchStatus == WatchStatus.WATCHING }, 0xFFFF9A3C),
                    Triple("已看", subset.count { it.watchStatus == WatchStatus.COMPLETED }, 0xFF62D8FF),
                    Triple("想看", subset.count { it.watchStatus == WatchStatus.PLAN_TO_WATCH }, 0xFFC77DFF),
                    Triple("搁置", subset.count { it.watchStatus == WatchStatus.DROPPED }, 0xFF969CB2)
                ).filter { it.second > 0 }
                if (statusPairs.isEmpty()) return defaultSlices
                val sum = statusPairs.sumOf { it.second }.coerceAtLeast(1)
                val rawPcts = statusPairs.map { (it.second * 100f / sum).toInt() }.toMutableList()
                val diff = 100 - rawPcts.sum()
                if (rawPcts.isNotEmpty()) rawPcts[0] = (rawPcts[0] + diff).coerceAtLeast(1)
                return statusPairs.mapIndexed { idx, triple ->
                    SpectrumSlice(triple.first, rawPcts[idx], triple.third)
                }
            }

            val defaultShowcaseSlices = listOf(
                SpectrumSlice("神作", 58, 0xFF62D8FF),
                SpectrumSlice("上头", 26, 0xFFFF9A3C),
                SpectrumSlice("治愈", 16, 0xFFC77DFF)
            )
            val defaultMovieShowcaseSlices = listOf(
                SpectrumSlice("神作", 56, 0xFF62D8FF),
                SpectrumSlice("催泪", 26, 0xFF5B8CFF),
                SpectrumSlice("烧脑", 18, 0xFF5AFF6C)
            )

            // Combined Whole-Work mood tags (1 movie or full series = 1 vote)
            val workMoodTags = items.mapNotNull { resolveItemMoodTag(it).takeIf(String::isNotBlank) }
            val hasWorkMoods = workMoodTags.isNotEmpty()
            val workSlices = if (hasWorkMoods) {
                buildMoodSlices(workMoodTags)
            } else {
                buildFallbackStatusSlices(items, defaultShowcaseSlices)
            }

            // Dedicated TV Series whole-work mood tags
            val tvWorkMoodTags = tvItems.mapNotNull { resolveItemMoodTag(it).takeIf(String::isNotBlank) }
            val hasTvWorkMoods = tvWorkMoodTags.isNotEmpty()
            val tvWorkMoodOnlySlices = buildMoodSlices(tvWorkMoodTags)
            val tvWorkSlices = if (hasTvWorkMoods) {
                tvWorkMoodOnlySlices
            } else {
                buildFallbackStatusSlices(tvItems, defaultShowcaseSlices)
            }

            // Dedicated Movies mood tags + highlights
            val starredMovies = movieItems
                .mapNotNull { m ->
                    val mood = resolveItemMoodTag(m)
                    if (mood.isNotBlank()) m to mood else null
                }
                .sortedByDescending { it.first.updatedAt }
            val movieMoodTags = starredMovies.map { it.second }
            val hasMovieMoods = movieMoodTags.isNotEmpty()
            val movieMoodOnlySlices = buildMoodSlices(movieMoodTags)
            val movieSlices = if (hasMovieMoods) {
                movieMoodOnlySlices
            } else {
                buildFallbackStatusSlices(movieItems, defaultMovieShowcaseSlices)
            }
            val movieHighlights = starredMovies.take(6).map { (movie, mood) ->
                val starColor = NanoStarStyle.fromMood(mood)?.colorHex ?: 0xFF62D8FF
                val codeText = when {
                    movie.rating > 0f -> "★%.1f".format(movie.rating)
                    movie.releaseYear != null -> movie.releaseYear.toString()
                    else -> "MOVIE"
                }
                EpisodeMoodHighlight(
                    mediaId = movie.id,
                    mediaTitle = movie.title,
                    code = codeText,
                    moodLabel = mood,
                    colorHex = starColor
                )
            }

            // Tier 2: Season-level mood tags (1 season = 1 vote, TV shows only)
            val validSeasonMoodTags = seasons
                .filter { it.moodTag.isNotBlank() && it.mediaId in tvMediaIds }
                .map { it.moodTag }
            val seasonSlices = buildMoodSlices(validSeasonMoodTags, limit = 4)
            val dominantSeasonMood = seasonSlices.firstOrNull()?.label ?: ""

            // Tier 3: Episode-level mood tags (1 episode = 1 vote, TV shows only)
            val starredEpisodes = episodes
                .filter { it.moodTag.isNotBlank() && it.mediaId in tvMediaIds }
                .sortedWith(
                    compareByDescending<EpisodeProgressEntity> { it.watchedAt ?: 0L }
                        .thenByDescending { it.id }
                )
            val episodeMoodTags = starredEpisodes.map { it.moodTag }
            val episodeSlices = buildMoodSlices(episodeMoodTags, limit = 5)
            val episodeHighlights = starredEpisodes.take(6).mapNotNull { ep ->
                val media = mediaMap[ep.mediaId] ?: return@mapNotNull null
                val starColor = NanoStarStyle.fromMood(ep.moodTag)?.colorHex ?: 0xFFE2F868
                EpisodeMoodHighlight(
                    mediaId = media.id,
                    mediaTitle = media.title,
                    code = "S%02dE%02d".format(ep.seasonNumber, ep.episodeNumber),
                    moodLabel = ep.moodTag,
                    colorHex = starColor
                )
            }

            val totalStarCount = workMoodTags.size + validSeasonMoodTags.size + episodeMoodTags.size
            val thisMonthMoviesCount = movieItems.count {
                it.watchStatus == WatchStatus.COMPLETED && it.completedDate?.startsWith(currentMonthPrefix) == true
            }

            val totalPlannedEps = seasons.filter { it.mediaId in tvMediaIds }.sumOf { it.episodeCount } + movieItems.size
            val totalDoneUnits = watchedEps.count { it.mediaId in tvMediaIds } +
                movieItems.count { it.watchStatus == WatchStatus.COMPLETED }
            val completionPct = if (totalPlannedEps > 0) {
                ((totalDoneUnits * 100f) / totalPlannedEps).toInt().coerceIn(0, 100)
            } else 0

            WatchStats(
                totalMoviesCompleted = movieItems.count { it.watchStatus == WatchStatus.COMPLETED },
                totalShowsCount = tvItems.size,
                totalEpisodesWatched = watchedEps.size,
                todayEpisodesWatched = todayCount,
                planToWatchCount = items.count { it.watchStatus == WatchStatus.PLAN_TO_WATCH },
                thisMonthEpisodes = watchedEps.count { it.watchedDate?.startsWith(currentMonthPrefix) == true },
                thisYearItemsCompleted = items.count {
                    it.watchStatus == WatchStatus.COMPLETED && it.completedDate?.startsWith(currentYearPrefix) == true
                },
                totalNotesCount = notes.size,
                bestDayEpisodeCount = bestDay,
                weekdayCounts = weekBuckets.toList(),
                spectrumSlices = workSlices,
                isUsingMoodSpectrum = hasWorkMoods,
                totalMoodStarCount = totalStarCount,
                completionPercent = completionPct,
                workSpectrumSlices = workSlices,
                workStarCount = workMoodTags.size,
                hasWorkMoods = hasWorkMoods,
                tvWorkSpectrumSlices = tvWorkSlices,
                tvWorkMoodOnlySlices = tvWorkMoodOnlySlices,
                tvWorkStarCount = tvWorkMoodTags.size,
                hasTvWorkMoods = hasTvWorkMoods,
                totalMoviesCount = movieItems.size,
                thisMonthMovies = thisMonthMoviesCount,
                movieSpectrumSlices = movieSlices,
                movieMoodOnlySlices = movieMoodOnlySlices,
                movieStarCount = movieMoodTags.size,
                hasMovieMoods = hasMovieMoods,
                movieHighlights = movieHighlights,
                seasonSpectrumSlices = seasonSlices,
                seasonStarCount = validSeasonMoodTags.size,
                dominantSeasonMood = dominantSeasonMood,
                episodeSpectrumSlices = episodeSlices,
                episodeStarCount = episodeMoodTags.size,
                episodeHighlights = episodeHighlights
            )
        }
    }

    suspend fun createMedia(
        title: String,
        originalTitle: String = "",
        mediaType: MediaType,
        watchStatus: WatchStatus,
        posterPath: String = "",
        releaseYear: Int? = null,
        rating: Float = 0f,
        tags: String = "",
        moodTag: String = "",
        seasonEpisodeCounts: List<Int> = emptyList(),
        tmdbId: Int? = null
    ): Long = db.withTransaction {
        val now = System.currentTimeMillis()
        val today = LocalDate.now().toString()
        val item = MediaItemEntity(
            title = title.trim(),
            originalTitle = originalTitle.trim(),
            mediaType = mediaType,
            watchStatus = watchStatus,
            posterPath = posterPath,
            releaseYear = releaseYear,
            rating = rating,
            tags = tags.trim(),
            moodTag = moodTag,
            accentColorIndex = (title.hashCode() and 0x7FFFFFFF) % 6,
            tmdbId = tmdbId,
            createdAt = now,
            updatedAt = now,
            completedDate = if (watchStatus == WatchStatus.COMPLETED) today else null
        )
        val mediaId = mediaDao.insert(item)
        if (mediaType == MediaType.TV_SHOW) {
            val counts = if (seasonEpisodeCounts.isEmpty()) listOf(12) else seasonEpisodeCounts
            val seasons = counts.mapIndexed { idx, epCount ->
                SeasonEntity(
                    mediaId = mediaId,
                    seasonNumber = idx + 1,
                    title = "第 ${idx + 1} 季",
                    episodeCount = epCount.coerceIn(1, 500)
                )
            }
            seasonDao.insertAll(seasons)
        }
        mediaId
    }

    suspend fun updateMediaItem(
        item: MediaItemEntity,
        preserveExactCompletedDate: Boolean = false
    ) = db.withTransaction {
        val prev = mediaDao.getById(item.id)
        val today = LocalDate.now().toString()
        val resolvedCompletedDate = when {
            preserveExactCompletedDate -> item.completedDate
            item.watchStatus == WatchStatus.COMPLETED && prev?.watchStatus != WatchStatus.COMPLETED -> {
                item.completedDate ?: today
            }
            else -> item.completedDate
        }
        val updated = item.copy(
            updatedAt = System.currentTimeMillis(),
            completedDate = resolvedCompletedDate
        )
        mediaDao.update(updated)
        if (updated.mediaType == MediaType.TV_SHOW && seasonDao.getForMedia(updated.id).isEmpty()) {
            seasonDao.insert(
                SeasonEntity(
                    mediaId = updated.id,
                    seasonNumber = 1,
                    title = "第 1 季",
                    episodeCount = 12
                )
            )
        }
    }

    suspend fun deleteMediaById(mediaId: Long) {
        mediaDao.deleteById(mediaId)
    }

    suspend fun setEpisodesWatchedBatch(
        mediaId: Long,
        seasonNumber: Int,
        episodeNumbers: Collection<Int>,
        watched: Boolean,
        watchedDate: LocalDate? = LocalDate.now()
    ) {
        if (episodeNumbers.isEmpty()) return
        db.withTransaction {
            val now = System.currentTimeMillis()
            val dateStr = if (watched) watchedDate?.toString() else null
            val existing = episodeDao.getForMedia(mediaId)
                .associateBy { it.seasonNumber to it.episodeNumber }

            val toUpsert = episodeNumbers.mapIndexed { idx, epNum ->
                val prev = existing[seasonNumber to epNum]
                EpisodeProgressEntity(
                    id = prev?.id ?: 0,
                    mediaId = mediaId,
                    seasonNumber = seasonNumber,
                    episodeNumber = epNum,
                    isWatched = watched,
                    watchedAt = if (watched) now + idx else null,
                    watchedDate = dateStr,
                    // Always preserve any single-episode 3D mood star!
                    moodTag = prev?.moodTag ?: ""
                )
            }
            episodeDao.upsertAll(toUpsert)
            syncShowStatusAfterEpisodeChange(mediaId, now, watchedDate?.toString())
        }
    }

    /**
     * Set or clear a 3D mood star on a specific season (e.g. S01 = "神作", S04 = "踩雷").
     */
    suspend fun updateSeasonMood(season: SeasonEntity, moodTag: String) {
        db.withTransaction {
            seasonDao.update(season.copy(moodTag = moodTag))
            mediaDao.getById(season.mediaId)?.let {
                mediaDao.update(it.copy(updatedAt = System.currentTimeMillis()))
            }
        }
    }

    /**
     * Set or clear a 3D mood star on an individual episode (e.g. S03E09 = "神作"),
     * preserving its existing watched state and watchedDate!
     */
    suspend fun setEpisodeMood(
        mediaId: Long,
        seasonNumber: Int,
        episodeNumber: Int,
        moodTag: String
    ) {
        db.withTransaction {
            val existing = episodeDao.getForMedia(mediaId)
                .firstOrNull { it.seasonNumber == seasonNumber && it.episodeNumber == episodeNumber }
            val updated = if (existing != null) {
                existing.copy(moodTag = moodTag)
            } else {
                EpisodeProgressEntity(
                    mediaId = mediaId,
                    seasonNumber = seasonNumber,
                    episodeNumber = episodeNumber,
                    isWatched = false,
                    watchedAt = null,
                    watchedDate = null,
                    moodTag = moodTag
                )
            }
            episodeDao.upsertAll(listOf(updated))
            mediaDao.getById(mediaId)?.let {
                mediaDao.update(it.copy(updatedAt = System.currentTimeMillis()))
            }
        }
    }

    suspend fun updateSeasonWatchedEpisodesDate(
        mediaId: Long,
        seasonNumber: Int,
        newDate: LocalDate?
    ) {
        db.withTransaction {
            val dateStr = newDate?.toString()
            val seasonWatched = episodeDao.getForMedia(mediaId)
                .filter { it.seasonNumber == seasonNumber && it.isWatched }
            if (seasonWatched.isEmpty()) return@withTransaction
            val updated = seasonWatched.map { it.copy(watchedDate = dateStr) }
            episodeDao.upsertAll(updated)
            mediaDao.getById(mediaId)?.let {
                mediaDao.update(it.copy(updatedAt = System.currentTimeMillis()))
            }
        }
    }

    suspend fun markNextEpisodeWatched(mediaId: Long) {
        db.withTransaction {
            val seasons = seasonDao.getForMedia(mediaId).sortedBy { it.seasonNumber }
            val watchedSet = episodeDao.getForMedia(mediaId)
                .filter { it.isWatched }
                .map { it.seasonNumber to it.episodeNumber }
                .toSet()

            for (season in seasons) {
                for (ep in 1..season.episodeCount) {
                    if ((season.seasonNumber to ep) !in watchedSet) {
                        setEpisodesWatchedBatch(
                            mediaId = mediaId,
                            seasonNumber = season.seasonNumber,
                            episodeNumbers = listOf(ep),
                            watched = true,
                            watchedDate = LocalDate.now()
                        )
                        return@withTransaction
                    }
                }
            }
        }
    }

    private suspend fun syncShowStatusAfterEpisodeChange(
        mediaId: Long,
        now: Long,
        fallbackCompletedDate: String?
    ) {
        val item = mediaDao.getById(mediaId) ?: return
        if (item.mediaType != MediaType.TV_SHOW) return
        val seasons = seasonDao.getForMedia(mediaId)
        val total = seasons.sumOf { it.episodeCount }
        val watchedSet = episodeDao.getForMedia(mediaId)
            .filter { it.isWatched }
            .map { it.seasonNumber to it.episodeNumber }
            .toSet()
        val watchedCount = seasons.sumOf { s ->
            (1..s.episodeCount).count { ep -> (s.seasonNumber to ep) in watchedSet }
        }
        val nextStatus = when {
            total > 0 && watchedCount >= total -> WatchStatus.COMPLETED
            watchedCount > 0 && item.watchStatus != WatchStatus.DROPPED -> WatchStatus.WATCHING
            else -> item.watchStatus
        }
        mediaDao.update(
            item.copy(
                watchStatus = nextStatus,
                updatedAt = now,
                completedDate = if (nextStatus == WatchStatus.COMPLETED) {
                    item.completedDate ?: fallbackCompletedDate
                } else {
                    item.completedDate
                }
            )
        )
    }

    suspend fun addSeason(mediaId: Long, episodeCount: Int, title: String? = null) {
        db.withTransaction {
            val existing = seasonDao.getForMedia(mediaId)
            val nextNum = (existing.maxOfOrNull { it.seasonNumber } ?: 0) + 1
            seasonDao.insert(
                SeasonEntity(
                    mediaId = mediaId,
                    seasonNumber = nextNum,
                    title = title?.takeIf { it.isNotBlank() } ?: "第 $nextNum 季",
                    episodeCount = episodeCount.coerceIn(1, 500)
                )
            )
            mediaDao.getById(mediaId)?.let { item ->
                val status = if (item.watchStatus == WatchStatus.COMPLETED) WatchStatus.WATCHING else item.watchStatus
                mediaDao.update(item.copy(watchStatus = status, updatedAt = System.currentTimeMillis()))
            }
        }
    }

    suspend fun updateSeasonEpisodeCount(season: SeasonEntity, newCount: Int) {
        val clamped = newCount.coerceIn(1, 500)
        db.withTransaction {
            seasonDao.update(season.copy(episodeCount = clamped))
            episodeDao.pruneBeyondEpisodeCount(season.mediaId, season.seasonNumber, clamped)
            syncShowStatusAfterEpisodeChange(season.mediaId, System.currentTimeMillis(), LocalDate.now().toString())
        }
    }

    suspend fun deleteSeason(season: SeasonEntity) {
        db.withTransaction {
            episodeDao.deleteForSeason(season.mediaId, season.seasonNumber)
            seasonDao.deleteById(season.id)
            syncShowStatusAfterEpisodeChange(season.mediaId, System.currentTimeMillis(), LocalDate.now().toString())
        }
    }

    suspend fun addDiaryNote(
        mediaId: Long,
        content: String,
        seasonNumber: Int? = null,
        episodeNumber: Int? = null,
        imagePaths: List<String> = emptyList(),
        date: LocalDate = LocalDate.now()
    ) {
        db.withTransaction {
            val now = System.currentTimeMillis()
            noteDao.insert(
                DiaryNoteEntity(
                    mediaId = mediaId,
                    seasonNumber = seasonNumber,
                    episodeNumber = episodeNumber,
                    content = content.trim(),
                    imagePaths = imagePaths.joinToString("|"),
                    createdAt = now,
                    noteDate = date.toString()
                )
            )
            mediaDao.getById(mediaId)?.let {
                mediaDao.update(it.copy(updatedAt = now))
            }
        }
    }

    suspend fun updateDiaryNote(
        note: DiaryNoteEntity,
        newContent: String,
        seasonNumber: Int?,
        episodeNumber: Int?,
        imagePaths: List<String>
    ) {
        noteDao.update(
            note.copy(
                content = newContent.trim(),
                seasonNumber = seasonNumber,
                episodeNumber = episodeNumber,
                imagePaths = imagePaths.joinToString("|")
            )
        )
    }

    suspend fun deleteDiaryNote(noteId: Long) {
        noteDao.deleteById(noteId)
    }
}
