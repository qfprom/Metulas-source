package o;

import android.content.SharedPreferences;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;

/**
 * Click actions of the menu that carry a number. Suggested name: MenuActionInt. a=action, b=menu, c=number.
 */
public final class b4 implements Runnable {
    public final int a;
    public final J4 b;
    public final int c;

    // Stores the captured values.
    public b4(J4 menu, int value, int action) {
        this.a = action;
        this.b = menu;
        this.c = value;
    }

    // 0: people tab; 1: page R; 2: sets "theme" (see the theme list of J4); 3: deletes the selected files or opens uninstall; 4,5: sub pages; 6: selects a
    // home environment; 7: opens the menu of a home; default: deletes a custom home (index 12 and higher). Suggested name: run.
    public final void run() {
        switch (this.a) {
            case 0: {
                J4 menu = this.b;
                int i = this.c;
                if (i == 0) {
                    menu.e7 = false;
                    menu.a7 = 0;
                } else if (i == 1) {
                    menu.e7 = false;
                    menu.a7 = 2;
                } else if (i == 2) {
                    menu.e7 = false;
                    menu.a7 = 1;
                } else {
                    menu.e7 = true;
                }
                menu.g7 = false;
                menu.D7 = null;
                menu.h2 = 0.0f;
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                menu.R4(1);
                return;
            }
            case 1: {
                J4 menu9 = this.b;
                int i2 = this.c;
                menu9.R = i2;
                menu9.h2 = 0.0f;
                if (i2 == 3) {
                    menu9.V3.e();
                }
                menu9.Y0.g("sv_select.ogg");
                menu9.R4(menu9.N3);
                return;
            }
            case 2: {
                J4 menu8 = this.b;
                SharedPreferences prefs = menu8.a1;
                int theme = prefs.getInt("theme", 0);
                int i3 = this.c;
                if (theme != i3) {
                    prefs.edit().putInt("theme", i3).apply();
                    menu8.R5("theme");
                }
                menu8.Y0.g("sv_select.ogg");
                menu8.R4(menu8.N3);
                return;
            }
            case 3: {
                J4 menu4 = this.b;
                menu4.getClass();
                HashSet hashSet = menu4.B6;
                ArrayList list = new ArrayList(hashSet);
                hashSet.clear();
                int i4 = this.c;
                int i5 = 0;
                if (i4 != 1 && i4 != 2) {
                    if (!list.isEmpty()) {
                        s os = menu4.D3((String) list.get(0));
                        if (os != null) {
                            menu4.h8(os);
                        }
                    }
                } else {
                    int size = list.size();
                    int i6 = 0;
                    while (i6 < size) {
                        Object obj = list.get(i6);
                        i6++;
                        File file = new File((String) obj);
                        if (file.exists() && file.delete()) {
                            i5++;
                        }
                    }
                    menu4.U3.c();
                    menu4.U6("Deleted " + i5 + " file" + (i5 == 1 ? "" : "s"));
                }
                menu4.R4(menu4.N3);
                return;
            }
            case 4: {
                J4 menu5 = this.b;
                menu5.Y1 = this.c;
                menu5.a2 = 0;
                menu5.h2 = 0.0f;
                menu5.Y0.g("sv_select.ogg");
                menu5.R4(menu5.N3);
                return;
            }
            case 5: {
                J4 menu6 = this.b;
                menu6.Z1 = this.c;
                menu6.a2 = 0;
                menu6.h2 = 0.0f;
                menu6.Y0.g("sv_select.ogg");
                menu6.R4(menu6.N3);
                return;
            }
            case 6: {
                J4 menu7 = this.b;
                if (menu7.U6 >= 0) {
                    menu7.U6 = -1;
                    menu7.R4(menu7.N3);
                    return;
                }
                int i7 = menu7.u3();
                int i8 = this.c;
                if (i8 == i7 && menu7.v3() == 0) {
                    return;
                }
                menu7.K6(i8);
                return;
            }
            case 7: {
                J4 menu3 = this.b;
                int i9 = this.c;
                if (menu3.U6 == i9) {
                    i9 = -1;
                }
                menu3.U6 = i9;
                menu3.Y0.g("sv_select.ogg");
                menu3.R4(menu3.N3);
                return;
            }
            default: {
                J4 menu2 = this.b;
                int i10 = this.c;
                if (i10 < 12) {
                    menu2.getClass();
                    return;
                }
                if (i10 >= menu2.s3()) {
                    return;
                }
                String str = menu2.t3(i10);
                String str2 = menu2.w3(i10);
                boolean flag = menu2.u3() == i10;
                File file2 = menu2.T0(str);
                File file3 = menu2.S7(i10);
                try {
                    J4.W0(file2);
                } catch (Throwable ignored) {
                }
                try {
                    if (file3.exists()) {
                        file3.delete();
                    }
                } catch (Throwable ignored) {
                }
                menu2.U6 = -1;
                menu2.N4();
                if (flag) {
                    menu2.K6(1);
                }
                menu2.Q4();
                menu2.Y0.g("ui_disappear.ogg");
                menu2.U6("Deleted " + str2);
                menu2.R4(menu2.N3);
                return;
            }
        }
    }
}
