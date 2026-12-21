package org.nightx.launcher;
public class UpdatePolicyTest {
    public static void main(String[] args) {
        if (UpdatePolicy.version("nightlauncher-v3") != 3 ||
            UpdatePolicy.version("v3") != -1 ||
            UpdatePolicy.version("nightlauncher-v0") != -1 ||
            UpdatePolicy.version("nightlauncher-v9999999999") != -1 ||
            UpdatePolicy.version(null) != -1 ||
            !UpdatePolicy.validDigest("sha256:" + "a".repeat(64)) ||
            UpdatePolicy.validDigest("sha256:abc") ||
            UpdatePolicy.validDigest(null)) throw new AssertionError("Update policy");
    }
}
