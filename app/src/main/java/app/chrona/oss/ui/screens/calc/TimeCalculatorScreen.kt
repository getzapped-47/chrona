package app.chrona.oss.ui.screens.calc

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.chrona.oss.core.calc.CalcResult
import app.chrona.oss.core.haptics.ChronaHaptics
import app.chrona.oss.ui.components.ChronaTopBar
import app.chrona.oss.ui.components.ExpressiveKey
import app.chrona.oss.ui.components.LiquidGlassBox
import app.chrona.oss.ui.components.UnitConversionStrip
import app.chrona.oss.ui.theme.ChronaTokens

/**
 * Apple iOS 26 Liquid Glass Calculator:
 * - Floating glass Menu & History orbs
 * - Whisper-clean light-weight tabular result display + live glass conversion pills
 * - Circular Liquid Glass spheres with iconic Apple Calculator Orange operators & =
 */
@Composable
fun TimeCalculatorScreen(
    expression: String,
    result: CalcResult,
    precision: Int,
    hapticsEnabled: Boolean,
    onToken: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit,
    onMenuClick: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = ChronaHaptics(view, hapticsEnabled)
    val ext = ChronaTokens.colors

    fun copyValue(text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Chrona", text))
        haptics.tick()
        Toast.makeText(context, "Copied $text", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        ChronaTopBar(
            title = "Calculator",
            onMenuClick = onMenuClick,
            actions = {
                LiquidGlassBox(
                    shape = CircleShape,
                    tintColor = ext.glassElevated,
                    elevation = 4.dp,
                    onClick = {
                        haptics.tap()
                        onOpenHistory()
                    },
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(Modifier.matchParentSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.History,
                            contentDescription = "History",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 6.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = expression.ifEmpty { "0" },
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Light,
                        fontSize = 26.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(4.dp))

                val displayText = when (result) {
                    is CalcResult.Success -> if (result.isScalar) {
                        String.format("%.${precision}f", result.scalarValue).trimEnd('0').trimEnd('.')
                    } else {
                        result.duration.formatCompact(includeDays = result.duration.absMillis >= 86_400_000L * 2)
                    }
                    is CalcResult.Error -> result.message
                    CalcResult.Empty -> "0m"
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (result is CalcResult.Success) {
                        IconButton(
                            onClick = { copyValue(displayText) },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                Icons.Rounded.ContentCopy,
                                contentDescription = "Copy result",
                                tint = ext.textTertiary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    AnimatedContent(
                        targetState = displayText,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "resultText"
                    ) { text ->
                        Text(
                            text = text,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = when {
                                    result is CalcResult.Error -> 20.sp
                                    text.length > 13 -> 34.sp
                                    text.length > 9 -> 44.sp
                                    else -> 58.sp
                                }
                            ),
                            color = if (result is CalcResult.Error) ext.coral else MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            textAlign = TextAlign.End
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                if (result is CalcResult.Success && !result.isScalar) {
                    UnitConversionStrip(
                        duration = result.duration,
                        precision = precision,
                        onChipClick = ::copyValue,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Iconic Apple Liquid Glass Spherical Keypad
            val numBg = if (ext.isDark) Color(0xA626262E) else Color(0xD9FFFFFF)
            val numFg = MaterialTheme.colorScheme.onBackground
            val utilBg = if (ext.isDark) Color(0x9E50505A) else Color(0xC7D1D1D6)
            val utilFg = if (ext.isDark) Color.White else Color(0xFF0A0A0D)
            val opBg = ext.orange
            val opFg = Color.White

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ExpressiveKey("d", containerColor = utilBg, contentColor = utilFg, fontSizeSp = 17, fontWeight = FontWeight.Medium, onClick = { haptics.tap(); onToken("d ") }, modifier = Modifier.weight(1f))
                    ExpressiveKey("h", containerColor = utilBg, contentColor = utilFg, fontSizeSp = 17, fontWeight = FontWeight.Medium, onClick = { haptics.tap(); onToken("h ") }, modifier = Modifier.weight(1f))
                    ExpressiveKey("m", containerColor = utilBg, contentColor = utilFg, fontSizeSp = 17, fontWeight = FontWeight.Medium, onClick = { haptics.tap(); onToken("m ") }, modifier = Modifier.weight(1f))
                    ExpressiveKey("s", containerColor = utilBg, contentColor = utilFg, fontSizeSp = 17, fontWeight = FontWeight.Medium, onClick = { haptics.tap(); onToken("s") }, modifier = Modifier.weight(1f))
                    ExpressiveKey("AC", containerColor = ext.coralContainer, contentColor = ext.coral, fontSizeSp = 16, fontWeight = FontWeight.SemiBold, onClick = { haptics.clear(); onClear() }, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth().height(68.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ExpressiveKey("7", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("7") }, modifier = Modifier.weight(1f))
                    ExpressiveKey("8", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("8") }, modifier = Modifier.weight(1f))
                    ExpressiveKey("9", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("9") }, modifier = Modifier.weight(1f))
                    ExpressiveKey("÷", containerColor = opBg, contentColor = opFg, fontSizeSp = 30, fontWeight = FontWeight.Medium, onClick = { haptics.tap(); onToken("÷") }, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth().height(68.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ExpressiveKey("4", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("4") }, modifier = Modifier.weight(1f))
                    ExpressiveKey("5", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("5") }, modifier = Modifier.weight(1f))
                    ExpressiveKey("6", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("6") }, modifier = Modifier.weight(1f))
                    ExpressiveKey("×", containerColor = opBg, contentColor = opFg, fontSizeSp = 30, fontWeight = FontWeight.Medium, onClick = { haptics.tap(); onToken("×") }, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth().height(68.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ExpressiveKey("1", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("1") }, modifier = Modifier.weight(1f))
                    ExpressiveKey("2", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("2") }, modifier = Modifier.weight(1f))
                    ExpressiveKey("3", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("3") }, modifier = Modifier.weight(1f))
                    ExpressiveKey("−", containerColor = opBg, contentColor = opFg, fontSizeSp = 30, fontWeight = FontWeight.Medium, onClick = { haptics.tap(); onToken("−") }, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth().height(68.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ExpressiveKey(":", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken(":") }, modifier = Modifier.weight(0.95f))
                    ExpressiveKey("0", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("0") }, modifier = Modifier.weight(1f))
                    ExpressiveKey(".", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken(".") }, modifier = Modifier.weight(0.95f))
                    ExpressiveKey(
                        icon = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "Backspace",
                        containerColor = utilBg,
                        contentColor = utilFg,
                        onClick = { haptics.tick(); onBackspace() },
                        modifier = Modifier.weight(1f)
                    )
                    ExpressiveKey("+", containerColor = opBg, contentColor = opFg, fontSizeSp = 30, fontWeight = FontWeight.Medium, onClick = { haptics.tap(); onToken("+") }, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth().height(58.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ExpressiveKey("(", containerColor = utilBg, contentColor = utilFg, fontSizeSp = 19, onClick = { haptics.tap(); onToken("(") }, modifier = Modifier.weight(0.95f))
                    ExpressiveKey(")", containerColor = utilBg, contentColor = utilFg, fontSizeSp = 19, onClick = { haptics.tap(); onToken(")") }, modifier = Modifier.weight(0.95f))
                    ExpressiveKey(
                        label = "=",
                        containerColor = opBg,
                        contentColor = opFg,
                        fontSizeSp = 30,
                        fontWeight = FontWeight.SemiBold,
                        onClick = { haptics.confirm(); onEquals() },
                        modifier = Modifier.weight(3.1f)
                    )
                }
            }
        }
    }
}
