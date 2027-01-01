package o;

import java.util.concurrent.ThreadFactory;

// Thread factory of the screen decoder.
public final class M4 implements ThreadFactory {

    // Makes a daemon thread "metulas-scr-dec".
    public final Thread newThread(Runnable runnable) {
        Thread thread = new Thread(runnable, "metulas-scr-dec");
        thread.setDaemon(true);
        return thread;
    }
}
