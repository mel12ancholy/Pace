package com.marathon.pace.core;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class DistanceUnitTest {

    @Test
    public void convertsKilometres() {
        assertEquals(5.5, DistanceUnit.KM.toKm(5.5), 1e-9);
        assertEquals(5.5, DistanceUnit.KM.fromKm(5.5), 1e-9);
    }

    @Test
    public void convertsMetres() {
        assertEquals(5.5, DistanceUnit.METER.toKm(5500), 1e-9);
        assertEquals(5500, DistanceUnit.METER.fromKm(5.5), 1e-9);
        assertEquals(1000, DistanceUnit.METER.minValue(), 1e-9);
        assertEquals(42195, DistanceUnit.METER.maxValue(), 1e-9);
    }

    @Test
    public void convertsMiles() {
        assertEquals(42.195, DistanceUnit.MILE.toKm(26.218757), 1e-5);
        assertEquals(26.2188, DistanceUnit.MILE.fromKm(42.195), 1e-4);
        assertEquals(0.6214, DistanceUnit.MILE.minValue(), 1e-4);
        assertEquals(26.2188, DistanceUnit.MILE.maxValue(), 1e-4);
    }

    @Test
    public void roundTripsAcrossUnits() {
        double km = 21.0975;
        for (DistanceUnit unit : DistanceUnit.values()) {
            assertEquals(km, unit.toKm(unit.fromKm(km)), 1e-9);
        }
    }
}
