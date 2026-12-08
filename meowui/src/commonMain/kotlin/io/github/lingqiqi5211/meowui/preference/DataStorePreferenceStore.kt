package io.github.lingqiqi5211.meowui.preference

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import io.github.lingqiqi5211.meowui.core.preference.PreferenceConnectionState
import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey
import io.github.lingqiqi5211.meowui.core.preference.PreferenceStore
import io.github.lingqiqi5211.meowui.core.preference.PreferenceType
import io.github.lingqiqi5211.meowui.core.preference.PreferenceTypeMismatchException
import io.github.lingqiqi5211.meowui.core.preference.PreferenceWriteResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.cancellation.CancellationException

/** 库持有的进程级 scope：collector 必须活过任何 composition。 */
internal val meowPreferenceStoreScope: CoroutineScope =
    CoroutineScope(SupervisorJob() + Dispatchers.Default)

/**
 * 由 AndroidX DataStore Preferences 支撑的普通应用本地 [PreferenceStore]。
 *
 * 平台工厂 `meowPersistentPreferenceStore` / `rememberMeowPreferenceStore` 返回 [PreferenceStore]，
 * 按文件在进程内复用，生命周期由库管理。
 *
 * 应用已有 DataStore 时可直接创建 `DataStorePreferenceStore(dataStore, scope)`：
 * - 同一 DataStore 只创建一个适配器，所有写入经该适配器执行，避免并行写入跳过提交快照。
 * - [scope] 必须覆盖使用期；取消后停止观察并拒绝后续写入，不关闭传入的 DataStore。
 *   写入协程未取消且 updateData 已成功返回时，仍补齐内存快照并返回 Success。
 *   写入协程自身的取消照常传播，不代表已持久化的数据被撤销。
 * - 不复制持久化数据，不迁移 SharedPreferences，也不提供跨应用共享。
 *
 * 准备状态：
 * - [connectionState] 以 [PreferenceConnectionState.Connecting] 开始；首次读盘成功后变为
 *   [PreferenceConnectionState.Connected]，失败变为 [PreferenceConnectionState.Disconnected]
 *   并保留原因。启动失败不会清空、重建或迁移已有文件。
 * - [read] 只读内存快照，不在调用线程做磁盘 I/O。加载期间读到的是默认值；
 *   需要持久值先就位的界面应等待 [connectionState] 为 Connected。
 * - 写入在首次读盘完成前挂起等待，不会先写入默认值。
 * - 仅支持单进程：DataStore 不做跨进程同步，两个进程写同一文件会互相覆盖。
 *
 * 文件中本库不支持的条目（例如其它代码写入的 `Double`/`ByteArray`，或同名不同型的两条记录）
 * 既不迁移也不删除：[read] 抛出 [IllegalStateException]，[write]/[delete] 返回
 * [PreferenceWriteResult.Failure]，[clear] 只清理本库能表示的类型。
 */
