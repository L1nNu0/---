package com.example.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.R
import com.example.data.DateUtils
import com.example.model.ReadingReminder
import com.example.model.ReminderMode
import java.util.Calendar

object ReminderScheduler {

    const val REMINDER_CHANNEL_ID = "nianlun_reading_reminder_channel"
    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val EXTRA_REMINDER_LABEL = "extra_reminder_label"
    const val EXTRA_REMINDER_MODE = "extra_reminder_mode"
    const val EXTRA_REMINDER_HOUR = "extra_reminder_hour"
    const val EXTRA_REMINDER_MINUTE = "extra_reminder_minute"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                REMINDER_CHANNEL_ID,
                context.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.reminder_channel_desc)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    fun schedule(context: Context, reminder: ReadingReminder) {
        if (!reminder.enabled) {
            cancel(context, reminder.id)
            return
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerAtMillis = computeNextTriggerMillis(reminder) ?: return

        val pendingIntent = buildPendingIntent(context, reminder)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    fun scheduleAll(context: Context, reminders: List<ReadingReminder>) {
        reminders.forEach { reminder ->
            if (reminder.enabled) {
                schedule(context, reminder)
            } else {
                cancel(context, reminder.id)
            }
        }
    }

    fun cancel(context: Context, reminderId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReadingReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun computeNextTriggerMillis(reminder: ReadingReminder, nowMillis: Long = System.currentTimeMillis()): Long? {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return when (reminder.mode) {
            ReminderMode.DAILY -> {
                cal.set(Calendar.HOUR_OF_DAY, reminder.hour.coerceIn(0, 23))
                cal.set(Calendar.MINUTE, reminder.minute.coerceIn(0, 59))
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                if (cal.timeInMillis <= nowMillis) {
                    cal.add(Calendar.DAY_OF_MONTH, 1)
                }
                cal.timeInMillis
            }
            ReminderMode.NEXT_DAY -> {
                val targetDate = reminder.targetDate.ifBlank {
                    DateUtils.addDays(DateUtils.todayStr(), 1)
                }
                val targetCal = DateUtils.parseToCalendar(targetDate).apply {
                    set(Calendar.HOUR_OF_DAY, reminder.hour.coerceIn(0, 23))
                    set(Calendar.MINUTE, reminder.minute.coerceIn(0, 59))
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                if (targetCal.timeInMillis <= nowMillis) null else targetCal.timeInMillis
            }
        }
    }

    private fun buildPendingIntent(context: Context, reminder: ReadingReminder): PendingIntent {
        val intent = Intent(context, ReadingReminderReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, reminder.id)
            putExtra(EXTRA_REMINDER_LABEL, reminder.label)
            putExtra(EXTRA_REMINDER_MODE, reminder.mode.id)
            putExtra(EXTRA_REMINDER_HOUR, reminder.hour)
            putExtra(EXTRA_REMINDER_MINUTE, reminder.minute)
        }
        return PendingIntent.getBroadcast(
            context,
            reminder.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
