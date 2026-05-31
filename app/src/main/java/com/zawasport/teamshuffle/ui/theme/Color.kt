package com.zawasport.teamshuffle.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val SportGreen = Color(0xFF00C853)
val SportGreenDark = Color(0xFF00A046)
val SportGreenDeep = Color(0xFF1B5E20)
val SportOrange = Color(0xFFFF8A00)
val SportOrangeDeep = Color(0xFFE65100)
val SportBlue = Color(0xFF2979FF)
val SportBlueLight = Color(0xFF448AFF)
val SportRed = Color(0xFFE53935)
val SportYellow = Color(0xFFFFC107)
val SportTeal = Color(0xFF00BFA5)

val DarkBackground = Color(0xFF0A0E14)
val DarkSurface = Color(0xFF121820)
val DarkCard = Color(0xFF1A2230)

val LightBackground = Color(0xFFF6F8F7)
val LightSurface = Color(0xFFFFFFFF)
val LightCard = Color(0xFFF1F4F3)
val LightBorder = Color(0xFFE6EAE8)
val LightTextPrimary = Color(0xFF14201A)
val LightTextSecondary = Color(0xFF6B7B74)

// Sporty brand gradients (energetic green → teal, used on hero & primary actions)
val BrandGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF00C853), Color(0xFF00BFA5)),
)
val BrandGradientVertical = Brush.verticalGradient(
    colors = listOf(Color(0xFF00C853), Color(0xFF00A046)),
)

fun teamGradient(color: Color): Brush = Brush.linearGradient(
    colors = listOf(color, color.copy(alpha = 0.72f)),
)

val TeamColors = listOf(
    Color(0xFF2979FF),
    Color(0xFF00B85C),
    Color(0xFFFF8A00),
    Color(0xFF7B1FA2),
    Color(0xFFE53935),
    Color(0xFF00897B),
    Color(0xFF5E35B1),
    Color(0xFF558B2F),
)
