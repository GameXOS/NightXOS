package org.nightx.launcher;

import java.io.InputStream;
import java.io.IOException;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

/** Read-only OTA verification. Never installs or writes system partitions. */
public final class NightOtaVerifier {
    private NightOtaVerifier() {}

    public static boolean verify(byte[] manifest, byte[] signature, byte[] trustedRawKey,
                                 InputStream image, String model, long installedVersion) {
        if (manifest == null || manifest.length > 65536 || signature == null ||
            signature.length != 64 || trustedRawKey == null || trustedRawKey.length != 32 ||
            image == null || model == null || installedVersion <= 0) return false;
        try {
            byte[] prefix = {0x30,0x2a,0x30,0x05,0x06,0x03,0x2b,0x65,0x70,0x03,0x21,0x00};
            byte[] encoded = new byte[44];
            System.arraycopy(prefix,0,encoded,0,12);
            System.arraycopy(trustedRawKey,0,encoded,12,32);
            Signature verifier = Signature.getInstance("Ed25519");
            verifier.initVerify(KeyFactory.getInstance("Ed25519")
                .generatePublic(new X509EncodedKeySpec(encoded)));
            verifier.update(manifest);
            if (!verifier.verify(signature)) return false;
            JSONObject data = new JSONObject(new String(manifest, StandardCharsets.UTF_8));
            Object version = data.get("version");
            if (!model.equals(data.get("model")) ||
                !(version instanceof Integer || version instanceof Long) ||
                ((Number)version).longValue() <= installedVersion) return false;
            String expected = data.getString("sha256");
            if (!expected.matches("[0-9a-f]{64}")) return false;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[65536];
            boolean hasImageBytes = false;
            int n;
            while ((n = image.read(buffer)) != -1) {
                if (n == 0) return false;
                hasImageBytes = true;
                digest.update(buffer,0,n);
            }
            if (!hasImageBytes) return false;
            byte[] hash = new byte[32];
            for (int i=0;i<32;i++) hash[i]=(byte)Integer.parseInt(expected.substring(i*2,i*2+2),16);
            return MessageDigest.isEqual(hash,digest.digest());
        } catch (GeneralSecurityException | IOException | org.json.JSONException | RuntimeException e) {
            return false;
        }
    }
}
