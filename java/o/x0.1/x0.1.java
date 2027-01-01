package o;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.text.TextUtils;
import com.stormwiwormpi.metulas.MainActivity;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import org.json.JSONObject;

/**
 * Jobs with one flag and up to three values. Suggested name: FlagTask. a=job, b=owner, c=flag, d/e=values.
 * Overloaded methods: x0. Name conflict: a. without "this." is the class o.a, not the field.
 */
public final class x0 implements Runnable {
    public final int a;
    public final Object b;
    public final boolean c;
    public final Object d;
    public final Object e;

    // Stores the captured values.
    public x0(Object owner, String text, Object value, boolean flag, int job) {
        this.a = job;
        this.b = owner;
        this.e = text;
        this.d = value;
        this.c = flag;
    }

    // Stores the captured values.
    public x0(Object owner, boolean flag, Object value, Object value2, int job) {
        this.a = job;
        this.b = owner;
        this.c = flag;
        this.d = value;
        this.e = value2;
    }

    // Stores the captured values.
    public x0(Object owner, boolean flag, String text, Object value, int job) {
        this.a = job;
        this.b = owner;
        this.c = flag;
        this.e = text;
        this.d = value;
    }

    // For job 1, the result of a folder read.
    public x0(T0 panel, File dir, File[] files, boolean flag) {
        this.a = 1;
        this.b = panel;
        this.d = dir;
        this.e = files;
        this.c = flag;
    }

