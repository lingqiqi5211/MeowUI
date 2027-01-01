# MeowUI 文档

MeowUI 是双风格 Compose UI 库，支持 MD3E + Miuix、MD3E + Glass、MD3E + Miuix + Glass 三种主题组合，提供一份统一的业务 API 与各自原生的视觉实现；对 libxposed 模块提供独立可选集成，普通 Android 与 Desktop Compose 应用同样可用。

## 阅读顺序

| 文档 | 内容 |
| --- | --- |
| [开始使用](getting-started.md) | 按需模块选择、`MeowConfig` 组装、共享 key、设置页入口与主题切换 |
| [组件手册](components.md) | 设置项、Dialog、Popup、页面、自适应外观设置页、导航、Bottom Sheet、Tip、下拉刷新、调色盘与 Blur |
| [libxposed 接入](xposed.md) | libxposed API 的设置进程、Hook 进程、连接状态与错误处理 |
| [双 UI 设计规范](design-guidelines.md) | Material 3 Expressive 与 Miuix 的视觉边界、列表圆角、动效和模糊规则 |
| [0.1.5 → 0.2.0 迁移](migration-0.1-to-0.2.md) | 0.1.5 升级到 0.2.0 的必改项与改法 |
| [接入参考（给 AI）](ai/README.md) | 模块选型、两个宿主入口、单份业务两种风格、禁止杜撰 API；索引到 [组件契约](ai/component-contracts.md) 与 [可编译配方](ai/recipes.md) |

## 快速选型

- **核心必选**：`meowui` + `meowui-material` + `meowui-miuix`；需要 Glass 时把 `meowui-miuix` 换成 `meowui-miuix-glass`。三种组合见[开始使用](getting-started.md#按需选择模块与设置页依赖)。
- **按需扩展**：HCT 色彩引擎与调色盘选 `meowui-color`；不用 Glass 但需要顶栏磨砂选 `meowui-blur`；滑动胶囊悬浮底栏选 `meowui-floating-bar`。
- **libxposed 模块**：额外加上 `meowui-xposed`（承载设置页连接与 Hook 侧只读 `PreferenceReader`）。

写代码（或让 AI 写代码）前先看 [接入参考](ai/README.md)：它列出真实存在的模块、入口与 key 契约，并链到 `sample` 与 `meowui-xposed` 里能编译的配方。
