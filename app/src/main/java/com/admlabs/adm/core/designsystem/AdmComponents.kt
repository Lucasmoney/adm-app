package com.admlabs.adm.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Starry midnight-purple space canvas used across all ADM screens.
 */
@Composable
fun AdmStarryBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AdmColors.CanvasGradient)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stars = listOf(
                0.08f to 0.06f, 0.22f to 0.12f, 0.78f to 0.09f, 0.91f to 0.18f,
                0.15f to 0.34f, 0.86f to 0.42f, 0.06f to 0.62f, 0.93f to 0.67f,
                0.31f to 0.78f, 0.68f to 0.83f, 0.48f to 0.22f, 0.62f to 0.14f
            )
            stars.forEachIndexed { idx, (fx, fy) ->
                val radius = if (idx % 3 == 0) 2.6f else 1.5f
                val color = if (idx % 4 == 0) AdmColors.Cyan.copy(alpha = 0.55f) else AdmColors.TextPrimary.copy(alpha = 0.35f)
                drawCircle(color = color, radius = radius, center = Offset(size.width * fx, size.height * fy))
            }
            // Subtle violet nebula glow top center
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AdmColors.PurplePrimary.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.18f),
                    radius = size.width * 0.7f
                ),
                radius = size.width * 0.7f,
                center = Offset(size.width * 0.5f, size.height * 0.18f)
            )
        }
        content()
    }
}

/**
 * Pixelated ADM brand logo with golden crown matching Splash & Login in REFERENCE_OFFICIAL.jpg.
 */
@Composable
fun AdmLogo(
    compact: Boolean = false,
    showSlogan: Boolean = true
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        PixelIcon(
            type = PixelIconType.CROWN,
            size = if (compact) 34.dp else 46.dp
        )
        Text(
            text = "ADM",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Black,
            fontSize = if (compact) 32.sp else 46.sp,
            letterSpacing = if (compact) 3.sp else 5.sp,
            color = AdmColors.TextPrimary
        )
        if (showSlogan) {
            Text(
                text = "YOUR LIFE. YOUR QUEST.",
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (compact) 11.sp else 13.sp,
                letterSpacing = 1.6.sp,
                color = AdmColors.Gold
            )
        }
    }
}

@Composable
fun AdmCard(
    modifier: Modifier = Modifier,
    borderColor: Color = AdmColors.BorderDefault,
    backgroundColor: Color = AdmColors.Card,
    cornerRadius: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val base = modifier
        .clip(shape)
        .background(backgroundColor)
        .border(1.dp, borderColor, shape)
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }
        .padding(14.dp)
    Column(modifier = base, content = content)
}

@Composable
fun AdmGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    brush: Brush = AdmColors.PrimaryGradient,
    textColor: Color = AdmColors.TextPrimary,
    leadingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(if (enabled) brush else Brush.horizontalGradient(listOf(AdmColors.SurfaceElevated, AdmColors.SurfaceElevated)))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            color = if (enabled) textColor else AdmColors.TextMuted,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

@Composable
fun AdmOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    borderColor: Color = AdmColors.BorderDefault,
    containerColor: Color = AdmColors.Card,
    textColor: Color = AdmColors.TextPrimary
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = textColor, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
fun AdmXpBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    brush: Brush = AdmColors.XpGradient
) {
    val clamped = progress.coerceIn(0f, 1f)
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(Color(0xFF281F52))
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(clamped)
                .clip(shape)
                .background(brush)
        )
    }
}

@Composable
fun AdmCoinPill(
    coins: Int,
    modifier: Modifier = Modifier,
    showPlus: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .clip(shape)
            .background(AdmColors.Card)
            .border(1.dp, AdmColors.Gold.copy(alpha = 0.5f), shape)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PixelIcon(type = PixelIconType.COIN, size = 16.dp)
        Spacer(Modifier.width(5.dp))
        Text(
            text = "%,d".format(coins).replace(',', '.'),
            color = AdmColors.Gold,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp
        )
        if (showPlus) {
            Spacer(Modifier.width(4.dp))
            Text("+", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
fun AdmQuestCheckbox(
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(7.dp)
    Box(
        modifier = modifier
            .size(24.dp)
            .clip(shape)
            .background(if (checked) AdmColors.PurplePrimary else Color.Transparent)
            .border(2.dp, if (checked) AdmColors.PurpleGlow else AdmColors.BorderGlow, shape)
            .clickable(onClick = onToggle),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Concluída",
                tint = AdmColors.TextPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun AdmFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (selected) AdmColors.PurplePrimary else AdmColors.Card)
            .border(1.dp, if (selected) AdmColors.PurpleGlow else AdmColors.BorderDefault, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) AdmColors.TextPrimary else AdmColors.TextSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AdmProgressRing(
    percent: Int,
    subtitle: String,
    modifier: Modifier = Modifier,
    size: Dp = 118.dp
) {
    val sweep = (percent.coerceIn(0, 100) / 100f) * 360f
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            drawArc(
                color = Color(0xFF281F52),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                brush = AdmColors.CyanGradient,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percent%",
                color = AdmColors.TextPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp
            )
            Text(
                text = subtitle,
                color = AdmColors.TextSecondary,
                fontSize = 10.sp
            )
        }
    }
}

data class BottomNavItem(val route: String, val label: String, val icon: ImageVector)

val AdmBottomNavItems = listOf(
    BottomNavItem("home", "Início", Icons.Rounded.Home),
    BottomNavItem("quests", "Quests", Icons.Rounded.Checklist),
    BottomNavItem("calendar", "Calendário", Icons.Rounded.CalendarMonth),
    BottomNavItem("more", "Mais", Icons.Rounded.Menu)
)

/**
 * Fixed 4-item bottom navigation matching REFERENCE_OFFICIAL.jpg exactly.
 */
@Composable
fun AdmBottomNavigation(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AdmColors.BgDeep)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(AdmColors.BorderDefault.copy(alpha = 0.7f))
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AdmBottomNavItems.forEach { item ->
                val isSelected = currentRoute == item.route ||
                    (item.route == "more" && (currentRoute in setOf(
                        "inventory", "shop", "assistant", "chat", "stats", "settings",
                        "notifications", "profile", "campaigns", "rewards", "seasons", "integrations", "focus",
                        "character_studio", "pet_collection", "egg_hatch", "food_care", "bestiary", "mount_stable"
                    ) || currentRoute.startsWith("pet_detail/")))
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onNavigate(item.route) }
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) AdmColors.PurplePrimary.copy(alpha = 0.28f) else Color.Transparent)
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (isSelected) AdmColors.TextPrimary else AdmColors.TextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        color = if (isSelected) AdmColors.TextPrimary else AdmColors.TextMuted,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
