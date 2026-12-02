package com.marathon.pace.core;

import org.json.JSONException;
import org.json.JSONObject;

/** A supply station on the course. */
public class SupplyPoint {

    public double km;
    public int typeIndex;
    public int seconds;
    public String note;

    public SupplyPoint(double km, int typeIndex, int seconds, String note) {
        this.km = km;
        this.typeIndex = Math.max(0, typeIndex);
        this.seconds = Math.max(0, seconds);
        this.note = note == null ? "" : note;
    }

    public JSONObject toJson() {
        JSONObject object = new JSONObject();
        try {
            object.put("km", km);
            object.put("typeIndex", typeIndex);
            object.put("seconds", seconds);
            object.put("note", note);
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
        return object;
    }

    public static SupplyPoint fromJson(JSONObject object) {
        if (object == null) {
            return null;
        }
        double km = object.optDouble("km", -1);
        int type = object.optInt("typeIndex", 0);
        int seconds = object.optInt("seconds", 0);
        String note = object.optString("note", "");
        if (km < 0) {
            return null;
        }
        return new SupplyPoint(km, type, seconds, note);
    }
}
