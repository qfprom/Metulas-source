package o;

// Download progress of a game to the window. Suggested name: PostProgress.
public final class o4 implements Runnable {
    public final J4 a;
    public final V0 b;
    public final long c;

    // Constructor: stores the values.
    public o4(J4 shell, V0 download, long expectedBytes) {
        this.a = shell;
        this.b = download;
        this.c = expectedBytes;
    }

    // Posts bytes / total, at most 0.99; 0.5 if the total is unknown.
    public final void run() {
        J4 j4 = this.a;
        V0 v0 = this.b;
        long time = this.c;
        j4.getClass();
        if (v0.i > 0L) {
            time = v0.i;
        }
        j4.P5(new S2(j4, time <= 0L ? 0.5f : Math.min(0.99f, (float) v0.h / (float) time), 1));
    }
}
