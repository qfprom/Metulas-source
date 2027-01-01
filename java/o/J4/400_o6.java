// FRAGMENT
// Puts one input sample (5 floats) in the queue N4, wakes the waiting thread and returns and clears Q4.
// Suggested name: queueInputSample.
public final int o6(int source, float x, float y, boolean pressed, float value) {
    synchronized (this.L4) {
        float[][] queue = this.N4;
        float[] sample = queue[Math.min(this.O4, queue.length - 1)];
        sample[0] = (float) source;
        sample[1] = x;
        sample[2] = y;
        sample[3] = pressed ? 1.0f : 0.0f;
        sample[4] = value;
        int count = this.O4;
        if (count < this.N4.length) {
            this.O4 = count + 1;
        }
        this.L4.notifyAll();
    }
    return this.Q4.getAndSet(0);
}
