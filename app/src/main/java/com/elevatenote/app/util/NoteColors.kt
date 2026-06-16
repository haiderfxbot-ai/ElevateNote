package com.elevatenote.app.util

import android.graphics.Color

object NoteColors {
    const val COLOR_NONE = 0
    const val COLOR_RED = 1
    const val COLOR_ORANGE = 2
    const val COLOR_YELLOW = 3
    const val COLOR_GREEN = 4
    const val COLOR_BLUE = 5
    const val COLOR_PURPLE = 6
    const val COLOR_PINK = 7

    fun getColorResource(colorInt: Int): Int {
        return when (colorInt) {
            COLOR_RED -> Color.parseColor("#FFCDD2")
            COLOR_ORANGE -> Color.parseColor("#FFE0B2")
            COLOR_YELLOW -> Color.parseColor("#FFF9C4")
            COLOR_GREEN -> Color.parseColor("#C8E6C9")
            COLOR_BLUE -> Color.parseColor("#BBDEFB")
            COLOR_PURPLE -> Color.parseColor("#E1BEE7")
            COLOR_PINK -> Color.parseColor("#F8BBD0")
            else -> Color.WHITE
        }
    }

    fun getDarkColorResource(colorInt: Int): Int {
        return when (colorInt) {
            COLOR_RED -> Color.parseColor("#5C1A1A")
            COLOR_ORANGE -> Color.parseColor("#5C3A1A")
            COLOR_YELLOW -> Color.parseColor("#5C5A1A")
            COLOR_GREEN -> Color.parseColor("#1A5C2A")
            COLOR_BLUE -> Color.parseColor("#1A2A5C")
            COLOR_PURPLE -> Color.parseColor("#3A1A5C")
            COLOR_PINK -> Color.parseColor("#5C1A3A")
            else -> Color.parseColor("#1E1E1E")
        }
    }

    fun getColorName(colorInt: Int): String {
        return when (colorInt) {
            COLOR_RED -> "Red"
            COLOR_ORANGE -> "Orange"
            COLOR_YELLOW -> "Yellow"
            COLOR_GREEN -> "Green"
            COLOR_BLUE -> "Blue"
            COLOR_PURPLE -> "Purple"
            COLOR_PINK -> "Pink"
            else -> "None"
        }
    }

    fun getAllColors(): List<Pair<Int, String>> {
        return listOf(
            COLOR_NONE to "None",
            COLOR_RED to "Red",
            COLOR_ORANGE to "Orange",
            COLOR_YELLOW to "Yellow",
            COLOR_GREEN to "Green",
            COLOR_BLUE to "Blue",
            COLOR_PURPLE to "Purple",
            COLOR_PINK to "Pink"
        )
    }
}
