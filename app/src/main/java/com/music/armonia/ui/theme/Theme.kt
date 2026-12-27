package com.music.armonia.ui.theme

import android.app.Activity
import android.graphics.Typeface
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.armonia.R
import com.music.armonia.data.settings.AppFontStyle
import com.music.armonia.data.settings.AppSettings

// â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
// armonia â€” Nothing OS Design System
// Color Mode: PURE BLACK | Font: Ndot55 / NType82 / NType82Mono | Text: #FFFFFF
// â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

val NothingRed = Color(0xFFD71921)

// â”€â”€ Primary â€” Pure Crisp White â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
val ArmoniaPrimary            = Color(0xFFFFFFFF)
val ArmoniaOnPrimary          = Color(0xFF000000)
val ArmoniaPrimaryContainer   = Color(0xFF1F1F1F)
val ArmoniaOnPrimaryContainer = Color(0xFFFFFFFF)
val ArmoniaInversePrimary     = Color(0xFFCCCCCC)

// â”€â”€ Secondary â€” Monochrome White/Grey â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
val ArmoniaSecondary            = Color(0xFFFFFFFF)
val ArmoniaOnSecondary          = Color(0xFF000000)
val ArmoniaSecondaryContainer   = Color(0xFF1A1A1A)
val ArmoniaOnSecondaryContainer = Color(0xFFFFFFFF)

// â”€â”€ Tertiary â€” Nothing OS Signature Red â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
val ArmoniaTertiary            = Color(0xFFD71921)
val ArmoniaOnTertiary          = Color(0xFFFFFFFF)
val ArmoniaTertiaryContainer   = Color(0xFF3A0A0D)
val ArmoniaOnTertiaryContainer = Color(0xFFFFFFFF)

// â”€â”€ Error â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
val ArmoniaError            = Color(0xFFD71921)
val ArmoniaOnError          = Color(0xFFFFFFFF)
val ArmoniaErrorContainer   = Color(0xFF3A0A0D)
val ArmoniaOnErrorContainer = Color(0xFFFFFFFF)

// â”€â”€ Surfaces â€” Pure Black Nothing OS Layering â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
val ArmoniaBackground              = Color(0xFF000000)
val ArmoniaOnBackground            = Color(0xFFFFFFFF)
val ArmoniaSurface                 = Color(0xFF000000)
val ArmoniaOnSurface               = Color(0xFFFFFFFF)
val ArmoniaSurfaceDim              = Color(0xFF000000)
val ArmoniaSurfaceBright           = Color(0xFF222222)
val ArmoniaSurfaceContainerLowest  = Color(0xFF000000)
val ArmoniaSurfaceContainerLow     = Color(0xFF0A0A0A)
val ArmoniaSurfaceContainer        = Color(0xFF111111)
val ArmoniaSurfaceContainerHigh    = Color(0xFF1A1A1A)
val ArmoniaSurfaceContainerHighest = Color(0xFF242424)

val ArmoniaOnSurfaceVariant = Color(0xFFFFFFFF)
val ArmoniaSurfaceVariant   = Color(0xFF1A1A1A)
val ArmoniaInverseSurface   = Color(0xFFFFFFFF)
val ArmoniaInverseOnSurface = Color(0xFF000000)

// â”€â”€ Outline â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
val ArmoniaOutline        = Color(0xFF4A4A4A)
val ArmoniaOutlineVariant = Color(0xFF262626)

// â”€â”€ Surface Tint â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
val ArmoniaSurfaceTint = Color(0xFFFFFFFF)

// â”€â”€ Backwards-compatibility aliases â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
val ArmoniaSaffron        = Color(0xFFFFFFFF)
val ArmoniaSaffronDim     = Color(0xFFFFFFFF)
val ArmoniaEmerald        = Color(0xFFFFFFFF)
val ArmoniaEmeraldDim     = Color(0xFFFFFFFF)
val ArmoniaCrimson        = NothingRed
val ArmoniaCanvas         = ArmoniaSurfaceContainerLowest
val ArmoniaSurface1       = ArmoniaSurfaceContainerLow
val ArmoniaSurface2       = ArmoniaSurfaceContainer
val ArmoniaSurfaceHighlight = ArmoniaSurfaceContainerHigh
val ArmoniaTextHigh       = Color(0xFFFFFFFF)
val ArmoniaTextMedium     = Color(0xFFFFFFFF)
val AccentRed            = NothingRed

// â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
// Color Schemes â€” Strictly Pure Black & White Nothing OS
// â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

