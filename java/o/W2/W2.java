package o;

// Shared lambda class: 4 shell actions with two strings. Suggested name: ShellTextAction.
public final class W2 implements Runnable {
    public final int a;
    public final J4 b;
    public final String c;
    public final String d;

    // Stores the values.
    public W2(J4 shell, String str, String str2, int n) {
        this.a = n;
        this.b = shell;
        this.c = str;
        this.d = str2;
    }

    // Runs the action that field a selects.
    public final void run() {
        switch (this.a) {
            case 0: {
                this.b.S2.put(this.c, 1.0f);
                this.b.l0(this.d);
                return;
            }
            case 1: {
                this.b.d1.z0(this.c);
                this.b.U6("Unblocked @" + this.d);
                this.b.R4(this.b.N3);
                return;
            }
            case 2: {
                this.b.S2.put(this.c, 1.0f);
                this.b.E4(this.d);
                return;
            }
            default: {
                s app = this.b.D3(this.c);
                if (app == null) {
                    this.b.U6("Install " + this.d + " to join");
                    return;
                }
                this.b.F4(app, false);
                return;
            }
        }
    }
}
