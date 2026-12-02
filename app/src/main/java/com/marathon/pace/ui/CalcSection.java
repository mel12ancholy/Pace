package com.marathon.pace.ui;

import android.app.Activity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.marathon.pace.R;
import com.marathon.pace.core.HistoryEntry;
import com.marathon.pace.core.PaceCalculator;
import com.marathon.pace.core.PaceUtils;
import com.marathon.pace.data.AppStore;

import org.json.JSONException;
import org.json.JSONObject;

/** The quick calculator tab. */
public class CalcSection {

    private final Activity activity;
    private final AppStore store;
    private final SectionHost host;
    private final View root;

    private EditText paceA;
    private EditText distanceA;
    private EditText paceB;
    private EditText timeB;
    private LinearLayout resultBoxA;
    private LinearLayout resultBoxB;
    private TextView resultA;
    private TextView noteA;
    private TextView resultB;
    private TextView noteB;

    public CalcSection(Activity activity, View root, AppStore store, SectionHost host) {
        this.activity = activity;
        this.root = root;
        this.store = store;
        this.host = host;
        bind();
    }

    private void bind() {
        paceA = root.findViewById(R.id.calc_a_pace);
        distanceA = root.findViewById(R.id.calc_a_distance);
        paceB = root.findViewById(R.id.calc_b_pace);
        timeB = root.findViewById(R.id.calc_b_time);
        resultBoxA = root.findViewById(R.id.calc_a_result_box);
        resultBoxB = root.findViewById(R.id.calc_b_result_box);
        resultA = root.findViewById(R.id.calc_a_result);
        noteA = root.findViewById(R.id.calc_a_note);
        resultB = root.findViewById(R.id.calc_b_result);
        noteB = root.findViewById(R.id.calc_b_note);

        Button buttonA = root.findViewById(R.id.calc_a_button);
        Button buttonB = root.findViewById(R.id.calc_b_button);
        buttonA.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateA();
            }
        });
        buttonB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateB();
            }
        });
    }

    private void calculateA() {
        int pace;
        try {
            pace = PaceUtils.parsePaceSeconds(paceA.getText().toString());
        } catch (IllegalArgumentException e) {
            paceA.setError(activity.getString(R.string.calc_invalid_pace));
            return;
        }
        double distance;
        try {
            distance = Double.parseDouble(distanceA.getText().toString().trim());
        } catch (NumberFormatException e) {
            distanceA.setError(activity.getString(R.string.calc_invalid_distance));
            return;
        }
        if (distance <= 0 || distance > 1000) {
            distanceA.setError(activity.getString(R.string.calc_invalid_distance));
            return;
        }
        paceA.setError(null);
        distanceA.setError(null);

        int finishSec = PaceCalculator.finishTimeSeconds(pace, distance);
        resultBoxA.setVisibility(View.VISIBLE);
        resultA.setText(activity.getString(R.string.calc_result_time, PaceUtils.formatTime(finishSec)));
        noteA.setText(activity.getString(R.string.calc_result_time_note,
                PaceUtils.formatPace(pace), PaceUtils.formatKm(distance)));

        JSONObject payload = new JSONObject();
        try {
            payload.put("paceSec", pace);
            payload.put("distanceKm", distance);
            payload.put("finishSec", finishSec);
        } catch (JSONException e) {
            return;
        }
        String summary = activity.getString(R.string.history_calc_time_summary,
                PaceUtils.formatPace(pace), PaceUtils.formatKm(distance), PaceUtils.formatTime(finishSec));
        store.addHistory(new HistoryEntry(HistoryEntry.TYPE_PACE_TO_TIME, System.currentTimeMillis(),
                summary, payload));
        host.onHistoryChanged();
        UiUtils.toast(activity, activity.getString(R.string.calc_saved));
        UiUtils.hideKeyboard(activity);
    }

    private void calculateB() {
        int pace;
        try {
            pace = PaceUtils.parsePaceSeconds(paceB.getText().toString());
        } catch (IllegalArgumentException e) {
            paceB.setError(activity.getString(R.string.calc_invalid_pace));
            return;
        }
        int timeSec;
        try {
            timeSec = PaceUtils.parseTimeSeconds(timeB.getText().toString());
        } catch (IllegalArgumentException e) {
            timeB.setError(activity.getString(R.string.calc_invalid_time));
            return;
        }
        paceB.setError(null);
        timeB.setError(null);

        double distance = PaceCalculator.distanceKm(pace, timeSec);
        resultBoxB.setVisibility(View.VISIBLE);
        resultB.setText(activity.getString(R.string.calc_result_distance, PaceUtils.formatKm2(distance)));
        noteB.setText(activity.getString(R.string.calc_result_distance_note,
                PaceUtils.formatPace(pace), PaceUtils.formatTime(timeSec)));

        JSONObject payload = new JSONObject();
        try {
            payload.put("paceSec", pace);
            payload.put("timeSec", timeSec);
            payload.put("distanceKm", distance);
        } catch (JSONException e) {
            return;
        }
        String summary = activity.getString(R.string.history_calc_distance_summary,
                PaceUtils.formatPace(pace), PaceUtils.formatTime(timeSec), PaceUtils.formatKm2(distance));
        store.addHistory(new HistoryEntry(HistoryEntry.TYPE_PACE_TO_DISTANCE, System.currentTimeMillis(),
                summary, payload));
        host.onHistoryChanged();
        UiUtils.toast(activity, activity.getString(R.string.calc_saved));
        UiUtils.hideKeyboard(activity);
    }

    public void resetAll() {
        paceA.setText("");
        distanceA.setText("");
        paceB.setText("");
        timeB.setText("");
        paceA.setError(null);
        distanceA.setError(null);
        paceB.setError(null);
        timeB.setError(null);
        resultBoxA.setVisibility(View.GONE);
        resultBoxB.setVisibility(View.GONE);
    }
}
