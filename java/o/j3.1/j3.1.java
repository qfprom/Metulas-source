package o;

import android.os.SystemClock;
import android.view.KeyEvent;

// 0 = send Back to the windowed app, 1 = leave the window and start the app in full. Suggested name: WindowedAppAction.
// The class name is o.j3; the folder has the suffix .1 because Windows ignores the letter case.
public final class j3 implements Runnable {
    public final int a;
    public final J4 b;
    public final f c;

    // Stores the values.
    public j3(J4 shell, f of, int n) {
        this.a = n;
        this.b = shell;
        this.c = of;
    }

    // Runs the action that field a selects.
    public final void run() {
        switch (this.a) {
            case 0: {
                this.b.getClass();
                this.c.getClass();
                long uptimeMillis = SystemClock.uptimeMillis();
                for (int i = 0; i < 2; i++) {
                    KeyEvent keyEvent = new KeyEvent(uptimeMillis, uptimeMillis, i, 4, 0, 0, -1, 0, 0, 257);
                    ((U1) this.c.d).c(keyEvent);
                }
                this.b.Y0.g("sfx_back.ogg");
                return;
            }
            default: {
                this.b.getClass();
                s app = this.b.D3(this.c.b);
                if (this.b.l4 != null) {
                    this.b.l4.a();
                    this.b.l4 = null;
                }
                this.b.p5(D4.a);
                if (app == null) {
                    return;
                }
                this.b.b3.postDelayed(new o3(this.b, app, 17), 350L);
                return;
            }
        }
    }
}
