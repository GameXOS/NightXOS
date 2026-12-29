package org.nightx.launcher;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
public class NightSetupQueueTest {
    @Test public void queuedRefreshReadsRotatedToken() throws Exception {
        AtomicReference<String> stored=new AtomicReference<>("initial");
        AtomicReference<String> observed=new AtomicReference<>();
        CountDownLatch entered=new CountDownLatch(1), release=new CountDownLatch(1), done=new CountDownLatch(1);
        NightSetupQueue.execute(()->{
            entered.countDown();
            try { if(release.await(5,TimeUnit.SECONDS))stored.set("rotated"); }
            catch(InterruptedException e){Thread.currentThread().interrupt();}
        });
        try {
            assertTrue(entered.await(5,TimeUnit.SECONDS));
            NightSetupQueue.execute(()->{observed.set(stored.get());done.countDown();});
            assertFalse(done.await(100,TimeUnit.MILLISECONDS));
        } finally {release.countDown();}
        assertTrue(done.await(5,TimeUnit.SECONDS));
        assertEquals("rotated",observed.get());
    }
    @Test public void failedOperationDoesNotBlockNext() throws Exception {
        CountDownLatch done=new CountDownLatch(1);
        AtomicBoolean failed=new AtomicBoolean();
        NightSetupQueue.execute(()->{try{throw new java.io.IOException("offline");}catch(java.io.IOException e){failed.set(true);}});
        NightSetupQueue.execute(done::countDown);
        assertTrue(done.await(5,TimeUnit.SECONDS));
        assertTrue(failed.get());
    }
}
