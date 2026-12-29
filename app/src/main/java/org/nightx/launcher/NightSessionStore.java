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
    private static final Object LOCK=new Object();
    private final AtomicFile file;
    NightSessionStore(Context c){file=new AtomicFile(new File(c.getNoBackupFilesDir(),"nightid.session"));}
    private javax.crypto.SecretKey key() throws Exception {
        KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
        if(!ks.containsAlias(ALIAS)){
            KeyGenerator g=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
            g.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());g.generateKey();
        }
        return (javax.crypto.SecretKey)ks.getKey(ALIAS,null);
    }
    void save(String refresh) throws Exception { synchronized(LOCK){
        if(refresh==null||refresh.isEmpty()||refresh.length()>16384)throw new IOException("Invalid token");
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key());
        byte[] iv=c.getIV(),encrypted=c.doFinal(refresh.getBytes(StandardCharsets.UTF_8));
        if(iv.length!=12)throw new IOException("Invalid IV");
        FileOutputStream out=file.startWrite();
        try{out.write(iv);out.write(encrypted);file.finishWrite(out);}catch(Exception e){file.failWrite(out);throw e;}
    }
    }
    String load() throws Exception { synchronized(LOCK){
        byte[] data;
        try(FileInputStream in=file.openRead(); ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buffer=new byte[4096]; int n;
            while((n=in.read(buffer))!=-1){if(out.size()+n>65536)throw new IOException("Invalid session");out.write(buffer,0,n);}
            data=out.toByteArray();
        }catch(FileNotFoundException e){return null;}
        if(data.length<29)throw new IOException("Invalid session");
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,data,0,12));
        return new String(c.doFinal(data,12,data.length-12),StandardCharsets.UTF_8);
    }
    }
    void clear(){synchronized(LOCK){file.delete();}}
}
