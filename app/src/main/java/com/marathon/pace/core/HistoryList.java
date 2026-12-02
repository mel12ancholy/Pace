package com.marathon.pace.core;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Pure-Java history list with de-duplication and a hard cap. */
public class HistoryList {

    public static final int MAX_ENTRIES = 100;

    private final List<HistoryEntry> entries = new ArrayList<>();

    public void load(JSONArray array) {
        entries.clear();
        if (array == null) {
            return;
        }
        for (int i = 0; i < array.length(); i++) {
            HistoryEntry entry = HistoryEntry.fromJson(array.optJSONObject(i));
            if (entry != null) {
                entries.add(entry);
            }
        }
        Collections.sort(entries, new Comparator<HistoryEntry>() {
            @Override
            public int compare(HistoryEntry left, HistoryEntry right) {
                return Long.compare(right.createdAt, left.createdAt);
            }
        });
        trim();
    }

    public JSONArray toJson() {
        JSONArray array = new JSONArray();
        for (HistoryEntry entry : entries) {
            array.put(entry.toJson());
        }
        return array;
    }

    public List<HistoryEntry> entries() {
        return entries;
    }

    public void add(HistoryEntry entry) {
        if (entry == null) {
            return;
        }
        String payload = entry.payload.toString();
        for (int i = 0; i < entries.size(); i++) {
            HistoryEntry existing = entries.get(i);
            if (existing.type.equals(entry.type) && existing.payload.toString().equals(payload)) {
                entries.remove(i);
                break;
            }
        }
        entries.add(0, entry);
        trim();
    }

    public boolean remove(String id) {
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).id.equals(id)) {
                entries.remove(i);
                return true;
            }
        }
        return false;
    }

    public void clear() {
        entries.clear();
    }

    public int size() {
        return entries.size();
    }

    private void trim() {
        while (entries.size() > MAX_ENTRIES) {
            entries.remove(entries.size() - 1);
        }
    }
}
