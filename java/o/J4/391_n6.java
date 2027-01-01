// FRAGMENT
// Adds to the M4 accumulator, wakes the waiting thread and returns R4. Called from native code or the render thread.
// Suggested name: addFrameInput. UNSURE: the meaning of the values.
public final float[] n6(float delta, float value) {
    this.d5.e = value;
    synchronized (this.L4) {
        this.M4 = this.M4 + delta;
        this.L4.notifyAll();
    }
    return this.R4;
}