class DataStorePreferenceStore(
    private val dataStore: DataStore<Preferences>,
    scope: CoroutineScope,
) : PreferenceStore {
    private sealed interface StoredPreference {
        class Supported(
            val type: PreferenceType<*>,
            val value: Any,
        ) : StoredPreference

        class Unusable(
            val typeName: String,
        ) : StoredPreference
    }

    private data class Snapshot(
        val preferences: Preferences,
        val entries: Map<String, StoredPreference>,
    )

    private val mutationMutex = Mutex()

    /**
     * collector 活跃时是唯一生产者，快照顺序与 DataStore 发射顺序一致。
     * collector 终止后，在途写入可用已提交结果补齐最终快照。
     */
    private val applied = MutableStateFlow<Snapshot?>(null)

    private val mutableConnectionState =
        MutableStateFlow<PreferenceConnectionState>(PreferenceConnectionState.Connecting)

    /** 首次读盘完成（成功或失败）；写入等待它，读路径不等待。 */
    private val initialLoad = CompletableDeferred<Unit>()

    override val connectionState: StateFlow<PreferenceConnectionState> =
        mutableConnectionState.asStateFlow()

    init {
        scope
            .launch {
                try {
                    dataStore.data.collect { preferences ->
                        applied.value = Snapshot(preferences, describe(preferences))
                        if (!initialLoad.isCompleted) {
                            mutableConnectionState.value = PreferenceConnectionState.Connected
                            initialLoad.complete(Unit)
                        }
                    }
                } catch (cause: CancellationException) {
                    throw cause
                } catch (cause: Throwable) {
                    mutableConnectionState.value = PreferenceConnectionState.Disconnected(cause)
                    initialLoad.complete(Unit)
                }
            }.invokeOnCompletion { cause ->
                val disconnected =
                    mutableConnectionState.value as? PreferenceConnectionState.Disconnected
                        ?: PreferenceConnectionState.Disconnected(cause)
                mutableConnectionState.value = disconnected
                initialLoad.complete(Unit)
            }
    }

    override fun <T : Any> read(key: PreferenceKey<T>): T = readFrom(applied.value?.entries, key)

    override fun <T : Any> observe(key: PreferenceKey<T>): Flow<T> =
        applied
            .map { readFrom(it?.entries, key) }
            .distinctUntilChanged()

    override suspend fun <T : Any> write(
        key: PreferenceKey<T>,
        value: T,
    ): PreferenceWriteResult {
        val storedValue =
            try {
                key.type.copyCheckedValue(value)
            } catch (cause: IllegalArgumentException) {
                return PreferenceWriteResult.Failure(cause)
            }

        return mutationMutex.withLock {
            awaitingLoadResult()?.let { return@withLock it }

            val current =
                applied.value ?: return@withLock PreferenceWriteResult.Failure(
                    IllegalStateException("Preference store is not ready."),
                )
            when (val existing = current.entries[key.name]) {
                is StoredPreference.Unusable -> {
                    return@withLock PreferenceWriteResult.Failure(
                        unusableStoredType(key.name, existing.typeName),
                    )
                }

                is StoredPreference.Supported -> {
                    if (existing.type != key.type) {
                        return@withLock PreferenceWriteResult.Failure(
                            PreferenceTypeMismatchException(
                                keyName = key.name,
                                expectedType = key.type,
                                actualType = existing.type,
                            ),
                        )
                    }
                    if (existing.value == storedValue) {
                        return@withLock PreferenceWriteResult.Success
                    }
                }

                null -> {
                    Unit
                }
            }

            runWrite {
                val committed =
                    dataStore.updateData { stored ->
                        current.entries[key.name]?.let { existing ->
                            requireCompatibleType(key.name, key.type, existing)
                        }
                        stored.toMutablePreferences().apply { putPreference(key, storedValue) }
                    }
                awaitApplied(committed)
            }
        }
    }

    override suspend fun delete(key: PreferenceKey<*>): PreferenceWriteResult =
        mutationMutex.withLock {
            awaitingLoadResult()?.let { return@withLock it }

            val current =
                applied.value ?: return@withLock PreferenceWriteResult.Failure(
                    IllegalStateException("Preference store is not ready."),
                )
            val existing = current.entries[key.name] ?: return@withLock PreferenceWriteResult.Success
            if (existing is StoredPreference.Supported && existing.type != key.type) {
                return@withLock PreferenceWriteResult.Failure(
                    PreferenceTypeMismatchException(
                        keyName = key.name,
                        expectedType = key.type,
                        actualType = existing.type,
                    ),
                )
            }

            runWrite {
                val committed =
                    dataStore.updateData { stored ->
                        requireCompatibleType(key.name, key.type, existing)
                        stored.toMutablePreferences().apply { removePreference(key) }
                    }
                awaitApplied(committed)
            }
        }

    override suspend fun clear(): PreferenceWriteResult =
        mutationMutex.withLock {
            awaitingLoadResult()?.let { return@withLock it }

            val current = applied.value
            val removable =
                current
                    ?.preferences
                    ?.asMap()
                    ?.keys
                    ?.filter { key ->
                        preferenceTypeOf(current.preferences[key]) != null
                    }.orEmpty()
            if (removable.isEmpty()) {
                return@withLock PreferenceWriteResult.Success
            }

            runWrite {
                val committed =
                    dataStore.updateData { stored ->
                        stored.toMutablePreferences().apply {
                            removable.forEach { removePreferenceKey(it) }
                        }
                    }
                awaitApplied(committed)
            }
        }

    /** [CancellationException] 必须传播；其余异常转成 [PreferenceWriteResult.Failure]。 */
    private suspend fun runWrite(block: suspend () -> Unit): PreferenceWriteResult =
        try {
            block()
            PreferenceWriteResult.Success
        } catch (cause: CancellationException) {
            throw cause
        } catch (cause: Throwable) {
            PreferenceWriteResult.Failure(cause)
        }

    /**
     * 等待 collector 应用这次提交。
     *
     * 写入由 [mutationMutex] 串行。collector 活跃时按发射顺序应用快照；
     * 若已终止，则用 updateData 返回的已提交值补齐快照，不把观察停止当作提交失败。
     */
    private suspend fun awaitApplied(committed: Preferences) {
        if (matches(applied.value, committed)) return
        val result =
            combine(applied, connectionState) { snapshot, state -> snapshot to state }
                .first { (snapshot, state) ->
                    matches(snapshot, committed) || state is PreferenceConnectionState.Disconnected
                }
        if (result.second is PreferenceConnectionState.Disconnected &&
            !matches(result.first, committed)
        ) {
            // Disconnected 只在 collector 不会再更新快照时发布。
            // updateData 已成功返回，且 mutationMutex 仍阻止下一次修改。
            applied.value = Snapshot(committed, describe(committed))
        }
    }

    private fun matches(
        snapshot: Snapshot?,
        preferences: Preferences,
    ): Boolean = snapshot != null && snapshot.preferences.asMap() == preferences.asMap()

    /**
     * 读取首次读盘结果。加载未完成时挂起等待，避免调用方在 [PreferenceConnectionState.Connecting]
     * 期间写入却拿到默认值语义。
     *
     * collector 不持有 [mutationMutex]，因此这里不会与写入互锁。
     */
    private suspend fun awaitingLoadResult(): PreferenceWriteResult.NotConnected? {
        initialLoad.await()
        val state = connectionState.value
        return if (state == PreferenceConnectionState.Connected) {
            null
        } else {
            PreferenceWriteResult.NotConnected(state)
        }
    }

    private fun describe(preferences: Preferences): Map<String, StoredPreference> {
        val dataStoreEntries = preferences.asMap()
        val snapshot = LinkedHashMap<String, StoredPreference>(dataStoreEntries.size)
        // 同一个 name 带有不同存储类型时无法确定该用哪一个，也不允许静默覆盖。
        val conflictingNames = HashSet<String>()
        dataStoreEntries.forEach { (dataStoreKey, value) ->
            val name = dataStoreKey.name
            val type = preferenceTypeOf(value)
            val stored =
                if (type == null) {
                    StoredPreference.Unusable(value::class.simpleName ?: "Unknown")
                } else {
                    StoredPreference.Supported(type, copyStoredValue(type, value))
                }
            val previous = snapshot[name]
            when {
                previous == null -> snapshot[name] = stored

                previous is StoredPreference.Supported &&
                    stored is StoredPreference.Supported &&
                    previous.type == stored.type -> Unit

                else -> conflictingNames += name
            }
        }
        conflictingNames.forEach { name ->
            val types =
                dataStoreEntries
                    .filterKeys { it.name == name }
                    .values
                    .map { it::class.simpleName ?: "Unknown" }
                    .distinct()
                    .joinToString()
            snapshot[name] = StoredPreference.Unusable(types)
        }
        return snapshot
    }

    private fun requireCompatibleType(
        name: String,
        expectedType: PreferenceType<*>,
        existing: StoredPreference,
    ) {
        when (existing) {
            is StoredPreference.Unusable -> {
                throw unusableStoredType(name, existing.typeName)
            }

            is StoredPreference.Supported -> {
                if (existing.type != expectedType) {
                    throw PreferenceTypeMismatchException(
                        keyName = name,
                        expectedType = expectedType,
                        actualType = existing.type,
                    )
                }
            }
        }
    }

    private fun <T : Any> readFrom(
        entries: Map<String, StoredPreference>?,
        key: PreferenceKey<T>,
    ): T =
        when (val stored = entries?.get(key.name)) {
            null -> {
                key.defaultValue
            }

            is StoredPreference.Unusable -> {
                throw unusableStoredType(key.name, stored.typeName)
            }

            is StoredPreference.Supported -> {
                if (stored.type != key.type) {
                    throw PreferenceTypeMismatchException(
                        keyName = key.name,
                        expectedType = key.type,
                        actualType = stored.type,
                    )
                }
                key.type.copyCheckedValue(stored.value)
            }
        }
}

