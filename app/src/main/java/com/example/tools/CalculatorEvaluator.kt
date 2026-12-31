package com.example.tools

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

/**
 * Pure, safe recursive-descent arithmetic expression evaluator for Yawmi's built-in calculator.
 * Supports +, -, *, /, ×, ÷, %, parentheses, decimals, and unary plus/minus.
 */
object CalculatorEvaluator {

    sealed interface EvalResult {
        data class Success(val value: Double, val formatted: String) : EvalResult
        data object Error : EvalResult
    }

    fun evaluate(rawExpression: String): EvalResult {
        val cleaned = rawExpression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(",", ".")
            .replace(" ", "")
        if (cleaned.isEmpty()) return EvalResult.Error

        return try {
            val parser = Parser(cleaned)
            val result = parser.parseExpression()
            if (!parser.isAtEnd() || result.isNaN() || result.isInfinite()) {
                EvalResult.Error
            } else {
                val normalized = if (abs(result) < 1e-12) 0.0 else result
                EvalResult.Success(normalized, formatNumber(normalized))
            }
        } catch (_: Exception) {
            EvalResult.Error
        }
    }

    fun formatNumber(value: Double): String {
        val symbols = DecimalFormatSymbols(Locale.US)
        val df = DecimalFormat("0.##########", symbols)
        return df.format(value)
    }

    private class Parser(private val input: String) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= input.length

        private fun peek(): Char = input[pos]

        private fun consume(): Char = input[pos++]

        fun parseExpression(): Double {
            var value = parseTerm()
            while (!isAtEnd()) {
                when (peek()) {
                    '+' -> {
                        consume()
                        value += parseTerm()
                    }
                    '-' -> {
                        consume()
                        value -= parseTerm()
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parseTerm(): Double {
            var value = parseFactor()
            while (!isAtEnd()) {
                when (peek()) {
                    '*' -> {
                        consume()
                        value *= parseFactor()
                    }
                    '/' -> {
                        consume()
                        val divisor = parseFactor()
                        if (abs(divisor) < 1e-15) throw ArithmeticException("Division by zero")
                        value /= divisor
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parseFactor(): Double {
            if (isAtEnd()) throw IllegalArgumentException("Unexpected end")
            val ch = peek()
            var value = when {
                ch == '+' -> {
                    consume()
                    parseFactor()
                }
                ch == '-' -> {
                    consume()
                    -parseFactor()
                }
                ch == '(' -> {
                    consume()
                    val inner = parseExpression()
                    if (isAtEnd() || consume() != ')') throw IllegalArgumentException("Missing ')'")
                    inner
                }
                ch.isDigit() || ch == '.' -> parseNumber()
                else -> throw IllegalArgumentException("Unexpected char: $ch")
            }

            while (!isAtEnd() && peek() == '%') {
                consume()
                value /= 100.0
            }
            return value
        }

        private fun parseNumber(): Double {
            val start = pos
            var seenDot = false
            while (!isAtEnd()) {
                val c = peek()
                if (c.isDigit()) {
                    consume()
                } else if (c == '.' && !seenDot) {
                    seenDot = true
                    consume()
                } else {
                    break
                }
            }
            val token = input.substring(start, pos)
            return token.toDouble()
        }
    }
}
