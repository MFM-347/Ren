package dev.mfm.ren.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import dev.mfm.ren.R

val provider =
  GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs)

// M3's baseline type scale already requests Medium (labelLarge/Medium/Small,
// titleMedium/Small) and this redesign adds a couple of SemiBold spots for
// emphasis (see PreviewItem). Only Regular was registered before, so those
// styles were rendering as synthetic/faux bold rather than Inter's actual
// Medium and SemiBold cuts. Same font, same provider, no new dependency —
// just requesting the weights that were already being asked for.
val bodyFontFamily =
  FontFamily(
    Font(
      googleFont = GoogleFont("Inter"),
      fontProvider = provider,
      weight = FontWeight.Normal),
    Font(
      googleFont = GoogleFont("Inter"),
      fontProvider = provider,
      weight = FontWeight.Medium),
    Font(
      googleFont = GoogleFont("Inter"),
      fontProvider = provider,
      weight = FontWeight.SemiBold),
  )

val displayFontFamily =
  FontFamily(
    Font(
      googleFont = GoogleFont("Inter"),
      fontProvider = provider,
      weight = FontWeight.Normal),
    Font(
      googleFont = GoogleFont("Inter"),
      fontProvider = provider,
      weight = FontWeight.Medium),
    Font(
      googleFont = GoogleFont("Inter"),
      fontProvider = provider,
      weight = FontWeight.SemiBold),
  )

// Default Material 3 typography values
val baseline = Typography()

val AppTypography =
  Typography(
    displayLarge = baseline.displayLarge.copy(fontFamily = displayFontFamily),
    displayMedium = baseline.displayMedium.copy(fontFamily = displayFontFamily),
    displaySmall = baseline.displaySmall.copy(fontFamily = displayFontFamily),
    headlineLarge = baseline.headlineLarge.copy(fontFamily = displayFontFamily),
    headlineMedium =
      baseline.headlineMedium.copy(fontFamily = displayFontFamily),
    headlineSmall = baseline.headlineSmall.copy(fontFamily = displayFontFamily),
    titleLarge = baseline.titleLarge.copy(fontFamily = displayFontFamily),
    titleMedium = baseline.titleMedium.copy(fontFamily = displayFontFamily),
    titleSmall = baseline.titleSmall.copy(fontFamily = displayFontFamily),
    bodyLarge = baseline.bodyLarge.copy(fontFamily = bodyFontFamily),
    bodyMedium = baseline.bodyMedium.copy(fontFamily = bodyFontFamily),
    bodySmall = baseline.bodySmall.copy(fontFamily = bodyFontFamily),
    labelLarge = baseline.labelLarge.copy(fontFamily = bodyFontFamily),
    labelMedium = baseline.labelMedium.copy(fontFamily = bodyFontFamily),
    labelSmall = baseline.labelSmall.copy(fontFamily = bodyFontFamily),
  )
