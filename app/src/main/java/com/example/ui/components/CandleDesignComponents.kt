package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.CardActivePill
import com.example.ui.theme.CardCharcoal
import com.example.ui.theme.CardCharcoalElevated
import com.example.ui.theme.DockActivePill
import com.example.ui.theme.DockBackground
import com.example.ui.theme.MagentaAccent
import com.example.ui.theme.PurpleDeep
import com.example.ui.theme.SerifDisplayFamily
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryLight
import com.example.ui.theme.VioletSoftText

data class DockNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val showBadgeDot: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun FloatingBottomDock(
    items: List<DockNavItem>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(36.dp),
            color = DockBackground.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, SubtleBorder),
            shadowElevation = 16.dp,
            modifier = Modifier.shadow(16.dp, RoundedCornerShape(36.dp))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val pillColor by animateColorAsState(
                        targetValue = if (item.selected) DockActivePill else Color.Transparent,
                        animationSpec = spring(),
                        label = "dockPillColor"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (item.selected) TextPrimary else TextMuted,
                        animationSpec = spring(),
                        label = "dockIconTint"
                    )

                    Box(
                        modifier = Modifier
                            .testTag("dock_${item.id}")
                            .minimumInteractiveComponentSize()
                            .height(48.dp)
                            .width(66.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(pillColor)
                            .clickable(onClick = item.onClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = iconTint,
                                modifier = Modifier.size(23.dp)
                            )
                            if (item.showBadgeDot) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = 3.dp, y = (-2).dp)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(BadgeRed)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CircularHeaderButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color = TextPrimary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(42.dp)
            .clip(CircleShape)
            .background(CardCharcoal)
            .border(1.dp, SubtleBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun StatCapsulePill(
    icon: ImageVector,
    iconTint: Color,
    valueText: String,
    contentDescription: String,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = CardCharcoal,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = modifier
            .clip(CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = valueText,
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun EditorialFilterPill(
    label: String,
    selected: Boolean,
    badgeCount: Int = 0,
    leadingIcon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) CardActivePill else CardCharcoal,
        animationSpec = spring(),
        label = "chipBg"
    )
    val borderColor = if (selected) Color(0xFF52525B) else SubtleBorder

    Box(
        modifier = modifier
            .padding(top = if (badgeCount > 0) 6.dp else 0.dp, end = if (badgeCount > 0) 4.dp else 0.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = bgColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onClick)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (selected) TextPrimary else TextSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = label,
                    color = if (selected) TextPrimary else TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                )
            }
        }

        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 3.dp, y = (-5).dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(BadgeRed),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (badgeCount > 99) "99" else "$badgeCount",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun GradientActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF7E22CE),
            VioletPrimary,
            MagentaAccent
        )
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(gradient)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = text,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun FeaturedScannerBanner(
    title: String,
    subtitle: String,
    badgeLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bannerGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF230A49),
            Color(0xFF4C1D95),
            Color(0xFF7E22CE)
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(bannerGradient)
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        // Subtle atmospheric cube & sparkle canvas art on right side (inspired by Candle Premium card)
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            // Soft stars/dots
            val starOffsets = listOf(
                Offset(w * 0.14f, h * 0.22f),
                Offset(w * 0.35f, h * 0.15f),
                Offset(w * 0.56f, h * 0.30f),
                Offset(w * 0.72f, h * 0.18f),
                Offset(w * 0.88f, h * 0.78f),
                Offset(w * 0.45f, h * 0.85f)
            )
            starOffsets.forEachIndexed { i, pos ->
                drawCircle(
                    color = Color.White.copy(alpha = if (i % 2 == 0) 0.18f else 0.10f),
                    radius = if (i % 2 == 0) 2.5f else 1.8f,
                    center = pos
                )
            }

            // Translucent rotated cube wireframe accents on the right
            rotate(degrees = 18f, pivot = Offset(w * 0.86f, h * 0.32f)) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.08f),
                    topLeft = Offset(w * 0.76f, h * 0.10f),
                    size = Size(58.dp.toPx(), 58.dp.toPx()),
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
            rotate(degrees = -14f, pivot = Offset(w * 0.82f, h * 0.76f)) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.06f),
                    topLeft = Offset(w * 0.72f, h * 0.54f),
                    size = Size(44.dp.toPx(), 44.dp.toPx()),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.14f)
            ) {
                Text(
                    text = badgeLabel,
                    color = VioletSoftText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                fontFamily = SerifDisplayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 29.sp,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = subtitle,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = VioletSoftText.copy(alpha = 0.9f),
                modifier = Modifier.fillMaxWidth(0.84f)
            )
        }
    }
}
