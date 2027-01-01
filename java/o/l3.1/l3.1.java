package o;

import android.graphics.RectF;

// Opens the options popup of an app at a place. Suggested name: AppOptionsAction.
// The class name is o.l3; the folder has the suffix .1 because Windows ignores the letter case.
public final class l3 implements Runnable {
    public final int a;
    public final J4 b;
    public final s c;
    public final RectF d;

    // Stores the values.
    public l3(J4 shell, s app, RectF rectF, int n) {
        this.a = n;
        this.b = shell;
        this.c = app;
        this.d = rectF;
    }

    // Runs the action that field a selects.
    public final void run() {
        switch (this.a) {
            case 0: {
                this.b.getClass();
                this.b.u2 = this.c.a;
                this.b.K3 = new RectF(this.d);
                this.b.R4(this.b.N3);
                return;
            }
            case 1: {
                this.b.getClass();
                this.b.u2 = this.c.a;
                this.b.K3 = new RectF(this.d.left - 360.0f, this.d.top, this.d.right, this.d.bottom);
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            default: {
                this.b.getClass();
                this.b.u2 = this.c.a;
                this.b.K3 = this.d;
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(this.b.N3);
                return;
            }
        }
    }
}
