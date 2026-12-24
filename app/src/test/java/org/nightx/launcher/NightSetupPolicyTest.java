package org.nightx.launcher;
import org.junit.Test;
import static org.junit.Assert.*;
public class NightSetupPolicyTest {
    @Test public void offlineRestoreDoesNotBlockNavigation(){assertTrue(NightSetupPolicy.canNavigate(true,true));}
    @Test public void accountOperationBlocksNavigation(){assertFalse(NightSetupPolicy.canNavigate(true,false));}
    @Test public void idleAllowsNavigation(){assertTrue(NightSetupPolicy.canNavigate(false,false));}
    @Test public void restoredStepIsBounded(){assertEquals(0,NightSetupPolicy.clampStep(-1));assertEquals(7,NightSetupPolicy.clampStep(99));for(int i=0;i<8;i++)assertEquals(i,NightSetupPolicy.clampStep(i));}
}
