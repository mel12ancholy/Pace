package com.marathon.pace.ui;

import android.app.Activity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;

import com.marathon.pace.R;
import com.marathon.pace.core.HistoryEntry;
import com.marathon.pace.data.AppStore;

import java.util.List;

/** The history tab: view, delete, clear cache, about. */
public class HistorySection {

    private final Activity activity;
    private final AppStore store;
    private final SectionHost host;
    private final View root;

    private ListView listView;
    private TextView emptyView;
    private TextView countView;
    private TextView aboutView;
    private HistoryAdapter adapter;

    public HistorySection(Activity activity, View root, AppStore store, SectionHost host) {
        this.activity = activity;
        this.root = root;
        this.store = store;
        this.host = host;
        bind();
    }

    private void bind() {
        listView = root.findViewById(R.id.history_list);
        emptyView = root.findViewById(R.id.history_empty);
        countView = root.findViewById(R.id.history_count);
        aboutView = root.findViewById(R.id.about_link);

        adapter = new HistoryAdapter(activity);
        listView.setAdapter(adapter);
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                final HistoryEntry entry = (HistoryEntry) parent.getItemAtPosition(position);
                Dialogs.showHistoryDetail(activity, entry, new Runnable() {
                    @Override
                    public void run() {
                        if (store.deleteHistory(entry.id)) {
                            refresh();
                            host.onHistoryChanged();
                            UiUtils.toast(activity, activity.getString(R.string.history_delete_done));
                        }
                    }
                });
            }
        });

        root.findViewById(R.id.clear_cache_button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialogs.confirm(activity, R.string.history_clear_title, R.string.history_clear_message,
                        R.string.history_clear_positive, new Runnable() {
                            @Override
                            public void run() {
                                store.clearAll();
                                host.onDataCleared();
                            }
                        });
            }
        });

        aboutView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialogs.showAbout(activity, UiUtils.versionName(activity));
            }
        });
    }

    public void refresh() {
        List<HistoryEntry> entries = store.historyEntries();
        adapter.setEntries(entries);
        boolean isEmpty = entries.isEmpty();
        emptyView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        listView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        countView.setText(activity.getString(R.string.history_count, entries.size()));
        aboutView.setText(activity.getString(R.string.history_about_fmt, UiUtils.versionName(activity)));
    }
}
