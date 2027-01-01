package o;

// Messages about playing an app together. The smali folder is o/v4.1; the class is o.v4.
public final class v4 implements Runnable {
    public final int a;    // synthetic: which lambda
    public final w4 b;     // synthetic
    public final String c; // synthetic: case 0 package, otherwise the answer "missing" or "joined"
    public final R4 d;     // synthetic: the other user
    public final String e; // synthetic: name of the app

    public v4(w4 b, String c, R4 d, String e, int a) { // synthetic
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
        this.e = e;
    }

    // Plays a sound, sets the message J4.a4 and draws panel 1 and the windows again. (run)
    public final void run() {
        J4 shell = this.b.a;
        R4 user = this.d;
        String app = this.e;
        switch (this.a) {
            case 0: { // invitation; when the app is not here the other user gets the answer "missing"
                s entry = shell.D3(this.c); // class o.s
                if (entry != null && !entry.h) {
                    if (!shell.C7()) {
                        shell.Y0.f(0.85f, "oc_notif_toast.wav", true);
                    }
                    shell.a4 = "@" + user.b + " invited you to " + app;
                } else {
                    shell.Y0.f(0.7f, "ui_select_neg_m.ogg", true);
                    shell.a4 = "@" + user.b + " invited you to " + app + " (not installed)";
                    if (shell.d1 != null) {
                        shell.d1.i0(user, "missing", app);
                    }
                }
                break;
            }
            default: { // answer to an invitation
                this.b.getClass();
                if ("missing".equals(this.c)) {
                    shell.Y0.f(0.65f, "ui_select_neg_m.ogg", true);
                    shell.a4 = "@" + user.b + " doesn't have " + app + " installed";
                } else if ("joined".equals(this.c)) {
                    shell.Y0.f(0.75f, "ui_success_01.ogg", true);
                    shell.a4 = "@" + user.b + " joined " + app;
                }
                break;
            }
        }
        shell.R4(1);
        for (int n = 0; n < 3; n++) {
            shell.R4(J4.L9[n]);
        }
    }
}
