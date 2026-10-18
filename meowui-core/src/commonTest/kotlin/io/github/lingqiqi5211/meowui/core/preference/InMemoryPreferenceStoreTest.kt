package io.github.lingqiqi5211.meowui.core.preference

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class InMemoryPreferenceStoreTest {
    @Test
    fun observeEmitsDefaultWritesAndDeletes() =
        runTest {
            val store = InMemoryPreferenceStore()
            val key = PreferenceKey.boolean("enabled")
            val emissions = Channel<Boolean>(Channel.UNLIMITED)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                store.observe(key).collect(emissions::send)
            }

            assertFalse(emissions.receiveWithinTest())
            assertEquals(PreferenceWriteResult.Success, store.write(key, true))
            assertTrue(emissions.receiveWithinTest())
            assertEquals(PreferenceWriteResult.Success, store.delete(key))
            assertFalse(emissions.receiveWithinTest())

            emissions.cancel()
        }

    @Test
    fun connectionStateIsObservableAndBlocksMutations() =
        runTest {
            val disconnected =
                PreferenceConnectionState.Disconnected(
                    IllegalStateException("service unavailable"),
                )
            val store = InMemoryPreferenceStore(disconnected)
            val key = PreferenceKey.int("count", 2)
            val states = Channel<PreferenceConnectionState>(Channel.UNLIMITED)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                store.connectionState.collect(states::send)
            }

            assertEquals(disconnected, states.receiveWithinTest())
            assertEquals(
                PreferenceWriteResult.NotConnected(disconnected),
                store.write(key, 5),
            )
            assertEquals(2, store.read(key))

            store.updateConnectionState(PreferenceConnectionState.Connected)
            assertEquals(PreferenceConnectionState.Connected, states.receiveWithinTest())
            assertEquals(PreferenceWriteResult.Success, store.write(key, 5))
            assertEquals(5, store.read(key))

            states.cancel()
        }

    @Test
    fun conflictingTypesFailWithoutReplacingTheStoredValue() =
        runTest {
            val store = InMemoryPreferenceStore()
            val booleanKey = PreferenceKey.boolean("shared")
            val intKey = PreferenceKey.int("shared")

            assertEquals(PreferenceWriteResult.Success, store.write(booleanKey, true))

            val result = store.write(intKey, 1)
            assertTrue(result is PreferenceWriteResult.Failure)
            assertTrue(result.cause is PreferenceTypeMismatchException)
            assertTrue(store.read(booleanKey))
            assertFailsWith<PreferenceTypeMismatchException> {
                store.read(intKey)
            }
        }

    @Test
    fun clearResetsAllKeysAndDoesNotRunWhileDisconnected() =
        runTest {
            val store = InMemoryPreferenceStore()
            val enabled = PreferenceKey.boolean("enabled")
            val title = PreferenceKey.string("title", "default")

            assertEquals(PreferenceWriteResult.Success, store.write(enabled, true))
            assertEquals(PreferenceWriteResult.Success, store.write(title, "custom"))

            val disconnected = PreferenceConnectionState.Disconnected()
            store.updateConnectionState(disconnected)
            assertEquals(
                PreferenceWriteResult.NotConnected(disconnected),
                store.clear(),
            )
            assertTrue(store.read(enabled))
            assertEquals("custom", store.read(title))

            store.updateConnectionState(PreferenceConnectionState.Connected)
            assertEquals(PreferenceWriteResult.Success, store.clear())
            assertFalse(store.read(enabled))
            assertEquals("default", store.read(title))
        }

    @Test
    fun stringSetsAreCopiedBeforeStorage() =
        runTest {
            val store = InMemoryPreferenceStore()
            val key = PreferenceKey.stringSet("items")
            val source = linkedSetOf("one", "two")

            assertEquals(PreferenceWriteResult.Success, store.write(key, source))
            source += "three"

            assertEquals(setOf("one", "two"), store.read(key))
        }

    @Test
    fun concurrentWritesReachTheFinalStoredValueWithASlowObserver() =
        runTest {
            val store = InMemoryPreferenceStore()
            val key = PreferenceKey.int("count")
            val observed = Channel<Int>(Channel.UNLIMITED)
            val observer =
                launch(UnconfinedTestDispatcher(testScheduler)) {
                    store.observe(key).collect { value ->
                        observed.send(value)
                        // 慢观察者：写入期间只消费当时的最新值，StateFlow 允许合并中间值。
                        delay(100)
                    }
                }

            assertEquals(0, observed.receiveWithinTest())

            coroutineScope {
                repeat(50) { index ->
                    launch(UnconfinedTestDispatcher(testScheduler)) { store.write(key, index + 1) }
                }
            }

            val storedValue = store.read(key)
            assertTrue(storedValue in 1..50)

            // 观察者落后于写入：推进虚拟时间后必须补到最终值，而不是停在某个中间值。
            advanceTimeBy(200)
            val observedValues =
                generateSequence {
                    observed.tryReceive().getOrNull()
                }.toList()
            assertTrue(observedValues.isNotEmpty())
            assertTrue(observedValues.all { it in 1..50 })
            assertEquals(observedValues.sorted(), observedValues)
            assertEquals(storedValue, observedValues.last())

            observer.cancelAndJoin()
        }

    private suspend fun <T> Channel<T>.receiveWithinTest(): T = withTimeout(2_000) { receive() }
}
