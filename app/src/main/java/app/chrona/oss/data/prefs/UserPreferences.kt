package app.chrona.oss.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "chrona_prefs")

enum class ThemeMode { SYSTEM, LIGHT, DARK, AMOLED }

data class UserPrefs(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = false,
    val use24Hour: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val decimalPrecision: Int = 2,
    val currencySymbol: String = "$",
    val defaultHourlyRate: Double = 25.0,
    val defaultRegularHours: Double = 8.0,
    val defaultOvertimeMultiplier: Double = 1.5,
    val holidayRegion: String = "INDIA",
    val customStorageUri: String = ""
)

class UserPreferences(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val PRECISION = intPreferencesKey("decimal_precision")
        val CURRENCY = stringPreferencesKey("currency_symbol")
        val HOURLY_RATE = doublePreferencesKey("default_hourly_rate")
        val REGULAR_HOURS = doublePreferencesKey("default_regular_hours")
        val OT_MULTIPLIER = doublePreferencesKey("default_ot_multiplier")
        val HOLIDAY_REGION = stringPreferencesKey("holiday_region")
        val CUSTOM_STORAGE_URI = stringPreferencesKey("custom_storage_uri")
    }

    val prefsFlow: Flow<UserPrefs> = context.dataStore.data.map { prefs ->
        val mode = prefs[Keys.THEME_MODE]?.let {
            runCatching { ThemeMode.valueOf(it) }.getOrNull()
        } ?: ThemeMode.SYSTEM
        UserPrefs(
            themeMode = mode,
            useDynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
            use24Hour = prefs[Keys.USE_24_HOUR] ?: false,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            decimalPrecision = prefs[Keys.PRECISION] ?: 2,
            currencySymbol = prefs[Keys.CURRENCY] ?: "$",
            defaultHourlyRate = prefs[Keys.HOURLY_RATE] ?: 25.0,
            defaultRegularHours = prefs[Keys.REGULAR_HOURS] ?: 8.0,
            defaultOvertimeMultiplier = prefs[Keys.OT_MULTIPLIER] ?: 1.5,
            holidayRegion = prefs[Keys.HOLIDAY_REGION] ?: "INDIA",
            customStorageUri = prefs[Keys.CUSTOM_STORAGE_URI] ?: ""
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) = context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    suspend fun setDynamicColor(enabled: Boolean) = context.dataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    suspend fun setUse24Hour(use24: Boolean) = context.dataStore.edit { it[Keys.USE_24_HOUR] = use24 }
    suspend fun setHapticsEnabled(enabled: Boolean) = context.dataStore.edit { it[Keys.HAPTICS] = enabled }
    suspend fun setDecimalPrecision(precision: Int) = context.dataStore.edit { it[Keys.PRECISION] = precision.coerceIn(1, 4) }
    suspend fun setCurrencySymbol(symbol: String) = context.dataStore.edit { it[Keys.CURRENCY] = symbol }
    suspend fun setHolidayRegion(region: String) = context.dataStore.edit { it[Keys.HOLIDAY_REGION] = region }
    suspend fun setCustomStorageUri(uri: String) = context.dataStore.edit { it[Keys.CUSTOM_STORAGE_URI] = uri }
    suspend fun setPayDefaults(rate: Double, regularHours: Double, otMultiplier: Double) {
        context.dataStore.edit {
            it[Keys.HOURLY_RATE] = rate
            it[Keys.REGULAR_HOURS] = regularHours
            it[Keys.OT_MULTIPLIER] = otMultiplier
        }
    }
}
