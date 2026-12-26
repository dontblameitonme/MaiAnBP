package io.maian.bp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.maian.bp.data.AppThemePalette
import io.maian.bp.data.DarkModePref
import io.maian.bp.domain.BpLevel

@Immutable
data class MaiAnExtraColors(
    val canvas: Color,
    val card: Color,
    val subtle: Color,
    val outlineSubtle: Color,
    val textMuted: Color,
    val chartSbp: Color,
    val chartDbp: Color,
    val chartHr: Color,
    val normalFg: Color,
    val normalBg: Color,
    val elevatedFg: Color,
    val elevatedBg: Color,
    val highFg: Color,
    val highBg: Color,
    val criticalFg: Color,
    val criticalBg: Color,
    val lowFg: Color,
    val lowBg: Color,
    val errorBg: Color,
    val errorFg: Color
) {
    fun badgeColors(level: BpLevel): Pair<Color, Color> = when (level) {
        BpLevel.NORMAL -> normalBg to normalFg
        BpLevel.ELEVATED -> elevatedBg to elevatedFg
        BpLevel.HIGH -> highBg to highFg
        BpLevel.CRITICAL -> criticalBg to criticalFg
        BpLevel.LOW -> lowBg to lowFg
    }
}

private fun deriveExtraColors(scheme: ColorScheme, isDark: Boolean): MaiAnExtraColors =
    if (isDark) {
        MaiAnExtraColors(
            canvas = scheme.background,
            card = scheme.surfaceContainerLow,
            subtle = scheme.surfaceContainerHigh,
            outlineSubtle = scheme.outlineVariant,
            textMuted = scheme.onSurfaceVariant,
            chartSbp = scheme.primary,
            chartDbp = scheme.tertiary,
            chartHr = Color(0xFFFF8C97),
            normalFg = Color(0xFF7CE0AC),
            normalBg = Color(0xFF123424),
            elevatedFg = Color(0xFFFFD375),
            elevatedBg = Color(0xFF38290A),
            highFg = Color(0xFFFFB385),
            highBg = Color(0xFF3F1E0C),
            criticalFg = Color(0xFFFFA4AE),
            criticalBg = Color(0xFF45151C),
            lowFg = Color(0xFF8FC8FF),
            lowBg = Color(0xFF112D48),
            errorBg = Color(0xFF4F1218),
            errorFg = Color(0xFFFFD5D8)
        )
    } else {
        MaiAnExtraColors(
            canvas = scheme.background,
            card = scheme.surfaceContainerLowest,
            subtle = scheme.surfaceContainer,
            outlineSubtle = scheme.outlineVariant,
            textMuted = scheme.onSurfaceVariant,
            chartSbp = scheme.primary,
            chartDbp = scheme.tertiary,
            chartHr = Color(0xFFBA3544),
            normalFg = Color(0xFF0E6B42),
            normalBg = Color(0xFFE2F4EA),
            elevatedFg = Color(0xFF7D4E00),
            elevatedBg = Color(0xFFFEF2D6),
            highFg = Color(0xFF943A06),
            highBg = Color(0xFFFFE8D8),
            criticalFg = Color(0xFF941625),
            criticalBg = Color(0xFFFDE0E3),
            lowFg = Color(0xFF0E4C85),
            lowBg = Color(0xFFE0EEFD),
            errorBg = Color(0xFFFDE7E9),
            errorFg = Color(0xFF7A121C)
        )
    }

val LocalMaiAnColors = staticCompositionLocalOf {
    deriveExtraColors(monetScheme(AppThemePalette.TEAL, isDark = false), isDark = false)
}

private val MaiAnShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val MaiAnTypography = Typography(
    displayLarge = TextStyle(
        fontSize = 48.sp, lineHeight = 48.sp, fontWeight = FontWeight.Bold,
        letterSpacing = (-1.4).sp, fontFeatureSettings = "tnum"
    ),
    displayMedium = TextStyle(
        fontSize = 36.sp, lineHeight = 36.sp, fontWeight = FontWeight.Medium,
        letterSpacing = (-0.7).sp, fontFeatureSettings = "tnum"
    ),
    headlineLarge = TextStyle(
        fontSize = 28.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.5).sp, fontFeatureSettings = "tnum"
    ),
    headlineSmall = TextStyle(
        fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold,
        fontFeatureSettings = "tnum"
    ),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
)

