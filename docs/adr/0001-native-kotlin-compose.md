---
status: accepted
---

# 原生 Kotlin 与 Jetpack Compose，而非跨平台框架

一期只面向安卓、自用、无 iOS 计划，跨平台框架的主要收益为零；参考 Web 实现只用于确认效果，即将废弃，没有代码复用价值。决定使用 Kotlin + Jetpack Compose 原生实现，换取更少的工具链层级与后续本地通知的可控性。

**Considered Options**：React Native + Expo（作者熟悉 TS/RN，但多一层构建链路与包体积）；Flutter（本机未安装，且此应用逻辑很薄）；Capacitor 包 Web（启动与后台通知能力最弱）。

**Consequences**：只覆盖安卓；若将来出现 iOS 需求，需要重写客户端，而不是新增一个平台目录。
