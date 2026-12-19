package app.chrona.oss.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

fun formatTime(time: LocalTime, use24Hour: Boolean): String {
    val pattern = if (use24Hour) "HH:mm" else "h:mm a"
    return time.format(DateTimeFormatter.ofPattern(pattern))
}

fun formatTime(hour: Int, minute: Int, use24Hour: Boolean): String =
    formatTime(LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59)), use24Hour)

fun formatDate(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))

@Composable
fun rememberTimePicker(
    initial: LocalTime,
    use24Hour: Boolean,
    onPicked: (LocalTime) -> Unit
): () -> Unit {
    val context = LocalContext.current
    return {
        TimePickerDialog(
            context,
            { _, hourOfDay, minute -> onPicked(LocalTime.of(hourOfDay, minute)) },
            initial.hour,
            initial.minute,
            use24Hour
        ).show()
    }
}

@Composable
fun rememberDatePicker(
    initial: LocalDate,
    onPicked: (LocalDate) -> Unit
): () -> Unit {
    val context = LocalContext.current
    return {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth -> onPicked(LocalDate.of(year, month + 1, dayOfMonth)) },
            initial.year,
            initial.monthValue - 1,
            initial.dayOfMonth
        ).show()
    }
}
