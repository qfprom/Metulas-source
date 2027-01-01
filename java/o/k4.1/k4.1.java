package o;

import android.content.Intent;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import com.stormwiwormpi.metulas.PartyService;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

// Decompiled from o/k4.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Runnable for menu clicks.
public final class k4 implements Runnable {
    public final int a;
    public final J4 b;

    // Keeps the values for run().
    public k4(J4 shell, int n) {
        this.a = n;
        this.b = shell;
    }

    // Runs job a.
    public final void run() {
        int n;
        int n2;
        switch (this.a) {
            case 0: {
                J4 shell14 = this.b;
                shell14.w6 = null;
                shell14.R4(shell14.N3);
                return;
            }
            case 1: {
                D4 d4Obj4 = D4.b;
                J4 shell13 = this.b;
                shell13.Z7(d4Obj4);
                return;
            }
            case 2: {
                J4 shell12 = this.b;
                shell12.d7 = 0;
                shell12.f7 = false;
                T4 social4 = shell12.d1;
                if (social4 != null) {
                    social4.t = 0;
                }
                shell12.M6(false);
                shell12.Y0.g("sv_select.ogg");
                shell12.R4(1);
                shell12.R4(shell12.N3);
                return;
            }
            case 3: { // open the list of home APKs
                J4 shell = this.b;
                if (Build.VERSION.SDK_INT >= 30 && !g.i()) {
                    J4.H5(60000L);
                    try {
                        shell.X0.startActivity(new Intent("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION", Uri.parse("package:" + shell.X0.getPackageName())).addFlags(0x10000000));
                    } catch (Throwable ignored) {
                    }
                    shell.U6("Allow all-files access for Metulas, then try again.");
                } else {
                    shell.Q6 = true;
                    shell.R6 = null;
                    shell.T6 = null;
                    shell.R4(shell.N3);
                    new Thread(new k4(shell, 10), "metulas-env-scan").start();
                }
                return;
            }
            case 4: {
                J4 shell10 = this.b;
                shell10.f8 = true;
                shell10.Y0.g("sv_select.ogg");
                shell10.R4(shell10.N3);
                return;
            }
            case 5: {
                this.b.v5("setup_name", null);
                return;
            }
            case 6: {
                J4.B(this.b);
                return;
            }
            case 7: {
                J4 shell9 = this.b;
                shell9.T7 = true;
                shell9.U7 = "";
                shell9.V7 = "";
                shell9.W7 = false;
                shell9.X7 = false;
                shell9.Y0.g("sv_select.ogg");
                shell9.R4(shell9.N3);
                return;
            }
            case 8: {
                J4 shell8 = this.b;
                shell8.d7 = 1;
                shell8.f7 = true;
                T4 social3 = shell8.d1;
                if (social3 != null) {
                    social3.t = 1;
                }
                shell8.M6(true);
                shell8.Y0.g("sv_select.ogg");
                shell8.R4(1);
                shell8.R4(shell8.N3);
                return;
            }
            case 9: { // mute the microphone
                J4 shell = this.b;
                shell.d7 = 2;
                shell.f7 = false;
                T4 social = shell.d1;
                if (social != null) {
                    social.t = 2;
                    social.N = true;
                    PartyService.g(social.a);
                }
                try {
                    ((AudioManager) shell.X0.getSystemService("audio")).setMicrophoneMute(false);
                } catch (Throwable ignored) {
                }
                shell.Y0.g("sv_select.ogg");
                shell.R4(1);
                shell.R4(shell.N3);
                return;
            }
            case 10: { // search for home APKs
                J4 shell6 = this.b;
                shell6.getClass();
                ArrayList arrayList = new ArrayList();
                File file = Environment.getExternalStorageDirectory();
                String[] strings = new String[]{"Download", "Downloads", "", "Oculus", "Documents"};
                n = 0;
                while (n < 5) {
                    File[] files = new File(file, strings[n]).listFiles();
                    if (files != null) {
                        int n3 = files.length;
                        n2 = 0;
                        while (n2 < n3) {
                            File file2 = files[n2];
                            if (file2.isFile() && file2.getName().toLowerCase(Locale.US).endsWith(".apk") && z5.y(file2)) {
                                arrayList.add(file2);
                            }
                            n2++;
                        }
                    }
                    n++;
                }
                Collections.sort(arrayList, new n(8));
                shell6.R6 = arrayList;
                shell6.R4(shell6.N3);
                return;
            }
            case 11: {
                this.b.U6("Couldn\'t import skybox image");
                return;
            }
            case 12: {
                J4 shell5 = this.b;
                shell5.Y0.g("ui_select_neg_m.ogg");
                shell5.U6("The part for 32-bit games is missing in this version of Metulas.");
                return;
            }
            case 13: {
                J4 shell4 = this.b;
                shell4.Q6 = false;
                shell4.R4(shell4.N3);
                return;
            }
            case 14: {
                D4 d4Obj3 = D4.f;
                J4 shell3 = this.b;
                shell3.Z7(d4Obj3);
                return;
            }
            case 15: {
                D4 d4Obj2 = D4.j;
                J4 shell2 = this.b;
                shell2.Z7(d4Obj2);
                return;
            }
            default: { // 16
                D4 d4Obj = D4.a;
                J4 shell = this.b;
                shell.Z7(d4Obj);
                return;
            }
        }
    }
}
