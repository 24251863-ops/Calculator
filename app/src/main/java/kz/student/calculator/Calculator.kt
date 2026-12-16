package kz.student.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * Вычисление выражения вида "12+3×4−5÷2" с учётом приоритета:
 * сначала × и ÷, потом + и −. Поддерживается процент: "50%" = 0,5.
 *
 * Используется BigDecimal, а не Double: 0.1 + 0.2 даёт ровно 0.3, а не 0.30000000000000004.
 *
 * Разбор сделан «рекурсивным спуском» — три функции, по одной на каждый уровень приоритета:
 *   expression = term   { (+ | −) term }
 *   term       = factor { (× | ÷) factor }
 *   factor     = [−] число [%]
 */
object Calculator {

    private val MC = MathContext(16, RoundingMode.HALF_UP)

    /** Возвращает результат или бросает ArithmeticException (деление на ноль, ошибка в выражении). */
    fun evaluate(expression: String): BigDecimal {
        val parser = Parser(expression)
        val result = parser.parseExpression()
        if (!parser.isAtEnd()) throw ArithmeticException("Лишние символы")
        return result
    }

    /** Красивый вывод: без лишних нулей, без экспоненты, без «-0». */
    fun format(value: BigDecimal): String {
        if (value.signum() == 0) return "0"
        // минус заменяем на «−», чтобы результат можно было продолжить считать
        return value.round(MC).stripTrailingZeros().toPlainString().replace("-", "−")
    }

    private class Parser(private val s: String) {
        private var pos = 0

        fun isAtEnd() = pos >= s.length

        private fun peek(): Char? = s.getOrNull(pos)

        // + и − : низший приоритет
        fun parseExpression(): BigDecimal {
            var result = parseTerm()
            while (true) {
                when (peek()) {
                    '+' -> { pos++; result = result.add(parseTerm()) }
                    '−' -> { pos++; result = result.subtract(parseTerm()) }
                    else -> return result
                }
            }
        }

        // × и ÷ : высший приоритет
        private fun parseTerm(): BigDecimal {
            var result = parseFactor()
            while (true) {
                when (peek()) {
                    '×' -> { pos++; result = result.multiply(parseFactor()) }
                    '÷' -> {
                        pos++
                        val divisor = parseFactor()
                        if (divisor.signum() == 0) throw ArithmeticException("Деление на ноль")
                        result = result.divide(divisor, MC)
                    }
                    else -> return result
                }
            }
        }

        // Число, возможно с минусом впереди и процентом в конце
        private fun parseFactor(): BigDecimal {
            if (peek() == '−') {
                pos++
                return parseFactor().negate()
            }
            val start = pos
            while (peek()?.let { it.isDigit() || it == '.' } == true) pos++
            if (start == pos) throw ArithmeticException("Ожидалось число")
            var number = BigDecimal(s.substring(start, pos))
            if (peek() == '%') {
                pos++
                number = number.divide(BigDecimal(100), MC)
            }
            return number
        }
    }
}
