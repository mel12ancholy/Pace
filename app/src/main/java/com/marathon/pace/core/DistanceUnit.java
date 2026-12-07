package com.marathon.pace.core;

/** Units accepted by the custom race-distance input. Distances are always stored in kilometres. */
public enum DistanceUnit {

    KM(1.0),
    METER(0.001),
    MILE(1.609344);

    public static final double MIN_KM = 1.0;
    public static final double MAX_KM = 42.195;

    private final double kmPerUnit;

    DistanceUnit(double kmPerUnit) {
        this.kmPerUnit = kmPerUnit;
    }

    public double toKm(double value) {
        return value * kmPerUnit;
    }

    public double fromKm(double km) {
        return km / kmPerUnit;
    }

    /** Converts a pace in seconds per kilometre to seconds per this unit. */
    public double paceToUnit(double secondsPerKm) {
        return secondsPerKm * kmPerUnit;
    }

    /** Converts a pace in seconds per this unit back to seconds per kilometre. */
    public double paceFromUnit(double secondsPerUnit) {
        return secondsPerUnit / kmPerUnit;
    }

    public double minValue() {
        return MIN_KM / kmPerUnit;
    }

    public double maxValue() {
        return MAX_KM / kmPerUnit;
    }

    /** Rounds kilometres to 0.1 m (four decimals). */
    public static double roundKm(double km) {
        return Math.round(km * 10000.0) / 10000.0;
    }

    /** Clamps values within 0.1 m of a bound, matching the four-decimal display. */
    public static double clampKm(double km, double min, double max) {
        if (km < min && km >= min - 1e-4) {
            return min;
        }
        if (km > max && km <= max + 1e-4) {
            return max;
        }
        return km;
    }
}
