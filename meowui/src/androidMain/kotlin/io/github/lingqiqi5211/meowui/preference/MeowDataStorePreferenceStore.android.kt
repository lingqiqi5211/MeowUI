package io.github.lingqiqi5211.meowui.preference

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import io.github.lingqiqi5211.meowui.core.preference.PreferenceConnectionState
import io.github.lingqiqi5211.meowui.core.preference.PreferenceStore
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/** 与 DataStore 默认目录一致，便于与已有 `preferencesDataStore` 文件共用同一位置。 */
private const val PreferenceStoreDirectoryName = "datastore"

/** DataStore 的 Preferences 序列化只接受这个后缀。 */
private const val PreferenceStoreFileSuffix = ".preferences_pb"

/**
 * 返回应用私有目录下的持久化 [PreferenceStore]。
 *
 * - 文件位于 `<applicationContext.filesDir>/datastore/<name>.preferences_pb`。
 * - 同一进程内同一文件只创建一个实例；重复调用返回同一个 store。
 * - [name] 只能是单段文件名（见 [requireValidPreferenceStoreName]），不能携带路径分隔符。
 * - 返回的 store 没有 `close`：生命周期由库管理，见 [DataStorePreferenceStore] 的说明。
 *
 * @param name 存储名，不含目录与 `.preferences_pb` 后缀。
 */
fun meowPersistentPreferenceStore(
    context: Context,
    name: String,
): PreferenceStore {
    requireValidPreferenceStoreName(name)
    val file =
        File(
            File(context.applicationContext.filesDir, PreferenceStoreDirectoryName),
            name + PreferenceStoreFileSuffix,
        )
    return AndroidPreferenceStores.get(file)
}

/**
 * 组合内取得持久化 [PreferenceStore]，按 [name] 记忆并复用进程实例。
 *
 * 返回的 store 可能仍处于 [PreferenceConnectionState.Connecting]，此时 [PreferenceStore.read]
 * 给出的是默认值；需要已加载的值请等待 `connectionState` 为 `Connected`。
 */
@Composable
fun rememberMeowPreferenceStore(name: String): PreferenceStore {
    val context = LocalContext.current.applicationContext
    return remember(context, name) { meowPersistentPreferenceStore(context, name) }
}

/**
 * 按绝对路径复用实例。
 *
 * DataStore 自己也会拒绝同一文件的两个活跃实例；这里提前收敛为“返回同一个 store”，
 * 简单接入方不必自行管理 close/reopen。
 */
private object AndroidPreferenceStores {
    private val stores = ConcurrentHashMap<String, PreferenceStore>()

    fun get(file: File): PreferenceStore =
        stores.computeIfAbsent(file.absolutePath) {
            DataStorePreferenceStore(
                dataStore =
                    PreferenceDataStoreFactory.create(
                        scope = meowPreferenceStoreScope,
                        produceFile = { file },
                    ),
                scope = meowPreferenceStoreScope,
            )
        }
}
