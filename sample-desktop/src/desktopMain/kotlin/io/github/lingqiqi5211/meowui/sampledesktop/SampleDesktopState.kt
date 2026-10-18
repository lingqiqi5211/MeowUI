package io.github.lingqiqi5211.meowui.sampledesktop

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.lingqiqi5211.meowui.core.preference.InMemoryPreferenceStore

internal const val DesktopSearchTag = "desktop-search"
internal const val SliderRowTag = "desktop-slider"
internal const val StandaloneBarTag = "standalone-bar"

/** 页面路由直接作为 MeowNavHost 的稳定 key。 */
internal enum class SampleDesktopRoute { Home, Appearance, Details, StandaloneBar }

/**
 * 示例的唯一状态持有者。
 *
 * 页面栈、搜索展开状态与设置存储都在这里，正常启动时只由窗口内的页面读写。设置走
 * `InMemoryPreferenceStore`：进程退出即丢失，示例不读写磁盘。
 */
internal class SampleDesktopState {
    val store = InMemoryPreferenceStore()

    var backStack by mutableStateOf(listOf(SampleDesktopRoute.Home))

    var query by mutableStateOf("")

    var searchExpanded by mutableStateOf(false)
}
