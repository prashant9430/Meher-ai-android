package com.meherai.app

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Meher's type. The font is bundled on purpose: a phone whose owner picked a
 * fancy system font (Xiaomi/Samsung themes) must not turn the whole app
 * cursive. Everything visible uses this family and this scale.
 */
val MeherFont = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold)
)

/** One scale, used everywhere: display, title, body, caption. */
val MeherTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = MeherFont, fontWeight = FontWeight.Bold,
        fontSize = 30.sp, lineHeight = 38.sp, letterSpacing = (-0.3).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = MeherFont, fontWeight = FontWeight.Bold,
        fontSize = 26.sp, lineHeight = 34.sp, letterSpacing = (-0.2).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = MeherFont, fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp, lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = MeherFont, fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp, lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = MeherFont, fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp, lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = MeherFont, fontWeight = FontWeight.Normal,
        fontSize = 15.sp, lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = MeherFont, fontWeight = FontWeight.Normal,
        fontSize = 13.sp, lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = MeherFont, fontWeight = FontWeight.Normal,
        fontSize = 12.sp, lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = MeherFont, fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp, lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = MeherFont, fontWeight = FontWeight.Medium,
        fontSize = 11.sp, lineHeight = 15.sp
    ),
    labelSmall = TextStyle(
        fontFamily = MeherFont, fontWeight = FontWeight.Medium,
        fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 0.4.sp
    )
)
