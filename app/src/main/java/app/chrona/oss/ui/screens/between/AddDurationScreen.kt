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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.chrona.oss.data.local.DurationCategoryEntity
import app.chrona.oss.ui.components.ChronaTopBar
import app.chrona.oss.ui.components.formatTime
import app.chrona.oss.ui.components.rememberDatePicker
import app.chrona.oss.ui.components.rememberTimePicker
import app.chrona.oss.ui.state.BetweenState
import app.chrona.oss.ui.theme.ChronaTokens
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Dedicated Add / Edit Time Period screen matching the user's reference Screenshot 2:
 * - Back arrow + centered "Add" / "Edit" title + optional delete action
 * - Start Time card with quick NOW pill + outlined Time & Date pills
 * - End Time card with quick NOW pill + outlined Time & Date pills
 * - Live calculated duration card + break deduction + label + categories + Save button
 */
@Composable
fun AddDurationScreen(
    state: BetweenState,
    categories: List<DurationCategoryEntity>,
    use24Hour: Boolean,
    precision: Int,
    onUpdate: ((BetweenState) -> BetweenState) -> Unit,
    onSave: () -> Unit,
    onDelete: (() -> Unit)?,
    onAddCategory: (String, Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ChronaTokens.colors
    var showCategoryDialog by remember { mutableStateOf(false) }

    val openStartTime = rememberTimePicker(state.startTime, use24Hour) { t ->
        onUpdate { it.copy(startTime = t) }
    }
    val openStartDate = rememberDatePicker(state.startDate) { d ->
        onUpdate { it.copy(startDate = d) }
    }
    val openEndTime = rememberTimePicker(state.endTime, use24Hour) { t ->
        onUpdate { it.copy(endTime = t) }
    }
    val openEndDate = rememberDatePicker(state.endDate) { d ->
        onUpdate { it.copy(endDate = d) }
    }

    val res = state.result
    val isEditing = state.editingId != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ChronaTopBar(
            title = if (isEditing) "Edit" else "Add",
            onBackClick = onBack,
            actions = {
                if (isEditing && onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete period",
                            tint = ext.coral
                        )
                    }
                }
                IconButton(onClick = onSave) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = "Save",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Start Time Card
            TimePointCard(
                heading = "Start Time",
                time = state.startTime,
                date = state.startDate,
                use24Hour = use24Hour,
                onNow = {
                    onUpdate {
                        it.copy(
                            startDate = LocalDate.now(),
                            startTime = LocalTime.now().withSecond(0).withNano(0)
                        )
                    }
                },
                onPickTime = openStartTime,
                onPickDate = openStartDate
            )

            // Quick Swap Pill centered between cards
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                    onClick = {
                        onUpdate {
                            it.copy(
                                startDate = it.endDate,
                                startTime = it.endTime,
                                endDate = it.startDate,
                                endTime = it.startTime
                            )
                        }
                    },
                    shape = CircleShape,
                    color = ext.tonal,
                    border = BorderStroke(0.75.dp, ext.hairline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.SwapVert, contentDescription = "Swap", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Text("Swap", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // End Time Card
            TimePointCard(
                heading = "End Time",
                time = state.endTime,
                date = state.endDate,
                use24Hour = use24Hour,
                onNow = {
                    onUpdate {
                        it.copy(
                            endDate = LocalDate.now(),
                            endTime = LocalTime.now().withSecond(0).withNano(0)
                        )
                    }
                },
                onPickTime = openEndTime,
                onPickDate = openEndDate
            )

            // Live Calculated Result Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ext.bannerSurface,
                border = BorderStroke(1.dp, ext.bannerBorder),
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
                            text = "Duration",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.bannerText.copy(alpha = 0.72f)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${String.format("%.${precision}f", res.netDuration.totalHours)} hrs" +
                                if (res.crossedMidnight) " · Overnight" else "",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = ext.bannerText.copy(alpha = 0.7f)
                        )
                    }
                    SplitDurationText(
                        duration = res.netDuration,
                        numberSize = 28.sp,
                        unitSize = 15.sp,
                        numberColor = ext.bannerText,
                        unitColor = ext.bannerText.copy(alpha = 0.72f)
                    )
                }
            }

            // Break deduction & label card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.75.dp, ext.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Break", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = state.title,
                        onValueChange = { v -> onUpdate { it.copy(title = v) } },
                        label = { Text("Note / label (optional)") },
                        placeholder = { Text("e.g. Shift, Client call, Study") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        categories.forEach { cat ->
                            val selected = (state.selectedCategoryId ?: categories.firstOrNull()?.id) == cat.id
                            val dotColor = Color(cat.colorHex)
                            Surface(
                                onClick = { onUpdate { it.copy(selectedCategoryId = cat.id) } },
                                shape = CircleShape,
                                color = if (selected) dotColor.copy(alpha = 0.2f) else ext.tonal,
                                border = if (selected) BorderStroke(1.dp, dotColor.copy(alpha = 0.65f)) else null
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(Modifier.size(8.dp).clip(CircleShape).background(dotColor))
                                    Text(cat.name, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                                }
                            }
                        }
                        Surface(
                            onClick = { showCategoryDialog = true },
                            shape = CircleShape,
                            color = ext.tonal
                        ) {
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = "Add category",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp).size(18.dp)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onSave,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = if (isEditing) "Update Period" else "Save Period",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showCategoryDialog) {
        var name by remember { mutableStateOf("") }
        val palette = listOf(0xFF38BDF8L, 0xFF818CF8L, 0xFF4ADE80L, 0xFFFBBF24L, 0xFFFB7185L, 0xFF2DD4BFL)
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

@Composable
private fun TimePointCard(
    heading: String,
    time: LocalTime,
    date: LocalDate,
    use24Hour: Boolean,
    onNow: () -> Unit,
    onPickTime: () -> Unit,
    onPickDate: () -> Unit
) {
    val ext = ChronaTokens.colors
    val dateText = when (date) {
        LocalDate.now() -> "Today"
        LocalDate.now().minusDays(1) -> "Yesterday"
        LocalDate.now().plusDays(1) -> "Tomorrow"
        else -> date.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.75.dp, ext.hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = heading,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    onClick = onNow,
                    shape = CircleShape,
                    color = ext.tonalStrong.copy(alpha = 0.72f)
                ) {
                    Text(
                        text = "NOW",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = onPickTime,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (ext.isDark) 0.75f else 0.65f),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                    modifier = Modifier.weight(1.1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = formatTime(time, use24Hour),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                                fontSize = 17.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    onClick = onPickDate,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (ext.isDark) 0.75f else 0.65f),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 17.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
