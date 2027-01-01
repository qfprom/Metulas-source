package o;

/**
 * Result of a user name check. Suggested name: NameResult. a=menu, b=ok, c=error text, d=name, e=next action.
 */
public final class m4 implements Runnable {
    public final J4 a;
    public final boolean b;
    public final String c;
    public final String d;
    public final g0 e;

    // Stores the captured values.
    public m4(J4 menu, boolean ok, String error, String name, g0 next) {
        this.a = menu;
        this.b = ok;
        this.c = error;
        this.d = name;
        this.e = next;
    }

    // Shows the error, or runs the next action. Suggested name: run.
    public final void run() {
        J4 menu = this.a;
        if (!this.b) {
            menu.Y0.g("ui_select_neg_m.ogg");
            String message = this.c;
            if (message == null) {
                message = "Username @" + this.d + " is already taken";
            }
            menu.U6(message);
            menu.R4(menu.N3);
            return;
        }
        menu.getClass();
        this.e.run();
    }
}
