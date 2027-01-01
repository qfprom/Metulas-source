package o;

import com.stormwiwormpi.metulas.NotifListener;

/**
 * Click actions of the menu without values, chosen by a. p5 opens a page, Z7 opens or closes it, v5 opens the
 * keyboard for a field, R4 redraws a panel (N3 = main panel). Suggested name: MenuAction.
 */
public final class f3 implements Runnable {
    public final int a;
    public final J4 b;

    // Keeps the menu and the case number.
    public f3(J4 menu, int which) {
        this.a = which;
        this.b = menu;
    }

    // Runs the chosen action.
    @Override
    public final void run() {
        J4 menu = this.b;
        switch (this.a) {
            case 0:
                menu.Z7(D4.k);
                return;
            case 1:
                menu.Z7(D4.o);
                return;
            case 2:
                if (menu.E3(D4.l) >= 0) {
                    menu.Z7(D4.l);
                } else {
                    menu.s5(null);
                }
                return;
            case 3:
                if (menu.e5 && !menu.j3) {
                    menu.Z0.q(30000L);
                }
                return;
            case 4:
                if (menu.E3(D4.i) >= 0) {
                    menu.Z7(D4.i);
                } else {
                    menu.B = -1;
                    menu.p5(D4.i);
                }
                return;
            case 5:
                menu.z9 = null;
                menu.p5(D4.o);
                return;
            case 6:
                menu.p5(D4.k);
                return;
            case 7:
                menu.p5(D4.a);
                return;
            case 8:
                NotifListener.c(menu.X0);
                menu.Y0.g("sfx_back.ogg");
                menu.R4(menu.N3);
                menu.R4(1);
                return;
            case 9:
                NotifListener.c(menu.X0);
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                menu.R4(1);
                return;
            case 10:
                NotifListener.c(menu.X0);
                menu.Y0.g("ui_disappear2");
                menu.R4(menu.N3);
                menu.R4(1);
                return;
            case 11:
                menu.p5(D4.n);
                menu.a7 = 0;
                menu.v5("people_search", null);
                menu.R4(menu.N3);
                return;
            case 12:
                menu.p5(D4.n);
                return;
            case 13:
                menu.y7("command");
                return;
            case 14:
                menu.U6("Casting starts from the headset's system menu or the Meta Horizon app.");
                return;
            case 15:
                menu.P7();
                return;
            case 16:
                menu.L3.setLength(0);
                menu.H3 = false;
                menu.E0();
                menu.R4(menu.N3);
                return;
            case 17:
                menu.v5("search", null);
                return;
            case 18:
                menu.H3 = !menu.H3;
                if (menu.H3) {
                    menu.v5("search", null);
                } else {
                    menu.L3.setLength(0);
                    menu.E0();
                }
                menu.R4(menu.N3);
                return;
            case 19:
                menu.a2 = menu.a2 == 1 ? 0 : 1;
                menu.u2 = null;
                menu.R4(menu.N3);
                return;
            case 20:
                menu.a2 = menu.a2 == 2 ? 0 : 2;
                menu.u2 = null;
                menu.R4(menu.N3);
                return;
            case 21:
                menu.k2 = 0.0f;
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
            case 22:
                menu.M7 = true;
                menu.N7 = false;
                menu.O7 = "";
                menu.P7 = "";
                menu.Q7 = "";
                menu.S7 = false;
                menu.p5(D4.c);
                menu.W1 = 7;
                menu.X1 = 0;
                menu.R4(menu.N3);
                return;
            case 23:
                menu.e7 = false;
                menu.R4(menu.N3);
                return;
            case 24:
                menu.v5("people_add", null);
                return;
            case 25:
                J4.f(menu);
                return;
            case 26:
                menu.v5("name", null);
                return;
            case 27:
                menu.q6();
                return;
            case 28:
                menu.p5(D4.c);
                menu.W1 = 7;
                menu.X1 = 0;
                menu.R4(menu.N3);
                menu.v5("setup_name", null);
                return;
            default:
                menu.B7 = "";
                menu.R4(menu.N3);
        }
    }
}
