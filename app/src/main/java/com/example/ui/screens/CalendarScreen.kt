package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DateUtils
import com.example.data.ReadingRecordEntity
import com.example.model.DaySummary
import com.example.model.ReadingMood
import com.example.ui.components.EraFilterChip
import com.example.ui.components.MoodBadge
import com.example.ui.components.NianLunCard
import com.example.ui.components.StatusPill
import com.example.ui.components.TonalActionButton
import com.example.ui.theme.LocalNianLunStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarScreen(
    isTablet: Boolean,
    dailyGoal: Int,
    todaySummary: DaySummary,
    streakDays: Int,
    timerRunning: Boolean,
    calYear: Int,
    calMonth0: Int,
    selectedDate: String,
    selectedDaySummary: DaySummary,
    daySummaryProvider: (String) -> DaySummary,
    onAddRecordForDate: (String) -> Unit,
    onEditRecord: (ReadingRecordEntity) -> Unit,
    onDeleteRecord: (ReadingRecordEntity) -> Unit,
    onStartTimer: () -> Unit,
    onOpenGoalDialog: () -> Unit,
    onOpenReminderDialog: () -> Unit,
    onShiftMonth: (Int) -> Unit,
    onJumpToday: () -> Unit,
    onSelectDate: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Daily Reading Challenge Hero Banner
        TodayChallengeHeroCard(
            dailyGoal = dailyGoal,
            todaySummary = todaySummary,
            streakDays = streakDays,
            timerRunning = timerRunning,
            onCheckInToday = { onAddRecordForDate(DateUtils.todayStr()) },
            onStartTimer = onStartTimer,
            onOpenGoalDialog = onOpenGoalDialog,
            onOpenReminderDialog = onOpenReminderDialog
        )

        // 2. Adaptive Master-Detail Layout (2-Column on Tablet, Stacked on Phone)
        if (isTablet) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.Top
            ) {
                MonthCalendarCard(
                    year = calYear,
                    month0 = calMonth0,
                    selectedDate = selectedDate,
                    daySummaryProvider = daySummaryProvider,
                    onShiftMonth = onShiftMonth,
                    onJumpToday = onJumpToday,
                    onSelectDate = onSelectDate,
                    modifier = Modifier.weight(1.12f)
                )
                SelectedDayPanelCard(
                    selectedDate = selectedDate,
                    summary = selectedDaySummary,
                    dailyGoal = dailyGoal,
                    onAddRecord = { onAddRecordForDate(selectedDate) },
                    onEditRecord = onEditRecord,
                    onDeleteRecord = onDeleteRecord,
                    modifier = Modifier.weight(0.88f)
                )
            }
        } else {
            MonthCalendarCard(
                year = calYear,
                month0 = calMonth0,
                selectedDate = selectedDate,
                daySummaryProvider = daySummaryProvider,
                onShiftMonth = onShiftMonth,
                onJumpToday = onJumpToday,
                onSelectDate = onSelectDate,
                modifier = Modifier.fillMaxWidth()
            )
            SelectedDayPanelCard(
                selectedDate = selectedDate,
                summary = selectedDaySummary,
                dailyGoal = dailyGoal,
                onAddRecord = { onAddRecordForDate(selectedDate) },
                onEditRecord = onEditRecord,
                onDeleteRecord = onDeleteRecord,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TodayChallengeHeroCard(
    dailyGoal: Int,
    todaySummary: DaySummary,
    streakDays: Int,
    timerRunning: Boolean,
    onCheckInToday: () -> Unit,
    onStartTimer: () -> Unit,
    onOpenGoalDialog: () -> Unit,
    onOpenReminderDialog: () -> Unit
) {
    val eraStyle = LocalNianLunStyle.current
    val rawPct = (todaySummary.totalMins.toFloat() / dailyGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawPct,
        animationSpec = tween(durationMillis = 550),
        label = "ring_progress"
    )
    val pctInt = (rawPct * 100).toInt()
    val heroTint = lerp(
        MaterialTheme.colorScheme.surface,
        MaterialTheme.colorScheme.primaryContainer,
        0.38f
    )

    NianLunCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("today_challenge_card"),
        containerColor = heroTint
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Concentric Tree-Ring Progress Circle
            Box(
                modifier = Modifier.size(96.dp),
                contentAlignment = Alignment.Center
            ) {
                val primaryColor = MaterialTheme.colorScheme.primary
                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                val outlineColor = MaterialTheme.colorScheme.outlineVariant

                Canvas(modifier = Modifier.size(96.dp)) {
                    val strokeOuter = 2.dp.toPx()
                    val strokeMain = 8.dp.toPx()
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // Outer dashed tree ring decoration
                    drawCircle(
                        color = outlineColor.copy(alpha = 0.7f),
                        radius = size.minDimension / 2f - 2.dp.toPx(),
                        center = center,
                        style = Stroke(
                            width = strokeOuter,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    )
                    // Main track ring
                    val mainRadius = size.minDimension / 2f - 10.dp.toPx()
                    drawCircle(
                        color = trackColor,
                        radius = mainRadius,
                        center = center,
                        style = Stroke(width = strokeMain)
                    )
                    // Animated progress arc
                    drawArc(
                        color = primaryColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = Offset(center.x - mainRadius, center.y - mainRadius),
                        size = Size(mainRadius * 2f, mainRadius * 2f),
                        style = Stroke(width = strokeMain, cap = StrokeCap.Round)
                    )
                    // Inner delicate ring
                    drawCircle(
                        color = primaryColor.copy(alpha = 0.28f),
                        radius = mainRadius - 10.dp.toPx(),
                        center = center,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$pctInt%",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "今日年轮",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (todaySummary.achieved) "今日阅读挑战圆满达成！" else "今日阅读时间挑战",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    StatusPill(
                        text = if (todaySummary.achieved && todaySummary.tier != null) {
                            "已达成 · ${todaySummary.tier.title}"
                        } else {
                            "距达标还差 ${(dailyGoal - todaySummary.totalMins).coerceAtLeast(0)} 分钟"
                        },
                        achieved = todaySummary.achieved
                    )
                }

                Text(
                    text = if (todaySummary.achieved) {
                        "今日已读 ${todaySummary.totalMins} 分钟（共 ${todaySummary.totalPages} 页）· 已连续打卡 $streakDays 天"
                    } else {
                        "今日已读 ${todaySummary.totalMins} / $dailyGoal 分钟 · 已连续打卡 $streakDays 天"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onCheckInToday,
                        shape = RoundedCornerShape(eraStyle.buttonRadius),
                        modifier = Modifier.testTag("hero_checkin_btn")
                    ) {
                        Text("＋ 打卡记录")
                    }
                    if (!timerRunning) {
                        TonalActionButton(
                            text = "⏱ 开始计时阅读",
                            onClick = onStartTimer,
                            modifier = Modifier.testTag("hero_start_timer_btn")
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenGoalDialog,
                        shape = RoundedCornerShape(eraStyle.buttonRadius),
                        modifier = Modifier.testTag("hero_goal_btn")
                    ) {
                        Text("🎯 调整目标")
                    }
                    OutlinedButton(
                        onClick = onOpenReminderDialog,
                        shape = RoundedCornerShape(eraStyle.buttonRadius),
                        modifier = Modifier.testTag("hero_reminder_btn")
                    ) {
                        Text("⏰ 设提醒")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonthCalendarCard(
    year: Int,
    month0: Int,
    selectedDate: String,
    daySummaryProvider: (String) -> DaySummary,
    onShiftMonth: (Int) -> Unit,
    onJumpToday: () -> Unit,
    onSelectDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val eraStyle = LocalNianLunStyle.current
    val todayStr = DateUtils.todayStr()
    val daysCount = DateUtils.daysInMonth(year, month0)
    val startOffset = DateUtils.firstDayOffsetMon(year, month0)
    val totalCells = ((startOffset + daysCount + 6) / 7) * 7
    val weekdays = listOf("一", "二", "三", "四", "五", "六", "日")
    val baseCellBg = MaterialTheme.colorScheme.surfaceContainer

    NianLunCard(modifier = modifier.testTag("month_calendar_card")) {
        // Month switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { onShiftMonth(-1) },
                modifier = Modifier.testTag("cal_prev_month")
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "上个月")
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${year}年${month0 + 1}月",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                EraFilterChip(
                    label = "回到今天",
                    selected = false,
                    onClick = onJumpToday,
                    modifier = Modifier.testTag("cal_jump_today")
                )
            }
            IconButton(
                onClick = { onShiftMonth(1) },
                modifier = Modifier.testTag("cal_next_month")
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "下个月")
            }
        }

        Spacer(Modifier.height(8.dp))

        // Weekday header
        Row(modifier = Modifier.fillMaxWidth()) {
            weekdays.forEach { wd ->
                Text(
                    text = wd,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        // Calendar grid rows
        val rows = totalCells / 7
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (r in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (c in 0 until 7) {
                        val cellIndex = r * 7 + c
                        val dayNum = cellIndex - startOffset + 1
                        if (dayNum < 1 || dayNum > daysCount) {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.95f)
                            )
                        } else {
                            val dateStr = DateUtils.formatDate(year, month0, dayNum)
                            val sum = daySummaryProvider(dateStr)
                            val isToday = dateStr == todayStr
                            val isSelected = dateStr == selectedDate
                            val cellShape = RoundedCornerShape((eraStyle.cardRadius * 0.55f).coerceAtLeast(3.dp))

                            val bgModifier = when {
                                sum.moods.size == 1 -> Modifier.background(
                                    lerp(baseCellBg, sum.moods[0].color, 0.25f),
                                    cellShape
                                )
                                sum.moods.size > 1 -> Modifier.background(
                                    Brush.linearGradient(
                                        listOf(
                                            lerp(baseCellBg, sum.moods[0].color, 0.28f),
                                            lerp(baseCellBg, sum.moods[1].color, 0.28f)
                                        )
                                    ),
                                    cellShape
                                )
                                else -> Modifier.background(baseCellBg, cellShape)
                            }

                            val borderColor = when {
                                isSelected -> MaterialTheme.colorScheme.primary
                                isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                                sum.moods.isNotEmpty() -> sum.moods[0].color.copy(alpha = 0.55f)
                                else -> Color.Transparent
                            }
                            val borderWidth = if (isSelected) 2.dp else 1.2.dp

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.94f)
                                    .clip(cellShape)
                                    .then(bgModifier)
                                    .border(borderWidth, borderColor, cellShape)
                                    .clickable { onSelectDate(dateStr) }
                                    .padding(2.dp)
                                    .testTag("cal_day_$dateStr"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (sum.achieved) {
                                    Text(
                                        text = "🏅",
                                        fontSize = 9.sp,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(top = 1.dp, end = 2.dp)
                                    )
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "$dayNum",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (sum.totalMins > 0) {
                                        Text(
                                            text = "${sum.totalMins}m",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                            lineHeight = 11.sp
                                        )
                                    }
                                    if (sum.moods.isNotEmpty()) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            modifier = Modifier.padding(top = 2.dp)
                                        ) {
                                            sum.moods.take(3).forEach { mood ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(mood.color)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(10.dp))

        // Mood legend
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ReadingMood.entries.forEach { mood ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(mood.color)
                    )
                    Text(
                        text = "${mood.emoji} ${mood.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = "🏅 达标获章",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectedDayPanelCard(
    selectedDate: String,
    summary: DaySummary,
    dailyGoal: Int,
    onAddRecord: () -> Unit,
    onEditRecord: (ReadingRecordEntity) -> Unit,
    onDeleteRecord: (ReadingRecordEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val eraStyle = LocalNianLunStyle.current
    NianLunCard(modifier = modifier.testTag("selected_day_panel")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = DateUtils.formatChineseHeading(selectedDate),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = when {
                        summary.achieved && summary.tier != null ->
                            "当日已达成挑战，获得「${summary.tier.title}」"
                        summary.totalMins > 0 ->
                            "当日累计 ${summary.totalMins} 分钟，距目标还差 ${(dailyGoal - summary.totalMins).coerceAtLeast(0)} 分钟"
                        else -> "这天还没有阅读记录，点击记一笔吧"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            TonalActionButton(
                text = "＋ 记一笔",
                onClick = onAddRecord,
                minHeight = 38.dp,
                modifier = Modifier.testTag("day_add_record_btn")
            )
        }

        Spacer(Modifier.height(14.dp))

        // Mini stat strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DayMiniStat("${summary.totalMins}", "分钟", "累计时长", Modifier.weight(1f))
            DayMiniStat("${summary.totalPages}", "页", "累计页数", Modifier.weight(1f))
            DayMiniStat("${summary.records.size}", "段", "阅读时段", Modifier.weight(1f))
        }

        Spacer(Modifier.height(14.dp))

        if (summary.records.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("📖", fontSize = 36.sp)
                Text(
                    text = "这一天尚未留下年轮印记",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TonalActionButton(
                    text = "＋ 在此日添加阅读记录",
                    onClick = onAddRecord
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                summary.records.forEach { rec ->
                    val mood = ReadingMood.fromId(rec.mood)
                    val cardShape = RoundedCornerShape((eraStyle.cardRadius * 0.65f).coerceAtLeast(4.dp))
                    Surface(
                        shape = cardShape,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, mood.color.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            // Left mood accent stripe
                            Box(
                                modifier = Modifier
                                    .width(5.dp)
                                    .height(120.dp)
                                    .background(mood.color)
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = rec.book,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Text(
                                            text = "🕒 ${rec.startTime} - ${rec.endTime}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        "📄 ${rec.pages} 页",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        "⏱ ${rec.duration} 分钟",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    MoodBadge(mood)
                                    if (rec.location.isNotBlank()) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                text = "📍 ${rec.location}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    if (rec.isFinished) {
                                        StatusPill("🎉 已读完", achieved = true)
                                    }
                                }

                                if (rec.notes.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape((eraStyle.inputRadius * 0.8f).coerceAtLeast(4.dp)),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = rec.notes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = { onEditRecord(rec) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                    ) {
                                        Text("编辑", fontSize = 12.sp)
                                    }
                                    TextButton(
                                        onClick = { onDeleteRecord(rec) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            "删除",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayMiniStat(
    value: String,
    unit: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val eraStyle = LocalNianLunStyle.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape((eraStyle.cardRadius * 0.55f).coerceAtLeast(4.dp)),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
