package com.marathon.pace.ui;

/** Stable colors for supply type markers and the chart legend. */
public final class SupplyPalette {

    private static final int[] COLORS = {
            0xFF2F80ED,
            0xFF0891B2,
            0xFFF2994A,
            0xFFD4A017,
            0xFF12A150,
            0xFF9333EA,
            0xFF6B7280,
            0xFFDC2626,
            0xFF9CA3AF
    };

    private SupplyPalette() {
    }

    public static int colorFor(int typeIndex) {
        int index = Math.abs(typeIndex) % COLORS.length;
        return COLORS[index];
    }
}
