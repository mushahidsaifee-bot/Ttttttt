package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.masjidDataStore by preferencesDataStore(name = "masjid_preferences")

data class LocalPreferences(
    val secondarySplashEnabled: Boolean = true,
    val selectedAdhanTrackIndex: Int = 0,
    val adhanVolume: Float = 0.85f
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SECONDARY_SPLASH_ENABLED = booleanPreferencesKey("secondary_splash_enabled")
        val SELECTED_ADHAN_TRACK = intPreferencesKey("selected_adhan_track")
        val ADHAN_VOLUME = floatPreferencesKey("adhan_volume")
    }

    val preferencesFlow: Flow<LocalPreferences> = context.masjidDataStore.data.map { prefs ->
        LocalPreferences(
            secondarySplashEnabled = prefs[Keys.SECONDARY_SPLASH_ENABLED] ?: true,
            selectedAdhanTrackIndex = (prefs[Keys.SELECTED_ADHAN_TRACK] ?: 0).coerceIn(0, 4),
            adhanVolume = (prefs[Keys.ADHAN_VOLUME] ?: 0.85f).coerceIn(0f, 1f)
        )
    }

    suspend fun setSecondarySplashEnabled(enabled: Boolean) {
        context.masjidDataStore.edit { it[Keys.SECONDARY_SPLASH_ENABLED] = enabled }
    }

    suspend fun setSelectedAdhanTrack(index: Int) {
        context.masjidDataStore.edit { it[Keys.SELECTED_ADHAN_TRACK] = index.coerceIn(0, 4) }
    }

    suspend fun setAdhanVolume(volume: Float) {
        context.masjidDataStore.edit { it[Keys.ADHAN_VOLUME] = volume.coerceIn(0f, 1f) }
    }
}
