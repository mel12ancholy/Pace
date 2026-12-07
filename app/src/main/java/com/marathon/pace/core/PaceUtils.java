package com.marathon.pace.core;

import java.util.Locale;

/**
 * Parsing/formatting helpers shared by the UI and the calculation model.
 * All public methods are free of Android dependencies so they can be unit tested on the JVM.
 */
public final class PaceUtils {

    public static final int MIN_PACE_SEC = 60;
    public static final int MAX_PACE_SEC = 3600;
    public static final int MAX_TIME_SEC = 24 * 3600;
    public static final int MIN_TIME_SEC = 60;

    public static final int WHEEL_MAX_HOURS = 10;
    public static final int WHEEL_MAX_PACE_MINUTES = 20;
    public static final int WHEEL_MAX_MINUTES = 59;
    public static final int WHEEL_MAX_SECONDS = 59;
    public static final int WHEEL_MAX_TIME_SEC = WHEEL_MAX_HOURS * 3600
            + WHEEL_MAX_MINUTES * 60 + WHEEL_MAX_SECONDS;
    public static final int WHEEL_MAX_PACE_SEC = WHEEL_MAX_PACE_MINUTES * 60 + WHEEL_MAX_SECONDS;

    private PaceUtils() {
    }

    /**
     * Parses a pace in "M:SS" (minutes may be 1-60). Returns seconds per kilometre.
     * Throws IllegalArgumentException("pace_format") or ("pace_range").
     */
    public static int parsePaceSeconds(String input) {
        if (input == null) {
            throw new IllegalArgumentException("pace_format");
        }
        String value = input.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("pace_format");
        }
        String[] parts = value.split(":", -1);
        if (parts.length != 2 || parts[0].isEmpty() || parts[1].isEmpty()) {
            throw new IllegalArgumentException("pace_format");
        }
        int minutes;
        int seconds;
        try {
            minutes = Integer.parseInt(parts[0]);
            seconds = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("pace_format");
        }
        if (minutes < 0 || seconds < 0 || seconds > 59) {
            throw new IllegalArgumentException("pace_format");
        }
        int total = minutes * 60 + seconds;
        if (total < MIN_PACE_SEC || total > MAX_PACE_SEC) {
            throw new IllegalArgumentException("pace_range");
        }
        return total;
    }

    /**
     * Parses a finish time in "H:MM" (hours:minutes) or "H:MM:SS".
     * Two components are always hours:minutes, so 0:45:30 is used for 45 minutes 30 seconds.
     * Throws IllegalArgumentException("time_format") or ("time_range").
     */
    public static int parseTimeSeconds(String input) {
        if (input == null) {
            throw new IllegalArgumentException("time_format");
        }
        String value = input.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("time_format");
        }
        String[] parts = value.split(":", -1);
        if (parts.length != 2 && parts.length != 3) {
            throw new IllegalArgumentException("time_format");
        }
        int hours;
        int minutes;
        int seconds = 0;
        try {
            hours = Integer.parseInt(parts[0]);
            minutes = Integer.parseInt(parts[1]);
            if (parts.length == 3) {
                seconds = Integer.parseInt(parts[2]);
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("time_format");
        }
        if (hours < 0 || hours > 24 || minutes < 0 || minutes > 59 || seconds < 0 || seconds > 59) {
            throw new IllegalArgumentException("time_format");
        }
        int total = hours * 3600 + minutes * 60 + seconds;
        if (hours == 24 && (minutes != 0 || seconds != 0)) {
            throw new IllegalArgumentException("time_range");
        }
        if (total < 60 || total > MAX_TIME_SEC) {
            throw new IllegalArgumentException("time_range");
        }
        return total;
    }

    /**
     * Combines wheel values into a finish time. Hours are limited to 0-10 and the total
     * must be at least one minute. Throws IllegalArgumentException("time_format"/"time_range").
     */
    public static int combineTimeSeconds(int hours, int minutes, int seconds) {
        if (hours < 0 || hours > WHEEL_MAX_HOURS
                || minutes < 0 || minutes > WHEEL_MAX_MINUTES
                || seconds < 0 || seconds > WHEEL_MAX_SECONDS) {
            throw new IllegalArgumentException("time_format");
        }
        int total = hours * 3600 + minutes * 60 + seconds;
        if (total < MIN_TIME_SEC) {
            throw new IllegalArgumentException("time_range");
        }
        return total;
    }

    /**
     * Combines wheel values into a pace. Minutes are limited to 0-20 and the total must be
     * between 1:00 and 20:59. Throws IllegalArgumentException("pace_format"/"pace_range").
     */
    public static int combinePaceSeconds(int minutes, int seconds) {
        if (minutes < 0 || minutes > WHEEL_MAX_PACE_MINUTES
                || seconds < 0 || seconds > WHEEL_MAX_SECONDS) {
            throw new IllegalArgumentException("pace_format");
        }
        int total = minutes * 60 + seconds;
        if (total < MIN_PACE_SEC) {
            throw new IllegalArgumentException("pace_range");
        }
        return total;
    }

    /** Rounds up to the next whole second, ignoring tiny floating point noise. */
    public static int ceilEps(double value) {
        if (value <= 0) {
            return 0;
        }
        return (int) Math.ceil(value - 1e-6);
    }

    public static String formatPace(double secondsPerKm) {
        int total = (int) Math.round(Math.max(0, secondsPerKm));
        return String.format(Locale.US, "%d:%02d", total / 60, total % 60);
    }

    public static String formatTime(int totalSeconds) {
        int total = Math.max(0, totalSeconds);
        return String.format(Locale.US, "%d:%02d:%02d", total / 3600, (total % 3600) / 60, total % 60);
    }

    /** Formats km with up to four decimals, trimming trailing zeros (42.195, 21.0975, 1). */
    public static String formatKm(double km) {
        if (Double.isNaN(km) || Double.isInfinite(km)) {
            return "0";
        }
        String text = String.format(Locale.US, "%.4f", km);
        text = text.replaceAll("0+$", "");
        if (text.endsWith(".")) {
            text = text.substring(0, text.length() - 1);
        }
        return text;
    }

    public static String formatKm2(double km) {
        if (Double.isNaN(km) || Double.isInfinite(km)) {
            return "0.00";
        }
        return String.format(Locale.US, "%.2f", km);
    }

    /** Short signed delta: 15s, 1:05, 1:02:03; zero becomes 0:00. */
    public static String formatDelta(int seconds) {
        if (seconds == 0) {
            return "0:00";
        }
        String sign = seconds > 0 ? "+" : "-";
        int abs = Math.abs(seconds);
        if (abs < 60) {
            return sign + abs + "s";
        }
        if (abs < 3600) {
            return String.format(Locale.US, "%s%d:%02d", sign, abs / 60, abs % 60);
        }
        return String.format(Locale.US, "%s%d:%02d:%02d", sign, abs / 3600, (abs % 3600) / 60, abs % 60);
    }
}
