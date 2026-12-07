# 页面、布局与组件

## 页面入口

`MainActivity` 加载 `res/layout/activity_main.xml`，三个页面布局通过 include 合入：

| 标签 | 布局 | 控制器 |
| --- | --- | --- |
| 配速方案 | `res/layout/view_plan.xml` | `ui/PlanSection.java` |
| 计算 | `res/layout/view_calc.xml` | `ui/CalcSection.java` |
| 历史 | `res/layout/view_history.xml` | `ui/HistorySection.java` |

页面切换只改可见性，不重建 View；`CalcSection` 的默认值只在构造时设置一次。

## 方案页（view_plan.xml / PlanSection.java）

卡片顺序：

1. 比赛距离卡片
   - `distance_input`：数字输入，`numberDecimal`，最多 10 字符；默认 `42.195`。
   - `distance_preset_button`：输入框右侧 ▾，弹出 `R.array.distance_presets`（纯数字 1/3/5/10/15/21.0975/30/42.195），只写入数字。
   - `distance_unit`：单位 Spinner，`R.array.distance_units` = km / m / 英里，默认 km。
   - `target_time_wheel`：`WheelTimeInput`，默认 3:30:00。
   - `generate_button`：`PrimaryButton`。
2. 配速图卡片：`pace_chart`（`PaceChartView`）、`supply_legend`。
3. 成绩汇总卡片：`summary_*`、`adjust_button`。
4. 补给点卡片：`add_supply_button`、`supply_empty`、`supply_container`（动态行 `row_supply.xml`）。
5. 底部栏：`plan_bottom_bar`、`bottom_time`、`calculate_button`。

单位行为：

- 单位选择器只决定数字的解释方式，切换时数字保持不变；生成方案时按当前单位换算为 km。
- 预设只写数字，不改变当前单位。
- 校验错误文案由 `distanceRangeError()` 生成，范围随单位变化（m 为 1000–42195，英里约 0.6214–26.2188）。
- 从当前方案恢复时按 `plan.distanceUnit` 回填数字与单位；旧方案缺省为 km。

## 计算器页（view_calc.xml / CalcSection.java）

- 卡片 A：`calc_a_pace_wheel`（分/秒）→ `calc_a_distance`（km，数字）→ `calc_a_button` → `calc_a_result_box`。
- 卡片 B：`calc_b_pace_wheel`（分/秒）→ `calc_b_time_wheel`（时/分/秒）→ `calc_b_button` → `calc_b_result_box`。
- 默认值：配速 4:00，时间 3:30:00；距离为空。
- 结果与历史写入逻辑不变；结果按秒向上取整。

## 滚轮组件

文件：

- `ui/WheelTimeInput.java` + `res/layout/view_wheel_time.xml`：时/分/秒，0–10 / 0–59 / 0–59。
- `ui/WheelPaceInput.java` + `res/layout/view_wheel_pace.xml`：分/秒，0–20 / 0–59。
- `ui/WheelPickers.java`：统一配置。

`WheelPickers.configure` 做四件事：

1. `setMinValue/setMaxValue`，关闭循环滚动。
2. `setFormatter` 两位补零（`00`–`59`）。
3. `FOCUS_BLOCK_DESCENDANTS`，避免点滚轮弹出软键盘。
4. 触摸时对父容器 `requestDisallowInterceptTouchEvent(true)`，防止外层 `ScrollView` 抢走拖动；抬起/取消时恢复。

组件 API：

- `WheelTimeInput.setSeconds(int)` / `getSeconds()`（小于 60 秒抛 `IllegalArgumentException`）。
- `WheelPaceInput.setPaceSeconds(int)` / `getPaceSeconds()`（小于 60 秒抛 `IllegalArgumentException`）。
- `setError(CharSequence)` / `clearError()`：错误文案显示在滚轮下方，颜色 `@color/danger`。
- `WheelPaceInput.setOnChangedListener(Runnable)`：只在用户转动时回调，`setPaceSeconds` 不触发。

样式：

- `@style/WheelPickerTheme`：覆盖 `textColorPrimary`、`colorControlNormal`（分隔线）、`textAppearanceMedium`。
- `@style/WheelPickerText`：20sp、`@color/text`。
- `@style/WheelUnitLabel`：13sp、`@color/text_secondary`。
- 滚轮行背景为 `@drawable/bg_input`；数字滚轮高 120dp，单位标签居中在每列下方。

## 弹窗（Dialogs.java）

| 方法 | 布局 | 说明 |
| --- | --- | --- |
| `showPaceDialog` | `dialog_pace.xml` | 单段配速；`pace_wheel` + 6 个快捷 chip |
| `showUniformPaceDialog` | `dialog_pace.xml` | 统一配速，复用同一编辑器 |
| `showSegmentList` | `dialog_segment_list.xml` | 每公里列表，`SegmentAdapter`；标题行 `segment_unit_toggle` 切换 km/英里 |
| `showSupplyDialog` | `dialog_supply.xml` | 补给位置/类型/秒数/备注；标题行 `supply_unit_toggle`，位置标签随单位变化；秒数保持数字输入 |
| `showResult` | `dialog_result.xml` | 最终成绩 |
| `showHistoryDetail` | `dialog_history_detail.xml` | 内容自适应，内部 `MaxHeightScrollView` |
| `showAbout` | `dialog_about.xml` | 版本信息 |

`showPaceEditor` 的关键点见 `docs/ARCHITECTURE.md` 的“精确配速约定”：未转动滚轮时回传原始 `double`，转动后才用整数秒。

子页面单位切换的默认值、换算与锁定规则见 `docs/ARCHITECTURE.md` 的“子页面单位切换”。单位文案、数值格式化与锁定判断集中在 `ui/UnitText.java`，不要在弹窗里重复实现。

## 样式与视觉

- 颜色：`res/values/colors.xml`；圆角/间距：`res/values/dimens.xml`；文字与按钮：`res/values/styles.xml`。
- 主按钮背景 `drawable/bg_primary_button.xml` 是 12dp 圆角 selector。
- **按钮直角阴影修复**：`PrimaryButton`/`SecondaryButton`/`DangerButton` 均设置
  `android:elevation=0dp` 与 `android:stateListAnimator=@null`，避免 Material 按钮默认抬升阴影在圆角外露出灰色直角。
- 卡片 `Card` 保留 `1dp` elevation；主按钮不要再加 elevation。

## 文案

所有用户可见文字在 `res/values/strings.xml`。新增输入组件时同步补：

- 单位标签：`unit_hour/unit_minute/unit_second`。
- 无障碍描述：`cd_wheel_hours/cd_wheel_minutes/cd_wheel_seconds`。
- 范围错误：`plan_invalid_time`、`plan_invalid_pace`、`calc_invalid_time`、`plan_invalid_distance_range`。
