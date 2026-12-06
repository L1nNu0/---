package com.example.data

import android.content.Context
import androidx.core.content.edit
import com.example.model.AndroidEra
import com.example.model.LayoutMode
import com.example.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class UserPreferences(
    val dailyGoal: Int = 30,
    val era: AndroidEra = AndroidEra.M3,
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

    val records: Flow<List<ReadingRecordEntity>> = recordDao.observeAll()
    val shelfItems: Flow<List<ShelfItemEntity>> = shelfDao.observeAll()
    val notifications: Flow<List<NotificationEntity>> = notificationDao.observeAll()

    private fun readPrefs(): UserPreferences {
        return UserPreferences(
            dailyGoal = prefs.getInt(KEY_DAILY_GOAL, 30).coerceIn(5, 360),
            era = AndroidEra.fromId(prefs.getString(KEY_ERA, AndroidEra.M3.id) ?: AndroidEra.M3.id),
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
            putString(KEY_ERA, next.era.id)
            putString(KEY_THEME, next.themePreference.id)
            putString(KEY_LAYOUT, next.layoutMode.id)
            putBoolean(KEY_DYNAMIC_COLOR, next.useDynamicColor)
        }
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
        shelfItems: List<ShelfItemEntity>
    ): String {
        val root = JSONObject()
        root.put("app", "年轮")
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
        return root.toString(2)
    }

    companion object {
        private const val KEY_DAILY_GOAL = "daily_goal"
        private const val KEY_ERA = "android_era"
        private const val KEY_THEME = "theme_pref"
        private const val KEY_LAYOUT = "layout_mode"
        private const val KEY_DYNAMIC_COLOR = "use_dynamic_color"
        private const val KEY_SEEDED = "initial_seeded_v1"
    }
}
