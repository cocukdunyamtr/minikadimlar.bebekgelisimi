package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "minik_adimlar_prefs")

class UserPreferences(private val context: Context) {
    private val darkModeKey = booleanPreferencesKey("dark_mode_enabled")
    private val followSystemThemeKey = booleanPreferencesKey("follow_system_theme")
    private val autoWhisperModeKey = booleanPreferencesKey("auto_whisper_mode")
    private val selectedBabyIdKey = stringPreferencesKey("selected_baby_id")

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
            prefs.remove(booleanPreferencesKey("premium_active_$uid"))
            prefs.remove(stringPreferencesKey("premium_plan_$uid"))
            prefs.remove(stringSetPreferencesKey("notified_admin_questions_$uid"))
            prefs.remove(stringSetPreferencesKey("notified_parent_answers_$uid"))
        }
    }
}
