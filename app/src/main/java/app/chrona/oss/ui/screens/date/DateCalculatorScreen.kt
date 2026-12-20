package app.chrona.oss.ui.screens.date

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.chrona.oss.core.calc.HolidayCalendar
import app.chrona.oss.core.calc.HolidayEvent
import app.chrona.oss.core.calc.HolidayRegion
import app.chrona.oss.core.calc.HolidayType
import app.chrona.oss.ui.components.ChronaCard
import app.chrona.oss.ui.components.ChronaTopBar
import app.chrona.oss.ui.components.OneUiSquircleBadge
import app.chrona.oss.ui.components.formatDate
import app.chrona.oss.ui.components.formatTime
import app.chrona.oss.ui.components.rememberDatePicker
import app.chrona.oss.ui.components.rememberTimePicker
import app.chrona.oss.ui.state.DateCalcState
import app.chrona.oss.ui.theme.ChronaTokens
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DateCalculatorScreen(
    state: DateCalcState,
    use24Hour: Boolean,
    holidayRegionCode: String,
    onHolidayRegionChange: (String) -> Unit,
    onUpdate: ((DateCalcState) -> DateCalcState) -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ChronaTokens.colors
    val region = remember(holidayRegionCode) {
        runCatching { HolidayRegion.valueOf(holidayRegionCode) }.getOrDefault(HolidayRegion.INDIA)
    }
    var holidayFilter by remember { mutableStateOf<HolidayType?>(null) }

    val openStartDate = rememberDatePicker(state.baseDate) { d -> onUpdate { it.copy(baseDate = d) } }
    val openStartTime = rememberTimePicker(state.baseTime, use24Hour) { t -> onUpdate { it.copy(baseTime = t) } }
    val openEndDate = rememberDatePicker(state.endDate) { d -> onUpdate { it.copy(endDate = d) } }

    val upcoming = remember(region, holidayFilter) {
        HolidayCalendar.upcomingFrom(LocalDate.now(), region, holidayFilter, limit = 10)
    }

    Column(modifier = modifier.fillMaxSize().navigationBarsPadding()) {
        ChronaTopBar(title = "Add or Subtract", onMenuClick = onMenuClick)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                                color = if (active) MaterialTheme.colorScheme.surface else Color.Transparent,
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
                val hits = HolidayCalendar.holidaysOn(result.toLocalDate(), region)

                item {
                    ChronaCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = result.toLocalDate().format(DateTimeFormatter.ofPattern("EEEE")),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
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

                        // Instant holiday / festival badge when result lands on one
                        if (hits.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            hits.forEach { ev ->
                                val isNat = ev.type == HolidayType.NATIONAL
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isNat) MaterialTheme.colorScheme.primaryContainer else ext.amberContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isNat) Icons.Rounded.Flag else Icons.Rounded.Celebration,
                                            contentDescription = null,
                                            tint = if (isNat) MaterialTheme.colorScheme.primary else ext.amber,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Column {
                                            Text(
                                                ev.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (isNat) MaterialTheme.colorScheme.primary else ext.amber
                                            )
                                            Text(
                                                "${ev.type.label} · ${ev.region.label}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                onClick = openStartDate,
                                shape = RoundedCornerShape(18.dp),
                                color = ext.tonal,
                                modifier = Modifier.weight(1.4f)
                            ) {
                                Column(Modifier.padding(13.dp)) {
                                    Text("Start date", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                                    Text(formatDate(state.baseDate), style = MaterialTheme.typography.titleMedium)
                                }
                            }
                            Surface(
                                onClick = openStartTime,
                                shape = RoundedCornerShape(18.dp),
                                color = ext.tonal,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(Modifier.padding(13.dp)) {
                                    Text("Time", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                                    Text(formatTime(state.baseTime, use24Hour), style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(false to "Add", true to "Subtract").forEach { (sub, label) ->
                                val active = state.isSubtract == sub
                                Surface(
                                    onClick = { onUpdate { it.copy(isSubtract = sub) } },
                                    shape = CircleShape,
                                    color = if (active) MaterialTheme.colorScheme.primary else ext.tonal,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    ChronaCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                        DeltaStepperRow("Years", state.years) { v -> onUpdate { it.copy(years = v) } }
                        HorizontalDivider(thickness = 0.5.dp, color = ext.hairline)
                        DeltaStepperRow("Months", state.months) { v -> onUpdate { it.copy(months = v) } }
                        HorizontalDivider(thickness = 0.5.dp, color = ext.hairline)
                        DeltaStepperRow("Weeks", state.weeks) { v -> onUpdate { it.copy(weeks = v) } }
                        HorizontalDivider(thickness = 0.5.dp, color = ext.hairline)
                        DeltaStepperRow("Days", state.days) { v -> onUpdate { it.copy(days = v) } }
                        HorizontalDivider(thickness = 0.5.dp, color = ext.hairline)
                        DeltaStepperRow("Hours", state.hours) { v -> onUpdate { it.copy(hours = v) } }
                        HorizontalDivider(thickness = 0.5.dp, color = ext.hairline)
                        DeltaStepperRow("Minutes", state.minutes) { v -> onUpdate { it.copy(minutes = v) } }
                    }
                }
            } else {
                val diff = state.differenceResult
                val rangeHolidays = HolidayCalendar.holidaysBetween(state.baseDate, state.endDate, region)
                val weekdayHolidays = HolidayCalendar.weekdayHolidayCountBetween(state.baseDate, state.endDate, region)
                val workingDaysExcl = (diff.businessDays - weekdayHolidays).coerceAtLeast(0L)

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
                                shape = RoundedCornerShape(18.dp),
                                color = ext.tonal,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(Modifier.padding(13.dp)) {
                                    Text("From", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                                    Text(formatDate(state.baseDate), style = MaterialTheme.typography.titleMedium)
                                }
                            }
                            Surface(
                                onClick = openEndDate,
                                shape = RoundedCornerShape(18.dp),
                                color = ext.tonal,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(Modifier.padding(13.dp)) {
                                    Text("To", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                                    Text(formatDate(state.endDate), style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(thickness = 0.5.dp, color = ext.hairline)
                        Spacer(Modifier.height(10.dp))
                        StatLine("Working days (excl. holidays)", "$workingDaysExcl", highlight = MaterialTheme.colorScheme.primary)
                        StatLine("Weekdays", "${diff.businessDays}")
                        StatLine("Weekend days", "${diff.weekendDays}")
                        StatLine("Holidays in range", "${rangeHolidays.size}")
                        StatLine("Total weeks", String.format("%.1f", diff.totalWeeks))
                    }
                }

                if (rangeHolidays.isNotEmpty()) {
                    item {
                        ChronaCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                            Text(
                                "Holidays & festivals in range (${rangeHolidays.size})",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(10.dp))
                            rangeHolidays.forEachIndexed { idx, ev ->
                                HolidayRow(
                                    event = ev,
                                    countdownLabel = ev.date.format(DateTimeFormatter.ofPattern("EEE")),
                                    onClick = {}
                                )
                                if (idx < rangeHolidays.lastIndex) {
                                    HorizontalDivider(thickness = 0.5.dp, color = ext.hairline, modifier = Modifier.padding(start = 48.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Upcoming Holidays & Festivals Focus Block (always accessible in Add or Subtract!)
            item {
                ChronaCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Festivals & Holidays", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Tap for countdown",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.textTertiary
                        )
                    }
                    Spacer(Modifier.height(10.dp))

                    // Region pills (India default, US, UK)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        HolidayRegion.entries.forEach { r ->
                            val active = r == region
                            Surface(
                                onClick = { onHolidayRegionChange(r.name) },
                                shape = CircleShape,
                                color = if (active) MaterialTheme.colorScheme.primary else ext.tonal
                            ) {
                                Text(
                                    r.label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Type filter pills (All, National, Festival)
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf(null to "All", HolidayType.NATIONAL to "National", HolidayType.FESTIVAL to "Festivals").forEach { (type, label) ->
                            val active = holidayFilter == type
                            Surface(
                                onClick = { holidayFilter = type },
                                shape = CircleShape,
                                color = if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                border = if (active) BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                                else BorderStroke(0.75.dp, ext.hairline)
                            ) {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    upcoming.forEachIndexed { idx, (ev, daysLeft) ->
                        HolidayRow(
                            event = ev,
                            countdownLabel = when (daysLeft) {
                                0L -> "Today"
                                1L -> "Tomorrow"
                                else -> "in ${daysLeft}d"
                            },
                            onClick = {
                                onUpdate {
                                    it.copy(
                                        isDifferenceMode = true,
                                        baseDate = LocalDate.now(),
                                        endDate = ev.date
                                    )
                                }
                            }
                        )
                        if (idx < upcoming.lastIndex) {
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = ext.hairline,
                                modifier = Modifier.padding(start = 48.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HolidayRow(
    event: HolidayEvent,
    countdownLabel: String,
    onClick: () -> Unit
) {
    val ext = ChronaTokens.colors
    val isNat = event.type == HolidayType.NATIONAL
    val accent = if (isNat) MaterialTheme.colorScheme.primary else ext.amber
    val bg = if (isNat) MaterialTheme.colorScheme.primaryContainer else ext.amberContainer

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OneUiSquircleBadge(
            icon = if (isNat) Icons.Rounded.Flag else Icons.Rounded.Celebration,
            contentDescription = event.type.label,
            backgroundColor = bg,
            iconTint = accent,
            size = 36.dp,
            iconSize = 18.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                event.name,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                event.date.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")) +
                    " · ${event.type.label}",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = ext.textTertiary
            )
        }
        Text(
            countdownLabel,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = accent
        )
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
private fun StatLine(label: String, value: String, highlight: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge, color = highlight)
    }
}
