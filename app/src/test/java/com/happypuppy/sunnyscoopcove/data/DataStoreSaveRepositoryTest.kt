package com.happypuppy.sunnyscoopcove.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.happypuppy.sunnyscoopcove.domain.SaveState
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreSaveRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun corruptDataStoreFileRecoversToDefaultAndAllowsSubsequentSave() = runTest {
        val backingFile = File(tempFolder.root, "corrupt_save.preferences_pb")
        backingFile.writeBytes(byteArrayOf(0x0A, 0x7F, 0xFF.toByte(), 0x01, 0x02))

        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val dataStore = PreferenceDataStoreFactory.create(
                corruptionHandler = COVE_SAVE_CORRUPTION_HANDLER,
                scope = scope,
                produceFile = { backingFile }
            )
            val repo = DataStoreSaveRepository(dataStore)

            val loaded = repo.load()
            assertEquals(SaveState(), loaded)

            val updated = loaded.copy(seashells = 77, totalOrdersServed = 3)
            repo.save(updated)

            val reloaded = repo.load()
            assertEquals(77, reloaded.seashells)
            assertEquals(3, reloaded.totalOrdersServed)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun loadPropagatesCancellationException() = runTest {
        val cancellingStore = object : DataStore<Preferences> {
            override val data: Flow<Preferences> = flow {
                throw CancellationException("caller cancelled")
            }

            override suspend fun updateData(
                transform: suspend (t: Preferences) -> Preferences
            ): Preferences = error("unused")
        }
        val repo = DataStoreSaveRepository(cancellingStore)

        var caughtCancellation = false
        try {
            repo.load()
        } catch (_: CancellationException) {
            caughtCancellation = true
        }
        assertTrue("CancellationException must propagate out of load()", caughtCancellation)
    }

    @Test
    fun saveSwallowsIOExceptionWithoutCrashing() = runTest {
        val failingStore = object : DataStore<Preferences> {
            override val data: Flow<Preferences> = flow {
                throw IOException("disk read error")
            }

            override suspend fun updateData(
                transform: suspend (t: Preferences) -> Preferences
            ): Preferences {
                throw IOException("disk full")
            }
        }
        val repo = DataStoreSaveRepository(failingStore)

        assertEquals(SaveState(), repo.load())
        repo.save(SaveState(seashells = 42))
    }
}
