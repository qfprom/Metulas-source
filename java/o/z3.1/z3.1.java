package o;

// Click handlers for an app and a number. Suggested name: AppSlotClick.
public final class z3 implements Runnable {
    public final int a;
    public final J4 b;
    public final s c;
    public final int d;

    // Constructor: stores the values.
    public z3(J4 shell, s app, int slot, int kind) {
        this.a = kind;
        this.b = shell;
        this.c = app;
        this.d = slot;
    }

    // a selects the handler.
    public final void run() {
        switch (this.a) {
            case 0:
                // LEFT OUT: Rift (J4.L1, called from J4.D1)
                break;
            case 1: { // J4.N1: h4 without the flag
                J4 j42 = this.b;
                j42.w6 = null;
                j42.Y0.g("sv_select.ogg");
                j42.h4(this.c, this.d, false);
                j42.R4(j42.N3);
                break;
            }
            default: { // J4.N1: h4 with the flag
                J4 j43 = this.b;
                j43.w6 = null;
                j43.Y0.g("sv_select.ogg");
                j43.h4(this.c, this.d, true);
                j43.R4(j43.N3);
                break;
            }
        }
    }
}
