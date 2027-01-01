package o;

import android.media.MediaPlayer;
import com.stormwiwormpi.metulas.MainActivity;

/** Button actions of the Guardian setup (s1), chosen by a. u(n) and o(n) go to a step. Suggested name: GuardianAction. */
public final class o1 implements Runnable {
    public final int a;
    public final s1 b;

    // Keeps the setup and the case number.
    public o1(s1 setup, int which) {
        this.a = which;
        this.b = setup;
    }

    // Runs the chosen action.
    @Override
    public final void run() {
        s1 setup = this.b;
        switch (this.a) {
            case 0:
                setup.e();
                return;
            case 1:
                setup.y = false;
                setup.u(8);
                return;
            case 2:
                setup.k(true);
                return;
            case 3:
                setup.k(false);
                return;
            case 4:
                setup.o(11);
                return;
            case 5:
                setup.y = false;
                setup.o(3);
                return;
            case 6:
                setup.y = false;
                setup.u(setup.r ? 3 : 1);
                return;
            case 7:
                setup.f(false);
                setup.a.T3();
                return;
            case 8:
                setup.o(4);
                return;
            case 9:
                setup.u(1);
                return;
            case 10:
                setup.a.Y0.g("sv_select.ogg");
                MainActivity.nativeGuardDo(3, 1.05f);
                return;
            case 11:
                setup.u(3);
                return;
            case 12:
                setup.u(4);
                return;
            case 13:
                setup.a.Y0.g("sv_select.ogg");
                if (setup.o) {
                    MainActivity.nativeGuardDo(1, 1.0f);
                    setup.A(true);
                    setup.f(true);
                } else {
                    setup.f(false);
                }
                return;
            case 14:
                setup.u(setup.d == 11 ? 8 : setup.d);
                return;
            case 15:
                setup.y("r_floor", 1.0f);
                setup.o(5);
                return;
            case 16:
                setup.o(12);
                return;
            case 17:
                setup.u(setup.r ? 4 : 2);
                return;
            case 18:
                setup.u(2);
                return;
            case 19:
                setup.a.Y0.g("sv_select.ogg");
                setup.c = 0;
                setup.B(null);
                if (setup.c == 1) {
                    setup.u(3);
                }
                return;
            case 20:
                setup.a.Y0.g("sv_select.ogg");
                MainActivity.nativeGuardDo(1, 1.0f);
                setup.A(true);
                return;
            case 21:
                setup.o(3);
                return;
            case 22:
                setup.o(5);
                return;
            case 23:
                s1.a(setup);
                return;
            case 24:
                setup.u(5);
                return;
            case 25:
                setup.y = false;
                setup.o(8);
                return;
            case 26:
                setup.o(10);
                return;
            case 27:
                setup.a.J1 = true;
                setup.o(11);
                return;
            default: {
                setup.s(false);
                setup.D();
                MediaPlayer voice = setup.v;
                if (voice != null) {
                    voice.release();
                    setup.v = null;
                }
            }
        }
    }
}
