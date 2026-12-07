package com.marathon.pace.core;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * A race plan: the original distance/target time (used only for the linear baseline),
 * the editable per-km paces, and the supply stops.
 */
public class RacePlan {

    public double distanceKm;
    public int targetSec;
    public double baselinePaceSec;
    /** Unit the distance was entered in; only affects display and sub-page defaults. */
    public DistanceUnit distanceUnit = DistanceUnit.KM;
    /** Pace display unit for the segment editor; KM or MILE. */
    public DistanceUnit paceUnit = DistanceUnit.KM;
    /** Unit used by supply positions; KM, METER or MILE. */
    public DistanceUnit supplyUnit = DistanceUnit.KM;
    public final List<Segment> segments = new ArrayList<>();
    public final List<SupplyPoint> supplies = new ArrayList<>();

    public static RacePlan generate(double distanceKm, int targetSec) {
        return generate(distanceKm, targetSec, DistanceUnit.KM);
    }

    public static RacePlan generate(double distanceKm, int targetSec, DistanceUnit unit) {
        DistanceUnit display = unit == null ? DistanceUnit.KM : unit;
        RacePlan plan = new RacePlan();
        plan.distanceKm = distanceKm;
        plan.targetSec = targetSec;
        plan.baselinePaceSec = targetSec / distanceKm;
        plan.distanceUnit = display;
        plan.paceUnit = display == DistanceUnit.MILE ? DistanceUnit.MILE : DistanceUnit.KM;
        plan.supplyUnit = display;
        int count = (int) Math.ceil(distanceKm - 1e-9);
        for (int i = 0; i < count; i++) {
            double length = Math.min(1.0, distanceKm - i);
            if (length <= 1e-9) {
                break;
            }
            plan.segments.add(new Segment(length, plan.baselinePaceSec));
        }
        return plan;
    }

    public double runSeconds() {
        double sum = 0;
        for (Segment segment : segments) {
            sum += segment.lengthKm * segment.paceSec;
        }
        return sum;
    }

    public int supplySeconds() {
        int sum = 0;
        for (SupplyPoint supply : supplies) {
            sum += supply.seconds;
        }
        return sum;
    }

    public int finalSeconds() {
        return PaceUtils.ceilEps(runSeconds() + supplySeconds());
    }

    public double averagePaceSec() {
        if (distanceKm <= 0) {
            return 0;
        }
        return finalSeconds() / distanceKm;
    }

    public int modifiedCount() {
        int count = 0;
        for (Segment segment : segments) {
            if (segment.isModified(baselinePaceSec)) {
                count++;
            }
        }
        return count;
    }

    public void resetToLinear() {
        for (Segment segment : segments) {
            segment.paceSec = baselinePaceSec;
        }
    }

    public void applyUniformPace(double paceSec) {
        for (Segment segment : segments) {
            segment.paceSec = paceSec;
        }
    }

    public void sortSupplies() {
        Collections.sort(supplies, new Comparator<SupplyPoint>() {
            @Override
            public int compare(SupplyPoint left, SupplyPoint right) {
                return Double.compare(left.km, right.km);
            }
        });
    }

    /** Removes supplies beyond the current distance; returns how many were removed. */
    public int removeOutOfRangeSupplies() {
        int removed = 0;
        for (int i = supplies.size() - 1; i >= 0; i--) {
            if (supplies.get(i).km > distanceKm + 1e-9) {
                supplies.remove(i);
                removed++;
            }
        }
        return removed;
    }

    public JSONObject toJson() {
        JSONObject object = new JSONObject();
        try {
            object.put("distanceKm", distanceKm);
            object.put("targetSec", targetSec);
            object.put("baselinePaceSec", baselinePaceSec);
            object.put("distanceUnit", distanceUnit.name());
            object.put("paceUnit", paceUnit.name());
            object.put("supplyUnit", supplyUnit.name());
            JSONArray segmentArray = new JSONArray();
            for (Segment segment : segments) {
                segmentArray.put(segment.toJson());
            }
            object.put("segments", segmentArray);
            JSONArray supplyArray = new JSONArray();
            for (SupplyPoint supply : supplies) {
                supplyArray.put(supply.toJson());
            }
            object.put("supplies", supplyArray);
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
        return object;
    }

    public static RacePlan fromJson(JSONObject object) {
        if (object == null) {
            return null;
        }
        double distance = object.optDouble("distanceKm", 0);
        int target = object.optInt("targetSec", 0);
        if (distance <= 0 || target <= 0) {
            return null;
        }
        RacePlan plan = new RacePlan();
        plan.distanceKm = distance;
        plan.targetSec = target;
        plan.baselinePaceSec = object.optDouble("baselinePaceSec", target / distance);
        if (plan.baselinePaceSec <= 0) {
            plan.baselinePaceSec = target / distance;
        }
        plan.distanceUnit = parseUnit(object.optString("distanceUnit", null), DistanceUnit.KM);
        plan.paceUnit = parseUnit(object.optString("paceUnit", null), plan.distanceUnit);
        if (plan.paceUnit == DistanceUnit.METER) {
            plan.paceUnit = DistanceUnit.KM;
        }
        plan.supplyUnit = parseUnit(object.optString("supplyUnit", null), plan.distanceUnit);
        JSONArray segmentArray = object.optJSONArray("segments");
        if (segmentArray != null) {
            for (int i = 0; i < segmentArray.length(); i++) {
                Segment segment = Segment.fromJson(segmentArray.optJSONObject(i));
                if (segment != null) {
                    plan.segments.add(segment);
                }
            }
        }
        if (plan.segments.isEmpty()) {
            RacePlan generated = generate(distance, target, plan.distanceUnit);
            generated.paceUnit = plan.paceUnit;
            generated.supplyUnit = plan.supplyUnit;
            return generated;
        }
        JSONArray supplyArray = object.optJSONArray("supplies");
        if (supplyArray != null) {
            for (int i = 0; i < supplyArray.length(); i++) {
                SupplyPoint supply = SupplyPoint.fromJson(supplyArray.optJSONObject(i));
                if (supply != null && supply.km <= distance + 1e-9) {
                    plan.supplies.add(supply);
                }
            }
        }
        plan.sortSupplies();
        return plan;
    }

    private static DistanceUnit parseUnit(String name, DistanceUnit fallback) {
        if (name != null) {
            for (DistanceUnit unit : DistanceUnit.values()) {
                if (unit.name().equals(name)) {
                    return unit;
                }
            }
        }
        return fallback;
    }
}
