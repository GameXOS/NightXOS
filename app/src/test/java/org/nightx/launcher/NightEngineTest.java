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
}
