package app.chrona.oss.ui.screens.age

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.DeleteOutline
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.chrona.oss.core.calc.AgeCalculator
import app.chrona.oss.core.export.ReportExporter
import app.chrona.oss.data.local.SavedBirthdayEntity
import app.chrona.oss.ui.components.ChronaCard
import app.chrona.oss.ui.components.formatDate
import app.chrona.oss.ui.components.rememberDatePicker
import app.chrona.oss.ui.state.AgeState
import app.chrona.oss.ui.theme.ChronaTokens
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun AgeCalculatorScreen(
    state: AgeState,
    birthdays: List<SavedBirthdayEntity>,
    onUpdate: ((AgeState) -> AgeState) -> Unit,
    onSaveBirthday: () -> Unit,
    onDeleteBirthday: (SavedBirthdayEntity) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ext = ChronaTokens.colors
    val nf = NumberFormat.getIntegerInstance()
    val res = state.result

    val openBirth = rememberDatePicker(state.birthDate) { d -> onUpdate { it.copy(birthDate = d) } }
    val openAsOf = rememberDatePicker(state.asOfDate) { d -> onUpdate { it.copy(asOfDate = d) } }

    val sortedBirthdays = birthdays.sortedBy {
        runCatching { AgeCalculator.calculate(LocalDate.parse(it.birthDateIso)).daysUntilNextBirthday }.getOrDefault(366L)
    }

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
                Text("Age", style = MaterialTheme.typography.headlineMedium)
                Row {
                    if (birthdays.isNotEmpty()) {
                        IconButton(onClick = {
                            val file = ReportExporter.exportBirthdaysPdf(context, sortedBirthdays)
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

        item {
            ChronaCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${res.years} years",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${res.months} months · ${res.days} days",
                    style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.coralContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Cake, contentDescription = null, tint = ext.coral, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (res.isBirthdayToday) {
                                "Birthday today"
                            } else {
                                "Next birthday in ${res.daysUntilNextBirthday} days (${res.nextBirthdayWeekday.getDisplayName(TextStyle.FULL, Locale.getDefault())})"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                            color = ext.coral
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        onClick = openBirth,
                        shape = RoundedCornerShape(14.dp),
                        color = ext.tonal,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text("Birth date", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                            Text(formatDate(state.birthDate), style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    Surface(
                        onClick = openAsOf,
                        shape = RoundedCornerShape(14.dp),
                        color = ext.tonal,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text("As of", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                            Text(formatDate(state.asOfDate), style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(thickness = 0.75.dp, color = ext.hairline)
                Spacer(Modifier.height(10.dp))
                AgeStatRow("Total months", nf.format(res.totalMonths))
                AgeStatRow("Total weeks", nf.format(res.totalWeeks))
                AgeStatRow("Total days", nf.format(res.totalDays))
                AgeStatRow("Total hours", nf.format(res.totalHours))
                AgeStatRow("Born on", res.birthWeekday.getDisplayName(TextStyle.FULL, Locale.getDefault()))
                AgeStatRow("Zodiac", res.zodiacSign)
            }
        }

        // Save birthday bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.personName,
                    onValueChange = { v -> onUpdate { it.copy(personName = v) } },
                    placeholder = { Text("Save birthday name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onSaveBirthday,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.height(52.dp)
                ) {
                    Text("Save")
                }
            }
        }

        if (sortedBirthdays.isNotEmpty()) {
            item {
                Text("Saved birthdays", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
            }
            items(sortedBirthdays, key = { it.id }) { b ->
                val birth = runCatching { LocalDate.parse(b.birthDateIso) }.getOrDefault(LocalDate.now())
                val a = AgeCalculator.calculate(birth)
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(b.name, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
                            Text(
                                "${formatDate(birth)} · ${a.zodiacSign}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${a.years}y", style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"))
                                Text(
                                    if (a.isBirthdayToday) "Today" else "in ${a.daysUntilNextBirthday}d",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.coral
                                )
                            }
                            IconButton(onClick = { onDeleteBirthday(b) }, modifier = Modifier.size(34.dp)) {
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

@Composable
private fun AgeStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
    }
}