    // 0: click on a panel item; 1: folder list is ready; 2: shows a text and reads the folder again; 3: loads a home and wakes the waiting thread; 4:
    // download notice; 5: context menu of a library app; other: restore or answer from the Steam page. Suggested name: run.
    public final void run() {
        switch (this.a) {
            case 0: {
                T0 panel = (T0) this.b;
                J4 menu = panel.a;
                menu.Y0.g("sv_select.ogg");
                if (!this.c) {
                    panel.z((String) this.e);
                    return;
                }
                ((S0) this.d).d = true;
                if (menu.D3) {
                    menu.E0();
                }
                panel.F();
                panel.i();
                return;
            }
            case 1: {
                T0 panel2 = (T0) this.b;
                File[] fileArr = (File[]) this.e;
                boolean flag = this.c;
                if (!panel2.T.equals((File) this.d)) {
                    return;
                }
                panel2.a0 = fileArr;
                panel2.b0 = flag;
                return;
            }
            case 2: {
                T0 panel3 = (T0) this.b;
                panel3.getClass();
                Object obj = this.c ? this.e : this.d;
                panel3.a.U6((String) obj);
                panel3.y(panel3.T);
                return;
            }
            case 3: {
                J4 menu2 = (J4) this.b;
                boolean flag2 = this.c;
                String str = (String) this.e;
                CountDownLatch countDownLatch = (CountDownLatch) this.d;
                try {
                    menu2.n5(str, flag2);
                    menu2.R4 = menu2.J3(0.016f);
                    menu2.S4 = menu2.b7();
                } catch (Throwable th) {
                    countDownLatch.countDown();
                    throw th;
                }
                countDownLatch.countDown();
                return;
            }
            case 4: {
                J4 menu3;
                L1: {
                    menu3 = (J4) this.b;
                    String[] strArr = (String[]) this.d;
                    if (menu3.h9 == 4) {
                        if (this.c) {
                            menu3.U6("Still downloading " + strArr[0] + "\u2026");
                            return;
                        }
                        String str2 = strArr[2].toLowerCase(Locale.ROOT);
                        File file = new File(strArr[2]);
                        if (!str2.endsWith(".apk")) {
                            if (!str2.endsWith(".bin") || !f0.i(file)) {
                                if (!str2.endsWith(".jpg") && !str2.endsWith(".jpeg") && !str2.endsWith(".png") && !str2.endsWith(".mp4")) {
                                    menu3.U6(strArr[0] + " is in your Downloads folder");
                                    break L1;
                                }
                                E1 oE1 = new E1();
                                oE1.a = new File(strArr[2]);
                                oE1.b = str2.endsWith(".mp4");
                                oE1.c = oE1.a.lastModified();
                                menu3.L8 = 2;
                                menu3.p5(D4.i);
                                menu3.X8 = new ArrayList(Collections.singletonList(oE1));
                                menu3.P3 = 0;
                                break L1;
                            }
                            File file2 = new File(file.getParentFile(), a.h(file.getName().substring(0, file.getName().length() - 4), ".apk"));
                            if (!file2.exists() && file.renameTo(file2)) {
                                file = file2;
                            }
                        }
                        menu3.j4(file);
                    } else {
                        ((f0) this.e).h(strArr[2]);
                    }
                }
                menu3.h9 = 0;
                menu3.R4(menu3.N3);
                return;
            }
            case 5: {
                J4 menu4;
                L2: {
                    menu4 = (J4) this.b;
                    String action = (String) this.e;
                    s app = (s) this.d;
                    boolean flag3 = this.c;
                    menu4.u2 = null;
                    if ("inst".equals(action)) {
                        menu4.j6(app);
                    } else {
                        String str4;
                        if ("hide".equals(action)) {
                            t ot = menu4.Z0;
                            String str5 = app.a;
                            SharedPreferences prefs = ot.g;
                            if (str5 != null && !str5.isEmpty()) {
                                try {
                                    JSONObject json = new JSONObject(prefs.getString("known_apps_v1", "{}"));
                                    json.remove(str5);
                                    prefs.edit().putString("known_apps_v1", json.toString()).apply();
                                } catch (Throwable ignored) {
                                }
                                ot.p();
                            }
                            str4 = "Removed " + app.b + " from Library";
                        } else {
                            int i = 0;
                            if ("pin".equals(action)) {
                                String str6 = app.a;
                                ArrayList list = menu4.N5();
                                list.remove(str6);
                                if (!flag3) {
                                    list.add(0, str6);
                                }
                                menu4.a1.edit().putString(menu4.c0("pinned"), TextUtils.join(",", list)).apply();
                                menu4.R4(1);
                                break L2;
                            }
                            if ("restore".equals(action)) {
                                menu4.u6(app);
                                break L2;
                            }
                            if ("thumb".equals(action)) {
                                Activity activity = menu4.X0;
                                if (!(activity instanceof MainActivity)) {
                                    break L2;
                                }
                                MainActivity mainActivity = (MainActivity) activity;
                                mainActivity.b = app.a;
                                mainActivity.runOnUiThread(new v1(mainActivity, 18));
                                break L2;
                            }
                            if ("revert".equals(action)) {
                                String str7 = app.a;
                                if (str7 == null || str7.isEmpty()) {
                                    break L2;
                                }
                                try {
                                    menu4.U0(str7).delete();
                                } catch (Throwable ignored) {
                                }
                                HashMap hashMap = menu4.r6;
                                synchronized (hashMap) {
                                    menu4.r6.remove(str7);
                                }
                                menu4.Y0.g("sv_select.ogg");
                                menu4.U6("Reverted to Store thumbnail");
                                int[] iArr = J4.L9;
                                while (true) {
                                    if (i >= 3) {
                                        break L2;
                                    }
                                    menu4.R4(iArr[i]);
                                    i++;
                                }
                            }
                            if (!"info".equals(action)) {
                                if (!"uninst".equals(action)) {
                                    break L2;
                                }
                                menu4.h8(app);
                                break L2;
                            }
                            J4.H5(60000L);
                            if (menu4.Z0.t(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + app.a)))) {
                                break L2;
                            }
                            str4 = "App info isn\'t available.";
                        }
                        menu4.U6(str4);
                    }
                }
                menu4.R4(menu4.N3);
                return;
            }
            default: {
                J4 menu5 = ((l5) this.b).b;
                String str8 = (String) this.e;
                s app2;
                if (str8 == null) {
                    menu5.getClass();
                    app2 = null;
                } else {
                    app2 = menu5.D3(str8);
                }
                if (app2 == null) {
                    return;
                }
                String action2 = (String) this.d;
                if ("restore".equals(action2)) {
                    menu5.u6(app2);
                } else if ("answer".equals(action2)) {
                    menu5.h4(app2, menu5.R0, this.c);
                }
                v5 ov5 = menu5.d0;
                if (ov5 == null) {
                    return;
                }
                ov5.c.i = 0.0;
                return;
            }
        }
    }
}
