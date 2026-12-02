package com.marathon.pace.core;

import org.junit.Test;

import org.json.JSONArray;
import org.json.JSONObject;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class HistoryListTest {

    private static JSONObject payload(String key, int value) {
        JSONObject object = new JSONObject();
        try {
            object.put(key, value);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        return object;
    }

    private static HistoryEntry entry(String type, long createdAt, String summary, JSONObject payload) {
        return new HistoryEntry(type, createdAt, summary, payload);
    }

    @Test
    public void deduplicatesSameTypeAndPayload() {
        HistoryList list = new HistoryList();
        list.add(entry(HistoryEntry.TYPE_PLAN, 1000, "first", payload("a", 1)));
        list.add(entry(HistoryEntry.TYPE_PACE_TO_TIME, 2000, "second", payload("b", 2)));
        assertEquals(2, list.size());

        list.add(entry(HistoryEntry.TYPE_PLAN, 3000, "replacement", payload("a", 1)));
        assertEquals(2, list.size());
        assertEquals("replacement", list.entries().get(0).summary);
    }

    @Test
    public void capsAtHundred() {
        HistoryList list = new HistoryList();
        for (int i = 0; i < 105; i++) {
            list.add(entry(HistoryEntry.TYPE_PACE_TO_DISTANCE, i, "e" + i, payload("i", i)));
        }
        assertEquals(HistoryList.MAX_ENTRIES, list.size());
    }

    @Test
    public void removesById() {
        HistoryList list = new HistoryList();
        HistoryEntry entry = entry(HistoryEntry.TYPE_PLAN, 1000, "first", payload("a", 1));
        list.add(entry);
        assertTrue(list.remove(entry.id));
        assertEquals(0, list.size());
    }

    @Test
    public void jsonRoundTripAndSort() {
        HistoryList list = new HistoryList();
        list.add(entry(HistoryEntry.TYPE_PLAN, 1000, "older", payload("a", 1)));
        list.add(entry(HistoryEntry.TYPE_PACE_TO_TIME, 2000, "newer", payload("b", 2)));

        JSONArray json = list.toJson();
        HistoryList restored = new HistoryList();
        restored.load(json);
        assertEquals(2, restored.size());
        assertEquals("newer", restored.entries().get(0).summary);
        assertNotNull(restored.entries().get(0).payload);
    }
}
