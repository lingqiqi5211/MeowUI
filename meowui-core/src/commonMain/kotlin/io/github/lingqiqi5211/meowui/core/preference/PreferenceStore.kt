package io.github.lingqiqi5211.meowui.core.preference

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

sealed interface PreferenceConnectionState {
    data object Connecting : PreferenceConnectionState

    data object Connected : PreferenceConnectionState

    data class Disconnected(
        val cause: Throwable? = null,
    ) : PreferenceConnectionState
}

sealed interface PreferenceWriteResult {
    data object Success : PreferenceWriteResult

    data class NotConnected(
        val state: PreferenceConnectionState,
    ) : PreferenceWriteResult

    data class Failure(
        val cause: Throwable,
    ) : PreferenceWriteResult
}

/** Read-only access to typed preferences, independent of the persistence backend. */
interface PreferenceReader {
    /** Connecting means the first snapshot is not ready; Disconnected retains its cause. */
    val connectionState: StateFlow<PreferenceConnectionState>

    /**
     * Returns the latest value available in this process, or the key default when absent.
     * Reads must not perform disk I/O or IPC. Before initial loading, defaults may be returned;
     * observe [connectionState] when a screen must wait for persisted values.
     */
    fun <T : Any> read(key: PreferenceKey<T>): T

    /**
     * Emits the current value when collection starts, followed by subsequent updates.
     *
     * Implementations backed by [StateFlow] (such as the in-memory store) conflate
     * updates for slow collectors: intermediate values may be skipped in favor of
     * the latest available state.
     */
    fun <T : Any> observe(key: PreferenceKey<T>): Flow<T>
}

/**
 * Writable preferences. Inject an implementation into MeowPreferenceProvider to bind UI keys.
 *
 * Operations suspend until the backend reports their result; Success is not merely queued work.
 * Durability follows the backend contract. Cancellation propagates and does not imply rollback.
 * Individual writes must be thread-safe; a separate read followed by write is not a transaction.
 * Backup formats, value-range validation and cross-process access belong to the application.
 */
interface PreferenceStore : PreferenceReader {
    suspend fun <T : Any> write(
        key: PreferenceKey<T>,
        value: T,
    ): PreferenceWriteResult

    suspend fun delete(key: PreferenceKey<*>): PreferenceWriteResult

    suspend fun clear(): PreferenceWriteResult
}
