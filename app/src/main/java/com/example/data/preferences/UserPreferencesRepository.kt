package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.GoalsLayoutMode
import com.example.data.model.PaletteId
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.visionDataStore: DataStore<Preferences> by preferencesDataStore(name = "horizon_2027_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val WEEKLY_BUDGET_HOURS = floatPreferencesKey("weekly_budget_hours")
        val ACTIVE_WEEK = intPreferencesKey("active_week")
        val PALETTE_ID = stringPreferencesKey("palette_id")
        val LAYOUT_MODE = stringPreferencesKey("layout_mode")
        val BUSY_DAY_MODE = booleanPreferencesKey("busy_day_mode")
        val STARTING_CONTEXT = stringPreferencesKey("starting_context")
        val DERAILMENT_TRIGGER = stringPreferencesKey("derailment_trigger")
        val SAFEGUARD_TIP = stringPreferencesKey("safeguard_tip")
    }

    val userProfileFlow: Flow<UserProfile> = context.visionDataStore.data.map { prefs ->
        val palette = prefs[Keys.PALETTE_ID]
            ?.let { runCatching { PaletteId.valueOf(it) }.getOrNull() }
            ?: PaletteId.TERRACOTTA
        val layout = prefs[Keys.LAYOUT_MODE]
            ?.let { runCatching { GoalsLayoutMode.valueOf(it) }.getOrNull() }
            ?: GoalsLayoutMode.CARDS

        UserProfile(
            userName = prefs[Keys.USER_NAME] ?: "My 2027 Vision",
            weeklyBudgetHours = prefs[Keys.WEEKLY_BUDGET_HOURS] ?: 8.0f,
            activeWeek = prefs[Keys.ACTIVE_WEEK] ?: 1,
            paletteId = palette,
            layoutMode = layout,
            busyDayMode = prefs[Keys.BUSY_DAY_MODE] ?: false,
            startingContext = prefs[Keys.STARTING_CONTEXT]
                ?: "Full-time work, rebuilding steady weekly routines before Q1 begins.",
            derailmentTrigger = prefs[Keys.DERAILMENT_TRIGGER]
                ?: "Overcommitting on Monday, then skipping the whole week after one busy day.",
            safeguardTip = prefs[Keys.SAFEGUARD_TIP]
                ?: "Never miss twice — on packed days, switch to the 10-minute fallback and keep the streak alive."
        )
    }

    suspend fun setPalette(paletteId: PaletteId) {
        context.visionDataStore.edit { it[Keys.PALETTE_ID] = paletteId.name }
    }

    suspend fun setLayoutMode(layoutMode: GoalsLayoutMode) {
        context.visionDataStore.edit { it[Keys.LAYOUT_MODE] = layoutMode.name }
    }

    suspend fun setBusyDayMode(enabled: Boolean) {
        context.visionDataStore.edit { it[Keys.BUSY_DAY_MODE] = enabled }
    }

    suspend fun setActiveWeek(week: Int) {
        context.visionDataStore.edit { it[Keys.ACTIVE_WEEK] = week.coerceIn(1, 52) }
    }

    suspend fun updateProfile(
        userName: String,
        weeklyBudgetHours: Float,
        startingContext: String,
        derailmentTrigger: String,
        safeguardTip: String
    ) {
        context.visionDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = userName.ifBlank { "My 2027 Vision" }
            prefs[Keys.WEEKLY_BUDGET_HOURS] = weeklyBudgetHours.coerceIn(1f, 40f)
            prefs[Keys.STARTING_CONTEXT] = startingContext.trim()
            prefs[Keys.DERAILMENT_TRIGGER] = derailmentTrigger.trim()
            prefs[Keys.SAFEGUARD_TIP] = safeguardTip.trim()
        }
    }
}
