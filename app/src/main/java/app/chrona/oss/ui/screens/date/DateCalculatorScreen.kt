package app.chrona.oss.ui.screens.date

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.chrona.oss.core.calc.HolidayCalendar
import app.chrona.oss.core.calc.HolidayEvent
import app.chrona.oss.core.calc.HolidayRegion
import app.chrona.oss.core.calc.HolidayType
import app.chrona.oss.core.haptics.ChronaHaptics
import app.chrona.oss.ui.components.ChronaCard
import app.chrona.oss.ui.components.ChronaTopBar
import app.chrona.oss.ui.components.OneUiBlurPill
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
    hapticsEnabled: Boolean,
    holidayRegionCode: String,
    onHolidayRegionChange: (String) -> Unit,
    onUpdate: ((DateCalcState) -> DateCalcState) -> Unit,
    onClear: () -> Unit,
    onReset: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = ChronaHaptics(view, hapticsEnabled)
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

    val hasNonZeroDelta = state.years != 0 || state.months != 0 || state.weeks != 0 ||
        state.days != 0 || state.hours != 0 || state.minutes != 0

    fun copyText(label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        haptics.tick()
        Toast.makeText(context, "Copied $label", Toast.LENGTH_SHORT).show()
    }

    Column(modifier = modifier.fillMaxSize().navigationBarsPadding()) {
        ChronaTopBar(
            title = "Add or Subtract",
            onMenuClick = onMenuClick,
            actions = {
                OneUiBlurPill(
                    shape = CircleShape,
                    containerColor = ext.glassSurface,
                    onClick = {
                        haptics.clear()
                        onReset()
                        Toast.makeText(context, "Reset to today", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(Modifier.matchParentSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = "Reset",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mode Segmented Pill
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
                                onClick = {
                                    haptics.tick()
                                    onUpdate { it.copy(isDifferenceMode = isDiff) }
                                },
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
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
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
                val resultDate = result.toLocalDate()
                val hits = HolidayCalendar.holidaysOn(resultDate, region)
                val deltaSummary = buildDeltaSummary(state)

                // Hero Result Focus Block
                item {
                    ChronaCard(modifier = Modifier.fillMaxWidth(), contentPadding = 20.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = resultDate.format(DateTimeFormatter.ofPattern("EEEE")),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = deltaSummary,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    val full = "${resultDate.format(DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy"))} at ${formatTime(result.toLocalTime(), use24Hour)}"
                                    copyText("date", full)
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy date", tint = ext.textTertiary, modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        AnimatedContent(
                            targetState = formatDate(resultDate),
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "dateHero"
                        ) { text ->
                            Text(
                                text = text,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = (-1.1).sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = formatTime(result.toLocalTime(), use24Hour),
                            style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Festival / National Holiday Hit Banner
                        if (hits.isNotEmpty()) {
                            Spacer(Modifier.height(14.dp))
                            hits.forEach { ev ->
                                val isNat = ev.type == HolidayType.NATIONAL
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isNat) MaterialTheme.colorScheme.primaryContainer else ext.amberContainer,
                                    border = BorderStroke(
                                        0.75.dp,
                                        if (isNat) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                        else ext.amber.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isNat) Icons.Rounded.Flag else Icons.Rounded.Celebration,
                                            contentDescription = null,
                                            tint = if (isNat) MaterialTheme.colorScheme.primary else ext.amber,
                                            modifier = Modifier.size(18.dp)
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

                        Spacer(Modifier.height(16.dp))

                        // Start date & time tiles
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                            PickerTile(
                                label = "Start date",
                                value = formatDate(state.baseDate),
                                icon = Icons.Rounded.CalendarMonth,
                                onClick = { haptics.tap(); openStartDate() },
                                modifier = Modifier.weight(1.38f)
                            )
                            PickerTile(
                                label = "Time",
                                value = formatTime(state.baseTime, use24Hour),
                                icon = Icons.Rounded.Schedule,
                                onClick = { haptics.tap(); openStartTime() },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        // Add / Subtract pill toggle
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(false to "Add", true to "Subtract").forEach { (sub, label) ->
                                val active = state.isSubtract == sub
                                Surface(
                                    onClick = {
                                        haptics.tick()
                                        onUpdate { it.copy(isSubtract = sub) }
                                    },
                                    shape = CircleShape,
                                    color = if (active) MaterialTheme.colorScheme.primary else ext.tonal,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 11.dp),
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

                        Spacer(Modifier.height(10.dp))

                        // Clear / Reset / Today action pill bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ActionChipButton(
                                label = "Clear",
                                icon = Icons.Rounded.ClearAll,
                                tint = if (hasNonZeroDelta) ext.coral else ext.textTertiary,
                                background = if (hasNonZeroDelta) ext.coralContainer else ext.tonal,
                                onClick = {
                                    haptics.clear()
                                    onClear()
                                },
                                modifier = Modifier.weight(1f)
                            )
                            ActionChipButton(
                                label = "Reset",
                                icon = Icons.Rounded.RestartAlt,
                                tint = MaterialTheme.colorScheme.onSurface,
                                background = ext.tonal,
                                onClick = {
                                    haptics.clear()
                                    onReset()
                                },
                                modifier = Modifier.weight(1f)
                            )
                            ActionChipButton(
                                label = "Today",
                                icon = Icons.Rounded.Today,
                                tint = MaterialTheme.colorScheme.primary,
                                background = MaterialTheme.colorScheme.primaryContainer,
                                onClick = {
                                    haptics.tick()
                                    onUpdate { it.copy(baseDate = LocalDate.now()) }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Quick Offset Preset Pills
                item {
                    val signPrefix = if (state.isSubtract) "−" else "+"
                    val presets = listOf(
                        "${signPrefix}1d" to { s: DateCalcState -> s.copy(years = 0, months = 0, weeks = 0, days = 1, hours = 0, minutes = 0) },
                        "${signPrefix}7d" to { s: DateCalcState -> s.copy(years = 0, months = 0, weeks = 1, days = 0, hours = 0, minutes = 0) },
                        "${signPrefix}14d" to { s: DateCalcState -> s.copy(years = 0, months = 0, weeks = 2, days = 0, hours = 0, minutes = 0) },
                        "${signPrefix}30d" to { s: DateCalcState -> s.copy(years = 0, months = 0, weeks = 0, days = 30, hours = 0, minutes = 0) },
                        "${signPrefix}3m" to { s: DateCalcState -> s.copy(years = 0, months = 3, weeks = 0, days = 0, hours = 0, minutes = 0) },
                        "${signPrefix}1y" to { s: DateCalcState -> s.copy(years = 1, months = 0, weeks = 0, days = 0, hours = 0, minutes = 0) }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.forEach { (label, transform) ->
                            Surface(
                                onClick = {
                                    haptics.tap()
                                    onUpdate(transform)
                                },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.75.dp, ext.hairline)
                            ) {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Steppers Focus Block
                item {
                    ChronaCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                        DeltaStepperRow("Years", state.years) { v -> haptics.tick(); onUpdate { it.copy(years = v) } }
                        HorizontalDivider(thickness = 0.5.dp, color = ext.hairline)
                        DeltaStepperRow("Months", state.months) { v -> haptics.tick(); onUpdate { it.copy(months = v) } }
                        HorizontalDivider(thickness = 0.5.dp, color = ext.hairline)
                        DeltaStepperRow("Weeks", state.weeks) { v -> haptics.tick(); onUpdate { it.copy(weeks = v) } }
                        HorizontalDivider(thickness = 0.5.dp, color = ext.hairline)
                        DeltaStepperRow("Days", state.days) { v -> haptics.tick(); onUpdate { it.copy(days = v) } }
                        HorizontalDivider(thickness = 0.5.dp, color = ext.hairline)
                        DeltaStepperRow("Hours", state.hours) { v -> haptics.tick(); onUpdate { it.copy(hours = v) } }
                        HorizontalDivider(thickness = 0.5.dp, color = ext.hairline)
                        DeltaStepperRow("Minutes", state.minutes) { v -> haptics.tick(); onUpdate { it.copy(minutes = v) } }
                    }
                }
            } else {
                val diff = state.differenceResult
                val rangeHolidays = HolidayCalendar.holidaysBetween(state.baseDate, state.endDate, region)
                val weekdayHolidays = HolidayCalendar.weekdayHolidayCountBetween(state.baseDate, state.endDate, region)
                val workingDaysExcl = (diff.businessDays - weekdayHolidays).coerceAtLeast(0L)

                item {
                    ChronaCard(modifier = Modifier.fillMaxWidth(), contentPadding = 20.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                AnimatedContent(
                                    targetState = "${if (diff.isNegative) "−" else ""}${diff.totalDays} days",
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    label = "diffDays"
                                ) { text ->
                                    Text(
                                        text = text,
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = (-1.1).sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "${diff.years}y ${diff.months}m ${diff.days}d · ${String.format("%.1f", diff.totalWeeks)} weeks",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    val summary = "${formatDate(state.baseDate)} to ${formatDate(state.endDate)}: ${diff.totalDays} days ($workingDaysExcl working days excl. ${rangeHolidays.size} holidays)"
                                    copyText("summary", summary)
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy summary", tint = ext.textTertiary, modifier = Modifier.size(16.dp))
                            }
                        }

                        // Working Days / Holidays / Weekends Ratio Bar
                        val totalFloat = diff.totalDays.coerceAtLeast(1L).toFloat()
                        val workFrac = (workingDaysExcl / totalFloat).coerceIn(0f, 1f)
                        val holFrac = (weekdayHolidays / totalFloat).coerceIn(0f, 1f)
                        val wkndFrac = (diff.weekendDays / totalFloat).coerceIn(0f, 1f)
                        if (diff.totalDays > 0) {
                            Spacer(Modifier.height(16.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(9.dp)
                                    .clip(CircleShape)
                                    .background(ext.tonal)
                            ) {
                                if (workFrac > 0f) Box(Modifier.weight(workFrac).fillMaxHeight().background(MaterialTheme.colorScheme.primary))
                                if (holFrac > 0f) Box(Modifier.weight(holFrac).fillMaxHeight().background(ext.amber))
                                if (wkndFrac > 0f) Box(Modifier.weight(wkndFrac).fillMaxHeight().background(ext.textTertiary.copy(alpha = 0.45f)))
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                LegendDot("Work $workingDaysExcl", MaterialTheme.colorScheme.primary)
                                LegendDot("Holidays $weekdayHolidays", ext.amber)
                                LegendDot("Weekends ${diff.weekendDays}", ext.textTertiary)
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                            PickerTile(
                                label = "From",
                                value = formatDate(state.baseDate),
                                icon = Icons.Rounded.CalendarMonth,
                                onClick = { haptics.tap(); openStartDate() },
                                modifier = Modifier.weight(1f)
                            )
                            PickerTile(
                                label = "To",
                                value = formatDate(state.endDate),
                                icon = Icons.Rounded.CalendarMonth,
                                onClick = { haptics.tap(); openEndDate() },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ActionChipButton(
                                label = "Swap",
                                icon = Icons.Rounded.SwapHoriz,
                                tint = MaterialTheme.colorScheme.primary,
                                background = MaterialTheme.colorScheme.primaryContainer,
                                onClick = {
                                    haptics.tick()
                                    onUpdate { it.copy(baseDate = it.endDate, endDate = it.baseDate) }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            ActionChipButton(
                                label = "Clear",
                                icon = Icons.Rounded.ClearAll,
                                tint = ext.coral,
                                background = ext.coralContainer,
                                onClick = {
                                    haptics.clear()
                                    onClear()
                                },
                                modifier = Modifier.weight(1f)
                            )
                            ActionChipButton(
                                label = "Reset",
                                icon = Icons.Rounded.RestartAlt,
                                tint = MaterialTheme.colorScheme.onSurface,
                                background = ext.tonal,
                                onClick = {
                                    haptics.clear()
                                    onReset()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(thickness = 0.5.dp, color = ext.hairline)
                        Spacer(Modifier.height(10.dp))
                        StatLine("Working days (excl. holidays)", "$workingDaysExcl", highlight = MaterialTheme.colorScheme.primary)
                        StatLine("Weekdays", "${diff.businessDays}")
                        StatLine("Weekend days", "${diff.weekendDays}")
                        StatLine("Holidays in range", "${rangeHolidays.size}")
                    }
                }

                if (rangeHolidays.isNotEmpty()) {
                    item {
                        ChronaCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Holidays in range", style = MaterialTheme.typography.titleMedium)
                                Surface(shape = CircleShape, color = ext.amberContainer) {
                                    Text(
                                        "${rangeHolidays.size}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ext.amber,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            rangeHolidays.forEachIndexed { idx, ev ->
                                HolidayRow(
                                    event = ev,
                                    countdownLabel = ev.date.format(DateTimeFormatter.ofPattern("EEE")),
                                    showChevron = false,
                                    onClick = {}
                                )
                                if (idx < rangeHolidays.lastIndex) {
                                    HorizontalDivider(thickness = 0.5.dp, color = ext.hairline, modifier = Modifier.padding(start = 50.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Upcoming Festivals & Holidays Focus Block
            item {
                ChronaCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Festivals & Holidays", style = MaterialTheme.typography.titleMedium)
                        Text("Tap for countdown", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                    }
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        HolidayRegion.entries.forEach { r ->
                            val active = r == region
                            Surface(
                                onClick = {
                                    haptics.tick()
                                    onHolidayRegionChange(r.name)
                                },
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

                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf(null to "All", HolidayType.NATIONAL to "National", HolidayType.FESTIVAL to "Festivals").forEach { (type, label) ->
                            val active = holidayFilter == type
                            Surface(
                                onClick = {
                                    haptics.tick()
                                    holidayFilter = type
                                },
                                shape = CircleShape,
                                color = if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                border = BorderStroke(
                                    0.75.dp,
                                    if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else ext.hairline
                                )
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
                            showChevron = true,
                            onClick = {
                                haptics.confirm()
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
                                modifier = Modifier.padding(start = 50.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun buildDeltaSummary(state: DateCalcState): String {
    val parts = mutableListOf<String>()
    if (state.years > 0) parts += "${state.years}y"
    if (state.months > 0) parts += "${state.months}mo"
    if (state.weeks > 0) parts += "${state.weeks}w"
    if (state.days > 0) parts += "${state.days}d"
    if (state.hours > 0) parts += "${state.hours}h"
    if (state.minutes > 0) parts += "${state.minutes}m"
    if (parts.isEmpty()) return "No offset"
    val prefix = if (state.isSubtract) "−" else "+"
    return prefix + parts.joinToString(" ")
}

@Composable
private fun PickerTile(
    label: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ChronaTokens.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = ext.tonal,
        border = BorderStroke(0.75.dp, ext.hairline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
                Text(label, style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
            }
            Spacer(Modifier.height(3.dp))
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"))
        }
    }
}

@Composable
private fun ActionChipButton(
    label: String,
    icon: ImageVector,
    tint: Color,
    background: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = background,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = tint,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LegendDot(text: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(
            text,
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HolidayRow(
    event: HolidayEvent,
    countdownLabel: String,
    showChevron: Boolean,
    onClick: () -> Unit
) {
    val ext = ChronaTokens.colors
    val isNat = event.type == HolidayType.NATIONAL
    val accent = if (isNat) MaterialTheme.colorScheme.primary else ext.amber
    val bg = if (isNat) MaterialTheme.colorScheme.primaryContainer else ext.amberContainer

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = showChevron, onClick = onClick)
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OneUiSquircleBadge(
            icon = if (isNat) Icons.Rounded.Flag else Icons.Rounded.Celebration,
            contentDescription = event.type.label,
            backgroundColor = bg,
            iconTint = accent,
            size = 38.dp,
            iconSize = 18.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                event.name,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                event.date.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")) + " · ${event.type.label}",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = ext.textTertiary
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Surface(shape = CircleShape, color = bg) {
                Text(
                    countdownLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
            if (showChevron) {
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = ext.textTertiary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun DeltaStepperRow(label: String, value: Int, onChange: (Int) -> Unit) {
    val ext = ChronaTokens.colors
    val active = value > 0
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                label,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (active) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
            }
        }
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
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFeatureSettings = "tnum",
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
            Surface(
                onClick = { onChange(value + 1) },
                shape = CircleShape,
                color = if (active) MaterialTheme.colorScheme.primaryContainer else ext.tonal,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = "Increase $label",
                    tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(8.dp)
                )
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
