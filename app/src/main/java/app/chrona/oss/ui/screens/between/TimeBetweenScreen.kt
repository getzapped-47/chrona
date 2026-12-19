package app.chrona.oss.ui.screens.between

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.chrona.oss.core.calc.TimeDuration
import app.chrona.oss.core.export.ReportExporter
import app.chrona.oss.data.local.DurationCategoryEntity
import app.chrona.oss.data.local.DurationEntryEntity
import app.chrona.oss.ui.components.ChronaTopBar
import app.chrona.oss.ui.components.formatTime
import app.chrona.oss.ui.state.DurationSort
import app.chrona.oss.ui.theme.ChronaTokens
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Refined Time Between list screen inspired by the user's reference screenshot:
 * - Hamburger menu + centered title + sort toggle + overflow menu
 * - Tappable oceanic summary banner ("12 periods   12hour 46min >") opening rich breakdown sheet
 * - Spacious dark/light period cards with split-weight hero duration + relative date tag
 * - Floating + button launching the dedicated Add/Edit Period screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeBetweenScreen(
    categories: List<DurationCategoryEntity>,
    entries: List<DurationEntryEntity>,
    use24Hour: Boolean,
    precision: Int,
    onMenuClick: () -> Unit,
    onAddClick: () -> Unit,
    onEditEntry: (DurationEntryEntity) -> Unit,
    onDeleteEntry: (DurationEntryEntity) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ext = ChronaTokens.colors
    var sort by remember { mutableStateOf(DurationSort.NEWEST) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showOverflow by remember { mutableStateOf(false) }
    var showSummary by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    var filterCategoryId by remember { mutableStateOf<Long?>(null) }

    val catMap = remember(categories) { categories.associateBy { it.id } }

    val filtered = remember(entries, filterCategoryId, sort) {
        val base = if (filterCategoryId == null) entries else entries.filter { it.categoryId == filterCategoryId }
        when (sort) {
            DurationSort.NEWEST -> base.sortedByDescending { entryStartDate(it).toEpochDay() * 86_400L + it.startHour * 3_600L + it.startMinute * 60L }
            DurationSort.OLDEST -> base.sortedBy { entryStartDate(it).toEpochDay() * 86_400L + it.startHour * 3_600L + it.startMinute * 60L }
            DurationSort.LONGEST -> base.sortedByDescending { it.netMillis }
            DurationSort.SHORTEST -> base.sortedBy { it.netMillis }
            DurationSort.NAME -> base.sortedBy { it.title.lowercase() }
        }
    }

    val totalMillis = remember(filtered) { filtered.sumOf { it.netMillis } }
    val totalDuration = TimeDuration(totalMillis)

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            ChronaTopBar(
                title = "Time Between",
                onMenuClick = onMenuClick,
                actions = {
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(
                                imageVector = Icons.Rounded.UnfoldMore,
                                contentDescription = "Sort",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            DurationSort.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            option.label,
                                            fontWeight = if (option == sort) FontWeight.Bold else FontWeight.Normal,
                                            color = if (option == sort) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        sort = option
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }

                    Box {
                        IconButton(onClick = { showOverflow = true }) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "More options",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        DropdownMenu(
                            expanded = showOverflow,
                            onDismissRequest = { showOverflow = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Export PDF report") },
                                leadingIcon = { Icon(Icons.Rounded.PictureAsPdf, contentDescription = null) },
                                enabled = entries.isNotEmpty(),
                                onClick = {
                                    showOverflow = false
                                    val pdf = ReportExporter.exportDurationsPdf(context, filtered, categories)
                                    ReportExporter.shareFile(context, pdf, "application/pdf")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Summary breakdown") },
                                enabled = entries.isNotEmpty(),
                                onClick = {
                                    showOverflow = false
                                    showSummary = true
                                }
                            )
                            if (entries.isNotEmpty()) {
                                HorizontalDivider(thickness = 0.75.dp, color = ext.hairline)
                                DropdownMenuItem(
                                    text = { Text("Clear all periods", color = ext.coral) },
                                    leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = ext.coral) },
                                    onClick = {
                                        showOverflow = false
                                        confirmClear = true
                                    }
                                )
                            }
                        }
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Oceanic Summary Banner Card ("12 periods   12hour 46min >")
                item {
                    Surface(
                        onClick = { if (filtered.isNotEmpty()) showSummary = true },
                        shape = RoundedCornerShape(18.dp),
                        color = ext.bannerSurface,
                        border = BorderStroke(1.dp, ext.bannerBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (filtered.size == 1) "1 period" else "${filtered.size} periods",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = ext.bannerText
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SplitDurationText(
                                    duration = totalDuration,
                                    numberSize = 20.sp,
                                    unitSize = 14.sp,
                                    numberColor = ext.bannerText,
                                    unitColor = ext.bannerText.copy(alpha = 0.72f)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = "Open summary",
                                    tint = ext.bannerText.copy(alpha = 0.78f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Clean optional category filter pills
                if (categories.isNotEmpty() && entries.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Surface(
                                onClick = { filterCategoryId = null },
                                shape = CircleShape,
                                color = if (filterCategoryId == null) MaterialTheme.colorScheme.primary else ext.tonal
                            ) {
                                Text(
                                    text = "All",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (filterCategoryId == null) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
                                )
                            }
                            categories.forEach { cat ->
                                val active = filterCategoryId == cat.id
                                val dotColor = Color(cat.colorHex)
                                Surface(
                                    onClick = { filterCategoryId = if (active) null else cat.id },
                                    shape = CircleShape,
                                    color = if (active) dotColor.copy(alpha = 0.22f) else ext.tonal,
                                    border = if (active) BorderStroke(1.dp, dotColor.copy(alpha = 0.6f)) else null
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(Modifier.size(7.dp).clip(CircleShape).background(dotColor))
                                        Text(
                                            text = cat.name,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.75.dp, ext.hairline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 40.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = "No time periods yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Tap the + button to log a start and end time with optional breaks and labels.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { entry ->
                        val cat = catMap[entry.categoryId]
                        val sDate = entryStartDate(entry)
                        val eDate = entryEndDate(entry, sDate)
                        val dateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d yyyy")

                        Surface(
                            onClick = { onEditEntry(entry) },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.75.dp, ext.hairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Left: Date + Range + Relative day indicator
                                Column(
                                    modifier = Modifier.weight(1f).padding(end = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = sDate.format(dateFormatter),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.5.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val startStr = formatTime(entry.startHour, entry.startMinute, use24Hour)
                                    val endStr = formatTime(entry.endHour, entry.endMinute, use24Hour)
                                    Text(
                                        text = "$startStr – $endStr" + if (eDate != sDate) " (+1d)" else "",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = ext.textTertiary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = relativeDayLabel(sDate) +
                                                if (entry.breakMinutes > 0) " · −${entry.breakMinutes}m" else "",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ext.textTertiary
                                        )
                                    }
                                }

                                // Right: Split hero duration + Label/category below
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    SplitDurationText(
                                        duration = TimeDuration(entry.netMillis),
                                        numberSize = 23.sp,
                                        unitSize = 13.5.sp,
                                        numberColor = MaterialTheme.colorScheme.onSurface,
                                        unitColor = MaterialTheme.colorScheme.primary
                                    )
                                    if (entry.title.isNotBlank() || cat != null) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (cat != null) {
                                                Box(
                                                    Modifier
                                                        .size(7.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(cat.colorHex))
                                                )
                                            }
                                            Text(
                                                text = entry.title.ifBlank { cat?.name.orEmpty() },
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.Medium
                                                ),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Expressive Floating Action Button (+)
        FloatingActionButton(
            onClick = onAddClick,
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 20.dp)
                .size(60.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add time period",
                modifier = Modifier.size(30.dp)
            )
        }
    }

    // Summary Breakdown Bottom Sheet
    if (showSummary && filtered.isNotEmpty()) {
        ModalBottomSheet(
            onDismissRequest = { showSummary = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            val avgMs = totalMillis / filtered.size
            val longestMs = filtered.maxOf { it.netMillis }
            val shortestMs = filtered.minOf { it.netMillis }
            val byCategory = filtered.groupBy { catMap[it.categoryId]?.name ?: "Uncategorized" }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Period Summary", style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = {
                        val pdf = ReportExporter.exportDurationsPdf(context, filtered, categories)
                        ReportExporter.shareFile(context, pdf, "application/pdf")
                    }) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = "Export PDF")
                    }
                }

                SplitDurationText(
                    duration = totalDuration,
                    numberSize = 36.sp,
                    unitSize = 18.sp,
                    numberColor = MaterialTheme.colorScheme.onSurface,
                    unitColor = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${String.format("%.${precision}f", totalDuration.totalHours)} decimal hours · ${filtered.size} periods",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider(thickness = 0.75.dp, color = ext.hairline)
                SummaryRow("Average", TimeDuration(avgMs).formatCompact())
                SummaryRow("Longest", TimeDuration(longestMs).formatCompact())
                SummaryRow("Shortest", TimeDuration(shortestMs).formatCompact())

                if (byCategory.size > 1) {
                    HorizontalDivider(thickness = 0.75.dp, color = ext.hairline)
                    Text("By category", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    byCategory.forEach { (name, list) ->
                        val catMs = list.sumOf { it.netMillis }
                        SummaryRow("$name (${list.size})", TimeDuration(catMs).formatCompact())
                    }
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear all periods?") },
            text = { Text("This deletes all ${entries.size} saved Time Between periods on this device.") },
            confirmButton = {
                TextButton(onClick = {
                    onClearAll()
                    confirmClear = false
                }) { Text("Clear all", color = ext.coral) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun SplitDurationText(
    duration: TimeDuration,
    numberSize: TextUnit,
    unitSize: TextUnit,
    numberColor: Color,
    unitColor: Color,
    modifier: Modifier = Modifier
) {
    val parts = duration.breakdown(includeDays = duration.absMillis >= 86_400_000L * 2)
    val text = buildAnnotatedString {
        if (parts.negative) {
            withStyle(SpanStyle(color = numberColor, fontSize = numberSize, fontWeight = FontWeight.SemiBold)) {
                append("−")
            }
        }
        if (parts.days > 0) {
            withStyle(SpanStyle(color = numberColor, fontSize = numberSize, fontWeight = FontWeight.SemiBold)) { append("${parts.days}") }
            withStyle(SpanStyle(color = unitColor, fontSize = unitSize, fontWeight = FontWeight.Medium)) { append("d ") }
        }
        if (parts.hours > 0) {
            withStyle(SpanStyle(color = numberColor, fontSize = numberSize, fontWeight = FontWeight.SemiBold)) { append("${parts.hours}") }
            withStyle(SpanStyle(color = unitColor, fontSize = unitSize, fontWeight = FontWeight.Medium)) {
                append(if (parts.minutes > 0) "hour " else "hour")
            }
        }
        if (parts.minutes > 0 || (parts.days == 0L && parts.hours == 0L)) {
            withStyle(SpanStyle(color = numberColor, fontSize = numberSize, fontWeight = FontWeight.SemiBold)) { append("${parts.minutes}") }
            withStyle(SpanStyle(color = unitColor, fontSize = unitSize, fontWeight = FontWeight.Medium)) { append("min") }
        }
    }
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
        modifier = modifier,
        maxLines = 1
    )
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
    }
}

private fun entryStartDate(entry: DurationEntryEntity): LocalDate {
    return entry.startDateIso.takeIf { it.isNotBlank() }?.let {
        runCatching { LocalDate.parse(it) }.getOrNull()
    } ?: Instant.ofEpochMilli(entry.createdAt).atZone(ZoneId.systemDefault()).toLocalDate()
}

private fun entryEndDate(entry: DurationEntryEntity, startDate: LocalDate): LocalDate {
    return entry.endDateIso.takeIf { it.isNotBlank() }?.let {
        runCatching { LocalDate.parse(it) }.getOrNull()
    } ?: if (entry.crossedMidnight) startDate.plusDays(1) else startDate
}

fun relativeDayLabel(date: LocalDate): String {
    val today = LocalDate.now()
    return when (date) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        today.plusDays(1) -> "Tomorrow"
        else -> date.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy"))
    }
}
