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
import com.example.data.local.AppDatabase
import com.example.data.local.LeapNotificationLogEntity
import com.example.data.preferences.UserPreferences
import com.example.domain.BabyProfile
import com.example.domain.LeapAlertKind
import com.example.domain.LeapCalendarCalculator
import com.example.domain.LeapSettings
import com.example.domain.ScheduledLeapAlert
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object LeapNotificationScheduler {
    const val CHANNEL_LEAP_ID = "minik_adimlar_leap_calendar"
    const val ROUTE_LEAP_CALENDAR = "leap_calendar"
    const val EXTRA_OPEN_BABY_ID = "extra_open_baby_id"
    const val EXTRA_OPEN_LEAP_STAGE_ID = "extra_open_leap_stage_id"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_LEAP_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_LEAP_ID,
                    "Atak Takvimi Bildirimleri",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Bebeğinizin yaklaşan ve başlayan gelişim dönemleri hakkında bilgilendirmeler"
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun buildDetailOpenIntent(
        context: Context,
        babyId: String,
        stageId: String
    ): Intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        putExtra(ReminderScheduler.EXTRA_OPEN_ROUTE, ROUTE_LEAP_CALENDAR)
        putExtra(EXTRA_OPEN_BABY_ID, babyId)
        putExtra(EXTRA_OPEN_LEAP_STAGE_ID, stageId)
    }

    suspend fun syncForUser(
        context: Context,
        userId: String,
        babies: List<BabyProfile>,
        settings: LeapSettings,
        db: AppDatabase = AppDatabase.getInstance(context.applicationContext),
        prefs: UserPreferences = UserPreferences(context.applicationContext),
        nowMillis: Long = System.currentTimeMillis()
    ): List<ScheduledLeapAlert> {
        ensureChannel(context)
        val previousCodes = prefs.getScheduledLeapRequestCodes(userId)

        if (!settings.enabled || babies.isEmpty()) {
            previousCodes.forEach { cancelAlarmByRequestCode(context, it) }
            prefs.setScheduledLeapRequestCodes(userId, emptyList())
            return emptyList()
        }

        val logDao = db.leapNotificationLogDao()
        babies.forEach { baby ->
            logDao.deleteMismatchedForBaby(
                babyId = baby.id,
                activeFingerprint = LeapCalendarCalculator.birthFingerprint(baby)
            )
        }
        val alreadySentKeys = logDao.getForUser(userId).map { it.id }.toSet()

        val alerts = LeapCalendarCalculator.computeScheduledAlerts(
            userId = userId,
            babies = babies,
            settings = settings,
            nowMillis = nowMillis,
            alreadySentKeys = alreadySentKeys
        )

        val nextCodes = alerts.map { it.requestCode }.toSet()
        previousCodes.filterNot { it in nextCodes }.forEach { staleCode ->
            cancelAlarmByRequestCode(context, staleCode)
        }

        alerts.forEach { alert ->
            scheduleAlarm(context, alert)
        }

        prefs.setScheduledLeapRequestCodes(userId, nextCodes)
        return alerts
    }

    suspend fun cancelAllForUser(
        context: Context,
        userId: String,
        prefs: UserPreferences = UserPreferences(context.applicationContext)
    ) {
        val codes = prefs.getScheduledLeapRequestCodes(userId)
        codes.forEach { cancelAlarmByRequestCode(context, it) }
        prefs.setScheduledLeapRequestCodes(userId, emptyList())
    }

    private fun scheduleAlarm(context: Context, alert: ScheduledLeapAlert) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, LeapNotificationReceiver::class.java).apply {
            putExtra(LeapNotificationReceiver.EXTRA_USER_ID, alert.userId)
            putExtra(LeapNotificationReceiver.EXTRA_BABY_ID, alert.babyId)
            putExtra(LeapNotificationReceiver.EXTRA_STAGE_ID, alert.stageId)
            putExtra(LeapNotificationReceiver.EXTRA_ALERT_KIND, alert.alertKind.name)
            putExtra(LeapNotificationReceiver.EXTRA_TARGET_DATE_KEY, alert.targetDateKey)
            putExtra(LeapNotificationReceiver.EXTRA_BIRTH_FINGERPRINT, alert.birthDateFingerprint)
            putExtra(LeapNotificationReceiver.EXTRA_TITLE, alert.title)
            putExtra(LeapNotificationReceiver.EXTRA_MESSAGE, alert.message)
            putExtra(LeapNotificationReceiver.EXTRA_REQUEST_CODE, alert.requestCode)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alert.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alert.triggerAtMillis, pendingIntent)
    }

    private fun cancelAlarmByRequestCode(context: Context, requestCode: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, LeapNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}

class LeapNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val userId = intent.getStringExtra(EXTRA_USER_ID).orEmpty()
        val babyId = intent.getStringExtra(EXTRA_BABY_ID).orEmpty()
        val stageId = intent.getStringExtra(EXTRA_STAGE_ID).orEmpty()
        val alertKindRaw = intent.getStringExtra(EXTRA_ALERT_KIND).orEmpty()
        val targetDateKey = intent.getStringExtra(EXTRA_TARGET_DATE_KEY).orEmpty()
        val birthFingerprint = intent.getStringExtra(EXTRA_BIRTH_FINGERPRINT).orEmpty()
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Atak Takvimi"
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: "Bebeğinizin gelişim dönemini inceleyebilirsiniz."
        val requestCode = intent.getIntExtra(EXTRA_REQUEST_CODE, 200_001)

        if (userId.isBlank() || babyId.isBlank() || stageId.isBlank()) return
        val alertKind = runCatching { LeapAlertKind.valueOf(alertKindRaw) }.getOrNull() ?: return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferences(appContext)
                val settings = prefs.getLeapSettingsOnce(userId)
                if (!settings.enabled) return@launch
                if (alertKind == LeapAlertKind.APPROACHING && !settings.approachingEnabled) return@launch
                if (alertKind == LeapAlertKind.START && !settings.startEnabled) return@launch

                val db = AppDatabase.getInstance(appContext)
                val babyEntity = db.babyDao().getBabiesForUserOnce(userId).firstOrNull { it.id == babyId }
                    ?: return@launch
                val babyProfile = BabyProfile(
                    id = babyEntity.id,
                    ownerId = babyEntity.ownerId,
                    memberUids = babyEntity.memberUidsCsv.split(",").filter { it.isNotBlank() },
                    inviteCode = babyEntity.inviteCode,
                    firstName = babyEntity.firstName,
                    lastName = babyEntity.lastName,
                    gender = babyEntity.gender,
                    birthDateMillis = babyEntity.birthDateMillis,
                    birthTimeText = babyEntity.birthTimeText,
                    birthWeightGrams = babyEntity.birthWeightGrams,
                    birthHeightCm = babyEntity.birthHeightCm,
                    birthHeadCm = babyEntity.birthHeadCm,
                    premature = babyEntity.premature,
                    gestationalWeeks = babyEntity.gestationalWeeks,
                    bloodType = babyEntity.bloodType,
                    photoUri = babyEntity.photoUri,
                    notes = babyEntity.notes
                )
                if (LeapCalendarCalculator.birthFingerprint(babyProfile) != birthFingerprint) {
                    return@launch
                }

                val dedupKey = LeapCalendarCalculator.alertDeduplicationKey(
                    babyId = babyId,
                    stageId = stageId,
                    alertKind = alertKind,
                    targetDateKey = targetDateKey,
                    birthFingerprint = birthFingerprint
                )
                val logDao = db.leapNotificationLogDao()
                if (logDao.existsById(dedupKey)) return@launch

                LeapNotificationScheduler.ensureChannel(appContext)
                val openIntent = LeapNotificationScheduler.buildDetailOpenIntent(
                    context = appContext,
                    babyId = babyId,
                    stageId = stageId
                )
                val contentPendingIntent = PendingIntent.getActivity(
                    appContext,
                    requestCode,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val notification = NotificationCompat.Builder(appContext, LeapNotificationScheduler.CHANNEL_LEAP_ID)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setContentIntent(contentPendingIntent)
                    .build()

                var posted = false
                try {
                    NotificationManagerCompat.from(appContext).notify(requestCode, notification)
                    posted = true
                } catch (_: SecurityException) {
                    posted = false
                }

                if (posted) {
                    logDao.upsert(
                        LeapNotificationLogEntity(
                            id = dedupKey,
                            userId = userId,
                            babyId = babyId,
                            stageId = stageId,
                            alertKind = alertKind.name,
                            targetDateKey = targetDateKey,
                            birthDateFingerprint = birthFingerprint,
                            sentMillis = System.currentTimeMillis()
                        )
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_USER_ID = "extra_leap_user_id"
        const val EXTRA_BABY_ID = "extra_leap_baby_id"
        const val EXTRA_STAGE_ID = "extra_leap_stage_id"
        const val EXTRA_ALERT_KIND = "extra_leap_alert_kind"
        const val EXTRA_TARGET_DATE_KEY = "extra_leap_target_date_key"
        const val EXTRA_BIRTH_FINGERPRINT = "extra_leap_birth_fp"
        const val EXTRA_TITLE = "extra_leap_title"
        const val EXTRA_MESSAGE = "extra_leap_message"
        const val EXTRA_REQUEST_CODE = "extra_leap_request_code"
    }
}

class LeapBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED &&
            action != Intent.ACTION_TIMEZONE_CHANGED
        ) {
            return
        }

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferences(appContext)
                val uid = prefs.getLastActiveUid()?.takeIf { it.isNotBlank() } ?: return@launch
                val db = AppDatabase.getInstance(appContext)
                val babyEntities = db.babyDao().getBabiesForUserOnce(uid)
                val babies = babyEntities.map { e ->
                    BabyProfile(
                        id = e.id,
                        ownerId = e.ownerId,
                        memberUids = e.memberUidsCsv.split(",").filter { it.isNotBlank() },
                        inviteCode = e.inviteCode,
                        firstName = e.firstName,
                        lastName = e.lastName,
                        gender = e.gender,
                        birthDateMillis = e.birthDateMillis,
                        birthTimeText = e.birthTimeText,
                        birthWeightGrams = e.birthWeightGrams,
                        birthHeightCm = e.birthHeightCm,
                        birthHeadCm = e.birthHeadCm,
                        premature = e.premature,
                        gestationalWeeks = e.gestationalWeeks,
                        bloodType = e.bloodType,
                        photoUri = e.photoUri,
                        notes = e.notes
                    )
                }
                if (babies.isEmpty()) return@launch
                val settings = prefs.getLeapSettingsOnce(uid)
                LeapNotificationScheduler.syncForUser(
                    context = appContext,
                    userId = uid,
                    babies = babies,
                    settings = settings,
                    db = db,
                    prefs = prefs
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
