package com.example.reminder

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.ReadingReminder
import com.example.model.ReminderMode
import java.util.Locale

class ReadingReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_ID) ?: return
        val label = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_LABEL).orEmpty()
        val mode = ReminderMode.fromId(
            intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_MODE) ?: ReminderMode.DAILY.id
        )
        val hour = intent.getIntExtra(ReminderScheduler.EXTRA_REMINDER_HOUR, 21)
        val minute = intent.getIntExtra(ReminderScheduler.EXTRA_REMINDER_MINUTE, 0)

        ReminderScheduler.ensureChannel(context)

        val timeText = String.format(Locale.US, "%02d:%02d", hour, minute)
        val title = if (label.isNotBlank()) "📖 年轮阅读提醒 · $label" else "📖 年轮阅读时间到了"
        val body = if (mode == ReminderMode.NEXT_DAY) {
            "你提前预约的 $timeText 阅读提醒已到点，翻开书页刻录今日年轮吧！"
        } else {
            "现在是每日 $timeText 阅读时段，静下心读几页，为今天的年轮再添一圈。"
        }

        val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        if (canNotify) {
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val contentIntent = PendingIntent.getActivity(
                context,
                id.hashCode(),
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, ReminderScheduler.REMINDER_CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher_round)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .build()

            try {
                NotificationManagerCompat.from(context).notify(id.hashCode(), notification)
            } catch (_: SecurityException) {
                // Ignored if permission was revoked
            }
        }

        // Automatically schedule the next day's trigger for repeating daily reminders
        if (mode == ReminderMode.DAILY) {
            ReminderScheduler.schedule(
                context,
                ReadingReminder(
                    id = id,
                    mode = ReminderMode.DAILY,
                    hour = hour,
                    minute = minute,
                    label = label,
                    enabled = true
                )
            )
        }
    }
}
