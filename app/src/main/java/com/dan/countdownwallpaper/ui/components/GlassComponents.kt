package com.dan.countdownwallpaper.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Rich, luminous blurred mesh backdrop so translucent frosted glass cards visibly refract color.
 */
@Composable
fun GlassMeshBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFD6E6FF),
                        Color(0xFFE9DDFD),
                        Color(0xFFFFDFE8),
                        Color(0xFFD4F5EC)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(1200f, 2400f)
                )
            )
    ) {
        // Vivid blurred color orbs that shine softly THROUGH every frosted glass card
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .blur(48.dp)
        ) {
            // Vivid Sky Cyan orb (top-left)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xCC38BDF8), Color(0x0038BDF8)),
                    center = Offset(size.width * 0.14f, size.height * 0.12f),
                    radius = size.width * 0.62f
                ),
                center = Offset(size.width * 0.14f, size.height * 0.12f),
                radius = size.width * 0.62f
            )
            // Warm Rose Coral orb (top-right)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xCCF472B6), Color(0x00F472B6)),
                    center = Offset(size.width * 0.90f, size.height * 0.22f),
                    radius = size.width * 0.58f
                ),
                center = Offset(size.width * 0.90f, size.height * 0.22f),
                radius = size.width * 0.58f
            )
            // Rich Periwinkle Indigo orb (center-left behind event cards)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xBB818CF8), Color(0x00818CF8)),
                    center = Offset(size.width * 0.18f, size.height * 0.62f),
                    radius = size.width * 0.65f
                ),
                center = Offset(size.width * 0.18f, size.height * 0.62f),
                radius = size.width * 0.65f
            )
            // Warm Peach-Gold orb (center-right)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xAAFBBF24), Color(0x00FBBF24)),
                    center = Offset(size.width * 0.85f, size.height * 0.54f),
                    radius = size.width * 0.50f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.54f),
                radius = size.width * 0.50f
            )
            // Fresh Emerald-Mint orb (bottom-right)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xBB34D399), Color(0x0034D399)),
                    center = Offset(size.width * 0.78f, size.height * 0.90f),
                    radius = size.width * 0.62f
                ),
                center = Offset(size.width * 0.78f, size.height * 0.90f),
                radius = size.width * 0.62f
            )
        }

        // Subtle milky veil so foreground dark ink stays effortless to read
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = 0.18f))
        )

        content()
    }
}

/**
 * Authentic translucent frosted glass panel with glossy top-left specular refraction & crisp glass rim.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    translucentAlphaTop: Float = 0.54f,
    translucentAlphaBottom: Float = 0.28f,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .shadow(
            elevation = 16.dp,
            shape = shape,
            ambientColor = Color(0x26312E81),
            spotColor = Color(0x24312E81)
        )
        .clip(shape)
        .background(
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = translucentAlphaTop),
                    Color.White.copy(alpha = translucentAlphaBottom),
                    Color.White.copy(alpha = translucentAlphaTop * 0.78f)
                )
            )
        )
        .drawBehind {
            // Subtle glossy top specular reflection band inside the glass
            val radiusPx = cornerRadius.toPx()
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.42f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.35f
                ),
                cornerRadius = CornerRadius(radiusPx, radiusPx)
            )
        }
        .border(
            width = 1.4.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.95f),
                    Color.White.copy(alpha = 0.25f),
                    Color.White.copy(alpha = 0.72f)
                )
            ),
            shape = shape
        )
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Column(
        modifier = baseModifier.padding(contentPadding),
        content = content
    )
}

/**
 * Liquid Crystal gradient CTA button with glossy glass reflection.
 */
@Composable
fun GlassPrimaryButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = Color(0x4D4F46E5),
                spotColor = Color(0x554F46E5)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF4F46E5),
                        Color(0xFF7C3AED)
                    )
                )
            )
            .drawBehind {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.36f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.52f
                    ),
                    cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
                )
            }
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.75f),
                        Color.White.copy(alpha = 0.15f)
                    )
                ),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Translucent frosted glass chip.
 */
@Composable
fun GlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                if (selected) {
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF4F46E5),
                            Color(0xFF7C3AED)
                        )
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.55f),
                            Color.White.copy(alpha = 0.28f)
                        )
                    )
                }
            )
            .border(
                width = 1.1.dp,
                color = if (selected) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.85f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            color = if (selected) Color.White else Color(0xFF1E293B)
        )
    }
}

/**
 * Floating translucent frosted glass pill tab bar.
 */
@Composable
fun GlassPillTabs(
    tabs: List<Pair<String, ImageVector>>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val outerShape = RoundedCornerShape(22.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = outerShape,
                ambientColor = Color(0x20312E81),
                spotColor = Color(0x20312E81)
            )
            .clip(outerShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.45f),
                        Color.White.copy(alpha = 0.24f)
                    )
                )
            )
            .border(
                width = 1.3.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.92f),
                        Color.White.copy(alpha = 0.35f)
                    )
                ),
                shape = outerShape
            )
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        tabs.forEachIndexed { index, (title, icon) ->
            val isSelected = selectedIndex == index
            val pillShape = RoundedCornerShape(17.dp)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (isSelected) {
                            Modifier
                                .shadow(
                                    elevation = 6.dp,
                                    shape = pillShape,
                                    ambientColor = Color(0x264F46E5),
                                    spotColor = Color(0x2E4F46E5)
                                )
                                .clip(pillShape)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.92f),
                                            Color.White.copy(alpha = 0.72f)
                                        )
                                    )
                                )
                                .border(1.2.dp, Color.White, pillShape)
                        } else {
                            Modifier.clip(pillShape)
                        }
                    )
                    .clickable { onSelect(index) }
                    .padding(vertical = 10.dp, horizontal = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) Color(0xFF4F46E5) else Color(0xFF475569),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isSelected) Color(0xFF0F172A) else Color(0xFF475569)
                )
            }
        }
    }
}

@Composable
fun GlassSectionTitle(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.65f))
                .border(1.dp, Color.White.copy(alpha = 0.9f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF4F46E5),
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )
    }
}
