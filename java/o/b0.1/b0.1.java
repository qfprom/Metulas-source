package o;

// Decompiled from o/b0.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Progress of a download.
public final class b0 {
    public volatile String a;
    public volatile String b;
    public volatile long c; // done bytes
    public volatile long d; // all bytes
    public volatile boolean e;
    public volatile boolean f;

    // Progress from 0 to 1, or -1 if the size is unknown.
    public final float a() {
        if (this.d <= 0L) {
            return -1.0f;
        }
        return Math.max(0.0f, Math.min(1.0f, ((float)this.c / (float)this.d)));
    }
}
