package com.marathon.pace.ui;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.marathon.pace.R;
import com.marathon.pace.core.DistanceUnit;
import com.marathon.pace.core.PaceUtils;
import com.marathon.pace.core.RacePlan;
import com.marathon.pace.core.Segment;

/** List adapter used by the per-km pace dialog. */
public class SegmentAdapter extends BaseAdapter {

    private final Activity activity;
    private final RacePlan plan;
    private DistanceUnit paceUnit;

    public SegmentAdapter(Activity activity, RacePlan plan, DistanceUnit paceUnit) {
        this.activity = activity;
        this.plan = plan;
        this.paceUnit = paceUnit;
    }

    public void setPaceUnit(DistanceUnit paceUnit) {
        this.paceUnit = paceUnit;
    }

    @Override
    public int getCount() {
        return plan.segments.size();
    }

    @Override
    public Object getItem(int position) {
        return plan.segments.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        Holder holder;
        if (view == null) {
            view = activity.getLayoutInflater().inflate(R.layout.row_segment, parent, false);
            holder = new Holder();
            holder.indicator = view.findViewById(R.id.segment_indicator);
            holder.name = view.findViewById(R.id.segment_name);
            holder.delta = view.findViewById(R.id.segment_delta);
            holder.pace = view.findViewById(R.id.segment_pace);
            view.setTag(holder);
        } else {
            holder = (Holder) view.getTag();
        }

        Segment segment = plan.segments.get(position);
        holder.name.setText(label(position, segment));
        holder.pace.setText(UnitText.paceValue(segment.paceSec, paceUnit));

        boolean modified = segment.isModified(plan.baselinePaceSec);
        int delta = UnitText.deltaSeconds(
                segment.displayPaceSec() - (int) Math.round(plan.baselinePaceSec), paceUnit);
        holder.indicator.setVisibility(modified ? View.VISIBLE : View.INVISIBLE);
        if (modified) {
            holder.delta.setTextColor(activity.getResources().getColor(R.color.primary, activity.getTheme()));
            if (delta >= 0) {
                holder.delta.setText(activity.getString(R.string.plan_segment_modified_plus, delta));
            } else {
                holder.delta.setText(activity.getString(R.string.plan_segment_modified_minus, -delta));
            }
        } else {
            holder.delta.setTextColor(activity.getResources().getColor(R.color.text_tertiary, activity.getTheme()));
            holder.delta.setText(R.string.plan_segment_baseline);
        }
        return view;
    }

    private String label(int position, Segment segment) {
        if (segment.lengthKm >= 0.9995) {
            return activity.getString(R.string.plan_segment_full, position + 1);
        }
        return activity.getString(R.string.plan_segment_partial, PaceUtils.formatKm(segment.lengthKm));
    }

    private static class Holder {
        View indicator;
        TextView name;
        TextView delta;
        TextView pace;
    }
}