private fun unusableStoredType(
    keyName: String,
    actualTypeName: String,
): IllegalStateException =
    IllegalStateException(
        "Preference '$keyName' is stored as $actualTypeName, which MeowUI cannot represent.",
    )

private fun MutablePreferences.putPreference(
    key: PreferenceKey<*>,
    value: Any,
) {
    when (key.type) {
        PreferenceType.Boolean -> {
            this[booleanPreferencesKey(key.name)] = value as Boolean
        }

        PreferenceType.Int -> {
            this[intPreferencesKey(key.name)] = value as Int
        }

        PreferenceType.Long -> {
            this[longPreferencesKey(key.name)] = value as Long
        }

        PreferenceType.Float -> {
            this[floatPreferencesKey(key.name)] = value as Float
        }

        PreferenceType.String -> {
            this[stringPreferencesKey(key.name)] = value as String
        }

        PreferenceType.StringSet -> {
            @Suppress("UNCHECKED_CAST")
            this[stringSetPreferencesKey(key.name)] = (value as Set<String>).toSet()
        }
    }
}

private fun MutablePreferences.removePreference(key: PreferenceKey<*>) {
    when (key.type) {
        PreferenceType.Boolean -> remove(booleanPreferencesKey(key.name))
        PreferenceType.Int -> remove(intPreferencesKey(key.name))
        PreferenceType.Long -> remove(longPreferencesKey(key.name))
        PreferenceType.Float -> remove(floatPreferencesKey(key.name))
        PreferenceType.String -> remove(stringPreferencesKey(key.name))
        PreferenceType.StringSet -> remove(stringSetPreferencesKey(key.name))
    }
}

