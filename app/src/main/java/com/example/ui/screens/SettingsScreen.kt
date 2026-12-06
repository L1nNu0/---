package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserPreferences
import com.example.model.AndroidEra
import com.example.model.LayoutMode
import com.example.model.ThemePreference
import com.example.ui.components.NianLunCard
import com.example.ui.components.SegmentedOptionRow
import com.example.ui.components.TonalActionButton
import com.example.ui.theme.LocalNianLunStyle
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    isTablet: Boolean,
    detectedWindowWidthDp: Int,
    preferences: UserPreferences,
    onSelectEra: (AndroidEra) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSelectLayoutMode: (LayoutMode) -> Unit,
    onUpdateDailyGoal: (Int) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onTestPush: () -> Unit,
    onExportBackup: () -> Unit,
    onRequestResetData: () -> Unit
) {
    if (isTablet) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.Top
        ) {
            AndroidEraSelectorCard(
                selectedEra = preferences.era,
                useDynamicColor = preferences.useDynamicColor,
                onSelectEra = onSelectEra,
                onToggleDynamicColor = onToggleDynamicColor,
                modifier = Modifier.weight(1.1f)
            )
            Column(
                modifier = Modifier.weight(0.9f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ThemeAndLayoutCards(
                    detectedWindowWidthDp = detectedWindowWidthDp,
                    preferences = preferences,
                    onSelectTheme = onSelectTheme,
                    onSelectLayoutMode = onSelectLayoutMode
                )
                GoalAndDataCards(
                    dailyGoal = preferences.dailyGoal,
                    onUpdateDailyGoal = onUpdateDailyGoal,
                    onRequestNotificationPermission = onRequestNotificationPermission,
                    onTestPush = onTestPush,
                    onExportBackup = onExportBackup,
                    onRequestResetData = onRequestResetData
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AndroidEraSelectorCard(
                selectedEra = preferences.era,
                useDynamicColor = preferences.useDynamicColor,
                onSelectEra = onSelectEra,
                onToggleDynamicColor = onToggleDynamicColor,
                modifier = Modifier.fillMaxWidth()
            )
            ThemeAndLayoutCards(
                detectedWindowWidthDp = detectedWindowWidthDp,
                preferences = preferences,
                onSelectTheme = onSelectTheme,
                onSelectLayoutMode = onSelectLayoutMode
            )
            GoalAndDataCards(
                dailyGoal = preferences.dailyGoal,
                onUpdateDailyGoal = onUpdateDailyGoal,
                onRequestNotificationPermission = onRequestNotificationPermission,
                onTestPush = onTestPush,
                onExportBackup = onExportBackup,
                onRequestResetData = onRequestResetData
            )
        }
    }
}

@Composable
private fun AndroidEraSelectorCard(
    selectedEra: AndroidEra,
    useDynamicColor: Boolean,
    onSelectEra: (AndroidEra) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    NianLunCard(modifier = modifier) {
        Text(
            text = "🤖 历代原生安卓外观风格",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "自由切换从经典 Gingerbread、Holo 到 Material You 的原生视觉语言（当前运行 Android API ${Build.VERSION.SDK_INT}）",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AndroidEra.entries.forEach { era ->
                val isSelected = era == selectedEra
                val bg = if (isSelected) {
                    lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.45f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectEra(era) }
                        .testTag("era_option_${era.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(era.previewBarBg)
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "年轮",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = era.previewBarFg
                            )
                            Surface(
                                shape = CircleShape,
                                color = era.previewAccent
                            ) {
                                Text(
                                    text = era.tag,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = era.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = era.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && selectedEra == AndroidEra.M3) {
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Android 12+ 壁纸动态取色",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "开启后 Material You 将跟随系统壁纸自动配色",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = useDynamicColor,
                        onCheckedChange = onToggleDynamicColor,
                        modifier = Modifier.testTag("dynamic_color_switch")
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeAndLayoutCards(
    detectedWindowWidthDp: Int,
    preferences: UserPreferences,
    onSelectTheme: (ThemePreference) -> Unit,
    onSelectLayoutMode: (LayoutMode) -> Unit
) {
    NianLunCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "🌗 色彩主题（深色模式适配）",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))
        SegmentedOptionRow(
            options = ThemePreference.entries.map { it to it.label },
            selected = preferences.themePreference,
            onSelect = onSelectTheme,
            testTagPrefix = "theme_pref"
        )
    }

    NianLunCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "📱 窗口大小与视图模式",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "默认根据窗口宽度（当前 ${detectedWindowWidthDp}dp，分界线 840dp）自动在「手机单栏底栏」与「平板双栏侧边栏」间切换，也可手动切换预览：",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        SegmentedOptionRow(
            options = LayoutMode.entries.map { it to it.label },
            selected = preferences.layoutMode,
            onSelect = onSelectLayoutMode,
            testTagPrefix = "layout_mode"
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoalAndDataCards(
    dailyGoal: Int,
    onUpdateDailyGoal: (Int) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onTestPush: () -> Unit,
    onExportBackup: () -> Unit,
    onRequestResetData: () -> Unit
) {
    val eraStyle = LocalNianLunStyle.current

    NianLunCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "🎯 阅读挑战与推送设置",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "每日阅读时间挑战目标",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$dailyGoal 分钟",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = dailyGoal.coerceIn(10, 180).toFloat(),
            onValueChange = { raw ->
                val snapped = ((raw / 5f).roundToInt() * 5).coerceIn(10, 180)
                onUpdateDailyGoal(snapped)
            },
            valueRange = 10f..180f,
            steps = 33,
            modifier = Modifier.testTag("goal_slider")
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("10m", "30m", "60m", "120m", "180m").forEach { tick ->
                Text(
                    text = tick,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TonalActionButton(
                text = "🔔 开启系统通知权限",
                onClick = onRequestNotificationPermission,
                modifier = Modifier.testTag("settings_notif_perm_btn")
            )
            OutlinedButton(
                onClick = onTestPush,
                shape = RoundedCornerShape(eraStyle.buttonRadius),
                modifier = Modifier.testTag("settings_test_push_btn")
            ) {
                Text("测试达标推送")
            }
        }
    }

    NianLunCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "💾 数据管理",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onExportBackup,
                shape = RoundedCornerShape(eraStyle.buttonRadius),
                modifier = Modifier.testTag("settings_export_btn")
            ) {
                Text("导出 JSON 备份")
            }
            Button(
                onClick = onRequestResetData,
                shape = RoundedCornerShape(eraStyle.buttonRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ),
                modifier = Modifier.testTag("settings_reset_btn")
            ) {
                Text("重置示例数据")
            }
        }
    }
}
