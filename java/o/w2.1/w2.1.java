package o;

/** Click lambdas of the phone buttons with an action, chosen by a. Suggested name: HudAction. */
public final class w2 implements Runnable {
    public final int a;
    public final J2 b;
    public final Runnable c;

    // Keeps the phone buttons, the action and the case number.
    public w2(J2 hud, Runnable action, int which) {
        this.a = which;
        this.b = hud;
        this.c = action;
    }

    // 0 runs the action and keeps the viewer bar open; other closes the settings, then runs it if the
    // menu (MainActivity.a) exists.
    @Override
    public final void run() {
        switch (this.a) {
            case 0:
                this.c.run();
                this.b.f();
                return;
            default:
                this.b.j(false);
                if (this.b.a.a != null) {
                    this.c.run();
                }
        }
    }
}
