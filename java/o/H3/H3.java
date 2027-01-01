package o;

import android.app.Activity;
import android.content.SharedPreferences;
import android.util.Log;
import com.stormwiwormpi.metulas.MainActivity;
import com.stormwiwormpi.metulas.OverlayActivity;

/**
 * Click actions and small jobs of the main menu. Suggested name: MenuActionA. a=action number, b=menu.
 */
public final class H3 implements Runnable {
    public final int a;
    public final J4 b;

    // Stores the captured values.
    public H3(J4 menu, int action) {
        this.a = action;
        this.b = menu;
    }

    // Runs action a. 0,1,5,6,8-11: switch a setting; 2: PC screen job (Steam and Rift only); 3: notification sound; 13-17, 21-25: open pages or show texts;
    // 18-20: gallery selection; 26: camera; default: switch menu without a restart. Suggested name: run.
    public final void run() {
        switch (this.a) {
            case 0: {
                J4 menu = this.b;
                menu.N6("r2_auto_gfx", menu.a1.getBoolean("r2_auto_gfx", true) ^ true);
                menu.R4(menu.N3);
                return;
            }
            case 1: {
                J4 menu9 = this.b;
                menu9.N6("r2_msaa", menu9.a1.getBoolean("r2_msaa", true) ^ true);
                menu9.R4(menu9.N3);
                return;
            }
            case 2: {
                J4 menu8 = this.b;
                menu8.w5 = false;
                if (!menu8.x4() && !menu8.u4()) {
                    return;
                }
                // LEFT OUT: Steam, Rift (the rest of this action)
                return;
            }
            case 3: {
                J4 menu4 = this.b;
                SharedPreferences prefs = menu4.a1;
                if (!prefs.getBoolean("notif_sound", true)) {
                    return;
                }
                if (!prefs.getBoolean("sounds", true)) {
                    return;
                }
                menu4.Y0.f(0.7f, "oc_notif_toast.wav", true);
                return;
            }
            case 4:
                this.b.U6("Bandwidth Limit: No Limit");
                return;
            case 5: {
                J4 menu5 = this.b;
                menu5.N6("r2_hq_panel", menu5.a1.getBoolean("r2_hq_panel", true) ^ true);
                menu5.R4(menu5.N3);
                return;
            }
            case 6: {
                J4 menu6 = this.b;
                menu6.N6("night", !menu6.a1.getBoolean("night", false));
                menu6.R4(menu6.N3);
                return;
            }
            case 7:
                this.b.U6("IPD Calibration: 63.0 mm");
                return;
            case 8: {
                J4 menu7 = this.b;
                menu7.N6("direct_touch", menu7.a1.getBoolean("direct_touch", true) ^ true);
                menu7.R4(menu7.N3);
                return;
            }
            case 9: {
                J4 menu3 = this.b;
                menu3.N6("r2_link", menu3.a1.getBoolean("r2_link", true) ^ true);
                menu3.R4(menu3.N3);
                return;
            }
            case 10: {
                J4 menu2 = this.b;
                menu2.N6("r2_dl_vr", !menu2.a1.getBoolean("r2_dl_vr", false));
                menu2.R4(menu2.N3);
                return;
            }
            case 11: {
                J4 menu11 = this.b;
                menu11.N6("r2_store_srch", menu11.a1.getBoolean("r2_store_srch", true) ^ true);
                menu11.R4(menu11.N3);
                return;
            }
            case 12:
                this.b.U6("Bandwidth Limit While Using VR: No Limit");
                return;
            case 13:
                this.b.p5(D4.j);
                return;
            case 14:
                this.b.U6("Language: English (US)");
                return;
            case 15:
                this.b.U6("Locale: United States");
                return;
            case 16:
                this.b.c1("power_off");
                return;
            case 17:
                this.b.c1("redo_setup");
                return;
            case 18: {
                J4 menu18 = this.b;
                menu18.P3 = -1;
                menu18.E7();
                menu18.Y8 = null;
                menu18.R4(menu18.N3);
                return;
            }
            case 19: {
                J4 menu14 = this.b;
                menu14.P3 = menu14.P3 - 1;
                menu14.E7();
                menu14.R4(menu14.N3);
                return;
            }
            case 20: {
                J4 menu16 = this.b;
                menu16.P3 = menu16.P3 + 1;
                menu16.E7();
                menu16.R4(menu16.N3);
                return;
            }
            case 21:
                this.b.U6("Cast from the Oculus mobile app.");
                return;
            case 22:
                this.b.U6("Go Live requires Facebook Live on Oculus mobile app.");
                return;
            case 23:
                this.b.U6("Invites require Oculus Party.");
                return;
            case 24:
                this.b.U6("Feedback & bug reports: github.com/stormwiwormPI/Metulas");
                return;
            case 25:
                this.b.B5("android.settings.BLUETOOTH_SETTINGS");
                return;
            case 26: {
                J4 menu10 = this.b;
                menu10.Y0.g("camera_click.ogg");
                menu10.P7();
                menu10.R4(menu10.N3);
                return;
            }
            case 27: {
                J4 menu12 = this.b;
                menu12.U = true;
                menu12.Y0().H(1);
                menu12.p5(D4.l);
                return;
            }
            case 28: {
                J4 menu17 = this.b;
                menu17.U = true;
                menu17.Y0().H(0);
                menu17.p5(D4.l);
                return;
            }
            default: {
                J4 menu13 = this.b;
                menu13.getClass();
                try {
                    Activity activity = menu13.X0;
                    if (activity instanceof MainActivity) {
                        MainActivity mainActivity = (MainActivity) activity;
                        J4 menu15 = mainActivity.a;
                        J4.p6(mainActivity, menu15, new B1(mainActivity, menu15));
                        return;
                    }
                    OverlayActivity overlayActivity = (OverlayActivity) activity;
                    J4.p6(overlayActivity, overlayActivity.a, new X1(overlayActivity, 0));
                    return;
                } catch (Throwable th) {
                    Log.e("Metulas", "switching without a restart failed", th);
                    menu13.X0.runOnUiThread(new z0(menu13, 18));
                    return;
                }
            }
        }
    }
}
