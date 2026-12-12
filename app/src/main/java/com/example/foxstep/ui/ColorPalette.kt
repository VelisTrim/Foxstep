package com.example.foxstep.ui

val AppColorPalette = listOf(
    "#808080",
    "#635E70",
    "#B9B5DF",
    "#D2CFEE",
    "#9A8FB8",
    "#7B8FA1",
    "#A3B18A",
    "#D4A373",
    "#E5989B",
    "#8E7DBE",
    "#6B705C",
    "#B5838D"
)

fun String.toComposeColor(): androidx.compose.ui.graphics.Color {
    return try {
        androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(this))
    } catch (e: Exception) {
        androidx.compose.ui.graphics.Color.Gray // fallback
    }
}