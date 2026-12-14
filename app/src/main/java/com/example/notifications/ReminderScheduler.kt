package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.ReminderEntity
import java.util.Calendar

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Minik Adımlar Hatırlatıcısı"
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: "Bebeğiniz için planlı bakım zamanı."
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, 1001)
        val repeatDaily = intent.getBooleanExtra(EXTRA_REPEAT_DAILY, false)
        val hour = intent.getIntExtra(EXTRA_HOUR, 9)
        val minute = intent.getIntExtra(EXTRA_MINUTE, 0)
        val reminderId = intent.getStringExtra(EXTRA_REMINDER_ID) ?: ""

        ReminderScheduler.ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS permission not granted
        }

        if (repeatDaily && reminderId.isNotBlank()) {
            ReminderScheduler.scheduleDailyInternal(
                context = context,
                reminderId = reminderId,
                title = title,
                message = message,
                hourOfDay = hour,
                minuteOfHour = minute,
                forceNextDay = true
            )
        }
    }

    companion object {
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_MESSAGE = "extra_message"
        const val EXTRA_NOTIF_ID = "extra_notif_id"
        const val EXTRA_REPEAT_DAILY = "extra_repeat_daily"
        const val EXTRA_HOUR = "extra_hour"
        const val EXTRA_MINUTE = "extra_minute"
    }
}

object ReminderScheduler {
    const val CHANNEL_ID = "minik_adimlar_reminders"
    const val CHANNEL_PHYSIO_ID = "minik_adimlar_physio"
    const val EXTRA_OPEN_ROUTE = "extra_open_route"
    const val ROUTE_PHYSIO_ASK = "physio_ask"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Minik Adımlar Hatırlatıcıları",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Beslenme, uyku, aşı ve günlük gelişim bildirimleri"
                }
                manager.createNotificationChannel(channel)
            }
            if (manager.getNotificationChannel(CHANNEL_PHYSIO_ID) == null) {
                val physioChannel = NotificationChannel(
                    CHANNEL_PHYSIO_ID,
                    "Uzm. Fizyoterapist Soru ve Yanıtları",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Yeni Uzm. Fizyoterapist soruları ve yanıt bildirimleri"
                }
                manager.createNotificationChannel(physioChannel)
            }
        }
    }

    fun scheduleReminder(context: Context, reminder: ReminderEntity) {
        ensureChannel(context)
        if (!reminder.enabled) {
            cancelReminder(context, reminder.id)
            return
        }
        if (reminder.repeatDaily) {
            scheduleDailyInternal(
                context = context,
                reminderId = reminder.id,
                title = reminder.title,
                message = reminder.message,
                hourOfDay = reminder.hourOfDay.toInt(),
                minuteOfHour = reminder.minuteOfHour.toInt(),
                forceNextDay = false
            )
        } else {
            val triggerMillis = reminder.scheduledMillis.takeIf { it > System.currentTimeMillis() }
                ?: nextTimeMillis(reminder.hourOfDay.toInt(), reminder.minuteOfHour.toInt(), false)
            scheduleAt(
                context = context,
                reminderId = reminder.id,
                title = reminder.title,
                message = reminder.message,
                triggerMillis = triggerMillis,
                repeatDaily = false,
                hourOfDay = reminder.hourOfDay.toInt(),
                minuteOfHour = reminder.minuteOfHour.toInt()
            )
        }
    }

    internal fun scheduleDailyInternal(
        context: Context,
        reminderId: String,
        title: String,
        message: String,
        hourOfDay: Int,
        minuteOfHour: Int,
        forceNextDay: Boolean
    ) {
        val triggerMillis = nextTimeMillis(hourOfDay, minuteOfHour, forceNextDay)
        scheduleAt(
            context = context,
            reminderId = reminderId,
            title = title,
            message = message,
            triggerMillis = triggerMillis,
            repeatDaily = true,
            hourOfDay = hourOfDay,
            minuteOfHour = minuteOfHour
        )
    }

    private fun scheduleAt(
        context: Context,
        reminderId: String,
        title: String,
        message: String,
        triggerMillis: Long,
        repeatDaily: Boolean,
        hourOfDay: Int,
        minuteOfHour: Int
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val requestCode = reminderId.hashCode()
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_REMINDER_ID, reminderId)
            putExtra(ReminderReceiver.EXTRA_TITLE, title)
            putExtra(ReminderReceiver.EXTRA_MESSAGE, message)
            putExtra(ReminderReceiver.EXTRA_NOTIF_ID, requestCode)
            putExtra(ReminderReceiver.EXTRA_REPEAT_DAILY, repeatDaily)
            putExtra(ReminderReceiver.EXTRA_HOUR, hourOfDay)
            putExtra(ReminderReceiver.EXTRA_MINUTE, minuteOfHour)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
    }

    fun cancelReminder(context: Context, reminderId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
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

    fun sendTestNotification(context: Context, title: String, message: String) {
        ensureChannel(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(9991, notification)
        } catch (_: SecurityException) {
        }
    }

    fun showPhysioQuestionNotification(
        context: Context,
        questionId: String,
        title: String,
        message: String
    ) {
        showPhysioRouteNotification(
            context = context,
            notifId = ("physio_q_$questionId").hashCode(),
            title = title,
            message = message
        )
    }

    fun showPhysioAnswerNotification(
        context: Context,
        questionId: String,
        title: String,
        message: String
    ) {
        showPhysioRouteNotification(
            context = context,
            notifId = ("physio_a_$questionId").hashCode(),
            title = title,
            message = message
        )
    }

    private fun showPhysioRouteNotification(
        context: Context,
        notifId: Int,
        title: String,
        message: String
    ) {
        ensureChannel(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_ROUTE, ROUTE_PHYSIO_ASK)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_PHYSIO_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS permission not granted
        }
    }

    private fun nextTimeMillis(hour: Int, minute: Int, forceNextDay: Boolean): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (forceNextDay || cal.timeInMillis <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }
}
