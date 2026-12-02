package com.marathon.pace.ui;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.marathon.pace.R;
import com.marathon.pace.core.HistoryEntry;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** List adapter for the history tab. */
public class HistoryAdapter extends BaseAdapter {

    private final Activity activity;
    private final List<HistoryEntry> entries = new ArrayList<>();
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("MM-dd HH:mm", Locale.CHINA);

    public HistoryAdapter(Activity activity) {
        this.activity = activity;
    }

    public void setEntries(List<HistoryEntry> newEntries) {
        entries.clear();
        if (newEntries != null) {
            entries.addAll(newEntries);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return entries.size();
    }

    @Override
    public Object getItem(int position) {
        return entries.get(position);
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
            view = activity.getLayoutInflater().inflate(R.layout.row_history, parent, false);
            holder = new Holder();
            holder.tag = view.findViewById(R.id.history_tag);
            holder.summary = view.findViewById(R.id.history_summary);
            holder.time = view.findViewById(R.id.history_time);
            view.setTag(holder);
        } else {
            holder = (Holder) view.getTag();
        }

        HistoryEntry entry = entries.get(position);
        if (HistoryEntry.TYPE_PLAN.equals(entry.type)) {
            holder.tag.setText(R.string.history_tag_plan);
            holder.tag.setBackgroundResource(R.drawable.bg_tag_plan);
            holder.tag.setTextColor(activity.getResources().getColor(R.color.primary, activity.getTheme()));
        } else if (HistoryEntry.TYPE_PACE_TO_TIME.equals(entry.type)) {
            holder.tag.setText(R.string.history_tag_time);
            holder.tag.setBackgroundResource(R.drawable.bg_tag_time);
            holder.tag.setTextColor(activity.getResources().getColor(R.color.blue, activity.getTheme()));
        } else {
            holder.tag.setText(R.string.history_tag_distance);
            holder.tag.setBackgroundResource(R.drawable.bg_tag_distance);
            holder.tag.setTextColor(activity.getResources().getColor(R.color.success, activity.getTheme()));
        }
        holder.summary.setText(entry.summary == null || entry.summary.isEmpty()
                ? activity.getString(R.string.history_unknown) : entry.summary);
        holder.time.setText(timeFormat.format(new Date(entry.createdAt)));
        return view;
    }

    private static class Holder {
        TextView tag;
        TextView summary;
        TextView time;
    }
}
