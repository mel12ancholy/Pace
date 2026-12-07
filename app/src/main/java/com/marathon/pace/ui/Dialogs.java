package com.marathon.pace.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import com.marathon.pace.R;
import com.marathon.pace.core.DistanceUnit;
import com.marathon.pace.core.HistoryEntry;
import com.marathon.pace.core.PaceUtils;
import com.marathon.pace.core.RacePlan;
import com.marathon.pace.core.Segment;
import com.marathon.pace.core.SupplyPoint;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** All custom dialogs in one place to keep the sections readable. */
public final class Dialogs {

    private Dialogs() {
    }

    private interface PaceCallback {
        void onPace(double paceSec);
    }

    // ---------------------------------------------------------------- pace

    public static void showPaceDialog(final Activity activity, final RacePlan plan, int index,
                                      final Runnable onChanged) {
        showPaceDialog(activity, plan, index, UnitText.effectivePaceUnit(plan), onChanged);
    }

    public static void showPaceDialog(final Activity activity, final RacePlan plan, int index,
                                      DistanceUnit paceUnit, final Runnable onChanged) {
        if (plan == null || index < 0 || index >= plan.segments.size()) {
            return;
        }
        final Segment segment = plan.segments.get(index);
        final DistanceUnit unit = normalizePaceUnit(paceUnit);
        String subtitle = activity.getString(R.string.plan_pace_subtitle,
                index + 1,
                PaceUtils.formatKm(segment.lengthKm),
                UnitText.paceValue(plan.baselinePaceSec, unit),
                UnitText.label(activity, unit));
        showPaceEditor(activity, activity.getString(R.string.plan_pace_title), subtitle,
                segment.paceSec, plan.baselinePaceSec, unit, new PaceCallback() {
                    @Override
                    public void onPace(double paceSec) {
                        plan.paceUnit = unit;
                        segment.paceSec = paceSec;
                        onChanged.run();
                    }
                });
    }

    public static void showUniformPaceDialog(final Activity activity, final RacePlan plan,
                                             final Runnable onChanged) {
        showUniformPaceDialog(activity, plan, UnitText.effectivePaceUnit(plan), onChanged);
    }

    public static void showUniformPaceDialog(final Activity activity, final RacePlan plan,
                                             DistanceUnit paceUnit, final Runnable onChanged) {
        if (plan == null) {
            return;
        }
        final DistanceUnit unit = normalizePaceUnit(paceUnit);
        showPaceEditor(activity,
                activity.getString(R.string.plan_uniform_title),
                activity.getString(R.string.plan_uniform_subtitle,
                        UnitText.paceValue(plan.baselinePaceSec, unit),
                        UnitText.label(activity, unit)),
                plan.baselinePaceSec,
                plan.baselinePaceSec,
                unit,
                new PaceCallback() {
                    @Override
                    public void onPace(double paceSec) {
                        plan.paceUnit = unit;
                        plan.applyUniformPace(paceSec);
                        onChanged.run();
                    }
                });
    }

