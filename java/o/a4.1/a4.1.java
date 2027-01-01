package o;

import android.content.Intent;
import android.net.Uri;
import com.stormwiwormpi.metulas.NotifListener;

// Decompiled from o/a4.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Runnable for menu clicks, calls and keyboard.
public final class a4 implements Runnable {
    public final int a;
    public final J4 b;

    // Keeps the values for run().
    public a4(J4 shell, int n) {
        this.a = n;
        this.b = shell;
    }

    // Runs job a.
    public final void run() {
        int n;
        int n2;
        switch (this.a) {
            case 0: {
                J4 shell23 = this.b;
                f0 f0Obj = shell23.f9;
                if (f0Obj != null) {
                    f0Obj.p();
                }
                shell23.f9 = null;
                return;
            }
            case 1: {
                J4 shell22 = this.b;
                T0 desk = shell22.u5;
                if (desk != null) {
                    desk.c.k();
                    desk.b.i();
                }
                shell22.u5 = null;
                return;
            }
            case 2: {
                this.b.E4("    ");
                return;
            }
            case 3: {
                J4 shell21 = this.b;
                shell21.G8 = !shell21.G8;
                shell21.Y0.g("kb_layout.ogg");
                shell21.R4(3);
                return;
            }
            case 4: {
                J4 shell20 = this.b;
                if (shell20.h9 == 0) {
                    n2 = 1;
                } else {
                    n2 = 0;
                }
                shell20.h9 = n2;
                shell20.R4(shell20.N3);
                return;
            }
            case 5: {
                D4 d4Obj = D4.a;
                J4 shell19 = this.b;
                shell19.p5(d4Obj);
                shell19.R4(shell19.N3);
                return;
            }
            case 6: {
                J4 shell18 = this.b;
                shell18.M7 = true;
                shell18.N7 = false;
                shell18.O7 = "";
                shell18.P7 = "";
                shell18.Q7 = "";
                shell18.S7 = false;
                shell18.u = 1;
                shell18.p5(D4.c);
                shell18.R4(shell18.N3);
                return;
            }
            case 7: {
                J4 shell17 = this.b;
                shell17.e7 = true;
                shell17.Y0.g("sv_select.ogg");
                shell17.R4(shell17.N3);
                shell17.R4(1);
                return;
            }
            case 8: {
                this.b.v5("chat", null);
                return;
            }
            case 9: {
                J4 shell16 = this.b;
                StringBuilder stringBuilder2 = shell16.L3;
                String text2 = stringBuilder2.toString().trim();
                if (!text2.isEmpty()) {
                    T4 social5 = shell16.d1;
                    if (social5 != null) {
                        String text3 = shell16.z7;
                        if (text3 != null) {
                            R4 person = (R4)social5.f.get(text3);
                            if (person != null) {
                                social5.j0(person, text2);
                            } else {
                                shell16.I6(shell16.z7, text2);
                            }
                            stringBuilder2.setLength(0);
                            shell16.R4(shell16.N3);
                        }
                    }
                }
                return;
            }
            case 10: {
                this.b.v5("friend", null);
                return;
            }
            case 11: {
                J4.J(this.b);
                return;
            }
            case 12: {
                J4 shell15 = this.b;
                shell15.u = 1;
                shell15.p5(D4.c);
                shell15.v5("setup_name", null);
                shell15.R4(shell15.N3);
                return;
            }
            case 13: {
                J4 shell14 = this.b;
                shell14.e7 = false;
                shell14.a7 = 2;
                shell14.Y0.g("sv_select.ogg");
                shell14.R4(shell14.N3);
                return;
            }
            case 14: {
                J4 shell13 = this.b;
                T4 social3 = shell13.d1;
                if (social3 != null && social3.s != null) {
                    T4 social4 = shell13.d1;
                    social4.a(social4.s);
                }
                shell13.e1 = null;
                NotifListener.i(shell13.X0);
                shell13.a7 = 2;
                shell13.e7 = false;
                shell13.g7 = false;
                shell13.R4(shell13.N3);
                shell13.R4(1);
                return;
            }
            case 15: {
                J4 shell12 = this.b;
                T4 social2 = shell12.d1;
                if (social2 != null) {
                    social2.l();
                }
                shell12.e1 = null;
                NotifListener.i(shell12.X0);
                shell12.R4(shell12.N3);
                shell12.R4(1);
                return;
            }
            case 16: {
                J4 shell11 = this.b;
                H5 game = shell11.z9;
                V4 v4Obj = shell11.Y0;
                if (game != null) {
                    shell11.z9 = null;
                    shell11.a0 = 0.0f;
                    v4Obj.g("steam_detail_out");
                    shell11.R4(shell11.N3);
                } else {
                    if (shell11.P3 >= 0) {
                        shell11.P3 = -1;
                        shell11.E7();
                        v4Obj.g("sfx_back.ogg");
                        shell11.R4(shell11.N3);
                    } else {
                        v4Obj.g("sfx_back.ogg");
                        shell11.F0(false);
                    }
                }
                return;
            }
            case 17: {
                J4 shell10 = this.b;
                shell10.k0 = null;
                if (shell10.R1 == D4.o) {
                    shell10.z9 = null;
                    shell10.h0 = 3;
                    shell10.v5("store_search", null);
                } else {
                    if (shell10.D7()) {
                        shell10.h7("/search");
                    }
                }
                shell10.Y0.g("sv_select.ogg");
                shell10.R4(shell10.N3);
                return;
            }
            case 18: {
                J4 shell9 = this.b;
                shell9.getClass();
                int[] ints = J4.L9;
                n = 0;
                while (n < 3) {
                    shell9.R4(ints[n]);
                    n++;
                }
                return;
            }
            case 19: {
                this.b.I4(1);
                return;
            }
            case 20: {
                this.b.e1();
                return;
            }
            case 21: {
                this.b.B0();
                return;
            }
            case 22: {
                J4 shell8 = this.b;
                if (!shell8.C6 && !shell8.D6) {
                    shell8.B0();
                }
                return;
            }
            case 23: {
                J4 shell7 = this.b;
                shell7.e1 = null;
                NotifListener.i(shell7.X0);
                shell7.Y0.f(0.9f, "oculus_parties_hangup.ogg", false);
                T4 social = shell7.d1;
                if (social != null) {
                    social.l();
                }
                shell7.R4(7);
                shell7.R4(shell7.N3);
                return;
            }
            case 24: {
                J4 shell6 = this.b;
                shell6.N6("env_sounds", !shell6.a1.getBoolean("env_sounds", true));
                return;
            }
            case 25: {
                J4 shell5 = this.b;
                shell5.getClass();
                String text = shell5.X0.getPackageName();
                StringBuilder stringBuilder = new StringBuilder("package:");
                Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse(stringBuilder.append(text).toString()));
                t tObj = shell5.Z0;
                tObj.t(intent);
                return;
            }
            case 26: {
                J4 shell4 = this.b;
                if (!shell4.D6) {
                    shell4.e1();
                }
                return;
            }
            case 27: {
                J4 shell3 = this.b;
                shell3.N6("auto_sec_upd", !shell3.a1.getBoolean("auto_sec_upd", true));
                return;
            }
            case 28: {
                J4 shell2 = this.b;
                shell2.s6(shell2.r);
                return;
            }
            default: { // 29
                J4 shell = this.b;
                shell.N6("boot", !shell.a1.getBoolean("boot", true));
                return;
            }
        }
    }
}
