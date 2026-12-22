package org.nightx.launcher;
public class UpdatePolicyTest {
    public static void main(String[] args) throws java.io.IOException {
        if (UpdatePolicy.version("nightlauncher-v3") != 3 ||
            UpdatePolicy.version("v3") != -1 ||
            UpdatePolicy.version("nightlauncher-v0") != -1 ||
            UpdatePolicy.version("nightlauncher-v9999999999") != -1 ||
            UpdatePolicy.version(null) != -1 ||
            UpdatePolicy.version("nightlauncher-v01") != -1 ||
            UpdatePolicy.version("nightlauncher-v2147483648") != -1 ||
            UpdatePolicy.version("nightlauncher-v2147483647") != Integer.MAX_VALUE ||
            UpdatePolicy.version("nightlauncher-v10-extra") != -1 ||
            !UpdatePolicy.validDigest("sha256:" + "a".repeat(64)) ||
            UpdatePolicy.validDigest("sha256:abc") ||
            UpdatePolicy.validDigest(null)) throw new AssertionError("Update policy");
        String digest = "sha256:ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";
        byte[] abc = {97, 98, 99};
        if (!UpdatePolicy.verifyDigest(new java.io.ByteArrayInputStream(abc), digest)
            || UpdatePolicy.verifyDigest(new java.io.ByteArrayInputStream(new byte[]{97,98,100}), digest)
            || UpdatePolicy.verifyDigest(new java.io.ByteArrayInputStream(abc), "sha256:bad")
            || UpdatePolicy.verifyDigest(null, digest)
            || !UpdatePolicy.verifyDigest(new java.io.ByteArrayInputStream(new byte[0]),
                "sha256:e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"))
            throw new AssertionError("Payload integrity");
    }
}
