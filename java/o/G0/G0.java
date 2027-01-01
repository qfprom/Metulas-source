package o;

import java.io.File;

// Collected lambdas with one object and one flag.
public final class G0 implements Runnable {
    public final int a;    // synthetic: which lambda
    public final Object b; // synthetic
    public final boolean c; // synthetic

    public G0(Object b, boolean c, int a) { // synthetic
        this.a = a;
        this.b = b;
        this.c = c;
    }

    // Runs lambda a. (run)
    public final void run() {
        switch (this.a) {
            case 0: { // PC link: the "sound" switch; c is the old value
                T0 desk = (T0) this.b;
                desk.a.a1.edit().putBoolean("pclink_sound", !this.c).apply();
                J5 link = desk.c.t;
                if (link != null) {
                    link.f();
                }
                return;
            }
            case 1: { // desktop files: after a file operation opens the folder of T again, scrolled to the top
                boolean done = this.c;
                T0 desk = (T0) this.b;
                if (done) {
                    File folder = desk.T.getParentFile();
                    S0 window = desk.r("files");
                    if (window != null) {
                        window.e = 0.0f;
                    }
                    desk.y(folder);
                } else {
                    desk.getClass();
                }
                return;
            }
            default: {
                s1 dialogs = (s1) this.b;
                if (this.c) {
                    dialogs.k(false);
                } else {
                    dialogs.o(11);
                }
                return;
            }
        }
    }
}
