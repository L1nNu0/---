package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.DateUtils
import com.example.data.NotificationEntity
import com.example.data.ReadingRecordEntity
import com.example.data.ShelfItemEntity
import com.example.model.ReadingMood
import com.example.model.ShelfDefaults
import com.example.ui.components.EraFilterChip
import com.example.ui.components.MoodBadge
import com.example.ui.components.SegmentedOptionRow
import com.example.ui.components.StatusPill
import com.example.ui.components.TonalActionButton
import com.example.ui.theme.LocalNianLunStyle
import com.example.ui.theme.ShelfCoverPalette
import com.example.ui.theme.parseHexColor
import com.example.viewmodel.RecordEditorDraft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecordEditorDialog(
    initialDraft: RecordEditorDraft,
    shelfItems: List<ShelfItemEntity>,
    onDismiss: () -> Unit,
    onSave: (RecordEditorDraft) -> Unit
) {
    val eraStyle = LocalNianLunStyle.current
    var book by remember(initialDraft) { mutableStateOf(initialDraft.book) }
    var date by remember(initialDraft) { mutableStateOf(initialDraft.date) }
    var location by remember(initialDraft) { mutableStateOf(initialDraft.location) }
    var startTime by remember(initialDraft) { mutableStateOf(initialDraft.startTime) }
    var endTime by remember(initialDraft) { mutableStateOf(initialDraft.endTime) }
    var pagesText by remember(initialDraft) { mutableStateOf(initialDraft.pages.toString()) }
    var durationText by remember(initialDraft) { mutableStateOf(initialDraft.duration.toString()) }
    var mood by remember(initialDraft) { mutableStateOf(initialDraft.mood) }
    var notes by remember(initialDraft) { mutableStateOf(initialDraft.notes) }
    var isFinished by remember(initialDraft) { mutableStateOf(initialDraft.isFinished) }
    var linkedShelfId by remember(initialDraft) { mutableStateOf(initialDraft.shelfItemId) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(eraStyle.cardRadius),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialDraft.existingId != null) "✏️ 编辑阅读记录" else "📖 添加阅读记录",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "关闭")
                    }
                }

                // Quick select from bookshelf
                if (shelfItems.isNotEmpty() && initialDraft.existingId == null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        shelfItems.take(8).forEach { item ->
                            EraFilterChip(
                                label = item.title,
                                selected = book == item.title,
                                onClick = {
                                    book = item.title
                                    linkedShelfId = item.id
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = book,
                    onValueChange = { book = it },
                    label = { Text("书目 / 报刊名称 *") },
                    placeholder = { Text("例如：《瓦尔登湖》或《三联生活周刊》") },
                    singleLine = true,
                    shape = RoundedCornerShape(eraStyle.inputRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("record_book_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("阅读日期 (YYYY-MM-DD)") },
                        singleLine = true,
                        shape = RoundedCornerShape(eraStyle.inputRadius),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("📍 阅读地点（可选）") },
                        placeholder = { Text("书房、咖啡馆") },
                        singleLine = true,
                        shape = RoundedCornerShape(eraStyle.inputRadius),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Time range presets & inputs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        Triple("清晨 20m", "07:30", 20),
                        Triple("午休 30m", "12:30", 30),
                        Triple("傍晚 40m", "18:30", 40),
                        Triple("睡前 45m", "21:30", 45)
                    ).forEach { (label, start, mins) ->
                        EraFilterChip(
                            label = label,
                            selected = false,
                            onClick = {
                                startTime = start
                                durationText = mins.toString()
                                endTime = DateUtils.computeEndTime(start, mins)
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = {
                            startTime = it
                            val mins = durationText.toIntOrNull()
                            if (mins != null && it.matches(Regex("\\d{2}:\\d{2}"))) {
                                endTime = DateUtils.computeEndTime(it, mins)
                            }
                        },
                        label = { Text("开始时间") },
                        singleLine = true,
                        shape = RoundedCornerShape(eraStyle.inputRadius),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = {
                            endTime = it
                            if (startTime.matches(Regex("\\d{2}:\\d{2}")) && it.matches(Regex("\\d{2}:\\d{2}"))) {
                                durationText = DateUtils.computeDuration(startTime, it).toString()
                            }
                        },
                        label = { Text("结束时间") },
                        singleLine = true,
                        shape = RoundedCornerShape(eraStyle.inputRadius),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = pagesText,
                        onValueChange = { pagesText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("阅读页数 (页) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(eraStyle.inputRadius),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("record_pages_input")
                    )
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = {
                            val clean = it.filter { ch -> ch.isDigit() }
                            durationText = clean
                            val mins = clean.toIntOrNull()
                            if (mins != null && mins > 0 && startTime.matches(Regex("\\d{2}:\\d{2}"))) {
                                endTime = DateUtils.computeEndTime(startTime, mins)
                            }
                        },
                        label = { Text("阅读时长 (分钟) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(eraStyle.inputRadius),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("record_duration_input")
                    )
                }

                // Mood Picker
                Text(
                    text = "阅读心情（对应日历色彩显示）",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReadingMood.entries.chunked(3).forEach { rowMoods ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowMoods.forEach { m ->
                                val selected = m == mood
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { mood = m }
                                        .testTag("mood_pick_${m.id}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) {
                                        lerp(MaterialTheme.colorScheme.surface, m.color, 0.20f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainer
                                    },
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) m.color else MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(m.emoji, fontSize = 16.sp)
                                        Text(
                                            text = m.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("阅读感想") },
                    placeholder = { Text("写下此刻打动你的句子、思考或灵感...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(eraStyle.inputRadius),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { isFinished = !isFinished }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = isFinished, onCheckedChange = { isFinished = it })
                    Text(
                        text = "🎉 本次已读完该作品（将在书架时间轴标记读完时刻与地点）",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("取消") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (book.isNotBlank()) {
                                val safeDate = if (date.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) date else DateUtils.todayStr()
                                onSave(
                                    RecordEditorDraft(
                                        existingId = initialDraft.existingId,
                                        shelfItemId = linkedShelfId,
                                        book = book.trim(),
                                        date = safeDate,
                                        location = location.trim(),
                                        startTime = startTime.ifBlank { "20:00" },
                                        endTime = endTime.ifBlank { "20:30" },
                                        pages = (pagesText.toIntOrNull() ?: 20).coerceAtLeast(1),
                                        duration = (durationText.toIntOrNull() ?: 30).coerceAtLeast(1),
                                        mood = mood,
                                        notes = notes.trim(),
                                        isFinished = isFinished
                                    )
                                )
                            }
                        },
                        enabled = book.isNotBlank(),
                        shape = RoundedCornerShape(eraStyle.buttonRadius),
                        modifier = Modifier.testTag("save_record_btn")
                    ) {
                        Text("保存打卡记录")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalEditorDialog(
    currentGoal: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    val eraStyle = LocalNianLunStyle.current
    var goalText by remember(currentGoal) { mutableStateOf(currentGoal.toString()) }
    val presets = listOf(15, 30, 45, 60, 90, 120)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🎯 设置每日阅读时间挑战", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "每日阅读累计达到此目标后，将自动推送祝贺消息并授予对应时长等级的年轮勋章。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { preset ->
                        EraFilterChip(
                            label = "$preset 分钟",
                            selected = goalText.toIntOrNull() == preset,
                            onClick = { goalText = preset.toString() }
                        )
                    }
                }
                OutlinedTextField(
                    value = goalText,
                    onValueChange = { goalText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("自定义每日目标（分钟）") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(eraStyle.inputRadius),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val mins = (goalText.toIntOrNull() ?: 30).coerceIn(5, 360)
                    onSave(mins)
                },
                shape = RoundedCornerShape(eraStyle.buttonRadius)
            ) {
                Text("确认保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@Composable
fun NotificationCenterDialog(
    notifications: List<NotificationEntity>,
    onDismiss: () -> Unit,
    onClear: () -> Unit
) {
    val eraStyle = LocalNianLunStyle.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp),
            shape = RoundedCornerShape(eraStyle.cardRadius),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🔔 达标推送消息记录",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "关闭")
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (notifications.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "暂无推送消息",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        notifications.forEach { n ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row {
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .height(78.dp)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                "🏅 达标推送",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                n.timeLabel.ifBlank { n.date },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            n.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            n.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onClear) { Text("清空消息") }
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(eraStyle.buttonRadius)
                    ) {
                        Text("关闭")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShelfEditorDialog(
    initialType: String,
    existingItem: ShelfItemEntity?,
    existingCategories: List<String>,
    onDismiss: () -> Unit,
    onSave: (ShelfItemEntity, Boolean) -> Unit
) {
    val eraStyle = LocalNianLunStyle.current
    var type by remember(existingItem, initialType) { mutableStateOf(existingItem?.type ?: initialType) }
    var bookTitle by remember(existingItem) {
        mutableStateOf(if (existingItem?.type == "book") existingItem.title else "")
    }
    var bookAuthor by remember(existingItem) {
        mutableStateOf(if (existingItem?.type == "book") existingItem.author else "")
    }
    var paperPublisher by remember(existingItem) {
        mutableStateOf(if (existingItem?.type == "periodical") existingItem.publisher else "")
    }
    var paperName by remember(existingItem) {
        mutableStateOf(if (existingItem?.type == "periodical") existingItem.title else "")
    }
    var paperIssueTime by remember(existingItem) {
        mutableStateOf(if (existingItem?.type == "periodical") existingItem.issueTime else DateUtils.todayStr())
    }
    var status by remember(existingItem) { mutableStateOf(existingItem?.status ?: "reading") }
    var selectedColor by remember(existingItem, initialType) {
        mutableStateOf(existingItem?.color ?: if (initialType == "book") "#34693F" else "#1E40AF")
    }

    val defaultCats = if (type == "book") ShelfDefaults.bookCategories else ShelfDefaults.periodicalCategories
    val mergedCats = (defaultCats + existingCategories).distinct()
    var category by remember(type, existingItem) {
        mutableStateOf(existingItem?.category?.takeIf { it.isNotBlank() } ?: mergedCats.first())
    }
    var customCategory by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 660.dp),
            shape = RoundedCornerShape(eraStyle.cardRadius),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            existingItem != null && type == "book" -> "✏️ 编辑书籍信息"
                            existingItem != null -> "✏️ 编辑报刊信息"
                            type == "book" -> "📚 加入书架（新书籍）"
                            else -> "📰 加入报刊架（新报刊）"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "关闭")
                    }
                }

                SegmentedOptionRow(
                    options = listOf("book" to "📚 书籍（书架）", "periodical" to "📰 报刊（报刊架）"),
                    selected = type,
                    onSelect = { nextType ->
                        type = nextType
                        category = if (nextType == "book") {
                            ShelfDefaults.bookCategories.first()
                        } else {
                            ShelfDefaults.periodicalCategories.first()
                        }
                    },
                    testTagPrefix = "shelf_type"
                )

                if (type == "book") {
                    OutlinedTextField(
                        value = bookTitle,
                        onValueChange = { bookTitle = it },
                        label = { Text("书籍名称 *") },
                        placeholder = { Text("例如：《小王子》或《百年孤独》") },
                        singleLine = true,
                        shape = RoundedCornerShape(eraStyle.inputRadius),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bookAuthor,
                        onValueChange = { bookAuthor = it },
                        label = { Text("作者 *") },
                        placeholder = { Text("例如：圣埃克苏佩里") },
                        singleLine = true,
                        shape = RoundedCornerShape(eraStyle.inputRadius),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    OutlinedTextField(
                        value = paperPublisher,
                        onValueChange = { paperPublisher = it },
                        label = { Text("报社 / 出版机构名称 *") },
                        placeholder = { Text("例如：三联书店、科学人杂志社") },
                        singleLine = true,
                        shape = RoundedCornerShape(eraStyle.inputRadius),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = paperName,
                        onValueChange = { paperName = it },
                        label = { Text("报刊名字 *") },
                        placeholder = { Text("例如：《三联生活周刊》") },
                        singleLine = true,
                        shape = RoundedCornerShape(eraStyle.inputRadius),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = paperIssueTime,
                        onValueChange = { paperIssueTime = it },
                        label = { Text("发行时间 / 刊期 *") },
                        placeholder = { Text("例如：2026年12月第48期") },
                        singleLine = true,
                        shape = RoundedCornerShape(eraStyle.inputRadius),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    text = "所属类别",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    mergedCats.forEach { cat ->
                        EraFilterChip(
                            label = cat,
                            selected = category == cat && customCategory.isBlank(),
                            onClick = {
                                category = cat
                                customCategory = ""
                            }
                        )
                    }
                }
                OutlinedTextField(
                    value = customCategory,
                    onValueChange = { customCategory = it },
                    label = { Text("或输入自定义类别（可选）") },
                    placeholder = { Text("如：建筑美学、诗歌") },
                    singleLine = true,
                    shape = RoundedCornerShape(eraStyle.inputRadius),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "阅读状态",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SegmentedOptionRow(
                    options = listOf("reading" to "🔖 正在读", "finished" to "✅ 已读完"),
                    selected = status,
                    onSelect = { status = it },
                    testTagPrefix = "shelf_status"
                )

                Text(
                    text = "装帧 / 报头色彩",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ShelfCoverPalette.forEach { hex ->
                        val isSel = hex.equals(selectedColor, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                                .border(
                                    width = if (isSel) 3.dp else 1.dp,
                                    color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = hex }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("取消") }
                    Spacer(Modifier.width(8.dp))
                    val valid = if (type == "book") {
                        bookTitle.isNotBlank() && bookAuthor.isNotBlank()
                    } else {
                        paperPublisher.isNotBlank() && paperName.isNotBlank() && paperIssueTime.isNotBlank()
                    }
                    Button(
                        onClick = {
                            val finalCategory = customCategory.trim().ifBlank { category }
                            val entity = ShelfItemEntity(
                                id = existingItem?.id ?: "shelf_${System.currentTimeMillis()}",
                                type = type,
                                title = if (type == "book") bookTitle.trim() else paperName.trim(),
                                author = if (type == "book") bookAuthor.trim() else "",
                                publisher = if (type == "periodical") paperPublisher.trim() else "",
                                issueTime = if (type == "periodical") paperIssueTime.trim() else "",
                                category = finalCategory,
                                status = status,
                                color = selectedColor,
                                createdAt = existingItem?.createdAt ?: DateUtils.todayStr()
                            )
                            onSave(entity, existingItem != null)
                        },
                        enabled = valid,
                        shape = RoundedCornerShape(eraStyle.buttonRadius),
                        modifier = Modifier.testTag("save_shelf_btn")
                    ) {
                        Text(
                            when {
                                existingItem != null -> "保存修改"
                                type == "book" -> "放入书架"
                                else -> "放入报刊架"
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShelfDetailDialog(
    item: ShelfItemEntity,
    records: List<ReadingRecordEntity>,
    sortAsc: Boolean,
    onToggleSort: () -> Unit,
    onDismiss: () -> Unit,
    onLogReading: () -> Unit,
    onToggleStatus: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onJumpToDate: (String) -> Unit,
    onEditRecord: (ReadingRecordEntity) -> Unit
) {
    val eraStyle = LocalNianLunStyle.current
    val norm = ShelfDefaults.normalizeWorkTitle(item.title)
    val matchedAsc = records.filter { r ->
        (r.shelfItemId.isNotEmpty() && r.shelfItemId == item.id) ||
            (norm.isNotEmpty() && ShelfDefaults.normalizeWorkTitle(r.book) == norm)
    }.sortedBy { "${it.date} ${it.startTime}" }

    val displayed = if (sortAsc) matchedAsc else matchedAsc.reversed()
    val totalMins = matchedAsc.sumOf { it.duration }
    val totalPages = matchedAsc.sumOf { it.pages }
    val explicitFinish = matchedAsc.lastOrNull { it.isFinished }
    val finishRec = explicitFinish ?: if (item.status == "finished") matchedAsc.lastOrNull() else null

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 660.dp),
            shape = RoundedCornerShape(eraStyle.cardRadius),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${if (item.type == "book") "📚" else "📰"} ${item.title}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (item.type == "book") {
                                "作者：${item.author.ifBlank { "未填" }} · 类别：${item.category}"
                            } else {
                                "报社：${item.publisher.ifBlank { "未填" }} · 刊期：${item.issueTime.ifBlank { "未填" }} · 类别：${item.category}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "关闭")
                    }
                }

                // Completion Milestone Banner
                Surface(
                    shape = RoundedCornerShape((eraStyle.cardRadius * 0.6f).coerceAtLeast(6.dp)),
                    color = lerp(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.primaryContainer,
                        0.50f
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when {
                            finishRec != null -> {
                                val where = if (finishRec.location.isNotBlank()) "在 📍 ${finishRec.location}" else "（未填写地点）"
                                "🎉 读完印记：你于 ${finishRec.date} ${finishRec.startTime}-${finishRec.endTime} $where 读完了这部作品。\n累计阅读 ${matchedAsc.size} 次 · 共 $totalMins 分钟 · $totalPages 页"
                            }
                            matchedAsc.isNotEmpty() -> {
                                val latest = matchedAsc.last()
                                val where = if (latest.location.isNotBlank()) "在 📍 ${latest.location}" else ""
                                "🔖 正在阅读中：共记录 ${matchedAsc.size} 次阅读（累计 $totalMins 分钟 / $totalPages 页），最近一次于 ${latest.date} $where 翻阅。"
                            }
                            else -> "📖 尚未关联阅读时间记录。点击下方「＋ 记录本次阅读 / 读完」，即可记录日期、时段与地点。"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                // Quick actions
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onLogReading,
                        shape = RoundedCornerShape(eraStyle.buttonRadius),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("＋ 记录本次阅读 / 读完", fontSize = 12.sp)
                    }
                    TonalActionButton(
                        text = if (item.status == "finished") "改为在读" else "标记已读完",
                        onClick = onToggleStatus,
                        minHeight = 36.dp
                    )
                    OutlinedButton(
                        onClick = onEdit,
                        shape = RoundedCornerShape(eraStyle.buttonRadius),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("编辑信息", fontSize = 12.sp)
                    }
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("移出", fontSize = 12.sp)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🕒 阅读时间轴索引（何时 · 何地）",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    EraFilterChip(
                        label = if (sortAsc) "正序：最早 → 最近" else "倒序：最近 → 最早",
                        selected = false,
                        onClick = onToggleSort
                    )
                }

                if (displayed.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "还没有这部作品的阅读足迹",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TonalActionButton(text = "＋ 立即添加一条阅读记录", onClick = onLogReading)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        displayed.forEach { r ->
                            val mood = ReadingMood.fromId(r.mood)
                            val isFinNode = r.isFinished || (finishRec != null && finishRec.id == r.id)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isFinNode) {
                                    lerp(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.colorScheme.primaryContainer, 0.30f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isFinNode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "🗓 ${r.date} · ${r.startTime}-${r.endTime}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        MoodBadge(mood)
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (isFinNode) StatusPill("🎉 读完该作品", achieved = true)
                                        Text(
                                            text = if (r.location.isNotBlank()) "📍 ${r.location}" else "📍 未记录地点",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "📄 ${r.pages} 页 · ⏱ ${r.duration} 分钟",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (r.notes.isNotBlank()) {
                                        Text(
                                            text = r.notes,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(MaterialTheme.colorScheme.surface)
                                                .padding(8.dp)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(
                                            onClick = { onJumpToDate(r.date) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("跳至日历当日 →", fontSize = 11.sp)
                                        }
                                        TextButton(
                                            onClick = { onEditRecord(r) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("编辑", fontSize = 11.sp)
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
}
