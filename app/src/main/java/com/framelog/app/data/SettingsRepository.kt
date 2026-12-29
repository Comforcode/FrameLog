package com.framelog.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.framelog.app.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "framelog_settings")

data class UserSettings(
    val githubRepo: String = BuildConfig.DEFAULT_GITHUB_REPO,
    val tmdbApiKey: String = "",
    val isPosterGridMode: Boolean = false
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val GITHUB_REPO = stringPreferencesKey("github_repo")
        val TMDB_API_KEY = stringPreferencesKey("tmdb_api_key")
        val POSTER_GRID_MODE = booleanPreferencesKey("poster_grid_mode")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val savedRepo = prefs[Keys.GITHUB_REPO]
        UserSettings(
            githubRepo = if (savedRepo.isNullOrBlank()) BuildConfig.DEFAULT_GITHUB_REPO else savedRepo,
            tmdbApiKey = prefs[Keys.TMDB_API_KEY] ?: "",
            isPosterGridMode = prefs[Keys.POSTER_GRID_MODE] ?: false
        )
    }

    suspend fun updateGithubRepo(repo: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.GITHUB_REPO] = repo.trim().removePrefix("https://github.com/").trim('/')
        }
    }

    suspend fun updateTmdbApiKey(apiKey: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TMDB_API_KEY] = apiKey.trim()
        }
    }

    suspend fun setPosterGridMode(isGrid: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.POSTER_GRID_MODE] = isGrid
        }
    }
}
