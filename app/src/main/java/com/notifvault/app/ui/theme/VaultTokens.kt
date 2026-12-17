package com.notifvault.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * NotifVault Clean Modern Palette matching the approved 4-screen design reference:
 * Soft cool-white canvas, crisp floating white cards, Coral-Orange brand accent,
 * Soft Blue trust hero, Emerald Safe green, and Midnight Slate dark vault card.
 */
@Immutable
data class VaultPalette(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val surfaceSubtle: Color,
    val surfaceInverse: Color,
    val ink: Color,
    val inkSecondary: Color,
    val inkTertiary: Color,
    val inkInverse: Color,
    val border: Color,
    val borderSubtle: Color,
    val vermilionBrand: Color,
    val accent: Color,
    val accentEnd: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val onAccentSoft: Color,
    val safe: Color,
    val safeSoft: Color,
    val blue: Color,
    val blueSoft: Color,
    val blueSoftEnd: Color,
    val warmStripBg: Color,
    val darkHeroStart: Color,
    val darkHeroEnd: Color,
    val scrim: Color,
)

val LightVaultPalette = VaultPalette(
    isDark = false,
    canvas = Color(0xFFF7F8FC),          // Ultra-clean cool white
    surface = Color(0xFFFFFFFF),         // Pure crisp floating cards
    surfaceSubtle = Color(0xFFF0F2F7),   // Search bar & inactive pills
    surfaceInverse = Color(0xFF161A26),
    ink = Color(0xFF111827),             // Crisp high-contrast slate ink
    inkSecondary = Color(0xFF64748B),    // Soft neutral slate
    inkTertiary = Color(0xFF94A3B8),     // Mono timestamps & hints
    inkInverse = Color(0xFFF8FAFC),
    border = Color(0xFFEAECEF),
    borderSubtle = Color(0xFFF1F3F7),
    vermilionBrand = Color(0xFFF05A28),  // Vivid Coral-Orange brand emblem
    accent = Color(0xFFEA5223),          // Primary CTA & active indicators
    accentEnd = Color(0xFFFF6D3F),
    onAccent = Color(0xFFFFFFFF),
    accentSoft = Color(0xFFFFF2EC),      // Warm soft peach aura
    onAccentSoft = Color(0xFFD14315),
    safe = Color(0xFF1EA856),            // Emerald shield checkmark
    safeSoft = Color(0xFFECFDF3),
    blue = Color(0xFF3B82F6),            // Info blue & saved icon
    blueSoft = Color(0xFFEAF1FD),        // Soft blue status banner gradient start
    blueSoftEnd = Color(0xFFF4F7FD),     // Soft blue status banner gradient end
    warmStripBg = Color(0xFFFFF4F0),     // Brankas bottom privacy strip
    darkHeroStart = Color(0xFF1F2436),   // Dark Vault Card gradient top
    darkHeroEnd = Color(0xFF141826),     // Dark Vault Card gradient bottom
    scrim = Color(0x660F172A),
)

val DarkVaultPalette = VaultPalette(
    isDark = true,
    canvas = Color(0xFF0F1117),          // Deep modern obsidian slate
    surface = Color(0xFF181C26),         // Elevated card level 1
    surfaceSubtle = Color(0xFF222736),   // Search bar & pills level 2
    surfaceInverse = Color(0xFF23293A),
    ink = Color(0xFFF8FAFC),
    inkSecondary = Color(0xFF94A3B8),
    inkTertiary = Color(0xFF64748B),
    inkInverse = Color(0xFFF8FAFC),
    border = Color(0xFF282E3E),
    borderSubtle = Color(0xFF202533),
    vermilionBrand = Color(0xFFF05A28),
    accent = Color(0xFFFF6B3D),
    accentEnd = Color(0xFFEA5223),
    onAccent = Color(0xFFFFFFFF),
    accentSoft = Color(0xFF2D1C17),
    onAccentSoft = Color(0xFFFF865E),
    safe = Color(0xFF34D399),
    safeSoft = Color(0xFF12291F),
    blue = Color(0xFF60A5FA),
    blueSoft = Color(0xFF172236),
    blueSoftEnd = Color(0xFF141C2B),
    warmStripBg = Color(0xFF241B19),
    darkHeroStart = Color(0xFF212638),
    darkHeroEnd = Color(0xFF151926),
    scrim = Color(0xB3000000),
)

object VaultSpace {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val touchMin = 48.dp
}

object VaultRadius {
    val well = 12.dp
    val button = 16.dp
    val card = 20.dp
    val hero = 24.dp
    val sheet = 26.dp
    val pill = 999.dp
}

object VaultMotion {
    const val fastMs = 150
    const val standardMs = 220
}

val LocalVaultColors = staticCompositionLocalOf { LightVaultPalette }
