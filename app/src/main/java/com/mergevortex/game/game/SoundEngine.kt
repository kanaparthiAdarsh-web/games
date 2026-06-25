package com.mergevortex.game.game

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.mergevortex.game.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.settingsDataStore by preferencesDataStore(name = "settings_prefs")

class SoundEngine(private val context: Context) {
    private val soundPool: SoundPool
    
    private var clickSoundId = 0
    private var swipeSoundId = 0
    private var mergeSoundId = 0
    
    var isSoundEnabled = true

    val SOUND_ENABLED_KEY = booleanPreferencesKey("sound_enabled")

    val soundEnabledFlow: Flow<Boolean> = context.settingsDataStore.data.map { prefs ->
        prefs[SOUND_ENABLED_KEY] ?: true
    }

    init {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
            
        soundPool = SoundPool.Builder()
            .setMaxStreams(5)
            .setAudioAttributes(attributes)
            .build()
            
        clickSoundId = soundPool.load(context, R.raw.click, 1)
        swipeSoundId = soundPool.load(context, R.raw.swipe, 1)
        mergeSoundId = soundPool.load(context, R.raw.merge, 1)
    }

    suspend fun toggleSound() {
        isSoundEnabled = !isSoundEnabled
        context.settingsDataStore.edit { prefs ->
            prefs[SOUND_ENABLED_KEY] = isSoundEnabled
        }
    }

    fun playClick() {
        if (isSoundEnabled && clickSoundId != 0) {
            soundPool.play(clickSoundId, 1f, 1f, 0, 0, 1f)
        }
    }

    fun playSwipe() {
        if (isSoundEnabled && swipeSoundId != 0) {
            soundPool.play(swipeSoundId, 0.7f, 0.7f, 0, 0, 1f)
        }
    }

    fun playMerge() {
        if (isSoundEnabled && mergeSoundId != 0) {
            soundPool.play(mergeSoundId, 1f, 1f, 0, 0, 1f)
        }
    }

    fun release() {
        soundPool.release()
    }
}
