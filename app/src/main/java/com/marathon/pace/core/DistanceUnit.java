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

    public double minValue() {
        return MIN_KM / kmPerUnit;
    }

    public double maxValue() {
        return MAX_KM / kmPerUnit;
    }
}
