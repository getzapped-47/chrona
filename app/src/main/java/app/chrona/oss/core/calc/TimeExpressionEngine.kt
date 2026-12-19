package app.chrona.oss.core.calc

import kotlin.math.roundToLong

sealed class CalcResult {
    data class Success(val duration: TimeDuration, val isScalar: Boolean = false, val scalarValue: Double = 0.0) : CalcResult()
    data class Error(val message: String) : CalcResult()
    data object Empty : CalcResult()
}

/**
 * Recursive-descent time expression parser.
 *
 * Examples:
 * - "2h 35m + 3h 45m"           -> 6h 20m
 * - "4h 52m × 3"                -> 14h 36m
 * - "1d 4h - 5h 30m"            -> 22h 30m
 * - "(1h 30m + 45m) ÷ 3"        -> 45m
 * - "456m"                      -> 7h 36m (7.6h)
 * - "02:30 + 01:45"             -> 4h 15m
 * - "90m ÷ 15m"                 -> 6 (scalar ratio)
 */
object TimeExpressionEngine {

    private enum class TokenType { QUANTITY, OP, LPAREN, RPAREN }

    private data class Token(
        val type: TokenType,
        val text: String,
        val value: Double = 0.0,
        val isTime: Boolean = false,
        val millis: Long = 0L
    )

    private data class Value(val millis: Double, val isTime: Boolean)

    fun evaluate(rawInput: String): CalcResult {
        val cleaned = rawInput
            .replace('×', '*')
            .replace('÷', '/')
            .replace('−', '-')
            .replace(',', '.')
            .trim()

        if (cleaned.isEmpty()) return CalcResult.Empty

        // Strip trailing operators so live preview keeps computing smoothly while typing
        val sanitized = cleaned.trimEnd('+', '-', '*', '/', ' ')
        if (sanitized.isEmpty()) return CalcResult.Empty

        return try {
            val tokens = tokenize(sanitized)
            if (tokens.isEmpty()) return CalcResult.Empty
            val parser = Parser(tokens)
            val result = parser.parseExpression()
            if (parser.hasRemaining()) {
                CalcResult.Error("Check expression syntax")
            } else if (result.isTime) {
                CalcResult.Success(TimeDuration(result.millis.roundToLong()))
            } else {
                // Bare single number defaults to minutes? No — show as minutes if alone, else scalar
                CalcResult.Success(
                    duration = TimeDuration((result.millis * 60_000.0).roundToLong()),
                    isScalar = true,
                    scalarValue = result.millis
                )
            }
        } catch (e: ArithmeticException) {
            CalcResult.Error("Cannot divide by zero")
        } catch (e: IllegalArgumentException) {
            CalcResult.Error(e.message ?: "Invalid expression")
        }
    }

