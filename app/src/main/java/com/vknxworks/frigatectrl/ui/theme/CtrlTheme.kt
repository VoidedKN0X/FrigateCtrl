package com.vknxworks.frigatectrl.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.vknxworks.frigatectrl.R

// "Ctrl / Signal": the look every Ctrl app shares. Follows the phone's dark / light setting, one accent,
// the system font for text and JetBrains Mono for numbers, labels and the wordmark. JetBrains Mono is bundled
// (SIL OFL 1.1, see assets/licenses), nothing is downloaded.

/** Every colour of one mode (Signal Dark or Signal Light). */
@Immutable
data class CtrlPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val raised: Color,
    /** Card borders. */
    val outline: Color,
    /** Borders on buttons, the avatar and other controls. */
    val controlOutline: Color,
    val divider: Color,
    val text: Color,
    val muted: Color,
    /** Disabled and stopped states. */
    val inactive: Color,
    /** The accent used for text and icons on the background (the fill colour is [CtrlColors.Accent]). */
    val accentText: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val switchTrackOff: Color,
    val switchKnobOff: Color,
    val progressTrack: Color,
    val progressFill: Color,
    val pinEmpty: Color,
)

/**
 * Colour tokens. [Accent] is the one accent fill for the whole app: change it here to recolour everything.
 * The other tokens read the current mode's [CtrlPalette] ([Dark] or [Light]), chosen by [FrigateTheme]
 * from the phone's dark-theme setting, so they work in composables, modifiers and draw code alike.
 */
object CtrlColors {
    /** Accent fill: hero cards, primary buttons, the selected tab, switch tracks, PIN dots. Same in both modes. */
    val Accent get() = PulseAccent.fill(Color(0xFFF472B6))
    /** Content on the accent fill. */
    val OnAccent = Color(0xFF000000)

    /** The app's own colour: the seed of every tone when wallpaper colours are off or unavailable. */
    private val TonalSeed = Color(0xFFF472B6)

    /** Ctrl Tonal: the palettes below with their tones from the wallpaper (or [TonalSeed]). */
    val Dark: CtrlPalette get() = BaseDark.withTonal(PulseAccent.tonal(TonalSeed, true))

    val Light: CtrlPalette get() = BaseLight.withTonal(PulseAccent.tonal(TonalSeed, false))

    private val BaseDark get() = CtrlPalette(
        isDark = true,
        background = Color(0xFF000000),
        surface = Color(0xFF111215),
        raised = Color(0xFF1A1B1F),
        outline = Color(0xFF111215),
        controlOutline = Color(0xFF1F2025),
        divider = Color(0xFF1C1D22),
        text = Color(0xFFF4F5F7),
        muted = Color(0xFF8E929B),
        inactive = Color(0xFF7A7E87),
        accentText = Accent,
        error = Color(0xFFFB7185),
        onError = Color(0xFF000000),
        errorContainer = Color(0xFF2A1517),
        switchTrackOff = Color(0xFF26272D),
        switchKnobOff = Color(0xFF7A7E87),
        progressTrack = Color(0xFF1F2025),
        progressFill = Color(0xFFF4F5F7),
        pinEmpty = Color(0xFF2E2F35),
    )

    private val BaseLight get() = CtrlPalette(
        isDark = false,
        background = Color(0xFFF3F4F7),
        surface = Color(0xFFFFFFFF),
        raised = Color(0xFFE9EBEF),
        outline = Color(0xFFFFFFFF),
        controlOutline = Color(0xFFD9DCE2),
        divider = Color(0xFFECEEF1),
        text = Color(0xFF111216),
        muted = Color(0xFF5E626C),
        inactive = Color(0xFF747882),
        // The fill accent is too pale for text on white.
        accentText = PulseAccent.ink(Color(0xFFBE185D)),
        error = Color(0xFFD12B4A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFBE9E9),
        switchTrackOff = Color(0xFFDADDE3),
        switchKnobOff = Color(0xFF747882),
        progressTrack = Color(0xFFE3E6EA),
        progressFill = Color(0xFF111216),
        pinEmpty = Color(0xFFCDD1D8),
    )

    /** The current mode's palette; set by [FrigateTheme]. Snapshot state, so changes redraw everything. */
    var palette: CtrlPalette by mutableStateOf(Dark)
        internal set

    val Background: Color get() = palette.background
    val Surface: Color get() = palette.surface
    val Raised: Color get() = palette.raised
    val Outline: Color get() = palette.outline
    val ControlOutline: Color get() = palette.controlOutline
    val Divider: Color get() = palette.divider
    val Text: Color get() = palette.text
    val Muted: Color get() = palette.muted
    val Inactive: Color get() = palette.inactive
    /** Accent for text, icons, links and focused borders on the background. */
    val AccentText: Color get() = palette.accentText
    val Error: Color get() = palette.error
    val OnError: Color get() = palette.onError
    val ErrorContainer: Color get() = palette.errorContainer
    val SwitchTrackOff: Color get() = palette.switchTrackOff
    val SwitchKnobOff: Color get() = palette.switchKnobOff
    val ProgressTrack: Color get() = palette.progressTrack
    val ProgressFill: Color get() = palette.progressFill
    val PinEmpty: Color get() = palette.pinEmpty

    /** Video, camera pictures and the controls drawn over them stay dark in both modes. */
    val VideoScrim = Color(0xB808080A)
    val OnVideo = Color(0xFFF4F5F7)
    val VideoBackdrop = Color(0xFF000000)
}

/** The current palette, for components that prefer a CompositionLocal. Provided by [FrigateTheme]. */
val LocalCtrlColors = staticCompositionLocalOf { CtrlColors.Dark }

