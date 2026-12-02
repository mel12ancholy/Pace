package com.marathon.pace.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;

import com.marathon.pace.R;
import com.marathon.pace.core.PaceUtils;
import com.marathon.pace.core.RacePlan;
import com.marathon.pace.core.Segment;
import com.marathon.pace.core.SupplyPoint;

/** Lightweight Canvas pace chart: one bar per km, baseline line, supply markers. */
public class PaceChartView extends View {

    public interface OnSegmentTapListener {
        void onSegmentTap(int index);
    }

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint baselinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint supplyLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint supplyDotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final float density;

    private RacePlan plan;
    private OnSegmentTapListener listener;
    private int selectedIndex = -1;

    public PaceChartView(Context context) {
        this(context, null);
    }

    public PaceChartView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PaceChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        density = getResources().getDisplayMetrics().density;
        initPaints();
        setContentDescription(context.getString(R.string.plan_chart_title));
    }

    private void initPaints() {
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(dp(1));
        gridPaint.setColor(getColor(R.color.chart_grid));

        axisTextPaint.setColor(getColor(R.color.text_tertiary));
        axisTextPaint.setTextSize(sp(10));

        barPaint.setStyle(Paint.Style.FILL);

        baselinePaint.setStyle(Paint.Style.STROKE);
        baselinePaint.setStrokeWidth(dp(1.2f));
        baselinePaint.setColor(getColor(R.color.chart_baseline));
        baselinePaint.setPathEffect(new DashPathEffect(new float[]{dp(4), dp(4)}, 0));

        supplyLinePaint.setStyle(Paint.Style.STROKE);
        supplyLinePaint.setStrokeWidth(dp(1));
        supplyLinePaint.setPathEffect(new DashPathEffect(new float[]{dp(3), dp(4)}, 0));

        supplyDotPaint.setStyle(Paint.Style.FILL);

        emptyPaint.setColor(getColor(R.color.text_tertiary));
        emptyPaint.setTextSize(sp(12));
        emptyPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setPlan(RacePlan plan) {
        this.plan = plan;
        this.selectedIndex = -1;
        invalidate();
    }

    public void setOnSegmentTapListener(OnSegmentTapListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }

        float left = dp(44);
        float right = width - dp(8);
        float top = dp(14);
        float bottom = height - dp(26);

        if (plan == null || plan.segments.isEmpty() || plan.distanceKm <= 0) {
            canvas.drawText(getContext().getString(R.string.plan_chart_empty),
                    width / 2f, height / 2f, emptyPaint);
            return;
        }

        double minPace = Double.MAX_VALUE;
        double maxPace = -Double.MAX_VALUE;
        for (Segment segment : plan.segments) {
            int pace = segment.displayPaceSec();
            minPace = Math.min(minPace, pace);
            maxPace = Math.max(maxPace, pace);
        }
        if (maxPace - minPace < 20) {
            double middle = (minPace + maxPace) / 2.0;
            minPace = middle - 10;
            maxPace = middle + 10;
        } else {
            minPace -= 5;
            maxPace += 5;
        }

        float chartWidth = right - left;
        float chartHeight = bottom - top;
        final double range = maxPace - minPace;

        // horizontal grid + pace labels
        axisTextPaint.setTextAlign(Paint.Align.RIGHT);
        for (int i = 0; i <= 2; i++) {
            double pace = minPace + range * i / 2.0;
            float y = top + chartHeight - (float) ((pace - minPace) / range) * chartHeight;
            canvas.drawLine(left, y, right, y, gridPaint);
            String label = PaceUtils.formatPace(pace);
            canvas.drawText(label, left - dp(6), y + dp(3.5f), axisTextPaint);
        }

        // x labels
        axisTextPaint.setTextAlign(Paint.Align.CENTER);
        double step;
        if (plan.distanceKm <= 5) {
            step = 1;
        } else if (plan.distanceKm <= 12) {
            step = 2;
        } else if (plan.distanceKm <= 25) {
            step = 5;
        } else {
            step = 10;
        }
        float xLabelY = bottom + dp(17);
        float lastX = left + chartWidth;
        double lastKm = plan.distanceKm;
        boolean drawLast = lastKm % step > 0.01;
        String lastLabel = drawLast ? PaceUtils.formatKm(lastKm) : "";
        float lastLabelWidth = drawLast ? axisTextPaint.measureText(lastLabel) : 0;
        float lastLabelX = Math.min(lastX, width - dp(4) - lastLabelWidth / 2f);
        for (double km = 0; km <= plan.distanceKm + 1e-9; km += step) {
            String label = PaceUtils.formatKm(km);
            float x = left + (float) (km / plan.distanceKm) * chartWidth;
            if (drawLast) {
                float half = axisTextPaint.measureText(label) / 2f;
                if (x + half + dp(6) > lastLabelX - lastLabelWidth / 2f) {
                    continue;
                }
            }
            canvas.drawText(label, x, xLabelY, axisTextPaint);
        }
        if (drawLast) {
            canvas.drawText(lastLabel, lastLabelX, xLabelY, axisTextPaint);
        }

        // baseline
        float baselineY = top + chartHeight - (float) ((plan.baselinePaceSec - minPace) / range) * chartHeight;
        canvas.drawLine(left, baselineY, right, baselineY, baselinePaint);

        // bars
        float cumulative = 0;
        float gap = Math.max(dp(0.5f), dp(1));
        for (int i = 0; i < plan.segments.size(); i++) {
            Segment segment = plan.segments.get(i);
            float startX = left + (float) (cumulative / plan.distanceKm) * chartWidth;
            cumulative += segment.lengthKm;
            float endX = left + (float) (cumulative / plan.distanceKm) * chartWidth;
            float barLeft = startX + gap / 2f;
            float barRight = Math.max(barLeft + dp(1), endX - gap / 2f);
            float barTop = top + chartHeight
                    - (float) ((segment.displayPaceSec() - minPace) / range) * chartHeight;

            if (i == selectedIndex) {
                barPaint.setColor(getColor(R.color.primary_dark));
            } else if (segment.isModified(plan.baselinePaceSec)) {
                barPaint.setColor(getColor(R.color.primary));
            } else {
                barPaint.setColor(getColor(R.color.primary));
                barPaint.setAlpha(150);
            }
            canvas.drawRect(barLeft, barTop, barRight, bottom, barPaint);
            barPaint.setAlpha(255);
        }

        // supply markers
        for (SupplyPoint supply : plan.supplies) {
            float x = left + (float) (supply.km / plan.distanceKm) * chartWidth;
            int color = SupplyPalette.colorFor(supply.typeIndex);
            supplyLinePaint.setColor(color);
            supplyLinePaint.setAlpha(90);
            canvas.drawLine(x, top, x, bottom, supplyLinePaint);
            supplyLinePaint.setAlpha(255);

            supplyDotPaint.setColor(color);
            canvas.drawCircle(x, top + dp(4), dp(3.5f), supplyDotPaint);
        }

        // bottom axis
        gridPaint.setColor(getColor(R.color.divider));
        canvas.drawLine(left, bottom, right, bottom, gridPaint);

        // selected marker
        if (selectedIndex >= 0 && selectedIndex < plan.segments.size()) {
            float cumulativeStart = 0;
            for (int i = 0; i < selectedIndex; i++) {
                cumulativeStart += plan.segments.get(i).lengthKm;
            }
            float startX = left + (float) (cumulativeStart / plan.distanceKm) * chartWidth;
            float endX = left + (float) ((cumulativeStart + plan.segments.get(selectedIndex).lengthKm)
                    / plan.distanceKm) * chartWidth;
            barPaint.setStyle(Paint.Style.STROKE);
            barPaint.setStrokeWidth(dp(1.5f));
            barPaint.setColor(getColor(R.color.primary_dark));
            RectF rect = new RectF(startX, top, endX, bottom);
            canvas.drawRoundRect(rect, dp(2), dp(2), barPaint);
            barPaint.setStyle(Paint.Style.FILL);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (plan == null || plan.segments.isEmpty() || plan.distanceKm <= 0) {
            return false;
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            float left = dp(44);
            float right = getWidth() - dp(8);
            float x = event.getX();
            if (x >= left && x <= right && getWidth() > 0) {
                double km = (x - left) / (right - left) * plan.distanceKm;
                double cumulative = 0;
                for (int i = 0; i < plan.segments.size(); i++) {
                    cumulative += plan.segments.get(i).lengthKm;
                    if (km <= cumulative + 1e-9) {
                        selectedIndex = i;
                        invalidate();
                        if (listener != null) {
                            listener.onSegmentTap(i);
                        }
                        break;
                    }
                }
                return true;
            }
        }
        return true;
    }

    private float dp(float value) {
        return value * density;
    }

    private float sp(float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value,
                getResources().getDisplayMetrics());
    }

    private int getColor(int colorRes) {
        return getResources().getColor(colorRes, getContext().getTheme());
    }
}
