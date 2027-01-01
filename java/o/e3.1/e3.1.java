package o;

/**
 * Click action with a sound around another action. Suggested name: ClickWrapper. a=kind, b=menu, c=action.
 */
public final class e3 implements Runnable {
    public final int a;
    public final J4 b;
    public final Runnable c;

    // Stores the captured values.
    public e3(int kind, Runnable action, J4 menu) {
        this.a = kind;
        this.b = menu;
        this.c = action;
    }

    // Plays sv_select.ogg, runs the action and redraws panel 1 or the main panel N3; kinds 0 and 3 call static helpers. Suggested name: run.
    public final void run() {
        switch (this.a) {
            case 0:
                J4.Q(this.b, this.c);
                return;
            case 1: {
                J4 menu = this.b;
                menu.Y0.g("sv_select.ogg");
                this.c.run();
                menu.R4(1);
                return;
            }
            case 2: {
                J4 menu3 = this.b;
                menu3.Y0.g("sv_select.ogg");
                this.c.run();
                menu3.R4(menu3.N3);
                return;
            }
            case 3:
                J4.d(this.b, this.c);
                return;
            case 4: {
                J4 menu2 = this.b;
                menu2.Y0.g("sv_select.ogg");
                this.c.run();
                menu2.R4(menu2.N3);
                menu2.R4(1);
                return;
            }
            default: {
                J4 menu4 = this.b;
                Runnable runnable = this.c;
                menu4.Y0.g("sv_select.ogg");
                runnable.run();
                menu4.R4(menu4.N3);
                return;
            }
        }
    }
}
