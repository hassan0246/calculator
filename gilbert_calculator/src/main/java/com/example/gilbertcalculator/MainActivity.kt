package com.example.gilbertcalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
                GilbertCalcApp()
            }
        }
    }
}

@Composable
fun GilbertCalcApp() {
    var mainDisplay by remember { mutableStateOf("0") }
    var secondaryDisplay by remember { mutableStateOf("") }
    var shiftActive by remember { mutableStateOf(false) }
    var degreeMode by remember { mutableStateOf(true) }
    var savedVal by remember { mutableStateOf(0.0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212)) // Dark Background
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1E1E1E))
                .padding(20.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Column(horizontalAlignment = Alignment.End) {
                if (savedVal != 0.0) {
                    Text("MEMORY: ${formatOutput(savedVal)}", color = Color(0xFF4CAF50), fontSize = 12.sp)
                }
                Text(secondaryDisplay, fontSize = 20.sp, color = Color.Gray)
                Text(mainDisplay, fontSize = 50.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF1A1A1A),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    ModeBtn("DEG", active = degreeMode) { degreeMode = !degreeMode }
                    ModeBtn("SHIFT", active = shiftActive) { shiftActive = !shiftActive }
                }

                val allButtons = listOf(
                    if (shiftActive) "asin" else "sin", if (shiftActive) "acos" else "cos", if (shiftActive) "atan" else "tan", if (shiftActive) "10^x" else "log",
                    "sqrt", "x^2", "x^y", if (shiftActive) "e^x" else "ln",
                    "pi", "e", "n!", "EXP",
                    "MC", "MR", "M+", "M-",
                    "AC", "DEL", "%", "/",
                    "7", "8", "9", "*",
                    "4", "5", "6", "-",
                    "1", "2", "3", "+",
                    "00", "0", ".", "="
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allButtons) { label ->
                        GilbertBtn(label) {
                            val (disp, sec, mem) = processPress(label, mainDisplay, secondaryDisplay, degreeMode, shiftActive, savedVal)
                            mainDisplay = disp
                            secondaryDisplay = sec
                            savedVal = mem
                            if (shiftActive && label in listOf("sin", "cos", "tan", "asin", "acos", "atan")) shiftActive = false
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ModeBtn(txt: String, active: Boolean = false, onClk: () -> Unit) {
    Button(
        onClick = onClk,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (active) Color(0xFF4CAF50) else Color(0xFF333333)
        ),
        modifier = Modifier.padding(4.dp)
    ) {
        Text(txt, fontSize = 12.sp)
    }
}

@Composable
fun GilbertBtn(lbl: String, onClk: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val animScale by animateFloatAsState(if (pressed) 0.92f else 1f)

    val isOp = lbl in listOf("/", "*", "-", "+", "=", "M+", "M-", "MC", "MR")
    val isClr = lbl in listOf("AC", "DEL", "%")
    
    val bg = when {
        lbl == "=" -> Color(0xFF4CAF50)
        isOp -> Color(0xFF2E7D32)
        isClr -> Color(0xFFC62828)
        else -> Color(0xFF333333)
    }

    Box(
        modifier = Modifier
            .aspectRatio(1.2f)
            .scale(animScale)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(interactionSource = interactionSource, indication = null) { onClk() },
        contentAlignment = Alignment.Center
    ) {
        Text(lbl, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}

private var val1: Double? = null
private var opStr = ""
private var awaitNext = false

fun processPress(k: String, cur: String, sec: String, isDeg: Boolean, isShft: Boolean, m: Double): Triple<String, String, Double> {
    var memVal = m
    return when (k) {
        "AC" -> {
            val1 = null
            opStr = ""
            Triple("0", "", memVal)
        }
        "DEL" -> {
            val n = if (cur.length <= 1) "0" else cur.dropLast(1)
            Triple(n, sec, memVal)
        }
        "." -> Triple(if (cur.contains(".")) cur else cur + ".", sec, memVal)
        "pi" -> Triple(formatOutput(PI), sec, memVal)
        "e" -> Triple(formatOutput(E), sec, memVal)
        "%" -> Triple(formatOutput((cur.toDoubleOrNull() ?: 0.0) / 100.0), sec, memVal)
        "M+" -> Triple(cur, sec, memVal + (cur.toDoubleOrNull() ?: 0.0))
        "M-" -> Triple(cur, sec, memVal - (cur.toDoubleOrNull() ?: 0.0))
        "MC" -> Triple(cur, sec, 0.0)
        "MR" -> Triple(formatOutput(memVal), sec, memVal)
        "n!" -> Triple(formatOutput(fact(cur.toDoubleOrNull() ?: 0.0)), sec, memVal)
        "x^2" -> Triple(formatOutput((cur.toDoubleOrNull() ?: 0.0).pow(2)), "sqr($cur)", memVal)
        "sqrt" -> Triple(formatOutput(sqrt(cur.toDoubleOrNull() ?: 0.0)), "sqrt($cur)", memVal)
        in listOf("/", "*", "-", "+", "x^y") -> {
            val1 = cur.toDoubleOrNull()
            opStr = k
            awaitNext = true
            Triple("0", "$cur $k ", memVal)
        }
        "=" -> {
            val val2 = cur.toDoubleOrNull() ?: 0.0
            val res = if (val1 != null) {
                when (opStr) {
                    "+" -> val1!! + val2
                    "-" -> val1!! - val2
                    "*" -> val1!! * val2
                    "/" -> if (val2 != 0.0) val1!! / val2 else Double.NaN
                    "x^y" -> val1!!.pow(val2)
                    else -> val2
                }
            } else val2
            Triple(formatOutput(res), "$sec$cur =", memVal)
        }
        "sin", "cos", "tan", "asin", "acos", "atan", "log", "ln", "10^x", "e^x" -> {
            val num = cur.toDoubleOrNull() ?: 0.0
            val res = runMath(k, num, isDeg)
            Triple(formatOutput(res), "$k($cur)", memVal)
        }
        else -> {
            val n = if (cur == "0" || awaitNext) {
                awaitNext = false
                if (k == "00") "0" else k
            } else cur + k
            Triple(n, sec, memVal)
        }
    }
}

fun runMath(o: String, v: Double, d: Boolean): Double {
    val rad = if (d && o in listOf("sin", "cos", "tan")) Math.toRadians(v) else v
    val r = when (o) {
        "sin" -> sin(rad)
        "cos" -> cos(rad)
        "tan" -> tan(rad)
        "asin" -> if (d) Math.toDegrees(asin(v)) else asin(v)
        "acos" -> if (d) Math.toDegrees(acos(v)) else acos(v)
        "atan" -> if (d) Math.toDegrees(atan(v)) else atan(v)
        "log" -> log10(v)
        "ln" -> ln(v)
        "10^x" -> 10.0.pow(v)
        "e^x" -> exp(v)
        else -> 0.0
    }
    return if (abs(r) < 1e-10) 0.0 else r
}

fun fact(n: Double): Double {
    if (n < 0 || n > 170) return Double.NaN
    var r = 1.0
    for (i in 1..n.toInt()) r *= i
    return r
}

fun formatOutput(v: Double): String {
    if (v.isNaN()) return "Error"
    if (v.isInfinite()) return "Overflow"
    return try {
        BigDecimal(v).setScale(10, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
    } catch (e: Exception) {
        v.toString()
    }
}
