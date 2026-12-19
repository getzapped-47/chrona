package app.chrona.oss.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.chrona.oss.core.calc.TimeDuration
import app.chrona.oss.core.calc.TimeUnitKind
import app.chrona.oss.ui.theme.ChronaTokens

/**
 * Scrollable live unit conversion strip showing clock format, decimal hours,
 * total minutes, total seconds, and days simultaneously.
 */
@Composable
fun UnitConversionStrip(
    duration: TimeDuration,
    precision: Int,
    onChipClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val chips = listOf(
        "Clock" to duration.formatClock(includeSeconds = duration.breakdown().seconds != 0L),
        "Hours" to duration.formatDecimal(TimeUnitKind.HOURS, precision),
        "Minutes" to duration.formatDecimal(TimeUnitKind.MINUTES, precision),
        "Seconds" to duration.formatDecimal(TimeUnitKind.SECONDS, 0),
        "Days" to duration.formatDecimal(TimeUnitKind.DAYS, precision)
    )

    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        chips.forEach { (label, value) ->
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.75.dp, ChronaTokens.colors.hairline),
                onClick = { onChipClick(value) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = ChronaTokens.colors.textTertiary
                    )
                }
            }
        }
    }
}
