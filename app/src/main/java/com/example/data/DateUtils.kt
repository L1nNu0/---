package com.example.data

import java.util.Calendar
import java.util.Locale

object DateUtils {

    fun formatDate(year: Int, month0: Int, day: Int): String {
        return String.format(Locale.US, "%04d-%02d-%02d", year, month0 + 1, day)
    }

    fun formatCalendar(cal: Calendar): String {
        return formatDate(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun todayStr(): String = formatCalendar(Calendar.getInstance())

    fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    fun currentMonth0(): Int = Calendar.getInstance().get(Calendar.MONTH)

    fun parseToCalendar(dateStr: String): Calendar {
        val parts = dateStr.split("-")
        val cal = Calendar.getInstance()
        if (parts.size == 3) {
            val y = parts[0].toIntOrNull() ?: cal.get(Calendar.YEAR)
            val m = (parts[1].toIntOrNull() ?: (cal.get(Calendar.MONTH) + 1)) - 1
            val d = parts[2].toIntOrNull() ?: cal.get(Calendar.DAY_OF_MONTH)
            cal.set(y, m, d, 0, 0, 0)
            cal.set(Calendar.MILLISECOND, 0)
        }
        return cal
    }

    fun addDays(dateStr: String, delta: Int): String {
        val cal = parseToCalendar(dateStr)
        cal.add(Calendar.DAY_OF_MONTH, delta)
        return formatCalendar(cal)
    }

    fun daysInMonth(year: Int, month0: Int): Int {
        val cal = Calendar.getInstance()
        cal.set(year, month0, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    /** Returns 0 for Monday .. 6 for Sunday */
    fun firstDayOffsetMon(year: Int, month0: Int): Int {
        val cal = Calendar.getInstance()
        cal.set(year, month0, 1)
        val dow = cal.get(Calendar.DAY_OF_WEEK) // Sun=1, Mon=2 .. Sat=7
        return (dow + 5) % 7
    }

    fun formatChineseHeading(dateStr: String): String {
        val cal = parseToCalendar(dateStr)
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val weekdays = arrayOf("", "周日", "周一", "周二", "周三", "周四", "周五", "周六")
        val wd = weekdays.getOrElse(cal.get(Calendar.DAY_OF_WEEK)) { "" }
        val suffix = if (dateStr == todayStr()) "（今天）" else ""
        return "${y}年${m}月${d}日 · $wd$suffix"
    }

    fun formatTimeNow(): String {
        val cal = Calendar.getInstance()
        return String.format(
            Locale.US,
            "%02d:%02d",
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE)
        )
    }

    fun formatTimeMillis(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return String.format(
            Locale.US,
            "%02d:%02d",
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE)
        )
    }

    fun computeEndTime(startTime: String, durationMins: Int): String {
        val parts = startTime.split(":")
        val sh = parts.getOrNull(0)?.toIntOrNull() ?: 20
        val sm = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val total = (sh * 60 + sm + durationMins.coerceAtLeast(1)) % (24 * 60)
        return String.format(Locale.US, "%02d:%02d", total / 60, total % 60)
    }

    fun computeDuration(startTime: String, endTime: String): Int {
        val sp = startTime.split(":")
        val ep = endTime.split(":")
        val sh = sp.getOrNull(0)?.toIntOrNull() ?: return 30
        val sm = sp.getOrNull(1)?.toIntOrNull() ?: return 30
        val eh = ep.getOrNull(0)?.toIntOrNull() ?: return 30
        val em = ep.getOrNull(1)?.toIntOrNull() ?: return 30
        var diff = (eh * 60 + em) - (sh * 60 + sm)
        if (diff <= 0) diff += 24 * 60
        return diff.coerceAtLeast(1)
    }

    data class RawDateSlot(val dateStr: String, val shortLabel: String, val axisSub: String)

    fun buildWeekSlots(offsetWeeks: Int): Pair<List<RawDateSlot>, String> {
        val now = Calendar.getInstance()
        val dowFromMon = (now.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val monday = Calendar.getInstance().apply {
            set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH))
            add(Calendar.DAY_OF_MONTH, -dowFromMon + offsetWeeks * 7)
        }
        val dayLabels = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
        val slots = (0 until 7).map { i ->
            val c = (monday.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, i) }
            RawDateSlot(
                dateStr = formatCalendar(c),
                shortLabel = dayLabels[i],
                axisSub = "${c.get(Calendar.MONTH) + 1}/${c.get(Calendar.DAY_OF_MONTH)}"
            )
        }
        val sunday = (monday.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 6) }
        val base = "${monday.get(Calendar.MONTH) + 1}月${monday.get(Calendar.DAY_OF_MONTH)}日 - " +
            "${sunday.get(Calendar.MONTH) + 1}月${sunday.get(Calendar.DAY_OF_MONTH)}日"
        val label = if (offsetWeeks == 0) "$base（本周）" else base
        return slots to label
    }

    fun buildMonthSlots(offsetMonths: Int): Pair<List<RawDateSlot>, String> {
        val target = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, offsetMonths)
        }
        val y = target.get(Calendar.YEAR)
        val m = target.get(Calendar.MONTH)
        val count = target.getActualMaximum(Calendar.DAY_OF_MONTH)
        val slots = (1..count).map { d ->
            RawDateSlot(
                dateStr = formatDate(y, m, d),
                shortLabel = "$d",
                axisSub = ""
            )
        }
        val label = "${y}年${m + 1}月${if (offsetMonths == 0) "（本月）" else ""}"
        return slots to label
    }
}
