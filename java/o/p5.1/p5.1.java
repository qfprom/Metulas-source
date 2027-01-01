package o;

// Sends a pointer release and a move out of the panel to the web menu. Suggested name: PointerLeaveAction.
// The class name is o.p5; the folder has the suffix .1 because Windows ignores the letter case.
public final class p5 implements Runnable {
    public final v5 a;
    public final boolean b;
    public final float c;
    public final float d;

    // Stores the values.
    public p5(v5 ov5, boolean flag, float f, float f2) {
        this.a = ov5;
        this.b = flag;
        this.c = f;
        this.d = f2;
    }

    // Runs the action.
    public final void run() {
        if (this.a.s == null) {
            return;
        }
        if (this.b && this.a.x) {
            this.a.r(3, this.c, this.d, false, 0.0f);
            this.a.x = false;
        }
        this.a.r(7, 3298.0f, 3523.0f, true, 0.0f);
    }
}
