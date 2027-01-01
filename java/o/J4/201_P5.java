// FRAGMENT
// Queues work for the menu thread and wakes it.
// Suggested name: postToMenuThread
public final void P5(Runnable action) {
    Object lock = this.L4;
    synchronized (lock) {
        this.P4.add(action);
        this.L4.notifyAll();
    }
}
