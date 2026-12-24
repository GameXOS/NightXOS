package org.nightx.launcher;
import org.junit.Test;
import static org.junit.Assert.*;
public class NightRecoverySettingsTest {
    @Test public void roundTrip() throws Exception {
        int[] v={5,0xff8678c9,150,1};
        assertArrayEquals(v,NightRecoverySettings.decode(NightRecoverySettings.encode(v)));
    }
    @Test public void invalidColumns() {
        assertThrows(org.json.JSONException.class,()->NightRecoverySettings.encode(new int[]{9,0,150,1}));
    }
    @Test public void invalidHeight() {
        assertThrows(org.json.JSONException.class,()->NightRecoverySettings.encode(new int[]{4,0,999,1}));
    }
    @Test public void unknownField() {
        assertThrows(org.json.JSONException.class,()->NightRecoverySettings.decode("{\"schema\":1,\"columns\":4,\"wall\":0,\"widget_height\":110,\"icon_style\":0,\"extra\":1}"));
    }
}
