package com.marathon.pace.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.TextView;

import com.marathon.pace.R;
import com.marathon.pace.core.PaceUtils;

/** Embedded minute/second wheel used for every pace input. */
public class WheelPaceInput extends LinearLayout {

    private NumberPicker minutesPicker;
    private NumberPicker secondsPicker;
    private TextView errorView;
    private boolean suppressChange;
    private Runnable changedListener;

    public WheelPaceInput(Context context) {
        this(context, null);
    }

    public WheelPaceInput(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public WheelPaceInput(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setOrientation(VERTICAL);
        LayoutInflater.from(context).inflate(R.layout.view_wheel_pace, this, true);

        minutesPicker = findViewById(R.id.wheel_pace_minutes);
        secondsPicker = findViewById(R.id.wheel_pace_seconds);
        errorView = findViewById(R.id.wheel_error);

        WheelPickers.configure(minutesPicker, 0, PaceUtils.WHEEL_MAX_PACE_MINUTES);
        WheelPickers.configure(secondsPicker, 0, PaceUtils.WHEEL_MAX_SECONDS);

        NumberPicker.OnValueChangeListener listener = new NumberPicker.OnValueChangeListener() {
            @Override
            public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
                if (suppressChange) {
                    return;
                }
                clearError();
                if (changedListener != null) {
                    changedListener.run();
                }
            }
        };
        minutesPicker.setOnValueChangedListener(listener);
        secondsPicker.setOnValueChangedListener(listener);
    }

    /** Displays the value, clamping it into 0:00-20:59. */
    public void setPaceSeconds(int totalSeconds) {
        int clamped = Math.max(0, Math.min(PaceUtils.WHEEL_MAX_PACE_SEC, totalSeconds));
        suppressChange = true;
        minutesPicker.setValue(clamped / 60);
        secondsPicker.setValue(clamped % 60);
        suppressChange = false;
        clearError();
    }

    /** Throws IllegalArgumentException when the wheels are below 1:00. */
    public int getPaceSeconds() {
        return PaceUtils.combinePaceSeconds(minutesPicker.getValue(), secondsPicker.getValue());
    }

    /** Called only for user-driven wheel changes, never for setPaceSeconds(). */
    public void setOnChangedListener(Runnable listener) {
        changedListener = listener;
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
