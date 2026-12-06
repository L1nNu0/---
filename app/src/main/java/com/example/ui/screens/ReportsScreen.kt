package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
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
import com.example.model.ReportDaySlot
import com.example.model.ReportPeriod
import com.example.ui.components.NianLunCard
import com.example.ui.components.SegmentedOptionRow
import com.example.ui.theme.LocalNianLunStyle
import java.util.Locale

@Composable
fun ReportsScreen(
    isTablet: Boolean,
    reportPeriod: ReportPeriod,
    reportOffset: Int,
    dailyGoal: Int,
    daySummaryProvider: (String) -> DaySummary,
    onChangePeriod: (ReportPeriod) -> Unit,
    onShiftOffset: (Int) -> Unit
) {
    val (rawSlots, rangeLabel) = if (reportPeriod == ReportPeriod.WEEK) {
        DateUtils.buildWeekSlots(reportOffset)
    } else {
        DateUtils.buildMonthSlots(reportOffset)
    }

    val slots = rawSlots.map { raw ->
        ReportDaySlot(
            dateStr = raw.dateStr,
            shortLabel = raw.shortLabel,
            axisSub = raw.axisSub,
            summary = daySummaryProvider(raw.dateStr)
        )
    }

    val periodRecords = slots.flatMap { it.summary.records }
    val totalMins = slots.sumOf { it.summary.totalMins }
    val totalPages = slots.sumOf { it.summary.totalPages }
    val activeDays = slots.count { it.summary.totalMins > 0 }
    val achievedDays = slots.count { it.summary.achieved }
    val achieveRate = if (slots.isNotEmpty()) (achievedDays * 100 / slots.size) else 0
    val uniqueBooks = periodRecords.map { it.book }.distinct().size
    val hoursText = String.format(Locale.US, "%.1f", totalMins / 60f)

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Toolbar
        NianLunCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SegmentedOptionRow(
                    options = listOf(
                        ReportPeriod.WEEK to ReportPeriod.WEEK.label,
                        ReportPeriod.MONTH to ReportPeriod.MONTH.label
                    ),
                    selected = reportPeriod,
                    onSelect = onChangePeriod,
                    testTagPrefix = "report_period"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { onShiftOffset(-1) },
                        modifier = Modifier.testTag("report_prev_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "上一周期")
                    }
                    Text(
                        text = rangeLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    IconButton(
                        onClick = { onShiftOffset(1) },
                        modifier = Modifier.testTag("report_next_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "下一周期")
                    }
                }
            }
        }

        // 4 KPI Cards (4-in-row on Tablet, 2x2 on Phone)
        val kpis = listOf(
            Triple("$totalMins 分钟", "总阅读时长", "约 $hoursText 小时"),
            Triple("$totalPages 页", "总阅读页数", "涉及 $uniqueBooks 本作品"),
            Triple("$activeDays / ${slots.size} 天", "阅读打卡天数", "坚持刻录年轮"),
            Triple("$achievedDays 枚", "获章天数", "达标率 $achieveRate%")
        )
        if (isTablet) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                kpis.forEach { (valText, title, sub) ->
                    KpiCard(valText, title, sub, Modifier.weight(1f))
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                kpis.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { (valText, title, sub) ->
                            KpiCard(valText, title, sub, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Auto-Generated Reading Insight
        NianLunCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "🌿 自动阅读年轮总结",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            val insightText = buildInsightText(reportPeriod, periodRecords, slots, totalMins, totalPages, achievedDays)
            val boxColor = lerp(
                MaterialTheme.colorScheme.surface,
                MaterialTheme.colorScheme.primaryContainer,
                0.42f
            )
            val eraStyle = LocalNianLunStyle.current
            Surface(
                shape = RoundedCornerShape((eraStyle.cardRadius * 0.6f).coerceAtLeast(4.dp)),
                color = boxColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(92.dp)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Text(
                        text = insightText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        // Chart 1: Duration Bar Chart (Full Span)
        NianLunCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📊 阅读时长分布（虚线为每日目标）",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "目标 ${dailyGoal}m",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Spacer(Modifier.height(14.dp))
            DurationBarChart(
                slots = slots,
                dailyGoal = dailyGoal,
                isWeek = reportPeriod == ReportPeriod.WEEK,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            )
        }

        // Charts 2 & 3: Mood Donut + Pages Line Chart (2-Column on Tablet)
        if (isTablet) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.Top
            ) {
                MoodDonutCard(periodRecords, Modifier.weight(1f))
                PagesLineCard(slots, reportPeriod == ReportPeriod.WEEK, Modifier.weight(1f))
            }
        } else {
            MoodDonutCard(periodRecords, Modifier.fillMaxWidth())
            PagesLineCard(slots, reportPeriod == ReportPeriod.WEEK, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun KpiCard(
    value: String,
    label: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    NianLunCard(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = sub,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DurationBarChart(
    slots: List<ReportDaySlot>,
    dailyGoal: Int,
    isWeek: Boolean,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val errorColor = MaterialTheme.colorScheme.error
    val maxVal = maxOf(
        (dailyGoal * 1.25f).toInt(),
        slots.maxOfOrNull { it.summary.totalMins } ?: 0,
        40
    ).toFloat()

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val leftPad = 8.dp.toPx()
            val rightPad = 8.dp.toPx()
            val topPad = 14.dp.toPx()
            val bottomPad = 6.dp.toPx()
            val plotW = size.width - leftPad - rightPad
            val plotH = size.height - topPad - bottomPad

            // Reference horizontal grid lines
            listOf(0f, 0.5f, 1f).forEach { frac ->
                val y = topPad + plotH * (1f - frac)
                drawLine(
                    color = outlineColor.copy(alpha = 0.5f),
                    start = Offset(leftPad, y),
                    end = Offset(size.width - rightPad, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Bars
            val count = slots.size.coerceAtLeast(1)
            val stepX = plotW / count
            val barW = (stepX * 0.58f).coerceIn(4.dp.toPx(), 32.dp.toPx())
            val corner = if (isWeek) 6.dp.toPx() else 3.dp.toPx()

            slots.forEachIndexed { idx, slot ->
                val mins = slot.summary.totalMins
                if (mins > 0) {
                    val h = ((mins / maxVal) * plotH).coerceAtLeast(4.dp.toPx())
                    val x = leftPad + idx * stepX + (stepX - barW) / 2f
                    val y = topPad + plotH - h
                    val barColor = slot.summary.moods.firstOrNull()?.color ?: primaryColor
                    drawRoundRect(
                        color = barColor.copy(alpha = if (slot.summary.achieved) 0.95f else 0.65f),
                        topLeft = Offset(x, y),
                        size = Size(barW, h),
                        cornerRadius = CornerRadius(corner, corner)
                    )
                }
            }

            // Dashed daily goal line
            val goalY = topPad + plotH * (1f - (dailyGoal / maxVal).coerceIn(0f, 1f))
            drawLine(
                color = errorColor,
                start = Offset(leftPad, goalY),
                end = Offset(size.width - rightPad, goalY),
                strokeWidth = 1.8.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
            )
        }

        // X-axis tick labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, start = 4.dp, end = 4.dp)
        ) {
            slots.forEachIndexed { idx, slot ->
                val showLabel = isWeek || idx % 5 == 0 || idx == slots.lastIndex
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (showLabel) slot.shortLabel else "",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    if (isWeek) {
                        Text(
                            text = if (slot.summary.totalMins > 0) "${slot.summary.totalMins}m" else slot.axisSub,
                            fontSize = 9.sp,
                            fontWeight = if (slot.summary.totalMins > 0) FontWeight.Bold else FontWeight.Normal,
                            color = if (slot.summary.totalMins > 0) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline
                            },
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoodDonutCard(
    records: List<ReadingRecordEntity>,
    modifier: Modifier = Modifier
) {
    NianLunCard(modifier = modifier) {
        Text(
            text = "🎨 阅读心情色彩占比",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(14.dp))

        if (records.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "暂无心情统计数据",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            val counts = records.groupingBy { ReadingMood.fromId(it.mood) }.eachCount()
                .entries.sortedByDescending { it.value }
            val total = records.size

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(
                    modifier = Modifier.size(136.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(136.dp)) {
                        val stroke = 20.dp.toPx()
                        val diameter = size.minDimension - stroke
                        val topLeft = Offset(stroke / 2f, stroke / 2f)
                        var startAngle = -90f
                        counts.forEach { (mood, count) ->
                            val sweep = 360f * (count.toFloat() / total)
                            drawArc(
                                color = mood.color,
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = Size(diameter, diameter),
                                style = Stroke(width = stroke)
                            )
                            startAngle += sweep
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$total",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "阅读次数",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    counts.forEach { (mood, count) ->
                        val pct = (count * 100 / total)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(mood.color)
                                )
                                Text(
                                    text = "${mood.emoji} ${mood.label}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                text = "${count}次 ($pct%)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PagesLineCard(
    slots: List<ReportDaySlot>,
    isWeek: Boolean,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val maxPages = maxOf(slots.maxOfOrNull { it.summary.totalPages } ?: 0, 20).toFloat()

    NianLunCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "📈 阅读页数成长曲线",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "峰值 ${maxPages.toInt()} 页",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(164.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val leftPad = 8.dp.toPx()
                val rightPad = 8.dp.toPx()
                val topPad = 12.dp.toPx()
                val bottomPad = 8.dp.toPx()
                val plotW = size.width - leftPad - rightPad
                val plotH = size.height - topPad - bottomPad

                drawLine(
                    color = outlineColor.copy(alpha = 0.45f),
                    start = Offset(leftPad, topPad),
                    end = Offset(size.width - rightPad, topPad),
                    strokeWidth = 1.dp.toPx()
                )
                drawLine(
                    color = outlineColor,
                    start = Offset(leftPad, topPad + plotH),
                    end = Offset(size.width - rightPad, topPad + plotH),
                    strokeWidth = 1.dp.toPx()
                )

                val points = slots.mapIndexed { i, slot ->
                    val x = leftPad + if (slots.size <= 1) plotW / 2f else (i.toFloat() / (slots.size - 1)) * plotW
                    val y = topPad + plotH * (1f - slot.summary.totalPages / maxPages)
                    Offset(x, y)
                }

                if (points.size >= 2) {
                    val linePath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        points.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    val areaPath = Path().apply {
                        moveTo(points.first().x, topPad + plotH)
                        points.forEach { lineTo(it.x, it.y) }
                        lineTo(points.last().x, topPad + plotH)
                        close()
                    }
                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = 0.30f),
                                primaryColor.copy(alpha = 0.02f)
                            ),
                            startY = topPad,
                            endY = topPad + plotH
                        )
                    )
                    drawPath(
                        path = linePath,
                        color = primaryColor,
                        style = Stroke(
                            width = 2.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                points.forEachIndexed { idx, pt ->
                    if (slots[idx].summary.totalPages > 0) {
                        drawCircle(color = surfaceColor, radius = 5.dp.toPx(), center = pt)
                        drawCircle(color = primaryColor, radius = 3.5.dp.toPx(), center = pt)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
            ) {
                slots.forEachIndexed { idx, slot ->
                    val showTick = isWeek || idx % 5 == 0 || idx == slots.lastIndex
                    Text(
                        text = if (showTick) slot.shortLabel else "",
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun buildInsightText(
    period: ReportPeriod,
    records: List<ReadingRecordEntity>,
    slots: List<ReportDaySlot>,
    totalMins: Int,
    totalPages: Int,
    achievedDays: Int
): String {
    val periodName = if (period == ReportPeriod.WEEK) "本周" else "本月"
    if (records.isEmpty()) {
        return "${periodName}还没有留下阅读年轮。不妨挑选一本心仪的书，设定 15–30 分钟小目标，开启一段静心阅读旅程吧！"
    }

    val topBook = records.groupBy { it.book }
        .mapValues { (_, list) -> list.sumOf { it.duration } }
        .maxByOrNull { it.value }

    val topMood = records.groupingBy { ReadingMood.fromId(it.mood) }
        .eachCount()
        .maxByOrNull { it.value }?.key ?: ReadingMood.SERENE

    val slotBuckets = mutableMapOf(
        "清晨 (05-11点)" to 0,
        "午后 (11-18点)" to 0,
        "夜晚 (18-24点)" to 0,
        "深夜 (00-05点)" to 0
    )
    records.forEach { r ->
        val h = r.startTime.substringBefore(":").toIntOrNull() ?: 20
        val key = when {
            h in 5..10 -> "清晨 (05-11点)"
            h in 11..17 -> "午后 (11-18点)"
            h >= 18 -> "夜晚 (18-24点)"
            else -> "深夜 (00-05点)"
        }
        slotBuckets[key] = (slotBuckets[key] ?: 0) + 1
    }
    val topSlot = slotBuckets.maxByOrNull { it.value }?.key ?: "夜晚 (18-24点)"
    val bestDay = slots.maxByOrNull { it.summary.totalMins }

    return buildString {
        append("在${periodName}的时光里，你一共刻录了 $totalMins 分钟 的阅读年轮，翻阅了 $totalPages 页 文字，收获了 $achievedDays 枚 挑战勋章。")
        append("\n你最常在 $topSlot 与书相伴")
        if (topBook != null) {
            append("，投入时间最多的作品是 ${topBook.key}（${topBook.value} 分钟）")
        }
        append("；阅读主色调是 ${topMood.emoji} ${topMood.label}")
        if (bestDay != null && bestDay.summary.totalMins > 0) {
            append("，其中 ${bestDay.dateStr} 是你最专注的一天（${bestDay.summary.totalMins} 分钟）")
        }
        append("。继续保持这份阅读韵律！")
    }
}
