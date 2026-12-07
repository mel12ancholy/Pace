package com.marathon.pace.ui;

import android.content.Context;

import com.marathon.pace.R;
import com.marathon.pace.core.DistanceUnit;
import com.marathon.pace.core.PaceUtils;
import com.marathon.pace.core.RacePlan;

/** Shared unit labels, formatting and sub-page unit policy. */
final class UnitText {

    private UnitText() {
    }

    /** Labels are ordered exactly like {@link DistanceUnit#values()}: km, m, 英里. */
    static String label(Context context, DistanceUnit unit) {
        String[] labels = context.getResources().getStringArray(R.array.distance_units);
        int index = Math.max(0, Math.min(unit.ordinal(), labels.length - 1));
        return labels[index];
    }

    /** Formats a value that is already expressed in {@code unit}. */
    static String value(DistanceUnit unit, double valueInUnit) {
        if (unit == DistanceUnit.METER) {
            return String.valueOf(Math.round(valueInUnit));
        }
        return PaceUtils.formatKm(valueInUnit);
    }

    /** Converts kilometres into {@code unit} and formats it. */
    static String fromKm(DistanceUnit unit, double km) {
        return value(unit, unit.fromKm(km));
    }

    static String distance(Context context, double km, DistanceUnit unit) {
        return fromKm(unit, km) + " " + label(context, unit);
    }

    static String paceValue(double secondsPerKm, DistanceUnit unit) {
        return PaceUtils.formatPace(unit.paceToUnit(secondsPerKm));
    }

    static String pace(Context context, double secondsPerKm, DistanceUnit unit) {
        return paceValue(secondsPerKm, unit) + "/" + label(context, unit);
    }

    static int deltaSeconds(double deltaSecPerKm, DistanceUnit unit) {
        return (int) Math.round(unit.paceToUnit(deltaSecPerKm));
    }

    /** Only km/mile plans expose a pace-unit switch. */
    static boolean supportsPaceToggle(RacePlan plan) {
        return plan.distanceUnit == DistanceUnit.KM || plan.distanceUnit == DistanceUnit.MILE;
    }

    /** Default pace unit follows the race distance: mile plans start in miles. */
    static DistanceUnit defaultPaceUnit(RacePlan plan) {
        return plan.distanceUnit == DistanceUnit.MILE ? DistanceUnit.MILE : DistanceUnit.KM;
    }

    static DistanceUnit effectivePaceUnit(RacePlan plan) {
        if (plan.modifiedCount() > 0) {
            return plan.paceUnit == DistanceUnit.MILE ? DistanceUnit.MILE : DistanceUnit.KM;
        }
        return defaultPaceUnit(plan);
    }

    /** Only km/mile plans expose a supply-unit switch, and meter supplies have no toggle. */
    static boolean supportsSupplyToggle(RacePlan plan) {
        return (plan.distanceUnit == DistanceUnit.KM || plan.distanceUnit == DistanceUnit.MILE)
                && plan.supplyUnit != DistanceUnit.METER;
    }

    static DistanceUnit effectiveSupplyUnit(RacePlan plan) {
        if (!plan.supplies.isEmpty()) {
            return plan.supplyUnit;
        }
        return plan.distanceUnit;
    }
}
