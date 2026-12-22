# my-health-mobile

安卓端个人健康应用：按个人体检结论定制提醒与记录。

- 喝水：默认目标 2000 ml、每杯 500 ml（均可在设置里改，默认 4 杯达标）；点"喝一杯"记录，可撤销，允许超额；最近 7 天 + 全部历史（只读）
- 微休息提醒：工作日 9:45–17:15 共 7 次本地通知（午休不提醒），可在设置里关闭或暂停当天
- 微休息动作指南：首页固定入口，点按微休息通知直接打开；收下巴、肩胛后缩有图文示范和步骤，远眺、起身有简短说明，只读不打卡
- 血压记录：收缩压 / 舒张压 / 可选心率，倒序列表，可删除
- 纯本地存储（DataStore + JSON），无网络权限

## 文档

- [GLOSSARY.md](GLOSSARY.md)：领域术语
- [docs/PRODUCT.md](docs/PRODUCT.md)：产品原则、使用情境与范围取舍
- [docs/adr/](docs/adr/)：关键决策记录
- [docs/ROADMAP.md](docs/ROADMAP.md)：路线图
- [docs/micro-break-guide-sources.md](docs/micro-break-guide-sources.md)：微休息动作指南的内容与图片来源

## 开发

需要 JDK 17、Android SDK（platform 35）。SDK 路径写在 `local.properties`。

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

## 微休息动作指南图片

指南的两张示范图是自制原创图，原图和随 APK 打包的压缩图都随仓库提供：

- `artwork-src/micro-break-guide/`：原图（2026-12-22 上传的 `snowcamo` 版本）。
- `app/src/main/assets/micro_break_guide/`：压缩后的 `chin_tuck.webp` 和 `scapular_retraction.webp`。

图片缺失或无法解码时，页面仍保留全部文字并提示「本机未安装示范图」。来源、压缩参数和使用边界见 [docs/micro-break-guide-sources.md](docs/micro-break-guide-sources.md)，取舍见 [ADR-0007](docs/adr/0007-guide-images-in-repo.md)。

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
