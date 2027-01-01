package o;

import com.stormwiwormpi.metulas.MainActivity;

/** Two lambdas on MainActivity. a = case. */
public final class v2 implements Runnable {
    public final int a;
    public final MainActivity b;

    public v2(MainActivity activity, int which) {
        this.a = which;
        this.b = activity;
    }

    // Case 0: s(). Case 1: l().
    @Override
    public final void run() {
        if (this.a == 0) {
            this.b.s();
        } else {
            this.b.l();
        }
    }
}
