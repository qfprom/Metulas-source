package o;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.net.Uri;
import android.os.SystemClock;
import android.util.Base64;
import com.stormwiwormpi.metulas.AppCloserService;
import com.stormwiwormpi.metulas.OverlayActivity;
import com.stormwiwormpi.metulas.ReturnService;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.zip.ZipFile;

// Click handlers for one app, merged by R8. Suggested name: AppClick.
// J4.u2 is the "resume or close" card of a running app (v1, v17, v44, v50, v57, Rift, Home 1.0).
public final class o3 implements Runnable {
    public final int a;
    public final J4 b;
    public final s c;

    // Constructor: stores the values.
    public o3(J4 shell, s app, int kind) {
        this.a = kind;
        this.b = shell;
        this.c = app;
    }

    // a selects the handler.
    public final void run() {
        switch (this.a) {
            case 0: { // resume (v44, v57)
                J4 j4 = this.b;
                s thes = this.c;
                j4.getClass();
                if (d2.g()) {
                    d2.b();
                    return;
                }
                OverlayActivity overlayActivity = j4.W2;
                if (overlayActivity == null) {
                    j4.F4(thes, true);
                    return;
                }
                overlayActivity.a();
                break;
            }
            case 1: { // close the app and show the home menu
                J4 j42 = this.b;
                s thes2 = this.c;
                j42.getClass();
                boolean flag = d2.g();
                String text = thes2.a;
                if (text != null) {
                    j42.d6.add(text);
                }
                j42.v2 = null;
                j42.U2 = null;
                j42.k3 = null;
                j42.V2 = null;
                j42.Z3 = null;
                j42.j3 = false;
                ReturnService.h(j42.X0);
                ReturnService.f(j42.X0);
                AppCloserService.a(null, false);
                j42.g8();
                for (int i = 1; i < 3; i++) {
                    I4 i4 = j42.M3[i];
                    if (i4.b && i4.a == D4.g) {
                        i4.b = false;
                        i4.d = 0.0f;
                    }
                }
                I4[] i4s = j42.M3;
                I4 i42 = i4s[1];
                if (!i42.b) {
                    I4 i43 = i4s[2];
                    if (!i43.b) {
                        I4 i44 = i4s[0];
                        i44.a = D4.a;
                        i44.b = true;
                    } else {
                        i4s[0] = i43;
                        i4s[2] = new I4();
                    }
                } else {
                    i4s[0] = i42;
                    i4s[1] = new I4();
                }
                j42.u0(0);
                int[] ints = J4.L9;
                for (int i2 = 0; i2 < 3; i2++) {
                    j42.R4(ints[i2]);
                }
                j42.R4(1);
                if (!flag) {
                    j42.G0(thes2);
                    return;
                }
                d2.o();
                break;
            }
            case 2: { // resume with the select sound
                J4 j43 = this.b;
                s thes3 = this.c;
                j43.Y0.g("sv_select.ogg");
                if (d2.g()) {
                    d2.b();
                    return;
                }
                OverlayActivity overlayActivity2 = j43.W2;
                if (overlayActivity2 == null) {
                    j43.F4(thes3, true);
                    return;
                }
                overlayActivity2.a();
                break;
            }
            case 3: { // close with the select sound
                J4 j44 = this.b;
                s thes4 = this.c;
                j44.Y0.g("sv_select.ogg");
                boolean flag2 = d2.g();
                String text2 = thes4.a;
                if (text2 != null) {
                    j44.d6.add(text2);
                }
                j44.v2 = null;
                j44.U2 = null;
                j44.k3 = null;
                j44.V2 = null;
                j44.Z3 = null;
                j44.j3 = false;
                ReturnService.h(j44.X0);
                ReturnService.f(j44.X0);
                AppCloserService.a(null, false);
                j44.g8();
                for (int i3 = 1; i3 < 3; i3++) {
                    I4 i45 = j44.M3[i3];
                    if (i45.b && i45.a == D4.g) {
                        i45.b = false;
                        i45.d = 0.0f;
                    }
                }
                I4[] i4s2 = j44.M3;
                I4 i46 = i4s2[1];
                if (!i46.b) {
                    I4 i47 = i4s2[2];
                    if (!i47.b) {
                        I4 i48 = i4s2[0];
                        i48.a = D4.a;
                        i48.b = true;
                    } else {
                        i4s2[0] = i47;
                        i4s2[2] = new I4();
                    }
                } else {
                    i4s2[0] = i46;
                    i4s2[1] = new I4();
                }
                j44.u0(0);
                int[] ints2 = J4.L9;
                for (int i5 = 0; i5 < 3; i5++) {
                    j44.R4(ints2[i5]);
                }
                j44.R4(1);
                if (!flag2) {
                    j44.G0(thes4);
                    return;
                }
                d2.o();
                break;
            }
            case 4: { // toast: name and play time
                J4 j45 = this.b;
                j45.getClass();
                s thes5 = this.c;
                String text3 = thes5.b;
                String text4 = j45.k6(thes5.a);
                j45.U6(text3 + " \u2022 " + text4);
                break;
            }
            case 5: // J4.j: quit (v1, Home 1.0)
                J4.j(this.b, this.c);
                break;
            case 6: { // resume (v1, Home 1.0)
                s thes6 = this.c;
                J4 j46 = this.b;
                j46.Y0.g("sv_select.ogg");
                j46.F4(thes6, true);
                break;
            }
            case 7:
                // LEFT OUT: Rift (running app card in J4.u2)
                break;
            case 8:
                // LEFT OUT: Rift (running app card in J4.u2)
                break;
            case 9: { // close with the select sound (v17)
                J4 j49 = this.b;
                s thes9 = this.c;
                j49.Y0.g("sv_select.ogg");
                boolean flag4 = d2.g();
                String text6 = thes9.a;
                if (text6 != null) {
                    j49.d6.add(text6);
                }
                j49.v2 = null;
                j49.U2 = null;
                j49.k3 = null;
                j49.V2 = null;
                j49.Z3 = null;
                j49.j3 = false;
                ReturnService.h(j49.X0);
                ReturnService.f(j49.X0);
                AppCloserService.a(null, false);
                j49.g8();
                for (int i6 = 1; i6 < 3; i6++) {
                    I4 i49 = j49.M3[i6];
                    if (i49.b && i49.a == D4.g) {
                        i49.b = false;
                        i49.d = 0.0f;
                    }
                }
                I4[] i4s3 = j49.M3;
                I4 i410 = i4s3[1];
                if (!i410.b) {
                    I4 i411 = i4s3[2];
                    if (!i411.b) {
                        I4 i412 = i4s3[0];
                        i412.a = D4.a;
                        i412.b = true;
                    } else {
                        i4s3[0] = i411;
                        i4s3[2] = new I4();
                    }
                } else {
                    i4s3[0] = i410;
                    i4s3[1] = new I4();
                }
                j49.u0(0);
                int[] ints3 = J4.L9;
                for (int i7 = 0; i7 < 3; i7++) {
                    j49.R4(ints3[i7]);
                }
                j49.R4(1);
                if (!flag4) {
                    j49.G0(thes9);
                    return;
                }
                d2.o();
                break;
            }
            case 10: { // report toast
                J4 j410 = this.b;
                j410.getClass();
                a.k("Report submitted for ", this.c.b, j410);
                break;
            }
            case 11: { // check if the game can run inside, then go on with 15
                J4 j411;
                Activity activity;
                String text7;
                s thes10;
                L164: {
                    String text9;
                    L144: {
                        L161: {
                            j411 = this.b;
                            j411.getClass();
                            thes10 = this.c;
                            text7 = thes10.a;
                            activity = j411.X0;
                            if (!f1.d(activity).getBoolean("keep:" + text7, false)) {
                                L143: {
                                    try {
                                        ApplicationInfo applicationInfo = activity.getPackageManager().getApplicationInfo(text7, 0);
                                        String[] texts = f1.c;
                                        int count = texts.length;
                                        int n = 0;
                                        ZipFile zipFile;
                                        B116: while (true) {
                                            if (n >= count) {
                                                break L161;
                                            }
                                            String text8 = texts[n];
                                            if (new File(applicationInfo.nativeLibraryDir, text8).isFile()) {
                                                break L143;
                                            }
                                            ArrayList arrayList = f1.g(applicationInfo);
                                            int size = arrayList.size();
                                            int n2 = 0;
                                            while (n2 < size) {
                                                Object object = arrayList.get(n2);
                                                n2++;
                                                zipFile = new ZipFile((String) object);
                                                try {
                                                    if (zipFile.getEntry("lib/arm64-v8a/" + text8) != null) {
                                                        break B116;
                                                    }
                                                } catch (Throwable e) {
                                                    try {
                                                        zipFile.close();
                                                    } catch (Throwable e2) {
                                                        e.addSuppressed(e2);
                                                    }
                                                    throw e;
                                                }
                                                zipFile.close();
                                            }
                                            n++;
                                        }
                                        zipFile.close();
                                    } catch (Throwable caught) {
                                        break L161;
                                    }
                                }
                                text9 = "checks";
                                break L144;
                            }
                        }
                        if (f1.u(activity, text7) == null) {
                            break L164;
                        }
                        text9 = "unfit";
                    }
                    f1.l(activity, text7, text9);
                }
                activity.getSharedPreferences("inside", 0).edit().putString(a.m("look:", text7), f1.x(activity, text7)).apply();
                j411.P5(new o3(j411, thes10, 15));
                break;
            }
            case 12: { // open the app page
                J4 j412 = this.b;
                j412.getClass();
                j412.k0 = this.c.a;
                j412.l0 = 0;
                j412.a0 = 0.0f;
                j412.Y0.g("steam_detail_in");
                j412.p5(D4.k);
                break;
            }
            case 13: { // later: 18
                J4 j413 = this.b;
                j413.getClass();
                j413.P5(new o3(j413, this.c, 18));
                break;
            }
            case 14: { // open: 1 browser, 5 settings page 0, 6 store, otherwise start
                J4 j414 = this.b;
                j414.getClass();
                s thes11 = this.c;
                int n3 = J4.N7(thes11);
                if (n3 == 1) {
                    j414.s5(null);
                    return;
                }
                D4 d4;
                if (n3 == 5) {
                    j414.u = 0;
                    d4 = D4.c;
                } else {
                    if (n3 != 6) {
                        j414.F4(thes11, false);
                        return;
                    }
                    d4 = D4.e;
                }
                j414.p5(d4);
                break;
            }
            case 15: // start
                this.b.F4(this.c, false);
                break;
            case 16: // resume
                this.b.F4(this.c, true);
                break;
            case 17: { // later: 20
                J4 j415 = this.b;
                j415.getClass();
                j415.P5(new o3(j415, this.c, 20));
                break;
            }
            case 18: { // start with K8 set, home page first
                J4 j416 = this.b;
                s thes12 = this.c;
                if (j416.l4 != null) {
                    j416.l4.a();
                    j416.l4 = null;
                }
                j416.p5(D4.a);
                j416.K8 = true;
                try {
                    j416.F4(thes12, false);
                } catch (Throwable e3) {
                    j416.K8 = false;
                    throw e3;
                }
                j416.K8 = false;
                break;
            }
            case 19: { // invite the friend of the call to the game
                J4 j417;
                R4 r4;
                s thes13;
                L72: {
                    j417 = this.b;
                    thes13 = this.c;
                    j417.n7 = false;
                    T4 t4 = j417.d1;
                    if (t4 != null) {
                        String text10 = j417.f1;
                        if (text10 != null) {
                            r4 = (R4) t4.f.get(text10);
                            break L72;
                        }
                    }
                    r4 = null;
                }
                if (r4 == null) {
                    T4 t42 = j417.d1;
                    if (t42 != null) {
                        String text11 = j417.A7;
                        if (text11 != null) {
                            r4 = t42.q(text11);
                        }
                    }
                }
                String text18;
                L86: {
                    if (r4 != null) {
                        T4 t43 = j417.d1;
                        if (t43 != null) {
                            String text12 = thes13.a;
                            String text13 = thes13.b;
                            if (text12 != null && !text12.isEmpty()) {
                                if (text13 == null) {
                                    text13 = text12;
                                }
                                String encodeToStringValue = Base64.encodeToString(text13.getBytes(StandardCharsets.UTF_8), 2);
                                String text14 = t43.d;
                                String text15 = T4.b0(t43.P());
                                String text16 = T4.b0(text12);
                                StringBuilder stringBuilder = a.j("GAME_INVITE|", text14, "|", text15, "|");
                                stringBuilder.append(text16);
                                stringBuilder.append("|");
                                stringBuilder.append(encodeToStringValue);
                                t43.l0(r4, stringBuilder.toString());
                            }
                            j417.Y0.g("ui_success_01.ogg");
                            String text17 = thes13.b;
                            text18 = "Invited @" + r4.b + " to " + text17;
                            break L86;
                        }
                    }
                    text18 = "Connect to a friend in call first";
                }
                j417.U6(text18);
                j417.R4(j417.N3);
                break;
            }
            case 20: { // start with K8 set
                s thes14 = this.c;
                J4 j418 = this.b;
                j418.K8 = true;
                try {
                    j418.F4(thes14, false);
                } catch (Throwable e4) {
                    j418.K8 = false;
                    throw e4;
                }
                j418.K8 = false;
                break;
            }
            case 21: { // app storage settings
                J4 j419 = this.b;
                j419.getClass();
                J4.H5(60000L);
                s thes15 = this.c;
                Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + thes15.a));
                if (j419.Z0.t(intent)) {
                    return;
                }
                a.k("App storage settings unavailable for ", thes15.b, j419);
                break;
            }
            case 22: // uninstall (J4.h8)
                this.b.h8(this.c);
                break;
            case 23: { // app info
                J4 j420 = this.b;
                j420.getClass();
                J4.H5(60000L);
                Intent intent2 = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + this.c.a));
                if (j420.Z0.t(intent2)) {
                    return;
                }
                j420.U6("App info isn't available.");
                break;
            }
            case 24: // remove the changed copy so the original can come back (J4.u6)
                this.b.u6(this.c);
                break;
            case 25: { // install games32.apk for 32 bit games, wait up to 120 s, then start
                J4 j421 = this.b;
                j421.getClass();
                Activity activity2 = j421.X0;
                File file = new File(activity2.getCacheDir(), "games32.apk");
                try {
                    InputStream open = activity2.getAssets().open("games32.apk");
                    try {
                        FileOutputStream fileOutputStream = new FileOutputStream(file);
                        try {
                            byte[] bytes = new byte[65536];
                            while (true) {
                                int read = open.read(bytes);
                                if (read <= 0) {
                                    break;
                                }
                                fileOutputStream.write(bytes, 0, read);
                            }
                        } catch (Throwable e6) {
                            try {
                                fileOutputStream.close();
                            } catch (Throwable e7) {
                                e6.addSuppressed(e7);
                            }
                            throw e6;
                        }
                        fileOutputStream.close();
                    } catch (Throwable e5) {
                        if (open != null) {
                            try {
                                open.close();
                            } catch (Throwable e8) {
                                e5.addSuppressed(e8);
                            }
                        }
                        throw e5;
                    }
                    open.close();
                } catch (IOException caught) {
                    j421.P5(new k4(j421, 12));
                    return;
                }
                j421.P5(new w3(j421, file, 12));
                int i8 = 0;
                L27: {
                    for (; i8 < 240; i8++) {
                        SystemClock.sleep(500L);
                        if (f1.i(activity2)) {
                            break L27;
                        }
                    }
                    return;
                }
                j421.P5(new o3(j421, this.c, 15));
                break;
            }
            default: { // check the game data, then post task i kind 15
                J4 j422 = this.b;
                j422.getClass();
                s thes16 = this.c;
                j422.P5(new i(j422, f1.u(j422.X0, thes16.a), thes16, 15));
                break;
            }
        }
    }
}
