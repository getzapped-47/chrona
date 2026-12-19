package app.chrona.oss.ui.screens.settings

import android.os.Build
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.chrona.oss.data.prefs.ThemeMode
import app.chrona.oss.data.prefs.UserPrefs
import app.chrona.oss.ui.theme.ChronaTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    prefs: UserPrefs,
    onThemeMode: (ThemeMode) -> Unit,
    onDynamicColor: (Boolean) -> Unit,
    onUse24Hour: (Boolean) -> Unit,
    onHaptics: (Boolean) -> Unit,
    onPrecision: (Int) -> Unit,
    onCurrency: (String) -> Unit,
    onClearAllData: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = ChronaTokens.colors
    var confirmClear by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Settings", style = MaterialTheme.typography.titleLarge)

            // Theme mode chips
            Text("Appearance", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemeMode.entries.forEach { mode ->
                    val active = prefs.themeMode == mode
                    Surface(
                        onClick = { onThemeMode(mode) },
                        shape = CircleShape,
                        color = if (active) MaterialTheme.colorScheme.primaryContainer else ext.tonal
                    ) {
                        Text(
                            mode.name.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                ToggleRow(
                    title = "Material You dynamic color",
                    subtitle = "Match system wallpaper palette",
                    checked = prefs.useDynamicColor,
                    onCheckedChange = onDynamicColor
                )
            }

            HorizontalDivider(thickness = 0.75.dp, color = ext.hairline)

            ToggleRow(
                title = "24-hour clock",
                subtitle = "Format times as 14:30 instead of 2:30 PM",
                checked = prefs.use24Hour,
                onCheckedChange = onUse24Hour
            )
            ToggleRow(
                title = "Haptic feedback",
                subtitle = "Subtle tactile ticks on keypad press",
                checked = prefs.hapticsEnabled,
                onCheckedChange = onHaptics
            )

            // Decimal precision
            Text("Decimal precision", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 2, 3, 4).forEach { p ->
                    val active = prefs.decimalPrecision == p
                    Surface(
                        onClick = { onPrecision(p) },
                        shape = CircleShape,
                        color = if (active) MaterialTheme.colorScheme.primaryContainer else ext.tonal
                    ) {
                        Text(
                            "$p",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Currency symbol
            Text("Shift currency", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("$", "₹", "€", "£", "¥", "A$", "C$").forEach { sym ->
                    val active = prefs.currencySymbol == sym
                    Surface(
                        onClick = { onCurrency(sym) },
                        shape = CircleShape,
                        color = if (active) MaterialTheme.colorScheme.primaryContainer else ext.tonal
                    ) {
                        Text(
                            sym,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 0.75.dp, color = ext.hairline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Local storage only", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
                    Text("No ads, no analytics, zero internet permission", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            TextButton(onClick = { confirmClear = true }) {
                Text("Delete all saved records", color = ext.coral)
            }

            Text(
                text = "Chrona v2.0.0 · Liquid Glass · MIT Open Source",
                style = MaterialTheme.typography.labelSmall,
                color = ext.textTertiary
            )
            Spacer(Modifier.height(4.dp))
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Delete all records?") },
            text = { Text("This clears calculation history, saved durations, birthdays, and shift logs on this device.") },
            confirmButton = {
                TextButton(onClick = {
                    onClearAllData()
                    confirmClear = false
                    onDismiss()
                }) { Text("Delete", color = ext.coral) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