    private static void showPaceEditor(final Activity activity, String title, String subtitle,
                                       final double initialPaceSec, final double baselinePaceSec,
                                       DistanceUnit paceUnit, final PaceCallback callback) {
        final DistanceUnit unit = normalizePaceUnit(paceUnit);
        final Dialog dialog = baseDialog(activity, R.layout.dialog_pace);
        TextView titleView = dialog.findViewById(R.id.pace_title);
        TextView subtitleView = dialog.findViewById(R.id.pace_subtitle);
        final WheelPaceInput wheel = dialog.findViewById(R.id.pace_wheel);
        titleView.setText(title);
        subtitleView.setText(subtitle);

        final double initialDisplay = unit.paceToUnit(initialPaceSec);
        final double baselineDisplay = unit.paceToUnit(baselinePaceSec);
        final double[] exactPace = {initialDisplay};
        final boolean[] userEdited = {false};
        final boolean[] exactChanged = {false};

        wheel.setPaceSeconds((int) Math.round(initialDisplay));
        wheel.setOnChangedListener(new Runnable() {
            @Override
            public void run() {
                userEdited[0] = true;
            }
        });

        int[] ids = {R.id.pace_minus_10, R.id.pace_minus_5, R.id.pace_minus_1,
                R.id.pace_plus_1, R.id.pace_plus_5, R.id.pace_plus_10};
        int[] deltas = {-10, -5, -1, 1, 5, 10};
        for (int i = 0; i < ids.length; i++) {
            final int delta = deltas[i];
            dialog.findViewById(ids[i]).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    double current = exactPace[0];
                    if (userEdited[0]) {
                        try {
                            current = wheel.getPaceSeconds();
                        } catch (IllegalArgumentException ignored) {
                            current = exactPace[0];
                        }
                    }
                    double next = Math.max(PaceUtils.MIN_PACE_SEC,
                            Math.min(PaceUtils.WHEEL_MAX_PACE_SEC, current + delta));
                    exactPace[0] = next;
                    exactChanged[0] = true;
                    wheel.setPaceSeconds((int) Math.round(next));
                    userEdited[0] = false;
                }
            });
        }

        dialog.findViewById(R.id.pace_restore).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                exactPace[0] = baselineDisplay;
                exactChanged[0] = true;
                wheel.setPaceSeconds((int) Math.round(baselineDisplay));
                userEdited[0] = false;
            }
        });
        dialog.findViewById(R.id.pace_cancel).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        dialog.findViewById(R.id.pace_ok).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                double pace;
                if (userEdited[0]) {
                    try {
                        pace = unit.paceFromUnit(wheel.getPaceSeconds());
                    } catch (IllegalArgumentException e) {
                        wheel.setError(activity.getString(R.string.plan_invalid_pace));
                        return;
                    }
                } else if (exactChanged[0]) {
                    pace = unit.paceFromUnit(exactPace[0]);
                } else {
                    pace = initialPaceSec;
                }
                callback.onPace(pace);
                dialog.dismiss();
            }
        });

        showSized(dialog, 0.92f, 0f);
    }

    private static DistanceUnit normalizePaceUnit(DistanceUnit unit) {
        return unit == DistanceUnit.MILE ? DistanceUnit.MILE : DistanceUnit.KM;
    }

    // ------------------------------------------------------- segment list

    public static void showSegmentList(final Activity activity, final RacePlan plan,
                                       final Runnable onChanged) {
        if (plan == null) {
            return;
        }
        final Dialog dialog = baseDialog(activity, R.layout.dialog_segment_list);
        final TextView subtitle = dialog.findViewById(R.id.segment_list_subtitle);
        final ListView listView = dialog.findViewById(R.id.segment_list);
        final TextView unitToggle = dialog.findViewById(R.id.segment_unit_toggle);
        final DistanceUnit[] paceUnit = {UnitText.effectivePaceUnit(plan)};
        final SegmentAdapter adapter = new SegmentAdapter(activity, plan, paceUnit[0]);
        listView.setAdapter(adapter);

        final Runnable updateUnitUi = new Runnable() {
            @Override
            public void run() {
                unitToggle.setVisibility(UnitText.supportsPaceToggle(plan) ? View.VISIBLE : View.GONE);
                boolean enabled = plan.modifiedCount() == 0;
                unitToggle.setText(activity.getString(R.string.plan_unit_toggle_fmt,
                        UnitText.label(activity, paceUnit[0])));
                unitToggle.setEnabled(enabled);
                unitToggle.setTextColor(activity.getResources().getColor(
                        enabled ? R.color.primary : R.color.text_tertiary, activity.getTheme()));
                adapter.setPaceUnit(paceUnit[0]);
                adapter.notifyDataSetChanged();
                updateSegmentSubtitle(activity, plan, subtitle, paceUnit[0]);
            }
        };
        updateUnitUi.run();

        unitToggle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (plan.modifiedCount() > 0) {
                    return;
                }
                paceUnit[0] = paceUnit[0] == DistanceUnit.MILE ? DistanceUnit.KM : DistanceUnit.MILE;
                updateUnitUi.run();
            }
        });

        listView.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(android.widget.AdapterView<?> parent, View view, int position, long id) {
                showPaceDialog(activity, plan, position, paceUnit[0], new Runnable() {
                    @Override
                    public void run() {
                        updateUnitUi.run();
                        onChanged.run();
                    }
                });
            }
        });

        dialog.findViewById(R.id.segment_uniform).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showUniformPaceDialog(activity, plan, paceUnit[0], new Runnable() {
                    @Override
                    public void run() {
                        updateUnitUi.run();
                        onChanged.run();
                    }
                });
            }
        });

        dialog.findViewById(R.id.segment_reset).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirm(activity, R.string.plan_reset_linear, R.string.plan_reset_confirm,
                        R.string.plan_confirm, new Runnable() {
                            @Override
                            public void run() {
                                plan.resetToLinear();
                                plan.paceUnit = UnitText.defaultPaceUnit(plan);
                                paceUnit[0] = plan.paceUnit;
                                updateUnitUi.run();
                                onChanged.run();
                            }
                        });
            }
        });

        dialog.findViewById(R.id.segment_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        showSized(dialog, 0.92f, 0.82f);
    }

    private static void updateSegmentSubtitle(Activity activity, RacePlan plan, TextView subtitle,
                                               DistanceUnit unit) {
        subtitle.setText(activity.getString(R.string.plan_segments_subtitle,
                UnitText.paceValue(plan.baselinePaceSec, unit),
                UnitText.label(activity, unit),
                plan.modifiedCount()));
    }

    // ------------------------------------------------------------- supply

    public static void showSupplyDialog(final Activity activity, final RacePlan plan,
                                        final SupplyPoint existing, final Runnable onChanged) {
        if (plan == null) {
            return;
        }
        final Dialog dialog = baseDialog(activity, R.layout.dialog_supply);
        TextView title = dialog.findViewById(R.id.supply_dialog_title);
        final TextView positionLabel = dialog.findViewById(R.id.supply_position_label);
        final TextView unitToggle = dialog.findViewById(R.id.supply_unit_toggle);
        final EditText positionInput = dialog.findViewById(R.id.supply_position);
        final EditText secondsInput = dialog.findViewById(R.id.supply_seconds);
        final EditText noteInput = dialog.findViewById(R.id.supply_note);
        final Spinner typeSpinner = dialog.findViewById(R.id.supply_type);

        title.setText(existing == null ? R.string.plan_supply_add_title : R.string.plan_supply_edit_title);

        final boolean hasSupplies = !plan.supplies.isEmpty();
        final boolean canToggle = !hasSupplies && UnitText.supportsSupplyToggle(plan);
        final DistanceUnit[] supplyUnit = {UnitText.effectiveSupplyUnit(plan)};

        final Runnable updateUnitUi = new Runnable() {
            @Override
            public void run() {
                unitToggle.setVisibility(UnitText.supportsSupplyToggle(plan) ? View.VISIBLE : View.GONE);
                unitToggle.setText(activity.getString(R.string.plan_unit_toggle_fmt,
                        UnitText.label(activity, supplyUnit[0])));
                unitToggle.setEnabled(canToggle);
                unitToggle.setTextColor(activity.getResources().getColor(
                        canToggle ? R.color.primary : R.color.text_tertiary, activity.getTheme()));
                positionLabel.setText(activity.getString(R.string.plan_supply_position_fmt,
                        UnitText.label(activity, supplyUnit[0])));
            }
        };
        updateUnitUi.run();

        unitToggle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!canToggle) {
                    return;
                }
                DistanceUnit oldUnit = supplyUnit[0];
                supplyUnit[0] = oldUnit == DistanceUnit.MILE ? DistanceUnit.KM : DistanceUnit.MILE;
                String raw = positionInput.getText().toString().trim();
                if (!raw.isEmpty()) {
                    try {
                        double oldValue = Double.parseDouble(raw);
                        double km = oldUnit.toKm(oldValue);
                        positionInput.setText(UnitText.fromKm(supplyUnit[0], km));
                    } catch (NumberFormatException ignored) {
                        // Keep the invalid text so the save-time error explains the range.
                    }
                }
                positionInput.setError(null);
                updateUnitUi.run();
            }
        });

        String[] types = activity.getResources().getStringArray(R.array.supply_types);
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(activity,
                android.R.layout.simple_spinner_item, types);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(typeAdapter);

        if (existing != null) {
            positionInput.setText(UnitText.fromKm(supplyUnit[0], existing.km));
            secondsInput.setText(String.valueOf(existing.seconds));
            noteInput.setText(existing.note);
            typeSpinner.setSelection(Math.max(0, Math.min(existing.typeIndex, types.length - 1)));
        } else {
            secondsInput.setText("20");
            typeSpinner.setSelection(0);
        }

        LinearLayout quickRow = dialog.findViewById(R.id.supply_quick_row);
        for (int i = 0; i < quickRow.getChildCount(); i++) {
            final View chip = quickRow.getChildAt(i);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Object tag = v.getTag();
                    if (tag != null) {
                        secondsInput.setText(String.valueOf(tag));
                        secondsInput.setSelection(secondsInput.getText().length());
                    }
                }
            });
        }

        dialog.findViewById(R.id.supply_cancel).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.findViewById(R.id.supply_save).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DistanceUnit unit = supplyUnit[0];
                double value;
                try {
                    value = Double.parseDouble(positionInput.getText().toString().trim());
                } catch (NumberFormatException e) {
                    showSupplyPositionError(activity, positionInput, plan, unit);
                    return;
                }
                if (Double.isNaN(value) || Double.isInfinite(value)) {
                    showSupplyPositionError(activity, positionInput, plan, unit);
                    return;
                }
                double km = DistanceUnit.roundKm(unit.toKm(value));
                km = DistanceUnit.clampKm(km, 0, plan.distanceKm);
                if (km < 0 || km > plan.distanceKm + 1e-9) {
                    showSupplyPositionError(activity, positionInput, plan, unit);
                    return;
                }
                int seconds;
                try {
                    seconds = Integer.parseInt(secondsInput.getText().toString().trim());
                } catch (NumberFormatException e) {
                    secondsInput.setError(activity.getString(R.string.plan_supply_invalid_seconds));
                    return;
                }
                if (seconds < 0 || seconds > 3600) {
                    secondsInput.setError(activity.getString(R.string.plan_supply_invalid_seconds));
                    return;
                }
                int typeIndex = Math.max(0, typeSpinner.getSelectedItemPosition());
                String note = noteInput.getText().toString().trim();

                plan.supplyUnit = unit;
                if (existing == null) {
                    plan.supplies.add(new SupplyPoint(km, typeIndex, seconds, note));
                } else {
                    existing.km = km;
                    existing.typeIndex = typeIndex;
                    existing.seconds = seconds;
                    existing.note = note;
                }
                plan.sortSupplies();
                onChanged.run();
                dialog.dismiss();
            }
        });

        showSized(dialog, 0.92f, 0f);
    }

    private static void showSupplyPositionError(Activity activity, EditText input, RacePlan plan,
                                                 DistanceUnit unit) {
        input.setError(activity.getString(R.string.plan_supply_invalid_position_fmt,
                UnitText.fromKm(unit, plan.distanceKm), UnitText.label(activity, unit)));
    }

    // ------------------------------------------------------------- result

    public static void showResult(Activity activity, RacePlan plan) {
        if (plan == null) {
            return;
        }
        final Dialog dialog = baseDialog(activity, R.layout.dialog_result);
        int finalSec = plan.finalSeconds();
        int deltaSec = finalSec - plan.targetSec;

        TextView time = dialog.findViewById(R.id.result_time);
        time.setText(PaceUtils.formatTime(finalSec));

        TextView delta = dialog.findViewById(R.id.result_delta);
        delta.setText(activity.getString(R.string.result_delta, PaceUtils.formatDelta(deltaSec)));
        int colorRes = deltaSec == 0 ? R.color.text_secondary
                : (deltaSec > 0 ? R.color.primary : R.color.success);
        delta.setTextColor(activity.getResources().getColor(colorRes, activity.getTheme()));

        ((TextView) dialog.findViewById(R.id.result_run)).setText(
                PaceUtils.formatTime(PaceUtils.ceilEps(plan.runSeconds())));
        ((TextView) dialog.findViewById(R.id.result_supply)).setText(
                PaceUtils.formatTime(plan.supplySeconds()));
        ((TextView) dialog.findViewById(R.id.result_avg)).setText(
                activity.getString(R.string.plan_avg_value, PaceUtils.formatPace(plan.averagePaceSec())));
        ((TextView) dialog.findViewById(R.id.result_distance)).setText(
                activity.getString(R.string.plan_distance_km, PaceUtils.formatKm(plan.distanceKm)));
        ((TextView) dialog.findViewById(R.id.result_baseline)).setText(
                PaceUtils.formatPace(plan.baselinePaceSec) + "/km");
        ((TextView) dialog.findViewById(R.id.result_modified)).setText(
                activity.getString(R.string.plan_modified_segments, plan.modifiedCount()));

        dialog.findViewById(R.id.result_done).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        showSized(dialog, 0.92f, 0f);
    }

    // ----------------------------------------------------------- history

    public static void showHistoryDetail(final Activity activity, final HistoryEntry entry,
                                         final Runnable onDelete) {
        final Dialog dialog = baseDialog(activity, R.layout.dialog_history_detail);
        TextView timeView = dialog.findViewById(R.id.history_detail_time);
        timeView.setText(new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA)
                .format(new Date(entry.createdAt)));
        LinearLayout content = dialog.findViewById(R.id.history_detail_content);

        if (HistoryEntry.TYPE_PLAN.equals(entry.type)) {
            fillPlanDetail(activity, content, entry);
        } else {
            fillCalcDetail(activity, content, entry);
        }

        dialog.findViewById(R.id.history_detail_delete).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirm(activity, R.string.history_delete_title, R.string.history_delete_message,
                        R.string.history_delete, new Runnable() {
                            @Override
                            public void run() {
                                onDelete.run();
                                dialog.dismiss();
                            }
                        });
            }
        });
        dialog.findViewById(R.id.history_detail_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        showSized(dialog, 0.92f, 0f);
    }

    private static void fillPlanDetail(Activity activity, LinearLayout content, HistoryEntry entry) {
        RacePlan plan = RacePlan.fromJson(entry.payload);
        if (plan == null) {
            addRow(activity, content, activity.getString(R.string.history_unknown),
                    activity.getString(R.string.history_unknown));
            return;
        }
        int finalSec = entry.payload.optInt("finalSec", plan.finalSeconds());
        int runSec = entry.payload.optInt("runSec", PaceUtils.ceilEps(plan.runSeconds()));
        int supplySec = entry.payload.optInt("supplySec", plan.supplySeconds());
        double avgPace = entry.payload.optDouble("avgPaceSec", plan.averagePaceSec());

        addRow(activity, content, activity.getString(R.string.history_plan_distance),
                activity.getString(R.string.plan_distance_km, PaceUtils.formatKm(plan.distanceKm)));
        addRow(activity, content, activity.getString(R.string.history_plan_target),
                PaceUtils.formatTime(plan.targetSec));
        addRow(activity, content, activity.getString(R.string.history_plan_final),
                PaceUtils.formatTime(finalSec));
        addRow(activity, content, activity.getString(R.string.history_plan_run),
                PaceUtils.formatTime(runSec));
        addRow(activity, content, activity.getString(R.string.history_plan_supply),
                PaceUtils.formatTime(supplySec));
        addRow(activity, content, activity.getString(R.string.history_plan_avg),
                activity.getString(R.string.plan_avg_value, PaceUtils.formatPace(avgPace)));
        addRow(activity, content, activity.getString(R.string.history_plan_baseline),
                PaceUtils.formatPace(plan.baselinePaceSec) + "/km");

        addSection(activity, content, activity.getString(R.string.history_plan_modified));
        boolean anyModified = false;
        for (int i = 0; i < plan.segments.size(); i++) {
            Segment segment = plan.segments.get(i);
            if (!segment.isModified(plan.baselinePaceSec)) {
                continue;
            }
            anyModified = true;
            String label = segment.lengthKm >= 0.9995
                    ? activity.getString(R.string.plan_segment_full, i + 1)
                    : activity.getString(R.string.plan_segment_partial, PaceUtils.formatKm(segment.lengthKm));
            int delta = segment.displayPaceSec() - (int) Math.round(plan.baselinePaceSec);
            addRow(activity, content, label,
                    PaceUtils.formatPace(segment.paceSec) + " (" + PaceUtils.formatDelta(delta) + ")");
        }
        if (!anyModified) {
            addRow(activity, content, "", activity.getString(R.string.history_plan_no_modified));
        }

        addSection(activity, content, activity.getString(R.string.history_plan_supplies));
        if (plan.supplies.isEmpty()) {
            addRow(activity, content, "", activity.getString(R.string.history_plan_no_supply));
        } else {
            String[] types = activity.getResources().getStringArray(R.array.supply_types);
            for (SupplyPoint supply : plan.supplies) {
                int typeIndex = Math.max(0, Math.min(supply.typeIndex, types.length - 1));
                String noteSuffix = supply.note.isEmpty() ? ""
                        : activity.getString(R.string.plan_supply_row_note_suffix, supply.note);
                addRow(activity, content,
                        activity.getString(R.string.plan_supply_row_title,
                                UnitText.distance(activity, supply.km, plan.supplyUnit), types[typeIndex]),
                        activity.getString(R.string.history_plan_supply_detail, supply.seconds, noteSuffix));
            }
        }
    }

    private static void fillCalcDetail(Activity activity, LinearLayout content, HistoryEntry entry) {
        JSONObject payload = entry.payload;
        int paceSec = payload.optInt("paceSec", 0);
        if (HistoryEntry.TYPE_PACE_TO_TIME.equals(entry.type)) {
            double distance = payload.optDouble("distanceKm", 0);
            int finishSec = payload.optInt("finishSec", 0);
            addRow(activity, content, activity.getString(R.string.history_calc_pace),
                    PaceUtils.formatPace(paceSec) + "/km");
            addRow(activity, content, activity.getString(R.string.history_calc_distance),
                    activity.getString(R.string.plan_distance_km, PaceUtils.formatKm(distance)));
            addRow(activity, content, activity.getString(R.string.history_calc_finish),
                    PaceUtils.formatTime(finishSec));
            addRow(activity, content, "", activity.getString(R.string.history_calc_note_ceil));
        } else if (HistoryEntry.TYPE_PACE_TO_DISTANCE.equals(entry.type)) {
            int timeSec = payload.optInt("timeSec", 0);
            double distance = payload.optDouble("distanceKm", 0);
            addRow(activity, content, activity.getString(R.string.history_calc_pace),
                    PaceUtils.formatPace(paceSec) + "/km");
            addRow(activity, content, activity.getString(R.string.history_calc_time),
                    PaceUtils.formatTime(timeSec));
            addRow(activity, content, activity.getString(R.string.history_calc_result),
                    PaceUtils.formatKm2(distance) + " km");
        } else {
            addRow(activity, content, activity.getString(R.string.history_unknown),
                    activity.getString(R.string.history_unknown));
        }
    }

    private static void addRow(Activity activity, LinearLayout parent, String label, String value) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = dp(activity, 8);
        row.setLayoutParams(rowParams);

        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextColor(activity.getResources().getColor(R.color.text_secondary, activity.getTheme()));
        labelView.setTextSize(12);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelView.setLayoutParams(labelParams);
        row.addView(labelView);

        TextView valueView = new TextView(activity);
        valueView.setText(value);
        valueView.setTextColor(activity.getResources().getColor(R.color.text, activity.getTheme()));
        valueView.setTextSize(13);
        valueView.setGravity(Gravity.END);
        row.addView(valueView);

        parent.addView(row);
    }

    private static void addSection(Activity activity, LinearLayout parent, String title) {
        TextView view = new TextView(activity);
        view.setText(title);
        view.setTextColor(activity.getResources().getColor(R.color.text, activity.getTheme()));
        view.setTextSize(13);
        view.getPaint().setFakeBoldText(true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(activity, 16);
        view.setLayoutParams(params);
        parent.addView(view);
    }

    // ------------------------------------------------------------- about

    public static void showAbout(Activity activity, String version) {
        final Dialog dialog = baseDialog(activity, R.layout.dialog_about);
        TextView message = dialog.findViewById(R.id.about_message);
        message.setText(activity.getString(R.string.history_about_message, version));
        dialog.findViewById(R.id.about_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        showSized(dialog, 0.92f, 0f);
    }

    // ------------------------------------------------------------- utils

    public static void confirm(Activity activity, int titleRes, int messageRes, int positiveRes,
                               final Runnable onConfirm) {
        new AlertDialog.Builder(activity)
                .setTitle(titleRes)
                .setMessage(messageRes)
                .setNegativeButton(R.string.plan_cancel, null)
                .setPositiveButton(positiveRes, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        onConfirm.run();
                    }
                })
                .show();
    }

    private static Dialog baseDialog(Activity activity, int layoutRes) {
        Dialog dialog = new Dialog(activity, R.style.AppDialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(layoutRes);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            WindowManager.LayoutParams params = window.getAttributes();
            params.dimAmount = 0.45f;
            window.setAttributes(params);
        }
        return dialog;
    }

    private static void showSized(Dialog dialog, float widthRatio, float heightRatio) {
        dialog.show();
        Window window = dialog.getWindow();
        if (window == null) {
            return;
        }
        DisplayMetrics metrics = dialog.getContext().getResources().getDisplayMetrics();
        int width = (int) (metrics.widthPixels * widthRatio);
        int height = heightRatio > 0
                ? (int) (metrics.heightPixels * heightRatio)
                : WindowManager.LayoutParams.WRAP_CONTENT;
        window.setLayout(width, height);
    }

    private static int dp(Activity activity, float value) {
        return (int) (value * activity.getResources().getDisplayMetrics().density + 0.5f);
    }
}
