package o;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

// Decompiled from o/w0.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Runnable for the desktop (T0).
public final class w0 implements Runnable {
    public final int a;
    public final T0 b;

    // Keeps the values for run().
    public w0(T0 desk, int n) {
        this.a = n;
        this.b = desk;
    }

    // Runs job a.
    public final void run() {
        String text5;
        File file4;
        String text7;
        String text8;
        String text9;
        String text10;
        String text12;
        String text13;
        int n4 = 3;
        int n = -1;
        int n2 = 2;
        int n3 = 0;
        T0 desk = this.b;
        switch (this.a) {
            case 0: {
                J4 shell7 = desk.a;
                shell7.Y0.g("sv_select.ogg");
                shell7.v5("desk_apps", null);
                return;
            }
            case 1: {
                desk.b.f(true);
                return;
            }
            case 2: {
                desk.b.i();
                desk.a.c1("bluetooth");
                return;
            }
            case 3: { // make the headset visible for Bluetooth
                Activity activity = desk.b.c;
                Intent intent = new Intent("android.bluetooth.adapter.action.REQUEST_DISCOVERABLE").putExtra("android.bluetooth.adapter.extra.DISCOVERABLE_DURATION", 180);
                try {
                    if (activity.getPackageManager().resolveActivity(intent, 0) != null) {
                        J4.H5(25000L);
                        activity.startActivity(intent);
                        return;
                    }
                } catch (Throwable ignored) {
                }
                desk.a.c1("bluetooth");
                return;
            }
            case 4: {
                desk.a.Y0.g("sv_select.ogg");
                if (desk.e == 4) {
                    desk.e = 0;
                    J4 shell6 = desk.a;
                    if (shell6.D3) {
                        shell6.E0();
                    }
                } else {
                    desk.e = 4;
                    desk.Q.setLength(0);
                    desk.R = 0.0f;
                }
                desk.i();
                return;
            }
            case 5: {
                J4 shell5 = desk.a;
                shell5.Y0.g("sv_select.ogg");
                if (shell5.D3) {
                    shell5.E0();
                } else {
                    S0 s0Obj = desk.t();
                    if (desk.e == 4) {
                        shell5.v5("desk_apps", null);
                    } else {
                        if (s0Obj == null) {
                            text13 = "Open a window to type in";
                            shell5.U6(text13);
                        } else {
                            String text14 = s0Obj.a;
                            text14.getClass();
                            switch (text14.hashCode()) {
                                case 117588: {
                                    if (text14.equals("web")) {
                                        n = 0;
                                    }
                                    break;
                                }
                                case 3556460: {
                                    if (text14.equals("term")) {
                                        n = 1;
                                    }
                                    break;
                                }
                                case 105008833: {
                                    if (text14.equals("notes")) {
                                        n = 2;
                                    }
                                    break;
                                }
                            }
                            switch (n) {
                                case 0: {
                                    shell5.v5("url", null);
                                    break;
                                }
                                case 1: {
                                    shell5.v5("desk_term", null);
                                    break;
                                }
                                case 2: {
                                    shell5.v5("desk_note", null);
                                    break;
                                }
                                default: { // 3
                                    text13 = "Nothing to type in here";
                                    shell5.U6(text13);
                                    break;
                                }
                            }
                        }
                    }
                }
                return;
            }
            case 6: {
                desk.a.F0(true);
                return;
            }
            case 7: {
                desk.H(0);
                return;
            }
            case 8: {
                desk.H(1);
                return;
            }
            case 9: {
                if (desk.e == 3) {
                    n4 = 0;
                }
                desk.e = n4;
                return;
            }
            case 10: {
                J4 shell4 = desk.a;
                if (shell4.D3) {
                    shell4.E0();
                } else {
                    shell4.v5("desk_pc", null);
                }
                return;
            }
            case 11: {
                if (desk.e == 2) {
                    n2 = 0;
                }
                desk.e = n2;
                return;
            }
            case 12: {
                desk.u = !desk.u;
                return;
            }
            case 13: {
                if (desk.e != 5) {
                    n3 = 5;
                }
                desk.e = n3;
                if (n3 == 5) {
                    desk.b.f(true);
                }
                return;
            }
            case 14: {
                J4 shell3 = desk.a;
                shell3.Y0.g("sv_select.ogg");
                shell3.v5("url", null);
                return;
            }
            case 15: {
                ArrayList arrayList2 = desk.g0;
                if (((StringBuilder)arrayList2.get(0)).length() > 0) {
                    arrayList2.add(0, new StringBuilder());
                }
                desk.B(0);
                desk.E();
                desk.a.v5("desk_note", null);
                return;
            }
            case 16: {
                new Thread(new i(desk, desk.j0, desk.k0.toString().getBytes(StandardCharsets.UTF_8), 3), "desk-save").start();
                return;
            }
            case 17: {
                desk.l0 = false;
                desk.B(0);
                return;
            }
            case 18: {
                ArrayList arrayList = desk.g0;
                desk.o0 = (StringBuilder)arrayList.remove(desk.h0);
                if (arrayList.isEmpty()) {
                    arrayList.add(new StringBuilder());
                }
                desk.B(Math.min(desk.h0, (arrayList.size() - 1)));
                desk.E();
                return;
            }
            case 19: {
                desk.g0.add(0, desk.o0);
                desk.o0 = null;
                desk.B(0);
                desk.E();
                return;
            }
            case 20: {
                desk.i();
                return;
            }
            case 21: {
                desk.X = true;
                return;
            }
            case 22: {
                File file2 = desk.V;
                File file3 = desk.T;
                boolean flag = desk.W;
                desk.V = null;
                J4 shell2 = desk.a;
                if (file2 != null && file2.exists()) {
                    String text4 = a.h(file3.getAbsolutePath(), "/");
                    String text3 = file2.getAbsolutePath();
                    StringBuilder stringBuilder3 = new StringBuilder();
                    if (text4.startsWith(stringBuilder3.append(text3).append("/").toString())) {
                        text5 = "A folder can\'t go inside itself";
                        shell2.U6(text5);
                    } else {
                        if (flag && file3.equals(file2.getParentFile())) {
                            text5 = "It\'s already in this folder";
                            shell2.U6(text5);
                        } else {
                            file4 = new File(file3, file2.getName());
                            String text6 = file2.getName();
                            if (!file2.isDirectory()) {
                                n = text6.lastIndexOf(46);
                            }
                            while (file4.exists()) {
                                if (n > 0) {
                                    text7 = text6.substring(0, n);
                                } else {
                                    text7 = text6;
                                }
                                if (n > 0) {
                                    text8 = text6.substring(n);
                                } else {
                                    text8 = "";
                                }
                                file4 = new File(file3, (text7 + " (" + n2 + ")" + text8));
                                n2++;
                            }
                            if (flag) {
                                text9 = "Moving ";
                            } else {
                                text9 = "Copying ";
                            }
                            shell2.U6(("" + text9 + text6 + "\u2026"));
                            M0 m0Obj = new M0(file2, file4, flag);
                            if (flag) {
                                text10 = "Moved ";
                            } else {
                                text10 = "Copied ";
                            }
                            String text11 = a.h(text10, text6);
                            if (flag) {
                                text12 = "Couldn\'t move that";
                            } else {
                                text12 = "Couldn\'t copy that";
                            }
                            desk.O(m0Obj, text11, text12);
                        }
                    }
                } else {
                    text5 = "That file is gone";
                    shell2.U6(text5);
                }
                return;
            }
            case 23: { // open the file access setting
                J4 shell = this.b.a;
                try {
                    J4.H5(30000L);
                    shell.X0.startActivity(new Intent("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION", Uri.parse("package:" + shell.X0.getPackageName())).addFlags(0x10000000));
                } catch (Exception failed) {
                    shell.U6("Allow file access for Metulas in Android settings");
                }
                return;
            }
            case 24: {
                desk.s();
                return;
            }
            case 25: {
                desk.Y = false;
                desk.a.E0();
                return;
            }
            case 26: {
                File file = desk.U;
                desk.X = false;
                D0 d0Obj = new D0(file, 1);
                String text = file.getName();
                StringBuilder stringBuilder = new StringBuilder("Deleted ");
                desk.O(d0Obj, stringBuilder.append(text).toString(), "Couldn\'t delete that");
                return;
            }
            case 27: {
                desk.X = false;
                return;
            }
            case 28: {
                desk.Z = true;
                desk.Y = true;
                desk.c0.setLength(0);
                desk.a.v5("desk_name", null);
                return;
            }
            default: { // 29
                desk.V = desk.U;
                desk.W = false;
                desk.a.U6("Open a folder and choose Paste");
                return;
            }
        }
    }
}
