# my-health-mobile

安卓端个人健康应用：按个人体检结论定制提醒与记录（一期：每日喝水打卡）。

- 默认目标 2000 ml、每杯 500 ml（均可在设置里改，默认 4 杯达标）
- 点"喝一杯"记录一杯，可撤销今天最近一杯；允许超额
- 最近 7 天 + 全部历史（只读）
- 纯本地存储（DataStore + JSON），无网络权限

## 文档

- [GLOSSARY.md](GLOSSARY.md)：领域术语
- [docs/adr/](docs/adr/)：关键决策记录
- [docs/ROADMAP.md](docs/ROADMAP.md)：二期计划

## 开发

需要 JDK 17、Android SDK（platform 35）。SDK 路径写在 `local.properties`。

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

## 发布 APK

release 签名从本地 `keystore.properties` 读取（模板见 `keystore.properties.example`，该文件与 `keystore/` 均不入库）。

```powershell
.\gradlew.bat :app:assembleRelease
```

本机全局 `~/.gradle/init.gradle` 会把 `buildDir` 重定向到 `C:\tmp\<项目名>\<模块名>`，所以产物在
`C:\tmp\my-health-mobile\app\outputs\apk\release\app-release.apk`；没有该重定向的机器上是
`app\build\outputs\apk\release\app-release.apk`。

## 安装

```powershell
adb install -r C:\tmp\my-health-mobile\app\outputs\apk\release\app-release.apk
```

**注意**：签名 keystore 只在本机 `keystore/` 下，丢失后无法覆盖升级，只能卸载重装（会清掉本地记录）。
