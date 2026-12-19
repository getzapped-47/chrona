package app.chrona.oss.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.chrona.oss.ui.theme.ChronaTokens

/**
 * Ambient light field sitting softly behind the entire app so every Liquid Glass
 * card, top pill, drawer, and key genuinely catches light and depth.
 * Keeps contrast calm and AMOLED-friendly.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val ext = ChronaTokens.colors
    val baseBg = MaterialTheme.colorScheme.background

    Box(modifier = modifier.fillMaxSize().background(baseBg)) {
        if (!ext.isAmoled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Top-left cool sapphire wash
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = if (ext.isDark) {
                            listOf(Color(0x360A84FF), Color.Transparent)
                        } else {
                            listOf(Color(0x285AC8FA), Color.Transparent)
                        },
                        center = Offset(w * 0.12f, h * 0.08f),
                        radius = w * 0.92f
                    ),
                    center = Offset(w * 0.12f, h * 0.08f),
                    radius = w * 0.92f
                )

                // Mid-right subtle indigo/violet depth wash
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = if (ext.isDark) {
                            listOf(Color(0x295E5CE6), Color.Transparent)
                        } else {
                            listOf(Color(0x1C7B61FF), Color.Transparent)
                        },
                        center = Offset(w * 0.92f, h * 0.42f),
                        radius = w * 0.85f
                    ),
                    center = Offset(w * 0.92f, h * 0.42f),
                    radius = w * 0.85f
                )

                // Lower-left warm subtle amber/teal refraction balance
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = if (ext.isDark) {
                            listOf(Color(0x1F30D158), Color.Transparent)
                        } else {
                            listOf(Color(0x1AFFFFFF), Color.Transparent)
                        },
                        center = Offset(w * 0.22f, h * 0.88f),
                        radius = w * 0.78f
                    ),
                    center = Offset(w * 0.22f, h * 0.88f),
                    radius = w * 0.78f
                )
            }
        }
        content()
    }
}

/**
 * Optical Liquid Glass container featuring:
 * - Translucent smoked/crystal fill
 * - Diagonal specular sheen gradient (top-left bright → bottom-right clear)
 * - Refractive hairline edge gradient (crisp top-lit rim)
 */
@Composable
fun LiquidGlassBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    tintColor: Color? = null,
    borderTopColor: Color? = null,
    borderBottomColor: Color? = null,
    elevation: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val ext = ChronaTokens.colors
    val fill = tintColor ?: ext.glassSurface
    val rimTop = borderTopColor ?: ext.glassBorderTop
    val rimBottom = borderBottomColor ?: ext.glassBorderBottom

    val sheenBrush = Brush.linearGradient(
        colors = listOf(
            ext.glassSpecular,
            Color.Transparent,
            Color.Transparent
        )
    )
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            rimTop,
            rimTop.copy(alpha = rimTop.alpha * 0.35f),
            rimBottom
        )
    )

    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        )
    } else Modifier

    val shadowMod = if (elevation > 0.dp) {
        Modifier.shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = if (ext.isDark) 0.48f else 0.12f),
            spotColor = Color.Black.copy(alpha = if (ext.isDark) 0.55f else 0.15f)
        )
    } else Modifier

    Box(
        modifier = modifier
            .then(shadowMod)
            .clip(shape)
            .background(fill)
            .background(sheenBrush)
            .border(width = 0.85.dp, brush = rimBrush, shape = shape)
            .then(clickMod),
        content = content
    )
}

/**
 * Drop-in Liquid Glass Card for content groups and Apple HIG inset sections.
 */
@Composable
fun ChronaCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    containerColor: Color = ChronaTokens.colors.glassSurface,
    borderColor: Color = ChronaTokens.colors.glassBorderTop,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    LiquidGlassBox(
        modifier = modifier,
        shape = shape,
        tintColor = containerColor,
        borderTopColor = borderColor,
        elevation = if (ChronaTokens.colors.isDark) 0.dp else 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Apple iOS-style translucent segmented capsule control.
 */
@Composable
fun LiquidSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ChronaTokens.colors
    LiquidGlassBox(
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        tintColor = ext.tonal
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { index, label ->
                val active = index == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .then(
                            if (active) {
                                Modifier
                                    .background(if (ext.isDark) Color(0x42FFFFFF) else Color.White)
                                    .border(0.75.dp, ext.glassBorderTop, CircleShape)
                            } else Modifier
                        )
                        .clickable { onSelect(index) }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
