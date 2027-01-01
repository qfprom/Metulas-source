package o;

// Simple click actions of the menu, part 1. Panels: J4.p5 opens, J4.Z7 toggles, J4.R4 repaints, N3 = centre.
public final /* synthetic */ class c3 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ J4 b;

    // Stores menu and action.
    public /* synthetic */ c3(J4 menu, int action) {
        this.a = action;
        this.b = menu;
    }

    // Runs the action.
    @Override
    public final void run() {
        J4 menu = this.b;
        switch (this.a) {
            case 0: // store: search page (o9 = 4)
                menu.o9 = 4;
                menu.z9 = null;
                menu.y9 = "";
                menu.h2 = 0.0f;
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
            case 1: // store: reset all filters
                menu.t9 = 0;
                menu.u9 = 0;
                menu.v9 = 0;
                menu.w9 = 0;
                menu.x9 = 0;
                menu.h2 = 0.0f;
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
            case 2: // store: no open filter list
                menu.s9 = -1;
                menu.h2 = 0.0f;
                menu.R4(menu.N3);
                return;
            case 3: // store: one step back
                if (menu.z9 != null) {
                    menu.z9 = null;
                } else if (!menu.y9.isEmpty()) {
                    menu.y9 = "";
                    menu.V3.E("");
                    menu.V3.F("");
                } else if (menu.o9 == 4) {
                    menu.o9 = 0;
                }
                menu.h2 = 0.0f;
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
            case 4:
                menu.v5("store_search", null);
                return;
            case 5: // store: clear the search
                menu.y9 = "";
                menu.z9 = null;
                menu.V3.E("");
                menu.V3.F("");
                menu.h2 = 0.0f;
                menu.R4(menu.N3);
                return;
            case 6: // settings: back to the first page
                menu.W1 = -1;
                menu.X1 = 0;
                menu.l2 = 0.0f;
                menu.j8 = false;
                menu.e2 = null;
                menu.P5 = 0;
                menu.e8 = false;
                menu.f8 = false;
                menu.g8 = -1;
                if (menu.h5()) {
                    menu.H2 = 0.0f;
                }
                menu.R4(menu.N3);
                return;
            case 7: // start a new account, at most 4
                menu.p3();
                if (menu.Y7.size() >= 4) {
                    menu.Y0.g("ui_select_neg_m.ogg");
                    menu.U6("Maximum of 4 accounts on this headset");
                } else {
                    menu.h8 = "";
                    menu.i8 = (menu.Y7.size() * 5 + 3) % 32;
                    menu.e8 = true;
                    menu.Y0.g("sv_select.ogg");
                    menu.R4(menu.N3);
                }
                return;
            case 8:
                menu.a1.edit().putBoolean("acct_tip_dismissed", true).apply();
                menu.Y0.g("sfx_back.ogg");
                menu.R4(menu.N3);
                return;
            case 9:
                menu.e2 = null;
                menu.R4(menu.N3);
                return;
            case 10: // library with the search keyboard
                menu.p5(D4.a);
                menu.H3 = true;
                menu.v5("search", null);
                return;
            case 11: // people, tab 0
                menu.a7 = 0;
                menu.e7 = false;
                menu.g7 = false;
                menu.p5(D4.n);
                menu.R4(menu.N3);
                return;
            case 12: // people, tab 2
                menu.a7 = 2;
                menu.e7 = false;
                menu.g7 = false;
                menu.p5(D4.n);
                menu.R4(menu.N3);
                return;
            case 13: // people, tab 1
                menu.a7 = 1;
                menu.e7 = false;
                menu.g7 = false;
                menu.p5(D4.n);
                menu.R4(menu.N3);
                return;
            case 14:
                new Thread(new x3(menu, 24), "metulas-inside").start();
                return;
            case 15: // people, page e7
                menu.e7 = true;
                menu.g7 = false;
                menu.p5(D4.n);
                menu.R4(menu.N3);
                return;
            case 16:
                menu.Z7(D4.e);
                return;
            case 17:
                menu.c1("photo");
                return;
            case 18:
                menu.c1("record");
                return;
            case 19: // close the small panel of the dock
                menu.A = 0;
                menu.Y0.g("sfx_back.ogg");
                menu.R4(1);
                return;
            case 20:
                menu.N6("sounds", !menu.a1.getBoolean("sounds", true));
                return;
            case 21:
                NotifListener.c(menu.X0);
                menu.U6("Notifications cleared");
                menu.R4(1);
                menu.R4(menu.N3);
                return;
            case 22: // small panel 1 of the dock on or off
                menu.A = menu.A == 1 ? 0 : 1;
                menu.R4(1);
                return;
            case 23: // small panel 2 of the dock on or off
                menu.A = menu.A == 2 ? 0 : 2;
                menu.R4(1);
                return;
            case 24: // settings page 9
                menu.A = 0;
                menu.u = 9;
                menu.p5(D4.c);
                return;
            case 25:
                menu.f6();
                return;
            case 26: // settings button
                menu.A = 0;
                if (menu.E3(D4.c) >= 0 && menu.u != 9) {
                    menu.Z7(D4.c);
                } else {
                    if (menu.u == 0 || menu.u == 6 || menu.u == 9) {
                        menu.u = 1;
                    }
                    menu.p5(D4.c);
                }
                return;
            case 27:
                menu.Y0.g("v57_dock_click");
                menu.e7 = true;
                menu.g7 = false;
                menu.p5(D4.n);
                return;
            case 28:
                menu.Y0.g("v57_dock_click");
                menu.A = 0;
                menu.i5.C(false);
                return;
            default:
                menu.Y0.g("v57_dock_click");
                menu.A = 0;
                menu.i5.C(true);
                return;
        }
    }
}
