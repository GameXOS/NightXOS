package org.nightx.launcher;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class NightOtaVerifierTest {
    @Test public void signedImageAndRejections() throws Exception {
        KeyPair pair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        byte[] encoded = pair.getPublic().getEncoded();
        byte[] key = Arrays.copyOfRange(encoded, encoded.length-32, encoded.length);
        byte[] image = "OTA fixture".getBytes(StandardCharsets.UTF_8);
        StringBuilder hash = new StringBuilder();
        for(byte b : MessageDigest.getInstance("SHA-256").digest(image))
            hash.append(String.format(java.util.Locale.ROOT,"%02x",b & 255));
        byte[] manifest = ("{\"model\":\"SM-A376B\",\"version\":21,\"sha256\":\""+hash+"\"}").getBytes(StandardCharsets.UTF_8);
        Signature signer = Signature.getInstance("Ed25519");
        signer.initSign(pair.getPrivate());
        signer.update(manifest);
        byte[] sig = signer.sign();
        assertTrue(check(manifest,sig,key,image,"SM-A376B",20));
        assertFalse(check(manifest,sig,key,image,"wrong",20));
        assertFalse(check(manifest,sig,key,image,"SM-A376B",21));
        assertFalse(check(manifest,sig,key,image,"SM-A376B",22));
        assertFalse(check(manifest,sig,key,new byte[]{1},"SM-A376B",20));
        byte[] badSig = sig.clone(); badSig[0] ^= 1;
        assertFalse(check(manifest,badSig,key,image,"SM-A376B",20));
        byte[] badManifest = manifest.clone(); badManifest[0] ^= 1;
        assertFalse(check(badManifest,sig,key,image,"SM-A376B",20));
        assertFalse(check(manifest,sig,new byte[31],image,"SM-A376B",20));
        assertFalse(check(null,sig,key,image,"SM-A376B",20));
        KeyPair other = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        byte[] otherEncoded = other.getPublic().getEncoded();
        assertFalse(check(manifest,sig,Arrays.copyOfRange(otherEncoded,otherEncoded.length-32,otherEncoded.length),image,"SM-A376B",20));
    }
    private boolean check(byte[] m,byte[] s,byte[] k,byte[] i,String model,long version) {
        return NightOtaVerifier.verify(m,s,k,new ByteArrayInputStream(i),model,version);
    }
}
