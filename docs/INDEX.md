# 文档索引（先读这里）

本目录用于**快速定位**代码，避免全项目遍历。任何改动先在本页按关键词找到目标文件，只读目标文件及其直接引用。

## 按任务定位

| 我要改什么 | 先读 | 主要文件 |
| --- | --- | --- |
| 配速/时间/距离的解析、格式化、边界 | `docs/ARCHITECTURE.md` | `app/src/main/java/com/marathon/pace/core/PaceUtils.java` |
| 距离单位（km / m / 英里）换算、子页面单位切换 | `docs/ARCHITECTURE.md` | `core/DistanceUnit.java`、`ui/UnitText.java`、`ui/PlanSection.java` |
| 方案生成、分段、补给、最终成绩 | `docs/ARCHITECTURE.md` | `core/RacePlan.java`、`core/Segment.java`、`core/SupplyPoint.java` |
| 时/分/秒、分/秒滚轮组件 | `docs/UI.md` | `ui/WheelTimeInput.java`、`ui/WheelPaceInput.java`、`ui/WheelPickers.java`、`res/layout/view_wheel_*.xml` |
| 方案页布局与交互 | `docs/UI.md` | `ui/PlanSection.java`、`res/layout/view_plan.xml` |
| 计算器页 | `docs/UI.md` | `ui/CalcSection.java`、`res/layout/view_calc.xml` |
| 配速微调弹窗、快捷 ± 秒 | `docs/UI.md` | `ui/Dialogs.java`、`res/layout/dialog_pace.xml` |
| 补给点弹窗、历史详情、结果弹窗 | `docs/UI.md` | `ui/Dialogs.java`、`res/layout/dialog_*.xml` |
| 配速图绘制与点击 | `docs/UI.md` | `ui/PaceChartView.java` |
| 历史记录列表 | `docs/UI.md` | `ui/HistorySection.java`、`ui/HistoryAdapter.java`、`ui/HistoryList.java` |
| 本地存储 / 清空缓存 | `docs/ARCHITECTURE.md` | `data/AppStore.java` |
| 颜色、字号、按钮、输入框样式 | `docs/UI.md` | `res/values/styles.xml`、`res/values/colors.xml`、`res/values/dimens.xml` |
| 文案 | `docs/UI.md` | `res/values/strings.xml` |
| 构建、测试、安装到 MuMu、发版 | `docs/BUILD.md` | `tools/test.sh`、`tools/build.sh`、`app/build.gradle` |

## 常用命令

```bash
bash tools/test.sh    # 编译 + JUnit 单元测试
bash tools/build.sh   # 构建签名 APK -> dist/MarathonPace-v<version>.apk
```

## 硬约束（改代码前确认）

- 原生 Java，**不使用 AndroidX**，无第三方运行时依赖；单元测试依赖仅 JUnit 与 org.json。
- 完全离线：不新增权限、不引入网络/广告/统计 SDK。
- 所有距离内部统一用 **km** 存储；显示单位只影响输入层。
- 所有时间内部统一用**秒**（int）存储。
- 工具链、Gradle 缓存、临时目录都在项目内 `.toolchain/`，不要写 C 盘用户缓存。
- `.codebuddy/` 是项目数据目录，不要删除。
- 版本号在 `app/build.gradle`；升级必须递增 `versionCode`，签名与 `applicationId` 不变。

## 深入阅读

- 计算模型与数据流：`docs/ARCHITECTURE.md`
- 页面、布局、组件与样式：`docs/UI.md`
- 构建、验收、发版：`docs/BUILD.md`
- 版本记录：`CHANGELOG.md`（仓库根目录）
