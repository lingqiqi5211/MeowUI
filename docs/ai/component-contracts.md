# 组件契约

按功能族索引：先说这条契约必须成立的条件，再指向真实源码与组件手册段落。参数语义以源码为准，手册给人类可读的解释。

源码路径前缀：`core` = `meowui-core/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/core`，`ui` = `meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui`，`xposed` = `meowui-xposed/src/main/kotlin/io/github/lingqiqi5211/meowui`。

## 1. key 与存储

| 契约 | 源码 | 手册 |
| --- | --- | --- |
| `PreferenceKey<T : Any>` 携带名称、类型与默认值；支持 `Boolean`、`Int`、`Long`、`Float`、`String`、`Set<String>` | [`PreferenceKey.kt`](../../meowui-core/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/core/preference/PreferenceKey.kt) | [定义共享 key](../getting-started.md#定义共享-key) |
| `PreferenceReader` 提供 `read` / `observe` / `connectionState`；`PreferenceStore` 继承它并增加 `write` / `delete` / `clear` | [`PreferenceStore.kt`](../../meowui-core/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/core/preference/PreferenceStore.kt) | [普通应用：内置本地存储](../getting-started.md#普通应用内置本地存储) |
| 内存实现，仅用于预览与测试 | [`InMemoryPreferenceStore.kt`](../../meowui-core/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/core/preference/InMemoryPreferenceStore.kt) | 同上 |

必须成立：

- 同名 key 在所有进程中必须保持类型一致。不要依赖不同存储实现对类型冲突采用同一种报错方式；例如内存与本地存储会检查类型，Xposed 的读取失败可能按默认值回退。改名视为新 key，需要显式迁移。
- 默认值就是“存储不可用时的行为”，必须是安全值：可疑功能默认关闭、上限默认保守。
- `PreferenceKey`、`PreferenceReader` 与 `PreferenceStore` 都是 KMP 公共 API，签名里没有 Android 类型；业务读写只依赖契约。可选的 `DataStorePreferenceStore(dataStore, scope)` 在接入层接受应用的 DataStore，不复制数据。
- 单次读写不等于读改写事务；批量备份恢复、值域校验由应用按后端能力处理，不以多个 `write` 冒充原子操作。

## 2. 绑定层

| 契约 | 源码 | 手册 |
| --- | --- | --- |
| `MeowPreferenceProvider(store, onWriteResult, loadingContent, content)` 提供 store、加载边界与写入结果回调 | [`MeowPreferenceBinding.kt:28`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/preference/MeowPreferenceBinding.kt) | [开始使用](../getting-started.md#普通应用内置本地存储) |
| `rememberMeowPreferenceValue` 接受只读 `PreferenceReader`；可写的 `rememberMeowPreferenceState` 要求 `PreferenceStore` | [`MeowPreferenceBinding.kt:47`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/preference/MeowPreferenceBinding.kt) | [受控组件](../getting-started.md#受控组件) |
| `rememberMeowPreferenceConnectionState` 观察连接状态 | [`MeowPreferenceBinding.kt:80`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/preference/MeowPreferenceBinding.kt) | [连接状态](../xposed.md#连接状态) |
| `rememberMeowPreferenceWriter` 返回普通写函数，自带可选 `onWriteResult` | [`MeowPreferenceBinding.kt:88`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/preference/MeowPreferenceBinding.kt) | 同上 |
| `currentMeowPreferenceStore()` 取最近的 store，没有时抛错 | [`MeowPreferenceBinding.kt:41`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/preference/MeowPreferenceBinding.kt) | — |

必须成立：

- key 绑定组件必须在 `MeowPreferenceProvider`（普通应用）或 Xposed 宿主入口内使用；否则组合直接失败，不会静默读到默认值。
- Provider 在 `Connecting` 时只组合 `loadingContent`（默认为空），不组合依赖持久值的 `content`；`Connected` 后才显示真实快照。`Disconnected` 仍显示安全默认值，并禁用 key 绑定写入。
- 同一 key 的写入串行执行：一个绑定实例上的连续写入按顺序落地，不并发覆盖。
- 只能用一种写法：绑定 `key`，或自己持有 `value` + `onValueChange`。已经传了 `key` 时，不要在附加回调里再写同一个 key。

## 3. Section 与行身份

| 契约 | 源码 | 手册 |
| --- | --- | --- |
| `MeowPreferenceSection(modifier, title, content)`：`content` 是普通 builder，不是 Composable | [`MeowPreferenceSection.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowPreferenceSection.kt) | [设置分组](../components.md#设置分组) |
| `item` / `preference` / `info` / `action` / `switch` / `checkbox` / `slider` / `choice` / `multiChoice` / `textInput` 的行助手 | [`MeowPreferenceSection.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowPreferenceSection.kt) | [行助手](../components.md#行助手) |

必须成立：

- 每个可见行必须给唯一 `id: Any`。同一趟里重复 id 会抛 `IllegalArgumentException`；绑定 `PreferenceKey` 的行助手默认以 `key.name` 作为 `id`，同一分组内复用同一 key 时显式传不同 `id`。
- `if`、`for`、空列表按普通 Kotlin 语义生效；Material 分支首次绘制就拿到最终行数并算出分段圆角，不会先画错再修正。
- `stringResource`、`remember`、`LocalContext` 这类组合调用放在分组之前，或放进 `preference(id) { … }` 的叶子；直接在 builder 里调用 Composable 编译不过。每个 preference 声明一个始终存在的设置行，可见性、循环与排序在外层 builder 决定；叶子组合期间追加条目会报错。
- `preference` 放自带容器的 `MeowXxxPreference`，不用指定容器参数。`item` 用于自定义内容；自绘容器仍可用 `item(container = false)`。从 0.1.5 升级时，按[迁移指南](../migration-0.1-to-0.2.md)调整 Composable builder 和同名组件成员写法。

## 4. 开关、滑条、选择、文本

| 功能族 | 绑定 key 的实现 | 受控实现 | 手册 |
| --- | --- | --- | --- |
| Switch | [`MeowStoredPreferences.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowStoredPreferences.kt) | [`MeowPreferenceRows.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowPreferenceRows.kt) | [Switch](../components.md#switch) |
| Checkbox | [`MeowStoredPreferences.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowStoredPreferences.kt) | [`MeowPreferenceRows.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowPreferenceRows.kt) | [Checkbox](../components.md#checkbox) |
| Slider | [`MeowStoredPreferences.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowStoredPreferences.kt) | [`MeowPreferenceRows.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowPreferenceRows.kt) | [Slider](../components.md#slider) |
| Popup / 单选 | [`MeowStoredPreferences.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowStoredPreferences.kt) | [`MeowPreferenceRows.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowPreferenceRows.kt) | [Popup / Dropdown / Spinner](../components.md#popup--dropdown--spinner) |
| MultiChoice | [`MeowStoredPreferences.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowStoredPreferences.kt) | [`MeowPreferenceRows.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowPreferenceRows.kt) | [Popup / Dropdown / Spinner](../components.md#popup--dropdown--spinner) |
| Text input | [`MeowStoredPreferences.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowStoredPreferences.kt) | [`MeowPreferenceRows.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowPreferenceRows.kt) | [Text input](../components.md#text-input) |
| Info | — | [`MeowPreferenceRows.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowPreferenceRows.kt) | [Info](../components.md#info) |
| Action | — | [`MeowPreferenceRows.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowPreferenceRows.kt) | [Action](../components.md#action) |
| Button | — | [`MeowPreferenceRows.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowPreferenceRows.kt) | [Button](../components.md#button) |

必须成立：

- 绑定重载按组件区分：switch / checkbox 用 `PreferenceKey<Boolean>`，slider 用 `PreferenceKey<Float>`，textInput 用 `PreferenceKey<String>`；popup / `choice` 接受存储支持的任意 `PreferenceKey<T>`，包括 `Int`、`Long`、`Set<String>`。其它交互可通过值观察与受控组件组合。
- 开关、复选、单选只提交一次：整行可点，内部控件不再触发同一操作。`onCheckedChange`、`onValueChange` 只做业务通知。
- key 绑定滑条拖动期间显示草稿，松手才写一次；受控滑条的 `onValueChange` 则随值变化通知调用侧。`steps`、`valueText`、`showDefaultValue` / `defaultValue` 的语义两套风格一致。
- 附加 `onCheckedChange` / `onValueChange` 表示交互通知，不代表保存成功。保存结果以 `onWriteResult` 为准，不能在附加回调中直接显示成功。
- 文本输入在 Dialog 里确认后才提交，取消不写。
- `MeowInfoPreference` / `info` 是正常对比度的只读信息，无行点击和导航箭头，槽位只展示内容。不要用空回调或 disabled Action 代替。
- `MeowActionPreference(navigation = true)` 在两种风格下显示各自原生导航箭头；false 表示普通动作，不显示箭头。Miuix 不再对所有动作显示箭头。

## 5. 写入失败与连接状态

| 结果 | 含义 | 页面必须做的 |
| --- | --- | --- |
| `PreferenceWriteResult.Success` | 已提交 | 不需要提示 |
| `PreferenceWriteResult.NotConnected` | 当前没有可用连接（service 未绑定、存储未就绪） | 说明“没有保存” |
| `PreferenceWriteResult.Failure(cause)` | 写入失败，`cause` 保留原始异常 | 显示错误并记录 `cause` |

必须成立：

- 每个写入路径都要有可见失败渠道：`MeowPreferenceProvider(onWriteResult = …)`、`setMeowXposedContent(onWriteResult = …)`、`MeowXposedPreferenceHost(onWriteResult = …)` 或 `MeowXposedActivity.onWriteResult`。
- 失败不得被吞掉，也不得显示成“保存成功”。推荐用 `MeowTip(style = MeowTipStyle.Error)` 就地显示，并允许用户关闭。
- 连接状态为 `Connecting`、`Connected`、`Disconnected(cause)`。Provider 在 `Connecting` 时不组合页面；`Disconnected` 时 key 绑定组件自动禁用。内置 DataStore 的底层 `read` 在首次加载前仍可返回默认值，写入等待加载结果；Xposed 没有同样的等待保证，无可用后端时返回 `NotConnected`。Provider 外的直接读取仍须自行判断连接状态。
- 普通应用的 DataStore 入口是单进程的：同一文件不要再由另一个 DataStore delegate 打开。平台工厂管理实例；直接创建适配器时由应用管理 scope，同一 DataStore 仅一个适配器，所有写入经适配器执行，scope 取消后拒绝写入。

源码：[`PreferenceStore.kt`](../../meowui-core/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/core/preference/PreferenceStore.kt)、[`MeowStoredPreferences.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowStoredPreferences.kt)。手册：[写入结果](../xposed.md#写入结果)、[连接状态](../xposed.md#连接状态)、[Tip](../components.md#tip)。

## 6. 页面与主题

| 契约 | 源码 | 手册 |
| --- | --- | --- |
| `MeowTheme(appearance, config, dimensions, content)` 主题入口，`config` 必填；另有 `MeowTheme(style = …, config = …)` | [`MeowTheme.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/theme/MeowTheme.kt)、[`MeowThemeSuite.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/spi/MeowThemeSuite.kt) | [外观设置页](../components.md#外观设置页) |
| `MeowAppearancePage` / `MeowAppearanceContent`：按 `MeowConfig` 自动裁剪能力并渲染套件差异项 | [`MeowAppearancePage.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/appearance/MeowAppearancePage.kt) | [外观设置页](../components.md#外观设置页) |
| `MeowPreferencePage(title, …, content)` 顶栏 + 可滚动设置内容 | [`MeowPreferencePage.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowPreferencePage.kt) | [Preference page](../components.md#preference-page) |
| `MeowTip(message, …)` / `MeowTip(…, content)` + `MeowText`：支持结构化正文与可选关闭 | [`MeowTip.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/feedback/MeowTip.kt)、[`MeowText.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/feedback/MeowText.kt) | [Tip](../components.md#tip) |

必须成立：

- 外观设置复用 `MeowAppearancePage(appearance, onAppearanceChange, …)`，已有顶栏和滚动容器时用 `MeowAppearanceContent`；主题和页面共用一份 `MeowAppearance`。页面不保存设置，宿主处理回调与写入结果，用 `labels`/`options` 定制，不重复实现内置选项。
- 页面外层必须有一个 `MeowTheme`；库内组件读取当前风格与配色，没有主题会抛错。
- 配色、间距、形状来自 `MeowTheme.colors` / `typography` / `shapes` / `dimensions`，不要在组件里散落相近的魔法值。
- 子页面返回按钮通过 `MeowPreferencePage(onBackClick = …)` 获得风格原生形态。
- 图标按钮提供 `contentDescription`；选择、开关与导航项带正确角色与选中状态。
- `MeowTip` 的 `onDismissRequest` 只通知调用侧，必须搭配非空 `dismissContentDescription`；组件不持有显隐状态、不绑定存储。`actionText` 要搭配 `onAction`，操作与关闭各自独立。正文槽继承当前风格的内容色和 Material `LocalTextStyle`。

## 7. 平台边界

| 边界 | 普通应用 | Xposed |
| --- | --- | --- |
| 可用模块 | `meowui` | `meowui-xposed`（传递 `meowui`） |
| 存储入口 | `rememberMeowPreferenceStore` / `meowPersistentPreferenceStore` | `setMeowXposedContent` / `MeowXposedPreferenceHost` / `MeowXposedActivity` / `XposedModule.createPreferenceReader` |
| 远程连接 | 不需要 | 设置页通过 `XposedServicePreferenceStore` 跟随 service；Hook 侧通过 `XposedModule.getRemotePreferences` 创建 `XposedModulePreferenceReader`，不绑定设置页 service |
| 生命周期 | store 由库复用，不关闭 | `XposedServicePreferenceStore` 必须由持有者 `close()`；`MeowXposedPreferenceHost` 已在 `onDispose` 关闭 |
| 平台 | Android + Desktop（Desktop 只验证过 Windows 部分交互） | 仅 Android |

必须成立：

- Hook store 仅实现 `PreferenceReader`，不提供宿主写入。Hook 回调不依赖 Compose、Activity 或设置页生命周期；长期 store 只创建一次，collector 不重复启动。
- `preferenceName` 非空，设置进程与 Hook 进程使用同一个值。
- Desktop 侧没有 libxposed，也没有 `MeowActivity`/`setMeowContent`；Desktop 入口自己开窗口。

源码：[`MeowXposed.kt`](../../meowui-xposed/src/main/kotlin/io/github/lingqiqi5211/meowui/xposed/MeowXposed.kt)、[`LibXposedPreferenceStore.kt`](../../meowui-xposed/src/main/kotlin/io/github/lingqiqi5211/meowui/libxposed/LibXposedPreferenceStore.kt)、[`MeowDataStorePreferenceStore.android.kt`](../../meowui/src/androidMain/kotlin/io/github/lingqiqi5211/meowui/preference/MeowDataStorePreferenceStore.android.kt)、[`MeowDataStorePreferenceStore.desktop.kt`](../../meowui/src/desktopMain/kotlin/io/github/lingqiqi5211/meowui/preference/MeowDataStorePreferenceStore.desktop.kt)。手册：[Hook 进程](../xposed.md#hook-进程)、[手动管理设置进程存储](../xposed.md#手动管理设置进程存储)。

## 8. AI 实现检查

AI 生成调用侧代码时，交付前应按这个顺序自检：

1. 入口是否选对：普通应用、Desktop、libxposed 设置页和 Hook 进程没有混用 store 或生命周期。
2. 页面是否共享：Material 3 Expressive 与 Miuix 共用业务页面、key、状态和回调，没有 `if (style == …)` 两份页面。
3. 设置是否完整：每个持久化字段都有唯一 key、类型和安全默认值；设置页与运行时使用同一个 `preferenceName`。
4. 组件是否匹配：布尔值用 switch/checkbox，浮点范围用 slider，需要确认才用 dialog；每个可见行有稳定唯一 `id`。
5. 外观是否复用：优先使用 `MeowAppearancePage` / `MeowAppearanceContent`，主题与页面使用同一份 `MeowAppearance`。
6. 失败是否可见：写入失败、连接不可用和取消行为符合页面要求；没有把交互回调当成保存成功。
7. 范围是否受控：只实现需求中声明的页面、状态和入口，不顺手改性能、布局、动画、库内部实现或依赖版本。发现可复现的额外问题时单独报告，并说明复现证据。
8. 验证是否诚实：至少编译相关 source set；实际未运行的设备、平台、主题或 service 链路明确标为未验证。

## 9. 其他功能族

固定顶层导航可用 [`MeowNavigationScaffold`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/navigation/MeowNavigationScaffold.kt) 组合外壳、底栏（或 `navigationRail`）与分页。`items` 非空，页面标题由 `MeowNavigationItem.pageTitle` 覆盖 `label`；`subtitle` 与 `actionItems` 按当前 `page` 动态返回；状态按索引保存，不支持动态重排。`overlayContent` 在分页外只组合一次。页面内容使用外壳间距；`MeowPreferenceScreen` 自动读取，不能再重复添加。需要外部控制页码时继续使用底层 API。

| 功能族 | 源码 | 手册 |
| --- | --- | --- |
| Dialog（Alert / 单选 / 多选 / 文本 / Loading） | [`MeowDialogs.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/overlay/MeowDialogs.kt) | [Dialog](../components.md#dialog) |
| 顶栏与图标菜单 | [`MeowTopBar.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/layout/MeowTopBar.kt) | [顶栏图标与菜单 Popup](../components.md#顶栏图标与菜单-popup) |
| Tab / 底栏 / 导航分页 | [`MeowNavigation.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/navigation/MeowNavigation.kt)、[`MeowNavigationPager.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/navigation/MeowNavigationPager.kt)、[`MeowFloatingBarExtension.kt`](../../meowui-floating-bar/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/floatingbar/MeowFloatingBarExtension.kt) | [Tab](../components.md#tab)、[普通与悬浮底栏](../components.md#普通与悬浮底栏) |
| 页面栈 | [`MeowNavHost.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/navigation/MeowNavHost.kt) | [页面栈](../components.md#页面栈) |
| 搜索 | [`MeowSearchBar.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/overlay/MeowSearchBar.kt) | [搜索框](../components.md#搜索框) |
| Bottom Sheet / 卡片 / 自适应布局 | [`MeowBottomSheet.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/overlay/MeowBottomSheet.kt)、[`MeowCard.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/feedback/MeowCard.kt)、[`MeowAdaptiveLayout.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/layout/MeowAdaptiveLayout.kt) | [Bottom Sheet](../components.md#bottom-sheet)、[内容卡片](../components.md#内容卡片)、[自适应布局](../components.md#自适应布局) |
| Snackbar / 下拉刷新 / 空状态 | [`MeowSnackbar.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/feedback/MeowSnackbar.kt)、[`MeowPullToRefresh.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/layout/MeowPullToRefresh.kt)、[`MeowEmptyState.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/feedback/MeowEmptyState.kt) | [Snackbar](../components.md#snackbar)、[下拉刷新](../components.md#下拉刷新) |
| 取色器与调色盘（可选 `:meowui-color`） | [`MeowColorPicker.kt`](../../meowui-color/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/MeowColorPicker.kt)、[`MeowColorPalette.kt`](../../meowui-color/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/MeowColorPalette.kt) | [取色窗口](../components.md#取色窗口)、[调色盘](../components.md#调色盘) |

这一族同样受上面七节约束：稳定 key、单一点击语义、状态由调用侧持有、写入失败可见。
