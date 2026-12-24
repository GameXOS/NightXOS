package org.nightx.launcher;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
final class NightSetupQueue {
    private static final ExecutorService QUEUE=Executors.newSingleThreadExecutor();
    static void execute(Runnable operation){QUEUE.execute(operation);}
}
