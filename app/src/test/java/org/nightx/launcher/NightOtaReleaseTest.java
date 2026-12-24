package org.nightx.launcher;
import org.junit.Test;
import static org.junit.Assert.*;
import org.json.*;
import java.io.IOException;
public class NightOtaReleaseTest {
 @Test public void urls() throws Exception {
  assertEquals("github.com",NightOtaRelease.trustedUrl("https://github.com/a").getHost());
  for(String u:new String[]{"http://github.com/a","https://github.com.evil.test/a","https://user@github.com/a","https://github.com:444/a"})
   assertThrows(IOException.class,()->NightOtaRelease.trustedUrl(u));
 }
 @Test public void sizes() throws Exception {
  assertEquals(1024L,NightOtaRelease.signedSize(new JSONObject().put("size",1024)));
  for(Object n:new Object[]{0,-1,1.5,"1024",9L*1024*1024*1024})
   assertThrows(IOException.class,()->NightOtaRelease.signedSize(new JSONObject().put("size",n)));
 }
 @Test public void assets() throws Exception {
  JSONObject a=new JSONObject().put("name","night-ota.json").put("browser_download_url","https://github.com/GameXOS/NightXOS/releases/download/v1/night-ota.json");
  assertEquals(a.getString("browser_download_url"),NightOtaRelease.asset(new JSONArray().put(a),"night-ota.json"));
  assertThrows(IOException.class,()->NightOtaRelease.asset(new JSONArray().put(a).put(a),"night-ota.json"));
  assertThrows(IOException.class,()->NightOtaRelease.asset(new JSONArray(),"night-ota.json"));
 }
}
