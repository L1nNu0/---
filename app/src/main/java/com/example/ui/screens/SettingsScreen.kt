package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserPreferences
import com.example.model.LayoutMode
import com.example.model.ReadingReminder
import com.example.model.ReminderMode
import com.example.model.ThemePreference
import com.example.ui.components.NianLunCard
import com.example.ui.components.SegmentedOptionRow
import com.example.ui.components.StatusPill
import com.example.ui.components.TonalActionButton
import com.example.ui.theme.LocalNianLunStyle
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    isTablet: Boolean,
    detectedWindowWidthDp: Int,
    preferences: UserPreferences,
    reminders: List<ReadingReminder>,
    onSelectTheme: (ThemePreference) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSelectLayoutMode: (LayoutMode) -> Unit,
    onUpdateDailyGoal: (Int) -> Unit,
    onOpenAddReminder: () -> Unit,
    onToggleReminder: (String, Boolean) -> Unit,
    onDeleteReminder: (String) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onTestPush: () -> Unit,
    onSaveBackupFile: () -> Unit,
    onShareBackupJson: () -> Unit,
    onOpenImportDialog: () -> Unit,
    onRequestResetData: () -> Unit
) {
    if (isTablet) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1.05f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ReadingRemindersCard(
                    reminders = reminders,
                    onOpenAddReminder = onOpenAddReminder,
                    onToggleReminder = onToggleReminder,
                    onDeleteReminder = onDeleteReminder,
                    onRequestNotificationPermission = onRequestNotificationPermission
                )
                MaterialYouAppearanceCard(
                    preferences = preferences,
                    onSelectTheme = onSelectTheme,
                    onToggleDynamicColor = onToggleDynamicColor
                )
            }
            Column(
                modifier = Modifier.weight(0.95f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                WindowLayoutCard(
                    detectedWindowWidthDp = detectedWindowWidthDp,
                    selectedMode = preferences.layoutMode,
                    onSelectLayoutMode = onSelectLayoutMode
                )
                GoalAndDataCards(
                    dailyGoal = preferences.dailyGoal,
                    onUpdateDailyGoal = onUpdateDailyGoal,
                    onTestPush = onTestPush,
                    onSaveBackupFile = onSaveBackupFile,
                    onShareBackupJson = onShareBackupJson,
                    onOpenImportDialog = onOpenImportDialog,
                    onRequestResetData = onRequestResetData
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ReadingRemindersCard(
                reminders = reminders,
                onOpenAddReminder = onOpenAddReminder,
                onToggleReminder = onToggleReminder,
                onDeleteReminder = onDeleteReminder,
                onRequestNotificationPermission = onRequestNotificationPermission
            )
            MaterialYouAppearanceCard(
                preferences = preferences,
                onSelectTheme = onSelectTheme,
                onToggleDynamicColor = onToggleDynamicColor
            )
            WindowLayoutCard(
                detectedWindowWidthDp = detectedWindowWidthDp,
                selectedMode = preferences.layoutMode,
                onSelectLayoutMode = onSelectLayoutMode
            )
            GoalAndDataCards(
                dailyGoal = preferences.dailyGoal,
                onUpdateDailyGoal = onUpdateDailyGoal,
                onTestPush = onTestPush,
                onSaveBackupFile = onSaveBackupFile,
                onShareBackupJson = onShareBackupJson,
                onOpenImportDialog = onOpenImportDialog,
                onRequestResetData = onRequestResetData
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReadingRemindersCard(
    reminders: List<ReadingReminder>,
    onOpenAddReminder: () -> Unit,
    onToggleReminder: (String, Boolean) -> Unit,
    onDeleteReminder: (String) -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    val eraStyle = LocalNianLunStyle.current

    NianLunCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reading_reminders_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "⏰ 定时阅读提醒",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "自由设置每日各时段提醒，或提前一天预约明日阅读通知，到点自动推送",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onOpenAddReminder,
                shape = RoundedCornerShape(eraStyle.buttonRadius),
                modifier = Modifier.testTag("add_reminder_btn")
            ) {
                Text("＋ 添加提醒")
            }
        }

        Spacer(Modifier.height(14.dp))

        if (reminders.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "尚未设置阅读提醒，点击右上角创建每日时段或明日预约提醒",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TonalActionButton(
                            text = "⏰ 立即新建提醒",
                            onClick = onOpenAddReminder,
                            minHeight = 38.dp
                        )
                        OutlinedButton(
                            onClick = onRequestNotificationPermission,
                            shape = RoundedCornerShape(eraStyle.buttonRadius)
                        ) {
                            Text("🔔 检查通知权限", fontSize = 12.sp)
                        }
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                reminders.forEach { rem ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (rem.enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reminder_row_${rem.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = rem.formattedTime(),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (rem.enabled) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    StatusPill(
                                        text = if (rem.mode == ReminderMode.NEXT_DAY) {
                                            "明日预约 ${rem.targetDate}"
                                        } else {
                                            "每天重复"
                                        },
                                        achieved = rem.enabled && rem.mode == ReminderMode.DAILY
                                    )
                                }
                                Text(
                                    text = rem.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = rem.enabled,
                                    onCheckedChange = { onToggleReminder(rem.id, it) }
                                )
                                IconButton(onClick = { onDeleteReminder(rem.id) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = "删除提醒",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onRequestNotificationPermission,
                shape = RoundedCornerShape(eraStyle.buttonRadius),
                modifier = Modifier.testTag("settings_notif_perm_btn")
            ) {
                Text("🔔 确保系统推送通知权限已开启")
            }
        }
    }
}

@Composable
private fun MaterialYouAppearanceCard(
    preferences: UserPreferences,
    onSelectTheme: (ThemePreference) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit
) {
    NianLunCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "🎨 Material You 外观与深色模式",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "采用原生 Material You 设计语言，温润圆角与自然色调层级",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusPill("Material You", achieved = true)
        }

        Spacer(Modifier.height(14.dp))

        SegmentedOptionRow(
            options = ThemePreference.entries.map { it to it.label },
            selected = preferences.themePreference,
            onSelect = onSelectTheme,
            testTagPrefix = "theme_pref"
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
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
                            text = "开启后主题配色将随系统壁纸动态变化",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = preferences.useDynamicColor,
                        onCheckedChange = onToggleDynamicColor,
                        modifier = Modifier.testTag("dynamic_color_switch")
                    )
                }
            }
        }
    }
}

