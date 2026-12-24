package org.nightx.launcher;

/** Read-only, platform-independent validation of memory telemetry. */
final class NightEngine {
    private NightEngine() {}

    /** Returns used memory percentage, or -1 when telemetry is invalid. */
    static int memoryUsedPercent(long totalBytes, long availableBytes) {
        if (totalBytes <= 0 || availableBytes < 0 || availableBytes > totalBytes) return -1;
        return (int) Math.round(100.0 * (totalBytes - availableBytes) / totalBytes);
    }
}
