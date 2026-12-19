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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.chrona.oss.core.calc.CalcResult
import app.chrona.oss.core.haptics.ChronaHaptics
import app.chrona.oss.ui.components.ExpressiveKey
import app.chrona.oss.ui.components.UnitConversionStrip
import app.chrona.oss.ui.theme.ChronaTokens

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
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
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
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Minimal top header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Chrona",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(onClick = {
                    haptics.tap()
                    onOpenHistory()
                }) {
                    Icon(Icons.Rounded.History, contentDescription = "History", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = {
                    haptics.tap()
                    onOpenSettings()
                }) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Open editorial expression & live result area (no card box clutter)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 4.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = expression.ifEmpty { "0" },
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Normal,
                    fontSize = 24.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))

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
                        modifier = Modifier.size(32.dp)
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
                                text.length > 13 -> 32.sp
                                text.length > 9 -> 40.sp
                                else -> 50.sp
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

        // Tactile M3 Expressive Keypad
        val numBg = MaterialTheme.colorScheme.surface
        val numFg = MaterialTheme.colorScheme.onSurface
        val unitBg = ext.tonal
        val unitFg = MaterialTheme.colorScheme.onSurface
        val opBg = MaterialTheme.colorScheme.primaryContainer
        val opFg = MaterialTheme.colorScheme.primary

        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            // Row 1: Time units + clear
            Row(modifier = Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                ExpressiveKey("d", containerColor = unitBg, contentColor = unitFg, fontSizeSp = 17, onClick = { haptics.tap(); onToken("d ") }, modifier = Modifier.weight(1f))
                ExpressiveKey("h", containerColor = unitBg, contentColor = unitFg, fontSizeSp = 17, onClick = { haptics.tap(); onToken("h ") }, modifier = Modifier.weight(1f))
                ExpressiveKey("m", containerColor = unitBg, contentColor = unitFg, fontSizeSp = 17, onClick = { haptics.tap(); onToken("m ") }, modifier = Modifier.weight(1f))
                ExpressiveKey("s", containerColor = unitBg, contentColor = unitFg, fontSizeSp = 17, onClick = { haptics.tap(); onToken("s") }, modifier = Modifier.weight(1f))
                ExpressiveKey("AC", containerColor = ext.coralContainer, contentColor = ext.coral, fontSizeSp = 16, fontWeight = FontWeight.SemiBold, onClick = { haptics.clear(); onClear() }, modifier = Modifier.weight(1f))
            }
            // Row 2: 7 8 9 ÷
            Row(modifier = Modifier.fillMaxWidth().height(62.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                ExpressiveKey("7", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("7") }, modifier = Modifier.weight(1f))
                ExpressiveKey("8", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("8") }, modifier = Modifier.weight(1f))
                ExpressiveKey("9", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("9") }, modifier = Modifier.weight(1f))
                ExpressiveKey("÷", containerColor = opBg, contentColor = opFg, fontSizeSp = 26, onClick = { haptics.tap(); onToken("÷") }, modifier = Modifier.weight(1f))
            }
            // Row 3: 4 5 6 ×
            Row(modifier = Modifier.fillMaxWidth().height(62.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                ExpressiveKey("4", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("4") }, modifier = Modifier.weight(1f))
                ExpressiveKey("5", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("5") }, modifier = Modifier.weight(1f))
                ExpressiveKey("6", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("6") }, modifier = Modifier.weight(1f))
                ExpressiveKey("×", containerColor = opBg, contentColor = opFg, fontSizeSp = 26, onClick = { haptics.tap(); onToken("×") }, modifier = Modifier.weight(1f))
            }
            // Row 4: 1 2 3 −
            Row(modifier = Modifier.fillMaxWidth().height(62.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                ExpressiveKey("1", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("1") }, modifier = Modifier.weight(1f))
                ExpressiveKey("2", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("2") }, modifier = Modifier.weight(1f))
                ExpressiveKey("3", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("3") }, modifier = Modifier.weight(1f))
                ExpressiveKey("−", containerColor = opBg, contentColor = opFg, fontSizeSp = 26, onClick = { haptics.tap(); onToken("−") }, modifier = Modifier.weight(1f))
            }
            // Row 5: : 0 . ⌫ +
            Row(modifier = Modifier.fillMaxWidth().height(62.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                ExpressiveKey(":", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken(":") }, modifier = Modifier.weight(0.9f))
                ExpressiveKey("0", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken("0") }, modifier = Modifier.weight(1f))
                ExpressiveKey(".", containerColor = numBg, contentColor = numFg, onClick = { haptics.tap(); onToken(".") }, modifier = Modifier.weight(0.9f))
                ExpressiveKey(
                    icon = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = "Backspace",
                    containerColor = unitBg,
                    contentColor = unitFg,
                    onClick = { haptics.tick(); onBackspace() },
                    modifier = Modifier.weight(1f)
                )
                ExpressiveKey("+", containerColor = opBg, contentColor = opFg, fontSizeSp = 26, onClick = { haptics.tap(); onToken("+") }, modifier = Modifier.weight(1f))
            }
            // Row 6: Parentheses + Equals pill
            Row(modifier = Modifier.fillMaxWidth().height(54.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                ExpressiveKey("(", containerColor = unitBg, contentColor = unitFg, fontSizeSp = 19, onClick = { haptics.tap(); onToken("(") }, modifier = Modifier.weight(0.9f))
                ExpressiveKey(")", containerColor = unitBg, contentColor = unitFg, fontSizeSp = 19, onClick = { haptics.tap(); onToken(")") }, modifier = Modifier.weight(0.9f))
                ExpressiveKey(
                    label = "=",
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    fontSizeSp = 28,
                    fontWeight = FontWeight.SemiBold,
                    restingRadius = 28.dp,
                    pressedRadius = 18.dp,
                    onClick = { haptics.confirm(); onEquals() },
                    modifier = Modifier.weight(3.2f)
                )
            }
        }
    }
}
