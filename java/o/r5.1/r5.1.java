package o;

/** Watches the page of the SteamVR menu (v5) and starts it again when it stands still. */
public final class r5 implements Runnable {
    public final v5 a;
    public final int b;
    public final int c;
    public final int d;
    public final int e;
    public final long f;

    public r5(v5 page, int first, int second, int third, int step, long start) {
        this.a = page;
        this.b = first;
        this.c = second;
        this.d = third;
        this.e = step;
        this.f = start;
    }

    // Repair steps for the Steam page; only used by v5 (log tag "SteamUi").
    @Override
    public final void run() {
        // LEFT OUT: Steam
    }
}
