package o;

// Steam web menu (v5) pointer tasks. Used only by the SteamVR menu; kept because it is complete. Suggested name: SteamPointerTask.
public final class n5 implements Runnable {
    public final int a;
    public final v5 b;
    public final int c;
    public final long d;

    // Constructor: stores the values.
    public n5(v5 web, int code, long time, int kind) {
        this.a = kind;
        this.b = web;
        this.c = code;
        this.d = time;
    }

    // 0: press with a fresh position. 1: release.
    public final void run() {
        switch (this.a) {
            case 0: { // press
                v5 thev5 = this.b;
                int n = this.c;
                long time = this.d;
                if (thev5.q == null) {
                    return;
                }
                thev5.s(thev5.y == null ? thev5.l : thev5.y);
                thev5.u(time, 1, n);
                break;
            }
            default: // release
                this.b.u(this.d, 2, this.c);
                break;
        }
    }
}
