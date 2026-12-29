package org.nightx.launcher;
import org.json.*;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;
import java.io.*;
import java.nio.charset.StandardCharsets;

final class NightCloudClient {
    private static final String BASE="https://jsqjgejmmsvegnksyyaf.supabase.co";
    private static final String KEY="sb_publishable_8GJFlVcnJSPaPdMmkM0Kjg_k28gvRJl";
    static String request(String path,String method,JSONObject body,String token) throws Exception {
        HttpsURLConnection c=(HttpsURLConnection)new URL(BASE+path).openConnection();
        try {
            c.setInstanceFollowRedirects(false);c.setConnectTimeout(15000);c.setReadTimeout(15000);
            c.setRequestMethod(method);c.setRequestProperty("apikey",KEY);
            if(token!=null)c.setRequestProperty("Authorization","Bearer "+token);
            if(body!=null){
                c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");
                c.setRequestProperty("Prefer","resolution=merge-duplicates,return=minimal");
                try(OutputStream out=c.getOutputStream()){out.write(body.toString().getBytes(StandardCharsets.UTF_8));}
            }
            int code=c.getResponseCode();if(code<200||code>=300)throw new IOException("Request rejected");
            try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
                byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){if(out.size()+n>131072)throw new IOException("Response too large");out.write(b,0,n);}
                return new String(out.toByteArray(),StandardCharsets.UTF_8);
            }
        }finally{c.disconnect();}
    }
    static JSONObject authenticate(String email,String password,boolean signup) throws Exception {
        return new JSONObject(request(signup?"/auth/v1/signup":"/auth/v1/token?grant_type=password","POST",new JSONObject().put("email",email).put("password",password),null));
    }
    static JSONObject refresh(String refreshToken) throws Exception {
        return new JSONObject(request("/auth/v1/token?grant_type=refresh_token","POST",new JSONObject().put("refresh_token",refreshToken),null));
    }
    static void logout(String token) throws Exception {
        request("/auth/v1/logout?scope=local","POST",null,token);
    }
    static void save(String token,String uid,boolean tr,int theme) throws Exception {
        request("/rest/v1/night_setup_preferences?on_conflict=user_id","POST",new JSONObject().put("user_id",uid).put("language",tr?"tr":"en").put("theme",theme==1?"sapphire":"liquid_glass"),token);
    }
    static JSONObject load(String token) throws Exception {
        JSONArray rows=new JSONArray(request("/rest/v1/night_setup_preferences?select=theme,language","GET",null,token));
        return rows.length()==0?null:rows.getJSONObject(0);
    }
}
