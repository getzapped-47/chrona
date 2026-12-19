package app.chrona.oss.ui.screens.between

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.chrona.oss.core.calc.TimeDuration
import app.chrona.oss.core.export.ReportExporter
import app.chrona.oss.data.local.DurationCategoryEntity
import app.chrona.oss.data.local.DurationEntryEntity
import app.chrona.oss.ui.components.ChronaCard
import app.chrona.oss.ui.components.formatTime
import app.chrona.oss.ui.components.rememberTimePicker
import app.chrona.oss.ui.state.BetweenState
import app.chrona.oss.ui.theme.ChronaTokens

@Composable
fun TimeBetweenScreen(
    state: BetweenState,
    categories: List<DurationCategoryEntity>,
    entries: List<DurationEntryEntity>,
    use24Hour: Boolean,
    precision: Int,
    onUpdate: ((BetweenState) -> BetweenState) -> Unit,
    onSave: () -> Unit,
    onDeleteEntry: (DurationEntryEntity) -> Unit,
    onAddCategory: (String, Long) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ext = ChronaTokens.colors
    var showCategoryDialog by remember { mutableStateOf(false) }
    var filterCategoryId by remember { mutableStateOf<Long?>(null) }

    val openStart = rememberTimePicker(state.startTime, use24Hour) { t ->
        onUpdate { it.copy(startTime = t) }
    }
    val openEnd = rememberTimePicker(state.endTime, use24Hour) { t ->
        onUpdate { it.copy(endTime = t) }
    }

    val res = state.result
    val filteredEntries = if (filterCategoryId == null) entries else entries.filter { it.categoryId == filterCategoryId }
    val catMap = categories.associateBy { it.id }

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
                Text("Time Between", style = MaterialTheme.typography.headlineMedium)
                Row {
                    if (entries.isNotEmpty()) {
                        IconButton(onClick = {
                            val file = ReportExporter.exportDurationsPdf(context, entries, categories)
                            ReportExporter.shareFile(context, file, "application/pdf")
                        }) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = "Export PDF", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Result summary card
        item {
            ChronaCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = res.netDuration.formatCompact(),
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${res.netDuration.formatClock(false)}  ·  ${String.format("%.${precision}f", res.netDuration.totalHours)} hrs" +
                                if (res.crossedMidnight) "  ·  Overnight" else "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (res.breakDuration.totalMillis > 0) {
                        Surface(
                            shape = CircleShape,
                            color = ext.tonal
                        ) {
                            Text(
                                text = "−${state.breakMinutes}m break",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = openStart,
                        shape = RoundedCornerShape(16.dp),
                        color = ext.tonal,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Start", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                formatTime(state.startTime, use24Hour),
                                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum")
                            )
                        }
                    }

                    IconButton(onClick = {
                        onUpdate { it.copy(startTime = it.endTime, endTime = it.startTime) }
                    }) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap", tint = MaterialTheme.colorScheme.primary)
                    }

                    Surface(
                        onClick = openEnd,
                        shape = RoundedCornerShape(16.dp),
                        color = ext.tonal,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("End", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                formatTime(state.endTime, use24Hour),
                                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum")
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Break quick chips
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Break", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(4.dp))
                    listOf(0, 15, 30, 45, 60).forEach { mins ->
                        val active = state.breakMinutes == mins
                        Surface(
                            onClick = { onUpdate { it.copy(breakMinutes = mins) } },
                            shape = CircleShape,
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else ext.tonal
                        ) {
                            Text(
                                text = if (mins == 0) "None" else "${mins}m",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = state.title,
                    onValueChange = { v -> onUpdate { it.copy(title = v) } },
                    placeholder = { Text("Label (e.g. Deep work, Morning run)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    categories.forEach { cat ->
                        val selected = (state.selectedCategoryId ?: categories.firstOrNull()?.id) == cat.id
                        val dotColor = Color(cat.colorHex)
                        Surface(
                            onClick = { onUpdate { it.copy(selectedCategoryId = cat.id) } },
                            shape = CircleShape,
                            color = if (selected) dotColor.copy(alpha = 0.14f) else ext.tonal,
                            border = if (selected) BorderStroke(1.dp, dotColor.copy(alpha = 0.55f)) else null
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(dotColor))
                                Text(cat.name, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                    Surface(
                        onClick = { showCategoryDialog = true },
                        shape = CircleShape,
                        color = ext.tonal
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add category", modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = onSave,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Save Duration", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                }
            }
        }

        // Category filter chips & list header
        if (entries.isNotEmpty()) {
            item {
                val filteredTotal = TimeDuration(filteredEntries.sumOf { it.netMillis })
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Saved (${filteredEntries.size})", style = MaterialTheme.typography.titleMedium)
                    Text(
                        filteredTotal.formatCompact(),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = { filterCategoryId = null },
                        shape = CircleShape,
                        color = if (filterCategoryId == null) MaterialTheme.colorScheme.onBackground else ext.tonal
                    ) {
                        Text(
                            "All",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (filterCategoryId == null) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    categories.forEach { cat ->
                        val active = filterCategoryId == cat.id
                        Surface(
                            onClick = { filterCategoryId = if (active) null else cat.id },
                            shape = CircleShape,
                            color = if (active) Color(cat.colorHex) else ext.tonal
                        ) {
                            Text(
                                cat.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            items(filteredEntries, key = { it.id }) { entry ->
                val cat = catMap[entry.categoryId]
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(cat?.colorHex ?: 0xFF8A8A96))
                            )
                            Column {
                                Text(entry.title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
                                Text(
                                    "${formatTime(entry.startHour, entry.startMinute, use24Hour)} – ${formatTime(entry.endHour, entry.endMinute, use24Hour)}" +
                                        (cat?.let { " · ${it.name}" } ?: "") +
                                        if (entry.breakMinutes > 0) " · −${entry.breakMinutes}m" else "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                TimeDuration(entry.netMillis).formatCompact(),
                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(onClick = { onDeleteEntry(entry) }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = ext.textTertiary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    HorizontalDivider(thickness = 0.75.dp, color = ext.hairline)
                }
            }
        }

        item { Spacer(Modifier.height(96.dp)) }
    }

    if (showCategoryDialog) {
        var name by remember { mutableStateOf("") }
        val palette = listOf(0xFF2451E6L, 0xFF5F45C2L, 0xFF16794BL, 0xFFB46900L, 0xFFC83546L, 0xFF0E7490L)
        var pickedColor by remember { mutableStateOf(palette.first()) }
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            title = { Text("New category") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = { Text("Category name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        palette.forEach { hex ->
                            Surface(
                                onClick = { pickedColor = hex },
                                shape = CircleShape,
                                color = Color(hex),
                                border = if (pickedColor == hex) BorderStroke(2.5.dp, MaterialTheme.colorScheme.onSurface) else null,
                                modifier = Modifier.size(28.dp)
                            ) {}
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onAddCategory(name, pickedColor)
                    showCategoryDialog = false
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showCategoryDialog = false }) { Text("Cancel") }
            }
        )
    }
}
