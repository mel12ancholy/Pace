package com.marathon.pace.core;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class PaceCalculatorTest {

    @Test
    public void computesFinishTimeRoundedUp() {
        // 3:40/km * 42.195 km = 9282.9 s -> 9283 s -> 2:34:43
        assertEquals(9283, PaceCalculator.finishTimeSeconds(220, 42.195));
        assertEquals("2:34:43", PaceUtils.formatTime(PaceCalculator.finishTimeSeconds(220, 42.195)));
        assertEquals(220, PaceCalculator.finishTimeSeconds(220, 1));
    }

    @Test
    public void computesDistance() {
        double distance = PaceCalculator.distanceKm(220, 12600);
        assertEquals(57.2727, distance, 1e-4);
        assertEquals("57.27", PaceUtils.formatKm2(distance));
    }

    @Test
    public void rejectsInvalidInput() {
        try {
            PaceCalculator.finishTimeSeconds(0, 42.195);
            fail();
        } catch (IllegalArgumentException expected) {
            // expected
        }
        try {
            PaceCalculator.distanceKm(220, 0);
            fail();
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
