package com.framelog.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraRoll
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Theaters
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.framelog.app.R
import com.framelog.app.ui.theme.AuraCoral
import com.framelog.app.ui.theme.AuraLime
import com.framelog.app.ui.theme.AuraViolet
import com.framelog.app.ui.theme.BentoMint
import com.framelog.app.ui.theme.BorderSubtle
import com.framelog.app.ui.theme.CardDark
import com.framelog.app.ui.theme.InkDark
import com.framelog.app.ui.theme.MonoFont
import com.framelog.app.ui.theme.StarAssetBg
import com.framelog.app.ui.theme.TextPrimary
import com.framelog.app.ui.theme.TextSecondary
import com.framelog.app.ui.theme.accentForIndex
import java.io.File

/**
 * Complete 8-star Nano Banana 3D sculpture set (4 positive/cozy + 4 intense/negative).
 */
enum class NanoStarStyle(
    val moodLabel: String,
    val englishName: String,
    @DrawableRes val resId: Int,
    val accent: Color,
    val colorHex: Long
) {
    FROSTED("神作", "Frosted", R.drawable.star_frosted, Color(0xFF62D8FF), 0xFF62D8FF),
    SUNSET("上头", "Sunset", R.drawable.star_sunset, Color(0xFFFF9A3C), 0xFFFF9A3C),
    AURORA("治愈", "Aurora", R.drawable.star_aurora, Color(0xFFC77DFF), 0xFFC77DFF),
    QUICKSAND("下饭", "Quicksand", R.drawable.star_quicksand, Color(0xFFFFD166), 0xFFFFD166),
    CATHODE("烧脑", "Cathode", R.drawable.star_cathode, Color(0xFF5AFF6C), 0xFF5AFF6C),
    TEAR("催泪", "DeepTear", R.drawable.star_tear, Color(0xFF5B8CFF), 0xFF5B8CFF),
    TITANIUM("无聊", "Titanium", R.drawable.star_titanium, Color(0xFF969CB2), 0xFF969CB2),
    CRIMSON("踩雷", "Crimson", R.drawable.star_crimson, Color(0xFFFF483B), 0xFFFF483B);

    companion object {
        fun fromIndex(index: Int): NanoStarStyle =
            entries[(index and 0x7FFFFFFF) % entries.size]

        fun fromMood(mood: String): NanoStarStyle? =
            entries.firstOrNull { it.moodLabel == mood }
    }
}

@Composable
fun NanoStarBadgeImage(
    style: NanoStarStyle,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp
) {
    Image(
        painter = painterResource(id = style.resId),
        contentDescription = style.moodLabel,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(StarAssetBg)
    )
}

/**
 * 2x4 Grid of all 8 Nano Banana 3D mood stars (used in DetailScreen, AddEditMediaScreen & Settings).
 */
@Composable
fun NanoStarMoodGrid(
    selectedMood: String,
    onSelectMood: (NanoStarStyle) -> Unit,
    modifier: Modifier = Modifier,
    useEnglishLabel: Boolean = false,
    selectedIndex: Int? = null
) {
    val rows = NanoStarStyle.entries.chunked(4)
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        rows.forEachIndexed { rowIdx, rowStars ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowStars.forEachIndexed { colIdx, star ->
                    val flatIdx = rowIdx * 4 + colIdx
                    val isSelected = if (selectedIndex != null) {
                        selectedIndex == flatIdx
                    } else {
                        selectedMood == star.moodLabel
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(CardDark)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) star.accent else Color.White.copy(alpha = 0.07f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { onSelectMood(star) }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                    ) {
                        NanoStarBadgeImage(
                            style = star,
                            cornerRadius = 13.dp,
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = if (useEnglishLabel) star.moodLabel else star.moodLabel,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) star.accent else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PosterImage(
    posterPath: String,
    title: String,
    accentIndex: Int,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp
) {
    val accent = accentForIndex(accentIndex)
    val shape = RoundedCornerShape(cornerRadius)
    val model: Any? = when {
        posterPath.isBlank() -> null
        posterPath.startsWith("http://") || posterPath.startsWith("https://") -> posterPath
        else -> File(posterPath).takeIf { it.exists() } ?: posterPath
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.42f),
                        AuraViolet.copy(alpha = 0.25f),
                        CardDark
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.1f), shape),
        contentAlignment = Alignment.Center
    ) {
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Theaters,
                    contentDescription = null,
                    tint = TextPrimary.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = title.take(8),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary.copy(alpha = 0.9f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun P2AuraHeroContainer(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .drawBehind {
                drawRect(color = Color(0xFF2B1838))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFF49B8), Color.Transparent),
                        center = Offset(size.width * 0.16f, size.height * 0.15f),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.16f, size.height * 0.15f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFD8FF56), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.18f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.88f, size.height * 0.18f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFF833A), Color.Transparent),
                        center = Offset(size.width * 0.22f, size.height * 0.92f),
                        radius = size.width * 0.68f
                    ),
                    radius = size.width * 0.68f,
                    center = Offset(size.width * 0.22f, size.height * 0.92f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF4C6FFF), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.92f),
                        radius = size.width * 0.6f
                    ),
                    radius = size.width * 0.6f,
                    center = Offset(size.width * 0.88f, size.height * 0.92f)
                )
            },
        content = content
    )
}

