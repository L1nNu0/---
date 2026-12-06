package com.example.viewmodel

import android.Manifest
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.DateUtils
import com.example.data.NianLunDatabase
import com.example.data.NianLunRepository
import com.example.data.NotificationEntity
import com.example.data.ReadingRecordEntity
import com.example.data.ShelfItemEntity
import com.example.data.UserPreferences
import com.example.model.DaySummary
import com.example.model.EarnedMedal
import com.example.model.HeadsUpPush
import com.example.model.LayoutMode
import com.example.model.MainTab
import com.example.model.MedalTier
import com.example.model.ReadingMood
import com.example.model.ReadingReminder
import com.example.model.ReminderMode
import com.example.model.ReportPeriod
import com.example.model.ShelfDefaults
import com.example.model.ThemePreference
import com.example.reminder.ReminderScheduler
import com.example.ui.theme.ShelfCoverPalette
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

data class RecordEditorDraft(
    val existingId: String? = null,
    val shelfItemId: String = "",
    val workType: String = "book", // "book" -> 书架, "periodical" -> 报刊架
    val authorOrPublisher: String = "",
    val book: String = "",
    val date: String = DateUtils.todayStr(),
    val location: String = "",
    val startTime: String = "20:00",
    val endTime: String = "20:35",
    val pages: Int = 25,
    val duration: Int = 35,
    val mood: ReadingMood = ReadingMood.SERENE,
    val notes: String = "",
    val isFinished: Boolean = false
)

data class NianLunUiState(
    val activeTab: MainTab = MainTab.CALENDAR,
    val calYear: Int = DateUtils.currentYear(),
    val calMonth0: Int = DateUtils.currentMonth0(),
    val selectedDate: String = DateUtils.todayStr(),
    val shelfCategoryFilter: String = "all",
    val detailShelfItemId: String? = null,
    val detailSortAsc: Boolean = true,
    val medalFilter: String = "all",
    val flippedMedals: Set<String> = emptySet(),
    val reportPeriod: ReportPeriod = ReportPeriod.WEEK,
    val reportOffset: Int = 0,
    val timerRunning: Boolean = false,
    val timerStartMs: Long = 0L,
    val timerElapsedSec: Long = 0L,
    val headsUpPush: HeadsUpPush? = null,
    val snackbarMessage: String? = null,
    val recordEditorDraft: RecordEditorDraft? = null,
    val showGoalDialog: Boolean = false,
    val showNotificationDialog: Boolean = false,
    val showReminderDialog: Boolean = false,
    val showImportDialog: Boolean = false,
    val shelfEditorType: String? = null,
    val shelfEditorItem: ShelfItemEntity? = null
)

class NianLunViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext: Context = application.applicationContext

    private val repository = NianLunRepository(
        context = appContext,
        db = NianLunDatabase.getInstance(appContext)
    )

    val preferences: StateFlow<UserPreferences> = repository.preferences
    val reminders: StateFlow<List<ReadingReminder>> = repository.reminders

    val records: StateFlow<List<ReadingRecordEntity>> = repository.records
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val shelfItems: StateFlow<List<ShelfItemEntity>> = repository.shelfItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _uiState = MutableStateFlow(NianLunUiState())
    val uiState: StateFlow<NianLunUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var pushHideJob: Job? = null

    init {
        createNotificationChannel()
        ReminderScheduler.ensureChannel(appContext)
        ReminderScheduler.scheduleAll(appContext, repository.reminders.value)
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    // =========================================================================
    // Navigation & Appearance (Material You Only)
    // =========================================================================
    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun setThemePreference(pref: ThemePreference) {
        repository.updatePreferences { it.copy(themePreference = pref) }
        showMessage("色彩模式：${pref.label}")
    }

    fun toggleDarkLightQuick(currentlyDark: Boolean) {
        val next = if (currentlyDark) ThemePreference.LIGHT else ThemePreference.DARK
        repository.updatePreferences { it.copy(themePreference = next) }
        showMessage(if (next == ThemePreference.DARK) "已切换至深色模式" else "已切换至浅色模式")
    }

    fun setUseDynamicColor(enabled: Boolean) {
        repository.updatePreferences { it.copy(useDynamicColor = enabled) }
        showMessage(if (enabled) "已开启 Android 12+ Material You 动态取色" else "已切换回年轮自然色系")
    }

    fun setLayoutMode(mode: LayoutMode) {
        repository.updatePreferences { it.copy(layoutMode = mode) }
        showMessage("窗口布局：${mode.label}")
    }

    fun cycleLayoutMode() {
        val order = LayoutMode.entries
        val current = preferences.value.layoutMode
        val next = order[(order.indexOf(current) + 1) % order.size]
        setLayoutMode(next)
    }

    fun updateDailyGoal(minutes: Int) {
        val clamped = minutes.coerceIn(5, 360)
        repository.updatePreferences { it.copy(dailyGoal = clamped) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    // =========================================================================
    // Calendar Navigation
    // =========================================================================
    fun shiftMonth(delta: Int) {
        _uiState.update { state ->
            var m = state.calMonth0 + delta
            var y = state.calYear
            if (m < 0) {
                m = 11
                y--
            } else if (m > 11) {
                m = 0
                y++
            }
            state.copy(calYear = y, calMonth0 = m)
        }
    }

    fun selectDate(dateStr: String) {
        _uiState.update { it.copy(selectedDate = dateStr) }
    }

    fun jumpToToday() {
        _uiState.update {
            it.copy(
                calYear = DateUtils.currentYear(),
                calMonth0 = DateUtils.currentMonth0(),
                selectedDate = DateUtils.todayStr()
            )
        }
    }

    fun jumpToDateFromOutside(dateStr: String) {
        val cal = DateUtils.parseToCalendar(dateStr)
        _uiState.update {
            it.copy(
                activeTab = MainTab.CALENDAR,
                calYear = cal.get(java.util.Calendar.YEAR),
                calMonth0 = cal.get(java.util.Calendar.MONTH),
                selectedDate = dateStr,
                detailShelfItemId = null
            )
        }
    }

    // =========================================================================
    // Reading Summaries, Medals & Streak Computation
    // =========================================================================
    fun summarizeDay(
        dateStr: String,
        allRecords: List<ReadingRecordEntity> = records.value,
        goal: Int = preferences.value.dailyGoal
    ): DaySummary {
        val list = allRecords
            .filter { it.date == dateStr }
            .sortedBy { it.startTime }
        val totalMins = list.sumOf { it.duration }
        val totalPages = list.sumOf { it.pages }
        val moods = list.map { ReadingMood.fromId(it.mood) }.distinct()
        val achieved = totalMins >= goal
        val tier = if (achieved) MedalTier.forDuration(totalMins) else null
        return DaySummary(dateStr, list, totalMins, totalPages, moods, achieved, tier)
    }

    fun computeAllMedals(
        allRecords: List<ReadingRecordEntity>,
        goal: Int
    ): List<EarnedMedal> {
        return allRecords.map { it.date }.distinct()
            .mapNotNull { date ->
                val sum = summarizeDay(date, allRecords, goal)
                if (sum.achieved && sum.tier != null) {
                    EarnedMedal(date, sum.totalMins, sum.totalPages, sum.records, sum.tier)
                } else {
                    null
                }
            }
            .sortedByDescending { it.date }
    }

    fun computeStreak(allRecords: List<ReadingRecordEntity>): Int {
        val activeDates = allRecords.groupBy { it.date }
            .filterValues { list -> list.sumOf { it.duration } > 0 }
            .keys
        var streak = 0
        var cursor = DateUtils.todayStr()
        if (cursor !in activeDates) {
            cursor = DateUtils.addDays(cursor, -1)
        }
        while (cursor in activeDates) {
            streak++
            cursor = DateUtils.addDays(cursor, -1)
        }
        return streak
    }

    // =========================================================================
    // Reading Records CRUD + Automatic Bookshelf / Periodical Rack Placement
    // =========================================================================
    fun openNewRecordEditor(
        dateStr: String = _uiState.value.selectedDate,
        prefillMins: Int = 35,
        prefillStart: String = "20:00",
        prefillEnd: String = DateUtils.computeEndTime("20:00", prefillMins),
        shelfItem: ShelfItemEntity? = null
    ) {
        _uiState.update {
            it.copy(
                recordEditorDraft = RecordEditorDraft(
                    shelfItemId = shelfItem?.id ?: "",
                    workType = shelfItem?.type ?: "book",
                    authorOrPublisher = if (shelfItem?.type == "periodical") {
                        shelfItem.publisher
                    } else {
                        shelfItem?.author ?: ""
                    },
                    book = shelfItem?.title ?: "",
                    date = dateStr,
                    startTime = prefillStart,
                    endTime = prefillEnd,
                    duration = prefillMins
                )
            )
        }
    }

    fun openEditRecordEditor(record: ReadingRecordEntity) {
        val matched = shelfItems.value.firstOrNull { item ->
            (record.shelfItemId.isNotEmpty() && item.id == record.shelfItemId) ||
                ShelfDefaults.normalizeWorkTitle(item.title) == ShelfDefaults.normalizeWorkTitle(record.book)
        }
        _uiState.update {
            it.copy(
                recordEditorDraft = RecordEditorDraft(
                    existingId = record.id,
                    shelfItemId = record.shelfItemId,
                    workType = matched?.type ?: "book",
                    authorOrPublisher = if (matched?.type == "periodical") {
                        matched.publisher
                    } else {
                        matched?.author ?: ""
                    },
                    book = record.book,
                    date = record.date,
                    location = record.location,
                    startTime = record.startTime,
                    endTime = record.endTime,
                    pages = record.pages,
                    duration = record.duration,
                    mood = ReadingMood.fromId(record.mood),
                    notes = record.notes,
                    isFinished = record.isFinished
                )
            )
        }
    }

    fun dismissRecordEditor() {
        _uiState.update { it.copy(recordEditorDraft = null) }
    }

    fun saveRecord(draft: RecordEditorDraft) {
        val trimmedBook = draft.book.trim()
        if (trimmedBook.isEmpty()) return

        viewModelScope.launch {
            val goal = preferences.value.dailyGoal
            val currentList = records.value
            val beforeSum = summarizeDay(draft.date, currentList, goal)

            val matchedShelf = shelfItems.value.firstOrNull { item ->
                (draft.shelfItemId.isNotEmpty() && item.id == draft.shelfItemId) ||
                    ShelfDefaults.normalizeWorkTitle(item.title) == ShelfDefaults.normalizeWorkTitle(trimmedBook)
            }

            // Automatically place new book or periodical onto the corresponding rack!
            var autoAddedRackLabel: String? = null
            val linkedShelfId = if (matchedShelf != null) {
                if (draft.isFinished && matchedShelf.status != "finished") {
                    repository.upsertShelfItem(matchedShelf.copy(status = "finished"))
                }
                matchedShelf.id
            } else {
                val isPeriodical = draft.workType == "periodical"
                val newShelfId = "shelf_auto_${System.currentTimeMillis()}"
                val colorIndex = abs(trimmedBook.hashCode()) % ShelfCoverPalette.size
                val newItem = ShelfItemEntity(
                    id = newShelfId,
                    type = if (isPeriodical) "periodical" else "book",
                    title = trimmedBook,
                    author = if (!isPeriodical) draft.authorOrPublisher.trim().ifBlank { "待补充作者" } else "",
                    publisher = if (isPeriodical) draft.authorOrPublisher.trim().ifBlank { "订阅报刊" } else "",
                    issueTime = if (isPeriodical) draft.date else "",
                    category = if (isPeriodical) ShelfDefaults.periodicalCategories.first() else ShelfDefaults.bookCategories.first(),
                    status = if (draft.isFinished) "finished" else "reading",
                    color = ShelfCoverPalette[colorIndex],
                    createdAt = draft.date
                )
                repository.upsertShelfItem(newItem)
                autoAddedRackLabel = if (isPeriodical) "报刊架" else "书架"
                newShelfId
            }

            val entity = ReadingRecordEntity(
                id = draft.existingId ?: "rec_${System.currentTimeMillis()}",
                date = draft.date,
                startTime = draft.startTime,
                endTime = draft.endTime,
                book = trimmedBook,
                pages = draft.pages.coerceAtLeast(1),
                duration = draft.duration.coerceAtLeast(1),
                mood = draft.mood.id,
                location = draft.location.trim(),
                isFinished = draft.isFinished,
                notes = draft.notes.trim(),
                shelfItemId = linkedShelfId
            )

            repository.upsertRecord(entity)

            val updatedList = currentList.filterNot { it.id == entity.id } + entity
            val afterSum = summarizeDay(draft.date, updatedList, goal)

            val cal = DateUtils.parseToCalendar(draft.date)
            _uiState.update {
                it.copy(
                    calYear = cal.get(java.util.Calendar.YEAR),
                    calMonth0 = cal.get(java.util.Calendar.MONTH),
                    selectedDate = draft.date,
                    recordEditorDraft = null
                )
            }

            val newlyAchieved = !beforeSum.achieved && afterSum.achieved
            val upgradedTier = beforeSum.achieved && afterSum.achieved &&
                beforeSum.tier != afterSum.tier && afterSum.totalMins > beforeSum.totalMins

            if ((newlyAchieved || upgradedTier) && afterSum.tier != null) {
                val title = if (upgradedTier) {
                    "勋章晋升 · 解锁「${afterSum.tier.title}」"
                } else {
                    "每日挑战达成 · 获得「${afterSum.tier.title}」"
                }
                val rackSuffix = autoAddedRackLabel?.let { "，并已自动放入$it" } ?: ""
                val msg = "${draft.date} 累计阅读 ${afterSum.totalMins} 分钟（共 ${afterSum.totalPages} 页）$rackSuffix，新勋章已存入勋章墙！"
                repository.addNotification(
                    NotificationEntity(
                        id = "ntf_${System.currentTimeMillis()}",
                        date = draft.date,
                        title = title,
                        message = msg,
                        timeLabel = "今天 ${DateUtils.formatTimeNow()}",
                        isRead = false
                    )
                )
                triggerAchievementPush(title, msg, afterSum.tier)
            } else {
                val msg = when {
                    autoAddedRackLabel != null -> "打卡成功，已自动放入$autoAddedRackLabel！"
                    draft.existingId != null -> "阅读记录已更新"
                    else -> "打卡成功，年轮又厚了一圈！"
                }
                showMessage(msg)
            }
        }
    }

    fun deleteRecord(recordId: String) {
        viewModelScope.launch {
            repository.deleteRecord(recordId)
            showMessage("已删除阅读记录")
        }
    }

    // =========================================================================
    // Scheduled Reading Reminders (Daily Slots & Next-Day Advance Reminders)
    // =========================================================================
    fun setShowReminderDialog(show: Boolean) {
        _uiState.update { it.copy(showReminderDialog = show) }
    }

    fun addReadingReminder(mode: ReminderMode, hour: Int, minute: Int, label: String) {
        val targetDate = if (mode == ReminderMode.NEXT_DAY) {
            DateUtils.addDays(DateUtils.todayStr(), 1)
        } else {
            ""
        }
        val reminder = ReadingReminder(
            id = "rem_${System.currentTimeMillis()}",
            mode = mode,
            hour = hour.coerceIn(0, 23),
            minute = minute.coerceIn(0, 59),
            label = label.trim().ifBlank {
                if (mode == ReminderMode.NEXT_DAY) "明日预约阅读" else "每日静心阅读"
            },
            targetDate = targetDate,
            enabled = true
        )
        val next = reminders.value + reminder
        repository.saveReminders(next)
        ReminderScheduler.schedule(appContext, reminder)
        _uiState.update { it.copy(showReminderDialog = false) }
        val desc = if (mode == ReminderMode.NEXT_DAY) {
            "已预约明天 ($targetDate) ${reminder.formattedTime()} 阅读提醒"
        } else {
            "已开启每日 ${reminder.formattedTime()} 阅读提醒"
        }
        showMessage(desc)
    }

    fun toggleReminder(reminderId: String, enabled: Boolean) {
        val next = reminders.value.map { r ->
            if (r.id == reminderId) r.copy(enabled = enabled) else r
        }
        repository.saveReminders(next)
        next.firstOrNull { it.id == reminderId }?.let { updated ->
            if (enabled) ReminderScheduler.schedule(appContext, updated)
            else ReminderScheduler.cancel(appContext, updated.id)
        }
    }

    fun deleteReminder(reminderId: String) {
        ReminderScheduler.cancel(appContext, reminderId)
        repository.saveReminders(reminders.value.filterNot { it.id == reminderId })
        showMessage("已删除该阅读提醒")
    }

    // =========================================================================
    // JSON Backup Export & Import
    // =========================================================================
    fun setShowImportDialog(show: Boolean) {
        _uiState.update { it.copy(showImportDialog = show) }
    }

    fun buildBackupJson(): String = repository.buildBackupJson(records.value, shelfItems.value, reminders.value)

    fun importBackupJson(jsonString: String, replaceExisting: Boolean) {
        viewModelScope.launch {
            val result = repository.importBackupJson(jsonString, replaceExisting)
            if (result.success) {
                ReminderScheduler.scheduleAll(appContext, repository.reminders.value)
                _uiState.update { it.copy(showImportDialog = false) }
                showMessage("导入成功：${result.importedRecords} 条阅读记录，${result.importedShelfItems} 部书架/报刊作品")
            } else {
                showMessage(result.errorMessage ?: "数据导入失败，请检查 JSON 文件")
            }
        }
    }

    // =========================================================================
    // Focus Reading Timer
    // =========================================================================
    fun startReadingTimer() {
        if (_uiState.value.timerRunning) return
        val startMs = System.currentTimeMillis()
        _uiState.update {
            it.copy(timerRunning = true, timerStartMs = startMs, timerElapsedSec = 0L)
        }
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val elapsed = (System.currentTimeMillis() - startMs) / 1000L
                _uiState.update { it.copy(timerElapsedSec = elapsed) }
            }
        }
        showMessage("专注阅读计时已开始")
    }

    fun finishReadingTimer() {
        val state = _uiState.value
        if (!state.timerRunning) return
        val startMs = state.timerStartMs
        val endMs = System.currentTimeMillis()
        val mins = ((endMs - startMs) / 60_000L).toInt().coerceAtLeast(1)
        val startStr = DateUtils.formatTimeMillis(startMs)
        val endStr = DateUtils.formatTimeMillis(endMs)
        cancelReadingTimer(silent = true)
        openNewRecordEditor(
            dateStr = DateUtils.todayStr(),
            prefillMins = mins,
            prefillStart = startStr,
            prefillEnd = endStr
        )
    }

    fun cancelReadingTimer(silent: Boolean = false) {
        timerJob?.cancel()
        timerJob = null
        _uiState.update { it.copy(timerRunning = false, timerStartMs = 0L, timerElapsedSec = 0L) }
        if (!silent) showMessage("已取消本次计时")
    }

    // =========================================================================
    // Bookshelf & Periodical Rack
    // =========================================================================
    fun setShelfCategoryFilter(category: String) {
        _uiState.update { it.copy(shelfCategoryFilter = category) }
    }

    fun openAddShelfEditor(type: String) {
        _uiState.update { it.copy(shelfEditorType = type, shelfEditorItem = null) }
    }

    fun openEditShelfEditor(item: ShelfItemEntity) {
        _uiState.update { it.copy(shelfEditorType = item.type, shelfEditorItem = item) }
    }

    fun dismissShelfEditor() {
        _uiState.update { it.copy(shelfEditorType = null, shelfEditorItem = null) }
    }

    fun saveShelfItem(item: ShelfItemEntity, isEdit: Boolean) {
        viewModelScope.launch {
            repository.upsertShelfItem(item)
            _uiState.update { it.copy(shelfEditorType = null, shelfEditorItem = null) }
            val clean = item.title.replace("《", "").replace("》", "")
            showMessage(
                when {
                    isEdit -> "已更新作品信息"
                    item.type == "book" -> "《$clean》已摆上书架！"
                    else -> "《$clean》已上架报刊架！"
                }
            )
        }
    }

    fun openShelfDetail(itemId: String) {
        _uiState.update { it.copy(detailShelfItemId = itemId) }
    }

    fun dismissShelfDetail() {
        _uiState.update { it.copy(detailShelfItemId = null) }
    }

    fun toggleDetailSortAsc() {
        _uiState.update { it.copy(detailSortAsc = !it.detailSortAsc) }
    }

    fun toggleShelfItemStatus(item: ShelfItemEntity) {
        viewModelScope.launch {
            val nextStatus = if (item.status == "finished") "reading" else "finished"
            repository.upsertShelfItem(item.copy(status = nextStatus))
            showMessage(if (nextStatus == "finished") "已标记为「已读完」" else "已恢复为「正在读」")
        }
    }

    fun deleteShelfItem(itemId: String) {
        viewModelScope.launch {
            repository.deleteShelfItem(itemId)
            _uiState.update { it.copy(detailShelfItemId = null) }
            showMessage("已移出书架")
        }
    }

    // =========================================================================
    // Medals & Reports
    // =========================================================================
    fun setMedalFilter(filterId: String) {
        _uiState.update { it.copy(medalFilter = filterId) }
    }

    fun toggleMedalFlip(dateStr: String) {
        _uiState.update { state ->
            val next = if (dateStr in state.flippedMedals) {
                state.flippedMedals - dateStr
            } else {
                state.flippedMedals + dateStr
            }
            state.copy(flippedMedals = next)
        }
    }

    fun setReportPeriod(period: ReportPeriod) {
        _uiState.update { it.copy(reportPeriod = period, reportOffset = 0) }
    }

    fun shiftReportOffset(delta: Int) {
        _uiState.update { it.copy(reportOffset = it.reportOffset + delta) }
    }

    // =========================================================================
    // Dialogs, Notifications & Reset
    // =========================================================================
    fun setShowGoalDialog(show: Boolean) {
        _uiState.update { it.copy(showGoalDialog = show) }
    }

    fun openNotificationCenter() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
        _uiState.update { it.copy(showNotificationDialog = true) }
    }

    fun dismissNotificationCenter() {
        _uiState.update { it.copy(showNotificationDialog = false) }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repository.clearNotifications()
            _uiState.update { it.copy(showNotificationDialog = false) }
            showMessage("已清空推送消息")
        }
    }

    fun testPushNotification() {
        val goal = preferences.value.dailyGoal
        val tier = MedalTier.forDuration(goal.coerceAtLeast(60))
        triggerAchievementPush(
            title = "测试推送 · 获得「${tier.title}」",
            message = "每日 $goal 分钟阅读挑战已达成！点击立即前往勋章墙翻转查看。",
            tier = tier
        )
    }

    fun triggerAchievementPush(title: String, message: String, tier: MedalTier) {
        _uiState.update { it.copy(headsUpPush = HeadsUpPush(title, message, tier)) }
        pushHideJob?.cancel()
        pushHideJob = viewModelScope.launch {
            delay(6500L)
            _uiState.update { it.copy(headsUpPush = null) }
        }
        postSystemNotificationIfPermitted(title, message)
    }

    fun dismissHeadsUpPush() {
        pushHideJob?.cancel()
        _uiState.update { it.copy(headsUpPush = null) }
    }

    fun resetToSeedData() {
        viewModelScope.launch {
            repository.resetToSeedData()
            _uiState.update {
                it.copy(
                    flippedMedals = emptySet(),
                    activeTab = MainTab.CALENDAR,
                    selectedDate = DateUtils.todayStr(),
                    calYear = DateUtils.currentYear(),
                    calMonth0 = DateUtils.currentMonth0()
                )
            }
            showMessage("已恢复年轮初始示例数据")
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                appContext.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = appContext.getString(R.string.notification_channel_desc)
            }
            val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    private fun postSystemNotificationIfPermitted(title: String, message: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        try {
            val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher_round)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(appContext).notify(System.currentTimeMillis().toInt(), notification)
        } catch (_: SecurityException) {
            // Permission not granted; in-app heads-up banner still shown.
        }
    }

    companion object {
        private const val CHANNEL_ID = "nianlun_achievement_channel"
    }
}
