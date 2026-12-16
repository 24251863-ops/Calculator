package kz.student.calculator

import org.junit.Assert.assertEquals
import org.junit.Test

/** Автоматические проверки логики: запускаются при каждой сборке на GitHub. */
class CalculatorTest {

    private fun calc(expr: String) = Calculator.format(Calculator.evaluate(expr))

    @Test fun addition() = assertEquals("5", calc("2+3"))
    @Test fun priority() = assertEquals("14", calc("2+3×4"))
    @Test fun division() = assertEquals("2.5", calc("5÷2"))
    @Test fun decimals() = assertEquals("0.3", calc("0.1+0.2"))
    @Test fun negativeStart() = assertEquals("−2", calc("−5+3"))
    @Test fun percent() = assertEquals("100", calc("200×50%"))
    @Test fun minusZero() = assertEquals("0", calc("−0"))

    @Test(expected = ArithmeticException::class)
    fun divisionByZero() {
        Calculator.evaluate("5÷0")
    }
}
