package com.framelog.app.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Theaters
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.framelog.app.ui.theme.AuraCoral
import com.framelog.app.ui.theme.AuraLime
import com.framelog.app.ui.theme.AuraPink
import com.framelog.app.ui.theme.AuraViolet
import com.framelog.app.ui.theme.BorderSubtle
import com.framelog.app.ui.theme.CardDark
import com.framelog.app.ui.theme.CardElevated
import com.framelog.app.ui.theme.MonoFont
import com.framelog.app.ui.theme.SurfaceDark
import com.framelog.app.ui.theme.TextMuted
import com.framelog.app.ui.theme.TextPrimary
import com.framelog.app.ui.theme.TextSecondary
import com.framelog.app.ui.theme.VoidBlack
import com.framelog.app.ui.theme.accentForIndex
import java.io.File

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
                        accent.copy(alpha = 0.28f),
                        CardElevated,
                        VoidBlack
                    )
                )
            )
            .border(1.dp, BorderSubtle.copy(alpha = 0.7f), shape),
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
                    tint = accent.copy(alpha = 0.85f),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = title.take(8),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Subtle mesh/aura radial glow backdrop inspired by p2 & p5.
 */
@Composable
fun AuraGlowHeaderBackdrop(
    primaryColor: Color = AuraLime,
    secondaryColor: Color = AuraPink,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryColor.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(size.width * 0.18f, size.height * 0.25f),
                radius = size.width * 0.65f
            ),
            radius = size.width * 0.65f,
            center = Offset(size.width * 0.18f, size.height * 0.25f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondaryColor.copy(alpha = 0.18f), Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.35f),
                radius = size.width * 0.55f
            ),
            radius = size.width * 0.55f,
            center = Offset(size.width * 0.85f, size.height * 0.35f)
        )
    }
}

/**
 * Glowing star-aura mood pill inspired by p5.
 */
@Composable
fun AuraMoodBadge(
    mood: String,
    accent: Color = AuraPink,
    modifier: Modifier = Modifier
) {
    if (mood.isBlank()) return
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(CircleShape)
            .background(
                Brush.horizontalGradient(
                    listOf(accent.copy(alpha = 0.22f), AuraViolet.copy(alpha = 0.18f))
                )
            )
            .border(1.dp, accent.copy(alpha = 0.55f), CircleShape)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(12.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = mood,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary
        )
    }
}

/**
 * 35mm Film Strip still gallery inspired by p10.
 * Renders horizontal stills framed with authentic film sprocket holes.
 */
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
                        .clip(RoundedCornerShape(6.dp))
                        .background(CardDark)
                        .border(1.dp, Color(0xFF262630), RoundedCornerShape(6.dp))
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
        val holeW = 9.dp.toPx()
        val holeH = 5.dp.toPx()
        val gap = 10.dp.toPx()
        var x = 0f
        while (x + holeW <= size.width) {
            drawRoundRect(
                color = Color(0xFF2A2A36),
                topLeft = Offset(x, (size.height - holeH) / 2f),
                size = Size(holeW, holeH),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            x += holeW + gap
        }
    }
}

enum class MainTab(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "片单", Icons.Rounded.Movie),
    CALENDAR("calendar", "日历", Icons.Rounded.CalendarMonth),
    SETTINGS("settings", "设置", Icons.Rounded.Settings)
}

/**
 * Floating pill navigation bar + independent circular add button (p1, p6, p7).
 */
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
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(58.dp)
                .clip(CircleShape)
                .background(SurfaceDark.copy(alpha = 0.96f))
                .border(1.dp, BorderSubtle, CircleShape)
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) CardElevated else Color.Transparent)
                        .clickable { onTabSelected(tab) }
                        .padding(horizontal = if (selected) 16.dp else 12.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (selected) AuraLime else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    if (selected) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Glowing circular Add button
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(AuraLime, AuraCoral)
                    )
                )
                .clickable { onAddClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "添加影片",
                tint = VoidBlack,
                modifier = Modifier.size(28.dp)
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
            .clip(RoundedCornerShape(8.dp))
            .background(accent.copy(alpha = 0.14f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}
