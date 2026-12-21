package org.nightx.launcher;

final class UpdatePolicy {
    private UpdatePolicy() {}
    static int version(String tag) {
        if (tag == null || !tag.matches("nightlauncher-v[1-9][0-9]{0,9}")) return -1;
        try { return Integer.parseInt(tag.substring("nightlauncher-v".length())); }
        catch (NumberFormatException e) { return -1; }
    }
    static boolean validDigest(String digest) {
        return digest != null && digest.matches("sha256:[a-fA-F0-9]{64}");
    }
}
