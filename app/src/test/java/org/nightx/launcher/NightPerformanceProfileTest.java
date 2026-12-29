package org.nightx.launcher;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class NightPerformanceProfileTest {
    private static final float[] RATES = {120f, 60f, 90f, 60f};

    @Test public void selectsOnlySupportedRates() {
        assertEquals(60f, NightPerformanceProfile.ECO.preferredRate(RATES, 0, false), 0f);
        assertEquals(0f, NightPerformanceProfile.BALANCED.preferredRate(RATES, 0, false), 0f);
        assertEquals(90f, NightPerformanceProfile.ULTRA.preferredRate(RATES, 0, false), 0f);
        assertEquals(120f, NightPerformanceProfile.EXTREME.preferredRate(RATES, 0, false), 0f);
    }

    @Test public void defersForThermalAndBatteryConstraints() {
        for (NightPerformanceProfile profile : NightPerformanceProfile.values()) {
            for (int status : new int[]{-1, 2, 3, 4, 5, 6}) {
                assertEquals(0f, profile.preferredRate(RATES, status, false), 0f);
            }
            assertEquals(0f, profile.preferredRate(RATES, 0, true), 0f);
        }
    }

    @Test public void rejectsInvalidAndMissingRates() {
        for (NightPerformanceProfile profile : NightPerformanceProfile.values()) {
            assertEquals(0f, profile.preferredRate(null, 0, false), 0f);
            assertEquals(0f, profile.preferredRate(new float[0], 0, false), 0f);
            assertEquals(0f, profile.preferredRate(
                    new float[]{Float.NaN, Float.POSITIVE_INFINITY, -60f, 0f}, 0, false), 0f);
        }
        assertEquals(60f, NightPerformanceProfile.EXTREME.preferredRate(
                new float[]{Float.NaN, 60f}, 0, false), 0f);
        assertEquals(0f, NightPerformanceProfile.ULTRA.preferredRate(new float[]{120f}, 0, false), 0f);
    }

    @Test public void handlesStoredPreferences() {
        for (NightPerformanceProfile profile : NightPerformanceProfile.values()) {
            assertEquals(profile, NightPerformanceProfile.fromStored(profile.name()));
        }
        assertEquals(NightPerformanceProfile.BALANCED, NightPerformanceProfile.fromStored(null));
        assertEquals(NightPerformanceProfile.BALANCED, NightPerformanceProfile.fromStored("unknown"));
    }
}
