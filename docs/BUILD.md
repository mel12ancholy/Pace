# 构建、验收与发版

## 工具链

全部位于项目内，首次运行 `bash tools/setup-toolchain.sh`：

- JDK 17：`.toolchain/jdk`
- Gradle 8.7：`.toolchain/gradle-8.7`
- Android SDK 34：`.toolchain/android-sdk`
- Gradle/Android 用户缓存与临时目录：`.toolchain/gradle-home`、`.toolchain/android-home`、`.toolchain/tmp`

不要改用系统 JDK/SDK，也不要把缓存写到 C 盘用户目录。

## 常用命令

```bash
bash tools/test.sh     # 编译 + 单元测试
bash tools/build.sh    # assembleRelease，输出 dist/MarathonPace-v<version>.apk
```

`tools/build.sh` 会从 `app/build.gradle` 读取 `versionName` 生成文件名，并打印 SHA-256。

## 版本号

`app/build.gradle`：

```groovy
versionCode 4
versionName '1.2.0'
```

发版同步更新：`README.md` 的版本行、`CHANGELOG.md` 顶部条目。`versionCode` 必须递增；`applicationId` 与签名证书不可变，否则无法覆盖升级。

## 安装到 MuMu

MuMu Player 12（Android 15，1080×1920）adb 端口是 **16384**：

```bash
adb connect 127.0.0.1:16384
adb install -r dist/MarathonPace-v1.2.0.apk
adb shell am start -n com.marathon.pace/.MainActivity
```

若模拟器未启动：

```bash
"D:/MuMu/MuMuPlayer-12.0/nx_main/MuMuManager.exe" control -v 0 launch
```

截图与日志放在 `.toolchain/` 下（例如 `.toolchain/shots/`），不要写 C 盘。

## 1.2.0 验收清单

1. **距离双框**：默认显示 `42.195` + km；右侧 ▾ 只列出 1/3/5/10/15/21.0975/30/42.195 纯数字；选择后只替换数字。
2. **单位不换算**：距离卡片从 km 切到英里，数字保持 `42.195` 不变；生成 `5` + 英里，配速图横轴为 `8.0467`；`26.2188` + 英里生成约 42.195 km。
3. **越界提示**：`42.195` + 英里生成时提示范围错误；`42195` + m 生成 42.195 km。
4. **配速默认单位**：公里方案打开“微调配速”默认 `km ⇄`；英里方案默认 `英里 ⇄`；副标题、列表配速与单位一致。
5. **配速切换**：未调整时点击按钮可在 km/英里间切换，基准 4:59/km ↔ 8:01/英里；单段弹窗沿用当前单位且没有额外切换按钮。
6. **配速锁定**：任一段调整后按钮变灰；`全部恢复线性` 后恢复可用并回到默认单位；重启应用后单位与调整保留。
7. **补给单位**：公里方案添加补给默认 `位置（km）`；英里方案默认 `位置（英里）`；输入 5 切到 km 显示 8.0467，切回英里显示 5。
8. **补给锁定**：保存 `5 英里 · 水` 后列表、图例、历史详情均带正确单位；再次添加/编辑时单位按钮变灰；删除全部补给后恢复可用。
9. **旧数据**：1.1.0 的方案与历史记录正常打开，距离/配速按 km 显示，补给位置带 km。
10. **精确性回归**：打开配速弹窗不转动直接确定，成绩与“已调整段数”不变；`+5s` 在公里模式使最终成绩增加约 5 秒，英里模式按换算后的秒/公里计入。
11. **主页面不变**：成绩汇总、配速图、结果弹窗、历史详情的配速仍以 `/km` 展示。
12. **视觉与离线回归**：按钮下方无灰色直角；滚轮拖动不带动页面；覆盖安装保留数据；`aapt dump permissions` 为空。

## 发版步骤

1. 更新版本号与文档。
2. `bash tools/test.sh`。
3. `bash tools/build.sh`。
4. MuMu 覆盖安装并按上面的清单验收。
5. 记录 APK 大小、SHA-256、签名指纹。
6. `git add` / `git commit` / `git tag v1.2.0`。
