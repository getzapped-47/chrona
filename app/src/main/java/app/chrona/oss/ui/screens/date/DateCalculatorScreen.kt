package app.chrona.oss.ui.screens.date

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.chrona.oss.ui.components.ChronaCard
import app.chrona.oss.ui.components.formatDate
import app.chrona.oss.ui.components.formatTime
import app.chrona.oss.ui.components.rememberDatePicker
import app.chrona.oss.ui.components.rememberTimePicker
import app.chrona.oss.ui.state.DateCalcState
import app.chrona.oss.ui.theme.ChronaTokens
import java.time.format.DateTimeFormatter

@Composable
fun DateCalculatorScreen(
    state: DateCalcState,
    use24Hour: Boolean,
    onUpdate: ((DateCalcState) -> DateCalcState) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ChronaTokens.colors
    val openStartDate = rememberDatePicker(state.baseDate) { d -> onUpdate { it.copy(baseDate = d) } }
    val openStartTime = rememberTimePicker(state.baseTime, use24Hour) { t -> onUpdate { it.copy(baseTime = t) } }
    val openEndDate = rememberDatePicker(state.endDate) { d -> onUpdate { it.copy(endDate = d) } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Date", style = MaterialTheme.typography.headlineMedium)
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Mode segmented pill
        item {
            Surface(
                shape = CircleShape,
                color = ext.tonal,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    listOf(false to "Add / Subtract", true to "Between Dates").forEach { (isDiff, label) ->
                        val active = state.isDifferenceMode == isDiff
                        Surface(
                            onClick = { onUpdate { it.copy(isDifferenceMode = isDiff) } },
                            shape = CircleShape,
                            color = if (active) MaterialTheme.colorScheme.surface else ext.tonal,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!state.isDifferenceMode) {
            val result = state.arithmeticResult
            item {
                ChronaCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = result.toLocalDate().format(DateTimeFormatter.ofPattern("EEEE")),
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.violet
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = formatDate(result.toLocalDate()),
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = formatTime(result.toLocalTime(), use24Hour),
                        style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            onClick = openStartDate,
                            shape = RoundedCornerShape(14.dp),
                            color = ext.tonal,
                            modifier = Modifier.weight(1.4f)
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text("Start date", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                                Text(formatDate(state.baseDate), style = MaterialTheme.typography.titleMedium)
                            }
                        }
                        Surface(
                            onClick = openStartTime,
                            shape = RoundedCornerShape(14.dp),
                            color = ext.tonal,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text("Time", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                                Text(formatTime(state.baseTime, use24Hour), style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(false to "Add", true to "Subtract").forEach { (sub, label) ->
                            val active = state.isSubtract == sub
                            Surface(
                                onClick = { onUpdate { it.copy(isSubtract = sub) } },
                                shape = CircleShape,
                                color = if (active) ext.violetContainer else ext.tonal,
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (active) ext.violet else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                ChronaCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                    DeltaStepperRow("Years", state.years) { v -> onUpdate { it.copy(years = v) } }
                    HorizontalDivider(thickness = 0.75.dp, color = ext.hairline)
                    DeltaStepperRow("Months", state.months) { v -> onUpdate { it.copy(months = v) } }
                    HorizontalDivider(thickness = 0.75.dp, color = ext.hairline)
                    DeltaStepperRow("Weeks", state.weeks) { v -> onUpdate { it.copy(weeks = v) } }
                    HorizontalDivider(thickness = 0.75.dp, color = ext.hairline)
                    DeltaStepperRow("Days", state.days) { v -> onUpdate { it.copy(days = v) } }
                    HorizontalDivider(thickness = 0.75.dp, color = ext.hairline)
                    DeltaStepperRow("Hours", state.hours) { v -> onUpdate { it.copy(hours = v) } }
                    HorizontalDivider(thickness = 0.75.dp, color = ext.hairline)
                    DeltaStepperRow("Minutes", state.minutes) { v -> onUpdate { it.copy(minutes = v) } }
                }
            }
        } else {
            val diff = state.differenceResult
            item {
                ChronaCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${if (diff.isNegative) "−" else ""}${diff.totalDays} days",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${diff.years}y ${diff.months}m ${diff.days}d",
                        style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            onClick = openStartDate,
                            shape = RoundedCornerShape(14.dp),
                            color = ext.tonal,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text("From", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                                Text(formatDate(state.baseDate), style = MaterialTheme.typography.titleMedium)
                            }
                        }
                        Surface(
                            onClick = openEndDate,
                            shape = RoundedCornerShape(14.dp),
                            color = ext.tonal,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text("To", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                                Text(formatDate(state.endDate), style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(thickness = 0.75.dp, color = ext.hairline)
                    Spacer(Modifier.height(12.dp))
                    StatLine("Business days", "${diff.businessDays}")
                    StatLine("Weekend days", "${diff.weekendDays}")
                    StatLine("Total weeks", String.format("%.1f", diff.totalWeeks))
                }
            }
        }

        item { Spacer(Modifier.height(96.dp)) }
    }
}

@Composable
private fun DeltaStepperRow(label: String, value: Int, onChange: (Int) -> Unit) {
    val ext = ChronaTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                onClick = { onChange((value - 1).coerceAtLeast(0)) },
                shape = CircleShape,
                color = ext.tonal,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label", modifier = Modifier.padding(8.dp))
            }
            Text(
                text = "$value",
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                modifier = Modifier.padding(horizontal = 6.dp)
            )
            Surface(
                onClick = { onChange(value + 1) },
                shape = CircleShape,
                color = ext.tonal,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase $label", modifier = Modifier.padding(8.dp))
            }
        }
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
    }
}
