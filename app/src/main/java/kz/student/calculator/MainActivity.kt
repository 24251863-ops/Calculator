package kz.student.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                CalculatorScreen()
            }
        }
    }
}

// Цвета кнопок
private val DigitColor = Color(0xFF333333)
private val OperatorColor = Color(0xFFFF9F0A)
private val FunctionColor = Color(0xFFA5A5A5)

/** Раскладка кнопок: 5 рядов. */
private val rows = listOf(
    listOf("C", "⌫", "%", "÷"),
    listOf("7", "8", "9", "×"),
    listOf("4", "5", "6", "−"),
    listOf("1", "2", "3", "+"),
    listOf("0", ".", "=")
)

@Composable
fun CalculatorScreen(vm: CalculatorViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .safeDrawingPadding()
            .padding(12.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        // Табло: выражение и предварительный результат
        Text(
            text = state.expression.ifEmpty { "0" },
            color = Color.White,
            fontSize = if (state.expression.length > 10) 40.sp else 64.sp,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = state.result,
            color = if (state.result == "Ошибка") Color(0xFFFF6B6B) else Color.Gray,
            fontSize = 28.sp,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )

        // Кнопки
        rows.forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                row.forEach { key ->
                    CalcButton(key = key, wide = key == "0", onClick = { vm.onButton(key) })
                }
            }
        }
    }
}

@Composable
private fun RowScope.CalcButton(key: String, wide: Boolean, onClick: () -> Unit) {
    val background = when (key) {
        "÷", "×", "−", "+", "=" -> OperatorColor
        "C", "⌫", "%" -> FunctionColor
        else -> DigitColor
    }
    val textColor = if (background == FunctionColor) Color.Black else Color.White

    Button(
        onClick = onClick,
        shape = if (wide) RoundedCornerShape(50) else CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = background, contentColor = textColor),
        contentPadding = PaddingValues(0.dp),
        // «0» занимает две клетки, остальные — по одной
        modifier = Modifier
            .weight(if (wide) 2f else 1f)
            .aspectRatio(if (wide) 2.15f else 1f)
    ) {
        Text(key, fontSize = 30.sp, textAlign = TextAlign.Center, modifier = Modifier.align(Alignment.CenterVertically))
    }
}
