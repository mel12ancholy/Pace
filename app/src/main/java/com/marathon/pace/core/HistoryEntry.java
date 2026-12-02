package com.marathon.pace.core;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.concurrent.atomic.AtomicInteger;

/** A locally stored calculation record. */
public class HistoryEntry {

    public static final String TYPE_PLAN = "PLAN";
    public static final String TYPE_PACE_TO_TIME = "PACE_TO_TIME";
    public static final String TYPE_PACE_TO_DISTANCE = "PACE_TO_DISTANCE";

    private static final AtomicInteger ID_SEQUENCE = new AtomicInteger(0);

    public String id;
    public String type;
    public long createdAt;
    public String summary;
    public JSONObject payload;

    public HistoryEntry(String type, long createdAt, String summary, JSONObject payload) {
        this.id = newId();
        this.type = type;
        this.createdAt = createdAt;
        this.summary = summary;
        this.payload = payload == null ? new JSONObject() : payload;
    }

    public static String newId() {
        return System.currentTimeMillis() + "-" + ID_SEQUENCE.incrementAndGet();
    }

    public JSONObject toJson() {
        JSONObject object = new JSONObject();
        try {
            object.put("id", id);
            object.put("type", type);
            object.put("createdAt", createdAt);
            object.put("summary", summary);
            object.put("payload", payload);
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
        return object;
    }

    public static HistoryEntry fromJson(JSONObject object) {
        if (object == null) {
            return null;
        }
        String type = object.optString("type", "");
        String summary = object.optString("summary", "");
        long createdAt = object.optLong("createdAt", 0);
        JSONObject payload = object.optJSONObject("payload");
        if (type.isEmpty() || payload == null) {
            return null;
        }
        HistoryEntry entry = new HistoryEntry(type, createdAt, summary, payload);
        String id = object.optString("id", "");
        if (!id.isEmpty()) {
            entry.id = id;
        }
        return entry;
    }
}
