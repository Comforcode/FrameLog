package com.framelog.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.framelog.app.BuildConfig
import com.framelog.app.data.BackupManager
import com.framelog.app.data.GitHubUpdater
import com.framelog.app.data.ReleaseUpdateInfo
import com.framelog.app.data.UserSettings
import com.framelog.app.ui.components.AuraGlowHeaderBackdrop
import com.framelog.app.ui.components.MonoMetricPill
import com.framelog.app.ui.theme.AuraCoral
import com.framelog.app.ui.theme.AuraCyan
import com.framelog.app.ui.theme.AuraLime
import com.framelog.app.ui.theme.AuraPink
import com.framelog.app.ui.theme.BorderSubtle
import com.framelog.app.ui.theme.CardDark
import com.framelog.app.ui.theme.CardElevated
import com.framelog.app.ui.theme.SurfaceDark
import com.framelog.app.ui.theme.TextMuted
import com.framelog.app.ui.theme.TextPrimary
import com.framelog.app.ui.theme.TextSecondary
import com.framelog.app.ui.theme.VoidBlack
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun SettingsScreen(
    settings: UserSettings,
    backupManager: BackupManager,
    onSaveGithubRepo: (String) -> Unit,
    onSaveTmdbKey: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var repoInput by remember(settings.githubRepo) { mutableStateOf(settings.githubRepo) }
    var tmdbInput by remember(settings.tmdbApiKey) { mutableStateOf(settings.tmdbApiKey) }

    var updateStatusText by remember { mutableStateOf<String?>(null) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var pendingRelease by remember { mutableStateOf<ReleaseUpdateInfo?>(null) }
    var downloadProgress by remember { mutableFloatStateOf(-1f) }

    var backupMessage by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                backupMessage = "正在打包导出片单与剧照..."
                runCatching { backupManager.exportToZipUri(uri) }
                    .onSuccess { count -> backupMessage = "备份成功！已导出 $count 部作品及全部剧照" }
                    .onFailure { backupMessage = "备份失败：${it.message}" }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                backupMessage = "正在恢复本地备份..."
                runCatching { backupManager.importFromZipUri(uri) }
                    .onSuccess { count -> backupMessage = "恢复成功！已还原 $count 部作品与进度" }
                    .onFailure { backupMessage = "恢复失败：${it.message}" }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        AuraGlowHeaderBackdrop(
            primaryColor = AuraCyan,
            secondaryColor = AuraLime,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("设置与更新", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Text("数据全保存在手机本地 · 零服务器费用", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    MonoMetricPill(text = "v${BuildConfig.VERSION_NAME}", accent = AuraLime)
                }
            }

            // GitHub Releases In-App Updater
            item {
                SettingsCard(title = "GitHub 应用内无损更新", subtitle = "检查 GitHub Releases 最新版并直接下载覆盖安装，不会丢失本地数据") {
                    OutlinedTextField(
                        value = repoInput,
                        onValueChange = { repoInput = it },
                        label = { Text("GitHub 仓库（格式：用户名/FrameLog）") },
                        placeholder = { Text("例如：yourname/FrameLog", color = TextMuted) },
                        singleLine = true,
                        colors = settingsFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            enabled = repoInput.isNotBlank() && !isCheckingUpdate,
                            onClick = {
                                onSaveGithubRepo(repoInput)
                                scope.launch {
                                    isCheckingUpdate = true
                                    updateStatusText = "正在连接 GitHub 检查最新版本..."
                                    runCatching { GitHubUpdater.checkLatestRelease(repoInput) }
                                        .onSuccess { info ->
                                            if (info.hasNewerVersion) {
                                                updateStatusText = "发现新版本 ${info.tagName}！"
                                                pendingRelease = info
                                            } else {
                                                updateStatusText = "当前已是最新版本 (${info.tagName})"
                                            }
                                        }
                                        .onFailure {
                                            updateStatusText = it.message ?: "检查更新失败"
                                        }
                                    isCheckingUpdate = false
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AuraLime, contentColor = VoidBlack),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isCheckingUpdate) "检查中..." else "检查更新", fontWeight = FontWeight.Bold)
                        }

                        if (repoInput != settings.githubRepo) {
                            Button(
                                onClick = { onSaveGithubRepo(repoInput) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CardElevated, contentColor = TextPrimary)
                            ) { Text("保存") }
                        }
                    }

                    if (downloadProgress in 0f..1f) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LinearProgressIndicator(
                                progress = { downloadProgress },
                                color = AuraCoral,
                                trackColor = CardElevated,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                            )
                            Text(
                                text = "正在下载安装包 ${(downloadProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = AuraCoral
                            )
                        }
                    }

                    updateStatusText?.let {
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = AuraLime)
                    }
                }
            }

            // Local Backup & Restore
            item {
                SettingsCard(title = "本地备份与恢复", subtitle = "将片单、追剧进度、碎碎念和全部剧照打包为单个 ZIP 文件，换手机也能完整迁移") {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                exportLauncher.launch("FrameLog-backup-${LocalDate.now()}.zip")
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CardElevated, contentColor = AuraLime),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("导出备份", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                importLauncher.launch(arrayOf("application/zip", "application/octet-stream"))
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CardElevated, contentColor = AuraCoral),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("恢复备份", fontWeight = FontWeight.Bold)
                        }
                    }

                    backupMessage?.let {
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = AuraPink)
                    }
                }
            }

            // Optional TMDB API Key
            item {
                SettingsCard(
                    title = "TMDB 搜剧自动填充（可选 · 免费）",
                    subtitle = "不填也能 100% 离线手动使用。填写个人免费的 TMDB API Key 后，添加作品时可直接搜剧名自动拉取海报、年份、季数与每季集数。"
                ) {
                    OutlinedTextField(
                        value = tmdbInput,
                        onValueChange = { tmdbInput = it },
                        label = { Text("TMDB API Key (v3 auth)") },
                        placeholder = { Text("留空则使用纯本地手动模式", color = TextMuted) },
                        singleLine = true,
                        colors = settingsFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onSaveTmdbKey(tmdbInput) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CardElevated, contentColor = TextPrimary)
                    ) {
                        Text("保存 TMDB 配置")
                    }
                }
            }
        }
    }

    // Release Update Dialog
    pendingRelease?.let { release ->
        AlertDialog(
            onDismissRequest = { pendingRelease = null },
            containerColor = CardDark,
            title = { Text("发现新版本 ${release.tagName}", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = release.releaseNotes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "覆盖安装后将完整保留你的所有本地片单、追剧进度与剧照。",
                        style = MaterialTheme.typography.labelSmall,
                        color = AuraLime
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = release.apkDownloadUrl.isNotBlank(),
                    onClick = {
                        val url = release.apkDownloadUrl
                        pendingRelease = null
                        scope.launch {
                            downloadProgress = 0f
                            updateStatusText = "正在下载 ${release.tagName}..."
                            runCatching {
                                val apk = GitHubUpdater.downloadApk(context, url) { p ->
                                    downloadProgress = p
                                }
                                GitHubUpdater.installApk(context, apk)
                            }.onSuccess {
                                updateStatusText = "下载完成，已唤起系统安装器"
                            }.onFailure {
                                updateStatusText = "下载/安装失败：${it.message}"
                            }
                            downloadProgress = -1f
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuraLime, contentColor = VoidBlack)
                ) {
                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("下载并更新")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRelease = null }) { Text("稍后", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardDark)
            .border(1.dp, BorderSubtle, RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        content()
    }
}

@Composable
private fun settingsFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AuraLime,
    unfocusedBorderColor = BorderSubtle,
    focusedContainerColor = SurfaceDark,
    unfocusedContainerColor = SurfaceDark,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = AuraLime,
    unfocusedLabelColor = TextSecondary
)
