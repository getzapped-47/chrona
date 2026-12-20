package app.chrona.oss.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.chrona.oss.ui.theme.ChronaTokens

/**
 * Samsung One UI 9 Signature Squircle shape (~36% corner ratio for authentic Galaxy icon containers).
 */
val SamsungSquircle = RoundedCornerShape(percent = 36)

/**
 * Matte One UI 9 "Focus Block" container — clean solid elevated surface with prominent
 * 26dp rounded corners and whisper-subtle hairline border (no flashy rainbow orbs or glare).
 */
@Composable
fun OneUiFocusBlock(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = ChronaTokens.colors.hairline,
    contentPadding: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val surfaceMod = if (onClick != null) {
        modifier.clip(shape).clickable(onClick = onClick)
    } else modifier

    Surface(
        modifier = surfaceMod,
        shape = shape,
        color = containerColor,
        border = BorderStroke(0.75.dp, borderColor),
        tonalElevation = 0.dp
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
 * Contextual Samsung One UI 9 matte frosted-blur floating surface.
 * Used exclusively on floating overlays: top pills, bottom Finder/filter pills,
 * side drawer panel, pop-ups, and floating action pills.
 */
@Composable
fun OneUiBlurPill(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    containerColor: Color = ChronaTokens.colors.glassSurface,
    borderColor: Color = ChronaTokens.colors.glassBorderTop,
    elevation: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val ext = ChronaTokens.colors
    val shadowMod = if (elevation > 0.dp) {
        Modifier.shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = if (ext.isDark) 0.38f else 0.08f),
            spotColor = Color.Black.copy(alpha = if (ext.isDark) 0.42f else 0.10f)
        )
    } else Modifier

    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        )
    } else Modifier

    Box(
        modifier = modifier
            .then(shadowMod)
            .clip(shape)
            .background(containerColor)
            .border(0.75.dp, borderColor, shape)
            .then(clickMod),
        content = content
    )
}

/**
 * Authentic Samsung One UI 9 squircle icon badge with muted matte fill & clean glyph.
 */
@Composable
fun OneUiSquircleBadge(
    icon: ImageVector,
    contentDescription: String?,
    backgroundColor: Color,
    iconTint: Color,
    size: Dp = 36.dp,
    iconSize: Dp = 19.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(SamsungSquircle)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Drop-in ChronaCard mapped cleanly to OneUiFocusBlock for Date / Age / Shift screens.
 */
@Composable
fun ChronaCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = ChronaTokens.colors.hairline,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) = OneUiFocusBlock(
    modifier = modifier,
    shape = shape,
    containerColor = containerColor,
    borderColor = borderColor,
    contentPadding = contentPadding,
    content = content
)

/**
 * Backwards-compatible wrapper so no ambient orbs render in One UI 9 mode.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.background),
        content = content
    )
}

/**
 * Clean shim so unused references never fail compilation.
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
) = OneUiBlurPill(
    modifier = modifier,
    shape = shape,
    containerColor = tintColor ?: MaterialTheme.colorScheme.surface,
    borderColor = borderTopColor ?: ChronaTokens.colors.hairline,
    elevation = elevation,
    onClick = onClick,
    content = content
)

@Composable
fun OneUiFilterChipRow(
    content: @Composable () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth()) { content() }
}
