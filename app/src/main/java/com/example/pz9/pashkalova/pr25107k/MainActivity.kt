package com.example.pz9.pashkalova.pr25107k

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CalculatorScreen()
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    var display by remember { mutableStateOf("0") }
    var firstNumber by remember { mutableStateOf(0.0) }
    var operation by remember { mutableStateOf("") }
    var isNewNumber by remember { mutableStateOf(true) }

    fun inputNumber(number: String) {
        if (isNewNumber) {
            display = if (number == ".") "0." else number
            isNewNumber = false
        } else {
            if (number == "." && display.contains(".")) return
            if (display == "Ошибка") {
                display = number
                isNewNumber = false
                return
            }
            if (display.length < 12) { // Ограничение длины
                display += number
            }
        }
    }

    fun selectOperation(op: String) {
        firstNumber = display.toDoubleOrNull() ?: 0.0
        operation = op
        isNewNumber = true
    }

    fun calculate() {
        val secondNumber = display.toDoubleOrNull() ?: 0.0
        val result = when (operation) {
            "+" -> firstNumber + secondNumber
            "-" -> firstNumber - secondNumber
            "*" -> firstNumber * secondNumber
            "/" -> {
                if (secondNumber == 0.0) {
                    display = "Ошибка"
                    operation = ""
                    isNewNumber = true
                    return
                }
                firstNumber / secondNumber
            }
            else -> secondNumber
        }

        display = if (result % 1.0 == 0.0) {
            result.toLong().toString()
        } else {
            result.toString()
        }
        operation = ""
        isNewNumber = true
    }

    fun clear() {
        display = "0"
        firstNumber = 0.0
        operation = ""
        isNewNumber = true
    }

    // Обработка процентов (как в телефоне)
    fun handlePercent() {
        val currentNumber = display.toDoubleOrNull() ?: 0.0
        if (operation.isNotEmpty() && operation != "=") {
            // Если выбрана операция, считаем процент от первого числа
            val percentResult = firstNumber * (currentNumber / 100.0)
            display = if (percentResult % 1.0 == 0.0) {
                percentResult.toLong().toString()
            } else {
                percentResult.toString()
            }
        } else {
            // Если операции нет, просто делим на 100
            val result = currentNumber / 100.0
            display = if (result % 1.0 == 0.0) {
                result.toLong().toString()
            } else {
                result.toString()
            }
        }
        isNewNumber = true
    }

    // Смена знака (+/-)
    fun toggleSign() {
        if (display != "0" && display != "Ошибка") {
            display = if (display.startsWith("-")) {
                display.substring(1)
            } else {
                "-$display"
            }
        }
    }

    val rows = listOf(
        listOf("AC", "+/-", "%", "/"),
        listOf("7", "8", "9", "*"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "=")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Калькулятор",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 16.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = display,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            fontSize = 56.sp,
            textAlign = TextAlign.End,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            color = MaterialTheme.colorScheme.onBackground
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { symbol ->
                    CalculatorButton(
                        text = symbol,
                        modifier = if (symbol == "0") Modifier.weight(2f) else Modifier.weight(1f),
                        onClick = {
                            when (symbol) {
                                "+", "-", "*", "/" -> selectOperation(symbol)
                                "=" -> calculate()
                                "." -> inputNumber(".")
                                "%" -> handlePercent()
                                "AC" -> clear()
                                "+/-" -> toggleSign()
                                else -> inputNumber(symbol)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isOperation = text in listOf("+", "-", "*", "/", "%", "=", "AC", "+/-")
    val buttonColor = if (isOperation) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (isOperation) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Button(
        onClick = onClick,
        modifier = modifier.height(70.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = buttonColor, contentColor = textColor),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = text,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
    }
}