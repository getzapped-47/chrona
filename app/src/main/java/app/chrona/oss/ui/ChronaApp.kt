package app.chrona.oss.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WorkHistory
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.chrona.oss.ui.components.ChronaTab
import app.chrona.oss.ui.components.GlassNavBar
import app.chrona.oss.ui.screens.age.AgeCalculatorScreen
import app.chrona.oss.ui.screens.between.TimeBetweenScreen
import app.chrona.oss.ui.screens.calc.TimeCalculatorScreen
import app.chrona.oss.ui.screens.date.DateCalculatorScreen
import app.chrona.oss.ui.screens.history.HistorySheet
import app.chrona.oss.ui.screens.settings.SettingsSheet
import app.chrona.oss.ui.screens.shift.ShiftPayScreen
import app.chrona.oss.ui.state.ChronaViewModel
import app.chrona.oss.ui.theme.ChronaTheme

@Composable
fun ChronaApp(viewModel: ChronaViewModel = viewModel()) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val expression by viewModel.expression.collectAsStateWithLifecycle()
    val calcResult by viewModel.calcResult.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val durationEntries by viewModel.durationEntries.collectAsStateWithLifecycle()
    val between by viewModel.between.collectAsStateWithLifecycle()
    val dateCalc by viewModel.dateCalc.collectAsStateWithLifecycle()
    val age by viewModel.age.collectAsStateWithLifecycle()
    val birthdays by viewModel.birthdays.collectAsStateWithLifecycle()
    val shift by viewModel.shift.collectAsStateWithLifecycle()
    val shifts by viewModel.shifts.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showHistory by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    val tabs = remember {
        listOf(
            ChronaTab("calc", "Calc", Icons.Rounded.Calculate),
            ChronaTab("between", "Between", Icons.Rounded.Schedule),
            ChronaTab("date", "Date", Icons.Rounded.DateRange),
            ChronaTab("age", "Age", Icons.Rounded.Cake),
            ChronaTab("shift", "Shift", Icons.Rounded.WorkHistory)
        )
    }

    ChronaTheme(
        themeMode = prefs.themeMode,
        useDynamicColor = prefs.useDynamicColor
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
        ) {
            Crossfade(targetState = selectedTab, label = "tabCrossfade") { tab ->
                when (tab) {
                    0 -> TimeCalculatorScreen(
                        expression = expression,
                        result = calcResult,
                        precision = prefs.decimalPrecision,
                        hapticsEnabled = prefs.hapticsEnabled,
                        onToken = viewModel::appendToken,
                        onBackspace = viewModel::backspace,
                        onClear = viewModel::clearExpression,
                        onEquals = viewModel::commitCalculation,
                        onOpenHistory = { showHistory = true },
                        onOpenSettings = { showSettings = true }
                    )
                    1 -> TimeBetweenScreen(
                        state = between,
                        categories = categories,
                        entries = durationEntries,
                        use24Hour = prefs.use24Hour,
                        precision = prefs.decimalPrecision,
                        onUpdate = viewModel::updateBetween,
                        onSave = viewModel::saveDurationEntry,
                        onDeleteEntry = viewModel::deleteDurationEntry,
                        onAddCategory = viewModel::addCategory,
                        onOpenSettings = { showSettings = true }
                    )
                    2 -> DateCalculatorScreen(
                        state = dateCalc,
                        use24Hour = prefs.use24Hour,
                        onUpdate = viewModel::updateDateCalc,
                        onOpenSettings = { showSettings = true }
                    )
                    3 -> AgeCalculatorScreen(
                        state = age,
                        birthdays = birthdays,
                        onUpdate = viewModel::updateAge,
                        onSaveBirthday = viewModel::saveBirthday,
                        onDeleteBirthday = viewModel::deleteBirthday,
                        onOpenSettings = { showSettings = true }
                    )
                    4 -> ShiftPayScreen(
                        state = shift,
                        shifts = shifts,
                        currency = prefs.currencySymbol,
                        use24Hour = prefs.use24Hour,
                        onUpdate = viewModel::updateShift,
                        onSaveShift = viewModel::saveShift,
                        onDeleteShift = viewModel::deleteShift,
                        onOpenSettings = { showSettings = true }
                    )
                }
            }

            GlassNavBar(
                tabs = tabs,
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        if (showHistory) {
            HistorySheet(
                items = history,
                onReuse = { viewModel.loadExpression(it.expression) },
                onTogglePin = viewModel::toggleHistoryPin,
                onDelete = viewModel::deleteHistoryItem,
                onClearUnpinned = viewModel::clearUnpinnedHistory,
                onDismiss = { showHistory = false }
            )
        }

        if (showSettings) {
            SettingsSheet(
                prefs = prefs,
                onThemeMode = viewModel::setThemeMode,
                onDynamicColor = viewModel::setDynamicColor,
                onUse24Hour = viewModel::setUse24Hour,
                onHaptics = viewModel::setHaptics,
                onPrecision = viewModel::setPrecision,
                onCurrency = viewModel::setCurrency,
                onClearAllData = viewModel::clearAllData,
                onDismiss = { showSettings = false }
            )
        }
    }
}