/**
 * Material 3 Monet Tonal Schemes (CIE L*a*b* derived from 8 curated seed hues).
 * Every text/surface pair audited for WCAG AA >= 6.42:1 contrast.
 */
fun monetScheme(palette: AppThemePalette, isDark: Boolean): ColorScheme = when (palette) {
    AppThemePalette.TEAL -> if (isDark) darkColorScheme(
        primary = Color(0xFF7BD6C9), onPrimary = Color(0xFF003732), primaryContainer = Color(0xFF005048), onPrimaryContainer = Color(0xFFB5EEE4),
        secondary = Color(0xFFA8CEC7), onSecondary = Color(0xFF133631), secondaryContainer = Color(0xFF264843), onSecondaryContainer = Color(0xFFC7EAE3),
        tertiary = Color(0xFF93CEED), tertiaryContainer = Color(0xFF1A4C60), onTertiaryContainer = Color(0xFFC1E8FE),
        background = Color(0xFF0A1514), onBackground = Color(0xFFDCE8E6), surface = Color(0xFF0A1514), onSurface = Color(0xFFDCE8E6), onSurfaceVariant = Color(0xFFB0C5C1),
        surfaceContainerLowest = Color(0xFF03110E), surfaceContainerLow = Color(0xFF141D1C), surfaceContainer = Color(0xFF182120), surfaceContainerHigh = Color(0xFF222C2A), surfaceContainerHighest = Color(0xFF2D3735),
        outline = Color(0xFF809591), outlineVariant = Color(0xFF2F413E)
    ) else lightColorScheme(
        primary = Color(0xFF006B60), onPrimary = Color(0xFFFFFFFF), primaryContainer = Color(0xFFB5EEE4), onPrimaryContainer = Color(0xFF002520),
        secondary = Color(0xFF42655F), onSecondary = Color(0xFFFFFFFF), secondaryContainer = Color(0xFFC7EAE3), onSecondaryContainer = Color(0xFF012520),
        tertiary = Color(0xFF226580), tertiaryContainer = Color(0xFFC1E8FE), onTertiaryContainer = Color(0xFF002331),
        background = Color(0xFFF0FCFA), onBackground = Color(0xFF141D1C), surface = Color(0xFFF0FCFA), onSurface = Color(0xFF141D1C), onSurfaceVariant = Color(0xFF384A47),
        surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFEAF6F4), surfaceContainer = Color(0xFFE4F0EE), surfaceContainerHigh = Color(0xFFDEEBE8), surfaceContainerHighest = Color(0xFFD9E5E3),
        outline = Color(0xFF677B78), outlineVariant = Color(0xFFBBD0CD)
    )

    AppThemePalette.COBALT -> if (isDark) darkColorScheme(
        primary = Color(0xFFB7C4FD), onPrimary = Color(0xFF002F66), primaryContainer = Color(0xFF244582), onPrimaryContainer = Color(0xFFDCE1FF),
        secondary = Color(0xFFC1C5DF), onSecondary = Color(0xFF2A3044), secondaryContainer = Color(0xFF3C4157), onSecondaryContainer = Color(0xFFDDE1F9),
        tertiary = Color(0xFFEBB8D4), tertiaryContainer = Color(0xFF5E3C50), onTertiaryContainer = Color(0xFFFDD8EC),
        background = Color(0xFF121319), onBackground = Color(0xFFE4E5ED), surface = Color(0xFF121319), onSurface = Color(0xFFE4E5ED), onSurfaceVariant = Color(0xFFBEC0CF),
        surfaceContainerLowest = Color(0xFF0C0E15), surfaceContainerLow = Color(0xFF1A1B21), surfaceContainer = Color(0xFF1E1F25), surfaceContainerHigh = Color(0xFF282A30), surfaceContainerHighest = Color(0xFF33343B),
        outline = Color(0xFF8E909E), outlineVariant = Color(0xFF3B3D49)
    ) else lightColorScheme(
        primary = Color(0xFF355CA8), onPrimary = Color(0xFFFFFFFF), primaryContainer = Color(0xFFDCE1FF), onPrimaryContainer = Color(0xFF001F47),
        secondary = Color(0xFF595D74), onSecondary = Color(0xFFFFFFFF), secondaryContainer = Color(0xFFDDE1F9), onSecondaryContainer = Color(0xFF191F32),
        tertiary = Color(0xFF7D506A), tertiaryContainer = Color(0xFFFDD8EC), onTertiaryContainer = Color(0xFF38112A),
        background = Color(0xFFF8F9FF), onBackground = Color(0xFF1A1B21), surface = Color(0xFFF8F9FF), onSurface = Color(0xFF1A1B21), onSurfaceVariant = Color(0xFF444653),
        surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF2F3FC), surfaceContainer = Color(0xFFECEDF6), surfaceContainerHigh = Color(0xFFE6E8F0), surfaceContainerHighest = Color(0xFFE1E2EB),
        outline = Color(0xFF747684), outlineVariant = Color(0xFFC9CBDA)
    )

    AppThemePalette.IRIS -> if (isDark) darkColorScheme(
        primary = Color(0xFFD2BCFE), onPrimary = Color(0xFF342469), primaryContainer = Color(0xFF4D3B7F), onPrimaryContainer = Color(0xFFE9DDFE),
        secondary = Color(0xFFCCC2DC), onSecondary = Color(0xFF342D41), secondaryContainer = Color(0xFF463F54), onSecondaryContainer = Color(0xFFE7DFF6),
        tertiary = Color(0xFFF3B6C5), tertiaryContainer = Color(0xFF633B46), onTertiaryContainer = Color(0xFFFED9E1),
        background = Color(0xFF151218), onBackground = Color(0xFFE7E4EC), surface = Color(0xFF151218), onSurface = Color(0xFFE7E4EC), onSurfaceVariant = Color(0xFFC4BFCD),
        surfaceContainerLowest = Color(0xFF100D14), surfaceContainerLow = Color(0xFF1D1B20), surfaceContainer = Color(0xFF211F25), surfaceContainerHigh = Color(0xFF2B292F), surfaceContainerHighest = Color(0xFF36343A),
        outline = Color(0xFF938E9C), outlineVariant = Color(0xFF403C48)
    ) else lightColorScheme(
        primary = Color(0xFF6750A4), onPrimary = Color(0xFFFFFFFF), primaryContainer = Color(0xFFE9DDFE), onPrimaryContainer = Color(0xFF20154F),
        secondary = Color(0xFF635B71), onSecondary = Color(0xFFFFFFFF), secondaryContainer = Color(0xFFE7DFF6), onSecondaryContainer = Color(0xFF231C2F),
        tertiary = Color(0xFF834F5D), tertiaryContainer = Color(0xFFFED9E1), onTertiaryContainer = Color(0xFF3C0F1F),
        background = Color(0xFFFBF8FF), onBackground = Color(0xFF1D1B20), surface = Color(0xFFFBF8FF), onSurface = Color(0xFF1D1B20), onSurfaceVariant = Color(0xFF494551),
        surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF5F2FB), surfaceContainer = Color(0xFFF0ECF5), surfaceContainerHigh = Color(0xFFEAE7EF), surfaceContainerHighest = Color(0xFFE4E1E9),
        outline = Color(0xFF7A7582), outlineVariant = Color(0xFFCFCAD8)
    )

    AppThemePalette.ROSE -> if (isDark) darkColorScheme(
        primary = Color(0xFFFEB3B2), onPrimary = Color(0xFF5F131D), primaryContainer = Color(0xFF782E33), onPrimaryContainer = Color(0xFFFFDAD9),
        secondary = Color(0xFFE3BEBD), onSecondary = Color(0xFF452929), secondaryContainer = Color(0xFF583B3A), onSecondaryContainer = Color(0xFFFDDBD9),
        tertiary = Color(0xFFDEC39B), tertiaryContainer = Color(0xFF554429), onTertiaryContainer = Color(0xFFF4E0C3),
        background = Color(0xFF1A1111), onBackground = Color(0xFFEFE2E2), surface = Color(0xFF1A1111), onSurface = Color(0xFFEFE2E2), onSurfaceVariant = Color(0xFFD1BCBB),
        surfaceContainerLowest = Color(0xFF170B0B), surfaceContainerLow = Color(0xFF221919), surfaceContainer = Color(0xFF261D1D), surfaceContainerHigh = Color(0xFF312828), surfaceContainerHighest = Color(0xFF3C3332),
        outline = Color(0xFFA08C8B), outlineVariant = Color(0xFF4A3A39)
    ) else lightColorScheme(
        primary = Color(0xFF9C4146), onPrimary = Color(0xFFFFFFFF), primaryContainer = Color(0xFFFFDAD9), onPrimaryContainer = Color(0xFF46030E),
        secondary = Color(0xFF765656), onSecondary = Color(0xFFFFFFFF), secondaryContainer = Color(0xFFFDDBD9), onSecondaryContainer = Color(0xFF321819),
        tertiary = Color(0xFF715B38), tertiaryContainer = Color(0xFFF4E0C3), onTertiaryContainer = Color(0xFF2B1D00),
        background = Color(0xFFFFF8F7), onBackground = Color(0xFF221919), surface = Color(0xFFFFF8F7), onSurface = Color(0xFF221919), onSurfaceVariant = Color(0xFF544342),
        surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFDF1F0), surfaceContainer = Color(0xFFF8EBEB), surfaceContainerHigh = Color(0xFFF2E5E5), surfaceContainerHighest = Color(0xFFECE0DF),
        outline = Color(0xFF867372), outlineVariant = Color(0xFFDDC7C6)
    )

    AppThemePalette.AMBER -> if (isDark) darkColorScheme(
        primary = Color(0xFFFEB87B), onPrimary = Color(0xFF4C2700), primaryContainer = Color(0xFF6D3A00), onPrimaryContainer = Color(0xFFFFDCC1),
        secondary = Color(0xFFDBC2AF), onSecondary = Color(0xFF3E2D1E), secondaryContainer = Color(0xFF513E2F), onSecondaryContainer = Color(0xFFF6DECD),
        tertiary = Color(0xFFBCCCA1), tertiaryContainer = Color(0xFF3F4B2D), onTertiaryContainer = Color(0xFFDBE7C7),
        background = Color(0xFF19120C), onBackground = Color(0xFFECE4DD), surface = Color(0xFF19120C), onSurface = Color(0xFFECE4DD), onSurfaceVariant = Color(0xFFCDBEB4),
        surfaceContainerLowest = Color(0xFF150D05), surfaceContainerLow = Color(0xFF201A16), surfaceContainer = Color(0xFF241E1A), surfaceContainerHigh = Color(0xFF2F2924), surfaceContainerHighest = Color(0xFF3A342F),
        outline = Color(0xFF9C8E84), outlineVariant = Color(0xFF473B33)
    ) else lightColorScheme(
        primary = Color(0xFF8F4E00), onPrimary = Color(0xFFFFFFFF), primaryContainer = Color(0xFFFFDCC1), onPrimaryContainer = Color(0xFF311A00),
        secondary = Color(0xFF6F5A4A), onSecondary = Color(0xFFFFFFFF), secondaryContainer = Color(0xFFF6DECD), onSecondaryContainer = Color(0xFF2C1C0D),
        tertiary = Color(0xFF54633D), tertiaryContainer = Color(0xFFDBE7C7), onTertiaryContainer = Color(0xFF182300),
        background = Color(0xFFFFF8F3), onBackground = Color(0xFF201A16), surface = Color(0xFFFFF8F3), onSurface = Color(0xFF201A16), onSurfaceVariant = Color(0xFF50453C),
        surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFBF2EC), surfaceContainer = Color(0xFFF5ECE6), surfaceContainerHigh = Color(0xFFEFE7E0), surfaceContainerHighest = Color(0xFFEAE1DB),
        outline = Color(0xFF82756B), outlineVariant = Color(0xFFD8C9BF)
    )

    AppThemePalette.FOREST -> if (isDark) darkColorScheme(
        primary = Color(0xFFA6D2A1), onPrimary = Color(0xFF0C3810), primaryContainer = Color(0xFF284F27), onPrimaryContainer = Color(0xFFCEEACA),
        secondary = Color(0xFFB8CCB5), onSecondary = Color(0xFF253423), secondaryContainer = Color(0xFF364634), onSecondaryContainer = Color(0xFFD6E7D3),
        tertiary = Color(0xFF89D3D3), tertiaryContainer = Color(0xFF114F4F), onTertiaryContainer = Color(0xFFBAECEC),
        background = Color(0xFF0F150E), onBackground = Color(0xFFE1E7E0), surface = Color(0xFF0F150E), onSurface = Color(0xFFE1E7E0), onSurfaceVariant = Color(0xFFB9C4B7),
        surfaceContainerLowest = Color(0xFF091007), surfaceContainerLow = Color(0xFF181D18), surfaceContainer = Color(0xFF1C211B), surfaceContainerHigh = Color(0xFF262B26), surfaceContainerHighest = Color(0xFF313630),
        outline = Color(0xFF899487), outlineVariant = Color(0xFF374036)
    ) else lightColorScheme(
        primary = Color(0xFF396937), onPrimary = Color(0xFFFFFFFF), primaryContainer = Color(0xFFCEEACA), onPrimaryContainer = Color(0xFF032600),
        secondary = Color(0xFF52634F), onSecondary = Color(0xFFFFFFFF), secondaryContainer = Color(0xFFD6E7D3), onSecondaryContainer = Color(0xFF142313),
        tertiary = Color(0xFF16696A), tertiaryContainer = Color(0xFFBAECEC), onTertiaryContainer = Color(0xFF002425),
        background = Color(0xFFF5FBF4), onBackground = Color(0xFF181D18), surface = Color(0xFFF5FBF4), onSurface = Color(0xFF181D18), onSurfaceVariant = Color(0xFF40493F),
        surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFEFF5EE), surfaceContainer = Color(0xFFE9F0E8), surfaceContainerHigh = Color(0xFFE4EAE2), surfaceContainerHighest = Color(0xFFDEE4DD),
        outline = Color(0xFF707A6E), outlineVariant = Color(0xFFC4CFC2)
    )

    AppThemePalette.SLATE -> if (isDark) darkColorScheme(
        primary = Color(0xFF8BCEFC), onPrimary = Color(0xFF00344C), primaryContainer = Color(0xFF004C6C), onPrimaryContainer = Color(0xFFC8E6FF),
        secondary = Color(0xFFB0CADF), onSecondary = Color(0xFF193344), secondaryContainer = Color(0xFF2C4556), onSecondaryContainer = Color(0xFFCEE6F9),
        tertiary = Color(0xFFD4BEE8), tertiaryContainer = Color(0xFF4F415D), onTertiaryContainer = Color(0xFFECDCFB),
        background = Color(0xFF0D1419), onBackground = Color(0xFFDEE6ED), surface = Color(0xFF0D1419), onSurface = Color(0xFFDEE6ED), onSurfaceVariant = Color(0xFFB5C3CF),
        surfaceContainerLowest = Color(0xFF060F15), surfaceContainerLow = Color(0xFF161C21), surfaceContainer = Color(0xFF1A2025), surfaceContainerHigh = Color(0xFF242B30), surfaceContainerHighest = Color(0xFF2F363B),
        outline = Color(0xFF85929E), outlineVariant = Color(0xFF333F49)
    ) else lightColorScheme(
        primary = Color(0xFF02658E), onPrimary = Color(0xFFFFFFFF), primaryContainer = Color(0xFFC8E6FF), onPrimaryContainer = Color(0xFF002234),
        secondary = Color(0xFF496174), onSecondary = Color(0xFFFFFFFF), secondaryContainer = Color(0xFFCEE6F9), onSecondaryContainer = Color(0xFF052232),
        tertiary = Color(0xFF69577C), tertiaryContainer = Color(0xFFECDCFB), onTertiaryContainer = Color(0xFF281839),
        background = Color(0xFFF4FAFF), onBackground = Color(0xFF161C21), surface = Color(0xFFF4FAFF), onSurface = Color(0xFF161C21), onSurfaceVariant = Color(0xFF3C4852),
        surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFEDF5FC), surfaceContainer = Color(0xFFE7EFF6), surfaceContainerHigh = Color(0xFFE1E9F0), surfaceContainerHighest = Color(0xFFDCE3EA),
        outline = Color(0xFF6B7984), outlineVariant = Color(0xFFC0CEDA)
    )

    AppThemePalette.MAUVE -> if (isDark) darkColorScheme(
        primary = Color(0xFFEFB5DF), onPrimary = Color(0xFF501D44), primaryContainer = Color(0xFF67355B), onPrimaryContainer = Color(0xFFFED7F3),
        secondary = Color(0xFFDABFD2), onSecondary = Color(0xFF3F2A39), secondaryContainer = Color(0xFF523B4B), onSecondaryContainer = Color(0xFFF4DBED),
        tertiary = Color(0xFFF4B8AF), tertiaryContainer = Color(0xFF633D37), onTertiaryContainer = Color(0xFFFFDAD4),
        background = Color(0xFF181116), onBackground = Color(0xFFECE3E9), surface = Color(0xFF181116), onSurface = Color(0xFFECE3E9), onSurfaceVariant = Color(0xFFCCBDC7),
        surfaceContainerLowest = Color(0xFF140C12), surfaceContainerLow = Color(0xFF201A1E), surfaceContainer = Color(0xFF241E22), surfaceContainerHigh = Color(0xFF2F282D), surfaceContainerHighest = Color(0xFF3A3337),
        outline = Color(0xFF9B8D97), outlineVariant = Color(0xFF463A43)
    ) else lightColorScheme(
        primary = Color(0xFF874977), onPrimary = Color(0xFFFFFFFF), primaryContainer = Color(0xFFFED7F3), onPrimaryContainer = Color(0xFF390E30),
        secondary = Color(0xFF6F5768), onSecondary = Color(0xFFFFFFFF), secondaryContainer = Color(0xFFF4DBED), onSecondaryContainer = Color(0xFF2D1928),
        tertiary = Color(0xFF83514A), tertiaryContainer = Color(0xFFFFDAD4), onTertiaryContainer = Color(0xFF3B120C),
        background = Color(0xFFFFF7FC), onBackground = Color(0xFF201A1E), surface = Color(0xFFFFF7FC), onSurface = Color(0xFF201A1E), onSurfaceVariant = Color(0xFF50434C),
        surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFAF1F7), surfaceContainer = Color(0xFFF4EBF1), surfaceContainerHigh = Color(0xFFEFE6EC), surfaceContainerHighest = Color(0xFFE9E0E6),
        outline = Color(0xFF81737D), outlineVariant = Color(0xFFD7C8D2)
    )
}

@Composable
fun MaiAnTheme(
    palette: AppThemePalette,
    darkModePref: DarkModePref,
    dynamicColor: Boolean,
    content: @Composable () -> Unit
) {
    val isDark = when (darkModePref) {
        DarkModePref.SYSTEM -> isSystemInDarkTheme()
        DarkModePref.LIGHT -> false
        DarkModePref.DARK -> true
    }

    val context = LocalContext.current
    val baseScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        monetScheme(palette, isDark)
    }

    // Derive extra semantic tokens directly from active ColorScheme so dynamicColor always stays legible!
    val extra = deriveExtraColors(baseScheme, isDark)

    CompositionLocalProvider(LocalMaiAnColors provides extra) {
        MaterialTheme(
            colorScheme = baseScheme,
            typography = MaiAnTypography,
            shapes = MaiAnShapes,
            content = content
        )
    }
}
