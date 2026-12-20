package app.chrona.oss.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.chrona.oss.core.calc.AgeCalculator
import app.chrona.oss.core.calc.AgeResult
import app.chrona.oss.core.calc.BetweenResult
import app.chrona.oss.core.calc.CalcResult
import app.chrona.oss.core.calc.DateArithmeticDelta
import app.chrona.oss.core.calc.DateCalculator
import app.chrona.oss.core.calc.DateDifferenceResult
import app.chrona.oss.core.calc.DurationCalculator
import app.chrona.oss.core.calc.ShiftPayBreakdown
import app.chrona.oss.core.calc.ShiftPayCalculator
import app.chrona.oss.core.calc.ShiftPayInput
import app.chrona.oss.core.calc.TimeDuration
import app.chrona.oss.core.calc.TimeExpressionEngine
import app.chrona.oss.data.local.CalculationHistoryEntity
import app.chrona.oss.data.local.ChronaDatabase
import app.chrona.oss.data.local.DurationCategoryEntity
import app.chrona.oss.data.local.DurationEntryEntity
import app.chrona.oss.data.local.SavedBirthdayEntity
import app.chrona.oss.data.local.WorkShiftEntity
import app.chrona.oss.data.prefs.ThemeMode
import app.chrona.oss.data.prefs.UserPreferences
import app.chrona.oss.data.prefs.UserPrefs
import app.chrona.oss.data.repository.ChronaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class DateCalcState(
    val isDifferenceMode: Boolean = false,
    val baseDate: LocalDate = LocalDate.now(),
    val baseTime: LocalTime = LocalTime.of(9, 0),
    val endDate: LocalDate = LocalDate.now().plusDays(30),
    val isSubtract: Boolean = false,
    val years: Int = 0,
    val months: Int = 0,
    val weeks: Int = 2,
    val days: Int = 0,
    val hours: Int = 0,
    val minutes: Int = 0
) {
    val arithmeticResult: LocalDateTime
        get() {
            val delta = DateArithmeticDelta(
                years = years.toLong(),
                months = months.toLong(),
                weeks = weeks.toLong(),
                days = days.toLong(),
                hours = hours.toLong(),
                minutes = minutes.toLong()
            )
            val base = LocalDateTime.of(baseDate, baseTime)
            return if (isSubtract) DateCalculator.subtract(base, delta) else DateCalculator.add(base, delta)
        }

    val differenceResult: DateDifferenceResult
        get() = DateCalculator.difference(baseDate, endDate)
}

enum class DurationSort(val label: String) {
    NEWEST("Newest first"),
    OLDEST("Oldest first"),
    LONGEST("Longest first"),
    SHORTEST("Shortest first"),
    NAME("Label A–Z")
}

data class BetweenState(
    val editingId: Long? = null,
    val title: String = "",
    val startDate: LocalDate = LocalDate.now(),
    val startTime: LocalTime = LocalTime.now().withSecond(0).withNano(0),
    val endDate: LocalDate = LocalDate.now(),
    val endTime: LocalTime = LocalTime.now().withSecond(0).withNano(0),
    val breakMinutes: Int = 0,
    val selectedCategoryId: Long? = null
) {
    val result: BetweenResult
        get() {
            val startDt = LocalDateTime.of(startDate, startTime)
            val endDt = LocalDateTime.of(endDate, endTime)
            return if (startDate == endDate && endTime.isBefore(startTime)) {
                DurationCalculator.betweenTimes(startTime, endTime, breakMinutes)
            } else {
                DurationCalculator.betweenDateTimes(startDt, endDt, breakMinutes)
            }
        }
}

data class AgeState(
    val birthDate: LocalDate = LocalDate.of(1998, 6, 15),
    val asOfDate: LocalDate = LocalDate.now(),
    val personName: String = ""
) {
    val result: AgeResult get() = AgeCalculator.calculate(birthDate, asOfDate)
}

data class ShiftState(
    val label: String = "Day Shift",
    val shiftDate: LocalDate = LocalDate.now(),
    val clockIn: LocalTime = LocalTime.of(9, 0),
    val clockOut: LocalTime = LocalTime.of(18, 30),
    val breakMinutes: Int = 30,
    val hourlyRateText: String = "25",
    val regularThresholdText: String = "8",
    val otMultiplierText: String = "1.5",
    val differentialText: String = "0"
) {
    val breakdown: ShiftPayBreakdown
        get() = ShiftPayCalculator.calculate(
            ShiftPayInput(
                clockIn = clockIn,
                clockOut = clockOut,
                unpaidBreakMinutes = breakMinutes,
                hourlyRate = hourlyRateText.toDoubleOrNull() ?: 0.0,
                regularHoursThreshold = regularThresholdText.toDoubleOrNull() ?: 8.0,
                overtimeMultiplier = otMultiplierText.toDoubleOrNull() ?: 1.5,
                differentialPerHour = differentialText.toDoubleOrNull() ?: 0.0
            )
        )
}

class ChronaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = ChronaDatabase.getInstance(application)
    private val repo = ChronaRepository(db)
    private val prefsStore = UserPreferences(application)

    val prefs: StateFlow<UserPrefs> = prefsStore.prefsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        UserPrefs()
    )

    val history: StateFlow<List<CalculationHistoryEntity>> = repo.history.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val categories: StateFlow<List<DurationCategoryEntity>> = repo.categories.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val durationEntries: StateFlow<List<DurationEntryEntity>> = repo.durationEntries.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val birthdays: StateFlow<List<SavedBirthdayEntity>> = repo.birthdays.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val shifts: StateFlow<List<WorkShiftEntity>> = repo.shifts.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    private val _expression = MutableStateFlow("2h 35m + 3h 45m")
    val expression: StateFlow<String> = _expression.asStateFlow()

    private val _calcResult = MutableStateFlow<CalcResult>(TimeExpressionEngine.evaluate("2h 35m + 3h 45m"))
    val calcResult: StateFlow<CalcResult> = _calcResult.asStateFlow()

    private val _between = MutableStateFlow(BetweenState())
    val between: StateFlow<BetweenState> = _between.asStateFlow()

    private val _dateCalc = MutableStateFlow(DateCalcState())
    val dateCalc: StateFlow<DateCalcState> = _dateCalc.asStateFlow()

    private val _age = MutableStateFlow(AgeState())
    val age: StateFlow<AgeState> = _age.asStateFlow()

    private val _shift = MutableStateFlow(ShiftState())
    val shift: StateFlow<ShiftState> = _shift.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureDefaultCategories()
        }
    }

    // --- Time Calculator ---
    fun appendToken(token: String) {
        val current = _expression.value
        val needsSpace = token in listOf("+", "−", "×", "÷") &&
            current.isNotEmpty() && !current.last().isWhitespace()
        val trailingSpace = if (token in listOf("+", "−", "×", "÷")) " " else ""
        val next = current + (if (needsSpace) " " else "") + token + trailingSpace
        updateExpression(next)
    }

    fun backspace() {
        val trimmed = _expression.value.trimEnd()
        if (trimmed.isEmpty()) {
            updateExpression("")
        } else {
            updateExpression(trimmed.dropLast(1))
        }
    }

    fun clearExpression() = updateExpression("")

    fun loadExpression(expr: String) = updateExpression(expr)

    private fun updateExpression(expr: String) {
        _expression.value = expr
        _calcResult.value = TimeExpressionEngine.evaluate(expr)
    }

    fun commitCalculation() {
        val expr = _expression.value.trim()
        val res = TimeExpressionEngine.evaluate(expr)
        if (expr.isEmpty() || res !is CalcResult.Success) return
        val formatted = if (res.isScalar) {
            String.format("%.${prefs.value.decimalPrecision}f", res.scalarValue)
                .trimEnd('0')
                .trimEnd('.')
        } else {
            res.duration.formatCompact(includeDays = res.duration.absMillis >= 86_400_000L * 2)
        }
        viewModelScope.launch {
            repo.saveCalculation(
                CalculationHistoryEntity(
                    expression = expr,
                    resultFormatted = formatted,
                    resultMillis = res.duration.totalMillis,
                    isScalar = res.isScalar,
                    scalarValue = res.scalarValue
                )
            )
        }
        _expression.value = if (res.isScalar) formatted else formatted
        _calcResult.value = TimeExpressionEngine.evaluate(_expression.value)
    }

    fun toggleHistoryPin(item: CalculationHistoryEntity) {
        viewModelScope.launch { repo.togglePin(item.id, !item.isPinned) }
    }

    fun deleteHistoryItem(item: CalculationHistoryEntity) {
        viewModelScope.launch { repo.deleteHistory(item) }
    }

    fun clearUnpinnedHistory() {
        viewModelScope.launch { repo.clearUnpinnedHistory() }
    }

    // --- Time Between ---
    fun updateBetween(transform: (BetweenState) -> BetweenState) {
        _between.update(transform)
    }

    fun startNewDuration() {
        val nowTime = LocalTime.now().withSecond(0).withNano(0)
        val today = LocalDate.now()
        _between.value = BetweenState(
            editingId = null,
            title = "",
            startDate = today,
            startTime = nowTime,
            endDate = today,
            endTime = nowTime,
            breakMinutes = 0,
            selectedCategoryId = categories.value.firstOrNull()?.id
        )
    }

    fun startEditDuration(entry: DurationEntryEntity) {
        val fallbackDate = java.time.Instant.ofEpochMilli(entry.createdAt)
            .atZone(java.time.ZoneId.systemDefault())
            .toLocalDate()
        val sDate = entry.startDateIso.takeIf { it.isNotBlank() }?.let {
            runCatching { LocalDate.parse(it) }.getOrNull()
        } ?: fallbackDate
        val eDate = entry.endDateIso.takeIf { it.isNotBlank() }?.let {
            runCatching { LocalDate.parse(it) }.getOrNull()
        } ?: if (entry.crossedMidnight) sDate.plusDays(1) else sDate

        _between.value = BetweenState(
            editingId = entry.id,
            title = entry.title,
            startDate = sDate,
            startTime = LocalTime.of(entry.startHour.coerceIn(0, 23), entry.startMinute.coerceIn(0, 59)),
            endDate = eDate,
            endTime = LocalTime.of(entry.endHour.coerceIn(0, 23), entry.endMinute.coerceIn(0, 59)),
            breakMinutes = entry.breakMinutes,
            selectedCategoryId = entry.categoryId
        )
    }

    fun saveDurationEntry() {
        val b = _between.value
        val res = b.result
        val safeEndDate = if (b.startDate == b.endDate && b.endTime.isBefore(b.startTime)) {
            b.startDate.plusDays(1)
        } else {
            b.endDate
        }
        val entity = DurationEntryEntity(
            id = b.editingId ?: 0L,
            title = b.title.trim(),
            categoryId = b.selectedCategoryId ?: categories.value.firstOrNull()?.id,
            startDateIso = b.startDate.toString(),
            startHour = b.startTime.hour,
            startMinute = b.startTime.minute,
            endDateIso = safeEndDate.toString(),
            endHour = b.endTime.hour,
            endMinute = b.endTime.minute,
            breakMinutes = b.breakMinutes,
            netMillis = kotlin.math.abs(res.netDuration.totalMillis),
            crossedMidnight = res.crossedMidnight
        )
        viewModelScope.launch {
            if (b.editingId != null) {
                repo.updateDurationEntry(entity)
            } else {
                repo.saveDurationEntry(entity)
            }
        }
    }

    fun deleteDurationEntry(entry: DurationEntryEntity) {
        viewModelScope.launch { repo.deleteDurationEntry(entry) }
    }

    fun clearAllDurations() {
        viewModelScope.launch { repo.clearAllDurationEntries() }
    }

    fun addCategory(name: String, colorHex: Long) {
        if (name.isBlank()) return
        viewModelScope.launch { repo.addCategory(name, colorHex) }
    }

    fun deleteCategory(category: DurationCategoryEntity) {
        viewModelScope.launch { repo.deleteCategory(category) }
    }

    // --- Date Calculator ---
    fun updateDateCalc(transform: (DateCalcState) -> DateCalcState) {
        _dateCalc.update(transform)
    }

    // --- Age Calculator ---
    fun updateAge(transform: (AgeState) -> AgeState) {
        _age.update(transform)
    }

    fun saveBirthday() {
        val a = _age.value
        if (a.personName.isBlank()) return
        viewModelScope.launch {
            repo.saveBirthday(
                SavedBirthdayEntity(
                    name = a.personName.trim(),
                    birthDateIso = a.birthDate.toString()
                )
            )
        }
        _age.update { it.copy(personName = "") }
    }

    fun deleteBirthday(entity: SavedBirthdayEntity) {
        viewModelScope.launch { repo.deleteBirthday(entity) }
    }

    // --- Work Shift & Pay ---
    fun updateShift(transform: (ShiftState) -> ShiftState) {
        _shift.update(transform)
    }

    fun saveShift() {
        val s = _shift.value
        val b = s.breakdown
        val cur = prefs.value.currencySymbol
        viewModelScope.launch {
            repo.saveShift(
                WorkShiftEntity(
                    label = s.label.trim().ifEmpty { "Shift" },
                    shiftDateIso = s.shiftDate.toString(),
                    clockInHour = s.clockIn.hour,
                    clockInMinute = s.clockIn.minute,
                    clockOutHour = s.clockOut.hour,
                    clockOutMinute = s.clockOut.minute,
                    breakMinutes = s.breakMinutes,
                    hourlyRate = s.hourlyRateText.toDoubleOrNull() ?: 0.0,
                    regularThreshold = s.regularThresholdText.toDoubleOrNull() ?: 8.0,
                    overtimeMultiplier = s.otMultiplierText.toDoubleOrNull() ?: 1.5,
                    differentialPerHour = s.differentialText.toDoubleOrNull() ?: 0.0,
                    regularHours = b.regularHours,
                    overtimeHours = b.overtimeHours,
                    totalGrossPay = b.totalGrossPay,
                    currencySymbol = cur
                )
            )
        }
    }

    fun deleteShift(entity: WorkShiftEntity) {
        viewModelScope.launch { repo.deleteShift(entity) }
    }

    // --- Settings ---
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { prefsStore.setThemeMode(mode) }
    fun setDynamicColor(enabled: Boolean) = viewModelScope.launch { prefsStore.setDynamicColor(enabled) }
    fun setUse24Hour(use24: Boolean) = viewModelScope.launch { prefsStore.setUse24Hour(use24) }
    fun setHaptics(enabled: Boolean) = viewModelScope.launch { prefsStore.setHapticsEnabled(enabled) }
    fun setPrecision(p: Int) = viewModelScope.launch { prefsStore.setDecimalPrecision(p) }
    fun setCurrency(symbol: String) = viewModelScope.launch { prefsStore.setCurrencySymbol(symbol) }
    fun setHolidayRegion(region: String) = viewModelScope.launch { prefsStore.setHolidayRegion(region) }
    fun clearAllData() = viewModelScope.launch { repo.clearAllData() }
}
