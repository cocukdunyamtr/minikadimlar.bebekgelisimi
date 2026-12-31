package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.LeapSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "minik_adimlar_prefs")

class UserPreferences(private val context: Context) {
    private val darkModeKey = booleanPreferencesKey("dark_mode_enabled")
    private val followSystemThemeKey = booleanPreferencesKey("follow_system_theme")
    private val autoWhisperModeKey = booleanPreferencesKey("auto_whisper_mode")
    private val selectedBabyIdKey = stringPreferencesKey("selected_baby_id")
    private val lastActiveUidKey = stringPreferencesKey("last_active_uid")

    val followSystemTheme: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[followSystemThemeKey] ?: true
    }

    val darkModeEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[darkModeKey] ?: false
    }

    val autoWhisperMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[autoWhisperModeKey] ?: false
    }

    val selectedBabyId: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[selectedBabyIdKey]
    }

    suspend fun setThemePreference(followSystem: Boolean, darkEnabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[followSystemThemeKey] = followSystem
            prefs[darkModeKey] = darkEnabled
        }
    }

    suspend fun setAutoWhisperMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[autoWhisperModeKey] = enabled
        }
    }

    suspend fun setSelectedBabyId(babyId: String) {
        context.dataStore.edit { prefs ->
            prefs[selectedBabyIdKey] = babyId
        }
    }

    suspend fun setLastActiveUid(uid: String?) {
        context.dataStore.edit { prefs ->
            if (uid.isNullOrBlank()) prefs.remove(lastActiveUidKey)
            else prefs[lastActiveUidKey] = uid
        }
    }

    suspend fun getLastActiveUid(): String? =
        context.dataStore.data.first()[lastActiveUidKey]

    fun observeLeapSettings(uid: String): Flow<LeapSettings> = context.dataStore.data.map { prefs ->
        LeapSettings(
            enabled = prefs[booleanPreferencesKey("leap_enabled_$uid")] ?: true,
            approachingEnabled = prefs[booleanPreferencesKey("leap_approaching_$uid")] ?: true,
            startEnabled = prefs[booleanPreferencesKey("leap_start_$uid")] ?: true,
            leadDays = prefs[intPreferencesKey("leap_lead_days_$uid")] ?: 7,
            hourOfDay = prefs[intPreferencesKey("leap_hour_$uid")] ?: 10,
            minuteOfHour = prefs[intPreferencesKey("leap_minute_$uid")] ?: 0
        )
    }

    suspend fun getLeapSettingsOnce(uid: String): LeapSettings =
        observeLeapSettings(uid).first()

    suspend fun setLeapSettings(uid: String, settings: LeapSettings) {
        context.dataStore.edit { prefs ->
            prefs[booleanPreferencesKey("leap_enabled_$uid")] = settings.enabled
            prefs[booleanPreferencesKey("leap_approaching_$uid")] = settings.approachingEnabled
            prefs[booleanPreferencesKey("leap_start_$uid")] = settings.startEnabled
            prefs[intPreferencesKey("leap_lead_days_$uid")] = settings.clampedLeadDays
            prefs[intPreferencesKey("leap_hour_$uid")] = settings.clampedHour
            prefs[intPreferencesKey("leap_minute_$uid")] = settings.clampedMinute
        }
    }

    suspend fun getScheduledLeapRequestCodes(uid: String): Set<Int> {
        val raw = context.dataStore.data.first()[stringSetPreferencesKey("leap_alarm_codes_$uid")].orEmpty()
        return raw.mapNotNull { it.toIntOrNull() }.toSet()
    }

    suspend fun setScheduledLeapRequestCodes(uid: String, codes: Collection<Int>) {
        val key = stringSetPreferencesKey("leap_alarm_codes_$uid")
        context.dataStore.edit { prefs ->
            if (codes.isEmpty()) prefs.remove(key)
            else prefs[key] = codes.map { it.toString() }.toSet()
        }
    }

    fun observePremiumActive(uid: String): Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[booleanPreferencesKey("premium_active_$uid")] ?: false
    }

    fun observePremiumPlan(uid: String): Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[stringPreferencesKey("premium_plan_$uid")]
    }

    suspend fun setPremiumCache(uid: String, active: Boolean, planName: String?) {
        context.dataStore.edit { prefs ->
            prefs[booleanPreferencesKey("premium_active_$uid")] = active
            if (planName != null) {
                prefs[stringPreferencesKey("premium_plan_$uid")] = planName
            } else {
                prefs.remove(stringPreferencesKey("premium_plan_$uid"))
            }
        }
    }

    suspend fun incrementSavedActionCount(uid: String): Int {
        val key = intPreferencesKey("saved_action_count_$uid")
        var updatedCount = 0
        context.dataStore.edit { prefs ->
            updatedCount = (prefs[key] ?: 0) + 1
            prefs[key] = updatedCount
        }
        return updatedCount
    }

    suspend fun getNotifiedAdminQuestionIds(uid: String): Set<String> {
        val key = stringSetPreferencesKey("notified_admin_questions_$uid")
        return context.dataStore.data.first()[key].orEmpty()
    }

    suspend fun markAdminQuestionsNotified(uid: String, ids: Collection<String>) {
        if (ids.isEmpty()) return
        val key = stringSetPreferencesKey("notified_admin_questions_$uid")
        context.dataStore.edit { prefs ->
            val current = prefs[key].orEmpty()
            prefs[key] = (current + ids).toList().takeLast(500).toSet()
        }
    }

    suspend fun getNotifiedParentAnswerKeys(uid: String): Set<String> {
        val key = stringSetPreferencesKey("notified_parent_answers_$uid")
        return context.dataStore.data.first()[key].orEmpty()
    }

    suspend fun markParentAnswersNotified(uid: Collection<String>, userId: String) {
        if (uid.isEmpty()) return
        val key = stringSetPreferencesKey("notified_parent_answers_$userId")
        context.dataStore.edit { prefs ->
            val current = prefs[key].orEmpty()
            prefs[key] = (current + uid).toList().takeLast(500).toSet()
        }
    }

    suspend fun clearUserData(uid: String) {
        context.dataStore.edit { prefs ->
            prefs.remove(selectedBabyIdKey)
            if (prefs[lastActiveUidKey] == uid) prefs.remove(lastActiveUidKey)
            prefs.remove(booleanPreferencesKey("premium_active_$uid"))
            prefs.remove(stringPreferencesKey("premium_plan_$uid"))
            prefs.remove(stringSetPreferencesKey("notified_admin_questions_$uid"))
            prefs.remove(stringSetPreferencesKey("notified_parent_answers_$uid"))
            prefs.remove(booleanPreferencesKey("leap_enabled_$uid"))
            prefs.remove(booleanPreferencesKey("leap_approaching_$uid"))
            prefs.remove(booleanPreferencesKey("leap_start_$uid"))
            prefs.remove(intPreferencesKey("leap_lead_days_$uid"))
            prefs.remove(intPreferencesKey("leap_hour_$uid"))
            prefs.remove(intPreferencesKey("leap_minute_$uid"))
            prefs.remove(stringSetPreferencesKey("leap_alarm_codes_$uid"))
            prefs.remove(intPreferencesKey("saved_action_count_$uid"))
        }
    }
}

