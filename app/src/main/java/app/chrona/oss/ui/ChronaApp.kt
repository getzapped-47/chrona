package app.chrona.oss.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WorkHistory
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.chrona.oss.BuildConfig
import app.chrona.oss.ui.components.ChronaDrawerContent
import app.chrona.oss.ui.components.ChronaNavItem
import app.chrona.oss.ui.components.LiquidGlassBackdrop
import app.chrona.oss.ui.screens.age.AgeCalculatorScreen
import app.chrona.oss.ui.screens.between.AddDurationScreen
import app.chrona.oss.ui.screens.between.TimeBetweenScreen
import app.chrona.oss.ui.screens.calc.TimeCalculatorScreen
import app.chrona.oss.ui.screens.date.DateCalculatorScreen
import app.chrona.oss.ui.screens.history.HistorySheet
import app.chrona.oss.ui.screens.settings.SettingsSheet
import app.chrona.oss.ui.screens.shift.ShiftPayScreen
import app.chrona.oss.ui.state.ChronaViewModel
import app.chrona.oss.ui.theme.ChronaTheme
import kotlinx.coroutines.launch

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
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(1) }
    var showAddDuration by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val openDrawer: () -> Unit = { scope.launch { drawerState.open() } }
    val closeDrawer: () -> Unit = { scope.launch { drawerState.close() } }

    // Calm Samsung One UI 9 squircle icon colors
    val navItems = remember {
        listOf(
            ChronaNavItem("calc", "Calculator", "Time math & conversions", Icons.Rounded.Calculate, Color(0xFF3E8BFF)),
            ChronaNavItem("between", "Time Between", "Track periods & totals", Icons.Rounded.Schedule, Color(0xFF2B7FFF)),
            ChronaNavItem("date", "Add or Subtract", "Dates & business days", Icons.Rounded.DateRange, Color(0xFF818CF8)),
            ChronaNavItem("age", "Age", "Exact age & birthdays", Icons.Rounded.Cake, Color(0xFFF87171)),
            ChronaNavItem("shift", "Work Shift", "Pay rate & overtime", Icons.Rounded.WorkHistory, Color(0xFF34D399))
        )
    }

    BackHandler(enabled = showAddDuration || drawerState.isOpen) {
        when {
            showAddDuration -> showAddDuration = false
            drawerState.isOpen -> closeDrawer()
        }
    }

    ChronaTheme(
        themeMode = prefs.themeMode,
        useDynamicColor = prefs.useDynamicColor
    ) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            scrimColor = Color.Black.copy(alpha = 0.45f),
            gesturesEnabled = !showAddDuration,
            drawerContent = {
                ChronaDrawerContent(
                    items = navItems,
                    selectedIndex = selectedTab,
                    versionName = BuildConfig.VERSION_NAME.removeSuffix("-dev"),
                    onSelect = { idx ->
                        selectedTab = idx
                        closeDrawer()
                    },
                    onOpenSettings = {
                        closeDrawer()
                        showSettings = true
                    }
                )
            }
        ) {
            LiquidGlassBackdrop {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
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
                                onMenuClick = openDrawer,
                                onOpenHistory = { showHistory = true }
                            )
                            1 -> TimeBetweenScreen(
                                categories = categories,
                                entries = durationEntries,
                                use24Hour = prefs.use24Hour,
                                precision = prefs.decimalPrecision,
                                onMenuClick = openDrawer,
                                onAddClick = {
                                    viewModel.startNewDuration()
                                    showAddDuration = true
                                },
                                onEditEntry = { entry ->
                                    viewModel.startEditDuration(entry)
                                    showAddDuration = true
                                },
                                onDeleteEntry = viewModel::deleteDurationEntry,
                                onClearAll = viewModel::clearAllDurations
                            )
                            2 -> DateCalculatorScreen(
                                state = dateCalc,
                                use24Hour = prefs.use24Hour,
                                hapticsEnabled = prefs.hapticsEnabled,
                                holidayRegionCode = prefs.holidayRegion,
                                onHolidayRegionChange = viewModel::setHolidayRegion,
                                onUpdate = viewModel::updateDateCalc,
                                onClear = viewModel::clearDateDelta,
                                onReset = viewModel::resetDateCalc,
                                onMenuClick = openDrawer
                            )
                            3 -> AgeCalculatorScreen(
                                state = age,
                                birthdays = birthdays,
                                onUpdate = viewModel::updateAge,
                                onSaveBirthday = viewModel::saveBirthday,
                                onDeleteBirthday = viewModel::deleteBirthday,
                                onMenuClick = openDrawer
                            )
                            4 -> ShiftPayScreen(
                                state = shift,
                                shifts = shifts,
                                currency = prefs.currencySymbol,
                                use24Hour = prefs.use24Hour,
                                onUpdate = viewModel::updateShift,
                                onSaveShift = viewModel::saveShift,
                                onDeleteShift = viewModel::deleteShift,
                                onMenuClick = openDrawer
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = showAddDuration,
                        enter = slideInHorizontally(initialOffsetX = { it / 3 }) + fadeIn(),
                        exit = slideOutHorizontally(targetOffsetX = { it / 3 }) + fadeOut()
                    ) {
                        val editingEntity = between.editingId?.let { id ->
                            durationEntries.find { it.id == id }
                        }
                        AddDurationScreen(
                            state = between,
                            categories = categories,
                            use24Hour = prefs.use24Hour,
                            precision = prefs.decimalPrecision,
                            onUpdate = viewModel::updateBetween,
                            onSave = {
                                viewModel.saveDurationEntry()
                                showAddDuration = false
                            },
                            onDelete = editingEntity?.let { entry ->
                                {
                                    viewModel.deleteDurationEntry(entry)
                                    showAddDuration = false
                                }
                            },
                            onAddCategory = viewModel::addCategory,
                            onBack = { showAddDuration = false },
                            modifier = Modifier.navigationBarsPadding()
                        )
                    }
                }
            }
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
                syncStatus = syncStatus,
                onThemeMode = viewModel::setThemeMode,
                onDynamicColor = viewModel::setDynamicColor,
                onUse24Hour = viewModel::setUse24Hour,
                onHaptics = viewModel::setHaptics,
                onPrecision = viewModel::setPrecision,
                onCurrency = viewModel::setCurrency,
                onPickStorageFolder = viewModel::setCustomStorageFolder,
                onSyncNow = viewModel::syncFolderNow,
                onReloadFromFolder = viewModel::reloadFromFolder,
                onClearAllData = viewModel::clearAllData,
                onDismiss = { showSettings = false }
            )
        }
    }
}
