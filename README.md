# 马拉松配速助手

一个完全离线的 Android 配速规划工具。原生 Java 实现，不使用 AndroidX，无第三方运行时依赖，不申请任何权限，无广告与统计 SDK。

- 包名：`com.marathon.pace`
- 版本：1.2.0（versionCode 4）
- 支持：Android 7.0+（minSdk 24），targetSdk 34

## 功能

- **配速方案**：1 km 至全马 42.195 km，含 1/3/5/10/15/半马/30/全马预设；距离为“数字 + 单位”双框，支持 km / m / 英里，内部统一按公里计算。计划完赛时间用时/分/秒滚轮输入，生成线性基准配速图。
- **逐公里微调**：点击配速图柱子调整单段配速，配速用分/秒滚轮输入，支持 ±1/5/10 秒、统一设置、全部恢复线性；距离为 km/英里时可在列表标题行切换配速单位，有调整后锁定。
- **补给点**：记录位置、类型（水/饮料/能量胶/香蕉等）、消耗时间与备注；位置单位跟随距离，可在添加弹窗切换 km/英里，保存后锁定；超出距离的补给点会在重新生成时移除。
- **最终成绩**：微调后各段跑步用时之和 + 补给耗时；同时显示平均配速与较计划差值。
- **快速计算器**：配速 + 距离 → 完赛时间（按秒向上取整）；配速 + 时间 → 可跑距离。配速与时间均为滚轮输入，距离固定为公里。
- **历史记录**：方案与计算器结果自动保存，同类型同内容去重，最多保留 100 条；支持查看详情、单条删除、清空缓存恢复初始状态。

## 安装

直接安装 `dist/MarathonPace-v1.2.0.apk`。升级新版本时请覆盖安装，不要先卸载，否则历史与当前方案会被清除。

## 从源码构建

需要 bash、curl、unzip（Windows 下使用 Git Bash）。全部工具链安装在项目内的 `.toolchain/`，不写入系统目录，也不占用 C 盘用户缓存。

```bash
bash tools/setup-toolchain.sh   # 首次运行：下载 JDK 17、Gradle 8.7、Android SDK 34
bash tools/test.sh              # 运行单元测试
bash tools/build.sh             # 构建并输出 dist/MarathonPace-v<version>.apk
```

说明：

- `local.properties` 由 `setup-toolchain.sh` 生成，已被 `.gitignore` 忽略。
- Gradle 依赖优先走阿里云镜像，Android SDK 走腾讯镜像。
- 脚本会把 `GRADLE_USER_HOME`、`ANDROID_USER_HOME`、临时目录都指向 `.toolchain/`，避免污染用户目录。
- 构建使用项目内 JDK 17 与 Gradle 8.7，AGP 8.5.2。

## 签名与覆盖升级

`signing/marathon-release.jks` 和 `signing/keystore.properties` 随仓库一起提交，保证在任何机器上构建出的 APK 使用同一证书，可以直接覆盖升级。

- 证书 SHA-256：`1C:3B:B5:79:1C:FE:23:72:9B:F2:51:E7:97:AE:04:3C:ED:33:CB:E6:64:DF:E4:57:3B:3A:59:74:42:C5:D8:25`
- 升级时 `versionCode` 必须递增，`applicationId` 与签名证书必须保持不变。
- 警告：keystore 与密码公开仅适用于个人侧载使用。若计划上架应用商店，请改用私有 keystore 并妥善保管密码。

## 项目结构

```
app/src/main/java/com/marathon/pace/
  MainActivity.java     三个标签页的宿主
  core/                 纯 Java 计算模型（配速解析、距离单位、分段、补给、方案、历史）
  data/AppStore.java    SharedPreferences 持久化
  ui/                   方案 / 计算 / 历史页面、滚轮组件与自定义配速图
app/src/test/java/      JUnit 单元测试
app/src/main/res/       布局、drawable、字符串、图标
docs/                   快速定位索引、架构、UI、构建与验收文档
.codebuddy/skills/      项目技能（要求先查 docs，禁止全项目遍历）
tools/                  工具链安装、构建、测试、图标生成脚本
signing/                release keystore 与密码配置
```

开发前请先读 [docs/INDEX.md](docs/INDEX.md)。

## 数据与隐私

- 不声明 `INTERNET` 权限，代码中没有任何网络访问。
- `allowBackup=false`，不参与系统云备份。
- 所有数据仅保存在本机 SharedPreferences，卸载即删除。
- 清空缓存会删除全部历史记录与当前方案，应用回到刚安装状态。

## 版本记录

见 [CHANGELOG.md](CHANGELOG.md)。
