// FRAGMENT
// Strength (0 to 1) of a full-screen fade: 1 while i6 is set or during the hold time f6, then a squared fade of g6 ms.
// If i6 stays set for more than 1800 ms after h6, a fade of 260 ms starts. Suggested name: fadeAlpha. e6: start time.
public final float J0() {
    long now = SystemClock.uptimeMillis();
    if (!this.i6) {
        long start = this.e6;
        if (start <= 0L) {
            return 0.0f;
        }
        long elapsed = now - start;
        if (elapsed >= 0L) {
            if (elapsed < this.f6) {
                return 1.0f;
            }
            float progress = (float) (elapsed - this.f6) / (float) Math.max(1L, this.g6);
            if (!(progress >= 1.0f)) {
                float rest = 1.0f - progress;
                return rest * rest;
            }
            this.e6 = 0L;
            return 0.0f;
        }
        this.e6 = 0L;
        return 0.0f;
    }
    if (!this.e5 || this.h6 <= 0L || now - this.h6 <= 1800L) {
        return 1.0f;
    }
    this.i6 = false;
    this.e8(0L, 260L);
    return 1.0f;
}
