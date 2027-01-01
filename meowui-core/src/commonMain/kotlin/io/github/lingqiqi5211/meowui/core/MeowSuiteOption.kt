package io.github.lingqiqi5211.meowui.core

import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey
import io.github.lingqiqi5211.meowui.core.preference.accepts
import io.github.lingqiqi5211.meowui.core.preference.copyValue

/**
 * 单套主题或可选扩展模块声明的可持久化、可向使用者开放调节的差异化配置项。
 *
 * 直接复用 [PreferenceKey] 的名称、类型约束与安全默认值，使新增主题专属差异项（如对比度等级、
 * 动效开关、回弹阻尼、玻璃材质等）无需改动核心外观数据类即可自动参与持久化与外观页渲染。
 *
 * @param key 对应的偏好键，包含字段名、类型与默认值。
 * @param style 归属的界面风格；两种风格共用的选项传 `null`。
 */
class MeowSuiteOption<T : Any>(
    val key: PreferenceKey<T>,
    val style: MeowUiStyle? = null,
) {
    override fun equals(other: Any?): Boolean =
        this === other || (other is MeowSuiteOption<*> && key == other.key && style == other.style)

    override fun hashCode(): Int = 31 * key.hashCode() + (style?.hashCode() ?: 0)

    override fun toString(): String = "MeowSuiteOption(key=${key.name}, style=$style)"
}

/**
 * 承载各主题套件与扩展模块差异项当前值的不可变键值表。
 */
class MeowSuiteValues(
    entries: Map<String, Any> = emptyMap(),
) {
    private val map: Map<String, Any> = entries.toMap()

    val rawEntries: Map<String, Any>
        get() = map

    operator fun <T : Any> get(option: MeowSuiteOption<T>): T {
        val raw = map[option.key.name] ?: return option.key.defaultValue
        return if (option.key.type.accepts(raw)) option.key.type.copyValue(raw) else option.key.defaultValue
    }

    fun <T : Any> with(
        option: MeowSuiteOption<T>,
        value: T,
    ): MeowSuiteValues {
        val copied = option.key.type.copyValue(value)
        if (copied == option.key.defaultValue) {
            if (!map.containsKey(option.key.name)) return this
            val next = LinkedHashMap(map)
            next.remove(option.key.name)
            return if (next.isEmpty()) Empty else MeowSuiteValues(next)
        }
        if (map[option.key.name] == copied) return this
        val next = LinkedHashMap(map)
        next[option.key.name] = copied
        return MeowSuiteValues(next)
    }

    override fun equals(other: Any?): Boolean = this === other || (other is MeowSuiteValues && map == other.map)

    override fun hashCode(): Int = map.hashCode()

    override fun toString(): String = "MeowSuiteValues($map)"

    companion object {
        val Empty: MeowSuiteValues = MeowSuiteValues()
    }
}

/**
 * 内置主题历史已有的三项差异化开关标准键，供核心外观状态兼容属性与各对应套件共享同一真相源。
 */
object MeowBuiltInSuiteOptions {
    val MaterialAmoledDark: MeowSuiteOption<Boolean> =
        MeowSuiteOption(
            key = PreferenceKey("meow_appearance_amoled_dark", false),
            style = MeowUiStyle.MaterialExpressive,
        )

    val MiuixMonetEnabled: MeowSuiteOption<Boolean> =
        MeowSuiteOption(
            key = PreferenceKey("meow_appearance_miuix_monet", true),
            style = MeowUiStyle.Miuix,
        )

    val MiuixGlassEnabled: MeowSuiteOption<Boolean> =
        MeowSuiteOption(
            key = PreferenceKey("meow_appearance_miuix_glass", false),
            style = MeowUiStyle.Miuix,
        )
}
