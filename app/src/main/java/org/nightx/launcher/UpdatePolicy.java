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
    /** Verify bytes against a trusted expected digest; does not install anything. */
    static boolean verifyDigest(java.io.InputStream input, String expected) throws java.io.IOException {
        if (input == null || !validDigest(expected)) return false;
        final java.security.MessageDigest hash;
        try { hash = java.security.MessageDigest.getInstance("SHA-256"); }
        catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
        byte[] buffer = new byte[8192];
        int count;
        while ((count = input.read(buffer)) != -1) {
            if (count == 0) throw new java.io.IOException("Stream made no progress");
            hash.update(buffer, 0, count);
        }
        byte[] wanted = new byte[32];
        for (int i = 0; i < wanted.length; i++)
            wanted[i] = (byte) Integer.parseInt(expected.substring(7 + i * 2, 9 + i * 2), 16);
        return java.security.MessageDigest.isEqual(hash.digest(), wanted);
    }
}
