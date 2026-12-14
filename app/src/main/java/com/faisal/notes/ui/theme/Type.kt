package com.faisal.notes.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.faisal.notes.R
import com.faisal.notes.data.local.NotesFontStyle

val RoundedFontFamily = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_medium, FontWeight.Medium),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold)
)

private fun TextStyle.settledLeading(): TextStyle =
    if (lineHeight == TextUnit.Unspecified) this
    else copy(
        lineHeightStyle = LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Center,
            trim = LineHeightStyle.Trim.Both
        )
    )

fun fontFamilyFor(style: NotesFontStyle): FontFamily = when (style) {
    NotesFontStyle.ROUNDED -> RoundedFontFamily
    NotesFontStyle.SANS -> FontFamily.SansSerif
    NotesFontStyle.SERIF -> FontFamily.Serif
}

fun buildNotesTypography(style: NotesFontStyle): Typography {
    val family = fontFamilyFor(style)
    return Typography(
        headlineLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            lineHeight = 36.sp,
            letterSpacing = (-0.5).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = 30.sp,
            letterSpacing = (-0.3).sp
        ),
        titleLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            letterSpacing = (-0.2).sp
        ),
        titleMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp
        ),
        titleSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 19.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        bodySmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 17.sp
        ),
        labelLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        labelMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp
        ),
        labelSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp
        )
    ).let { t ->
        t.copy(
            headlineLarge = t.headlineLarge.settledLeading(),
            headlineMedium = t.headlineMedium.settledLeading(),
            titleLarge = t.titleLarge.settledLeading(),
            titleMedium = t.titleMedium.settledLeading(),
            titleSmall = t.titleSmall.settledLeading(),
            bodyLarge = t.bodyLarge.settledLeading(),
            bodyMedium = t.bodyMedium.settledLeading(),
            bodySmall = t.bodySmall.settledLeading(),
            labelLarge = t.labelLarge.settledLeading(),
            labelMedium = t.labelMedium.settledLeading(),
            labelSmall = t.labelSmall.settledLeading()
        )
    }
}
