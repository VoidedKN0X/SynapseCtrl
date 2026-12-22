package com.vknxworks.synapsectrl.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.vknxworks.synapsectrl.R

/** One Ctrl / Signal palette: [CtrlColors.Dark] ("Signal") or [CtrlColors.Light] ("Signal Light"). */
@Immutable
data class CtrlPalette(
    val isDark: Boolean,
    val background: Color,
    /** Cards, sheets, dialogs. */
    val surface: Color,
    val raised: Color,
    /** Card borders. */
    val outline: Color,
    /** Borders of controls (avatar, buttons, text fields, the tab bar). */
    val controlOutline: Color,
    val divider: Color,
    val text: Color,
    val muted: Color,
    /** Disabled and stopped states. */
    val disabled: Color,
    /** The accent as text or an icon on this background (the fill is always [CtrlColors.Accent]). */
    val accentText: Color,
    val error: Color,
    val onError: Color,
    val warn: Color,
    /** Progress bar track and fill. */
    val track: Color,
    val trackFill: Color,
    val switchOffTrack: Color,
    val switchOffKnob: Color,
    val pinEmpty: Color,
    /** Bluish highlight for hosts-style rules and rewrites. */
    val info: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
)

/** The palette of the current theme (dark or light, following the device). */
val LocalCtrlColors = staticCompositionLocalOf { CtrlColors.Dark }

/**
 * Ctrl / Signal: the shared look of the Ctrl series, dark or light following the device. The accent is
 * defined once here: [Accent] is the fill (hero card, main buttons, the selected tab, switches, PIN cells)
 * with [OnAccent] on top, in both themes; [AccentText] is the accent as text or icon, darker in light mode.
 * Everything else reads the current palette from [LocalCtrlColors].
 */
object CtrlColors {
    /** The one accent colour. */
    val Accent get() = PulseAccent.fill(Color(0xFF2DD4BF))
    /** Text and icons on top of the accent, in both themes. */
    val OnAccent = Color(0xFF000000)
    /** The accent as text or icons on light backgrounds (#B48CFF is too pale on white). */
    private val AccentInk get() = PulseAccent.ink(Color(0xFF0F766E))

    /** The app's own colour: the seed of every tone when wallpaper colours are off or unavailable. */
    private val TonalSeed = Color(0xFF2DD4BF)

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
        disabled = Color(0xFF7A7E87),
        accentText = Accent,
        error = Color(0xFFFB7185),
        onError = Color(0xFF000000),
        warn = Color(0xFFF2C94C),
        track = Color(0xFF1F2025),
        trackFill = Color(0xFFF4F5F7),
        switchOffTrack = Color(0xFF26272D),
        switchOffKnob = Color(0xFF7A7E87),
        pinEmpty = Color(0xFF2E2F35),
        info = Color(0xFF8FC8FF),
        errorContainer = Color(0xFF2A1416),
        onErrorContainer = Color(0xFFFFC9C9),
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
        disabled = Color(0xFF747882),
        accentText = AccentInk,
        error = Color(0xFFD12B4A),
        onError = Color(0xFFFFFFFF),
        warn = Color(0xFF9A6700),
        track = Color(0xFFE3E6EA),
        trackFill = Color(0xFF111216),
        switchOffTrack = Color(0xFFDADDE3),
        switchOffKnob = Color(0xFF747882),
        pinEmpty = Color(0xFFCDD1D8),
        info = Color(0xFF1F63B0),
        errorContainer = Color(0xFFFCE4E4),
        onErrorContainer = Color(0xFF6B1010),
    )

    val current: CtrlPalette @Composable @ReadOnlyComposable get() = LocalCtrlColors.current

    val AccentText: Color @Composable @ReadOnlyComposable get() = current.accentText
    val Background: Color @Composable @ReadOnlyComposable get() = current.background
    val Surface: Color @Composable @ReadOnlyComposable get() = current.surface
    val Raised: Color @Composable @ReadOnlyComposable get() = current.raised
    val Outline: Color @Composable @ReadOnlyComposable get() = current.outline
    val ControlOutline: Color @Composable @ReadOnlyComposable get() = current.controlOutline
    val Divider: Color @Composable @ReadOnlyComposable get() = current.divider
    val Text: Color @Composable @ReadOnlyComposable get() = current.text
    val Muted: Color @Composable @ReadOnlyComposable get() = current.muted
    val Disabled: Color @Composable @ReadOnlyComposable get() = current.disabled
    val Error: Color @Composable @ReadOnlyComposable get() = current.error
    val Warn: Color @Composable @ReadOnlyComposable get() = current.warn
    val Track: Color @Composable @ReadOnlyComposable get() = current.track
    val TrackFill: Color @Composable @ReadOnlyComposable get() = current.trackFill
    val SwitchOff: Color @Composable @ReadOnlyComposable get() = current.switchOffTrack
    val SwitchOffKnob: Color @Composable @ReadOnlyComposable get() = current.switchOffKnob
    val PinEmpty: Color @Composable @ReadOnlyComposable get() = current.pinEmpty
}

