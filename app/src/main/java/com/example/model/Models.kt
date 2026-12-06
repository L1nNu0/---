package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.data.ReadingRecordEntity
import com.example.ui.theme.MedalBronzePrimary
import com.example.ui.theme.MedalBronzeRim
import com.example.ui.theme.MedalBronzeSecondary
import com.example.ui.theme.MedalGoldPrimary
import com.example.ui.theme.MedalGoldRim
import com.example.ui.theme.MedalGoldSecondary
import com.example.ui.theme.MedalSilverPrimary
import com.example.ui.theme.MedalSilverRim
import com.example.ui.theme.MedalSilverSecondary
import com.example.ui.theme.MedalSproutPrimary
import com.example.ui.theme.MedalSproutRim
import com.example.ui.theme.MedalSproutSecondary
import com.example.ui.theme.MedalStarPrimary
import com.example.ui.theme.MedalStarRim
import com.example.ui.theme.MedalStarSecondary
import com.example.ui.theme.MoodExcitedColor
import com.example.ui.theme.MoodInspiredColor
import com.example.ui.theme.MoodMellowColor
import com.example.ui.theme.MoodSereneColor
import com.example.ui.theme.MoodThoughtfulColor
import com.example.ui.theme.MoodWarmColor

enum class MainTab(val title: String, val navLabel: String, val topBarTitle: String) {
    CALENDAR("日历打卡", "日历", "年轮 · 日历打卡"),
    BOOKSHELF("书架与报刊架", "书架", "年轮 · 书架与报刊架"),
    MEDALS("勋章墙", "勋章", "年轮 · 勋章墙"),
    REPORTS("阅读报告", "报告", "年轮 · 阅读报告"),
    SETTINGS("外观与目标", "外观", "年轮 · 外观与目标")
}

enum class ReadingMood(
    val id: String,
    val label: String,
    val emoji: String,
    val color: Color
) {
    SERENE("serene", "宁静沉浸", "🌊", MoodSereneColor),
    INSPIRED("inspired", "愉悦启发", "✨", MoodInspiredColor),
    WARM("warm", "治愈温暖", "🌿", MoodWarmColor),
    THOUGHTFUL("thoughtful", "感怀深思", "🌌", MoodThoughtfulColor),
    EXCITED("excited", "震撼激动", "🔥", MoodExcitedColor),
    MELLOW("mellow", "略感疲惫", "☁️", MoodMellowColor);

    companion object {
        fun fromId(id: String): ReadingMood = entries.find { it.id == id } ?: SERENE
    }
}

enum class MedalTier(
    val id: String,
    val minMins: Int,
    val title: String,
    val subtitle: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val rimColor: Color
) {
    STAR("star", 120, "星河长卷轮", "单日深读 ≥ 120 分钟", MedalStarPrimary, MedalStarSecondary, MedalStarRim),
    GOLD("gold", 90, "琥珀金轮章", "单日深读 ≥ 90 分钟", MedalGoldPrimary, MedalGoldSecondary, MedalGoldRim),
    SILVER("silver", 60, "静林霜银轮", "单日深读 ≥ 60 分钟", MedalSilverPrimary, MedalSilverSecondary, MedalSilverRim),
    BRONZE("bronze", 30, "晨露古铜轮", "单日深读 ≥ 30 分钟", MedalBronzePrimary, MedalBronzeSecondary, MedalBronzeRim),
    SPROUT("sprout", 1, "新芽微光轮", "达成每日挑战目标", MedalSproutPrimary, MedalSproutSecondary, MedalSproutRim);

    companion object {
        fun forDuration(mins: Int): MedalTier {
            return entries.firstOrNull { mins >= it.minMins } ?: SPROUT
        }
    }
}

enum class AndroidEra(
    val id: String,
    val title: String,
    val shortName: String,
    val description: String,
    val tag: String,
    val previewBarBg: Color,
    val previewBarFg: Color,
    val previewAccent: Color
) {
    M3(
        "m3",
        "Material You (Android 12–16)",
        "Material You",
        "温润年轮自然色系、大圆角卡片、胶囊导航指示器与柔和色调层级。",
        "现代原生",
        Color(0xFFE2ECD9),
        Color(0xFF181D17),
        Color(0xFF34693F)
    ),
    M2(
        "m2",
        "Material Design 2 (Android 9–11)",
        "Material 2",
        "清爽留白、细腻描边卡片、经典谷歌蓝与圆形悬浮操作按钮。",
        "明快通透",
        Color(0xFFFFFFFF),
        Color(0xFF202124),
        Color(0xFF1A73E8)
    ),
    M1(
        "m1",
        "Material Design 1 (Android 5–8)",
        "Material 1",
        "标志性高饱和顶栏、锐利纸片阴影、亮橙圆形 FAB 的经典质感。",
        "纸片物理",
        Color(0xFF2E7D32),
        Color(0xFFFFFFFF),
        Color(0xFFFF8F00)
    ),
    HOLO(
        "holo",
        "Android Holo (Android 4.0–4.4)",
        "Android Holo",
        "经典 Holo 科技蓝高亮线、利落直角与清晰分割线，极具极客情怀。",
        "极客经典",
        Color(0xFF11161A),
        Color(0xFF33B5E5),
        Color(0xFF33B5E5)
    ),
    CLASSIC(
        "classic",
        "Android Classic (Android 2.3)",
        "Android Classic",
        "姜饼时代复古金属顶栏、安卓机器人绿与立体微斜切按钮。",
        "复古情怀",
        Color(0xFF383838),
        Color(0xFFA4C639),
        Color(0xFFFF9800)
    );

    companion object {
        fun fromId(id: String): AndroidEra = entries.find { it.id == id } ?: M3
    }
}

enum class ThemePreference(val id: String, val label: String) {
    SYSTEM("system", "跟随系统"),
    LIGHT("light", "浅色模式"),
    DARK("dark", "深色模式");

    companion object {
        fun fromId(id: String): ThemePreference = entries.find { it.id == id } ?: SYSTEM
    }
}

enum class LayoutMode(val id: String, val label: String) {
    AUTO("auto", "自动适配"),
    PHONE("phone", "手机视图"),
    TABLET("tablet", "平板视图");

    companion object {
        fun fromId(id: String): LayoutMode = entries.find { it.id == id } ?: AUTO
    }
}

enum class ReportPeriod(val label: String) {
    WEEK("每周总结"),
    MONTH("每月总结")
}

data class DaySummary(
    val date: String,
    val records: List<ReadingRecordEntity>,
    val totalMins: Int,
    val totalPages: Int,
    val moods: List<ReadingMood>,
    val achieved: Boolean,
    val tier: MedalTier?
)

data class EarnedMedal(
    val date: String,
    val totalMins: Int,
    val totalPages: Int,
    val records: List<ReadingRecordEntity>,
    val tier: MedalTier
)

data class ReportDaySlot(
    val dateStr: String,
    val shortLabel: String,
    val axisSub: String,
    val summary: DaySummary
)

data class HeadsUpPush(
    val title: String,
    val message: String,
    val tier: MedalTier
)

object ShelfDefaults {
    val bookCategories = listOf("文学散文", "科幻奇幻", "人文社科", "设计心理", "商业传记", "治愈生活")
    val periodicalCategories = listOf("文化周刊", "科学前沿", "新闻副刊", "财经商业", "艺术设计")

    fun normalizeWorkTitle(title: String): String {
        return title.replace(Regex("[《》<>「」『』\\s]"), "").lowercase()
    }
}
