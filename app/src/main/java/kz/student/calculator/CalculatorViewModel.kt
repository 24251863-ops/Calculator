package kz.student.calculator

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Что показывает экран: набранное выражение и результат под ним. */
data class CalcState(
    val expression: String = "",
    val result: String = ""
)

/**
 * Вся логика нажатий. Экран только показывает state и сообщает, какая кнопка нажата.
 * ViewModel переживает поворот экрана — набранное выражение не пропадает.
 */
class CalculatorViewModel : ViewModel() {

    private val _state = MutableStateFlow(CalcState())
    val state: StateFlow<CalcState> = _state.asStateFlow()

    /** true сразу после «=»: следующая цифра начинает новое выражение. */
    private var justEvaluated = false

    private val operators = setOf('+', '−', '×', '÷')

    fun onButton(key: String) {
        when (key) {
            "C" -> clear()
            "⌫" -> backspace()
            "=" -> equals()
            "." -> addDot()
            "%" -> addPercent()
            "+", "−", "×", "÷" -> addOperator(key[0])
            else -> addDigit(key) // 0–9
        }
    }

    private fun addDigit(d: String) {
        if (justEvaluated) { setExpression(""); justEvaluated = false }
        val expr = _state.value.expression
        if (expr.lastOrNull() == '%') return            // после процента цифру не ставим
        if (currentNumber(expr) == "0") {               // «0» → «7», а не «07»
            setExpression(expr.dropLast(1) + d)
        } else {
            setExpression(expr + d)
        }
    }

    private fun addDot() {
        if (justEvaluated) { setExpression(""); justEvaluated = false }
        val expr = _state.value.expression
        val number = currentNumber(expr)
        when {
            expr.lastOrNull() == '%' -> return
            number.contains('.') -> return               // вторая точка в числе запрещена
            number.isEmpty() -> setExpression(expr + "0.")
            else -> setExpression(expr + ".")
        }
    }

    private fun addOperator(op: Char) {
        justEvaluated = false
        val expr = _state.value.expression
        val last = expr.lastOrNull()
        when {
            expr.isEmpty() -> if (op == '−') setExpression("−")          // отрицательное число в начале
            expr == "−" -> return
            last in operators -> setExpression(expr.dropLast(1) + op)  // замена знака: 5+ → 5×
            last == '.' -> setExpression(expr + "0" + op)
            else -> setExpression(expr + op)
        }
    }

    private fun addPercent() {
        justEvaluated = false
        val expr = _state.value.expression
        val last = expr.lastOrNull()
        if (last != null && last.isDigit()) setExpression(expr + "%")
    }

    private fun backspace() {
        justEvaluated = false
        setExpression(_state.value.expression.dropLast(1))
    }

    private fun clear() {
        justEvaluated = false
        _state.value = CalcState()
    }

    private fun equals() {
        val expr = _state.value.expression
        if (expr.isEmpty()) return
        try {
            val result = Calculator.format(Calculator.evaluate(trimTail(expr)))
            _state.value = CalcState(expression = result, result = "")
            justEvaluated = true
        } catch (e: ArithmeticException) {
            _state.value = _state.value.copy(result = "Ошибка")
        } catch (e: NumberFormatException) {
            _state.value = _state.value.copy(result = "Ошибка")
        }
    }

    /** Меняем выражение и сразу считаем предварительный результат (серым под строкой). */
    private fun setExpression(expr: String) {
        _state.value = CalcState(expression = expr, result = preview(expr))
    }

    private fun preview(expr: String): String {
        if (expr.none { it in operators || it == '%' }) return ""   // одно число — показывать нечего
        return try {
            "= " + Calculator.format(Calculator.evaluate(trimTail(expr)))
        } catch (e: Exception) {
            ""
        }
    }

    /** «12+» → «12»: незаконченный знак в конце не мешает предварительному расчёту. */
    private fun trimTail(expr: String): String =
        expr.trimEnd { it in operators || it == '.' }

    /** Последнее число в выражении: «12+3.5» → «3.5». */
    private fun currentNumber(expr: String): String =
        expr.takeLastWhile { it.isDigit() || it == '.' }
}
