package o;

// Opens a page (o.D4), with or without the dock click sound. Suggested name: OpenPageAction.
public final class X2 implements Runnable {
    public final int a;
    public final J4 b;
    public final D4 c;

    // Stores the values.
    public X2(J4 shell, D4 page, int n) {
        this.a = n;
        this.b = shell;
        this.c = page;
    }

    // Runs the action that field a selects.
    public final void run() {
        switch (this.a) {
            case 0: {
                this.b.Y0.g("v57_dock_click");
                this.b.Z7(this.c);
                return;
            }
            default: {
                this.b.Z7(this.c);
                return;
            }
        }
    }
}
