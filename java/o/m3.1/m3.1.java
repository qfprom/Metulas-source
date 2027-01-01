package o;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.File;

// Simple click actions of the menu, part 2 (see c3).
public final /* synthetic */ class m3 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ J4 b;

    // Stores menu and action.
    public /* synthetic */ m3(J4 menu, int action) {
        this.a = action;
        this.b = menu;
    }

    // Runs the action. c8 = account menu open, b8 and d8 = its two questions.
    @Override
    public final void run() {
        J4 menu = this.b;
        switch (this.a) {
            case 0:
                menu.v5("people_search", null);
                return;
            case 1:
                menu.e7 = true;
                menu.C7 = null;
                menu.R4(menu.N3);
                return;
            case 2: { // load the own profile picture again
                menu.M3();
                if (menu.a1.getBoolean("use_default_pfp", false)) {
                    menu.R4(1);
                } else {
                    File file = menu.V5();
                    if (file.exists()) {
                        Bitmap picture = BitmapFactory.decodeFile(file.getPath());
                        if (picture == null) {
                            return;
                        }
                        menu.p6 = picture;
                    }
                    menu.R4(1);
                }
                for (int n = 0; n < 3; n++) {
                    menu.R4(J4.L9[n]);
                }
                return;
            }
            case 3:
                if (menu.A7 != null) {
                    menu.g7 = true;
                    menu.R4(menu.N3);
                } else {
                    menu.v7("Open Party");
                }
                return;
            case 4:
                menu.C7 = null;
                menu.R4(menu.N3);
                return;
            case 5:
                menu.D7 = null;
                menu.R4(menu.N3);
                return;
            case 6:
                J4.E(menu);
                return;
            case 7:
                J4.F(menu);
                return;
            case 8: // settings page 7
                menu.c8 = false;
                menu.p5(D4.c);
                menu.W1 = 7;
                menu.X1 = 0;
                menu.R4(menu.N3);
                return;
            case 9:
                menu.c8 = false;
                menu.p5(D4.n);
                return;
            case 10:
                menu.c8 = false;
                menu.v5("name", null);
                return;
            case 11: // settings page 10
                menu.c8 = false;
                menu.p5(D4.c);
                menu.W1 = 10;
                menu.X1 = 0;
                menu.R4(menu.N3);
                return;
            case 12:
                menu.d8 = false;
                menu.p5(D4.c);
                menu.W1 = 7;
                menu.X1 = 0;
                menu.R4(menu.N3);
                return;
            case 13:
                menu.d8 = false;
                menu.Y0.g("sfx_back.ogg");
                menu.R4(menu.N3);
                return;
            case 14:
                menu.d8 = true;
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
            case 15:
                menu.c8 = false;
                menu.d8 = true;
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
            case 16:
                menu.r5();
                return;
            case 17:
                menu.c8 = false;
                menu.b8 = true;
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
            case 18:
                menu.c8 = false;
                menu.r5();
                return;
            case 19:
                menu.c8 = !menu.c8;
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
            case 20:
                menu.p5(D4.n);
                menu.R4(menu.N3);
                return;
            case 21: // keyboard settings: page 0, part 6
                menu.E0();
                menu.p5(D4.c);
                menu.W1 = 0;
                menu.X1 = 6;
                menu.l2 = 0.0f;
                menu.R4(menu.N3);
                return;
            case 22:
                menu.E0();
                return;
            case 23:
                menu.y7("keyboard");
                return;
            case 24:
                menu.L6(1);
                return;
            case 25:
                menu.L6(2);
                return;
            case 26:
                menu.L6(0);
                return;
            case 27:
                if (!menu.z4) {
                    menu.R4(menu.g9);
                }
                return;
            case 28: // takes a still picture of the room later (menu hidden) or now (menu shown)
                if (!menu.e5 || menu.j3 || menu.U2 != null || !z5.M(menu.X0)) {
                    return;
                }
                if (menu.G1 && menu.I1) {
                    if (z5.M(menu.X0) && z5.a == 0) { // the field z5.a
                        new Thread(new b1(menu.X0, 1), "metulas-still").start();
                    }
                } else {
                    menu.b3.removeCallbacks(menu.J4);
                    menu.b3.postDelayed(menu.J4, 4000L); // the field J4.J4
                }
                return;
            default:
                menu.L6(3);
                return;
        }
    }
}
