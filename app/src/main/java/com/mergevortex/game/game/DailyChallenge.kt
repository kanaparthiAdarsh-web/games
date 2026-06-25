package com.mergevortex.game.game

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter

val Context.dailyChallengeDataStore by preferencesDataStore(name = "daily_challenge_prefs")

class DailyChallenge(private val context: Context) {

    fun getTodaySeedStr(): String {
        val today = LocalDate.now()
        val formatter = DateTimeFormatter.ofPattern("yyyyMMdd")
        return today.format(formatter)
    }

    private fun getCompletionKey(dateStr: String) = booleanPreferencesKey("completed_$dateStr")

    fun isChallengeCompletedToday(): Flow<Boolean> {
        val todayStr = getTodaySeedStr()
        val key = getCompletionKey(todayStr)
        return context.dailyChallengeDataStore.data.map { preferences ->
            preferences[key] ?: false
        }
    }

    suspend fun markChallengeCompletedToday() {
        val todayStr = getTodaySeedStr()
        val key = getCompletionKey(todayStr)
        context.dailyChallengeDataStore.edit { preferences ->
            preferences[key] = true
        }
    }
}
