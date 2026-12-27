package org.nightx.launcher;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class NightEngineTest {
    @Test public void rejectsInvalidTelemetry() {
        assertEquals(-1, NightEngine.memoryUsedPercent(0, 0));
        assertEquals(-1, NightEngine.memoryUsedPercent(-1, 0));
        assertEquals(-1, NightEngine.memoryUsedPercent(100, -1));
        assertEquals(-1, NightEngine.memoryUsedPercent(100, 101));
    }

    @Test public void handlesBoundariesAndRounding() {
        assertEquals(0, NightEngine.memoryUsedPercent(100, 100));
        assertEquals(100, NightEngine.memoryUsedPercent(100, 0));
        assertEquals(50, NightEngine.memoryUsedPercent(100, 50));
        assertEquals(67, NightEngine.memoryUsedPercent(3, 1));
        assertEquals(100, NightEngine.memoryUsedPercent(Long.MAX_VALUE, 0));
    }
    @Test public void processCpuAllowsMultipleCoresAndIdle() {
        assertEquals(0.0, NightEngine.processCpuPercent(100, 1000, 100, 1500), 0.0);
        assertEquals(50.0, NightEngine.processCpuPercent(100, 1000, 350, 1500), 0.0);
        assertEquals(200.0, NightEngine.processCpuPercent(100, 1000, 1100, 1500), 0.0);
    }

    @Test public void processCpuRejectsInvalidOrShortSamples() {
        org.junit.Assert.assertTrue(Double.isNaN(NightEngine.processCpuPercent(0, 0, 10, 249)));
        org.junit.Assert.assertTrue(Double.isNaN(NightEngine.processCpuPercent(10, 0, 9, 500)));
        org.junit.Assert.assertTrue(Double.isNaN(NightEngine.processCpuPercent(0, 500, 10, 0)));
        org.junit.Assert.assertTrue(Double.isNaN(NightEngine.processCpuPercent(-1, 0, 10, 500)));
        org.junit.Assert.assertTrue(Double.isNaN(NightEngine.processCpuPercent(0, -1, 10, 500)));
    }
}
