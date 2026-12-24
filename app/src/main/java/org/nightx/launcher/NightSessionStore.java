package org.nightx.launcher;
import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import java.security.KeyStore;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import java.io.*;
import java.nio.charset.StandardCharsets;
import android.util.AtomicFile;

final class NightSessionStore {
    private static final String ALIAS="NightID.session.v1";
    private final AtomicFile file;
    NightSessionStore(Context c){file=new AtomicFile(new File(c.getNoBackupFilesDir(),"nightid.session"));}
    private javax.crypto.SecretKey key() throws Exception {
        KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
        if(!ks.containsAlias(ALIAS)){
            KeyGenerator g=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
            g.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());g.generateKey();
        }
        return (javax.crypto.SecretKey)ks.getKey(ALIAS,null);
    }
    synchronized void save(String refresh) throws Exception {
        if(refresh==null||refresh.isEmpty()||refresh.length()>16384)throw new IOException("Invalid token");
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key());
        byte[] iv=c.getIV(),encrypted=c.doFinal(refresh.getBytes(StandardCharsets.UTF_8));
        if(iv.length!=12)throw new IOException("Invalid IV");
        FileOutputStream out=file.startWrite();
        try{out.write(iv);out.write(encrypted);file.finishWrite(out);}catch(Exception e){file.failWrite(out);throw e;}
    }
    synchronized String load() throws Exception {
        if(!file.getBaseFile().exists())return null;
        if(file.getBaseFile().length()>65536)throw new IOException("Invalid session");
        byte[] data=file.readFully();if(data.length<29)throw new IOException("Invalid session");
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,data,0,12));
        return new String(c.doFinal(data,12,data.length-12),StandardCharsets.UTF_8);
    }
    synchronized void clear(){file.delete();}
}
