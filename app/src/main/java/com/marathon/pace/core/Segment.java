package com.marathon.pace.core;

import org.json.JSONException;
import org.json.JSONObject;

/** One running segment: a full kilometre or the final partial kilometre. */
public class Segment {

    public final double lengthKm;
    public double paceSec;

    public Segment(double lengthKm, double paceSec) {
        this.lengthKm = lengthKm;
        this.paceSec = paceSec;
    }

    public boolean isModified(double baselinePaceSec) {
        return Math.abs(paceSec - baselinePaceSec) > 0.01;
    }

    public int displayPaceSec() {
        return (int) Math.round(paceSec);
    }

    public JSONObject toJson() {
        JSONObject object = new JSONObject();
        try {
            object.put("lenKm", lengthKm);
            object.put("paceSec", paceSec);
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
        return object;
    }

    public static Segment fromJson(JSONObject object) {
        if (object == null) {
            return null;
        }
        double length = object.optDouble("lenKm", 0);
        double pace = object.optDouble("paceSec", 0);
        if (length <= 0 || pace <= 0) {
            return null;
        }
        return new Segment(length, pace);
    }
}
