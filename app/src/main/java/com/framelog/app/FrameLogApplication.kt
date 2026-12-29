package com.framelog.app

import android.app.Application
import com.framelog.app.data.BackupManager
import com.framelog.app.data.FrameLogRepository
import com.framelog.app.data.MediaStorageHelper
import com.framelog.app.data.SettingsRepository
import com.framelog.app.data.local.FrameLogDatabase

class FrameLogApplication : Application() {
    val database by lazy { FrameLogDatabase.getInstance(this) }
    val repository by lazy { FrameLogRepository(database) }
    val storageHelper by lazy { MediaStorageHelper(this) }
    val settingsRepository by lazy { SettingsRepository(this) }
    val backupManager by lazy { BackupManager(this, database, storageHelper) }
}
