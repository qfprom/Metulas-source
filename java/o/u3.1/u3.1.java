package o;

// Opens a new browser tab, normal or private. Suggested name: NewTabAction.
// The class name is o.u3; the folder has the suffix .1 because Windows ignores the letter case.
public final class u3 implements Runnable {
    public final int a;
    public final J4 b;
    public final f0 c;
    public final boolean d;

    // Stores the values.
    public u3(J4 shell, f0 browser, boolean flag, int n) {
        this.a = n;
        this.b = shell;
        this.c = browser;
        this.d = flag;
    }

    // Runs the action that field a selects.
    public final void run() {
        switch (this.a) {
            case 0: {
                this.b.getClass();
                this.c.n(null, this.d);
                this.b.h9 = 0;
                this.b.R4(this.b.N3);
                return;
            }
            case 1: {
                this.b.getClass();
                this.c.n(null, this.d);
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            default: {
                this.b.getClass();
                this.c.n(null, !this.d);
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(this.b.N3);
                return;
            }
        }
    }
}
