package o;

import java.util.Collections;

// Click handlers that only need the shell, merged by R8. Suggested name: ShellClick2.
public final class O3 implements Runnable {
    public final int a;
    public final J4 b;

    // Constructor: stores the values.
    public O3(J4 shell, int kind) {
        this.a = kind;
        this.b = shell;
    }

    // a selects the handler.
    public final void run() {
        switch (this.a) {
            case 0: { // redraw window m4
                J4 j4 = this.b;
                j4.R4(j4.m4);
                break;
            }
            case 1: { // v17: Oculus Link hint
                J4 j42 = this.b;
                j42.Y0.g("sv_select.ogg");
                j42.U6("Connect a USB-C cable to your PC to start Oculus Link");
                break;
            }
            case 2: { // v17: change the Guardian mode
                J4 j43 = this.b;
                j43.Y0.g("sv_select.ogg");
                j43.i5.C("Roomscale".equals(j43.F9));
                break;
            }
            case 3: // v17: clear the Guardian
                this.b.c1("guardian_clear");
                break;
            case 4: { // v17: close the passthrough card (w)
                J4 j44 = this.b;
                j44.w = false;
                j44.Y0.g("sv_select.ogg");
                j44.R4(j44.N3);
                break;
            }
            case 5: { // v17: Wi-Fi settings (page 9)
                J4 j45 = this.b;
                j45.u = 9;
                j45.l2 = 0.0f;
                j45.Y0.g("sv_select.ogg");
                j45.R4(j45.N3);
                break;
            }
            case 6: { // close the profile editor
                J4 j46 = this.b;
                j46.b8 = false;
                j46.Y0.g("sfx_back.ogg");
                j46.R4(j46.N3);
                break;
            }
            case 7: { // redraw the active window
                J4 j47 = this.b;
                j47.R4(j47.N3);
                break;
            }
            case 8: { // save the profile
                J4 j48 = this.b;
                j48.b8 = false;
                j48.L7();
                j48.B6();
                j48.Y0.g("ui_success_01.ogg");
                j48.R4(j48.N3);
                j48.R4(1);
                break;
            }
            case 9: { // open the photo picker and load the photos
                J4 j49 = this.b;
                j49.j8 = true;
                j49.k8 = Collections.EMPTY_LIST;
                j49.R4(j49.N3);
                new Thread(new d4(j49, 3), "metulas-photos").start();
                break;
            }
            case 10: // use the default profile picture (J4.l)
                J4.l(this.b);
                break;
            case 11: // edit the display name
                this.b.v5("display_name", null);
                break;
            case 12: // edit the bio
                this.b.v5("bio", null);
                break;
            case 13:
                // LEFT OUT: Home 1.0 (settings, J4.E2)
                break;
            case 14:
                // LEFT OUT: Home 1.0 (settings, J4.E2)
                break;
            case 15:
                // LEFT OUT: Home 1.0 (settings, J4.E2)
                break;
            case 16:
                // LEFT OUT: Home 1.0 (settings, J4.E2)
                break;
            case 17:
                // LEFT OUT: Home 1.0 (settings, J4.E2)
                break;
            case 18: { // v17 library: sort menu on or off
                J4 j415 = this.b;
                j415.a2 = j415.a2 != 2 ? 2 : 0;
                j415.Y0.g("sv_select.ogg");
                j415.R4(j415.N3);
                break;
            }
            case 19: { // v17 library: filter menu on or off
                J4 j416 = this.b;
                j416.a2 = j416.a2 != 1 ? 1 : 0;
                j416.Y0.g("sv_select.ogg");
                j416.R4(j416.N3);
                break;
            }
            case 20: { // close the browser image
                J4 j417 = this.b;
                j417.C3 = null;
                j417.R4(j417.N3);
                break;
            }
            case 21: { // update check failed
                J4 j418 = this.b;
                j418.C6 = false;
                j418.J6 = "Couldn't reach GitHub \u2014 check Wi-Fi and tap Check Again";
                j418.R4(j418.N3);
                break;
            }
            case 22: { // browser window size 1.55 or 1
                J4 j419 = this.b;
                boolean flag = j419.j9;
                j419.j9 = !flag;
                j419.r6(j419.N3, flag ? 1.0f : 1.55f);
                j419.R4(j419.N3);
                break;
            }
            case 23: { // redraw the three windows
                J4 j420 = this.b;
                j420.getClass();
                int[] ints = J4.L9;
                for (int i = 0; i < 3; i++) {
                    j420.R4(ints[i]);
                }
                break;
            }
            case 24: { // close the file question
                J4 j421 = this.b;
                j421.U8 = null;
                j421.R4(j421.N3);
                break;
            }
            case 25: { // cancel the file question
                J4 j422 = this.b;
                j422.U8 = null;
                j422.Y0.g("sfx_back.ogg");
                j422.R4(j422.N3);
                break;
            }
            case 26: { // account page: clear f8
                J4 j423 = this.b;
                j423.f8 = false;
                j423.Y0.g("sv_select.ogg");
                j423.R4(j423.N3);
                break;
            }
            case 27: { // account page: clear the chosen account g8
                J4 j424 = this.b;
                j424.g8 = -1;
                j424.R4(j424.N3);
                break;
            }
            case 28: // name of a new account
                this.b.v5("new_account", null);
                break;
            default: { // cancel the new account
                J4 j425 = this.b;
                j425.e8 = false;
                j425.E0();
                j425.Y0.g("sfx_back.ogg");
                j425.R4(j425.N3);
                break;
            }
        }
    }
}
