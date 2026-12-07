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
versionCode 3
versionName '1.1.0'
```

发版同步更新：`README.md` 的版本行、`CHANGELOG.md` 顶部条目。`versionCode` 必须递增；`applicationId` 与签名证书不可变，否则无法覆盖升级。

## 安装到 MuMu

MuMu Player 12（Android 15，1080×1920）adb 端口是 **16384**：

```bash
adb connect 127.0.0.1:16384
adb install -r dist/MarathonPace-v1.1.0.apk
adb shell am start -n com.marathon.pace/.MainActivity
```

若模拟器未启动：

```bash
"D:/MuMu/MuMuPlayer-12.0/nx_main/MuMuManager.exe" control -v 0 launch
```

截图与日志放在 `.toolchain/` 下（例如 `.toolchain/shots/`），不要写 C 盘。

## 1.1.0 验收清单

1. **自定义距离单位**：选“自定义”，输入 `42195` + m，生成后距离为 42.195 km；输入 `26.2188` + 英里，生成后约 42.195 km；切换单位时输入数字保持不变，按新单位解释。
2. **时间滚轮**：方案页目标时间可分别滚动时/分/秒；设为 0:00:30 时提示至少 1 分钟；0–10 时、0–59 分/秒边界不可越界。
3. **配速滚轮**：计算器两个配速输入、微调弹窗均为分/秒滚轮；0:30 提示 1:00–20:59；20:59 为上限。
4. **精确性**：打开“微调配速”或“统一设置”后不转动滚轮直接确定，成绩与“已调整段数”不变。
5. **快捷按钮**：`+5s` / `-5s` 等对最终成绩的影响与按钮秒数一致。
6. **补给**：“消耗时间”仍是数字秒输入，保存/编辑/删除正常。
7. **按钮阴影**：方案页“生成线性配速图”、计算器“计算”按钮下方无灰色直角；卡片背景纯白。
8. **滚动**：在滚轮上拖动只滚数字，不带动页面；在滚轮外可正常滚动页面。
9. **升级**：覆盖安装 1.0.1 后历史与当前方案保留。
10. **无权限**：`aapt dump permissions` 为空。

## 发版步骤

1. 更新版本号与文档。
2. `bash tools/test.sh`。
3. `bash tools/build.sh`。
4. MuMu 覆盖安装并按上面的清单验收。
5. 记录 APK 大小、SHA-256、签名指纹。
6. `git add` / `git commit` / `git tag v1.1.0`。