private val DarkColors = darkColorScheme(
    primary                = ArmoniaPrimary,
    onPrimary              = ArmoniaOnPrimary,
    primaryContainer       = ArmoniaPrimaryContainer,
    onPrimaryContainer     = ArmoniaOnPrimaryContainer,
    inversePrimary         = ArmoniaInversePrimary,
    secondary              = ArmoniaSecondary,
    onSecondary            = ArmoniaOnSecondary,
    secondaryContainer     = ArmoniaSecondaryContainer,
    onSecondaryContainer   = ArmoniaOnSecondaryContainer,
    tertiary               = ArmoniaTertiary,
    onTertiary             = ArmoniaOnTertiary,
    tertiaryContainer      = ArmoniaTertiaryContainer,
    onTertiaryContainer    = ArmoniaOnTertiaryContainer,
    error                  = ArmoniaError,
    onError                = ArmoniaOnError,
    errorContainer         = ArmoniaErrorContainer,
    onErrorContainer       = ArmoniaOnErrorContainer,
    background             = ArmoniaBackground,
    onBackground           = ArmoniaOnBackground,
    surface                = ArmoniaSurface,
    onSurface              = ArmoniaOnSurface,
    surfaceVariant         = ArmoniaSurfaceVariant,
    onSurfaceVariant       = ArmoniaOnSurfaceVariant,
    inverseSurface         = ArmoniaInverseSurface,
    inverseOnSurface       = ArmoniaInverseOnSurface,
    outline                = ArmoniaOutline,
    outlineVariant         = ArmoniaOutlineVariant,
    surfaceTint            = ArmoniaSurfaceTint,
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF191919),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8E8E8),
    onPrimaryContainer = Color(0xFF171717),
    inversePrimary = Color(0xFFD2D2D2),
    secondary = Color(0xFF424242),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6E6E6),
    onSecondaryContainer = Color(0xFF1B1B1B),
    tertiary = NothingRed,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE4E5),
    onTertiaryContainer = Color(0xFF5B1015),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF7F7F7),
    onBackground = Color(0xFF171717),
    surface = Color(0xFFFCFCFC),
    onSurface = Color(0xFF171717),
    surfaceVariant = Color(0xFFECECEC),
    onSurfaceVariant = Color(0xFF505050),
    inverseSurface = Color(0xFF2D2D2D),
    inverseOnSurface = Color(0xFFF5F5F5),
    outline = Color(0xFF767676),
    outlineVariant = Color(0xFFD2D2D2),
    surfaceTint = Color(0xFF191919),
)

// â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
// Typography â€” Nothing OS (Ndot55 + NType82 + NType82Mono)
// â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular,  FontWeight.W400),
    Font(R.font.plus_jakarta_sans_medium,   FontWeight.W500),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.W600),
    Font(R.font.plus_jakarta_sans_bold,     FontWeight.W700),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.W800),
)

val SFProDisplay = FontFamily(
    Font(R.font.sf_pro_display_regular,  FontWeight.W400),
    Font(R.font.sf_pro_display_medium,   FontWeight.W500),
    Font(R.font.sf_pro_display_semibold, FontWeight.W600),
    Font(R.font.sf_pro_display_bold,     FontWeight.W700),
    Font(R.font.sf_pro_display_heavy,    FontWeight.W800),
)

private val ArmoniaPlatformStyle = PlatformTextStyle(includeFontPadding = false)
private val ArmoniaLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.Both,
)

val CondensedFontFamily = FontFamily(Typeface.create("sans-serif-condensed", Typeface.NORMAL))
val CasualFontFamily = FontFamily(Typeface.create("casual", Typeface.NORMAL))

