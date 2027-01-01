package o;

import android.graphics.RectF;

/**
 * Opens or closes a drop-down list of the settings. Suggested name: DropdownToggle. a=which list, b=menu, c=entries, d=button rectangle.
 */
public final class P3 implements Runnable {
    public final int a;
    public final J4 b;
    public final String[] c;
    public final RectF d;

    // Stores the captured values.
    public P3(J4 menu, String[] entries, RectF button, int which) {
        this.a = which;
        this.b = menu;
        this.c = entries;
        this.d = button;
    }

    // Menu fields: e2=open list key, f2=entries, d2=kind (0 or 1), g2=anchor. Every list has its own key. Suggested name: run.
    public final void run() {
        switch (this.a) {
            case 0: {
                J4 menu = this.b;
                menu.e2 = "v17_track_freq";
                menu.f2 = this.c;
                menu.d2 = 0;
                menu.g2 = new RectF(this.d);
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
            }
            case 1: {
                J4 menu9 = this.b;
                if ("ctrl_model_q1".equals(menu9.e2)) {
                    menu9.e2 = null;
                } else {
                    menu9.e2 = "ctrl_model_q1";
                    menu9.f2 = this.c;
                    menu9.d2 = 1;
                    menu9.g2 = new RectF(this.d);
                }
                menu9.Y0.g("sv_select.ogg");
                menu9.R4(menu9.N3);
                return;
            }
            case 2: {
                J4 menu8 = this.b;
                if ("color_filter".equals(menu8.e2)) {
                    menu8.e2 = null;
                } else {
                    menu8.e2 = "color_filter";
                    menu8.f2 = this.c;
                    menu8.d2 = 0;
                    menu8.g2 = new RectF(this.d);
                }
                menu8.Y0.g("sv_select.ogg");
                menu8.R4(menu8.N3);
                return;
            }
            case 3: {
                J4 menu4 = this.b;
                if ("text_size".equals(menu4.e2)) {
                    menu4.e2 = null;
                } else {
                    menu4.e2 = "text_size";
                    menu4.f2 = this.c;
                    menu4.d2 = 1;
                    menu4.g2 = new RectF(this.d);
                }
                menu4.Y0.g("sv_select.ogg");
                menu4.R4(menu4.N3);
                return;
            }
            case 4: {
                J4 menu5 = this.b;
                if ("sr_speed".equals(menu5.e2)) {
                    menu5.e2 = null;
                } else {
                    menu5.e2 = "sr_speed";
                    menu5.f2 = this.c;
                    menu5.d2 = 1;
                    menu5.g2 = new RectF(this.d);
                }
                menu5.Y0.g("sv_select.ogg");
                menu5.R4(menu5.N3);
                return;
            }
            case 5: {
                J4 menu6 = this.b;
                if ("refresh_rate".equals(menu6.e2)) {
                    menu6.e2 = null;
                } else {
                    menu6.e2 = "refresh_rate";
                    menu6.f2 = this.c;
                    menu6.d2 = 0;
                    menu6.g2 = new RectF(this.d);
                }
                menu6.Y0.g("sv_select.ogg");
                menu6.R4(menu6.N3);
                return;
            }
            case 6: {
                J4 menu7 = this.b;
                if ("st_cat".equals(menu7.e2)) {
                    menu7.e2 = null;
                } else {
                    menu7.e2 = "st_cat";
                    menu7.f2 = this.c;
                    menu7.d2 = 0;
                    menu7.g2 = new RectF(this.d);
                }
                menu7.Y0.g("sv_select.ogg");
                menu7.R4(menu7.N3);
                return;
            }
            case 7: {
                J4 menu3 = this.b;
                if ("st_sort".equals(menu3.e2)) {
                    menu3.e2 = null;
                } else {
                    menu3.e2 = "st_sort";
                    menu3.f2 = this.c;
                    menu3.d2 = 0;
                    menu3.g2 = new RectF(this.d);
                }
                menu3.Y0.g("sv_select.ogg");
                menu3.R4(menu3.N3);
                return;
            }
            default: {
                J4 menu2 = this.b;
                if ("auto_sleep".equals(menu2.e2)) {
                    menu2.e2 = null;
                } else {
                    menu2.e2 = "auto_sleep";
                    menu2.f2 = this.c;
                    menu2.d2 = 1;
                    menu2.g2 = new RectF(this.d);
                }
                menu2.Y0.g("sv_select.ogg");
                menu2.R4(menu2.N3);
                return;
            }
        }
    }
}
