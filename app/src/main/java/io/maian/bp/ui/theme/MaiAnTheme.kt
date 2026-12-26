package io.maian.bp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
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

val LocalMaiAnColors = staticCompositionLocalOf {
    MaiAnExtraColors(
        canvas = Color(0xFFF6F7F6),
        card = Color(0xFFFFFFFF),
        subtle = Color(0xFFECEFEF),
        outlineSubtle = Color(0xFFDDE2DF),
        textMuted = Color(0xFF4F5A56),
        chartSbp = Color(0xFF00665C),
        chartDbp = Color(0xFF2E5E96),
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

object MaiAnSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
}

private val MaiAnShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val MaiAnTypography = Typography(
    displayLarge = TextStyle(
        fontSize = 48.sp,
        lineHeight = 48.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1.4).sp,
        fontFeatureSettings = "tnum"
    ),
    displayMedium = TextStyle(
        fontSize = 36.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = (-0.7).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        fontFeatureSettings = "tnum"
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        fontSize = 13.sp,
        lineHeight = 17.sp,
        fontWeight = FontWeight.Medium
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    )
)

private fun extraLight(
    canvas: Long, card: Long, subtle: Long, outline: Long, muted: Long, sbp: Long, dbp: Long
) = MaiAnExtraColors(
    canvas = Color(canvas),
    card = Color(card),
    subtle = Color(subtle),
    outlineSubtle = Color(outline),
    textMuted = Color(muted),
    chartSbp = Color(sbp),
    chartDbp = Color(dbp),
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

private fun extraDark(
    canvas: Long, card: Long, subtle: Long, outline: Long, muted: Long, sbp: Long, dbp: Long
) = MaiAnExtraColors(
    canvas = Color(canvas),
    card = Color(card),
    subtle = Color(subtle),
    outlineSubtle = Color(outline),
    textMuted = Color(muted),
    chartSbp = Color(sbp),
    chartDbp = Color(dbp),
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

    val extra = when (palette) {
        AppThemePalette.TEAL -> if (isDark) {
            extraDark(0xFF0E1211, 0xFF161B19, 0xFF1E2523, 0xFF262E2B, 0xFF9AA6A2, 0xFF7DD4C6, 0xFF93C0F5)
        } else {
            extraLight(0xFFF6F7F6, 0xFFFFFFFF, 0xFFECEFEF, 0xFFDDE2DF, 0xFF4F5A56, 0xFF00665C, 0xFF2E5E96)
        }
        AppThemePalette.BLUE -> if (isDark) {
            extraDark(0xFF0E1116, 0xFF151921, 0xFF1E242E, 0xFF252C38, 0xFFA2AAC0, 0xFFA6C5FF, 0xFF76D1C3)
        } else {
            extraLight(0xFFF6F7F9, 0xFFFFFFFF, 0xFFECEFF4, 0xFFDCE0E8, 0xFF4E5663, 0xFF295EA7, 0xFF00756A)
        }
        AppThemePalette.PLUM -> if (isDark) {
            extraDark(0xFF140F11, 0xFF1C1619, 0xFF261E22, 0xFF31262B, 0xFFBBA5AE, 0xFFFFAECE, 0xFF9FC2F5)
        } else {
            extraLight(0xFFF8F6F7, 0xFFFFFFFF, 0xFFF2ECEF, 0xFFE2D9DD, 0xFF5C4E54, 0xFF8E3D62, 0xFF3D608F)
        }
        AppThemePalette.SAGE -> if (isDark) {
            extraDark(0xFF0F130E, 0xFF161B15, 0xFF1E241D, 0xFF272E25, 0xFFA0AC9D, 0xFF9FD198, 0xFF88C6D6)
        } else {
            extraLight(0xFFF6F8F5, 0xFFFFFFFF, 0xFFEDF0EC, 0xFFDCE1D9, 0xFF4E584C, 0xFF336131, 0xFF2E6173)
        }
    }

    val context = LocalContext.current
    val baseScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        when (palette) {
            AppThemePalette.TEAL -> if (isDark) {
                darkColorScheme(
                    primary = Color(0xFF7DD4C6), onPrimary = Color(0xFF003731),
                    primaryContainer = Color(0xFF0A4A43), onPrimaryContainer = Color(0xFFB2F0E5),
                    secondaryContainer = Color(0xFF273734), onSecondaryContainer = Color(0xFFD2E6E1),
                    background = extra.canvas, surface = extra.card, surfaceContainer = extra.subtle,
                    onSurface = Color(0xFFE4EAE8), onSurfaceVariant = extra.textMuted,
                    outline = Color(0xFF7D8985), outlineVariant = extra.outlineSubtle
                )
            } else {
                lightColorScheme(
                    primary = Color(0xFF00665C), onPrimary = Color.White,
                    primaryContainer = Color(0xFFC8EFE8), onPrimaryContainer = Color(0xFF002B26),
                    secondaryContainer = Color(0xFFDDEBE7), onSecondaryContainer = Color(0xFF122622),
                    background = extra.canvas, surface = extra.card, surfaceContainer = extra.subtle,
                    onSurface = Color(0xFF141A18), onSurfaceVariant = extra.textMuted,
                    outline = Color(0xFF6E7975), outlineVariant = extra.outlineSubtle
                )
            }
            AppThemePalette.BLUE -> if (isDark) {
                darkColorScheme(
                    primary = Color(0xFFA6C5FF), onPrimary = Color(0xFF002F64),
                    primaryContainer = Color(0xFF0B4182), onPrimaryContainer = Color(0xFFD6E3FF),
                    secondaryContainer = Color(0xFF2A3447), onSecondaryContainer = Color(0xFFD7E1F6),
                    background = extra.canvas, surface = extra.card, surfaceContainer = extra.subtle,
                    onSurface = Color(0xFFE4E8F0), onSurfaceVariant = extra.textMuted,
                    outline = Color(0xFF7D8596), outlineVariant = extra.outlineSubtle
                )
            } else {
                lightColorScheme(
                    primary = Color(0xFF295EA7), onPrimary = Color.White,
                    primaryContainer = Color(0xFFD6E3FF), onPrimaryContainer = Color(0xFF001B3D),
                    secondaryContainer = Color(0xFFDCE4F7), onSecondaryContainer = Color(0xFF131C2B),
                    background = extra.canvas, surface = extra.card, surfaceContainer = extra.subtle,
                    onSurface = Color(0xFF151920), onSurfaceVariant = extra.textMuted,
                    outline = Color(0xFF707885), outlineVariant = extra.outlineSubtle
                )
            }
            AppThemePalette.PLUM -> if (isDark) {
                darkColorScheme(
                    primary = Color(0xFFFFAECE), onPrimary = Color(0xFF571235),
                    primaryContainer = Color(0xFF692344), onPrimaryContainer = Color(0xFFFFD8E6),
                    secondaryContainer = Color(0xFF402C34), onSecondaryContainer = Color(0xFFF2DCE5),
                    background = extra.canvas, surface = extra.card, surfaceContainer = extra.subtle,
                    onSurface = Color(0xFFEEE3E7), onSurfaceVariant = extra.textMuted,
                    outline = Color(0xFF917E86), outlineVariant = extra.outlineSubtle
                )
            } else {
                lightColorScheme(
                    primary = Color(0xFF8E3D62), onPrimary = Color.White,
                    primaryContainer = Color(0xFFFAD9E6), onPrimaryContainer = Color(0xFF3A001E),
                    secondaryContainer = Color(0xFFF2E0E7), onSecondaryContainer = Color(0xFF2B151E),
                    background = extra.canvas, surface = extra.card, surfaceContainer = extra.subtle,
                    onSurface = Color(0xFF1F181B), onSurfaceVariant = extra.textMuted,
                    outline = Color(0xFF7D6E74), outlineVariant = extra.outlineSubtle
                )
            }
            AppThemePalette.SAGE -> if (isDark) {
                darkColorScheme(
                    primary = Color(0xFF9FD198), onPrimary = Color(0xFF0A390F),
                    primaryContainer = Color(0xFF204A21), onPrimaryContainer = Color(0xFFC4EFC0),
                    secondaryContainer = Color(0xFF2C392A), onSecondaryContainer = Color(0xFFD9E7D4),
                    background = extra.canvas, surface = extra.card, surfaceContainer = extra.subtle,
                    onSurface = Color(0xFFE3E8E0), onSurfaceVariant = extra.textMuted,
                    outline = Color(0xFF7E887B), outlineVariant = extra.outlineSubtle
                )
            } else {
                lightColorScheme(
                    primary = Color(0xFF336131), onPrimary = Color.White,
                    primaryContainer = Color(0xFFC4EFC0), onPrimaryContainer = Color(0xFF002204),
                    secondaryContainer = Color(0xFFDCE8D8), onSecondaryContainer = Color(0xFF111F0F),
                    background = extra.canvas, surface = extra.card, surfaceContainer = extra.subtle,
                    onSurface = Color(0xFF161B15), onSurfaceVariant = extra.textMuted,
                    outline = Color(0xFF6F776C), outlineVariant = extra.outlineSubtle
                )
            }
        }
    }

    CompositionLocalProvider(LocalMaiAnColors provides extra) {
        MaterialTheme(
            colorScheme = baseScheme,
            typography = MaiAnTypography,
            shapes = MaiAnShapes,
            content = content
        )
    }
}
