package o;

import android.content.Intent;
import android.net.Uri;

// Shared lambda class: app commands of the web menu (close, uninstall, app settings, error count, other). Suggested name: WebMenuAppAction.
// The class name is o.h5; the folder has the suffix .1 because Windows ignores the letter case.
public final class h5 implements Runnable {
    public final int a;
    public final l5 b;
    public final String c;

    // Stores the values.
    public h5(l5 ol5, String str, int n) {
        this.a = n;
        this.b = ol5;
        this.c = str;
    }

    // Runs the action that field a selects.
    public final void run() {
        switch (this.a) {
            case 0: {
                J4 shell = this.b.b;
                s app = this.c == null ? null : shell.D3(this.c);
                if (app != null) {
                    shell.G0(app);
                }
                v5 ov5 = shell.d0;
                if (ov5 == null) {
                    return;
                }
                l5 ol5 = ov5.c;
                ol5.f.remove("running");
                ol5.i = 0.0;
                return;
            }
            case 1: {
                J4 shell2 = this.b.b;
                s app2 = this.c == null ? null : shell2.D3(this.c);
                if (app2 == null) {
                    shell2.getClass();
                    return;
                }
                shell2.h8(app2);
                return;
            }
            case 2: {
                J4 shell3 = this.b.b;
                shell3.getClass();
                if (this.c == null) {
                    return;
                }
                shell3.Z0.t(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:".concat(this.c))));
                return;
            }
            case 3: {
                this.b.g.merge(this.c, 1, new K4());
                this.b.b.P5(new D(this.b, 14));
                return;
            }
            default: {
                this.b.b.j7(this.c);
                return;
            }
        }
    }
}
