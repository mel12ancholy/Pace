package com.marathon.pace.core;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class PaceUtilsTest {

    private static void assertInvalidPace(String input) {
        try {
            PaceUtils.parsePaceSeconds(input);
            fail("expected invalid pace: " + input);
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    private static void assertInvalidTime(String input) {
        try {
            PaceUtils.parseTimeSeconds(input);
            fail("expected invalid time: " + input);
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    @Test
    public void parsesPace() {
        assertEquals(220, PaceUtils.parsePaceSeconds("3:40"));
        assertEquals(245, PaceUtils.parsePaceSeconds("4:05"));
        assertEquals(60, PaceUtils.parsePaceSeconds("1:00"));
        assertEquals(3600, PaceUtils.parsePaceSeconds("60:00"));
        assertEquals(184, PaceUtils.parsePaceSeconds("3:4"));
    }

    @Test
    public void rejectsInvalidPace() {
        assertInvalidPace("3:70");
        assertInvalidPace("abc");
        assertInvalidPace("");
        assertInvalidPace("3");
        assertInvalidPace("3:40:00");
        assertInvalidPace("0:59");
        assertInvalidPace("60:01");
    }

    @Test
    public void parsesTime() {
        assertEquals(12600, PaceUtils.parseTimeSeconds("3:30"));
        assertEquals(12600, PaceUtils.parseTimeSeconds("3:30:00"));
        assertEquals(12600, PaceUtils.parseTimeSeconds("03:30"));
        assertEquals(2730, PaceUtils.parseTimeSeconds("0:45:30"));
        assertEquals(86400, PaceUtils.parseTimeSeconds("24:00"));
    }

    @Test
    public void rejectsInvalidTime() {
        assertInvalidTime("25:00");
        assertInvalidTime("24:01");
        assertInvalidTime("3:75");
        assertInvalidTime("3:30:75");
        assertInvalidTime("0:00");
        assertInvalidTime("");
        assertInvalidTime("3");
    }

    @Test
    public void combinesWheelTime() {
        assertEquals(60, PaceUtils.combineTimeSeconds(0, 1, 0));
        assertEquals(12600, PaceUtils.combineTimeSeconds(3, 30, 0));
        assertEquals(39599, PaceUtils.combineTimeSeconds(10, 59, 59));

        assertInvalidWheelTime(0, 0, 59);
        assertInvalidWheelTime(11, 0, 0);
        assertInvalidWheelTime(3, 60, 0);
        assertInvalidWheelTime(3, 30, 60);
    }

    @Test
    public void combinesWheelPace() {
        assertEquals(60, PaceUtils.combinePaceSeconds(1, 0));
        assertEquals(220, PaceUtils.combinePaceSeconds(3, 40));
        assertEquals(1259, PaceUtils.combinePaceSeconds(20, 59));

        assertInvalidWheelPace(0, 59);
        assertInvalidWheelPace(21, 0);
        assertInvalidWheelPace(3, 60);
    }

    private static void assertInvalidWheelTime(int hours, int minutes, int seconds) {
        try {
            PaceUtils.combineTimeSeconds(hours, minutes, seconds);
            fail("expected invalid wheel time: " + hours + ":" + minutes + ":" + seconds);
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    private static void assertInvalidWheelPace(int minutes, int seconds) {
        try {
            PaceUtils.combinePaceSeconds(minutes, seconds);
            fail("expected invalid wheel pace: " + minutes + ":" + seconds);
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    @Test
    public void formatsPaceAndTime() {
        assertEquals("3:40", PaceUtils.formatPace(220));
        assertEquals("4:59", PaceUtils.formatPace(298.6));
        assertEquals("2:34:43", PaceUtils.formatTime(9283));
        assertEquals("3:30:00", PaceUtils.formatTime(12600));
    }

    @Test
    public void formatsDistance() {
        assertEquals("42.195", PaceUtils.formatKm(42.195));
        assertEquals("21.0975", PaceUtils.formatKm(21.0975));
        assertEquals("0.0975", PaceUtils.formatKm(0.0975));
        assertEquals("10", PaceUtils.formatKm(10.0));
        assertEquals("57.27", PaceUtils.formatKm2(57.2727));
    }

    @Test
    public void ceilsWithEpsilon() {
        assertEquals(9283, PaceUtils.ceilEps(9282.9));
        assertEquals(12600, PaceUtils.ceilEps(12600.0000001));
        assertEquals(0, PaceUtils.ceilEps(0));
    }

    @Test
    public void formatsDelta() {
        assertEquals("0:00", PaceUtils.formatDelta(0));
        assertEquals("+15s", PaceUtils.formatDelta(15));
        assertEquals("-1:05", PaceUtils.formatDelta(-65));
        assertEquals("+1:02:03", PaceUtils.formatDelta(3723));
    }
}
