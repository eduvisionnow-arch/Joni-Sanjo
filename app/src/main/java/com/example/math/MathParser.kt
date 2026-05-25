package com.example.math

class MathParser private constructor(private val cleaned: String) {
    private var pos = -1
    private var ch = -1

    private fun nextChar() {
        ch = if (++pos < cleaned.length) cleaned[pos].code else -1
    }

    private fun eat(charToEat: Int): Boolean {
        while (ch == ' '.code) nextChar()
        if (ch == charToEat) {
            nextChar()
            return true
        }
        return false
    }

    private fun parse(): Double {
        nextChar()
        val result = parseExpression()
        if (pos < cleaned.length) {
            throw IllegalArgumentException("Incomplete or malformed expression near character: ${cleaned[pos]}")
        }
        return result
    }

    private fun parseExpression(): Double {
        var x = parseTerm()
        while (true) {
            if (eat('+'.code)) x += parseTerm()
            else if (eat('-'.code)) x -= parseTerm()
            else break
        }
        return x
    }

    private fun parseTerm(): Double {
        var x = parseFactor()
        while (true) {
            if (eat('*'.code)) x *= parseFactor()
            else if (eat('/'.code)) {
                val divisor = parseFactor()
                if (divisor == 0.0) {
                    throw ArithmeticException("Divide by zero")
                }
                x /= divisor
            } else break
        }
        return x
    }

    private fun parseFactor(): Double {
        if (eat('+'.code)) return parseFactor()
        if (eat('-'.code)) return -parseFactor()

        var x: Double
        val startPos = pos
        if (eat('('.code)) {
            x = parseExpression()
            eat(')'.code)
        } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) {
            while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) {
                nextChar()
            }
            val token = cleaned.substring(startPos, pos)
            x = if (token == ".") 0.0 else token.toDouble()
        } else {
            throw IllegalArgumentException("Unexpected character: ${ch.toChar()} at pos $startPos")
        }

        while (eat('%'.code)) {
            x *= 0.01
        }

        return x
    }

    companion object {
        fun evaluate(expression: String): Double {
            val cleaned = expression
                .replace("×", "*")
                .replace("÷", "/")
                .replace(" ", "")
                
            if (cleaned.isEmpty()) return 0.0
            return MathParser(cleaned).parse()
        }

        fun formatResult(value: Double): String {
            if (value.isInfinite() || value.isNaN()) return "Error"
            val s = value.toString()
            return if (s.endsWith(".0")) {
                s.substring(0, s.length - 2)
            } else {
                val df = java.text.DecimalFormat("#.##########")
                df.format(value)
            }
        }
    }
}
