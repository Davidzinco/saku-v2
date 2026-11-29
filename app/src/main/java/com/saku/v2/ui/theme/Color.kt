package com.saku.v2.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * 6 curated V2.2 Editorial Neo-Bank accent swatches (Royal Cobalt, Emerald, Indigo, Rose, Amber, Slate).
 */
val SakuAccentPalette: List<Long> = listOf(
    0xFF2563EBL,
    0xFF059669L,
    0xFF6366F1L,
    0xFFE11D48L,
    0xFFD97706L,
    0xFF475569L
)

@Immutable
data class SakuColorTokens(
    val isDark: Boolean,
    val canvasGradientStart: Color,
    val canvasGradientMid: Color,
    val canvasGradientEnd: Color,
    val poolSage: Color,
    val poolLimestone: Color,
    val poolSlate: Color,
    val glassSurface: Color,
    val glassSurfaceFallback: Color,
    val glassTopRim: Color,
    val glassBottomHairline: Color,
    val sheetSurface: Color,
    val secondarySurface: Color,
    val cardBorderSubtle: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val primary: Color,
    val primaryContainer: Color,
    val primaryBorder: Color,
    val onPrimary: Color,
    val income: Color,
    val incomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val transfer: Color,
    val transferContainer: Color,
    val warning: Color,
    val warningContainer: Color
)

/**
 * Light Mode — "Warm Ivory & Royal Cobalt" (Saku V2.2 Editorial Neo-Bank).
 */
val LightSakuColors = SakuColorTokens(
    isDark = false,
    canvasGradientStart = Color(0xFFF7F6F3),
    canvasGradientMid = Color(0xFFF7F6F3),
    canvasGradientEnd = Color(0xFFF7F6F3),
    poolSage = Color.Transparent,
    poolLimestone = Color.Transparent,
    poolSlate = Color.Transparent,
    glassSurface = Color(0xFFFFFFFF).copy(alpha = 0.82f),
    glassSurfaceFallback = Color(0xFFFFFFFF).copy(alpha = 0.94f),
    glassTopRim = Color(0xFFFFFFFF).copy(alpha = 0.92f),
    glassBottomHairline = Color(0xFFE6E4DF),
    sheetSurface = Color(0xFFFFFFFF),
    secondarySurface = Color(0xFFF1F0EC),
    cardBorderSubtle = Color(0xFFE6E4DF),
    textPrimary = Color(0xFF141518),
    textSecondary = Color(0xFF5A606A),
    textMuted = Color(0xFF8A909A),
    primary = Color(0xFF2563EB),
    primaryContainer = Color(0xFFEFF4FF),
    primaryBorder = Color(0xFFBFDBFE),
    onPrimary = Color(0xFFFFFFFF),
    income = Color(0xFF15803D),
    incomeContainer = Color(0xFFF1F0EC),
    expense = Color(0xFFDC2626),
    expenseContainer = Color(0xFFFEF2F2),
    transfer = Color(0xFF2563EB),
    transferContainer = Color(0xFFEFF4FF),
    warning = Color(0xFFD97706),
    warningContainer = Color(0xFFFFFBEB)
)

/**
 * Dark Mode — "Pure OLED Black — ZERO GLOW" (Saku V2.2 Editorial Neo-Bank).
 */
val DarkSakuColors = SakuColorTokens(
    isDark = true,
    canvasGradientStart = Color(0xFF000000),
    canvasGradientMid = Color(0xFF000000),
    canvasGradientEnd = Color(0xFF000000),
    poolSage = Color.Transparent,
    poolLimestone = Color.Transparent,
    poolSlate = Color.Transparent,
    glassSurface = Color(0xFF0C0D10).copy(alpha = 0.82f),
    glassSurfaceFallback = Color(0xFF0C0D10).copy(alpha = 0.94f),
    glassTopRim = Color(0xFFFFFFFF).copy(alpha = 0.12f),
    glassBottomHairline = Color(0xFF1E2028),
    sheetSurface = Color(0xFF0C0D10),
    secondarySurface = Color(0xFF16181F),
    cardBorderSubtle = Color(0xFF1E2028),
    textPrimary = Color(0xFFF3F4F6),
    textSecondary = Color(0xFF9CA3AF),
    textMuted = Color(0xFF6B7280),
    primary = Color(0xFF3B82F6),
    primaryContainer = Color(0xFF172554),
    primaryBorder = Color(0xFF1E3A8A),
    onPrimary = Color(0xFFFFFFFF),
    income = Color(0xFF4ADE80),
    incomeContainer = Color(0xFF16181F),
    expense = Color(0xFFF87171),
    expenseContainer = Color(0xFF2A1215),
    transfer = Color(0xFF60A5FA),
    transferContainer = Color(0xFF172554),
    warning = Color(0xFFFBBF24),
    warningContainer = Color(0xFF29200A)
)

/**
 * Returns [SakuColorTokens] adapted to [isDark] and the user's chosen [accentColorHex]
 * from [SakuAccentPalette] (or any custom hex), dynamically updating `primary`,
 * `primaryContainer`, `primaryBorder`, `transfer`, and `transferContainer`.
 */
