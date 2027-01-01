package o;

/** Actions on an app. a = case, b = J4, c = condition, d = app (s: a = package, b = label). */
public final class Y2 implements Runnable {
    public final int a;
    public final J4 b;
    public final boolean c;
    public final s d;

    public Y2(J4 app, boolean condition, s entry, int which) {
        this.a = which;
        this.b = app;
        this.c = condition;
        this.d = entry;
    }

    // Cases 0 and 3: click in the dock (0 with the v57 sound): page D4.g when c, else starts the app with F4.
    @Override
    public final void run() {
        J4 app = this.b;
        switch (this.a) {
            case 0:
                app.Y0.g("v57_dock_click");
                this.openApp();
                return;
            case 1:
                // Selection in the app list: J4.B6 = selected packages, c = is selected.
                if (this.c) {
                    app.B6.remove(this.d.a);
                } else {
                    app.B6.add(this.d.a);
                }
                app.Y0.g("sv_select.ogg");
                app.R4(app.N3);
                return;
            case 2:
                // Switch "run inside Metulas": c = is on. Off: f1.l stores "usual:<package>" = "owner|..."
                // and removes "keep:<package>". On: o3 case 26 on its own thread.
                app.Y0.g(this.c ? "steam_toggle_off" : "steam_toggle_on");
                if (this.c) {
                    f1.l(app.X0, this.d.a, "owner");
                    app.U6(this.d.b + " opens normally from now on, with its own saves.");
                    app.R4(app.N3);
                } else {
                    new Thread(new o3(app, this.d, 26), "metulas-inside").start();
                }
                return;
            default:
                this.openApp();
        }
    }

    // Shared by cases 0 and 3. (Not a separate method in the original.)
    private void openApp() {
        if (this.c) {
            this.b.Z7(D4.g);
        } else {
            this.b.F4(this.d, false);
        }
    }
}
