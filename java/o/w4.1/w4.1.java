package o;

/** Callback of the browser to the menu. Suggested name: BrowserCallback. */
public final class w4 {
    public final J4 a;

    // Keeps the menu.
    public w4(J4 menu) {
        this.a = menu;
    }

    // Sets J4.z4 and runs T2 case 2 on the menu thread. Suggested name: changed.
    public void a(boolean on) {
        this.a.z4 = on;
        this.a.P5(new T2(2, this.a, on));
    }
}
