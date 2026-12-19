package app.chrona.oss.core.calc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimeExpressionEngineTest {

    @Test
    fun addsCompoundHoursAndMinutes() {
        val result = TimeExpressionEngine.evaluate("2h 35m + 3h 45m") as CalcResult.Success
        assertEquals("6h 20m", result.duration.formatCompact())
        assertEquals("06:20:00", result.duration.formatClock())
    }

    @Test
    fun multipliesDurationByScalar() {
        val result = TimeExpressionEngine.evaluate("4h 52m × 3") as CalcResult.Success
        assertEquals("14h 36m", result.duration.formatCompact())
    }

    @Test
    fun handlesParenthesesAndDivision() {
        val result = TimeExpressionEngine.evaluate("(1h 30m + 45m) ÷ 3") as CalcResult.Success
        assertEquals("45m", result.duration.formatCompact())
    }

    @Test
    fun convertsMinutesToDecimalHours() {
        val result = TimeExpressionEngine.evaluate("456m") as CalcResult.Success
        assertEquals("7h 36m", result.duration.formatCompact())
        assertEquals("7.6h", result.duration.formatDecimal(TimeUnitKind.HOURS, 2))
    }

    @Test
    fun handlesColonTimeNotation() {
        val result = TimeExpressionEngine.evaluate("02:30 + 01:45") as CalcResult.Success
        assertEquals("4h 15m", result.duration.formatCompact())
    }

    @Test
    fun subtractsToNegativeDuration() {
        val result = TimeExpressionEngine.evaluate("1h 15m − 2h 30m") as CalcResult.Success
        assertTrue(result.duration.isNegative)
        assertEquals("−1h 15m", result.duration.formatCompact())
    }

    @Test
    fun dividesTwoDurationsToScalarRatio() {
        val result = TimeExpressionEngine.evaluate("90m ÷ 15m") as CalcResult.Success
        assertTrue(result.isScalar)
        assertEquals(6.0, result.scalarValue, 0.0001)
    }

    @Test
    fun rejectsDivideByZero() {
        val result = TimeExpressionEngine.evaluate("2h ÷ 0")
        assertTrue(result is CalcResult.Error)
    }

    @Test
    fun subtractsDaysAndHours() {
        val result = TimeExpressionEngine.evaluate("1d 4h - 5h 30m") as CalcResult.Success
        assertFalse(result.duration.isNegative)
        assertEquals("22h 30m", result.duration.formatCompact())
    }
}
