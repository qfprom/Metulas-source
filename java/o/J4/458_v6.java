// FRAGMENT
// Advances the animation clock and refreshes the float array i4 at most every 0.025 s.
// Suggested name: updateFrameState
public final float[] v6(float deltaSeconds) {
    double d1 = this.k6 + (double) deltaSeconds;
    this.k6 = d1;
    if (d1 - this.l6 >= 0.025) {
        this.l6 = d1;
        g6(0);
        X5(0);
    }
    return this.i4;
}
