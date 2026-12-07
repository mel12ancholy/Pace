---
name: marathon-pace
description: 维护 d:\A_apk 的离线安卓应用「马拉松配速助手」时使用。改动前必须先查 docs/INDEX.md 定位目标文件，禁止全项目遍历。
---

# 马拉松配速助手项目规范

## 强制定位流程

1. **先读 `docs/INDEX.md`**，按“我要改什么”找到 1–3 个目标文件。
2. 只读这些文件及其直接引用；需要背景时读 `docs/ARCHITECTURE.md` 或 `docs/UI.md` 的对应小节。
3. **禁止全项目遍历**：不要使用 `Glob **/*`、不要全仓库 `Grep`、不要逐目录 `ls`、不要为了“了解项目”批量读取 `app/src/main` 下所有文件。
4. 文档索引确实没有覆盖时，才对**单个关键词**做定向搜索，并把结果限制在 1–3 个文件。
5. 不要凭记忆改代码；以当前文件内容为准。

## 项目硬约束

- 包名 `com.marathon.pace`；原生 Java；**不使用 AndroidX**；无第三方运行时依赖。
- 完全离线：不新增权限、不引入网络/广告/统计 SDK。
- `core/` 是纯 Java，禁止 import `android.*`；UI 只通过 `RacePlan`、`PaceUtils` 等公开 API 读写。
- 所有距离内部统一用 **km**（`double`），所有时间内部统一用**秒**（`int`）。
- 工具链、Gradle 缓存、临时目录都在项目内 `.toolchain/`；不要写 C 盘用户缓存。
- `.codebuddy/` 是项目数据目录，**不要删除**。
- 改动 UI 文案必须走 `res/values/strings.xml`，不要硬编码中文。

## 输入与计算规则

- 完赛时间：`WheelTimeInput`，时 0–10、分/秒 0–59，总时长 ≥ 60 秒。
- 配速：`WheelPaceInput`，分 0–20、秒 0–59，总配速 ≥ 1:00。
- 计算器距离固定为 km 数字输入；比赛距离是“数字 + 单位”（km / m / 英里），生成前换算成 km 并校验 1–42.195 km（先四舍五入到 0.1 m，再夹紧边界）。预设只写数字，按当前单位解释。
- 子页面单位切换：距离为 km/英里时，“微调配速”和“添加补给点”标题行右侧显示单位按钮；默认跟随当前距离单位，切换时换算数值；有数据后禁用，清空数据后恢复。内部仍存秒/公里与 km。
- 配速弹窗的精确性：用户未转动滚轮时，确认必须回传原始 `double` 基准；转动后才用滚轮整数秒。详见 `docs/ARCHITECTURE.md`。
- 快捷 `-10s/-5s/-1s/+1s/+5s/+10s` 在最近一次精确值上加减，范围 60–1259 秒。
- 补给“消耗时间”保持数字秒输入，不改滚轮。

## 视觉约定

- 主/次/危险按钮使用 `PrimaryButton`/`SecondaryButton`/`DangerButton`，三者已设 `elevation=0dp` 与 `stateListAnimator=@null`；不要给按钮加回 elevation。
- 卡片使用 `Card`（1dp elevation、白底、14dp 圆角）。
- 新增输入框沿用 `@style/Input`、`@drawable/bg_input`；新增滚轮沿用 `WheelPickerTheme` 与 `WheelUnitLabel`。

## 验证与发版

1. 改核心逻辑：在 `app/src/test/java/com/marathon/pace/core/` 补/改 JUnit 用例。
2. 运行 `bash tools/test.sh`，必须 `BUILD SUCCESSFUL`。
3. 改 UI：`bash tools/build.sh`，在 MuMu 上验收。adb 端口 **16384**：
   ```bash
   adb connect 127.0.0.1:16384
   adb install -r dist/MarathonPace-v<version>.apk
   ```
4. 版本号在 `app/build.gradle`；同步 `README.md` 与 `CHANGELOG.md`；`versionCode` 必须递增。
5. 发版验收清单见 `docs/BUILD.md`；完成后提交并打 `v<version>` 标签。
