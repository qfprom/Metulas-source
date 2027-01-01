package o;

import android.os.Build;
import com.stormwiwormpi.metulas.MainActivity;
import com.stormwiwormpi.metulas.WindowLink;

// Click handlers and tasks of the phone pad J2. Suggested name: PhonePadClick.
public final class n2 implements Runnable {
    public final int a;
    public final J2 b;

    // Constructor: stores the values.
    public n2(J2 pad, int kind) {
        this.a = kind;
        this.b = pad;
    }

    // a selects the handler.
    public final void run() {
        switch (this.a) {
            case 0: // open the panel
                this.b.j(true);
                break;
            case 1: { // hide the buttons (MainActivity.l)
                J2 j2 = this.b;
                j2.a.l = true;
                j2.j(false);
                j2.m();
                break;
            }
            case 2: { // show the buttons
                J2 j22 = this.b;
                j22.a.l = false;
                j22.m();
                break;
            }
            case 3: { // hint to hold the hands up
                J2 j23 = this.b;
                if (!j23.a.f || j23.z.a || j23.z.b) {
                    return;
                }
                j23.r.setText(j23.a.q ? "Hold your hands up to the selfie camera" : "Hold your hands out behind the phone, where the back camera can see them");
                J2.e(j23.r, true);
                break;
            }
            case 4: // close the panel
                this.b.j(false);
                break;
            case 5: // hide the hint
                J2.e(this.b.r, false);
                break;
            case 6: { // app windows on or off
                MainActivity mainActivity = this.b.a;
                if (mainActivity.U == null) {
                    mainActivity.U = new f6(mainActivity);
                }
                f6 thef6 = mainActivity.U;
                if (thef6.b.getBoolean("app_windows", true) && WindowLink.f()) {
                    thef6.b.edit().putBoolean("app_windows", false).apply();
                    thef6.l("Apps open full screen again");
                    thef6.a.m();
                    return;
                }
                thef6.b.edit().putBoolean("app_windows", true).apply();
                String text;
                if (!WindowLink.f()) {
                    if (Build.VERSION.SDK_INT >= 30) {
                        if (thef6.h) {
                            return;
                        }
                        thef6.h = true;
                        new Thread(new b6(thef6, 2), "metulas-windows").start();
                        return;
                    }
                    text = "App windows need Android 11 or newer";
                } else {
                    thef6.a.m();
                    text = "Apps now open in Metulas windows";
                }
                thef6.l(text);
                break;
            }
            case 7: { // post q3 kind 3
                J4 j4 = this.b.a.a;
                j4.getClass();
                j4.P5(new q3(j4, 3));
                break;
            }
            case 8: { // hide g
                J2 j24 = this.b;
                if (!j24.a.e || j24.A) {
                    return;
                }
                J2.e(j24.g, false);
                break;
            }
            case 9: { // post f3 kind 15
                J4 j42 = this.b.a.a;
                j42.getClass();
                j42.P5(new f3(j42, 15));
                break;
            }
            case 10: // remove w after its animation
                this.b.w.setVisibility(8);
                break;
            case 11: { // post z0 kind 26
                J4 j43 = this.b.a.a;
                j43.getClass();
                j43.P5(new z0(j43, 26));
                break;
            }
            case 12: { // post U2 kind 24
                J4 j44 = this.b.a.a;
                j44.getClass();
                j44.P5(new U2(j44, 24));
                break;
            }
            case 13: { // post f3 kind 13
                J4 j45 = this.b.a.a;
                j45.getClass();
                j45.P5(new f3(j45, 13));
                break;
            }
            case 14: // J2.s
                this.b.s();
                break;
            case 15: { // show viewer name and eye distance
                J2 j25 = this.b;
                MainActivity mainActivity2 = j25.a;
                j25.u.setText(MainActivity.X[mainActivity2.z]);
                j25.v.setText(Math.round(mainActivity2.A) + " mm");
                break;
            }
            case 16: { // next viewer of 7
                MainActivity mainActivity3 = this.b.a;
                mainActivity3.f((mainActivity3.z + 1) % 7);
                break;
            }
            case 17: { // eye distance -1 mm, 52 to 76
                MainActivity mainActivity4 = this.b.a;
                mainActivity4.A = Math.max(52.0f, Math.min(76.0f, mainActivity4.A + -1.0f));
                mainActivity4.k();
                mainActivity4.m();
                break;
            }
            default: { // eye distance +1 mm, 52 to 76
                MainActivity mainActivity5 = this.b.a;
                mainActivity5.A = Math.max(52.0f, Math.min(76.0f, mainActivity5.A + 1.0f));
                mainActivity5.k();
                mainActivity5.m();
                break;
            }
        }
    }
}
