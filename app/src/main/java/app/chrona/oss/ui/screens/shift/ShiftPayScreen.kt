package app.chrona.oss.ui.screens.shift

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.chrona.oss.core.export.ReportExporter
import app.chrona.oss.data.local.WorkShiftEntity
import app.chrona.oss.ui.components.ChronaCard
import app.chrona.oss.ui.components.formatDate
import app.chrona.oss.ui.components.formatTime
import app.chrona.oss.ui.components.rememberDatePicker
import app.chrona.oss.ui.components.rememberTimePicker
import app.chrona.oss.ui.state.ShiftState
import app.chrona.oss.ui.theme.ChronaTokens

@Composable
fun ShiftPayScreen(
    state: ShiftState,
    shifts: List<WorkShiftEntity>,
    currency: String,
    use24Hour: Boolean,
    onUpdate: ((ShiftState) -> ShiftState) -> Unit,
    onSaveShift: () -> Unit,
    onDeleteShift: (WorkShiftEntity) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ext = ChronaTokens.colors
    val b = state.breakdown

    val openDate = rememberDatePicker(state.shiftDate) { d -> onUpdate { it.copy(shiftDate = d) } }
    val openIn = rememberTimePicker(state.clockIn, use24Hour) { t -> onUpdate { it.copy(clockIn = t) } }
    val openOut = rememberTimePicker(state.clockOut, use24Hour) { t -> onUpdate { it.copy(clockOut = t) } }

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
                Text("Work Shift", style = MaterialTheme.typography.headlineMedium)
                Row {
                    if (shifts.isNotEmpty()) {
                        IconButton(onClick = {
                            val csv = ReportExporter.exportShiftsCsv(context, shifts)
                            ReportExporter.shareFile(context, csv, "text/csv")
                        }) {
                            Icon(Icons.Rounded.Description, contentDescription = "Export CSV", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = {
                            val pdf = ReportExporter.exportShiftsPdf(context, shifts, currency)
                            ReportExporter.shareFile(context, pdf, "application/pdf")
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

        // Earnings breakdown card
        item {
            ChronaCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "$currency${String.format("%.2f", b.totalGrossPay)}",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${b.netDuration.formatCompact()} net (${String.format("%.2f", b.netHours)} hrs)" +
                        if (b.crossedMidnight) " · Overnight" else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Proportion bar: Regular (Sage) vs Overtime (Amber)
                Spacer(Modifier.height(14.dp))
                val totalH = b.netHours.coerceAtLeast(0.001)
                val regFraction = (b.regularHours / totalH).toFloat().coerceIn(0f, 1f)
                val otFraction = (b.overtimeHours / totalH).toFloat().coerceIn(0f, 1f)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(ext.tonal)
                ) {
                    if (regFraction > 0f) {
                        Box(Modifier.weight(regFraction).fillMaxHeight().background(ext.sage))
                    }
                    if (otFraction > 0f) {
                        Box(Modifier.weight(otFraction).fillMaxHeight().background(ext.amber))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        "Regular ${String.format("%.2f", b.regularHours)}h · $currency${String.format("%.2f", b.regularPay)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.sage
                    )
                    Text(
                        "OT ${String.format("%.2f", b.overtimeHours)}h · $currency${String.format("%.2f", b.overtimePay)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.amber
                    )
                }

                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Surface(onClick = openIn, shape = RoundedCornerShape(14.dp), color = ext.tonal, modifier = Modifier.weight(1f)) {
                        Column(Modifier.padding(12.dp)) {
                            Text("Clock in", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                            Text(formatTime(state.clockIn, use24Hour), style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"))
                        }
                    }
                    Surface(onClick = openOut, shape = RoundedCornerShape(14.dp), color = ext.tonal, modifier = Modifier.weight(1f)) {
                        Column(Modifier.padding(12.dp)) {
                            Text("Clock out", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                            Text(formatTime(state.clockOut, use24Hour), style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"))
                        }
                    }
                    Surface(onClick = openDate, shape = RoundedCornerShape(14.dp), color = ext.tonal, modifier = Modifier.weight(1.1f)) {
                        Column(Modifier.padding(12.dp)) {
                            Text("Date", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                            Text(formatDate(state.shiftDate).substringBefore(","), style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Unpaid break", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    listOf(0, 15, 30, 45, 60).forEach { mins ->
                        val active = state.breakMinutes == mins
                        Surface(
                            onClick = { onUpdate { it.copy(breakMinutes = mins) } },
                            shape = CircleShape,
                            color = if (active) ext.sageContainer else ext.tonal
                        ) {
                            Text(
                                if (mins == 0) "None" else "${mins}m",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) ext.sage else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = state.hourlyRateText,
                        onValueChange = { v -> onUpdate { it.copy(hourlyRateText = v) } },
                        label = { Text("Rate ($currency/h)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = state.regularThresholdText,
                        onValueChange = { v -> onUpdate { it.copy(regularThresholdText = v) } },
                        label = { Text("Reg hrs") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = state.otMultiplierText,
                        onValueChange = { v -> onUpdate { it.copy(otMultiplierText = v) } },
                        label = { Text("OT mult (×)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = state.differentialText,
                        onValueChange = { v -> onUpdate { it.copy(differentialText = v) } },
                        label = { Text("Diff (+$currency/h)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.label,
                    onValueChange = { v -> onUpdate { it.copy(label = v) } },
                    label = { Text("Shift label") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onSaveShift,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Log Shift", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                }
            }
        }

        if (shifts.isNotEmpty()) {
            val totalPay = shifts.sumOf { it.totalGrossPay }
            val totalHrs = shifts.sumOf { it.regularHours + it.overtimeHours }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Shift log (${shifts.size})", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${String.format("%.1f", totalHrs)}h · $currency${String.format("%.2f", totalPay)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = ext.sage
                    )
                }
            }
            items(shifts, key = { it.id }) { s ->
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${s.shiftDateIso} · ${s.label}", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
                            Text(
                                "${formatTime(s.clockInHour, s.clockInMinute, use24Hour)} – ${formatTime(s.clockOutHour, s.clockOutMinute, use24Hour)} · ${String.format("%.2f", s.regularHours)}h reg / ${String.format("%.2f", s.overtimeHours)}h OT",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${s.currencySymbol}${String.format("%.2f", s.totalGrossPay)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                color = ext.sage
                            )
                            IconButton(onClick = { onDeleteShift(s) }, modifier = Modifier.size(34.dp)) {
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
}
