package com.notifvault.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.notifvault.app.R

/**
 * Bundled 100% offline typography:
 * - Inter variable font (400 / 500 / 600 / 700) for crisp Swiss-utility hierarchy
 * - JetBrains Mono variable font (500 / 600) with tabular numerals ("tnum")
 *   strictly for timestamps, counters, and local privacy telemetry.
 */
@OptIn(ExperimentalTextApi::class)
object VaultTypeTokens {
    val sansFamily: FontFamily = FontFamily(
        Font(
            resId = R.font.inter_regular,
            weight = FontWeight.Normal,
            variationSettings = FontVariation.Settings(FontVariation.weight(400)),
        ),
        Font(
            resId = R.font.inter_regular,
            weight = FontWeight.Medium,
            variationSettings = FontVariation.Settings(FontVariation.weight(500)),
        ),
        Font(
            resId = R.font.inter_regular,
            weight = FontWeight.SemiBold,
            variationSettings = FontVariation.Settings(FontVariation.weight(600)),
        ),
        Font(
            resId = R.font.inter_regular,
            weight = FontWeight.Bold,
            variationSettings = FontVariation.Settings(FontVariation.weight(700)),
        ),
    )

    val monoFamily: FontFamily = FontFamily(
        Font(
            resId = R.font.jetbrains_mono_medium,
            weight = FontWeight.Medium,
            variationSettings = FontVariation.Settings(FontVariation.weight(500)),
        ),
        Font(
            resId = R.font.jetbrains_mono_medium,
            weight = FontWeight.SemiBold,
            variationSettings = FontVariation.Settings(FontVariation.weight(600)),
        ),
        Font(
            resId = R.font.jetbrains_mono_medium,
            weight = FontWeight.Bold,
            variationSettings = FontVariation.Settings(FontVariation.weight(700)),
        ),
    )

    val displayMetric = TextStyle(
        fontFamily = monoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-1.0).sp,
        fontFeatureSettings = "tnum",
    )

    val screenTitle = TextStyle(
        fontFamily = sansFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.5).sp,
    )

    val sectionHeading = TextStyle(
        fontFamily = sansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.2).sp,
    )

    val cardTitle = TextStyle(
        fontFamily = sansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.5.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.15).sp,
    )

    val body = TextStyle(
        fontFamily = sansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    )

    val bodyEmphasis = TextStyle(
        fontFamily = sansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.5.sp,
        lineHeight = 21.sp,
    )

    val label = TextStyle(
        fontFamily = sansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.5.sp,
        lineHeight = 16.sp,
    )

    val metaMono = TextStyle(
        fontFamily = monoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum",
    )

    val microMono = TextStyle(
        fontFamily = monoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp,
        fontFeatureSettings = "tnum",
    )

    fun toMaterialTypography(): Typography = Typography(
        displaySmall = displayMetric,
        headlineSmall = screenTitle,
        titleMedium = cardTitle,
        titleSmall = sectionHeading,
        bodyLarge = bodyEmphasis,
        bodyMedium = body,
        labelLarge = label,
        labelMedium = metaMono,
        labelSmall = microMono,
    )
}
