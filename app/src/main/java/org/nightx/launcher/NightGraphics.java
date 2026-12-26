package org.nightx.launcher;

import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.ConfigurationInfo;
import android.content.pm.FeatureInfo;
import android.content.pm.PackageManager;

/** Reports platform-advertised capabilities, not measured GPU performance. */
final class NightGraphics {
    private NightGraphics() {}

    static String reportedOpenGl(Context context) {
        try {
            ActivityManager manager = context.getSystemService(ActivityManager.class);
            ConfigurationInfo config = manager == null ? null : manager.getDeviceConfigurationInfo();
            return config == null || config.reqGlEsVersion <= 0 ? null : config.getGlEsVersion();
        } catch (RuntimeException unavailable) {
            return null;
        }
    }

    static String reportedVulkan(Context context) {
        try {
            FeatureInfo[] features = context.getPackageManager().getSystemAvailableFeatures();
            if (features == null) return null;
            for (FeatureInfo feature : features) {
                if (feature != null && PackageManager.FEATURE_VULKAN_HARDWARE_VERSION.equals(feature.name)) {
                    String version = decodeVulkanVersion(feature.version);
                    if (version != null) return version;
                }
            }
        } catch (RuntimeException unavailable) {
            return null;
        }
        return null;
    }

    /** Null means no valid version was advertised. */
    static String decodeVulkanVersion(int version) {
        int major = (version >>> 22) & 127;
        if (major == 0 || (version >>> 29) != 0) return null;
        return major + "." + ((version >>> 12) & 1023) + "." + (version & 4095);
    }
}
