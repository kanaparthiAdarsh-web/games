package com.mergevortex.game.game

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter

val Context.streakDataStore by preferencesDataStore(name = "streak_prefs")

class StreakManager(private val context: Context) {
    private val STREAK_COUNT_KEY = intPreferencesKey("streak_count")
    private val LAST_OPEN_DATE_KEY = stringPreferencesKey("last_open_date")

    val streakCountFlow: Flow<Int> = context.streakDataStore.data.map { preferences ->
        preferences[STREAK_COUNT_KEY] ?: 0
    }

    suspend fun checkAndUpdateStreak() {
        val today = LocalDate.now()
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        val todayStr = today.format(formatter)

        context.streakDataStore.edit { preferences ->
            val lastOpenStr = preferences[LAST_OPEN_DATE_KEY]
            var currentStreak = preferences[STREAK_COUNT_KEY] ?: 0

            if (lastOpenStr == null) {
                // First open ever
                preferences[STREAK_COUNT_KEY] = 1
            } else {
                val lastOpen = LocalDate.parse(lastOpenStr, formatter)
                if (today.isEqual(lastOpen)) {
                    // Already opened today, streak unchanged
                } else if (today.minusDays(1).isEqual(lastOpen)) {
                    // Opened yesterday, increment streak
                    currentStreak++
                    preferences[STREAK_COUNT_KEY] = currentStreak
                } else {
                    // Missed a day or more, reset streak
                    preferences[STREAK_COUNT_KEY] = 1
                }
            }
            preferences[LAST_OPEN_DATE_KEY] = todayStr
        }
    }
}
