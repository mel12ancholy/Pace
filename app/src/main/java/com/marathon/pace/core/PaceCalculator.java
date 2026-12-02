package com.marathon.pace.core;

/** The two quick calculations. */
public final class PaceCalculator {

    private PaceCalculator() {
    }

    /** Finish time = pace * distance, rounded up to the next second. */
    public static int finishTimeSeconds(int paceSec, double distanceKm) {
        if (paceSec <= 0 || distanceKm <= 0) {
            throw new IllegalArgumentException("invalid_input");
        }
        return PaceUtils.ceilEps(paceSec * distanceKm);
    }

    /** Distance = time / pace. */
    public static double distanceKm(int paceSec, int timeSec) {
        if (paceSec <= 0 || timeSec <= 0) {
            throw new IllegalArgumentException("invalid_input");
        }
        return (double) timeSec / paceSec;
    }
}
