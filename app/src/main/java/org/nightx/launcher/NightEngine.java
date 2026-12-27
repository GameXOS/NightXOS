package org.nightx.launcher;

/** Read-only, platform-independent validation of memory telemetry. */
final class NightEngine {
    private NightEngine() {}

    /** Returns used memory percentage, or -1 when telemetry is invalid. */
    static int memoryUsedPercent(long totalBytes, long availableBytes) {
        if (totalBytes <= 0 || availableBytes < 0 || availableBytes > totalBytes) return -1;
        return (int) Math.round(100.0 * (totalBytes - availableBytes) / totalBytes);
    }
    /** Process CPU percentage: 100 means one fully occupied core; NaN means unavailable. */
    static double processCpuPercent(long cpuBefore, long wallBefore, long cpuNow, long wallNow) {
        if (cpuBefore < 0 || wallBefore < 0 || cpuNow < cpuBefore || wallNow < wallBefore) return Double.NaN;
        long elapsed = wallNow - wallBefore;
        if (elapsed < 250) return Double.NaN;
        return 100.0 * (cpuNow - cpuBefore) / elapsed;
    }
}
