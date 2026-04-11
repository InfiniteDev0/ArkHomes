package com.arkhomes.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font as GFont
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.arkhomes.R

// ─── Google Fonts provider ────────────────────────────────────────────────────
private val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs,
)

private val redHatDisplayFont = GoogleFont("Red Hat Display")

/** Red Hat Display — primary UI font (body, labels, buttons, inputs) */
val RedHatDisplayFontFamily = FontFamily(
    GFont(googleFont = redHatDisplayFont, fontProvider = fontProvider, weight = FontWeight.Light),
    GFont(googleFont = redHatDisplayFont, fontProvider = fontProvider, weight = FontWeight.Normal),
    GFont(googleFont = redHatDisplayFont, fontProvider = fontProvider, weight = FontWeight.Medium),
    GFont(googleFont = redHatDisplayFont, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    GFont(googleFont = redHatDisplayFont, fontProvider = fontProvider, weight = FontWeight.Bold),
)

/** Agrandir — editorial / display titles */
val AgrandirFontFamily = FontFamily(
    Font(R.font.agrandir_regular, FontWeight.Normal),
    Font(R.font.agrandir_regular, FontWeight.Bold),
)

// ─── Bridge aliases (keeps all existing call sites compiling unchanged) ───────
val PoppinsFontFamily = RedHatDisplayFontFamily
val OutfitFontFamily  = RedHatDisplayFontFamily

val Typography =
        Typography(
                // ── Agrandir: big editorial displays & headlines ──────────────
                displayLarge =
                        TextStyle(
                                fontFamily = AgrandirFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 57.sp,
                                lineHeight = 64.sp,
                                letterSpacing = (-0.25).sp
                        ),
                displayMedium =
                        TextStyle(
                                fontFamily = AgrandirFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 45.sp,
                                lineHeight = 52.sp
                        ),
                displaySmall =
                        TextStyle(
                                fontFamily = AgrandirFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 36.sp,
                                lineHeight = 44.sp
                        ),
                headlineLarge =
                        TextStyle(
                                fontFamily = AgrandirFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 32.sp,
                                lineHeight = 40.sp
                        ),
                headlineMedium =
                        TextStyle(
                                fontFamily = AgrandirFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 28.sp,
                                lineHeight = 36.sp
                        ),
                headlineSmall =
                        TextStyle(
                                fontFamily = AgrandirFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 24.sp,
                                lineHeight = 32.sp
                        ),
                // ── Red Hat Display: everything else ─────────────────────────
                titleLarge =
                        TextStyle(
                                fontFamily = RedHatDisplayFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 22.sp,
                                lineHeight = 28.sp
                        ),
                titleMedium =
                        TextStyle(
                                fontFamily = RedHatDisplayFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                letterSpacing = 0.15.sp
                        ),
                titleSmall =
                        TextStyle(
                                fontFamily = RedHatDisplayFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                letterSpacing = 0.1.sp
                        ),
                bodyLarge =
                        TextStyle(
                                fontFamily = RedHatDisplayFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                letterSpacing = 0.5.sp
                        ),
                bodyMedium =
                        TextStyle(
                                fontFamily = RedHatDisplayFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                letterSpacing = 0.25.sp
                        ),
                bodySmall =
                        TextStyle(
                                fontFamily = RedHatDisplayFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                letterSpacing = 0.4.sp
                        ),
                labelLarge =
                        TextStyle(
                                fontFamily = RedHatDisplayFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                letterSpacing = 0.1.sp
                        ),
                labelMedium =
                        TextStyle(
                                fontFamily = RedHatDisplayFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                letterSpacing = 0.5.sp
                        ),
                labelSmall =
                        TextStyle(
                                fontFamily = RedHatDisplayFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                letterSpacing = 0.5.sp
                        )
        )

