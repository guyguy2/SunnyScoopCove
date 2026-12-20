package com.happypuppy.sunnyscoopcove.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.happypuppy.sunnyscoopcove.domain.SaveCodec
import com.happypuppy.sunnyscoopcove.domain.SaveState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.coveSaveDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sunny_scoop_cove_save"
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

class DataStoreSaveRepository(
    private val context: Context
) : SaveRepository {
    override suspend fun load(): SaveState {
        val raw = runCatching {
            context.coveSaveDataStore.data
                .map { prefs -> prefs[SAVE_JSON_KEY] }
                .first()
        }.getOrNull()
        return SaveCodec.decodeOrDefault(raw)
    }

    override suspend fun save(state: SaveState) {
        val encoded = SaveCodec.encode(state)
        context.coveSaveDataStore.edit { prefs ->
            prefs[SAVE_JSON_KEY] = encoded
        }
    }

    private companion object {
        val SAVE_JSON_KEY = stringPreferencesKey("save_state_json_v1")
    }
}
