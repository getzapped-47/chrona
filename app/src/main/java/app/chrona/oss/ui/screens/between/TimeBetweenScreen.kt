package app.chrona.oss.ui.screens.between

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Brush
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
import app.chrona.oss.ui.components.LiquidGlassBox
import app.chrona.oss.ui.components.formatTime
import app.chrona.oss.ui.state.DurationSort
import app.chrona.oss.ui.theme.ChronaTokens
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Apple iOS 26 Liquid Glass Time Between screen:
 * - Floating glass menu orb + centered title + glass action capsule (Sort + More)
 * - Luminous tinted glass summary banner ("12 periods   12hr 46min >")
 * - Translucent glass filter pills & floating period cards with specular rims
 * - Glowing Liquid Glass + orb FAB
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
                    // Single iOS 26 floating glass capsule grouping Sort + More
                    LiquidGlassBox(
                        shape = CircleShape,
                        tintColor = ext.glassElevated,
                        elevation = 4.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.height(42.dp).padding(horizontal = 2.dp)
                        ) {
                            Box {
                                IconButton(
                                    onClick = { showSortMenu = true },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.UnfoldMore,
                                        contentDescription = "Sort",
                                        tint = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.size(20.dp)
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
                                IconButton(
                                    onClick = { showOverflow = true },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MoreHoriz,
                                        contentDescription = "More",
                                        tint = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.size(20.dp)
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
                                        HorizontalDivider(thickness = 0.5.dp, color = ext.hairline)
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
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Luminous Liquid Glass Summary Banner
                item {
                    LiquidGlassBox(
                        shape = RoundedCornerShape(22.dp),
                        tintColor = ext.bannerSurface,
                        borderTopColor = ext.bannerBorder,
                        elevation = if (ext.isDark) 0.dp else 6.dp,
                        onClick = { if (filtered.isNotEmpty()) showSummary = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (filtered.size == 1) "1 period" else "${filtered.size} periods",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = ext.bannerText
                                )
                                Text(
                                    text = "${String.format("%.${precision}f", totalDuration.totalHours)} hrs total",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = ext.bannerText.copy(alpha = 0.65f)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SplitDurationText(
                                    duration = totalDuration,
                                    numberSize = 24.sp,
                                    unitSize = 14.sp,
                                    numberColor = ext.bannerText,
                                    unitColor = MaterialTheme.colorScheme.primary
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = "Open summary",
                                    tint = ext.bannerText.copy(alpha = 0.65f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Translucent Glass Category Filter Pills
                if (categories.isNotEmpty() && entries.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LiquidGlassBox(
                                shape = CircleShape,
                                tintColor = if (filterCategoryId == null) MaterialTheme.colorScheme.primary else ext.glassSurface,
                                onClick = { filterCategoryId = null }
                            ) {
                                Text(
                                    text = "All",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (filterCategoryId == null) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 7.dp)
                                )
                            }
                            categories.forEach { cat ->
                                val active = filterCategoryId == cat.id
                                val dotColor = Color(cat.colorHex)
                                LiquidGlassBox(
                                    shape = CircleShape,
                                    tintColor = if (active) dotColor.copy(alpha = 0.25f) else ext.glassSurface,
                                    borderTopColor = if (active) dotColor.copy(alpha = 0.7f) else ext.glassBorderTop,
                                    onClick = { filterCategoryId = if (active) null else cat.id }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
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
                        LiquidGlassBox(
                            shape = RoundedCornerShape(26.dp),
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 44.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(17.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(0xFF47A9FF), Color(0xFF0A84FF))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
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
                                    text = "Tap + to track start & end times with breaks, labels, and instant totals.",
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

                        LiquidGlassBox(
                            shape = RoundedCornerShape(24.dp),
                            onClick = { onEditEntry(entry) },
                            elevation = if (ext.isDark) 0.dp else 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f).padding(end = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = sDate.format(dateFormatter),
                                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp),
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
                                    Spacer(Modifier.height(3.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = ext.textTertiary,
                                            modifier = Modifier.size(13.5.dp)
                                        )
                                        Text(
                                            text = relativeDayLabel(sDate) +
                                                if (entry.breakMinutes > 0) " · −${entry.breakMinutes}m" else "",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ext.textTertiary
                                        )
                                    }
                                }

                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    SplitDurationText(
                                        duration = TimeDuration(entry.netMillis),
                                        numberSize = 25.sp,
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
                                                style = MaterialTheme.typography.labelLarge,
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

        // Luminous Liquid Glass Floating + Orb
        LiquidGlassBox(
            shape = CircleShape,
            tintColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.90f),
            borderTopColor = Color.White.copy(alpha = 0.65f),
            borderBottomColor = Color(0x33000000),
            elevation = 14.dp,
            onClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 22.dp)
                .size(62.dp)
        ) {
            Box(modifier = Modifier.matchParentSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add time period",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }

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
                    numberSize = 38.sp,
                    unitSize = 18.sp,
                    numberColor = MaterialTheme.colorScheme.onSurface,
                    unitColor = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${String.format("%.${precision}f", totalDuration.totalHours)} decimal hours · ${filtered.size} periods",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider(thickness = 0.5.dp, color = ext.hairline)
                SummaryRow("Average", TimeDuration(avgMs).formatCompact())
                SummaryRow("Longest", TimeDuration(longestMs).formatCompact())
                SummaryRow("Shortest", TimeDuration(shortestMs).formatCompact())

                if (byCategory.size > 1) {
                    HorizontalDivider(thickness = 0.5.dp, color = ext.hairline)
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
            withStyle(SpanStyle(color = numberColor, fontSize = numberSize, fontWeight = FontWeight.Light)) {
                append("−")
            }
        }
        if (parts.days > 0) {
            withStyle(SpanStyle(color = numberColor, fontSize = numberSize, fontWeight = FontWeight.Normal)) { append("${parts.days}") }
            withStyle(SpanStyle(color = unitColor, fontSize = unitSize, fontWeight = FontWeight.Medium)) { append("d ") }
        }
        if (parts.hours > 0) {
            withStyle(SpanStyle(color = numberColor, fontSize = numberSize, fontWeight = FontWeight.Normal)) { append("${parts.hours}") }
            withStyle(SpanStyle(color = unitColor, fontSize = unitSize, fontWeight = FontWeight.Medium)) {
                append(if (parts.minutes > 0) "hr " else "hr")
            }
        }
        if (parts.minutes > 0 || (parts.days == 0L && parts.hours == 0L)) {
            withStyle(SpanStyle(color = numberColor, fontSize = numberSize, fontWeight = FontWeight.Normal)) { append("${parts.minutes}") }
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
