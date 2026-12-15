package com.example.wingprint.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.wingprintDataStore: DataStore<Preferences> by preferencesDataStore(name = "wingprint_prefs")

class BriefingPreferences(private val context: Context) {
    private val keyBriefingSeen = booleanPreferencesKey("wingprint_briefing_seen")

    val hasSeenBriefing: Flow<Boolean> = context.wingprintDataStore.data.map { prefs ->
        prefs[keyBriefingSeen] ?: false
    }

    suspend fun setBriefingSeen(seen: Boolean) {
        context.wingprintDataStore.edit { prefs ->
            prefs[keyBriefingSeen] = seen
        }
    }
}
