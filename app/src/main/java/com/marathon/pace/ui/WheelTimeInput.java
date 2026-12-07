package com.marathon.pace.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.TextView;

import com.marathon.pace.R;
import com.marathon.pace.core.PaceUtils;

/** Embedded hour/minute/second wheel used for every finish-time input. */
public class WheelTimeInput extends LinearLayout {

    private NumberPicker hoursPicker;
    private NumberPicker minutesPicker;
    private NumberPicker secondsPicker;
    private TextView errorView;
    private boolean suppressChange;

    public WheelTimeInput(Context context) {
        this(context, null);
    }

    public WheelTimeInput(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public WheelTimeInput(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setOrientation(VERTICAL);
        LayoutInflater.from(context).inflate(R.layout.view_wheel_time, this, true);

        hoursPicker = findViewById(R.id.wheel_hours);
        minutesPicker = findViewById(R.id.wheel_minutes);
        secondsPicker = findViewById(R.id.wheel_seconds);
        errorView = findViewById(R.id.wheel_error);

        WheelPickers.configure(hoursPicker, 0, PaceUtils.WHEEL_MAX_HOURS);
        WheelPickers.configure(minutesPicker, 0, PaceUtils.WHEEL_MAX_MINUTES);
        WheelPickers.configure(secondsPicker, 0, PaceUtils.WHEEL_MAX_SECONDS);

        NumberPicker.OnValueChangeListener listener = new NumberPicker.OnValueChangeListener() {
            @Override
            public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
                if (!suppressChange) {
                    clearError();
                }
            }
        };
        hoursPicker.setOnValueChangedListener(listener);
        minutesPicker.setOnValueChangedListener(listener);
        secondsPicker.setOnValueChangedListener(listener);
    }

    /** Displays the value, clamping it into 0:00:00-10:59:59. */
    public void setSeconds(int totalSeconds) {
        int clamped = Math.max(0, Math.min(PaceUtils.WHEEL_MAX_TIME_SEC, totalSeconds));
        suppressChange = true;
        hoursPicker.setValue(clamped / 3600);
        minutesPicker.setValue((clamped % 3600) / 60);
        secondsPicker.setValue(clamped % 60);
        suppressChange = false;
        clearError();
    }

    /** Throws IllegalArgumentException when the wheels are below one minute. */
    public int getSeconds() {
        return PaceUtils.combineTimeSeconds(hoursPicker.getValue(),
                minutesPicker.getValue(), secondsPicker.getValue());
    }

    public void setError(CharSequence message) {
        errorView.setText(message);
        errorView.setVisibility(VISIBLE);
    }

    public void clearError() {
        errorView.setText(null);
        errorView.setVisibility(GONE);
    }
}
