package org.nightx.launcher;

import org.junit.Test;
import static org.junit.Assert.*;

public class NightGraphicsTest {
    private static int version(int major, int minor, int patch) {
        return (major << 22) | (minor << 12) | patch;
    }

    @Test public void decodesReportedVersions() {
        assertEquals("1.0.0", NightGraphics.decodeVulkanVersion(version(1, 0, 0)));
        assertEquals("1.1.0", NightGraphics.decodeVulkanVersion(version(1, 1, 0)));
        assertEquals("1.3.275", NightGraphics.decodeVulkanVersion(version(1, 3, 275)));
        assertEquals("2.1023.4095", NightGraphics.decodeVulkanVersion(version(2, 1023, 4095)));
    }

    @Test public void rejectsMissingMajorAndUnsupportedVariants() {
        assertNull(NightGraphics.decodeVulkanVersion(0));
        assertNull(NightGraphics.decodeVulkanVersion(version(0, 3, 1)));
        assertNull(NightGraphics.decodeVulkanVersion((1 << 29) | version(1, 2, 0)));
        assertNull(NightGraphics.decodeVulkanVersion(-1));
    }
}
