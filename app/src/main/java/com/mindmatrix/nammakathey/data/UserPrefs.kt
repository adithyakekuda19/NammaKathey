package com.mindmatrix.nammakathey.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "namma_kathey_prefs")

/**
 * App-wide user preferences and progress.
 * - Language (Kannada vs English) is the toggle from spec section 6.
 * - Earned badges are the "Heritage Badges" the user wins by passing the Hero Quiz.
 */
class UserPrefs(private val context: Context) {

    companion object {
        private val KEY_LANG_KN = booleanPreferencesKey("lang_is_kannada")
        private val KEY_BADGES = stringSetPreferencesKey("earned_badges")
    }

    val isKannadaFlow: Flow<Boolean> = context.dataStore.data.map { it[KEY_LANG_KN] ?: false }

    val badgesFlow: Flow<Set<String>> = context.dataStore.data.map { it[KEY_BADGES] ?: emptySet() }

    suspend fun setKannada(value: Boolean) {
        context.dataStore.edit { it[KEY_LANG_KN] = value }
    }

    suspend fun awardBadge(districtId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_BADGES] ?: emptySet()
            prefs[KEY_BADGES] = current + districtId
        }
    }

    suspend fun resetBadges() {
        context.dataStore.edit { it[KEY_BADGES] = emptySet() }
    }
}
