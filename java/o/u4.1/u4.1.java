package o;

// Party and friend messages on the screen. The smali folder is o/u4.1; the class is o.u4.
public final class u4 implements Runnable {
    public final int a; // synthetic: which lambda
    public final w4 b;  // synthetic
    public final R4 c;  // synthetic: the other user

    public u4(w4 b, R4 c, int a) { // synthetic
        this.a = a;
        this.b = b;
        this.c = c;
    }

    // Plays a sound, sets the message J4.a4 and draws panel 1 and the windows again. (run)
    public final void run() {
        J4 shell = this.b.a;
        R4 user = this.c;
        switch (this.a) {
            case 0:
                shell.Y0.f(0.9f, "oculus_parties_join.ogg", false);
                shell.M7(); // method M7
                shell.a4 = o.a.i("@", user.b, " joined the Party");
                break;
            case 1:
                if (!shell.C7()) { // C7: Steam menu shows and nothing covers it
                    shell.Y0.f(0.72f, "oc_notif_toast.wav", true);
                }
                shell.a4 = o.a.i("@", user.b, " sent you a friend request");
                break;
            default:
                shell.e1 = user;
                shell.a4 = o.a.i("@", user.b, " invited you to a Party");
                break;
        }
        shell.R4(1);
        for (int n = 0; n < 3; n++) {
            shell.R4(J4.L9[n]);
        }
    }
}
