package io.github.lingqiqi5211.meowui.preference

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.preferencesOf
import io.github.lingqiqi5211.meowui.core.preference.PreferenceConnectionState
import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey
import io.github.lingqiqi5211.meowui.core.preference.PreferenceTypeMismatchException
import io.github.lingqiqi5211.meowui.core.preference.PreferenceWriteResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotSame
import kotlin.test.assertSame

class DataStorePreferenceStoreTest {
    @Test
    fun persistsAllSupportedTypesAndObservesFinalValue() =
        runBlocking {
            val directory = Files.createTempDirectory("meowui-store-").toFile()
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
            try {
                val file = directory.resolve("values.preferences_pb")
                val first = newStore(file, scope)
                awaitConnected(first)
                val booleanKey = PreferenceKey("enabled", false)
                val intKey = PreferenceKey("count", 0)
                val longKey = PreferenceKey("total", 0L)
                val floatKey = PreferenceKey("ratio", 0f)
                val stringKey = PreferenceKey("label", "")
                val setKey = PreferenceKey("tags", emptySet())
                val observed = mutableListOf<Int>()
                val observer =
                    launch {
                        first.observe(intKey).filter { it > 0 }.first {
                            observed += it
                            it == 3
                        }
                    }

                assertIs<PreferenceWriteResult.Success>(first.write(booleanKey, true))
                assertIs<PreferenceWriteResult.Success>(first.write(intKey, 1))
                assertIs<PreferenceWriteResult.Success>(first.write(intKey, 2))
                assertIs<PreferenceWriteResult.Success>(first.write(intKey, 3))
                assertIs<PreferenceWriteResult.Success>(first.write(longKey, 9L))
                assertIs<PreferenceWriteResult.Success>(first.write(floatKey, 0.75f))
                assertIs<PreferenceWriteResult.Success>(first.write(stringKey, "saved"))
                assertIs<PreferenceWriteResult.Success>(first.write(setKey, setOf("a", "b")))
                withTimeout(2_000) { observer.join() }
                assertEquals(listOf(1, 2, 3), observed)

                // DataStore 在旧 scope 完全结束后才释放文件，否则重开同一文件会被拒绝。
                scope.coroutineContext[Job]!!.cancelAndJoin()
                val reopenScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
                try {
                    val reopened = newStore(file, reopenScope)
                    awaitConnected(reopened)
                    assertEquals(true, reopened.read(booleanKey))
                    assertEquals(3, reopened.read(intKey))
                    assertEquals(9L, reopened.read(longKey))
                    assertEquals(0.75f, reopened.read(floatKey))
                    assertEquals("saved", reopened.read(stringKey))
                    assertEquals(setOf("a", "b"), reopened.read(setKey))
                } finally {
                    reopenScope.cancel()
                }
            } finally {
                scope.cancel()
                directory.deleteRecursively()
            }
        }

    @Test
    fun deleteAndClearOnlyRemoveRepresentableValues() =
        runBlocking {
            val directory = Files.createTempDirectory("meowui-store-").toFile()
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
            try {
                val store = newStore(directory.resolve("clear.preferences_pb"), scope)
                awaitConnected(store)
                val boolKey = PreferenceKey("enabled", false)
                val textKey = PreferenceKey("text", "default")
                assertIs<PreferenceWriteResult.Success>(store.write(boolKey, true))
                assertIs<PreferenceWriteResult.Success>(store.write(textKey, "value"))
                assertIs<PreferenceWriteResult.Success>(store.delete(boolKey))
                assertEquals(false, store.read(boolKey))
                assertEquals("value", store.read(textKey))
                assertIs<PreferenceWriteResult.Success>(store.clear())
                assertEquals("default", store.read(textKey))
            } finally {
                scope.cancel()
                directory.deleteRecursively()
            }
        }

    @Test
    fun typeMismatchIsRejectedWithoutChangingStoredValue() =
        runBlocking {
            val directory = Files.createTempDirectory("meowui-store-").toFile()
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
            try {
                val store = newStore(directory.resolve("type.preferences_pb"), scope)
                awaitConnected(store)
                val integer = PreferenceKey("shared", 1)
                val text = PreferenceKey("shared", "one")
                assertIs<PreferenceWriteResult.Success>(store.write(integer, 7))
                val result = store.write(text, "two")
                val failure = assertIs<PreferenceWriteResult.Failure>(result)
                assertIs<PreferenceTypeMismatchException>(failure.cause)
                assertEquals(7, store.read(integer))
            } finally {
                scope.cancel()
                directory.deleteRecursively()
            }
        }

