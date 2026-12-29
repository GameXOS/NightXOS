package org.nightx.launcher;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.junit.Assume.assumeTrue;
import org.json.JSONObject;
public class NightSetupLiveTest {
    @Test public void liveRefreshAndLogout() throws Exception {
        assumeTrue("Live test explicitly enabled", "1".equals(System.getenv("NIGHTID_LIVE")));
        String email=System.getenv("NIGHTID_TEST_EMAIL"), password=System.getenv("NIGHTID_TEST_PASSWORD");
        assertTrue("Dedicated test credentials required",email!=null&&!email.isEmpty()&&password!=null&&!password.isEmpty());
        JSONObject initial=NightCloudClient.authenticate(email,password,false);
        String access=initial.getString("access_token");
        try {
            String id=initial.getJSONObject("user").getString("id");
            JSONObject next=NightCloudClient.refresh(initial.getString("refresh_token"));
            access=next.getString("access_token");
            assertTrue("Account identity unchanged",id.equals(next.getJSONObject("user").getString("id")));
            JSONObject again=NightCloudClient.refresh(next.getString("refresh_token"));
            access=again.getString("access_token");
            assertTrue("Account identity unchanged after second refresh",id.equals(again.getJSONObject("user").getString("id")));
        } finally {NightCloudClient.logout(access);}
    }
}
