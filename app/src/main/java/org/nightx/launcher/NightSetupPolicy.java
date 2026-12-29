package org.nightx.launcher;
final class NightSetupPolicy {
    static boolean canNavigate(boolean busy, boolean restoring) {
        return !busy || restoring;
    }
    static int clampStep(int step) { return Math.max(0, Math.min(7, step)); }
}
