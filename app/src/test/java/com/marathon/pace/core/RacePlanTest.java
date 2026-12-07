package com.marathon.pace.core;

import org.junit.Test;

import org.json.JSONObject;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class RacePlanTest {

    @Test
    public void generatesFullMarathonSegments() {
        RacePlan plan = RacePlan.generate(42.195, 12600);
        assertEquals(43, plan.segments.size());
        assertEquals(0.195, plan.segments.get(42).lengthKm, 1e-9);
        assertEquals(298.6145, plan.baselinePaceSec, 1e-3);
        assertEquals(0, plan.modifiedCount());

        double totalLength = 0;
        for (Segment segment : plan.segments) {
            totalLength += segment.lengthKm;
        }
        assertEquals(42.195, totalLength, 1e-9);

        // Untouched linear plan must round to exactly the target time.
        assertEquals(12600, plan.finalSeconds());
        assertEquals(12600, plan.runSeconds(), 1e-6);
    }

    @Test
    public void generatesHalfAndCustomSegments() {
        RacePlan half = RacePlan.generate(21.0975, 6300);
        assertEquals(22, half.segments.size());
        assertEquals(0.0975, half.segments.get(21).lengthKm, 1e-9);

        RacePlan custom = RacePlan.generate(5.5, 1800);
        assertEquals(6, custom.segments.size());
        assertEquals(0.5, custom.segments.get(5).lengthKm, 1e-9);
    }

    @Test
    public void addsSupplySeconds() {
        RacePlan plan = RacePlan.generate(42.195, 12600);
        plan.supplies.add(new SupplyPoint(10, 0, 20, ""));
        plan.supplies.add(new SupplyPoint(20, 2, 30, "gel"));
        assertEquals(50, plan.supplySeconds());
        assertEquals(12650, plan.finalSeconds());
    }

    @Test
    public void appliesEditedSegment() {
        RacePlan plan = RacePlan.generate(42.195, 12600);
        plan.segments.get(0).paceSec = 300;
        assertEquals(1, plan.modifiedCount());
        assertEquals(12602, plan.finalSeconds());

        plan.resetToLinear();
        assertEquals(0, plan.modifiedCount());
        assertEquals(12600, plan.finalSeconds());
    }

    @Test
    public void appliesUniformPace() {
        RacePlan plan = RacePlan.generate(10, 3600);
        plan.applyUniformPace(300);
        assertEquals(10, plan.modifiedCount());
        assertEquals(3000, plan.finalSeconds());
    }

    @Test
    public void uniformPaceAtBaselineKeepsTarget() {
        RacePlan plan = RacePlan.generate(42.195, 12600);
        plan.applyUniformPace(plan.baselinePaceSec);
        assertEquals(0, plan.modifiedCount());
        assertEquals(12600, plan.finalSeconds());
    }

    @Test
    public void quickPaceShiftIsExact() {
        RacePlan plan = RacePlan.generate(42.195, 12600);
        plan.segments.get(5).paceSec = plan.baselinePaceSec - 10;
        assertEquals(12590, plan.finalSeconds());
        plan.resetToLinear();
        plan.applyUniformPace(plan.baselinePaceSec - 10);
        assertEquals(12179, plan.finalSeconds());
    }

    @Test
    public void removesSuppliesOutsideNewDistance() {
        RacePlan plan = RacePlan.generate(42.195, 12600);
        plan.supplies.add(new SupplyPoint(5, 0, 10, ""));
        plan.supplies.add(new SupplyPoint(50, 0, 10, ""));
        assertEquals(1, plan.removeOutOfRangeSupplies());
        assertEquals(1, plan.supplies.size());
        assertEquals(5, plan.supplies.get(0).km, 1e-9);
    }

    @Test
    public void jsonRoundTrip() {
        RacePlan plan = RacePlan.generate(42.195, 12600, DistanceUnit.MILE);
        plan.segments.get(3).paceSec = 310;
        plan.supplies.add(new SupplyPoint(12.5, 2, 15, "能量胶"));
        plan.sortSupplies();

        JSONObject json = plan.toJson();
        RacePlan restored = RacePlan.fromJson(json);
        assertNotNull(restored);
        assertEquals(plan.distanceKm, restored.distanceKm, 1e-9);
        assertEquals(plan.targetSec, restored.targetSec);
        assertEquals(plan.baselinePaceSec, restored.baselinePaceSec, 1e-9);
        assertEquals(DistanceUnit.MILE, restored.distanceUnit);
        assertEquals(DistanceUnit.MILE, restored.paceUnit);
        assertEquals(DistanceUnit.MILE, restored.supplyUnit);
        assertEquals(plan.segments.size(), restored.segments.size());
        assertEquals(plan.segments.get(3).paceSec, restored.segments.get(3).paceSec, 1e-9);
        assertEquals(1, restored.supplies.size());
        assertEquals(12.5, restored.supplies.get(0).km, 1e-9);
        assertEquals(2, restored.supplies.get(0).typeIndex);
        assertEquals(15, restored.supplies.get(0).seconds);
        assertEquals("能量胶", restored.supplies.get(0).note);
        assertEquals(plan.finalSeconds(), restored.finalSeconds());
    }

    @Test
    public void generateStoresUnits() {
        RacePlan km = RacePlan.generate(10, 3600);
        assertEquals(DistanceUnit.KM, km.distanceUnit);
        assertEquals(DistanceUnit.KM, km.paceUnit);
        assertEquals(DistanceUnit.KM, km.supplyUnit);

        RacePlan mile = RacePlan.generate(42.195, 12600, DistanceUnit.MILE);
        assertEquals(DistanceUnit.MILE, mile.distanceUnit);
        assertEquals(DistanceUnit.MILE, mile.paceUnit);
        assertEquals(DistanceUnit.MILE, mile.supplyUnit);

        RacePlan meters = RacePlan.generate(5, 1800, DistanceUnit.METER);
        assertEquals(DistanceUnit.METER, meters.distanceUnit);
        assertEquals(DistanceUnit.KM, meters.paceUnit);
        assertEquals(DistanceUnit.METER, meters.supplyUnit);
    }

    @Test
    public void oldJsonDefaultsToKilometres() throws Exception {
        JSONObject json = new JSONObject();
        json.put("distanceKm", 10.0);
        json.put("targetSec", 3600);
        json.put("baselinePaceSec", 360.0);
        RacePlan restored = RacePlan.fromJson(json);
        assertNotNull(restored);
        assertEquals(DistanceUnit.KM, restored.distanceUnit);
        assertEquals(DistanceUnit.KM, restored.paceUnit);
        assertEquals(DistanceUnit.KM, restored.supplyUnit);
        assertEquals(10, restored.segments.size());
    }

    @Test
    public void rejectsBrokenJson() {
        assertNull(RacePlan.fromJson(null));
        assertNull(RacePlan.fromJson(new JSONObject()));
    }
}