@Composable
fun P3DitherHeaderBanner(
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(22.dp))
            .drawBehind {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFE5FA75),
                            Color(0xFF8FF2D4),
                            Color(0xFFF9A48B)
                        )
                    )
                )
                val step = 6.dp.toPx()
                val dotR = 0.9.dp.toPx()
                var y = step / 2f
                while (y < size.height) {
                    var x = step / 2f
                    while (x < size.width) {
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.11f),
                            radius = dotR,
                            center = Offset(x, y)
                        )
                        x += step
                    }
                    y += step
                }
            }
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(24.dp)
                .border(1.5.dp, InkDark, RoundedCornerShape(3.dp))
                .clickable { onClose() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "×",
                fontFamily = MonoFont,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                color = InkDark
            )
        }

        Text(
            text = title,
            fontFamily = MonoFont,
            fontWeight = FontWeight.Black,
            fontSize = 17.sp,
            color = InkDark,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
fun P3RetroBevelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                        center = center,
                        radius = size.maxDimension * 0.72f
                    ),
                    radius = size.maxDimension * 0.72f,
                    center = center
                )
            }
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .background(Color(0xFFE6E7EE))
                .drawBehind {
                    val stroke = 2.5.dp.toPx()
                    drawRect(Color.White, Offset.Zero, Size(size.width, stroke))
                    drawRect(Color.White, Offset.Zero, Size(stroke, size.height))
                    drawRect(Color(0xFF5A5B6B), Offset(0f, size.height - stroke), Size(size.width, stroke))
                    drawRect(Color(0xFF5A5B6B), Offset(size.width - stroke, 0f), Size(stroke, size.height))
                }
                .clickable { onClick() }
                .padding(horizontal = 28.dp, vertical = 11.dp)
        ) {
            Text(
                text = text,
                fontFamily = MonoFont,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = InkDark
            )
        }
    }
}

@Composable
fun FilmStripGallery(
    imagePaths: List<String>,
    onImageClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (imagePaths.isEmpty()) return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF070709))
            .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
            .padding(vertical = 6.dp)
    ) {
        FilmSprocketRow()
        Spacer(Modifier.height(6.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(imagePaths) { path ->
                val model: Any = File(path).takeIf { it.exists() } ?: path
                Box(
                    modifier = Modifier
                        .width(156.dp)
                        .height(94.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(CardDark)
                        .border(1.dp, Color(0xFF262630), RoundedCornerShape(4.dp))
                        .clickable { onImageClick(path) }
                ) {
                    AsyncImage(
                        model = model,
                        contentDescription = "剧照",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        FilmSprocketRow()
    }
}

@Composable
private fun FilmSprocketRow() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(7.dp)
            .padding(horizontal = 8.dp)
    ) {
        val holeW = 8.dp.toPx()
        val holeH = 5.dp.toPx()
        val gap = 9.dp.toPx()
        var x = 0f
        while (x + holeW <= size.width) {
            drawRoundRect(
                color = Color(0xFF332D26),
                topLeft = Offset(x, (size.height - holeH) / 2f),
                size = Size(holeW, holeH),
                cornerRadius = CornerRadius(1.8.dp.toPx(), 1.8.dp.toPx())
            )
            x += holeW + gap
        }
    }
}

enum class MainTab(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "片单", Icons.Rounded.Home),
    CALENDAR("calendar", "月历", Icons.Rounded.CalendarMonth),
    SPECTRUM("spectrum", "光谱", Icons.Rounded.AutoGraph),
    FILM_ROLL("filmroll", "胶片", Icons.Rounded.CameraRoll)
}

@Composable
fun FloatingPillBottomBar(
    currentRoute: String,
    onTabSelected: (MainTab) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(54.dp)
                .clip(CircleShape)
                .background(Color(0xFF1A1A22).copy(alpha = 0.94f))
                .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (selected) Color.White.copy(alpha = 0.14f) else Color.Transparent)
                        .clickable { onTabSelected(tab) }
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (selected) Color.White else TextSecondary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(BentoMint, AuraLime, AuraCoral)
                    )
                )
                .clickable { onAddClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "添加影片",
                tint = InkDark,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
fun MonoMetricPill(
    text: String,
    accent: Color = AuraLime,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        fontFamily = MonoFont,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        color = accent,
        modifier = modifier
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.14f))
            .padding(horizontal = 9.dp, vertical = 3.dp)
    )
}
