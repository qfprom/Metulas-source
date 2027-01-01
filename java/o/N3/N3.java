package o;

// Click on the clock dial of the alarm picker (hour, then minute). Suggested name: ClockDialAction.
public final class N3 implements Runnable {
    public final J4 a;
    public final int b;
    public final boolean c;

    // Stores the values.
    public N3(int n, J4 shell, boolean flag) {
        this.a = shell;
        this.b = n;
        this.c = flag;
    }

    // Runs the action.
    public final void run() {
        int n = this.b;
        if (this.a.R5) {
            this.a.W5 = n * 5;
        } else {
            int n2 = 12;
            if (n == 0) {
                n = 12;
            }
            if (this.c) {
                this.a.V5 = n;
            } else {
                if (this.a.V5 < 12) {
                    n2 = n == 12 ? 0 : n;
                } else if (n != 12) {
                    n2 = n + 12;
                }
                this.a.V5 = n2;
            }
            this.a.R5 = true;
        }
        this.a.Y0.g("sv_select.ogg");
        this.a.R4(this.a.N3);
    }
}
