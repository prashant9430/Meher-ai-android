package com.meherai.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.math.RoundingMode

private val CalcInk = Color(0xFF140812)
private val CalcPanel = Color(0xFF2A1220)
private val CalcGold = Color(0xFFE9C77E)
private val CalcMuted = Color(0xFFC9A9B8)

/**
 * A real calculator: it parses the expression properly (precedence, brackets,
 * powers, unary minus, decimals) instead of evaluating left to right.
 * Everything runs on the phone, no network.
 */
private class ExprParser(private val src: String) {
    private var pos = 0

    fun evaluate(): Double {
        val value = expr()
        skipSpaces()
        if (pos < src.length) throw IllegalArgumentException("Anjaan character")
        if (value.isNaN() || value.isInfinite()) throw IllegalArgumentException("Result nahi bana")
        return value
    }

    private fun skipSpaces() {
        while (pos < src.length && src[pos] == ' ') pos++
    }

    private fun peek(): Char? {
        skipSpaces()
        return if (pos < src.length) src[pos] else null
    }

    private fun expr(): Double {
        var value = term()
        while (true) {
            when (peek()) {
                '+' -> { pos++; value += term() }
                '-' -> { pos++; value -= term() }
                else -> return value
            }
        }
    }

    private fun term(): Double {
        var value = power()
        while (true) {
            when (peek()) {
                '*' -> { pos++; value *= power() }
                '/' -> {
                    pos++
                    val divisor = power()
                    if (divisor == 0.0) throw IllegalArgumentException("Zero se divide nahi")
                    value /= divisor
                }
                '%' -> {
                    pos++
                    val divisor = power()
                    if (divisor == 0.0) throw IllegalArgumentException("Zero se divide nahi")
                    value %= divisor
                }
                else -> return value
            }
        }
    }

    private fun power(): Double {
        val base = unary()
        if (peek() == '^') {
            pos++
            return Math.pow(base, power())
        }
        return base
    }

    private fun unary(): Double {
        return when (peek()) {
            '-' -> { pos++; -unary() }
            '+' -> { pos++; unary() }
            else -> primary()
        }
    }

    private fun primary(): Double {
        skipSpaces()
        if (pos >= src.length) throw IllegalArgumentException("Adhura expression")
        val c = src[pos]
        if (c == '(') {
            pos++
            val value = expr()
            skipSpaces()
            if (pos >= src.length || src[pos] != ')') throw IllegalArgumentException("Bracket band nahi hua")
            pos++
            return value
        }
        if (c.isDigit() || c == '.') {
            val start = pos
            while (pos < src.length && (src[pos].isDigit() || src[pos] == '.')) pos++
            val number = src.substring(start, pos)
            if (number.count { it == '.' } > 1) throw IllegalArgumentException("Number galat hai")
            return number.toDoubleOrNull() ?: throw IllegalArgumentException("Number galat hai")
        }
        throw IllegalArgumentException("Expression galat hai")
    }
}

internal fun calcFormat(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "Error"
    val rounded = BigDecimal(value).setScale(8, RoundingMode.HALF_UP).stripTrailingZeros()
    return rounded.toPlainString()
}

internal fun calcEvaluate(expression: String): String {
    val clean = expression
        .replace("×", "*")
        .replace("÷", "/")
        .replace("−", "-")
        .replace(",", "")
        .trim()
    if (clean.isEmpty()) return ""
    return try {
        calcFormat(ExprParser(clean).evaluate())
    } catch (e: Exception) {
        "Error"
    }
}

@Composable
fun CalculatorTool(modifier: Modifier = Modifier, onBack: () -> Unit) {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    val history = remember { mutableStateListOf<String>() }

    fun press(token: String) {
        expression += token
        result = ""
    }

    Column(Modifier.fillMaxSize().background(CalcInk).padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = CalcGold) }
            Text("Calculator", color = CalcGold, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = CalcPanel),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.End) {
                Text(
                    expression.ifEmpty { "0" },
                    color = CalcMuted,
                    fontSize = 18.sp,
                    maxLines = 2,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    result.ifEmpty { " " },
                    color = CalcGold,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        val rows = listOf(
            listOf("C", "(", ")", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "⌫", "=")
        )
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { key ->
                    val isAction = key == "=" || key == "C" || key == "⌫"
                    Button(
                        onClick = {
                            when (key) {
                                "C" -> { expression = ""; result = "" }
                                "⌫" -> {
                                    if (expression.isNotEmpty()) expression = expression.dropLast(1)
                                    result = ""
                                }
                                "=" -> {
                                    val value = calcEvaluate(expression)
                                    result = value
                                    if (value.isNotEmpty() && value != "Error") {
                                        history.add(0, "${expression} = $value")
                                        if (history.size > 12) history.removeAt(history.size - 1)
                                    }
                                }
                                else -> press(key)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAction) CalcGold else CalcPanel,
                            contentColor = if (isAction) CalcInk else Color.White
                        ),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.weight(1f).height(58.dp)
                    ) {
                        if (key == "⌫") Icon(Icons.Default.Backspace, "Backspace", tint = CalcInk)
                        else Text(key, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        if (history.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Hisab phone me hi hota hai, koi internet nahi.", color = CalcMuted, fontSize = 12.sp)
            }
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Pichhla hisab", color = CalcGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f))
                        TextButton(onClick = { history.clear() }) { Text("Saaf karein", color = CalcMuted, fontSize = 11.sp) }
                    }
                }
                items(history) { line ->
                    Card(colors = CardDefaults.cardColors(containerColor = CalcPanel), shape = RoundedCornerShape(12.dp)) {
                        Text(line, color = Color.White, fontSize = 14.sp, modifier = Modifier.padding(12.dp))
                    }
                }
            }
        }
    }
}
