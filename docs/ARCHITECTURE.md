# 架构与计算规则

## 分层

```
MainActivity（三标签宿主，持有 AppStore）
  ui/PlanSection      方案页
  ui/CalcSection      计算器页
  ui/HistorySection   历史页
  ui/Dialogs          所有弹窗
  ui/PaceChartView    自绘配速柱状图
core/                 纯 Java，无 Android 依赖，可 JVM 单测
data/AppStore         SharedPreferences 持久化
```

`core/` 不允许 import `android.*`；UI 只通过 `RacePlan`、`PaceUtils` 等公开方法读写数据。

## 核心类型

- `PaceUtils`：解析/格式化、边界常量、滚轮取值组合。
  - `MIN_PACE_SEC=60`、`MAX_PACE_SEC=3600`、`MAX_TIME_SEC=86400`、`MIN_TIME_SEC=60`。
  - 滚轮常量：`WHEEL_MAX_HOURS=10`、`WHEEL_MAX_PACE_MINUTES=20`、`WHEEL_MAX_MINUTES=59`、`WHEEL_MAX_SECONDS=59`。
  - `WHEEL_MAX_TIME_SEC=10:59:59`、`WHEEL_MAX_PACE_SEC=20:59`。
  - `combineTimeSeconds(h,m,s)`：范围校验后要求总秒数 ≥ 60。
  - `combinePaceSeconds(m,s)`：范围校验后要求总秒数 ≥ 60。
  - `formatTime` 固定 `H:MM:SS`；`formatPace` 四舍五入到整秒后 `M:SS`；`formatKm` 最多 4 位小数并去尾零。
- `DistanceUnit`：`KM(1.0)`、`METER(0.001)`、`MILE(1.609344)`；`toKm/fromKm/minValue/maxValue`。
  - 合法物理距离始终是 `MIN_KM=1.0` 到 `MAX_KM=42.195` km。
  - UI 单位顺序必须与 `values()` 一致：km、m、英里（`R.array.distance_units`）。
- `RacePlan`：`distanceKm`、`targetSec`、`baselinePaceSec = targetSec / distanceKm`、`segments`、`supplies`。
  - `generate` 按整公里切段，最后一段为余数。
  - `runSeconds = Σ(segment.lengthKm × segment.paceSec)`。
  - `finalSeconds = ceilEps(runSeconds + supplySeconds)`。
  - `averagePaceSec = finalSeconds / distanceKm`。
  - `modifiedCount` 与 `Segment.isModified` 用基准配速判断，未改动时不得误报。
- `PaceCalculator`：配速 + 距离 → 完赛秒数（向上取整）；配速 + 时间 → 距离 km。

## 时间与配速输入规则（1.1.0 起）

- 所有完赛时间输入使用 `WheelTimeInput`：时 0–10、分 0–59、秒 0–59；总时长至少 60 秒。
- 所有配速输入使用 `WheelPaceInput`：分 0–20、秒 0–59；总配速至少 1:00。
- 滚轮显示统一两位补零；不支持直接键盘输入。
- 计算器的距离仍为公里数字输入，没有单位选择。
- 自定义比赛距离 = 数字输入 + 独立单位选择；切换单位只改变数值的解释方式，不自动换算；生成方案时按所选单位换算为 km。
- 生成方案时先把输入值换算为 km，再做 1–42.195 km 校验；单位显示保留 4 位小数，边界允许 0.1 m 的显示舍入容差并夹紧到 1 / 42.195。

## 精确配速约定（重要）

基准配速可能是小数秒（如 3:30:00 / 42.195）。配速弹窗显示的是四舍五入后的整秒，但：

- 用户**没有转动滚轮**时，确认必须回传原始 `double` 基准，避免“打开弹窗点确定”就把所有分段标记为已修改。
- 用户转动滚轮后，以滚轮组合出的整数秒为准。
- 快捷 `-10s/-5s/-1s/+1s/+5s/+10s` 在最近一次精确值上加减，结果限制在 60–1259 秒，并同步滚轮显示。
- 该逻辑集中在 `Dialogs.showPaceEditor`，修改时不要退回 `formatPace` 再解析。

## 存储

- `AppStore` 使用 SharedPreferences 文件 `app_state`。
  - `current_plan`：`RacePlan.toJson()` 字符串。
  - `history`：`HistoryList.toJson()` 数组字符串，最多 100 条，同类型同内容去重。
- `MainActivity.onPause()` 会调用 `PlanSection.saveNow()`。
- 清空缓存：`AppStore.clearAll()` 清空 prefs、内存历史、cache/files 子项；随后 `PlanSection.resetAll()` 与 `CalcSection.resetAll()` 恢复默认界面。

## 修改后的最低验证

1. `bash tools/test.sh` 必须通过。
2. 涉及计算/边界：补 `app/src/test/java/com/marathon/pace/core/` 下的 JUnit 用例。
3. 涉及 UI：`bash tools/build.sh` 后在 MuMu 上按 `docs/BUILD.md` 的验收清单逐项检查。
