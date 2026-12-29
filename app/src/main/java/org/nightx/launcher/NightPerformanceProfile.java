package org.nightx.launcher;

/** Advisory display preferences only; never changes clocks or thermal policy. */
enum NightPerformanceProfile {
    ECO, BALANCED, ULTRA, EXTREME;

    static NightPerformanceProfile fromStored(String value) {
        if (value != null) {
            for (NightPerformanceProfile profile : values()) {
                if (profile.name().equals(value)) return profile;
            }
        }
        return BALANCED;
    }

    /** Returns a supported rate preference, or zero to defer to Android.
     * Thermal status follows PowerManager: 0 none, 1 light, 2 moderate.
     * Unknown thermal status and battery saver conservatively defer to Android.
     */
    float preferredRate(float[] supported, int thermalStatus, boolean powerSave) {
        if (supported == null || powerSave || thermalStatus < 0 || thermalStatus >= 2
                || this == BALANCED) return 0f;
        float lowest = Float.POSITIVE_INFINITY;
        float highest = 0f;
        float capped = 0f;
        for (float rate : supported) {
            if (!Float.isFinite(rate) || rate <= 0f) continue;
            lowest = Math.min(lowest, rate);
            highest = Math.max(highest, rate);
            if (rate <= 90f) capped = Math.max(capped, rate);
        }
        if (highest == 0f) return 0f;
        if (this == ECO) return lowest;
        if (this == ULTRA) return capped;
        return highest;
    }
}
