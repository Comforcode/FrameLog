# FrameLog 🎬

个人观影记录 & 追剧进度日记 Android App（纯本地数据 · 零运维费用 · 支持 GitHub 应用内无损更新）。

## 核心功能

- **多季多集自由管理**：支持一键批量生成（如 6 季 × 24 集），也支持每一季单独修改集数与随时新增新一季。
- **微信相册式「滑动拖拽多选」打卡**：圆形剧集方阵支持单点打卡、长按滑动连选，或开启「滑动连选」模式直接划过 1~6 集批量标记已看。
- **总评 + 观影碎碎念 + 35mm 胶片剧照条**：支持整部作品评分、情绪徽章与总评，并可随时按集数追加碎碎念与多张剧照截图（自动排版为 35mm 电影胶片条）。
- **海报观影月历与统计**：日历格子铺上当天观看的海报缩略图，右上角白色圆标显示当天刷剧集数，点击任意日期查看当日记录。
- **全本地存储 + ZIP 备份 + 应用内无损更新**：数据全部保存在手机本地，支持一键导出/恢复含剧照的 ZIP 备份包，并内置 GitHub Releases 检查更新与覆盖安装。
- **可选 TMDB 搜剧自动填充**：在设置里填入个人免费 TMDB API Key 即可搜剧名自动拉取海报、年份、季数和每季集数（不填也能 100% 离线手动使用）。

---

## 如何传到 GitHub 并自动打包 APK

### 1. 推送代码到你的 GitHub 仓库
在 GitHub 新建一个空仓库（例如 `FrameLog`），然后在项目目录运行：

```bash
git remote add origin https://github.com/<你的用户名>/FrameLog.git
git branch -M main
git push -u origin main
```

推送后，GitHub Actions 会自动开始云端编译 APK（可在仓库的 **Actions** 页面下载测试版 APK）。

### 2. 配置固定签名证书（重要：保证以后覆盖更新不丢数据）
安卓系统要求**新旧版本使用同一个签名证书**才能直接覆盖安装并保留本地数据库。只需在本地生成一次：

```bash
keytool -genkey -v -keystore framelog-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias framelog
```

将生成的 `framelog-release.jks` 转为 Base64 字符串（PowerShell）：
```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("framelog-release.jks")) | Set-Clipboard
```

在 GitHub 仓库 → **Settings → Secrets and variables → Actions → New repository secret** 中添加 4 个 Secret：
- `KEYSTORE_BASE64`：上面复制的 Base64 字符串
- `KEYSTORE_PASSWORD`：你设置的 keystore 密码
- `KEY_ALIAS`：`framelog`
- `KEY_PASSWORD`：你设置的 key 密码

*(注意：`framelog-release.jks` 文件已被 `.gitignore` 忽略，请妥善保存在自己电脑上，不要提交到公开仓库。)*

### 3. 发布正式版本（支持 App 内一键更新）
每次想发新版时，只需打一个 `v` 开头的标签并推送：

```bash
git tag v1.0.0
git push origin v1.0.0
```

等待约 2~3 分钟，GitHub Actions 会自动把签名好的 `FrameLog-v1.0.0.apk` 发布到 **Releases** 页面。以后发布 `v1.0.1`、`v1.1.0` 时，直接在手机 App 的 **「设置 → 检查更新」** 里一键下载覆盖安装即可，所有本地片单、追剧进度和剧照都会完整保留！
