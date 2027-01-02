package com.framelog.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.framelog.app.data.ReplaySourceData
import com.framelog.app.data.SpectrumSlice
import com.framelog.app.data.UserSettings
import com.framelog.app.data.WatchStats
import com.framelog.app.data.local.WatchStatus
import com.framelog.app.ui.components.FloatingPillBottomBar
import com.framelog.app.ui.components.MainTab
import com.framelog.app.ui.screens.AddEditMediaScreen
import com.framelog.app.ui.screens.CalendarScreen
import com.framelog.app.ui.screens.DetailScreen
import com.framelog.app.ui.screens.FilmRollScreen
import com.framelog.app.ui.screens.HomeScreen
import com.framelog.app.ui.screens.SettingsScreen
import com.framelog.app.ui.screens.SpectrumStatsScreen
import com.framelog.app.ui.theme.FrameLogTheme
import com.framelog.app.ui.theme.VoidBlack
import kotlinx.coroutines.launch
import java.time.YearMonth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        val app = application as FrameLogApplication
        setContent {
            FrameLogTheme {
                FrameLogRoot(app = app)
            }
        }
    }
}

@Composable
private fun FrameLogRoot(app: FrameLogApplication) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: MainTab.HOME.route

    val summaries by app.repository.observeMediaSummaries().collectAsState(initial = emptyList())
    val settings by app.settingsRepository.settingsFlow.collectAsState(initial = UserSettings())
    val stats by app.repository.observeStats().collectAsState(
        initial = WatchStats(
            totalMoviesCompleted = 0,
            totalShowsCount = 0,
            totalEpisodesWatched = 0,
            todayEpisodesWatched = 0,
            planToWatchCount = 0,
            thisMonthEpisodes = 0,
            thisYearItemsCompleted = 0,
            totalNotesCount = 0,
            bestDayEpisodeCount = 0,
            weekdayCounts = List(7) { 0 },
            spectrumSlices = listOf(
                SpectrumSlice("上头", 52, 0xFFFF9A3C),
                SpectrumSlice("神作", 32, 0xFF62D8FF),
                SpectrumSlice("治愈", 16, 0xFFC77DFF)
            ),
            isUsingMoodSpectrum = false,
            totalMoodStarCount = 0,
            completionPercent = 0
        )
    )
    val allNotes by app.repository.observeAllNotesWithMedia().collectAsState(initial = emptyList())
    val replaySource by app.repository.observeReplaySourceData().collectAsState(initial = ReplaySourceData())

    var calendarMonth by remember { mutableStateOf(YearMonth.now()) }
    val calendarData by remember(calendarMonth) {
        app.repository.observeCalendarMonth(calendarMonth)
    }.collectAsState(initial = emptyMap())

    val showBottomBar = currentRoute in MainTab.entries.map { it.route }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        NavHost(
            navController = navController,
            startDestination = MainTab.HOME.route,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(MainTab.HOME.route) {
                HomeScreen(
                    summaries = summaries,
                    stats = stats,
                    mascotStarIndex = settings.mascotStarIndex,
                    onCycleMascotStar = {
                        scope.launch { app.settingsRepository.cycleMascotStar() }
                    },
                    isGridMode = settings.isPosterGridMode,
                    onToggleGridMode = { grid ->
                        scope.launch { app.settingsRepository.setPosterGridMode(grid) }
                    },
                    onOpenDetail = { id -> navController.navigate("detail/$id") },
                    onQuickPlusOne = { id ->
                        scope.launch { app.repository.markNextEpisodeWatched(id) }
                    },
                    onAddClick = { navController.navigate("add") },
                    onOpenSettings = { navController.navigate("settings") }
                )
            }

            composable(MainTab.CALENDAR.route) {
                CalendarScreen(
                    yearMonth = calendarMonth,
                    onChangeMonth = { calendarMonth = it },
                    calendarData = calendarData,
                    summaries = summaries,
                    observeMediaDetail = { id -> app.repository.observeMediaDetail(id) },
                    onBatchSetEpisodesOnDate = { mediaId, seasonNum, eps, watched, date ->
                        scope.launch {
                            app.repository.setEpisodesWatchedBatch(
                                mediaId = mediaId,
                                seasonNumber = seasonNum,
                                episodeNumbers = eps,
                                watched = watched,
                                watchedDate = date
                            )
                        }
                    },
                    onLogMovieOnDate = { movieItem, date ->
                        scope.launch {
                            app.repository.updateMediaItem(
                                item = movieItem.copy(
                                    watchStatus = WatchStatus.COMPLETED,
                                    completedDate = date.toString()
                                ),
                                preserveExactCompletedDate = true
                            )
                        }
                    },
                    onOpenMedia = { id -> navController.navigate("detail/$id") },
                    onAddNewMediaClick = { navController.navigate("add") }
                )
            }

            composable(MainTab.SPECTRUM.route) {
                SpectrumStatsScreen(
                    stats = stats,
                    replaySource = replaySource,
                    onOpenMedia = { id -> navController.navigate("detail/$id") }
                )
            }

            composable(MainTab.FILM_ROLL.route) {
                FilmRollScreen(
                    allNotes = allNotes,
                    summaries = summaries,
                    storageHelper = app.storageHelper,
                    onOpenMedia = { id -> navController.navigate("detail/$id") },
                    onSetEpisodeMood = { mediaId, seasonNum, epNum, mood ->
                        scope.launch {
                            app.repository.setEpisodeMood(
                                mediaId = mediaId,
                                seasonNumber = seasonNum,
                                episodeNumber = epNum,
                                moodTag = mood
                            )
                        }
                    },
                    onQuickAddNote = { mediaId, content, seasonNum, epNum, images ->
                        scope.launch {
                            app.repository.addDiaryNote(
                                mediaId = mediaId,
                                content = content,
                                seasonNumber = seasonNum,
                                episodeNumber = epNum,
                                imagePaths = images
                            )
                        }
                    },
                    onUpdateNote = { note, content, seasonNum, epNum, images ->
                        scope.launch {
                            app.repository.updateDiaryNote(
                                note = note,
                                newContent = content,
                                seasonNumber = seasonNum,
                                episodeNumber = epNum,
                                imagePaths = images
                            )
                        }
                    },
                    onDeleteNote = { noteId ->
                        scope.launch { app.repository.deleteDiaryNote(noteId) }
                    }
                )
            }

            composable("settings") {
                SettingsScreen(
                    settings = settings,
                    backupManager = app.backupManager,
                    onBack = { navController.popBackStack() },
                    onSelectMascotStar = { idx ->
                        scope.launch { app.settingsRepository.setMascotStar(idx) }
                    },
                    onSaveGithubRepo = { repo ->
                        scope.launch { app.settingsRepository.updateGithubRepo(repo) }
                    },
                    onSaveTmdbKey = { key ->
                        scope.launch { app.settingsRepository.updateTmdbApiKey(key) }
                    }
                )
            }

            composable("add") {
                AddEditMediaScreen(
                    existing = null,
                    tmdbApiKey = settings.tmdbApiKey,
                    storageHelper = app.storageHelper,
                    onBack = { navController.popBackStack() },
                    onSaveNew = { title, orig, type, status, poster, year, rating, tags, mood, seasonCounts, tmdbId ->
                        scope.launch {
                            val newId = app.repository.createMedia(
                                title = title,
                                originalTitle = orig,
                                mediaType = type,
                                watchStatus = status,
                                posterPath = poster,
                                releaseYear = year,
                                rating = rating,
                                tags = tags,
                                moodTag = mood,
                                seasonEpisodeCounts = seasonCounts,
                                tmdbId = tmdbId
                            )
                            navController.popBackStack()
                            navController.navigate("detail/$newId")
                        }
                    },
                    onSaveEdit = {}
                )
            }

            composable(
                route = "edit/{mediaId}",
                arguments = listOf(navArgument("mediaId") { type = NavType.LongType })
            ) { entry ->
                val mediaId = entry.arguments?.getLong("mediaId") ?: return@composable
                val detail by remember(mediaId) {
                    app.repository.observeMediaDetail(mediaId)
                }.collectAsState(initial = null)

                AddEditMediaScreen(
                    existing = detail,
                    tmdbApiKey = settings.tmdbApiKey,
                    storageHelper = app.storageHelper,
                    onBack = { navController.popBackStack() },
                    onSaveNew = { _, _, _, _, _, _, _, _, _, _, _ -> },
                    onSaveEdit = { updated ->
                        scope.launch {
                            app.repository.updateMediaItem(updated)
                            navController.popBackStack()
                        }
                    }
                )
            }

            composable(
                route = "detail/{mediaId}",
                arguments = listOf(navArgument("mediaId") { type = NavType.LongType })
            ) { entry ->
                val mediaId = entry.arguments?.getLong("mediaId") ?: return@composable
                val detail by remember(mediaId) {
                    app.repository.observeMediaDetail(mediaId)
                }.collectAsState(initial = null)

                DetailScreen(
                    detail = detail,
                    storageHelper = app.storageHelper,
                    onBack = { navController.popBackStack() },
                    onEditMedia = { id -> navController.navigate("edit/$id") },
                    onDeleteMedia = { id ->
                        scope.launch {
                            app.repository.deleteMediaById(id)
                            navController.popBackStack()
                        }
                    },
                    onUpdateMedia = { updated, preserveExactDate ->
                        scope.launch {
                            app.repository.updateMediaItem(updated, preserveExactDate)
                        }
                    },
                    onBatchSetEpisodes = { seasonNum, episodes, watched, watchedDate ->
                        scope.launch {
                            app.repository.setEpisodesWatchedBatch(
                                mediaId = mediaId,
                                seasonNumber = seasonNum,
                                episodeNumbers = episodes,
                                watched = watched,
                                watchedDate = watchedDate
                            )
                        }
                    },
                    onConvertSeasonWatchedDate = { seasonNum, newDate ->
                        scope.launch {
                            app.repository.updateSeasonWatchedEpisodesDate(
                                mediaId = mediaId,
                                seasonNumber = seasonNum,
                                newDate = newDate
                            )
                        }
                    },
                    onAddSeason = { epCount ->
                        scope.launch { app.repository.addSeason(mediaId, epCount) }
                    },
                    onUpdateSeasonCount = { season, newCount ->
                        scope.launch { app.repository.updateSeasonEpisodeCount(season, newCount) }
                    },
                    onUpdateSeasonMood = { season, mood ->
                        scope.launch { app.repository.updateSeasonMood(season, mood) }
                    },
                    onSetEpisodeMood = { seasonNum, epNum, mood ->
                        scope.launch { app.repository.setEpisodeMood(mediaId, seasonNum, epNum, mood) }
                    },
                    onDeleteSeason = { season ->
                        scope.launch { app.repository.deleteSeason(season) }
                    },
                    onAddNote = { content, seasonNum, epNum, images ->
                        scope.launch {
                            app.repository.addDiaryNote(
                                mediaId = mediaId,
                                content = content,
                                seasonNumber = seasonNum,
                                episodeNumber = epNum,
                                imagePaths = images
                            )
                        }
                    },
                    onUpdateNote = { note, content, seasonNum, epNum, images ->
                        scope.launch {
                            app.repository.updateDiaryNote(
                                note = note,
                                newContent = content,
                                seasonNumber = seasonNum,
                                episodeNumber = epNum,
                                imagePaths = images
                            )
                        }
                    },
                    onDeleteNote = { noteId ->
                        scope.launch { app.repository.deleteDiaryNote(noteId) }
                    }
                )
            }
        }

        if (showBottomBar) {
            FloatingPillBottomBar(
                currentRoute = currentRoute,
                onTabSelected = { tab ->
                    if (tab.route != currentRoute) {
                        navController.navigate(tab.route) {
                            popUpTo(MainTab.HOME.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                onAddClick = { navController.navigate("add") },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
