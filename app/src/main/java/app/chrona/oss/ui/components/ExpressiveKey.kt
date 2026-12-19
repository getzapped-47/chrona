package app.chrona.oss.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.chrona.oss.ui.theme.ChronaTokens

/**
 * Apple iOS 26 Liquid Glass circular/pill calculator key with subtle specular rim,
 * spring compression, and luminous glass sheen on press.
 */
@Composable
fun ExpressiveKey(
    label: String? = null,
    icon: ImageVector? = null,
    contentDescription: String? = null,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    restingRadius: Dp = 999.dp,
    pressedRadius: Dp = 999.dp,
    fontWeight: FontWeight = FontWeight.Normal,
    fontSizeSp: Int = 24
) {
    val ext = ChronaTokens.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "glassKeyScale"
    )
    val shape = if (restingRadius >= 100.dp) CircleShape else RoundedCornerShape(restingRadius)
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            if (pressed) Color.White.copy(alpha = 0.65f) else ext.glassBorderTop,
            ext.glassBorderBottom
        )
    )
    val sheenBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (pressed) 0.28f else if (ext.isDark) 0.14f else 0.45f),
            Color.Transparent
        )
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(containerColor)
            .background(sheenBrush)
            .border(0.8.dp, rimBrush, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription ?: label,
                    tint = contentColor
                )
            } else if (label != null) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = fontSizeSp.sp,
                        fontWeight = fontWeight,
                        fontFeatureSettings = "tnum"
                    ),
                    color = contentColor,
                    maxLines = 1
                )
            }
        }
    }
}
