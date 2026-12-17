package com.example.rumbopeandroidapp.ui.theme.welcome

import androidx.compose.ui.graphics.Color

/**
 * Paleta de colores de Rumbope.
 * Basada en un azul "corporativo" profundo con un acento cian/teal
 * para transmitir movimiento, tecnología y confianza (ideal para apps de rutas/transporte).
 */

// --- Colores base de marca ---
val RumbopeNavyDark   = Color(0xFF0B1440) // Fondo degradado - extremo oscuro
val RumbopeNavy       = Color(0xFF14205E) // Fondo degradado - medio
val RumbopeBlue       = Color(0xFF1B3A8C) // Fondo degradado - extremo claro
val RumbopeAccent     = Color(0xFF00D9C6) // Acento cian/teal (CTA secundarios, detalles)
val RumbopeAccentSoft = Color(0xFF5CF2E4) // Variante más clara del acento (glow, hover)

// --- Superficies y texto ---
val RumbopeSurface        = Color(0xFFFFFFFF)
val RumbopeSurfaceMuted   = Color(0xFFF2F4FA)
val RumbopeOnSurface      = Color(0xFF10142B)
val RumbopeOnSurfaceMuted = Color(0xFF6B7280)

// --- Estados ---
val RumbopeSuccess = Color(0xFF22C55E)
val RumbopeWarning = Color(0xFFF59E0B)
val RumbopeError   = Color(0xFFEF4444)

// --- Overlays / texto sobre fondo oscuro ---
val WhiteFull   = Color(0xFFFFFFFF)
val White90     = Color(0xE6FFFFFF)
val White70     = Color(0xB3FFFFFF)
val White40     = Color(0x66FFFFFF)
val White15     = Color(0x26FFFFFF)
val White08     = Color(0x14FFFFFF)

// --- Esquema para Material3 (modo claro) ---
val md_theme_light_primary        = RumbopeBlue
val md_theme_light_onPrimary      = WhiteFull
val md_theme_light_secondary      = RumbopeAccent
val md_theme_light_onSecondary    = RumbopeNavyDark
val md_theme_light_background     = RumbopeSurfaceMuted
val md_theme_light_onBackground   = RumbopeOnSurface
val md_theme_light_surface        = RumbopeSurface
val md_theme_light_onSurface      = RumbopeOnSurface
val md_theme_light_error          = RumbopeError

// --- Esquema para Material3 (modo oscuro) ---
val md_theme_dark_primary         = RumbopeAccentSoft
val md_theme_dark_onPrimary       = RumbopeNavyDark
val md_theme_dark_secondary       = RumbopeAccent
val md_theme_dark_onSecondary     = RumbopeNavyDark
val md_theme_dark_background      = RumbopeNavyDark
val md_theme_dark_onBackground    = WhiteFull
val md_theme_dark_surface         = RumbopeNavy
val md_theme_dark_onSurface       = WhiteFull
val md_theme_dark_error           = Color(0xFFFF6B6B)