    @Test
    fun sameFileFactoryReturnsOneStoreAndNamesCannotEscapeDirectory() {
        val directory = Files.createTempDirectory("meowui-store-").toFile()
        try {
            val first = meowPersistentPreferenceStore(directory, "shared")
            val second = meowPersistentPreferenceStore(directory, "shared")
            val other = meowPersistentPreferenceStore(directory, "other")
            assertSame(first, second)
            assertNotSame(first, other)
            for (invalid in listOf("", ".", "..", "../escape", "nested/name", "name/")) {
                assertFailsWith<IllegalArgumentException> {
                    requireValidPreferenceStoreName(invalid)
                }
            }
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun loadFailureIsReportedAndWritesDoNotPretendToSucceed() =
        runBlocking {
            val directory = Files.createTempDirectory("meowui-corrupt-").toFile()
            val corrupted = directory.resolve("unavailable.preferences_pb")
            corrupted.writeBytes(byteArrayOf(0x7f, 0x00, 0x01, 0x55))
            try {
                val store = meowPersistentPreferenceStore(directory, "unavailable")
                val state =
                    withTimeout(2_000) {
                        store.connectionState.filter { it is PreferenceConnectionState.Disconnected }.first()
                    }
                assertIs<PreferenceConnectionState.Disconnected>(state)
                val result = store.write(PreferenceKey("enabled", false), true)
                val notConnected = assertIs<PreferenceWriteResult.NotConnected>(result)
                assertIs<PreferenceConnectionState.Disconnected>(notConnected.state)
                Unit
            } finally {
                directory.deleteRecursively()
            }
        }

    @Test
    fun connectionStateReachesConnected() =
        runBlocking {
            val directory = Files.createTempDirectory("meowui-store-").toFile()
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
            try {
                val store = newStore(directory.resolve("state.preferences_pb"), scope)
                assertEquals(
                    PreferenceConnectionState.Connected,
                    withTimeout(2_000) { store.connectionState.filter { it is PreferenceConnectionState.Connected }.first() },
                )
            } finally {
                scope.cancel()
                directory.deleteRecursively()
            }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun applicationOwnedDataStoreIsUsedDirectlyAndRejectsWritesAfterScopeEnds() =
        runTest {
            val storedKey = intPreferencesKey("count")
            val values = MutableStateFlow<Preferences>(preferencesOf(storedKey to 7))
            var updates = 0
            val dataStore =
                object : DataStore<Preferences> {
                    override val data: Flow<Preferences> = values

                    override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
                        updates++
                        return transform(values.value).also { values.value = it }
                    }
                }
            val owner = SupervisorJob(coroutineContext[Job])
            val store = DataStorePreferenceStore(dataStore, CoroutineScope(coroutineContext + owner))
            try {
                val key = PreferenceKey("count", 0)
                runCurrent()
                assertEquals(7, store.read(key))
                assertIs<PreferenceWriteResult.Success>(store.write(key, 8))
                assertEquals(8, values.value[storedKey])
                assertEquals(8, store.read(key))
                assertEquals(1, updates)

                owner.cancel()
                runCurrent()
                assertIs<PreferenceConnectionState.Disconnected>(store.connectionState.value)
                assertIs<PreferenceWriteResult.NotConnected>(store.write(key, 9))
                assertEquals(1, updates)
            } finally {
                owner.cancel()
            }
        }

    @Test
    fun cancelledOwnerBeforeInitialLoadDoesNotLeaveWritesWaiting() =
        runTest {
            val dataStore =
                object : DataStore<Preferences> {
                    override val data: Flow<Preferences> = flow { awaitCancellation() }

                    override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
                        error("A cancelled store must not write")
                }
            val owner = SupervisorJob().apply { cancel() }
            val store = DataStorePreferenceStore(dataStore, CoroutineScope(coroutineContext + owner))
            withTimeout(2_000) {
                assertIs<PreferenceWriteResult.NotConnected>(store.write(PreferenceKey("enabled", false), true))
            }
            Unit
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun writeWaitsForInitialLoadBeforeUpdatingData() =
        runTest {
            val storedKey = intPreferencesKey("count")
            val values = MutableStateFlow<Preferences>(preferencesOf(storedKey to 7))
            val loaded = CompletableDeferred<Unit>()
            var updates = 0
            val dataStore =
                object : DataStore<Preferences> {
                    override val data: Flow<Preferences> =
                        flow {
                            loaded.await()
                            values.collect { emit(it) }
                        }

                    override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
                        updates++
                        return transform(values.value).also { values.value = it }
                    }
                }
            val owner = SupervisorJob(coroutineContext[Job])
            val store = DataStorePreferenceStore(dataStore, CoroutineScope(coroutineContext + owner))
            try {
                val key = PreferenceKey("count", 0)
                val write = async { store.write(key, 8) }
                runCurrent()
                assertEquals(PreferenceConnectionState.Connecting, store.connectionState.value)
                assertFalse(write.isCompleted)
                assertEquals(0, updates)
                assertEquals(7, values.value[storedKey])

                loaded.complete(Unit)
                assertIs<PreferenceWriteResult.Success>(withTimeout(2_000) { write.await() })
                assertEquals(PreferenceConnectionState.Connected, store.connectionState.value)
                assertEquals(8, store.read(key))
                assertEquals(8, values.value[storedKey])
                assertEquals(1, updates)
            } finally {
                owner.cancel()
            }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun committedMutationsSucceedWhenOwnerStopsBeforeSnapshotIsObserved() =
        runTest {
            for (operation in listOf("write", "delete", "clear")) {
                val storedKey = intPreferencesKey("count")
                var persisted = preferencesOf(storedKey to 7)
                var updates = 0
                val owner = SupervisorJob(coroutineContext[Job])
                val dataStore =
                    object : DataStore<Preferences> {
                        override val data: Flow<Preferences> =
                            flow {
                                emit(persisted)
                                awaitCancellation()
                            }

                        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
                            persisted = transform(persisted)
                            updates++
                            // Commit completes, but its value never reaches the collector.
                            owner.cancel()
                            owner.join()
                            return persisted
                        }
                    }
                val store = DataStorePreferenceStore(dataStore, CoroutineScope(coroutineContext + owner))
                try {
                    val key = PreferenceKey("count", 0)
                    runCurrent()
                    val result =
                        withTimeout(2_000) {
                            when (operation) {
                                "write" -> store.write(key, 8)
                                "delete" -> store.delete(key)
                                else -> store.clear()
                            }
                        }
                    assertIs<PreferenceWriteResult.Success>(result)
                    val expected = if (operation == "write") 8 else 0
                    assertEquals(expected, persisted[storedKey] ?: 0)
                    assertEquals(expected, store.read(key))
                    assertEquals(expected, store.observe(key).first())
                    assertIs<PreferenceConnectionState.Disconnected>(store.connectionState.value)
                    assertIs<PreferenceWriteResult.NotConnected>(store.write(key, 9))
                    assertEquals(1, updates)
                } finally {
                    owner.cancel()
                }
            }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun failedMutationsDoNotPublishUncommittedValues() =
        runTest {
            val storedKey = intPreferencesKey("count")
            val persisted = preferencesOf(storedKey to 7)
            val failure = IllegalStateException("Commit failed")
            val dataStore =
                object : DataStore<Preferences> {
                    override val data: Flow<Preferences> = MutableStateFlow(persisted)

                    override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
                        transform(persisted)
                        throw failure
                    }
                }
            val owner = SupervisorJob(coroutineContext[Job])
            val store = DataStorePreferenceStore(dataStore, CoroutineScope(coroutineContext + owner))
            try {
                val key = PreferenceKey("count", 0)
                runCurrent()
                for (operation in listOf("write", "delete", "clear")) {
                    val result =
                        when (operation) {
                            "write" -> store.write(key, 8)
                            "delete" -> store.delete(key)
                            else -> store.clear()
                        }
                    assertSame(failure, assertIs<PreferenceWriteResult.Failure>(result).cause)
                    assertEquals(7, store.read(key))
                    assertEquals(7, persisted[storedKey])
                }
            } finally {
                owner.cancel()
            }
        }

    private fun newStore(
        file: java.io.File,
        scope: CoroutineScope,
    ): DataStorePreferenceStore =
        DataStorePreferenceStore(
            PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { file },
            ),
            scope,
        )

    private suspend fun awaitConnected(store: DataStorePreferenceStore) {
        withTimeout(2_000) {
            store.connectionState.filter { it is PreferenceConnectionState.Connected }.first()
        }
    }
}