    private fun tokenize(input: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            when {
                ch.isWhitespace() -> i++
                ch == '(' -> {
                    tokens += Token(TokenType.LPAREN, "(")
                    i++
                }
                ch == ')' -> {
                    tokens += Token(TokenType.RPAREN, ")")
                    i++
                }
                ch in listOf('+', '-', '*', '/') -> {
                    tokens += Token(TokenType.OP, ch.toString())
                    i++
                }
                ch.isDigit() || ch == '.' -> {
                    val parsed = readQuantity(input, i)
                    tokens += parsed.first
                    i = parsed.second
                }
                else -> throw IllegalArgumentException("Unexpected symbol '$ch'")
            }
        }
        return tokens
    }

    private fun readQuantity(input: String, startIndex: Int): Pair<Token, Int> {
        var i = startIndex

        // Check colon time notation like 02:30 or 01:15:30
        val colonMatch = Regex("^(\\d+):(\\d{1,2})(?::(\\d{1,2}))?").find(input.substring(startIndex))
        if (colonMatch != null) {
            val h = colonMatch.groupValues[1].toDouble()
            val m = colonMatch.groupValues[2].toDouble()
            val s = colonMatch.groupValues[3].takeIf { it.isNotEmpty() }?.toDouble() ?: 0.0
            val ms = ((h * 3_600.0) + (m * 60.0) + s) * 1_000.0
            return Token(TokenType.QUANTITY, colonMatch.value, isTime = true, millis = ms.roundToLong()) to
                (startIndex + colonMatch.value.length)
        }

        // Read contiguous compound time units like "2h35m10s" or "2h 35m"
        var totalMillis = 0.0
        var hasUnit = false
        var lastNumber = 0.0
        val start = i

        while (i < input.length) {
            val numStart = i
            var dotSeen = false
            while (i < input.length && (input[i].isDigit() || (input[i] == '.' && !dotSeen))) {
                if (input[i] == '.') dotSeen = true
                i++
            }
            if (i == numStart) break
            val number = input.substring(numStart, i).toDoubleOrNull()
                ?: throw IllegalArgumentException("Invalid number")

            // Skip optional spaces before unit letter
            var unitIdx = i
            while (unitIdx < input.length && input[unitIdx].isWhitespace()) unitIdx++

            val unitChar = input.getOrNull(unitIdx)?.lowercaseChar()
            if (unitChar != null && unitChar in listOf('d', 'h', 'm', 's')) {
                hasUnit = true
                totalMillis += when (unitChar) {
                    'd' -> number * 86_400_000.0
                    'h' -> number * 3_600_000.0
                    'm' -> number * 60_000.0
                    's' -> number * 1_000.0
                    else -> 0.0
                }
                i = unitIdx + 1

                // Look ahead to see if another compound unit chunk follows immediately (e.g. "2h 35m")
                var peek = i
                while (peek < input.length && input[peek].isWhitespace()) peek++
                val nextChunk = input.substring(peek)
                if (!Regex("^\\d+(?:\\.\\d+)?\\s*[dhmsDHMS]").containsMatchIn(nextChunk)) {
                    break
                }
                i = peek
            } else {
                lastNumber = number
                break
            }
        }

        val text = input.substring(start, i)
        return if (hasUnit) {
            Token(TokenType.QUANTITY, text, isTime = true, millis = totalMillis.roundToLong()) to i
        } else {
            Token(TokenType.QUANTITY, text, value = lastNumber, isTime = false) to i
        }
    }

    private class Parser(private val tokens: List<Token>) {
        private var pos = 0

        fun hasRemaining(): Boolean = pos < tokens.size

        fun parseExpression(): Value {
            var left = parseTerm()
            while (pos < tokens.size && tokens[pos].type == TokenType.OP && tokens[pos].text in listOf("+", "-")) {
                val op = tokens[pos++].text
                val right = parseTerm()
                // Smart unit promotion: if one side is time and other is bare number, treat bare number as minutes
                val lMs = if (left.isTime || !right.isTime) left.millis else left.millis * 60_000.0
                val rMs = if (right.isTime || !left.isTime) right.millis else right.millis * 60_000.0
                val isTime = left.isTime || right.isTime
                left = if (op == "+") Value(lMs + rMs, isTime) else Value(lMs - rMs, isTime)
            }
            return left
        }

        private fun parseTerm(): Value {
            var left = parseFactor()
            while (pos < tokens.size && tokens[pos].type == TokenType.OP && tokens[pos].text in listOf("*", "/")) {
                val op = tokens[pos++].text
                val right = parseFactor()
                left = if (op == "*") {
                    when {
                        left.isTime && !right.isTime -> Value(left.millis * right.millis, true)
                        !left.isTime && right.isTime -> Value(left.millis * right.millis, true)
                        !left.isTime && !right.isTime -> Value(left.millis * right.millis, false)
                        else -> throw IllegalArgumentException("Can't multiply two durations")
                    }
                } else {
                    if (right.millis == 0.0) throw ArithmeticException("Division by zero")
                    when {
                        left.isTime && !right.isTime -> Value(left.millis / right.millis, true)
                        left.isTime && right.isTime -> Value(left.millis / right.millis, false)
                        !left.isTime && !right.isTime -> Value(left.millis / right.millis, false)
                        else -> throw IllegalArgumentException("Can't divide number by duration")
                    }
                }
            }
            return left
        }

        private fun parseFactor(): Value {
            if (pos >= tokens.size) throw IllegalArgumentException("Incomplete expression")
            val token = tokens[pos]
            return when {
                token.type == TokenType.OP && token.text == "-" -> {
                    pos++
                    val v = parseFactor()
                    Value(-v.millis, v.isTime)
                }
                token.type == TokenType.OP && token.text == "+" -> {
                    pos++
                    parseFactor()
                }
                token.type == TokenType.LPAREN -> {
                    pos++
                    val v = parseExpression()
                    if (pos >= tokens.size || tokens[pos].type != TokenType.RPAREN) {
                        throw IllegalArgumentException("Missing closing parenthesis")
                    }
                    pos++
                    v
                }
                token.type == TokenType.QUANTITY -> {
                    pos++
                    if (token.isTime) Value(token.millis.toDouble(), true) else Value(token.value, false)
                }
                else -> throw IllegalArgumentException("Unexpected '${token.text}'")
            }
        }
    }
}