/** The two typefaces: the system font and the bundled JetBrains Mono. */
object CtrlFonts {
    /** The phone's own system font (Roboto, or the manufacturer's): all UI text and headings. */
    val Grotesk: FontFamily = FontFamily.Default
    val Mono = FontFamily(
        Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
        Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
        Font(R.font.jetbrains_mono_semibold, FontWeight.SemiBold),
        Font(R.font.jetbrains_mono_semibold, FontWeight.Bold),
    )
}

/** Text styles outside the Material type scale. */
object CtrlType {
    /** Section labels: mono, 11 sp, wide tracking. Write the text in upper case. */
    val Label = TextStyle(fontFamily = CtrlFonts.Mono, fontSize = 11.sp, letterSpacing = 0.em, fontWeight = FontWeight.Normal)
    /** The "FRIGATE/CTRL" wordmark. */
    val Wordmark = TextStyle(fontFamily = CtrlFonts.Mono, fontSize = 13.sp, letterSpacing = 0.em, fontWeight = FontWeight.SemiBold)
    /** Small mono readouts (addresses, times, counts). */
    val Mono = TextStyle(fontFamily = CtrlFonts.Mono, fontSize = 12.sp, fontWeight = FontWeight.Normal)
    /** Giant hero numbers. */
    val HeroNumber = TextStyle(fontFamily = CtrlFonts.Grotesk, fontSize = 64.sp, letterSpacing = (-0.05).em, fontWeight = FontWeight.Bold, lineHeight = 60.sp)
}

private fun sans(size: Int, weight: FontWeight, tracking: Double = 0.0, line: Int? = null) = TextStyle(
    fontFamily = CtrlFonts.Grotesk,
    fontWeight = weight,
    fontSize = size.sp,
    letterSpacing = tracking.em,
    lineHeight = (line ?: (size * 1.3).toInt()).sp,
)

val CtrlTypography = Typography(
    displayLarge = sans(56, FontWeight.Bold, -0.04, 56),
    displayMedium = sans(44, FontWeight.Bold, -0.04, 46),
    displaySmall = sans(36, FontWeight.Bold, -0.035, 40),
    headlineLarge = sans(40, FontWeight.Bold, -0.035, 42),
    headlineMedium = sans(28, FontWeight.Bold, -0.03, 32),
    headlineSmall = sans(24, FontWeight.Bold, -0.02, 28),
    titleLarge = sans(20, FontWeight.SemiBold, -0.01),
    titleMedium = sans(18, FontWeight.SemiBold),
    titleSmall = sans(15, FontWeight.SemiBold),
    bodyLarge = sans(16, FontWeight.Normal),
    bodyMedium = sans(14, FontWeight.Normal),
    bodySmall = sans(12, FontWeight.Normal),
    labelLarge = sans(14, FontWeight.SemiBold),
    labelMedium = sans(12, FontWeight.Medium),
    labelSmall = TextStyle(fontFamily = CtrlFonts.Mono, fontSize = 11.sp, letterSpacing = 0.12.em, fontWeight = FontWeight.Medium, lineHeight = 14.sp),
)

/** Badges 10, controls 14–16, cards 22, hero cards, dialogs and sheets 26. */
val CtrlShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

object CtrlShape {
    val Card = RoundedCornerShape(22.dp)
    val Hero = RoundedCornerShape(26.dp)
    val Tile = RoundedCornerShape(18.dp)
    val Control = RoundedCornerShape(14.dp)
    val Button = RoundedCornerShape(18.dp)
    val Field = RoundedCornerShape(16.dp)
    val Badge = RoundedCornerShape(9.dp)
    val Dot = RoundedCornerShape(2.dp)
    val Sheet = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
}

/** Material 3 colours mapped onto a palette, so stock components pick them up too. */
fun ctrlColorScheme(p: CtrlPalette): ColorScheme {
    // Stock components mostly use primary for text and indicators: the readable accent in light mode.
    val primary = if (p.isDark) CtrlColors.Accent else p.accentText
    val onPrimary = if (p.isDark) CtrlColors.OnAccent else Color.White
    val base = if (p.isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = CtrlColors.Accent,
        onPrimaryContainer = CtrlColors.OnAccent,
        inversePrimary = CtrlColors.Accent,
        secondary = p.text,
        onSecondary = p.background,
        secondaryContainer = p.raised,
        onSecondaryContainer = p.text,
        tertiary = p.accentText,
        onTertiary = onPrimary,
        tertiaryContainer = p.raised,
        onTertiaryContainer = p.text,
        background = p.background,
        onBackground = p.text,
        surface = p.surface,
        onSurface = p.text,
        surfaceVariant = p.raised,
        onSurfaceVariant = p.muted,
        surfaceTint = Color.Transparent,
        surfaceBright = p.raised,
        surfaceDim = p.background,
        surfaceContainerLowest = p.background,
        surfaceContainerLow = p.surface,
        surfaceContainer = p.surface,
        surfaceContainerHigh = p.raised,
        surfaceContainerHighest = p.raised,
        inverseSurface = p.text,
        inverseOnSurface = p.background,
        outline = p.controlOutline,
        outlineVariant = p.outline,
        error = p.error,
        onError = p.onError,
        errorContainer = p.errorContainer,
        onErrorContainer = p.error,
        scrim = Color.Black,
    )
}

/** Ctrl Tonal: a palette with its backgrounds, text, accent text and controls taken from [t]. */
private fun CtrlPalette.withTonal(t: Tonal) = copy(
    background = t.background,
    surface = t.surface,
    raised = t.raised,
    outline = t.raised,
    controlOutline = t.highest,
    divider = t.raised,
    text = t.text,
    muted = t.muted,
    accentText = t.primary,
    switchTrackOff = t.highest,
    progressTrack = t.raised,
    pinEmpty = t.highest,
)
