package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================================
// 通用心情色彩令牌
// ============================================================================
val MoodSereneColor = Color(0xFF3B82F6)
val MoodInspiredColor = Color(0xFFF59E0B)
val MoodWarmColor = Color(0xFF10B981)
val MoodThoughtfulColor = Color(0xFF8B5CF6)
val MoodExcitedColor = Color(0xFFEF4444)
val MoodMellowColor = Color(0xFF64748B)

// ============================================================================
// 书架木质与报刊金属质感色彩
// ============================================================================
val ShelfCabinetTopLight = Color(0xFFEFE5D6)
val ShelfCabinetBottomLight = Color(0xFFE5D6C0)
val ShelfCabinetBorderLight = Color(0xFFCEB89B)
val ShelfPlankTopLight = Color(0xFFC79E6B)
val ShelfPlankMidLight = Color(0xFFA87B49)
val ShelfPlankBottomLight = Color(0xFF896034)

val ShelfCabinetTopDark = Color(0xFF27201A)
val ShelfCabinetBottomDark = Color(0xFF1F1914)
val ShelfCabinetBorderDark = Color(0xFF463729)
val ShelfPlankTopDark = Color(0xFF5C442E)
val ShelfPlankMidDark = Color(0xFF463221)
val ShelfPlankBottomDark = Color(0xFF312216)

val RackRailTopLight = Color(0xFF94A3B8)
val RackRailBottomLight = Color(0xFF475569)
val RackRailTopDark = Color(0xFF64748B)
val RackRailBottomDark = Color(0xFF1E293B)

val PaperCardBgLight = Color(0xFFFCFBF7)
val PaperCardInkLight = Color(0xFF1F2421)
val PaperCardBgDark = Color(0xFF23272A)
val PaperCardInkDark = Color(0xFFEAECEF)

val BookPageEdgeColor = Color(0xFFF4EFE6)
val BookRibbonGold = Color(0xFFF59E0B)
val BookFinishedGreen = Color(0xFF15803D)

// ============================================================================
// 勋章等级色彩
// ============================================================================
val MedalStarPrimary = Color(0xFF6366F1)
val MedalStarSecondary = Color(0xFFC4B5FD)
val MedalStarRim = Color(0xFF312E81)

val MedalGoldPrimary = Color(0xFFD97706)
val MedalGoldSecondary = Color(0xFFFDE68A)
val MedalGoldRim = Color(0xFF78350F)

val MedalSilverPrimary = Color(0xFF0284C7)
val MedalSilverSecondary = Color(0xFFBAE6FD)
val MedalSilverRim = Color(0xFF0C4A6E)

val MedalBronzePrimary = Color(0xFFB45309)
val MedalBronzeSecondary = Color(0xFFFDBA74)
val MedalBronzeRim = Color(0xFF7C2D12)

val MedalSproutPrimary = Color(0xFF16A34A)
val MedalSproutSecondary = Color(0xFFBBF7D0)
val MedalSproutRim = Color(0xFF14532D)

// 书架默认装帧色板
val ShelfCoverPalette = listOf(
    "#34693F",
    "#1E40AF",
    "#9A3412",
    "#6D28D9",
    "#0F766E",
    "#B45309",
    "#BE123C",
    "#334155",
    "#0369A1",
    "#4D7C0F"
)

fun parseHexColor(hex: String, fallback: Color = Color(0xFF34693F)): Color {
    return try {
        val cleaned = hex.trim().removePrefix("#")
        val value = cleaned.toLong(16)
        when (cleaned.length) {
            6 -> Color((0xFF000000L or value).toInt())
            8 -> Color(value.toInt())
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}
