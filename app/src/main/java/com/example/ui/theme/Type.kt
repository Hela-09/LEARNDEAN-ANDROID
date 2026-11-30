package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

enum class AppFontChoice(
    val displayName: String,
    val description: String,
    val licenseInfo: String
) {
    ROBOTO(
        displayName = "System Default (Roboto)",
        description = "Crisp Android system SansSerif optimized for clarity",
        licenseInfo = "Apache License 2.0 (Android System Font)"
    ),
    INTER(
        displayName = "Inter",
        description = "Modern geometric UI typeface with high legibility",
        licenseInfo = "SIL Open Font License 1.1 (Bundled offline)"
    ),
    NUNITO_SANS(
        displayName = "Nunito Sans",
        description = "Warm, balanced humanist sans-serif for comfortable reading",
        licenseInfo = "SIL Open Font License 1.1 (Bundled offline)"
    );

    companion object {
        fun fromRaw(raw: String?): AppFontChoice =
            entries.firstOrNull { it.name == raw } ?: ROBOTO
    }
}

private val InterFontFamily: FontFamily by lazy {
    runCatching {
        FontFamily(
            Font(R.font.inter, FontWeight.Normal),
            Font(R.font.inter, FontWeight.Medium),
            Font(R.font.inter, FontWeight.SemiBold),
            Font(R.font.inter, FontWeight.Bold)
        )
    }.getOrElse { FontFamily.SansSerif }
}

private val NunitoSansFontFamily: FontFamily by lazy {
    runCatching {
        FontFamily(
            Font(R.font.nunito_sans, FontWeight.Normal),
            Font(R.font.nunito_sans, FontWeight.Medium),
            Font(R.font.nunito_sans, FontWeight.SemiBold),
            Font(R.font.nunito_sans, FontWeight.Bold)
        )
    }.getOrElse { FontFamily.SansSerif }
}

fun resolveFontFamily(choice: AppFontChoice): FontFamily = when (choice) {
    AppFontChoice.ROBOTO -> FontFamily.SansSerif
    AppFontChoice.INTER -> InterFontFamily
    AppFontChoice.NUNITO_SANS -> NunitoSansFontFamily
}

fun buildLearnDeanTypography(choice: AppFontChoice): Typography {
    val family = resolveFontFamily(choice)
    return Typography(
        displayLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 36.sp,
            lineHeight = 44.sp,
            letterSpacing = (-0.25).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            lineHeight = 36.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineHeight = 32.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 28.sp
        ),
        titleLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 26.sp
        ),
        titleMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.15.sp
        ),
        titleSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.2.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.15.sp
        ),
        bodySmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.25.sp
        ),
        labelLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp
        ),
        labelMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.4.sp
        ),
        labelSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.4.sp
        )
    )
}
