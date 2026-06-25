package com.example.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CalculatorApp()
            }
        }
    }
}

@Composable
fun CalculatorApp() {
    var displayText by remember { mutableStateOf("0") }
    var expression by remember { mutableStateOf("") }
    var isShift by remember { mutableStateOf(false) }
    var isDeg by remember { mutableStateOf(true) }
    var memory by remember { mutableStateOf(0.0) }
    val history = remember { mutableStateListOf<String>() }
    var showHistory by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFE1F5FE), Color(0xFFB3E5FC))))
    ) {
        // Top Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { showHistory = !showHistory }) {
                Icon(Icons.Default.Menu, contentDescription = "History", tint = Color(0xFF0288D1))
            }
            Text(
                "ULTRA CALCULATOR PRO",
                color = Color(0xFF0288D1),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                letterSpacing = 3.sp
            )
            Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color(0xFF0288D1))
        }

        // Display Area (3D Glassmorphism)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.2f) // Increased weight by 20% (from 1f to 1.2f)
                .padding(16.dp)
                .shadow(15.dp, RoundedCornerShape(28.dp), ambientColor = Color.Blue, spotColor = Color.Blue),
            color = Color.White.copy(alpha = 0.85f),
            shape = RoundedCornerShape(28.dp)
        ) {
            if (showHistory) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("History", fontWeight = FontWeight.Bold, color = Color.Gray)
                    LazyColumn {
                        items(history.reversed()) { item ->
                            Text(item, fontSize = 14.sp, color = Color.DarkGray, modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        if (memory != 0.0) {
                            Surface(color = Color(0xFFFF5252), shape = RoundedCornerShape(4.dp)) {
                                    Text(" MEM: ${cleanFormat(memory)} ", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(if (isDeg) "DEG" else "RAD", color = Color.Gray, fontSize = 10.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = expression,
                        fontSize = 20.sp,
                        color = Color.Gray.copy(alpha = 0.6f),
                        textAlign = TextAlign.End,
                        maxLines = 1
                    )
                    Text(
                        text = displayText,
                        fontSize = if (displayText.length > 10) 42.sp else 60.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF01579B),
                        textAlign = TextAlign.End,
                        maxLines = 1
                    )
                }
            }
        }

        // 3D Keypad Surface - All Keys Combined
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(2f) // Give keypad a weight to prevent it from overlapping display
                .clip(RoundedCornerShape(topStart = 42.dp, topEnd = 42.dp)),
            color = Color(0xFFF1F3F4),
            tonalElevation = 10.dp
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Feature Select Bar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    FeatureToggle("DEG", active = isDeg) { isDeg = !isDeg }
                    FeatureToggle("SHIFT", active = isShift) { isShift = !isShift }
                }

                // Combined Key List
                val keys = listOf(
                    // Scientific Row 1
                    if (isShift) "asin" else "sin", if (isShift) "acos" else "cos", if (isShift) "atan" else "tan", if (isShift) "10ˣ" else "log",
                    // Scientific Row 2
                    "√", "x²", "xʸ", if (isShift) "eˣ" else "ln",
                    // Scientific Row 3
                    "π", "e", "n!", "EXP",
                    // Memory Row
                    "MC", "MR", "M+", "M-",
                    // Basic Rows
                    "AC", "C", "%", "/",
                    "7", "8", "9", "X",
                    "4", "5", "6", "-",
                    "1", "2", "3", "+",
                    "00", "0", ".", "="
                )

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    keys.chunked(4).forEach { rowKeys ->
                        Row(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowKeys.forEach { key ->
                                ThreeDButton(
                                    text = key,
                                    modifier = Modifier.weight(1f).fillMaxHeight()
                                ) {
                                    val result = handleKeyPress(key, displayText, expression, isDeg, isShift, memory)
                                    displayText = result.first
                                    expression = result.second
                                    memory = result.third
                                    
                                    if (key == "=") {
                                        history.add("${result.second} ${result.first}")
                                    }

                                    if (isShift && key in listOf("sin", "cos", "tan", "asin", "acos", "atan", "10ˣ", "eˣ")) {
                                        isShift = false
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeatureToggle(text: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .height(30.dp)
            .width(70.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(15.dp),
        color = if (active) Color(0xFF0288D1) else Color.White,
        shadowElevation = 4.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else Color(0xFF0288D1))
        }
    }
}

@Composable
fun ThreeDButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.90f else 1f)

    val isOperator = text in listOf("/", "X", "-", "+", "=", "M+", "M-", "MC", "MR")
    val isAction = text in listOf("AC", "C", "%")
    val isScientific = text.length > 1 && text !in listOf("00", "AC") || text in listOf("√", "π", "e")

    val bgColor = when {
        text == "=" -> Color(0xFF01579B)
        isOperator -> Color(0xFF0288D1)
        isAction -> Color(0xFF81D4FA)
        isScientific -> Color(0xFFE1F5FE)
        else -> Color.White
    }

    val textColor = when {
        text == "=" || isOperator -> Color.White
        isAction -> Color(0xFF01579B)
        isScientific -> Color(0xFF0277BD)
        else -> Color(0xFF37474F)
    }

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (isPressed) 1.dp else 6.dp,
                shape = RoundedCornerShape(20.dp),
                clip = false
            )
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .clickable(interactionSource = interactionSource, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = if (isScientific) 12.sp else 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private var operand1: Double? = null
private var lastOperator = ""
private var isWaitingForOperand2 = false

fun handleKeyPress(key: String, current: String, exp: String, isDeg: Boolean, isShift: Boolean, mem: Double): Triple<String, String, Double> {
    var memory = mem
    return when (key) {
        "AC" -> {
            operand1 = null
            lastOperator = ""
            Triple("0", "", memory)
        }
        "C" -> {
            val newDisplay = if (current.length <= 1) "0" else current.dropLast(1)
            Triple(newDisplay, exp, memory)
        }
        "." -> {
            if (!current.contains(".")) Triple(current + ".", exp, memory) else Triple(current, exp, memory)
        }
        "%" -> {
            val num = current.toDoubleOrNull() ?: 0.0
            Triple(cleanFormat(num / 100.0), exp, memory)
        }
        "π" -> Triple(cleanFormat(PI), exp, memory)
        "e" -> Triple(cleanFormat(E), exp, memory)
        "M+" -> {
            val num = current.toDoubleOrNull() ?: 0.0
            Triple(current, exp, memory + num)
        }
        "M-" -> {
            val num = current.toDoubleOrNull() ?: 0.0
            Triple(current, exp, memory - num)
        }
        "MC" -> Triple(current, exp, 0.0)
        "MR" -> Triple(cleanFormat(memory), exp, memory)
        "n!" -> {
            val num = current.toDoubleOrNull() ?: 0.0
            Triple(cleanFormat(factorial(num)), exp, memory)
        }
        "x²" -> {
            val num = current.toDoubleOrNull() ?: 0.0
            Triple(cleanFormat(num * num), "sqr($current)", memory)
        }
        "√" -> {
            val num = current.toDoubleOrNull() ?: 0.0
            Triple(cleanFormat(sqrt(num)), "√($current)", memory)
        }
        "EXP" -> Triple(current + "E", exp, memory)
        in listOf("/", "X", "-", "+", "xʸ") -> {
            operand1 = current.toDoubleOrNull()
            lastOperator = key
            isWaitingForOperand2 = true
            Triple("0", "$current ${if(key=="xʸ") "^" else key} ", memory)
        }
        "=" -> {
            val operand2 = current.toDoubleOrNull() ?: 0.0
            val res = if (operand1 != null && lastOperator.isNotEmpty()) {
                when (lastOperator) {
                    "+" -> operand1!! + operand2
                    "-" -> operand1!! - operand2
                    "X" -> operand1!! * operand2
                    "/" -> if (operand2 != 0.0) operand1!! / operand2 else Double.NaN
                    "xʸ" -> operand1!!.pow(operand2)
                    else -> operand2
                }
            } else operand2
            Triple(cleanFormat(res), "$exp$current =", memory)
        }
        "sin", "cos", "tan", "asin", "acos", "atan", "sinh", "cosh", "tanh", "log", "ln", "10ˣ", "eˣ" -> {
            val num = current.toDoubleOrNull() ?: 0.0
            val res = calculateScientific(key, num, isDeg)
            Triple(cleanFormat(res), "$key($current)", memory)
        }
        else -> { // Numbers and "00"
            val newDisplay = if (current == "0" || isWaitingForOperand2) {
                isWaitingForOperand2 = false
                if (key == "00") "0" else key
            } else current + key
            Triple(newDisplay, exp, memory)
        }
    }
}

private fun factorial(n: Double): Double {
    if (n < 0 || n > 170) return Double.NaN
    if (n == 0.0) return 1.0
    var res = 1.0
    for (i in 1..n.toInt()) res *= i
    return res
}

private fun calculateScientific(op: String, num: Double, isDeg: Boolean): Double {
    val input = if (isDeg && op in listOf("sin", "cos", "tan")) Math.toRadians(num) else num
    val result = when (op) {
        "sin" -> sin(input)
        "cos" -> cos(input)
        "tan" -> tan(input)
        "asin" -> if (isDeg) Math.toDegrees(asin(num)) else asin(num)
        "acos" -> if (isDeg) Math.toDegrees(acos(num)) else acos(num)
        "atan" -> if (isDeg) Math.toDegrees(atan(num)) else atan(num)
        "sinh" -> sinh(num)
        "cosh" -> cosh(num)
        "tanh" -> tanh(num)
        "log" -> log10(num)
        "ln" -> ln(num)
        "10ˣ" -> 10.0.pow(num)
        "eˣ" -> exp(num)
        else -> 0.0
    }
    return if (abs(result) < 1e-10) 0.0 else result
}

private fun cleanFormat(value: Double): String {
    if (value.isNaN()) return "Error"
    if (value.isInfinite()) return "Overflow"
    return try {
        val bd = BigDecimal(value).setScale(10, RoundingMode.HALF_UP).stripTrailingZeros()
        bd.toPlainString()
    } catch (e: Exception) {
        value.toString()
    }
}
