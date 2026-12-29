package org.nightx.launcher;
import java.io.*;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import org.json.*;

final class NightOtaRelease {
    private static final String API="https://api.github.com/repos/GameXOS/NightXOS/releases?per_page=20";
    static URL trustedUrl(String address) throws IOException {
        URL url=new URL(address);
        String host=url.getHost();
        if(!"https".equals(url.getProtocol()) || url.getUserInfo()!=null || !(url.getPort()==-1 || url.getPort()==443) || !("api.github.com".equals(host)||"github.com".equals(host)||"release-assets.githubusercontent.com".equals(host)||"objects.githubusercontent.com".equals(host))) throw new IOException("Untrusted URL");
        return url;
    }
    private static InputStream open(String address) throws IOException {
        for(int i=0;i<5;i++){
            URL url=trustedUrl(address);
            HttpsURLConnection c=(HttpsURLConnection)url.openConnection();
            c.setInstanceFollowRedirects(false);c.setConnectTimeout(15000);c.setReadTimeout(30000);
            c.setRequestProperty("User-Agent","NightXOS-OTA");
            int code=c.getResponseCode();
            if(code==301||code==302||code==303||code==307||code==308){
                String next=c.getHeaderField("Location");c.disconnect();
                if(next==null)throw new IOException("Missing redirect");
                address=new URL(url,next).toString();continue;
            }
            if(code!=200){c.disconnect();throw new IOException("HTTP "+code);}
            return new FilterInputStream(c.getInputStream()){public void close() throws IOException {try{super.close();}finally{c.disconnect();}}};
        }
        throw new IOException("Too many redirects");
    }
    private static byte[] read(String url,int limit)throws IOException{
        try(InputStream in=open(url);ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] b=new byte[8192];int n;
            while((n=in.read(b))!=-1){if(n==0||out.size()+n>limit)throw new IOException("Size limit");out.write(b,0,n);}
            return out.toByteArray();
        }
    }
    static String asset(JSONArray assets,String name)throws JSONException,IOException{
        String result=null;
        for(int i=0;i<assets.length();i++){
            JSONObject a=assets.getJSONObject(i);
            if(name.equals(a.getString("name"))){
                if(result!=null)throw new IOException("Duplicate asset");
                result=a.getString("browser_download_url");
            }
        }
        if(result==null||!result.startsWith("https://github.com/GameXOS/NightXOS/releases/download/"))throw new IOException("Missing asset");
        return result;
    }
    static long signedSize(JSONObject data)throws JSONException,IOException{
        Object value=data.get("size");
        if(!(value instanceof Integer || value instanceof Long))throw new IOException("Invalid size type");
        long size=((Number)value).longValue();
        if(size<=0 || size>8L*1024*1024*1024)throw new IOException("Invalid size");
        return size;
    }
    static File download(File dir,byte[] key,String model,long installed)throws Exception{
        JSONArray releases=new JSONArray(new String(read(API,2097152),java.nio.charset.StandardCharsets.UTF_8));
        for(int i=0;i<releases.length();i++){
            JSONObject release=releases.getJSONObject(i);
            if(release.getBoolean("draft"))continue;
            JSONArray assets=release.getJSONArray("assets");
            String m,s;
            try{m=asset(assets,"night-ota.json");s=asset(assets,"night-ota.sig");}catch(IOException e){continue;}
            byte[] manifest=read(m,65536),sig=read(s,64);
            if(key.length!=32||sig.length!=64)throw new IOException("Invalid key or signature");
            byte[] encoded=Arrays.copyOf(new byte[]{0x30,0x2a,0x30,0x05,0x06,0x03,0x2b,0x65,0x70,0x03,0x21,0},44);
            System.arraycopy(key,0,encoded,12,32);
            Signature v=Signature.getInstance("Ed25519");
            v.initVerify(KeyFactory.getInstance("Ed25519").generatePublic(new X509EncodedKeySpec(encoded)));
            v.update(manifest);if(!v.verify(sig))throw new IOException("Invalid manifest signature");
            JSONObject data=new JSONObject(new String(manifest,java.nio.charset.StandardCharsets.UTF_8));
            Object version=data.get("version");
            if(!model.equals(data.get("model"))||!(version instanceof Integer||version instanceof Long)||((Number)version).longValue()<=installed)continue;
            long size=signedSize(data);
            if(size<=0||size>8L*1024*1024*1024||size>dir.getUsableSpace()-64L*1024*1024)throw new IOException("Insufficient space or invalid size");
            String image=asset(assets,"night-system.img.gz");
            File tmp=File.createTempFile("night-ota-", ".part",dir);
            boolean ok=false;
            try{
                try(InputStream in=open(image);FileOutputStream out=new FileOutputStream(tmp)){
                    byte[] b=new byte[65536];long total=0;int n;
                    while((n=in.read(b))!=-1){total+=n;if(n==0||total>size)throw new IOException("Invalid image size");out.write(b,0,n);}
                    if(total!=size)throw new IOException("Incomplete image");
                }
                try(InputStream in=new FileInputStream(tmp)){if(!NightOtaVerifier.verify(manifest,sig,key,in,model,installed))throw new IOException("Image verification failed");}
                File target=new File(dir,"night-verified-"+((Number)version).longValue()+".img.gz");
                if(!tmp.renameTo(target))throw new IOException("Cannot save image");
                ok=true;return target;
            }finally{if(!ok)tmp.delete();}
        }
        return null;
    }
}
