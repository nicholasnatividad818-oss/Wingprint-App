package com.example.model_ext

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

private val LowCold = Color(0xFF071410)
private val LowEmerald = Color(0xFF10B981)
private val LowAmber = Color(0xFFF59E0B)
private val LowHot = Color(0xFFFEF08A)

private val HighCold = Color(0xFF07121A)
private val HighCyan = Color(0xFF0EA5E9)
private val HighCoral = Color(0xFFFB7185)

fun colorForEnergy(value: Float): Color {
    val v = value.coerceIn(0f, 1f)
    return when {
        v < 0.35f -> lerp(LowCold, LowEmerald, v / 0.35f)
        v < 0.72f -> lerp(LowEmerald, LowAmber, (v - 0.35f) / 0.37f)
        else -> lerp(LowAmber, LowHot, (v - 0.72f) / 0.28f)
    }
}

fun colorForHighRibbon(value: Float): Color {
    val v = value.coerceIn(0f, 1f)
    return when {
        v < 0.5f -> lerp(HighCold, HighCyan, v / 0.5f)
        else -> lerp(HighCyan, HighCoral, (v - 0.5f) / 0.5f)
    }
}
