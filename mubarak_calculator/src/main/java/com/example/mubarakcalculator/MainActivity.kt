package com.example.mubarakcalculator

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
                MubarakCalculatorApp()
            }
        }
    }
}

@Composable
fun MubarakCalculatorApp() {
    var screenVal by remember { mutableStateOf("0") }
    var operationLabel by remember { mutableStateOf("") }
    var isShiftMode by remember { mutableStateOf(false) }
    var degActive by remember { mutableStateOf(true) }
    var mPlus by remember { mutableStateOf(0.0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFA))
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.3f)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Bottom
        ) {
            if (mPlus != 0.0) Text("MEM ACTIVE", color = Color.Blue, fontSize = 10.sp)
            Text(operationLabel, fontSize = 18.sp, color = Color.LightGray)
            Text(screenVal, fontSize = 60.sp, fontWeight = FontWeight.Light, color = Color.DarkGray)
        }

        Divider(color = Color.LightGray.copy(alpha = 0.5f))

        Column(modifier = Modifier.weight(0.7f).padding(top = 16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                SmallCircleToggle(if (degActive) "D" else "R") { degActive = !degActive }
                SmallCircleToggle("S", active = isShiftMode) { isShiftMode = !isShiftMode }
            }

            val buttonLabels = listOf(
                if (isShiftMode) "asn" else "sin", if (isShiftMode) "acs" else "cos", if (isShiftMode) "atn" else "tan", "log",
                "rt", "x2", "pow", "ln",
                "pi", "e", "n!", "EXP",
                "MC", "MR", "M+", "M-",
                "AC", "C", "%", "/",
                "7", "8", "9", "*",
                "4", "5", "6", "-",
                "1", "2", "3", "+",
                "00", "0", ".", "="
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(buttonLabels) { item ->
                    MubarakCircleButton(item) {
                        val (v, l, m) = calcResult(item, screenVal, operationLabel, degActive, isShiftMode, mPlus)
                        screenVal = v
                        operationLabel = l
                        mPlus = m
                        if (isShiftMode && item in listOf("sin", "cos", "tan", "asn", "acs", "atn")) isShiftMode = false
                    }
                }
            }
        }
    }
}

@Composable
fun SmallCircleToggle(t: String, active: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (active) Color.Blue else Color.White)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(t, color = if (active) Color.White else Color.Blue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun MubarakCircleButton(txt: String, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val isP by src.collectIsPressedAsState()
    val s by animateFloatAsState(if (isP) 0.9f else 1f)

    val isSym = txt in listOf("/", "*", "-", "+", "=", "M+", "M-")
    val isSpec = txt in listOf("AC", "C", "%")

    val colorBg = when {
        txt == "=" -> Color.Black
        isSym -> Color(0xFFEEEEEE)
        isSpec -> Color(0xFFFFEBEE)
        else -> Color.White
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .scale(s)
            .clip(CircleShape)
            .background(colorBg)
            .clickable(interactionSource = src, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(txt, color = if (txt == "=") Color.White else Color.DarkGray, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}

private var firstInput: Double? = null
private var activeOp = ""
private var cleanNext = false

fun calcResult(btn: String, current: String, lab: String, isD: Boolean, isS: Boolean, m: Double): Triple<String, String, Double> {
    var memory = m
    return when (btn) {
        "AC" -> {
            firstInput = null
            activeOp = ""
            Triple("0", "", memory)
        }
        "C" -> Triple(if (current.length <= 1) "0" else current.dropLast(1), lab, memory)
        "." -> Triple(if (current.contains(".")) current else current + ".", lab, memory)
        "pi" -> Triple(niceString(PI), lab, memory)
        "e" -> Triple(niceString(E), lab, memory)
        "M+" -> Triple(current, lab, memory + (current.toDoubleOrNull() ?: 0.0))
        "M-" -> Triple(current, lab, memory - (current.toDoubleOrNull() ?: 0.0))
        "MC" -> Triple(current, lab, 0.0)
        "MR" -> Triple(niceString(memory), lab, memory)
        "rt" -> Triple(niceString(sqrt(current.toDoubleOrNull() ?: 0.0)), "sqrt($current)", memory)
        "x2" -> Triple(niceString((current.toDoubleOrNull() ?: 0.0).pow(2)), "sqr($current)", memory)
        in listOf("/", "*", "-", "+", "pow") -> {
            firstInput = current.toDoubleOrNull()
            activeOp = btn
            cleanNext = true
            Triple("0", "$current $btn ", memory)
        }
        "=" -> {
            val sInput = current.toDoubleOrNull() ?: 0.0
            val r = if (firstInput != null) {
                when (activeOp) {
                    "+" -> firstInput!! + sInput
                    "-" -> firstInput!! - sInput
                    "*" -> firstInput!! * sInput
                    "/" -> if (sInput != 0.0) firstInput!! / sInput else Double.NaN
                    "pow" -> firstInput!!.pow(sInput)
                    else -> sInput
                }
            } else sInput
            Triple(niceString(r), "$lab$current =", memory)
        }
        "sin", "cos", "tan", "asn", "acs", "atn", "log", "ln" -> {
            val n = current.toDoubleOrNull() ?: 0.0
            val r = doMath(btn, n, isD)
            Triple(niceString(r), "$btn($current)", memory)
        }
        else -> {
            val res = if (current == "0" || cleanNext) {
                cleanNext = false
                if (btn == "00") "0" else btn
            } else current + btn
            Triple(res, lab, memory)
        }
    }
}

fun doMath(op: String, v: Double, isDeg: Boolean): Double {
    val a = if (isDeg && op in listOf("sin", "cos", "tan")) Math.toRadians(v) else v
    val res = when (op) {
        "sin" -> sin(a)
        "cos" -> cos(a)
        "tan" -> tan(a)
        "asn" -> if (isDeg) Math.toDegrees(asin(v)) else asin(v)
        "acs" -> if (isDeg) Math.toDegrees(acos(v)) else acos(v)
        "atn" -> if (isDeg) Math.toDegrees(atan(v)) else atan(v)
        "log" -> log10(v)
        "ln" -> ln(v)
        else -> 0.0
    }
    return if (abs(res) < 1e-10) 0.0 else res
}

fun niceString(v: Double): String {
    if (v.isNaN()) return "Err"
    if (v.isInfinite()) return "Inf"
    return try {
        BigDecimal(v).setScale(8, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
    } catch (e: Exception) {
        v.toString()
    }
}
