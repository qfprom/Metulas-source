package o;

import android.view.Window;
import android.view.WindowManager;

/** Brightness of the window. a = J4, b = automatic, c = brightness. */
public final class A3 implements Runnable {
    public final J4 a;
    public final boolean b;
    public final float c;

    public A3(J4 app, boolean automatic, float brightness) {
        this.a = app;
        this.b = automatic;
        this.c = brightness;
    }

    // Sets screenBrightness; -1 = the system decides.
    @Override
    public final void run() {
        try {
            Window window = this.a.X0.getWindow();
            if (window != null) {
                WindowManager.LayoutParams params = window.getAttributes();
                params.screenBrightness = this.b ? -1.0f : this.c;
                window.setAttributes(params);
            }
        } catch (Throwable ignored) {
        }
    }
}