fun sakuColorsFor(isDark: Boolean, accentColorHex: Long): SakuColorTokens {
    val base = if (isDark) DarkSakuColors else LightSakuColors
    return when (accentColorHex) {
        0xFF2563EBL -> base
        0xFF059669L -> if (isDark) {
            base.copy(
                primary = Color(0xFF10B981),
                primaryContainer = Color(0xFF064E3B),
                primaryBorder = Color(0xFF065F46),
                transfer = Color(0xFF34D399),
                transferContainer = Color(0xFF064E3B)
            )
        } else {
            base.copy(
                primary = Color(0xFF059669),
                primaryContainer = Color(0xFFECFDF5),
                primaryBorder = Color(0xFFA7F3D0),
                transfer = Color(0xFF059669),
                transferContainer = Color(0xFFECFDF5)
            )
        }
        0xFF6366F1L -> if (isDark) {
            base.copy(
                primary = Color(0xFF818CF8),
                primaryContainer = Color(0xFF1E1B4B),
                primaryBorder = Color(0xFF312E81),
                transfer = Color(0xFF818CF8),
                transferContainer = Color(0xFF1E1B4B)
            )
        } else {
            base.copy(
                primary = Color(0xFF6366F1),
                primaryContainer = Color(0xFFEEF2FF),
                primaryBorder = Color(0xFFC7D2FE),
                transfer = Color(0xFF6366F1),
                transferContainer = Color(0xFFEEF2FF)
            )
        }
        0xFFE11D48L -> if (isDark) {
            base.copy(
                primary = Color(0xFFFB7185),
                primaryContainer = Color(0xFF4C0519),
                primaryBorder = Color(0xFF881337),
                transfer = Color(0xFFFB7185),
                transferContainer = Color(0xFF4C0519)
            )
        } else {
            base.copy(
                primary = Color(0xFFE11D48),
                primaryContainer = Color(0xFFFFF1F2),
                primaryBorder = Color(0xFFFECDD3),
                transfer = Color(0xFFE11D48),
                transferContainer = Color(0xFFFFF1F2)
            )
        }
        0xFFD97706L -> if (isDark) {
            base.copy(
                primary = Color(0xFFF59E0B),
                primaryContainer = Color(0xFF451A03),
                primaryBorder = Color(0xFF78350F),
                transfer = Color(0xFFFBBF24),
                transferContainer = Color(0xFF451A03)
            )
        } else {
            base.copy(
                primary = Color(0xFFD97706),
                primaryContainer = Color(0xFFFFFBEB),
                primaryBorder = Color(0xFFFDE68A),
                transfer = Color(0xFFD97706),
                transferContainer = Color(0xFFFFFBEB)
            )
        }
        0xFF475569L -> if (isDark) {
            base.copy(
                primary = Color(0xFF94A3B8),
                primaryContainer = Color(0xFF1E293B),
                primaryBorder = Color(0xFF334155),
                transfer = Color(0xFF94A3B8),
                transferContainer = Color(0xFF1E293B)
            )
        } else {
            base.copy(
                primary = Color(0xFF475569),
                primaryContainer = Color(0xFFF1F5F9),
                primaryBorder = Color(0xFFCBD5E1),
                transfer = Color(0xFF475569),
                transferContainer = Color(0xFFF1F5F9)
            )
        }
        else -> {
            val raw = Color(accentColorHex)
            if (isDark) {
                val lifted = lerp(raw, Color.White, 0.25f)
                val container = lerp(Color(0xFF0C0D10), raw, 0.26f)
                val border = lerp(Color(0xFF1E2028), raw, 0.45f)
                base.copy(
                    primary = lifted,
                    primaryContainer = container,
                    primaryBorder = border,
                    transfer = lifted,
                    transferContainer = container
                )
            } else {
                val container = lerp(Color.White, raw, 0.08f)
                val border = lerp(Color.White, raw, 0.28f)
                base.copy(
                    primary = raw,
                    primaryContainer = container,
                    primaryBorder = border,
                    transfer = raw,
                    transferContainer = container
                )
            }
        }
    }
}

internal fun sakuMaterialSchemeFor(colors: SakuColorTokens): ColorScheme {
    return if (colors.isDark) {
        darkColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            primaryContainer = colors.primaryContainer,
            onPrimaryContainer = colors.primary,
            secondary = colors.transfer,
            onSecondary = colors.onPrimary,
            secondaryContainer = colors.transferContainer,
            onSecondaryContainer = colors.transfer,
            tertiary = colors.income,
            onTertiary = colors.onPrimary,
            tertiaryContainer = colors.incomeContainer,
            onTertiaryContainer = colors.income,
            error = colors.expense,
            onError = colors.onPrimary,
            errorContainer = colors.expenseContainer,
            onErrorContainer = colors.expense,
            background = colors.canvasGradientStart,
            onBackground = colors.textPrimary,
            surface = colors.sheetSurface,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.secondarySurface,
            onSurfaceVariant = colors.textSecondary,
            outline = colors.cardBorderSubtle,
            outlineVariant = colors.glassBottomHairline
        )
    } else {
        lightColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            primaryContainer = colors.primaryContainer,
            onPrimaryContainer = colors.primary,
            secondary = colors.transfer,
            onSecondary = Color.White,
            secondaryContainer = colors.transferContainer,
            onSecondaryContainer = colors.transfer,
            tertiary = colors.income,
            onTertiary = Color.White,
            tertiaryContainer = colors.incomeContainer,
            onTertiaryContainer = colors.income,
            error = colors.expense,
            onError = Color.White,
            errorContainer = colors.expenseContainer,
            onErrorContainer = colors.expense,
            background = colors.canvasGradientStart,
            onBackground = colors.textPrimary,
            surface = colors.sheetSurface,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.secondarySurface,
            onSurfaceVariant = colors.textSecondary,
            outline = colors.cardBorderSubtle,
            outlineVariant = colors.glassBottomHairline
        )
    }
}

internal val SakuLightMaterialScheme = sakuMaterialSchemeFor(LightSakuColors)
internal val SakuDarkMaterialScheme = sakuMaterialSchemeFor(DarkSakuColors)
