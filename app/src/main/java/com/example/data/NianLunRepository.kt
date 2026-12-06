package com.example.data

import android.content.Context
import androidx.core.content.edit
import com.example.model.ImportResult
import com.example.model.LayoutMode
import com.example.model.ReadingReminder
import com.example.model.ReminderMode
import com.example.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class UserPreferences(
    val dailyGoal: Int = 30,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val layoutMode: LayoutMode = LayoutMode.AUTO,
    val useDynamicColor: Boolean = false
)

class NianLunRepository(
    context: Context,
    private val db: NianLunDatabase
) {
    private val prefs = context.getSharedPreferences("nianlun_prefs", Context.MODE_PRIVATE)
    private val recordDao = db.readingRecordDao()
    private val shelfDao = db.shelfItemDao()
    private val notificationDao = db.notificationDao()

    private val _preferences = MutableStateFlow(readPrefs())
    val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    private val _reminders = MutableStateFlow(readReminders())
    val reminders: StateFlow<List<ReadingReminder>> = _reminders.asStateFlow()

    val records: Flow<List<ReadingRecordEntity>> = recordDao.observeAll()
    val shelfItems: Flow<List<ShelfItemEntity>> = shelfDao.observeAll()
    val notifications: Flow<List<NotificationEntity>> = notificationDao.observeAll()

    private fun readPrefs(): UserPreferences {
        return UserPreferences(
            dailyGoal = prefs.getInt(KEY_DAILY_GOAL, 30).coerceIn(5, 360),
            themePreference = ThemePreference.fromId(
                prefs.getString(KEY_THEME, ThemePreference.SYSTEM.id) ?: ThemePreference.SYSTEM.id
            ),
            layoutMode = LayoutMode.fromId(
                prefs.getString(KEY_LAYOUT, LayoutMode.AUTO.id) ?: LayoutMode.AUTO.id
            ),
            useDynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, false)
        )
    }

    fun updatePreferences(transform: (UserPreferences) -> UserPreferences) {
        val next = transform(_preferences.value)
        _preferences.value = next
        prefs.edit {
            putInt(KEY_DAILY_GOAL, next.dailyGoal)
            putString(KEY_THEME, next.themePreference.id)
            putString(KEY_LAYOUT, next.layoutMode.id)
            putBoolean(KEY_DYNAMIC_COLOR, next.useDynamicColor)
        }
    }

    private fun readReminders(): List<ReadingReminder> {
        val raw = prefs.getString(KEY_REMINDERS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val id = obj.optString("id", "").ifBlank { return@mapNotNull null }
                ReadingReminder(
                    id = id,
                    mode = ReminderMode.fromId(obj.optString("mode", ReminderMode.DAILY.id)),
                    hour = obj.optInt("hour", 21).coerceIn(0, 23),
                    minute = obj.optInt("minute", 0).coerceIn(0, 59),
                    label = obj.optString("label", ""),
                    targetDate = obj.optString("targetDate", ""),
                    enabled = obj.optBoolean("enabled", true)
                )
            }.sortedWith(compareBy<ReadingReminder> { it.mode.ordinal }.thenBy { it.hour * 60 + it.minute })
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveReminders(list: List<ReadingReminder>) {
        val sorted = list.sortedWith(
            compareBy<ReadingReminder> { it.mode.ordinal }.thenBy { it.hour * 60 + it.minute }
        )
        _reminders.value = sorted
        val arr = JSONArray()
        sorted.forEach { r ->
            arr.put(JSONObject().apply {
                put("id", r.id)
                put("mode", r.mode.id)
                put("hour", r.hour)
                put("minute", r.minute)
                put("label", r.label)
                put("targetDate", r.targetDate)
                put("enabled", r.enabled)
            })
        }
        prefs.edit { putString(KEY_REMINDERS, arr.toString()) }
    }

    suspend fun ensureSeeded() {
        if (!prefs.getBoolean(KEY_SEEDED, false)) {
            seedInitialData()
            prefs.edit { putBoolean(KEY_SEEDED, true) }
        }
    }

    suspend fun resetToSeedData() {
        recordDao.deleteAll()
        shelfDao.deleteAll()
        notificationDao.deleteAll()
        seedInitialData()
        updatePreferences { it.copy(dailyGoal = 30) }
    }

    private suspend fun seedInitialData() {
        val today = DateUtils.todayStr()
        val nowMs = System.currentTimeMillis()

        val sampleRecords = listOf(
            ReadingRecordEntity(
                id = "rec_seed_1",
                date = today,
                startTime = "07:20",
                endTime = "07:40",
                book = "《瓦尔登湖》",
                pages = 18,
                duration = 20,
                mood = "serene",
                location = "家中阳台书桌",
                isFinished = false,
                notes = "清晨读梭罗写林中晨曦，内心像湖面一样平静下来。再读10分钟就能点亮今日年轮勋章！",
                shelfItemId = "shelf_book_1"
            ),
            ReadingRecordEntity(
                id = "rec_seed_2",
                date = DateUtils.addDays(today, -1),
                startTime = "20:15",
                endTime = "21:25",
                book = "《三体 · 黑暗森林》",
                pages = 56,
                duration = 70,
                mood = "excited",
                location = "诚品书店角落",
                isFinished = true,
                notes = "水滴突破联合舰队的描写震撼至极，一口气读完大结局，久久不能平静。",
                shelfItemId = "shelf_book_2"
            ),
            ReadingRecordEntity(
                id = "rec_seed_3",
                date = DateUtils.addDays(today, -2),
                startTime = "12:30",
                endTime = "13:05",
                book = "《长安的荔枝》",
                pages = 34,
                duration = 35,
                mood = "inspired",
                location = "公司附近咖啡馆",
                isFinished = true,
                notes = "李善德用项目管理思维测算荔枝转运路线，午休间一口气读完，幽默又极具启发。",
                shelfItemId = "shelf_book_3"
            ),
            ReadingRecordEntity(
                id = "rec_seed_4",
                date = DateUtils.addDays(today, -3),
                startTime = "21:00",
                endTime = "22:35",
                book = "《人类简史》",
                pages = 68,
                duration = 95,
                mood = "thoughtful",
                location = "卧室暖灯下",
                isFinished = false,
                notes = "认知革命让虚构的故事凝聚起庞大群体，重新审视了历史与信任的本质。",
                shelfItemId = "shelf_book_4"
            ),
            ReadingRecordEntity(
                id = "rec_seed_5",
                date = DateUtils.addDays(today, -5),
                startTime = "19:30",
                endTime = "20:10",
                book = "《山茶文具店》",
                pages = 42,
                duration = 40,
                mood = "warm",
                location = "雨夜书房",
                isFinished = true,
                notes = "代笔人的每一封信都藏着温柔的体贴，冬夜读完最后一章格外治愈。",
                shelfItemId = "shelf_book_5"
            ),
            ReadingRecordEntity(
                id = "rec_seed_6",
                date = DateUtils.addDays(today, -7),
                startTime = "14:00",
                endTime = "16:10",
                book = "《百年孤独》",
                pages = 82,
                duration = 130,
                mood = "thoughtful",
                location = "市立图书馆三楼窗边",
                isFinished = false,
                notes = "周日下午沉浸在马孔多的家族轮回里，魔幻与现实交织得令人沉醉。",
                shelfItemId = "shelf_book_6"
            ),
            ReadingRecordEntity(
                id = "rec_seed_7",
                date = DateUtils.addDays(today, -10),
                startTime = "22:10",
                endTime = "22:30",
                book = "《设计心理学》",
                pages = 16,
                duration = 20,
                mood = "mellow",
                location = "",
                isFinished = false,
                notes = "睡前翻阅了关于示能与反馈的章节，虽有些倦意但仍收获满满。",
                shelfItemId = "shelf_book_7"
            ),
            ReadingRecordEntity(
                id = "rec_seed_8",
                date = DateUtils.addDays(today, -12),
                startTime = "08:00",
                endTime = "08:50",
                book = "《设计心理学》",
                pages = 44,
                duration = 50,
                mood = "inspired",
                location = "地铁通勤路上",
                isFinished = false,
                notes = "好的设计应当像自然直觉一样无需说明书，很适合日常观察。",
                shelfItemId = "shelf_book_7"
            ),
            ReadingRecordEntity(
                id = "rec_seed_9",
                date = DateUtils.addDays(today, -4),
                startTime = "08:15",
                endTime = "08:45",
                book = "《三联生活周刊》",
                pages = 28,
                duration = 30,
                mood = "inspired",
                location = "巷口早餐店",
                isFinished = true,
                notes = "本期关于城市慢生活与独立书店的深度专题很有温度，配着热豆浆一口气读完。",
                shelfItemId = "shelf_paper_1"
            ),
            ReadingRecordEntity(
                id = "rec_seed_10",
                date = DateUtils.addDays(today, -6),
                startTime = "12:40",
                endTime = "13:10",
                book = "《科学人》",
                pages = 22,
                duration = 30,
                mood = "serene",
                location = "公园长椅",
                isFinished = true,
                notes = "深空望远镜最新观测成果图文并茂，读完对宇宙尺度有了新的敬畏。",
                shelfItemId = "shelf_paper_2"
            )
        )

        val sampleShelf = listOf(
            ShelfItemEntity("shelf_book_1", "book", "《瓦尔登湖》", "亨利·戴维·梭罗", "", "", "文学散文", "reading", "#34693F", DateUtils.addDays(today, -15)),
            ShelfItemEntity("shelf_book_2", "book", "《三体 · 黑暗森林》", "刘慈欣", "", "", "科幻奇幻", "finished", "#1E40AF", DateUtils.addDays(today, -14)),
            ShelfItemEntity("shelf_book_3", "book", "《长安的荔枝》", "马伯庸", "", "", "文学散文", "finished", "#9A3412", DateUtils.addDays(today, -11)),
            ShelfItemEntity("shelf_book_4", "book", "《人类简史》", "尤瓦尔·赫拉利", "", "", "人文社科", "reading", "#B45309", DateUtils.addDays(today, -10)),
            ShelfItemEntity("shelf_book_5", "book", "《山茶文具店》", "小川糸", "", "", "治愈生活", "finished", "#0F766E", DateUtils.addDays(today, -9)),
            ShelfItemEntity("shelf_book_6", "book", "《百年孤独》", "加西亚·马尔克斯", "", "", "文学散文", "reading", "#6D28D9", DateUtils.addDays(today, -8)),
            ShelfItemEntity("shelf_book_7", "book", "《设计心理学》", "唐·诺曼", "", "", "设计心理", "reading", "#334155", DateUtils.addDays(today, -13)),
            ShelfItemEntity("shelf_paper_1", "periodical", "《三联生活周刊》", "", "生活·读书·新知三联书店", "2026年11月 第47期", "文化周刊", "finished", "#BE123C", DateUtils.addDays(today, -5)),
            ShelfItemEntity("shelf_paper_2", "periodical", "《科学人》", "", "远流出版公司", "2026年12月号", "科学前沿", "finished", "#0369A1", DateUtils.addDays(today, -6)),
            ShelfItemEntity("shelf_paper_3", "periodical", "《联合报 · 副刊》", "", "联合报系", "$today 晨报", "新闻副刊", "reading", "#0F766E", DateUtils.addDays(today, -1))
        )

        val sampleNotifications = listOf(
            NotificationEntity(
                id = "ntf_seed_1",
                date = DateUtils.addDays(today, -1),
                title = "挑战达成 · 解锁「静林霜银轮」",
                message = "你在 ${DateUtils.addDays(today, -1)} 累计阅读 70 分钟，成功达成 30 分钟每日挑战！",
                timeLabel = "昨天 21:25",
                isRead = false,
                createdAtMs = nowMs - 86_400_000L
            ),
            NotificationEntity(
                id = "ntf_seed_2",
                date = DateUtils.addDays(today, -3),
                title = "挑战达成 · 解锁「琥珀金轮章」",
                message = "你在 ${DateUtils.addDays(today, -3)} 累计阅读 95 分钟，专注时光刻入年轮！",
                timeLabel = "3天前 22:35",
                isRead = true,
                createdAtMs = nowMs - 259_200_000L
            )
        )

        recordDao.upsertAll(sampleRecords)
        shelfDao.upsertAll(sampleShelf)
        notificationDao.upsertAll(sampleNotifications)
    }

    suspend fun upsertRecord(record: ReadingRecordEntity) = recordDao.upsert(record)
    suspend fun deleteRecord(id: String) = recordDao.deleteById(id)

    suspend fun upsertShelfItem(item: ShelfItemEntity) = shelfDao.upsert(item)
    suspend fun deleteShelfItem(id: String) = shelfDao.deleteById(id)

    suspend fun addNotification(notification: NotificationEntity) = notificationDao.upsert(notification)
    suspend fun markAllNotificationsRead() = notificationDao.markAllRead()
    suspend fun clearNotifications() = notificationDao.deleteAll()

    fun buildBackupJson(
        records: List<ReadingRecordEntity>,
        shelfItems: List<ShelfItemEntity>,
        reminders: List<ReadingReminder> = _reminders.value
    ): String {
        val root = JSONObject()
        root.put("app", "年轮")
        root.put("version", 2)
        root.put("exportedAt", DateUtils.todayStr())
        root.put("dailyGoal", _preferences.value.dailyGoal)

        val recArr = JSONArray()
        records.forEach { r ->
            recArr.put(JSONObject().apply {
                put("id", r.id)
                put("date", r.date)
                put("startTime", r.startTime)
                put("endTime", r.endTime)
                put("book", r.book)
                put("pages", r.pages)
                put("duration", r.duration)
                put("mood", r.mood)
                put("location", r.location)
                put("isFinished", r.isFinished)
                put("notes", r.notes)
                put("shelfItemId", r.shelfItemId)
            })
        }
        root.put("records", recArr)

        val shelfArr = JSONArray()
        shelfItems.forEach { s ->
            shelfArr.put(JSONObject().apply {
                put("id", s.id)
                put("type", s.type)
                put("title", s.title)
                put("author", s.author)
                put("publisher", s.publisher)
                put("issueTime", s.issueTime)
                put("category", s.category)
                put("status", s.status)
                put("color", s.color)
                put("createdAt", s.createdAt)
            })
        }
        root.put("shelfItems", shelfArr)

        val reminderArr = JSONArray()
        reminders.forEach { rem ->
            reminderArr.put(JSONObject().apply {
                put("id", rem.id)
                put("mode", rem.mode.id)
                put("hour", rem.hour)
                put("minute", rem.minute)
                put("label", rem.label)
                put("targetDate", rem.targetDate)
                put("enabled", rem.enabled)
            })
        }
        root.put("reminders", reminderArr)
        return root.toString(2)
    }

    suspend fun importBackupJson(jsonString: String, replaceExisting: Boolean): ImportResult {
        return try {
            val trimmed = jsonString.trim()
            if (trimmed.isEmpty()) {
                return ImportResult(success = false, errorMessage = "导入内容为空")
            }
            val root = JSONObject(trimmed)
            val recArr = root.optJSONArray("records")
            val shelfArr = root.optJSONArray("shelfItems")
            if (recArr == null && shelfArr == null) {
                return ImportResult(success = false, errorMessage = "未检测到有效的年轮备份数据（缺少 records 或 shelfItems）")
            }

            val parsedRecords = mutableListOf<ReadingRecordEntity>()
            if (recArr != null) {
                for (i in 0 until recArr.length()) {
                    val o = recArr.optJSONObject(i) ?: continue
                    val book = o.optString("book", "").trim()
                    val date = o.optString("date", "").trim()
                    if (book.isEmpty() || !date.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) continue
                    parsedRecords += ReadingRecordEntity(
                        id = o.optString("id", "").ifBlank { "rec_imp_${System.currentTimeMillis()}_$i" },
                        date = date,
                        startTime = o.optString("startTime", "20:00").ifBlank { "20:00" },
                        endTime = o.optString("endTime", "20:30").ifBlank { "20:30" },
                        book = book,
                        pages = o.optInt("pages", 20).coerceAtLeast(1),
                        duration = o.optInt("duration", 30).coerceAtLeast(1),
                        mood = o.optString("mood", "serene").ifBlank { "serene" },
                        location = o.optString("location", ""),
                        isFinished = o.optBoolean("isFinished", false),
                        notes = o.optString("notes", ""),
                        shelfItemId = o.optString("shelfItemId", "")
                    )
                }
            }

            val parsedShelf = mutableListOf<ShelfItemEntity>()
            if (shelfArr != null) {
                for (i in 0 until shelfArr.length()) {
                    val o = shelfArr.optJSONObject(i) ?: continue
                    val title = o.optString("title", "").trim()
                    if (title.isEmpty()) continue
                    val type = if (o.optString("type", "book") == "periodical") "periodical" else "book"
                    parsedShelf += ShelfItemEntity(
                        id = o.optString("id", "").ifBlank { "shelf_imp_${System.currentTimeMillis()}_$i" },
                        type = type,
                        title = title,
                        author = o.optString("author", ""),
                        publisher = o.optString("publisher", ""),
                        issueTime = o.optString("issueTime", ""),
                        category = o.optString("category", if (type == "book") "文学散文" else "文化周刊")
                            .ifBlank { if (type == "book") "文学散文" else "文化周刊" },
                        status = if (o.optString("status", "reading") == "finished") "finished" else "reading",
                        color = o.optString("color", "#34693F").ifBlank { "#34693F" },
                        createdAt = o.optString("createdAt", DateUtils.todayStr()).ifBlank { DateUtils.todayStr() }
                    )
                }
            }

            if (replaceExisting) {
                recordDao.deleteAll()
                shelfDao.deleteAll()
            }
            if (parsedShelf.isNotEmpty()) shelfDao.upsertAll(parsedShelf)
            if (parsedRecords.isNotEmpty()) recordDao.upsertAll(parsedRecords)

            if (root.has("dailyGoal")) {
                val goal = root.optInt("dailyGoal", 30).coerceIn(5, 360)
                updatePreferences { it.copy(dailyGoal = goal) }
            }

            val remArr = root.optJSONArray("reminders")
            if (remArr != null) {
                val importedRem = (0 until remArr.length()).mapNotNull { i ->
                    val o = remArr.optJSONObject(i) ?: return@mapNotNull null
                    val id = o.optString("id", "").ifBlank { "rem_imp_${System.currentTimeMillis()}_$i" }
                    ReadingReminder(
                        id = id,
                        mode = ReminderMode.fromId(o.optString("mode", ReminderMode.DAILY.id)),
                        hour = o.optInt("hour", 21).coerceIn(0, 23),
                        minute = o.optInt("minute", 0).coerceIn(0, 59),
                        label = o.optString("label", ""),
                        targetDate = o.optString("targetDate", ""),
                        enabled = o.optBoolean("enabled", true)
                    )
                }
                if (importedRem.isNotEmpty()) {
                    val merged = if (replaceExisting) {
                        importedRem
                    } else {
                        val byId = _reminders.value.associateBy { it.id }.toMutableMap()
                        importedRem.forEach { byId[it.id] = it }
                        byId.values.toList()
                    }
                    saveReminders(merged)
                }
            }

            ImportResult(
                success = true,
                importedRecords = parsedRecords.size,
                importedShelfItems = parsedShelf.size
            )
        } catch (e: Exception) {
            ImportResult(
                success = false,
                errorMessage = "JSON 格式解析失败：${e.localizedMessage ?: "请检查备份文件是否完整"}"
            )
        }
    }

    companion object {
        private const val KEY_DAILY_GOAL = "daily_goal"
        private const val KEY_THEME = "theme_pref"
        private const val KEY_LAYOUT = "layout_mode"
        private const val KEY_DYNAMIC_COLOR = "use_dynamic_color"
        private const val KEY_SEEDED = "initial_seeded_v1"
        private const val KEY_REMINDERS = "reading_reminders_json"
    }
}
