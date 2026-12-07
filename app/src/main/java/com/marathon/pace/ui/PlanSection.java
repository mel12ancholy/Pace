package com.marathon.pace.ui;

import android.app.Activity;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.marathon.pace.R;
import com.marathon.pace.core.DistanceUnit;
import com.marathon.pace.core.HistoryEntry;
import com.marathon.pace.core.PaceUtils;
import com.marathon.pace.core.RacePlan;
import com.marathon.pace.core.SupplyPoint;
import com.marathon.pace.data.AppStore;

import org.json.JSONException;
import org.json.JSONObject;

/** The race plan tab: distance/target, chart, totals, supplies, per-km editing. */
public class PlanSection {

    private static final double[] PRESET_DISTANCES = {1, 3, 5, 10, 15, 21.0975, 30, 42.195};
    private static final int CUSTOM_INDEX = 8;
    private static final int DEFAULT_TARGET_SEC = 3 * 3600 + 30 * 60;

    private final Activity activity;
    private final AppStore store;
    private final SectionHost host;
    private final View root;

    private Spinner distanceSpinner;
    private View customDistanceRow;
    private EditText customDistanceInput;
    private Spinner customUnitSpinner;
    private WheelTimeInput targetTimeWheel;
    private Button generateButton;
    private Button adjustButton;
    private Button addSupplyButton;
    private Button calculateButton;
    private PaceChartView chart;
    private TextView supplyLegend;
    private TextView supplyEmpty;
    private TextView summaryFinal;
    private TextView summaryBaseline;
    private TextView summaryRun;
    private TextView summarySupply;
    private TextView summaryAvg;
    private TextView summaryDelta;
    private TextView bottomTime;
    private LinearLayout summaryCard;
    private LinearLayout supplyContainer;
    private LinearLayout bottomBar;

    private RacePlan plan;

    public PlanSection(Activity activity, View root, AppStore store, SectionHost host) {
        this.activity = activity;
        this.root = root;
        this.store = store;
        this.host = host;
        bind();
        restore();
    }

