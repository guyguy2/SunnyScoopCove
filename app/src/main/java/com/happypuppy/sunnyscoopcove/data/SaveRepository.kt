package com.happypuppy.sunnyscoopcove.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.happypuppy.sunnyscoopcove.domain.SaveCodec
import com.happypuppy.sunnyscoopcove.domain.SaveState
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

internal val COVE_SAVE_CORRUPTION_HANDLER = ReplaceFileCorruptionHandler<Preferences> {
    emptyPreferences()
}

private val Context.coveSaveDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sunny_scoop_cove_save",
    corruptionHandler = COVE_SAVE_CORRUPTION_HANDLER
)

interface SaveRepository {
    suspend fun load(): SaveState
    suspend fun save(state: SaveState)
}

class InMemorySaveRepository(
    initial: SaveState = SaveState()
) : SaveRepository {
    var current: SaveState = initial
        private set

    override suspend fun load(): SaveState = current

    override suspend fun save(state: SaveState) {
        current = state
    }
}

class DataStoreSaveRepository internal constructor(
    private val dataStore: DataStore<Preferences>
) : SaveRepository {
    constructor(context: Context) : this(context.coveSaveDataStore)

    override suspend fun load(): SaveState {
        val raw = dataStore.data
            .catch { e ->
                if (e is IOException) emit(emptyPreferences()) else throw e
            }
            .map { prefs -> prefs[SAVE_JSON_KEY] }
            .first()
        return SaveCodec.decodeOrDefault(raw)
    }

    override suspend fun save(state: SaveState) {
        val encoded = SaveCodec.encode(state)
        try {
            dataStore.edit { prefs ->
                prefs[SAVE_JSON_KEY] = encoded
            }
        } catch (_: IOException) {
            // Storage full or transient write failure; keep in-memory state alive.
        }
    }

    private companion object {
        val SAVE_JSON_KEY = stringPreferencesKey("save_state_json_v1")
    }
}
