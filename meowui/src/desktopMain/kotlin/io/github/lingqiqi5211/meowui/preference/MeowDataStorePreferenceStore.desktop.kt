package io.github.lingqiqi5211.meowui.preference

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import io.github.lingqiqi5211.meowui.core.preference.PreferenceConnectionState
import io.github.lingqiqi5211.meowui.core.preference.PreferenceStore
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/** DataStore 的 Preferences 序列化只接受这个后缀。 */
private const val PreferenceStoreFileSuffix = ".preferences_pb"

/**
 * 返回 `directory/<name>.preferences_pb` 上的持久化 [PreferenceStore]。
 *
 * Desktop 没有应用私有目录的约定，不同应用可能共享同一用户目录，因此必须由调用方显式给出
 * [directory]（通常放在自己的配置目录下），不要指望不同应用共享同名文件。
 *
 * - 同一进程内同一文件只创建一个实例；重复调用返回同一个 store。
 * - [name] 只能是单段文件名（见 [requireValidPreferenceStoreName]），不能携带路径分隔符。
 * - 返回的 store 没有 `close`：生命周期由库管理，见 [DataStorePreferenceStore] 的说明。
 *
 * @param directory 存放该文件的目录，不存在时会创建。
 * @param name 存储名，不含目录与 `.preferences_pb` 后缀。
 */
fun meowPersistentPreferenceStore(
    directory: File,
    name: String,
): PreferenceStore {
    requireValidPreferenceStoreName(name)
    val file = File(directory, name + PreferenceStoreFileSuffix)
    return DesktopPreferenceStores.get(file)
}

/**
 * 组合内取得持久化 [PreferenceStore]，按 [directory] 与 [name] 记忆并复用进程实例。
 *
 * 返回的 store 可能仍处于 [PreferenceConnectionState.Connecting]，此时 [PreferenceStore.read]
 * 给出的是默认值；需要已加载的值请等待 `connectionState` 为 `Connected`。
 */
@Composable
fun rememberMeowPreferenceStore(
    directory: File,
    name: String,
): PreferenceStore = remember(directory, name) { meowPersistentPreferenceStore(directory, name) }

/** 同 Android：提前按绝对路径收敛成单实例，避免 DataStore 报同文件多实例。 */
private object DesktopPreferenceStores {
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