/** Corner radii of the series. */
object CtrlShapes {
    val Card = RoundedCornerShape(22.dp)
    val Hero = RoundedCornerShape(30.dp)
    val Control = RoundedCornerShape(16.dp)
    val Avatar = RoundedCornerShape(percent = 50)
    val Badge = RoundedCornerShape(10.dp)
    val Dot = RoundedCornerShape(percent = 50)
}

private fun scheme(p: CtrlPalette): ColorScheme {
    // Material's primary is used for text-like accents (text buttons, radio buttons, spinners, the time
    // picker), so it is the accent text colour; the Ctrl components fill with CtrlColors.Accent themselves.
    val primary = p.accentText
    val onPrimary = if (p.isDark) CtrlColors.OnAccent else Color.White
    return (if (p.isDark) darkColorScheme() else lightColorScheme()).copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = CtrlColors.Accent,
        onPrimaryContainer = CtrlColors.OnAccent,
        // Snackbar actions sit on the inverse surface: the dark theme's inverse is light, so it needs the deep accent.
        inversePrimary = if (p.isDark) CtrlColors.Light.accentText else CtrlColors.Accent,
        secondary = p.text,
        onSecondary = p.background,
        secondaryContainer = p.raised,
        onSecondaryContainer = p.text,
        tertiary = p.info,
        onTertiary = p.background,
        tertiaryContainer = p.raised,
        onTertiaryContainer = p.text,
        background = p.background,
        onBackground = p.text,
        surface = p.background,
        onSurface = p.text,
        surfaceVariant = p.raised,
        onSurfaceVariant = p.muted,
        surfaceTint = Color.Transparent,
        surfaceBright = p.surface,
        surfaceDim = p.background,
        surfaceContainerLowest = p.background,
        surfaceContainerLow = p.surface,
        surfaceContainer = p.surface,
        surfaceContainerHigh = p.surface,
        surfaceContainerHighest = p.raised,
        inverseSurface = p.text,
        inverseOnSurface = p.background,
        outline = p.controlOutline,
        outlineVariant = p.divider,
        error = p.error,
        onError = p.onError,
        errorContainer = p.errorContainer,
        onErrorContainer = p.onErrorContainer,
        scrim = Color.Black,
    )
}

private val DarkScheme get() = scheme(CtrlColors.Dark)
private val LightScheme get() = scheme(CtrlColors.Light)

/** The phone's own system font (Roboto, or the manufacturer's): all UI text and headings. */
val SystemSans: FontFamily = FontFamily.Default

/** The phone's own monospace font: only for code-like text (addresses, rules, IDs). No fonts are bundled. */
val JetBrainsMono: FontFamily = FontFamily.Monospace

private fun style(size: Int, line: Int, weight: Int, tracking: Double = 0.0) = TextStyle(
    fontFamily = SystemSans,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = FontWeight(weight),
    letterSpacing = tracking.em,
)

