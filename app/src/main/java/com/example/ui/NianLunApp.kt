package com.example.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DateUtils
import com.example.data.ReadingRecordEntity
import com.example.data.ShelfItemEntity
import com.example.model.LayoutMode
import com.example.model.MainTab
import com.example.ui.components.BookTreeRingMark
import com.example.ui.components.HeadsUpPushBanner
import com.example.ui.components.LiveTimerBanner
import com.example.ui.components.MinimalSplashOverlay
import com.example.ui.dialogs.GoalEditorDialog
import com.example.ui.dialogs.ImportBackupDialog
import com.example.ui.dialogs.NotificationCenterDialog
import com.example.ui.dialogs.RecordEditorDialog
import com.example.ui.dialogs.ReminderEditorDialog
import com.example.ui.dialogs.ShelfDetailDialog
import com.example.ui.dialogs.ShelfEditorDialog
import com.example.ui.screens.BookshelfScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.MedalsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LocalNianLunStyle
import com.example.viewmodel.NianLunViewModel
import kotlinx.coroutines.delay

@Composable
fun NianLunApp(viewModel: NianLunViewModel) {
    val context = LocalContext.current
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val records by viewModel.records.collectAsStateWithLifecycle()
    val shelfItems by viewModel.shelfItems.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val eraStyle = LocalNianLunStyle.current

    // Minimal clean splash screen (850ms gentle reveal)
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(850L)
        showSplash = false
    }

    // Snackbar host
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Back handler: return to Calendar from secondary tabs
    BackHandler(enabled = uiState.activeTab != MainTab.CALENDAR) {
        viewModel.selectTab(MainTab.CALENDAR)
    }

    // Android 13+ notification permission launcher
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.showMessage(
            if (granted) "已开启系统推送通知权限！" else "未授予系统通知权限，可能无法在后台收到定时提醒"
        )
    }

    fun requestSystemNotificationPermission(silentIfAlreadyGranted: Boolean = false) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val alreadyGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (alreadyGranted) {
                if (!silentIfAlreadyGranted) viewModel.showMessage("系统通知权限已开启")
            } else {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            if (!silentIfAlreadyGranted) viewModel.showMessage("当前安卓版本已默认开启系统通知支持")
        }
    }

    // Zero-permission SAF JSON file export
    val createJsonFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                val json = viewModel.buildBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                viewModel.showMessage("已成功导出年轮 JSON 备份文件")
            } catch (_: Exception) {
                viewModel.showMessage("保存 JSON 文件失败，请重试")
            }
        }
    }

    // Zero-permission SAF JSON file import
    var pendingImportReplace by remember { mutableStateOf(false) }
    val openJsonFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val text = context.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader(Charsets.UTF_8).readText()
                }
                if (text != null) {
                    viewModel.importBackupJson(text, pendingImportReplace)
                } else {
                    viewModel.showMessage("无法读取所选文件内容")
                }
            } catch (_: Exception) {
                viewModel.showMessage("读取备份文件失败，请确认文件为有效的 JSON")
            }
        }
    }

    fun shareBackupViaSheet() {
        val json = viewModel.buildBackupJson()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_SUBJECT, "年轮阅读备份_${DateUtils.todayStr()}.json")
            putExtra(Intent.EXTRA_TEXT, json)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "分享年轮 JSON 备份"))
            viewModel.showMessage("已生成年轮 JSON 备份文本")
        } catch (_: Exception) {
            viewModel.showMessage("备份数据已准备就绪")
        }
    }

    // Confirm dialogs state
    var pendingDeleteRecord by remember { mutableStateOf<ReadingRecordEntity?>(null) }
    var pendingDeleteShelf by remember { mutableStateOf<ShelfItemEntity?>(null) }
    var showConfirmReset by remember { mutableStateOf(false) }

    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }
    val todaySummary = remember(records, preferences.dailyGoal) {
        viewModel.summarizeDay(DateUtils.todayStr(), records, preferences.dailyGoal)
    }
    val selectedDaySummary = remember(records, preferences.dailyGoal, uiState.selectedDate) {
        viewModel.summarizeDay(uiState.selectedDate, records, preferences.dailyGoal)
    }
    val streakDays = remember(records) { viewModel.computeStreak(records) }
    val earnedMedals = remember(records, preferences.dailyGoal) {
        viewModel.computeAllMedals(records, preferences.dailyGoal)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val detectedWidthDp = maxWidth.value.toInt()
            val isTablet = when (preferences.layoutMode) {
                LayoutMode.AUTO -> maxWidth >= 840.dp
                LayoutMode.PHONE -> false
                LayoutMode.TABLET -> true
            }
            val layoutLabel = if (isTablet) "平板视图" else "手机视图"

            val mainBody: @Composable (Modifier) -> Unit = { bodyModifier ->
                Column(
                    modifier = bodyModifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    NianLunTopBar(
                        title = uiState.activeTab.topBarTitle,
                        subtitle = "Material You · $layoutLabel",
                        showBrandLogo = !isTablet,
                        isDark = eraStyle.isDark,
                        unreadNotifCount = unreadCount,
                        onCycleLayout = { viewModel.cycleLayoutMode() },
                        onOpenNotifications = { viewModel.openNotificationCenter() },
                        onToggleDarkMode = { viewModel.toggleDarkLightQuick(eraStyle.isDark) }
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 1240.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(
                                    horizontal = if (isTablet) 24.dp else 16.dp,
                                    vertical = 16.dp
                                ),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (uiState.timerRunning) {
                                LiveTimerBanner(
                                    elapsedSeconds = uiState.timerElapsedSec,
                                    onFinish = { viewModel.finishReadingTimer() },
                                    onCancel = { viewModel.cancelReadingTimer() }
                                )
                            }

                            when (uiState.activeTab) {
                                MainTab.CALENDAR -> CalendarScreen(
                                    isTablet = isTablet,
                                    dailyGoal = preferences.dailyGoal,
                                    todaySummary = todaySummary,
                                    streakDays = streakDays,
                                    timerRunning = uiState.timerRunning,
                                    calYear = uiState.calYear,
                                    calMonth0 = uiState.calMonth0,
                                    selectedDate = uiState.selectedDate,
                                    selectedDaySummary = selectedDaySummary,
                                    daySummaryProvider = { dateStr ->
                                        viewModel.summarizeDay(dateStr, records, preferences.dailyGoal)
                                    },
                                    onAddRecordForDate = { d -> viewModel.openNewRecordEditor(dateStr = d) },
                                    onEditRecord = { rec -> viewModel.openEditRecordEditor(rec) },
                                    onDeleteRecord = { rec -> pendingDeleteRecord = rec },
                                    onStartTimer = { viewModel.startReadingTimer() },
                                    onOpenGoalDialog = { viewModel.setShowGoalDialog(true) },
                                    onOpenReminderDialog = { viewModel.setShowReminderDialog(true) },
                                    onShiftMonth = { delta -> viewModel.shiftMonth(delta) },
                                    onJumpToday = { viewModel.jumpToToday() },
                                    onSelectDate = { d -> viewModel.selectDate(d) }
                                )

                                MainTab.BOOKSHELF -> BookshelfScreen(
                                    isTablet = isTablet,
                                    shelfItems = shelfItems,
                                    records = records,
                                    selectedCategory = uiState.shelfCategoryFilter,
                                    onSelectCategory = { viewModel.setShelfCategoryFilter(it) },
                                    onAddBook = { viewModel.openAddShelfEditor("book") },
                                    onAddPeriodical = { viewModel.openAddShelfEditor("periodical") },
                                    onClickItem = { viewModel.openShelfDetail(it.id) }
                                )

                                MainTab.MEDALS -> MedalsScreen(
                                    isTablet = isTablet,
                                    medals = earnedMedals,
                                    selectedFilter = uiState.medalFilter,
                                    flippedDates = uiState.flippedMedals,
                                    onSelectFilter = { viewModel.setMedalFilter(it) },
                                    onToggleFlip = { viewModel.toggleMedalFlip(it) },
                                    onJumpToDate = { viewModel.jumpToDateFromOutside(it) },
                                    onGoCheckIn = {
                                        viewModel.selectTab(MainTab.CALENDAR)
                                        viewModel.openNewRecordEditor(DateUtils.todayStr())
                                    }
                                )

                                MainTab.REPORTS -> ReportsScreen(
                                    isTablet = isTablet,
                                    reportPeriod = uiState.reportPeriod,
                                    reportOffset = uiState.reportOffset,
                                    dailyGoal = preferences.dailyGoal,
                                    daySummaryProvider = { dateStr ->
                                        viewModel.summarizeDay(dateStr, records, preferences.dailyGoal)
                                    },
                                    onChangePeriod = { viewModel.setReportPeriod(it) },
                                    onShiftOffset = { viewModel.shiftReportOffset(it) }
                                )

                                MainTab.SETTINGS -> SettingsScreen(
                                    isTablet = isTablet,
                                    detectedWindowWidthDp = detectedWidthDp,
                                    preferences = preferences,
                                    reminders = reminders,
                                    onSelectTheme = { viewModel.setThemePreference(it) },
                                    onToggleDynamicColor = { viewModel.setUseDynamicColor(it) },
                                    onSelectLayoutMode = { viewModel.setLayoutMode(it) },
                                    onUpdateDailyGoal = { viewModel.updateDailyGoal(it) },
                                    onOpenAddReminder = { viewModel.setShowReminderDialog(true) },
                                    onToggleReminder = { id, enabled ->
                                        if (enabled) requestSystemNotificationPermission(silentIfAlreadyGranted = true)
                                        viewModel.toggleReminder(id, enabled)
                                    },
                                    onDeleteReminder = { viewModel.deleteReminder(it) },
                                    onRequestNotificationPermission = { requestSystemNotificationPermission() },
                                    onTestPush = { viewModel.testPushNotification() },
                                    onSaveBackupFile = {
                                        createJsonFileLauncher.launch("年轮备份_${DateUtils.todayStr()}.json")
                                    },
                                    onShareBackupJson = { shareBackupViaSheet() },
                                    onOpenImportDialog = { viewModel.setShowImportDialog(true) },
                                    onRequestResetData = { showConfirmReset = true }
                                )
                            }

                            Spacer(Modifier.height(if (isTablet) 24.dp else 80.dp))
                        }
                    }
                }
            }

            if (isTablet) {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NianLunNavigationRail(
                            activeTab = uiState.activeTab,
                            isDark = eraStyle.isDark,
                            onSelectTab = { viewModel.selectTab(it) },
                            onAddRecord = { viewModel.openNewRecordEditor() },
                            onToggleDarkMode = { viewModel.toggleDarkLightQuick(eraStyle.isDark) }
                        )
                        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        mainBody(
                            Modifier
                                .weight(1f)
                                .navigationBarsPadding()
                        )
                    }
                }
            } else {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                    floatingActionButton = {
                        ExtendedFloatingActionButton(
                            onClick = { viewModel.openNewRecordEditor() },
                            shape = RoundedCornerShape(eraStyle.fabRadius),
                            containerColor = eraStyle.fabBg,
                            contentColor = eraStyle.fabFg,
                            icon = { Icon(Icons.Default.Add, contentDescription = null) },
                            text = { Text("记一笔", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("phone_fab_add")
                        )
                    },
                    bottomBar = {
                        NianLunBottomBar(
                            activeTab = uiState.activeTab,
                            onSelectTab = { viewModel.selectTab(it) }
                        )
                    }
                ) { innerPadding ->
                    mainBody(Modifier.padding(bottom = innerPadding.calculateBottomPadding()))
                }
            }
        }

        HeadsUpPushBanner(
            push = uiState.headsUpPush,
            onViewMedals = {
                viewModel.dismissHeadsUpPush()
                viewModel.selectTab(MainTab.MEDALS)
            },
            onDismiss = { viewModel.dismissHeadsUpPush() },
            modifier = Modifier.align(Alignment.TopCenter)
        )

        MinimalSplashOverlay(visible = showSplash)
    }

    // =========================================================================
    // Active Dialogs
    // =========================================================================
    uiState.recordEditorDraft?.let { draft ->
        RecordEditorDialog(
            initialDraft = draft,
            shelfItems = shelfItems,
            onDismiss = { viewModel.dismissRecordEditor() },
            onSave = { viewModel.saveRecord(it) }
        )
    }

    if (uiState.showReminderDialog) {
        ReminderEditorDialog(
            onDismiss = { viewModel.setShowReminderDialog(false) },
            onSave = { mode, hour, minute, label ->
                requestSystemNotificationPermission(silentIfAlreadyGranted = true)
                viewModel.addReadingReminder(mode, hour, minute, label)
            }
        )
    }

    if (uiState.showImportDialog) {
        ImportBackupDialog(
            onDismiss = { viewModel.setShowImportDialog(false) },
            onPickJsonFile = { replace ->
                pendingImportReplace = replace
                openJsonFileLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            },
            onImportRawJson = { raw, replace ->
                viewModel.importBackupJson(raw, replace)
            }
        )
    }

    if (uiState.showGoalDialog) {
        GoalEditorDialog(
            currentGoal = preferences.dailyGoal,
            onDismiss = { viewModel.setShowGoalDialog(false) },
            onSave = { mins ->
                viewModel.updateDailyGoal(mins)
                viewModel.setShowGoalDialog(false)
                viewModel.showMessage("每日阅读挑战已更新为 $mins 分钟")
            }
        )
    }

    if (uiState.showNotificationDialog) {
        NotificationCenterDialog(
            notifications = notifications,
            onDismiss = { viewModel.dismissNotificationCenter() },
            onClear = { viewModel.clearNotifications() }
        )
    }

    uiState.shelfEditorType?.let { type ->
        val existingCats = shelfItems
            .filter { it.type == type }
            .map { it.category }
            .filter { it.isNotBlank() }
        ShelfEditorDialog(
            initialType = type,
            existingItem = uiState.shelfEditorItem,
            existingCategories = existingCats,
            onDismiss = { viewModel.dismissShelfEditor() },
            onSave = { item, isEdit -> viewModel.saveShelfItem(item, isEdit) }
        )
    }

    uiState.detailShelfItemId?.let { detailId ->
        val item = shelfItems.firstOrNull { it.id == detailId }
        if (item != null) {
            ShelfDetailDialog(
                item = item,
                records = records,
                sortAsc = uiState.detailSortAsc,
                onToggleSort = { viewModel.toggleDetailSortAsc() },
                onDismiss = { viewModel.dismissShelfDetail() },
                onLogReading = {
                    viewModel.dismissShelfDetail()
                    viewModel.openNewRecordEditor(dateStr = DateUtils.todayStr(), shelfItem = item)
                },
                onToggleStatus = { viewModel.toggleShelfItemStatus(item) },
                onEdit = {
                    viewModel.dismissShelfDetail()
                    viewModel.openEditShelfEditor(item)
                },
                onDelete = { pendingDeleteShelf = item },
                onJumpToDate = { d -> viewModel.jumpToDateFromOutside(d) },
                onEditRecord = { rec ->
                    viewModel.dismissShelfDetail()
                    viewModel.openEditRecordEditor(rec)
                }
            )
        }
    }

    pendingDeleteRecord?.let { rec ->
        AlertDialog(
            onDismissRequest = { pendingDeleteRecord = null },
            title = { Text("删除阅读记录") },
            text = { Text("确定要删除《${rec.book.replace("《", "").replace("》", "")}》这条阅读记录吗？若删除后当日时长低于挑战目标，对应勋章也会同步撤回。") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteRecord(rec.id)
                        pendingDeleteRecord = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) { Text("确认删除") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteRecord = null }) { Text("取消") }
            }
        )
    }

    pendingDeleteShelf?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDeleteShelf = null },
            title = { Text(if (item.type == "book") "移出书架" else "移出报刊架") },
            text = { Text("确定要将 ${item.title} 移出吗？（日历中的历史阅读记录将会保留）") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteShelfItem(item.id)
                        pendingDeleteShelf = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) { Text("确认移出") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteShelf = null }) { Text("取消") }
            }
        )
    }

    if (showConfirmReset) {
        AlertDialog(
            onDismissRequest = { showConfirmReset = false },
            title = { Text("重置示例数据") },
            text = { Text("将恢复初始示例阅读记录与默认设置，当前自定义的记录将被覆盖，是否继续？") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetToSeedData()
                        showConfirmReset = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) { Text("确认重置") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmReset = false }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun NianLunTopBar(
    title: String,
    subtitle: String,
    showBrandLogo: Boolean,
    isDark: Boolean,
    unreadNotifCount: Int,
    onCycleLayout: () -> Unit,
    onOpenNotifications: () -> Unit,
    onToggleDarkMode: () -> Unit
) {
    val eraStyle = LocalNianLunStyle.current

    Surface(
        color = eraStyle.topBarBg,
        contentColor = eraStyle.topBarFg,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(64.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (showBrandLogo) {
                    BookTreeRingMark(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = eraStyle.topBarFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onCycleLayout,
                    modifier = Modifier.testTag("topbar_layout_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Devices,
                        contentDescription = "切换手机或平板视图",
                        tint = eraStyle.topBarFg
                    )
                }
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("topbar_notif_btn")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadNotifCount > 0) {
                                Badge {
                                    Text(if (unreadNotifCount > 9) "9+" else "$unreadNotifCount")
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "推送消息中心",
                            tint = eraStyle.topBarFg
                        )
                    }
                }
                IconButton(
                    onClick = onToggleDarkMode,
                    modifier = Modifier.testTag("topbar_theme_btn")
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "切换深色或浅色模式",
                        tint = eraStyle.topBarFg
                    )
                }
            }
        }
    }
}