fun createArmoniaTypography(fontFamily: FontFamily, isBold: Boolean = false): Typography {
    fun style(
        fontWeight: FontWeight,
        fontSize: androidx.compose.ui.unit.TextUnit,
        lineHeight: androidx.compose.ui.unit.TextUnit,
        letterSpacing: androidx.compose.ui.unit.TextUnit,
    ) = TextStyle(
        fontFamily = fontFamily,
        fontWeight = if (isBold) {
            when (fontWeight) {
                FontWeight.W400 -> FontWeight.W600
                FontWeight.W500 -> FontWeight.W700
                FontWeight.W600 -> FontWeight.W700
                FontWeight.W700 -> FontWeight.W800
                FontWeight.W800 -> FontWeight.W900
                else -> FontWeight.Bold
            }
        } else fontWeight,
        fontSize = fontSize,
        lineHeight = lineHeight,
        letterSpacing = letterSpacing,
        platformStyle = ArmoniaPlatformStyle,
        lineHeightStyle = ArmoniaLineHeightStyle,
    )

    return Typography(
        displayLarge  = style(FontWeight.W800, 30.sp, 36.sp, (-0.6).sp),
        displayMedium = style(FontWeight.W800, 26.sp, 32.sp, (-0.5).sp),
        displaySmall  = style(FontWeight.W700, 22.sp, 28.sp, (-0.3).sp),
        headlineLarge = style(FontWeight.W700, 26.sp, 32.sp, (-0.4).sp),
        headlineMedium = style(FontWeight.W700, 20.sp, 26.sp, (-0.2).sp),
        headlineSmall = style(FontWeight.W600, 17.sp, 22.sp, (-0.1).sp),
        titleLarge    = style(FontWeight.W700, 18.sp, 24.sp, (-0.1).sp),
        titleMedium   = style(FontWeight.W600, 15.sp, 20.sp, 0.sp),
        titleSmall    = style(FontWeight.W600, 13.sp, 18.sp, 0.sp),
        bodyLarge     = style(FontWeight.W400, 16.sp, 24.sp, 0.sp),
        bodyMedium    = style(FontWeight.W400, 14.sp, 20.sp, 0.1.sp),
        bodySmall     = style(FontWeight.W400, 12.sp, 16.sp, 0.2.sp),
        labelLarge    = style(FontWeight.W600, 14.sp, 18.sp, 0.1.sp),
        labelMedium   = style(FontWeight.W600, 12.sp, 16.sp, 0.2.sp),
        labelSmall    = style(FontWeight.W700, 10.sp, 12.sp, 0.5.sp),
    )
}

val PoppinsFontFamily = FontFamily(
    Font(R.font.poppins_regular, FontWeight.W400),
    Font(R.font.poppins_bold, FontWeight.W700),
)
val InterFontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.W400),
    Font(R.font.inter_bold, FontWeight.W700),
)
val MontserratFontFamily = FontFamily(
    Font(R.font.montserrat_regular, FontWeight.W400),
    Font(R.font.montserrat_bold, FontWeight.W700),
)
val OutfitFontFamily = FontFamily(
    Font(R.font.outfit_regular, FontWeight.W400),
    Font(R.font.outfit_bold, FontWeight.W700),
)
val OpenSansFontFamily = FontFamily(
    Font(R.font.opensans_regular, FontWeight.W400),
    Font(R.font.opensans_bold, FontWeight.W700),
)
val LatoFontFamily = FontFamily(
    Font(R.font.lato_regular, FontWeight.W400),
    Font(R.font.lato_bold, FontWeight.W700),
)
val OswaldFontFamily = FontFamily(
    Font(R.font.oswald_regular, FontWeight.W400),
    Font(R.font.oswald_bold, FontWeight.W700),
)
val RalewayFontFamily = FontFamily(
    Font(R.font.raleway_regular, FontWeight.W400),
    Font(R.font.raleway_bold, FontWeight.W700),
)
val NunitoFontFamily = FontFamily(
    Font(R.font.nunito_regular, FontWeight.W400),
    Font(R.font.nunito_bold, FontWeight.W700),
)
val PlayfairFontFamily = FontFamily(
    Font(R.font.playfair_regular, FontWeight.W400),
    Font(R.font.playfair_bold, FontWeight.W700),
)
val TelmaFontFamily = FontFamily(
    Font(R.font.telma_regular, FontWeight.W400),
    Font(R.font.telma_medium, FontWeight.W500),
    Font(R.font.telma_bold, FontWeight.W700),
)

val SFProTypography = createArmoniaTypography(SFProDisplay)
val JakartaTypography = createArmoniaTypography(PlusJakartaSans)
val SystemTypography = createArmoniaTypography(FontFamily.Default)
val CondensedTypography = createArmoniaTypography(CondensedFontFamily)
val SerifTypography = createArmoniaTypography(FontFamily.Serif)
val MonospaceTypography = createArmoniaTypography(FontFamily.Monospace)
val CasualTypography = createArmoniaTypography(CasualFontFamily)
val CursiveTypography = createArmoniaTypography(FontFamily.Cursive)

val ArmoniaTypography = SystemTypography


// â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
// Theme Composable
// â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

