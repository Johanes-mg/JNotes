package com.notesjojoh.mg.ui.screens

import androidx.compose.ui.graphics.Color
import com.notesjojoh.mg.ui.theme.GradeGreen
import com.notesjojoh.mg.ui.theme.GradeOrange
import com.notesjojoh.mg.ui.theme.GradeRed
import com.notesjojoh.mg.ui.theme.MutedText

fun formatGrade(grade: Double?): String {
    if (grade == null) return "-"
    val scaled = (grade * 100.0 + 0.5).toInt()
    val intPart = scaled / 100
    val frac = scaled % 100
    if (frac == 0) return intPart.toString()
    return if (frac < 10) "$intPart,0$frac" else "$intPart,$frac"
}

fun formatGradeSur20(grade: Double?): String =
    if (grade == null) "- / 20" else "${formatGrade(grade)} / 20"

fun gradeColor(grade: Double?): Color {
    if (grade == null) return MutedText
    return when {
        grade < 5.0 -> GradeRed
        grade < 10.0 -> GradeOrange
        else -> GradeGreen
    }
}
