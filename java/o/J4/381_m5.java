// FRAGMENT
// Takes an RGBA picture of the view for a shared party screen: at most every 55 ms, or 24 ms in fast mode.
// Suggested name: onShareFrame
public final void m5(byte[] rgba, int width, int height) {
    T4 social = this.d1;
    if (social == null || !social.C || (!this.d1.M || rgba == null) || (width <= 0 || height <= 0)) {
        return;
    }
    int byteCount = width * height * 4;
    if (rgba.length < byteCount) {
        return;
    }
    long now = SystemClock.uptimeMillis();
    T4 social2 = this.d1;
    boolean fastMode = social2.M && social2.g0 && social2.n();
    if (now - this.x7 < (long) (fastMode ? 24 : 55) || !this.s7.compareAndSet(false, true)) {
        return;
    }
    this.x7 = now;
    byte[] buffer = this.t7;
    if (buffer == null || buffer.length != byteCount) {
        this.t7 = new byte[byteCount];
    }
    System.arraycopy(rgba, 0, this.t7, 0, byteCount);
    this.r7.execute(new b3(this, width, height, this.t7, fastMode));
}
