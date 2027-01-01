// FRAGMENT
// Starts the fade away of the loading cover: hold for holdMs, then fade for fadeMs. J3[34] is set to 1 at once.
// Suggested name: startCoverFade
public final void e8(long holdMs, long fadeMs) {
    this.i6 = false;
    this.f6 = holdMs;
    this.g6 = fadeMs;
    this.e6 = SystemClock.uptimeMillis();
    if (this.R4 == null || this.R4.length <= 34) {
        return;
    }
    float[] frameValues = (float[]) this.R4.clone();
    frameValues[34] = 1.0f;
    this.R4 = frameValues;
}