    private void bind() {
        distanceSpinner = root.findViewById(R.id.distance_spinner);
        customDistanceRow = root.findViewById(R.id.custom_distance_row);
        customDistanceInput = root.findViewById(R.id.custom_distance);
        customUnitSpinner = root.findViewById(R.id.custom_distance_unit);
        targetTimeWheel = root.findViewById(R.id.target_time_wheel);
        generateButton = root.findViewById(R.id.generate_button);
        adjustButton = root.findViewById(R.id.adjust_button);
        addSupplyButton = root.findViewById(R.id.add_supply_button);
        calculateButton = root.findViewById(R.id.calculate_button);
        chart = root.findViewById(R.id.pace_chart);
        supplyLegend = root.findViewById(R.id.supply_legend);
        supplyEmpty = root.findViewById(R.id.supply_empty);
        summaryFinal = root.findViewById(R.id.summary_final);
        summaryBaseline = root.findViewById(R.id.summary_baseline);
        summaryRun = root.findViewById(R.id.summary_run);
        summarySupply = root.findViewById(R.id.summary_supply);
        summaryAvg = root.findViewById(R.id.summary_avg);
        summaryDelta = root.findViewById(R.id.summary_delta);
        bottomTime = root.findViewById(R.id.bottom_time);
        summaryCard = root.findViewById(R.id.summary_card);
        supplyContainer = root.findViewById(R.id.supply_container);
        bottomBar = root.findViewById(R.id.plan_bottom_bar);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(activity,
                R.array.distance_presets, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        distanceSpinner.setAdapter(adapter);
        distanceSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateCustomVisibility();
                customDistanceInput.setError(null);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                updateCustomVisibility();
            }
        });

        ArrayAdapter<CharSequence> unitAdapter = ArrayAdapter.createFromResource(activity,
                R.array.distance_units, android.R.layout.simple_spinner_item);
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        customUnitSpinner.setAdapter(unitAdapter);
        customUnitSpinner.setSelection(0);
        customUnitSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                customDistanceInput.setError(null);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        generateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                generatePlan();
            }
        });
        adjustButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openSegmentList();
            }
        });
        addSupplyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openSupplyDialog(null);
            }
        });
        calculateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateFinal();
            }
        });
        chart.setOnSegmentTapListener(new PaceChartView.OnSegmentTapListener() {
            @Override
            public void onSegmentTap(int index) {
                openPaceDialog(index);
            }
        });
    }

    private void restore() {
        plan = store.loadPlan();
        if (plan == null) {
            resetAll();
            return;
        }
        setDistanceSelection(plan.distanceKm);
        targetTimeWheel.setSeconds(plan.targetSec);
        refreshAll();
    }

    public void resetAll() {
        plan = null;
        store.clearPlan();
        distanceSpinner.setSelection(7);
        customUnitSpinner.setSelection(0);
        customDistanceInput.setText("");
        customDistanceInput.setError(null);
        customDistanceRow.setVisibility(View.GONE);
        targetTimeWheel.setSeconds(DEFAULT_TARGET_SEC);
        targetTimeWheel.clearError();
        chart.setPlan(null);
        summaryCard.setVisibility(View.GONE);
        bottomBar.setVisibility(View.GONE);
        supplyContainer.removeAllViews();
        supplyEmpty.setVisibility(View.VISIBLE);
        supplyLegend.setVisibility(View.GONE);
    }

    public void saveNow() {
        if (plan != null) {
            store.savePlan(plan);
        }
    }

    private void updateCustomVisibility() {
        boolean custom = distanceSpinner.getSelectedItemPosition() == CUSTOM_INDEX;
        customDistanceRow.setVisibility(custom ? View.VISIBLE : View.GONE);
    }

    private void setDistanceSelection(double distance) {
        for (int i = 0; i < PRESET_DISTANCES.length; i++) {
            if (Math.abs(PRESET_DISTANCES[i] - distance) < 1e-6) {
                distanceSpinner.setSelection(i);
                return;
            }
        }
        distanceSpinner.setSelection(CUSTOM_INDEX);
        customUnitSpinner.setSelection(0);
        customDistanceInput.setText(PaceUtils.formatKm(distance));
        customDistanceInput.setError(null);
    }

    private String formatUnitValue(int unitIndex, double value) {
        if (DistanceUnit.values()[unitIndex] == DistanceUnit.METER) {
            return String.valueOf(Math.round(value));
        }
        return PaceUtils.formatKm(value);
    }

    private String unitLabel(int unitIndex) {
        String[] labels = activity.getResources().getStringArray(R.array.distance_units);
        return labels[Math.max(0, Math.min(unitIndex, labels.length - 1))];
    }

    private String distanceRangeError(int unitIndex) {
        DistanceUnit unit = DistanceUnit.values()[unitIndex];
        return activity.getString(R.string.plan_invalid_distance_range,
                formatUnitValue(unitIndex, unit.minValue()),
                formatUnitValue(unitIndex, unit.maxValue()),
                unitLabel(unitIndex));
    }

    private void generatePlan() {
        int position = distanceSpinner.getSelectedItemPosition();
        if (position < 0) {
            position = 7;
        }
        final double distance;
        if (position == CUSTOM_INDEX) {
            int unitIndex = Math.max(0, customUnitSpinner.getSelectedItemPosition());
            DistanceUnit unit = DistanceUnit.values()[unitIndex];
            String raw = customDistanceInput.getText().toString().trim();
            double value;
            try {
                value = Double.parseDouble(raw);
            } catch (NumberFormatException e) {
                customDistanceInput.setError(distanceRangeError(unitIndex));
                return;
            }
            double km = unit.toKm(value);
            km = Math.round(km * 10000.0) / 10000.0;
            if (Double.isNaN(km) || Double.isInfinite(km)) {
                customDistanceInput.setError(distanceRangeError(unitIndex));
                return;
            }
            // Unit displays round to four decimals; clamp values within 0.1 m of a bound.
            if (km < DistanceUnit.MIN_KM && km >= DistanceUnit.MIN_KM - 1e-4) {
                km = DistanceUnit.MIN_KM;
            } else if (km > DistanceUnit.MAX_KM && km <= DistanceUnit.MAX_KM + 1e-4) {
                km = DistanceUnit.MAX_KM;
            }
            if (km < DistanceUnit.MIN_KM || km > DistanceUnit.MAX_KM) {
                customDistanceInput.setError(distanceRangeError(unitIndex));
                return;
            }
            distance = km;
            customDistanceInput.setError(null);
        } else {
            distance = PRESET_DISTANCES[position];
        }

        final int target;
        try {
            target = targetTimeWheel.getSeconds();
        } catch (IllegalArgumentException e) {
            targetTimeWheel.setError(activity.getString(R.string.plan_invalid_time));
            return;
        }
        targetTimeWheel.clearError();

        if (plan != null && plan.modifiedCount() > 0) {
            Dialogs.confirm(activity, R.string.plan_regenerate_title, R.string.plan_regenerate_message,
                    R.string.plan_regenerate_positive, new Runnable() {
                        @Override
                        public void run() {
                            doGenerate(distance, target);
                        }
                    });
            return;
        }
        doGenerate(distance, target);
    }

    private void doGenerate(double distance, int target) {
        RacePlan next = RacePlan.generate(distance, target);
        if (plan != null) {
            next.supplies.addAll(plan.supplies);
            int removed = next.removeOutOfRangeSupplies();
            next.sortSupplies();
            if (removed > 0) {
                UiUtils.toast(activity, activity.getString(R.string.plan_supplies_removed, removed));
            }
        }
        plan = next;
        targetTimeWheel.setSeconds(target);
        store.savePlan(plan);
        refreshAll();
        UiUtils.toast(activity, activity.getString(R.string.plan_generated));
        UiUtils.hideKeyboard(activity);
    }

    private void refreshAll() {
        if (plan == null) {
            return;
        }
        updateCustomVisibility();
        chart.setPlan(plan);
        summaryCard.setVisibility(View.VISIBLE);
        bottomBar.setVisibility(View.VISIBLE);
        updateSummary();
        buildSupplyRows();
        buildLegend();
    }

    private void updateSummary() {
        int finalSec = plan.finalSeconds();
        int delta = finalSec - plan.targetSec;

        summaryFinal.setText(PaceUtils.formatTime(finalSec));
        summaryBaseline.setText(activity.getString(R.string.plan_baseline_detail,
                PaceUtils.formatPace(plan.baselinePaceSec), PaceUtils.formatTime(plan.targetSec)));
        summaryRun.setText(PaceUtils.formatTime(PaceUtils.ceilEps(plan.runSeconds())));
        summarySupply.setText(PaceUtils.formatTime(plan.supplySeconds()));
        summaryAvg.setText(activity.getString(R.string.plan_avg_value,
                PaceUtils.formatPace(plan.averagePaceSec())));
        summaryDelta.setText(PaceUtils.formatDelta(delta));
        int colorRes = delta == 0 ? R.color.text_secondary
                : (delta > 0 ? R.color.primary : R.color.success);
        summaryDelta.setTextColor(activity.getResources().getColor(colorRes, activity.getTheme()));
        bottomTime.setText(PaceUtils.formatTime(finalSec));
    }

    private void buildSupplyRows() {
        supplyContainer.removeAllViews();
        boolean empty = plan.supplies.isEmpty();
        supplyEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        supplyContainer.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (empty) {
            return;
        }
        String[] types = activity.getResources().getStringArray(R.array.supply_types);
        LayoutInflater inflater = activity.getLayoutInflater();
        for (final SupplyPoint supply : plan.supplies) {
            View row = inflater.inflate(R.layout.row_supply, supplyContainer, false);
            TextView title = row.findViewById(R.id.supply_title);
            TextView note = row.findViewById(R.id.supply_note);
            TextView edit = row.findViewById(R.id.supply_edit);
            TextView delete = row.findViewById(R.id.supply_delete);

            int typeIndex = Math.max(0, Math.min(supply.typeIndex, types.length - 1));
            title.setText(activity.getString(R.string.plan_supply_row_title,
                    PaceUtils.formatKm(supply.km), types[typeIndex]));
            String detail = activity.getString(R.string.plan_supply_row_detail, supply.seconds);
            if (!supply.note.isEmpty()) {
                detail += activity.getString(R.string.plan_supply_row_note_suffix, supply.note);
            }
            note.setText(detail);
            note.setVisibility(View.VISIBLE);

            edit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openSupplyDialog(supply);
                }
            });
            delete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Dialogs.confirm(activity, R.string.plan_delete, R.string.plan_supply_delete_confirm,
                            R.string.plan_delete, new Runnable() {
                                @Override
                                public void run() {
                                    plan.supplies.remove(supply);
                                    store.savePlan(plan);
                                    refreshAll();
                                }
                            });
                }
            });
            supplyContainer.addView(row);
        }
    }

    private void buildLegend() {
        if (plan.supplies.isEmpty()) {
            supplyLegend.setVisibility(View.GONE);
            return;
        }
        String[] types = activity.getResources().getStringArray(R.array.supply_types);
        SpannableStringBuilder builder = new SpannableStringBuilder();
        for (SupplyPoint supply : plan.supplies) {
            int typeIndex = Math.max(0, Math.min(supply.typeIndex, types.length - 1));
            int start = builder.length();
            builder.append("●");
            builder.setSpan(new ForegroundColorSpan(SupplyPalette.colorFor(typeIndex)),
                    start, builder.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.append(" ").append(PaceUtils.formatKm(supply.km)).append("km ")
                    .append(types[typeIndex]);
            if (supply.seconds > 0) {
                builder.append(" ").append(String.valueOf(supply.seconds)).append("s");
            }
            builder.append("   ");
        }
        supplyLegend.setText(builder);
        supplyLegend.setVisibility(View.VISIBLE);
    }

    private void openPaceDialog(int index) {
        if (plan == null) {
            return;
        }
        Dialogs.showPaceDialog(activity, plan, index, new Runnable() {
            @Override
            public void run() {
                store.savePlan(plan);
                refreshAll();
            }
        });
    }

    private void openSegmentList() {
        if (plan == null) {
            UiUtils.toast(activity, activity.getString(R.string.plan_need_generate));
            return;
        }
        Dialogs.showSegmentList(activity, plan, new Runnable() {
            @Override
            public void run() {
                store.savePlan(plan);
                refreshAll();
            }
        });
    }

    private void openSupplyDialog(SupplyPoint existing) {
        if (plan == null) {
            UiUtils.toast(activity, activity.getString(R.string.plan_need_generate));
            return;
        }
        Dialogs.showSupplyDialog(activity, plan, existing, new Runnable() {
            @Override
            public void run() {
                store.savePlan(plan);
                refreshAll();
            }
        });
    }

    private void calculateFinal() {
        if (plan == null) {
            UiUtils.toast(activity, activity.getString(R.string.plan_need_generate));
            return;
        }
        JSONObject payload = plan.toJson();
        try {
            payload.put("finalSec", plan.finalSeconds());
            payload.put("runSec", PaceUtils.ceilEps(plan.runSeconds()));
            payload.put("supplySec", plan.supplySeconds());
            payload.put("avgPaceSec", plan.averagePaceSec());
        } catch (JSONException e) {
            UiUtils.toast(activity, activity.getString(R.string.plan_need_generate));
            return;
        }
        String summary = activity.getString(R.string.history_plan_summary,
                distanceLabel(plan.distanceKm), PaceUtils.formatTime(plan.finalSeconds()));
        store.addHistory(new HistoryEntry(HistoryEntry.TYPE_PLAN, System.currentTimeMillis(),
                summary, payload));
        host.onHistoryChanged();
        Dialogs.showResult(activity, plan);
        UiUtils.toast(activity, activity.getString(R.string.plan_saved_history));
    }

    private String distanceLabel(double distance) {
        if (Math.abs(distance - 42.195) < 1e-6) {
            return activity.getString(R.string.plan_distance_full);
        }
        if (Math.abs(distance - 21.0975) < 1e-6) {
            return activity.getString(R.string.plan_distance_half);
        }
        return activity.getString(R.string.plan_distance_km, PaceUtils.formatKm(distance));
    }
}