@Composable
private fun WindowLayoutCard(
    detectedWindowWidthDp: Int,
    selectedMode: LayoutMode,
    onSelectLayoutMode: (LayoutMode) -> Unit
) {
    NianLunCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "📱 手机与平板自适应视图",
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
            selected = selectedMode,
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
    onTestPush: () -> Unit,
    onSaveBackupFile: () -> Unit,
    onShareBackupJson: () -> Unit,
    onOpenImportDialog: () -> Unit,
    onRequestResetData: () -> Unit
) {
    val eraStyle = LocalNianLunStyle.current

    NianLunCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "🎯 每日阅读时间挑战",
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
                text = "每日挑战目标",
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
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onTestPush,
            shape = RoundedCornerShape(eraStyle.buttonRadius),
            modifier = Modifier.testTag("settings_test_push_btn")
        ) {
            Text("测试达标推送横幅")
        }
    }

    NianLunCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "💾 数据备份与导入",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "支持将阅读记录、书架报刊、挑战目标与阅读提醒导出为 JSON 备份，并可随时从备份文件或文本恢复数据。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onSaveBackupFile,
                shape = RoundedCornerShape(eraStyle.buttonRadius),
                modifier = Modifier.testTag("settings_export_file_btn")
            ) {
                Text("导出 JSON 文件")
            }
            TonalActionButton(
                text = "📥 导入 JSON 数据",
                onClick = onOpenImportDialog,
                minHeight = 40.dp,
                modifier = Modifier.testTag("settings_import_btn")
            )
            OutlinedButton(
                onClick = onShareBackupJson,
                shape = RoundedCornerShape(eraStyle.buttonRadius),
                modifier = Modifier.testTag("settings_share_btn")
            ) {
                Text("分享 JSON 文本")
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
