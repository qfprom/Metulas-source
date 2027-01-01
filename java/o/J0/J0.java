package o;

import java.io.File;

// Click on a file row in the desktop file window. Suggested name: FileRowAction.
public final class J0 implements Runnable {
    public final T0 a;
    public final boolean b;
    public final boolean c;
    public final File d;

    // Stores the values.
    public J0(T0 desktop, boolean flag, boolean flag2, File file) {
        this.a = desktop;
        this.b = flag;
        this.c = flag2;
        this.d = file;
    }

    // Runs the action.
    public final void run() {
        this.a.a.Y0.g("sv_select.ogg");
        if (!this.b && !this.c) {
            this.a.U = this.d;
            this.a.X = false;
            this.a.Y = false;
        } else {
            this.a.A(this.d);
        }
        this.a.i();
    }
}
