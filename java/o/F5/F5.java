package o;

import java.util.concurrent.LinkedBlockingDeque;

/**
 * Work queue that runs the newest job first. Suggested name: LifoQueue.
 */
public final class F5 extends LinkedBlockingDeque {

    // Puts the job at the front of the queue.
    public final boolean offer(Object job) {
        return this.offerFirst((Runnable) job);
    }
}
