package com.marathon.pace.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.marathon.pace.core.HistoryEntry;
import com.marathon.pace.core.HistoryList;
import com.marathon.pace.core.RacePlan;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.List;

/** SharedPreferences-backed state: current plan + history. */
public class AppStore {

    private static final String PREFS_NAME = "app_state";
    private static final String KEY_PLAN = "current_plan";
    private static final String KEY_HISTORY = "history";

    private final Context context;
    private final SharedPreferences prefs;
    private final HistoryList history = new HistoryList();

    public AppStore(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = this.context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        loadHistory();
    }

    private void loadHistory() {
        String raw = prefs.getString(KEY_HISTORY, null);
        if (raw == null || raw.isEmpty()) {
            return;
        }
        try {
            history.load(new JSONArray(raw));
        } catch (JSONException ignored) {
            history.clear();
        }
    }

    public RacePlan loadPlan() {
        String raw = prefs.getString(KEY_PLAN, null);
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        try {
            return RacePlan.fromJson(new JSONObject(raw));
        } catch (JSONException e) {
            return null;
        }
    }

    public void savePlan(RacePlan plan) {
        if (plan == null) {
            prefs.edit().remove(KEY_PLAN).apply();
            return;
        }
        prefs.edit().putString(KEY_PLAN, plan.toJson().toString()).apply();
    }

    public void clearPlan() {
        prefs.edit().remove(KEY_PLAN).apply();
    }

    public List<HistoryEntry> historyEntries() {
        return history.entries();
    }

    public int historySize() {
        return history.size();
    }

    public void addHistory(HistoryEntry entry) {
        history.add(entry);
        persistHistory();
    }

    public boolean deleteHistory(String id) {
        boolean removed = history.remove(id);
        if (removed) {
            persistHistory();
        }
        return removed;
    }

    private void persistHistory() {
        prefs.edit().putString(KEY_HISTORY, history.toJson().toString()).apply();
    }

    /** Clears history, current plan, and app cache; the app returns to a fresh-install state. */
    public void clearAll() {
        prefs.edit().clear().commit();
        history.clear();
        deleteChildren(context.getCacheDir());
        deleteChildren(context.getFilesDir());
    }

    private static void deleteChildren(File directory) {
        if (directory == null || !directory.exists()) {
            return;
        }
        File[] children = directory.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            deleteRecursively(child);
        }
    }

    private static void deleteRecursively(File file) {
        if (file == null) {
            return;
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }
}