@Composable
private fun NianLunBottomBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val eraStyle = LocalNianLunStyle.current

    NavigationBar(
        containerColor = eraStyle.navBg,
        tonalElevation = 2.dp
    ) {
        MainTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val (filledIcon, outlinedIcon) = tabIcons(tab)
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) filledIcon else outlinedIcon,
                        contentDescription = tab.navLabel
                    )
                },
                label = {
                    Text(
                        text = tab.navLabel,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = eraStyle.navIndicatorFg,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = eraStyle.navIndicatorBg,
                    unselectedIconColor = eraStyle.navUnselectedFg,
                    unselectedTextColor = eraStyle.navUnselectedFg
                ),
                modifier = Modifier.testTag("bottom_nav_${tab.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun NianLunNavigationRail(
    activeTab: MainTab,
    isDark: Boolean,
    onSelectTab: (MainTab) -> Unit,
    onAddRecord: () -> Unit,
    onToggleDarkMode: () -> Unit
) {
    val eraStyle = LocalNianLunStyle.current

    NavigationRail(
        containerColor = eraStyle.navBg,
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding(),
        header = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 8.dp, bottom = 10.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onSelectTab(MainTab.CALENDAR) }
                ) {
                    BookTreeRingMark(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "年轮",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                FloatingActionButton(
                    onClick = onAddRecord,
                    shape = RoundedCornerShape(eraStyle.fabRadius),
                    containerColor = eraStyle.fabBg,
                    contentColor = eraStyle.fabFg,
                    modifier = Modifier.testTag("rail_fab_add")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "添加阅读记录")
                }
            }
        }
    ) {
        MainTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val (filledIcon, outlinedIcon) = tabIcons(tab)
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) filledIcon else outlinedIcon,
                        contentDescription = tab.navLabel
                    )
                },
                label = {
                    Text(
                        text = if (tab == MainTab.MEDALS) "勋章墙" else tab.navLabel,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = eraStyle.navIndicatorFg,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = eraStyle.navIndicatorBg,
                    unselectedIconColor = eraStyle.navUnselectedFg,
                    unselectedTextColor = eraStyle.navUnselectedFg
                ),
                modifier = Modifier.testTag("rail_nav_${tab.name.lowercase()}")
            )
        }

        Spacer(Modifier.weight(1f))

        IconButton(
            onClick = onToggleDarkMode,
            modifier = Modifier
                .padding(bottom = 12.dp)
                .testTag("rail_theme_btn")
        ) {
            Icon(
                imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = "切换深色或浅色模式",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun tabIcons(tab: MainTab): Pair<ImageVector, ImageVector> = when (tab) {
    MainTab.CALENDAR -> Icons.Filled.CalendarMonth to Icons.Outlined.CalendarMonth
    MainTab.BOOKSHELF -> Icons.Filled.AutoStories to Icons.Outlined.AutoStories
    MainTab.MEDALS -> Icons.Filled.WorkspacePremium to Icons.Outlined.WorkspacePremium
    MainTab.REPORTS -> Icons.Filled.BarChart to Icons.Outlined.BarChart
    MainTab.SETTINGS -> Icons.Filled.Settings to Icons.Outlined.Settings
}
