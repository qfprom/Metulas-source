package o;

import android.util.Log;

// 0 = scan for Steam files, 1 = finish of that scan. Suggested name: SteamFilesAction.
// The class name is o.c5; the folder has the suffix .1 because Windows ignores the letter case.
public final class c5 implements Runnable {
    public final int a;
    public final e5 b;

    // Stores the values.
    public c5(e5 oe5, int n) {
        this.a = n;
        this.b = oe5;
    }

    // Runs the action that field a selects.
    public final void run() {
        switch (this.a) {
            case 0: {
                this.b.getClass();
                try {
                    this.b.d();
                } catch (Throwable ex) {
                    try {
                        Log.w("SteamFiles", "scan", ex);
                    } catch (Throwable ex2) {
                        this.b.g = false;
                        throw ex2;
                    }
                }
                this.b.g = false;
                return;
            }
            default: {
                this.b.b.U3.c();
                this.b.c.i = 0.0;
                return;
            }
        }
    }
}