private val AppTypography = Typography(
    displayLarge = style(56, 54, 700, -0.04),
    displayMedium = style(48, 48, 700, -0.04),
    displaySmall = style(36, 40, 700, -0.035),
    headlineLarge = style(40, 42, 700, -0.035),
    headlineMedium = style(28, 32, 700, -0.025),
    headlineSmall = style(24, 28, 700, -0.02),
    titleLarge = style(20, 26, 600, -0.01),
    titleMedium = style(18, 24, 600),
    titleSmall = style(15, 20, 600),
    bodyLarge = style(16, 22, 400),
    bodyMedium = style(14, 20, 400),
    bodySmall = style(12, 17, 400),
    labelLarge = style(14, 20, 600),
    labelMedium = style(12, 16, 500),
    labelSmall = style(11, 14, 500, 0.02),
)

/** The mono styles that Material's type scale has no slot for. */
object CtrlType {
    /** Section headers: JetBrains Mono 11sp, upper case, wide tracking, muted. */
    val Label = TextStyle(fontFamily = SystemSans, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.em)
    /** The "AD/CTRL" wordmark. */
    val Wordmark = TextStyle(fontFamily = SystemSans, fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.em)
    /** Small data readouts: times, IDs, counts in lists. */
    val Data = TextStyle(fontFamily = SystemSans, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal)
    /** Trailing status words in lists. */
    val Status = TextStyle(fontFamily = SystemSans, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.em)
    /** Big numbers in the hero card. */
    val Hero = TextStyle(fontFamily = SystemSans, fontSize = 64.sp, lineHeight = 60.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.05).em)
    /** Numbers in the metric cards. */
    val Metric = TextStyle(fontFamily = SystemSans, fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.03).em)
    /** PIN pad digits. */
    val Key = TextStyle(fontFamily = SystemSans, fontSize = 26.sp, lineHeight = 30.sp, fontWeight = FontWeight.Medium)
}

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(9.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

/** Horizontal page margin used everywhere. */
val Gutter = 20.dp

/**
 * Ctrl / Signal follows the device: dark when the phone is in dark mode, light otherwise. There is no
 * theme choice in the app and no wallpaper (dynamic) colours.
 */
@Composable
fun SynapseCtrlTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val pulseContext = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.remember(pulseContext.resources.configuration) { PulseAccent.load(pulseContext); 0 }
    val palette = if (dark) CtrlColors.Dark else CtrlColors.Light
    CompositionLocalProvider(LocalCtrlColors provides palette) {
        MaterialTheme(colorScheme = if (dark) DarkScheme else LightScheme, typography = AppTypography, shapes = AppShapes, content = { NoKeyboardLearning(content) })
    }
}

/** Health colours for status icons, dots and the attention list, for the current theme. */
object Health {
    val ok: Color @Composable @ReadOnlyComposable get() = CtrlColors.AccentText
    val warn: Color @Composable @ReadOnlyComposable get() = CtrlColors.Warn
    val critical: Color @Composable @ReadOnlyComposable get() = CtrlColors.Error
    val idle: Color @Composable @ReadOnlyComposable get() = CtrlColors.Disabled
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
    track = t.raised,
    trackFill = t.primary,
    switchOffTrack = t.highest,
    switchOffKnob = t.muted,
    pinEmpty = t.highest,
)

/**
 * Asks the keyboard not to learn from anything typed in the app (EditorInfo's "no personalised learning" flag on
 * every text field): what you type here don't come back later as suggestions in
 * other apps and aren't synced by the keyboard's maker. Words the keyboard already knows are still suggested.
 * It is a request: a keyboard can ignore it.
 */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
private fun NoKeyboardLearning(content: @Composable () -> Unit) {
    androidx.compose.ui.platform.InterceptPlatformTextInput(
        interceptor = { request, next ->
            next.startInputMethod(
                androidx.compose.ui.platform.PlatformTextInputMethodRequest { info ->
                    request.createInputConnection(info).also {
                        info.imeOptions = info.imeOptions or android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
                    }
                },
            )
        },
        content = content,
    )
}
