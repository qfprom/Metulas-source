package o;

import com.stormwiwormpi.metulas.MainActivity;

// Window resize from the native layer. Suggested name: PanelResizeAction.
// The class name is o.x1; the folder has the suffix .1 because Windows ignores the letter case.
public final class x1 implements Runnable {
    public final MainActivity a;
    public final int b;
    public final int c;
    public final int d;

    // Stores the values.
    public x1(MainActivity mainActivity, int n, int n2, int n3) {
        this.a = mainActivity;
        this.b = n;
        this.c = n2;
        this.d = n3;
    }

    // Runs the action.
    public final void run() {
        J4 shell = this.a.a;
        shell.getClass();
        int n = J4.X6(this.b);
        if (n < 0) {
            return;
        }
        shell.g8();
        I4[] oI4s = shell.M3;
        oI4s[n].n = Math.max(900, Math.min(J4.I9[this.b], this.c));
        oI4s[n].o = Math.max(560, Math.min(J4.J9[this.b] - 160, this.d - 160));
        shell.u0(shell.O3);
        shell.R4(this.b);
    }
}
