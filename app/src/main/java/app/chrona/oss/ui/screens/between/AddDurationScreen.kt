package app.chrona.oss.ui.screens.between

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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import app.chrona.oss.ui.components.LiquidGlassBackdrop
import app.chrona.oss.ui.components.LiquidGlassBox
import app.chrona.oss.ui.components.formatTime
import app.chrona.oss.ui.components.rememberDatePicker
import app.chrona.oss.ui.components.rememberTimePicker
import app.chrona.oss.ui.state.BetweenState
import app.chrona.oss.ui.theme.ChronaTokens
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Apple iOS 26 Liquid Glass Add / Edit Period screen:
 * - Floating glass Back orb + centered title + glass confirm Check orb
 * - Start Time & End Time glass cards with Now capsule pills & specular Time/Date pickers
 * - Swap pill, live tinted duration glass banner, breaks, label, and category chips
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

    LiquidGlassBackdrop(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            ChronaTopBar(
                title = if (isEditing) "Edit Period" else "Add Period",
                onBackClick = onBack,
                actions = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isEditing && onDelete != null) {
                            LiquidGlassBox(
                                shape = CircleShape,
                                tintColor = ext.coralContainer,
                                onClick = onDelete,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(Modifier.matchParentSize(), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = ext.coral, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                        LiquidGlassBox(
                            shape = CircleShape,
                            tintColor = MaterialTheme.colorScheme.primary,
                            borderTopColor = Color.White.copy(alpha = 0.6f),
                            onClick = onSave,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(Modifier.matchParentSize(), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Check, contentDescription = "Save", tint = Color.White, modifier = Modifier.size(21.dp))
                            }
                        }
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

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    LiquidGlassBox(
                        shape = CircleShape,
                        tintColor = ext.glassElevated,
                        onClick = {
                            onUpdate {
                                it.copy(
                                    startDate = it.endDate,
                                    startTime = it.endTime,
                                    endDate = it.startDate,
                                    endTime = it.startTime
                                )
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.SwapVert, contentDescription = "Swap", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text("Swap", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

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

                // Live Calculated Duration Glass Banner
                LiquidGlassBox(
                    shape = RoundedCornerShape(24.dp),
                    tintColor = ext.bannerSurface,
                    borderTopColor = ext.bannerBorder,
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
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.bannerText.copy(alpha = 0.72f)
                            )
                            Text(
                                text = "${String.format("%.${precision}f", res.netDuration.totalHours)} hrs" +
                                    if (res.crossedMidnight) " · Overnight" else "",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = ext.bannerText.copy(alpha = 0.65f)
                            )
                        }
                        SplitDurationText(
                            duration = res.netDuration,
                            numberSize = 30.sp,
                            unitSize = 15.sp,
                            numberColor = ext.bannerText,
                            unitColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Breaks, Label & Category Glass Group
                LiquidGlassBox(
                    shape = RoundedCornerShape(24.dp),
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
                            Spacer(Modifier.width(2.dp))
                            listOf(0, 15, 30, 45, 60).forEach { mins ->
                                val active = state.breakMinutes == mins
                                LiquidGlassBox(
                                    shape = CircleShape,
                                    tintColor = if (active) MaterialTheme.colorScheme.primaryContainer else ext.tonal,
                                    borderTopColor = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else ext.glassBorderTop,
                                    onClick = { onUpdate { it.copy(breakMinutes = mins) } }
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
                            shape = RoundedCornerShape(16.dp),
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
                                LiquidGlassBox(
                                    shape = CircleShape,
                                    tintColor = if (selected) dotColor.copy(alpha = 0.22f) else ext.tonal,
                                    borderTopColor = if (selected) dotColor.copy(alpha = 0.7f) else ext.glassBorderTop,
                                    onClick = { onUpdate { it.copy(selectedCategoryId = cat.id) } }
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
                            LiquidGlassBox(
                                shape = CircleShape,
                                tintColor = ext.tonal,
                                onClick = { showCategoryDialog = true }
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = "Add category",
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp).size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Luminous Full-Width Save Glass Pill
                LiquidGlassBox(
                    shape = CircleShape,
                    tintColor = MaterialTheme.colorScheme.primary,
                    borderTopColor = Color.White.copy(alpha = 0.55f),
                    elevation = 10.dp,
                    onClick = onSave,
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Box(Modifier.matchParentSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isEditing) "Update Period" else "Save Period",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showCategoryDialog) {
        var name by remember { mutableStateOf("") }
        val palette = listOf(0xFF0A84FFL, 0xFF5E5CE6L, 0xFF30D158L, 0xFFFF9F0AL, 0xFFFF375FL, 0xFF64D2FFL)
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
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .padding(2.dp)
                            ) {
                                LiquidGlassBox(
                                    shape = CircleShape,
                                    tintColor = Color(hex),
                                    borderTopColor = if (pickedColor == hex) Color.White else Color.Transparent,
                                    borderBottomColor = if (pickedColor == hex) Color.White else Color.Transparent,
                                    onClick = { pickedColor = hex },
                                    modifier = Modifier.fillMaxSize()
                                ) {}
                            }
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

    LiquidGlassBox(
        shape = RoundedCornerShape(24.dp),
        elevation = if (ext.isDark) 0.dp else 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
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
                LiquidGlassBox(
                    shape = CircleShape,
                    tintColor = ext.tonalStrong,
                    onClick = onNow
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
                LiquidGlassBox(
                    shape = RoundedCornerShape(16.dp),
                    tintColor = MaterialTheme.colorScheme.primaryContainer,
                    borderTopColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                    onClick = onPickTime,
                    modifier = Modifier.weight(1.1f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = formatTime(time, use24Hour),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                                fontSize = 16.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }

                LiquidGlassBox(
                    shape = RoundedCornerShape(16.dp),
                    tintColor = MaterialTheme.colorScheme.primaryContainer,
                    borderTopColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                    onClick = onPickDate,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.5.sp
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