@Composable
fun ArmoniaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val uiStyle = AppSettings.uiDesignStyle.collectAsStateWithLifecycle().value
    val accentInt = AppSettings.accentColor.collectAsStateWithLifecycle().value
    val dynamicTheme = AppSettings.dynamicTheme.collectAsStateWithLifecycle().value
    val fontStyle = AppSettings.fontStyle.collectAsStateWithLifecycle().value
    val boldText = AppSettings.boldText.collectAsStateWithLifecycle().value
    val customFontPath = AppSettings.customFontPath.collectAsStateWithLifecycle().value
    val context = androidx.compose.ui.platform.LocalContext.current

    val currentTypography = androidx.compose.runtime.remember(fontStyle, boldText, customFontPath) {
        when (fontStyle) {
            AppFontStyle.SF_PRO -> createArmoniaTypography(SFProDisplay, isBold = boldText)
            AppFontStyle.JAKARTA -> createArmoniaTypography(PlusJakartaSans, isBold = boldText)
            AppFontStyle.TELMA -> createArmoniaTypography(TelmaFontFamily, isBold = boldText)
            AppFontStyle.POPPINS -> createArmoniaTypography(PoppinsFontFamily, isBold = boldText)
            AppFontStyle.INTER -> createArmoniaTypography(InterFontFamily, isBold = boldText)
            AppFontStyle.MONTSERRAT -> createArmoniaTypography(MontserratFontFamily, isBold = boldText)
            AppFontStyle.OUTFIT -> createArmoniaTypography(OutfitFontFamily, isBold = boldText)
            AppFontStyle.OPEN_SANS -> createArmoniaTypography(OpenSansFontFamily, isBold = boldText)
            AppFontStyle.LATO -> createArmoniaTypography(LatoFontFamily, isBold = boldText)
            AppFontStyle.OSWALD -> createArmoniaTypography(OswaldFontFamily, isBold = boldText)
            AppFontStyle.RALEWAY -> createArmoniaTypography(RalewayFontFamily, isBold = boldText)
            AppFontStyle.NUNITO -> createArmoniaTypography(NunitoFontFamily, isBold = boldText)
            AppFontStyle.PLAYFAIR -> createArmoniaTypography(PlayfairFontFamily, isBold = boldText)
            AppFontStyle.SYSTEM -> createArmoniaTypography(FontFamily.Default, isBold = boldText)
            AppFontStyle.CONDENSED -> createArmoniaTypography(CondensedFontFamily, isBold = boldText)
            AppFontStyle.SERIF -> createArmoniaTypography(FontFamily.Serif, isBold = boldText)
            AppFontStyle.MONOSPACE -> createArmoniaTypography(FontFamily.Monospace, isBold = boldText)
            AppFontStyle.CASUAL -> createArmoniaTypography(CasualFontFamily, isBold = boldText)
            AppFontStyle.CURSIVE -> createArmoniaTypography(FontFamily.Cursive, isBold = boldText)
            AppFontStyle.CUSTOM -> {
                val custom = runCatching {
                    val file = java.io.File(customFontPath)
                    if (file.exists() && file.length() > 0) {
                        FontFamily(Typeface.createFromFile(file))
                    } else null
                }.getOrNull() ?: FontFamily.Default
                createArmoniaTypography(custom, isBold = boldText)
            }
        }
    }

    val baseColorScheme = if (
        dynamicTheme && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
    ) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else if (darkTheme) {
        DarkColors
    } else {
        LightColors
    }
    val accent = accentInt?.let(::Color) ?: Color(0xFF1DB954)
    val colorScheme = baseColorScheme.copy(
        primary = accent,
        onPrimary = if (accent.luminance() > 0.5f) Color.Black else Color.White,
    )

    androidx.compose.runtime.CompositionLocalProvider(
        LocalUiDesignStyle provides uiStyle,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography  = currentTypography,
            content     = content,
        )
    }
}

/**
 * Draws the status and navigation bar glyphs dark or light.
 *
 * `enableEdgeToEdge()` decides this from the *system* dark-mode setting, which
 * is the wrong input the moment the in-app theme disagrees with it: Light theme
 * on a phone in dark mode left white icons on a white bar, invisible. The bars
 * have to follow the theme the app is actually painting â€” with one exception,
 * the player, which is dark artwork regardless and so always wants light
 * glyphs. Hence a parameter rather than reading the theme here.
 */
@Composable
fun SystemBarIcons(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val window = (view.context as? Activity)?.window ?: return
    SideEffect {
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars    = dark
            isAppearanceLightNavigationBars = dark
        }
    }
}


