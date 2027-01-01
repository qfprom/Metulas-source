package o;

import com.stormwiwormpi.metulas.NotifListener;

// Decompiled from o/e4.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Runnable for a person in the People menu.
public final class e4 implements Runnable {
    public final int a;
    public final J4 b;
    public final R4 c;

    // Keeps the values for run().
    public e4(J4 shell, R4 person, int n) {
        this.a = n;
        this.b = shell;
        this.c = person;
    }

    // 0: answer a call; 1: open the chat.
    public final void run() {
        switch (this.a) {
            case 0: {
                J4 shell2 = this.b;
                R4 person = this.c;
                shell2.q6();
                shell2.e1 = null;
                NotifListener.i(shell2.X0);
                shell2.Y0.f(0.9f, "oculus_parties_connected.ogg", false);
                shell2.A7 = person.b;
                shell2.f1 = person.a;
                shell2.j7 = false;
                shell2.f7 = false;
                shell2.d7 = 0;
                T4 social2 = shell2.d1;
                if (social2 != null) {
                    social2.t = 0;
                }
                shell2.M6(false);
                T4 social3 = shell2.d1;
                if (social3 != null) {
                    social3.a(person);
                }
                shell2.p5(D4.n);
                shell2.a7 = 0;
                shell2.g7 = true;
                shell2.R4(7);
                shell2.R4(shell2.N3);
                return;
            }
            default: { // 1
                J4 shell = this.b;
                shell.l7 = false;
                shell.a7 = 1;
                String text = this.c.a;
                shell.z7 = text;
                shell.h2 = 0.0f;
                T4 social = shell.d1;
                if (social != null) {
                    social.N(text);
                }
                shell.R4(shell.N3);
                return;
            }
        }
    }
}