private fun MutablePreferences.removePreferenceKey(key: Preferences.Key<*>) {
    remove(key)
}

/**
 * DataStore 中值的运行期类型决定 [PreferenceType]；本库不认识的类型返回 `null`，
 * 由调用处当作“存在但不可用”处理，不覆盖也不删除。
 */
internal fun preferenceTypeOf(value: Any?): PreferenceType<*>? =
    when (value) {
        is Boolean -> PreferenceType.Boolean
        is Int -> PreferenceType.Int
        is Long -> PreferenceType.Long
        is Float -> PreferenceType.Float
        is String -> PreferenceType.String
        is Set<*> -> if (value.all { it is String }) PreferenceType.StringSet else null
        else -> null
    }

internal fun PreferenceType<*>.acceptsValue(value: Any?): Boolean = preferenceTypeOf(value) == this

/**
 * 复制并校验值。集合额外拷贝一份，读出的可变引用不会写回存储；
 * 与 `meowui-core` 中 key 的校验保持同一语义（那边的辅助函数是模块内可见）。
 */
internal fun <T : Any> PreferenceType<T>.copyCheckedValue(value: Any): T {
    require(acceptsValue(value)) {
        "Expected $valueName but received ${value::class.simpleName}."
    }

    @Suppress("UNCHECKED_CAST")
    return when (this) {
        PreferenceType.StringSet -> (value as Set<String>).toSet() as T
        else -> value as T
    }
}

private fun copyStoredValue(
    type: PreferenceType<*>,
    value: Any,
): Any =
    if (type == PreferenceType.StringSet) {
        @Suppress("UNCHECKED_CAST")
        (value as Set<String>).toSet()
    } else {
        value
    }

/**
 * 校验存储名只能是一段文件名。
 *
 * DataStore 要求文件以 `.preferences_pb` 结尾，这里只接受 `[A-Za-z0-9][A-Za-z0-9._-]*`，
 * 从而排除分隔符、`..`、空名与绝对路径，避免逃出应用指定的目录。
 */
internal fun requireValidPreferenceStoreName(name: String) {
    require(name.isNotBlank()) { "Preference store name must not be blank." }
    require(PreferenceStoreNamePattern.matches(name)) {
        "Preference store name '$name' must match ${PreferenceStoreNamePattern.pattern}."
    }
}

private val PreferenceStoreNamePattern = Regex("[A-Za-z0-9][A-Za-z0-9._-]*")
