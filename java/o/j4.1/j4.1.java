package o;

/** Result of a long press (0.52 s) on the page of browser b, through Y and G3. c = picture address from Y, d and e = place. */
public final class j4 implements Runnable {
    public final J4 a;
    public final f0 b;
    public final String c;
    public final float d;
    public final float e;

    public j4(J4 app, f0 browser, String text, float x, float y) {
        this.a = app;
        this.b = browser;
        this.c = text;
        this.d = x;
        this.e = y;
    }

    // Only for the current browser J4.f9. J4.C3 = address of the pressed picture, z3 and A3 =
    // place (probably of its menu, UNSURE).
    @Override
    public final void run() {
        J4 app = this.a;
        if (app.f9 != this.b) {
            return;
        }
        app.C3 = this.c;
        app.z3 = this.d;
        float offset = app.C4() && app.R3(D4.l) ? app.X7() : 0.0f;
        app.A3 = this.e - offset;
        app.h9 = 0;
        app.Y0.g("sv_select.ogg");
        app.R4(app.g9 >= 0 ? app.g9 : app.N3);
    }
}
