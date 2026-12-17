package com.example.rumbopeandroidapp.ui.theme.welcome

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Escala tipográfica de Rumbope.
 * Usa la familia del sistema (Default) con pesos marcados para dar
 * jerarquía clara sin depender de fuentes externas. Si luego agregas
 * una fuente personalizada (ej. Poppins, Inter), solo reemplaza
 * `FontFamily.Default` por tu `FontFamily` importada desde res/font.
 */

private val RumbopeFontFamily = FontFamily.Default

val RumbopeTypography = Typography(
    // Título grande de pantallas hero (ej. "Rumbope" en Welcome)
    displayLarge = TextStyle(
        fontFamily = RumbopeFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 40.sp,
        lineHeight = 46.sp,
        letterSpacing = (-0.5).sp
    ),
    displayMedium = TextStyle(
        fontFamily = RumbopeFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.25).sp
    ),

    // Encabezados de sección
    headlineLarge = TextStyle(
        fontFamily = RumbopeFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = RumbopeFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),

    // Texto de cuerpo
    bodyLarge = TextStyle(
        fontFamily = RumbopeFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = RumbopeFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),

    // Botones / labels
    labelLarge = TextStyle(
        fontFamily = RumbopeFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontFamily = RumbopeFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)