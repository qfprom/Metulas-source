package o;

import android.app.ActivityManager;
import android.os.SystemClock;

// Decompiled from o/F3. Names are the obfuscated ones.
// Runnable for menu clicks that carry a number.
public final class F3 implements Runnable {
    public final int a;
    public final J4 b;
    public final int c;

    // Keeps the values for run().
    public F3(J4 shell, int n, int n2) {
        this.a = n2;
        this.b = shell;
        this.c = n;
    }

    // Sets one menu field to c, plays a sound and redraws.
    public final void run() {
        int n7;
        int n11;
        switch (this.a) {
            case 0: {
                J4 shell28 = this.b;
                shell28.h0 = 0;
                int n10 = this.c;
                n11 = 8;
                if (n10 != 7) {
                    n11 = n10 % 8;
                }
                shell28.i0 = n11;
                shell28.h2 = 0.0f;
                shell28.Y0.g("sv_select.ogg");
                shell28.R4(shell28.N3);
                return;
            }
            case 1: {
                J4 shell27 = this.b;
                shell27.i0 = this.c;
                shell27.h2 = 0.0f;
                shell27.Y0.g("sv_select.ogg");
                shell27.R4(shell27.N3);
                return;
            }
            case 2: {
                J4 shell26 = this.b;
                shell26.l0 = this.c;
                shell26.h2 = 0.0f;
                shell26.Y0.g("sv_select.ogg");
                shell26.R4(shell26.N3);
                return;
            }
            case 3: {
                J4 shell25 = this.b;
                int n9 = this.c;
                shell25.h0 = n9;
                shell25.h2 = 0.0f;
                if (n9 == 3) {
                    shell25.v5("store_search", null);
                } else {
                    if (n9 == 5) {
                        shell25.V3.e();
                    }
                }
                shell25.Y0.g("sv_select.ogg");
                shell25.R4(shell25.N3);
                return;
            }
            case 4: {
                J4 shell24 = this.b;
                shell24.O = this.c;
                shell24.l2 = 0.0f;
                shell24.Y0.g("sv_select.ogg");
                shell24.R4(shell24.N3);
                return;
            }
            case 5: {
                J4.s(this.b, this.c);
                return;
            }
            case 6: {
                this.b.R4(this.c);
                return;
            }
            case 7: {
                J4 shell = this.b;
                int value = this.c;
                if (shell.X2 && shell.e5 && value > 0) {
                    return;
                }
                shell.Y2 = SystemClock.uptimeMillis();
                shell.b3.post(new V3(shell, 8));
                try {
                    ((ActivityManager) shell.X0.getSystemService("activity")).moveTaskToFront(shell.X0.getTaskId(), 0);
                } catch (Throwable ignored) {
                }
                return;
            }
            case 8: {
                J4 shell22 = this.b;
                shell22.S = this.c;
                shell22.h2 = 0.0f;
                shell22.Y0.g("sv_select.ogg");
                shell22.R4(shell22.N3);
                return;
            }
            case 9: {
                J4 shell21 = this.b;
                int n6 = shell21.J7;
                n7 = this.c;
                if (n6 == n7) {
                    n7 = -1;
                }
                shell21.J7 = n7;
                shell21.Y0.g("sv_select.ogg");
                shell21.R4(shell21.N3);
                return;
            }
            case 10: {
                J4 shell20 = this.b;
                shell20.a1.edit().putInt("av_id", this.c).putBoolean("show_home_mirror", true).apply();
                shell20.L7();
                shell20.B6();
                shell20.Y0.g("sv_select.ogg");
                shell20.R4(shell20.N3);
                return;
            }
            case 11: {
                J4 shell19 = this.b;
                shell19.p9 = this.c;
                shell19.r9 = false;
                shell19.h2 = 0.0f;
                shell19.Y0.g("sv_select.ogg");
                shell19.R4(shell19.N3);
                return;
            }
            case 12: {
                J4 shell18 = this.b;
                int n4 = shell18.q9 - 1;
                int n5 = this.c;
                shell18.q9 = (n4 + n5) % n5;
                shell18.Y0.g("sv_select.ogg");
                shell18.R4(shell18.N3);
                return;
            }
            case 13: {
                J4 shell17 = this.b;
                shell17.q9 = (shell17.q9 + 1) % this.c;
                shell17.Y0.g("sv_select.ogg");
                shell17.R4(shell17.N3);
                return;
            }
            case 14: {
                J4 shell16 = this.b;
                shell16.V5 = this.c;
                shell16.R5 = true;
                shell16.Y0.g("sv_select.ogg");
                shell16.R4(shell16.N3);
                return;
            }
            case 15: {
                J4 shell15 = this.b;
                shell15.S5 = this.c;
                shell15.Q5 = false;
                shell15.Y0.g("sv_select.ogg");
                shell15.R4(shell15.N3);
                return;
            }
            case 16: {
                J4 shell14 = this.b;
                shell14.U5 = this.c;
                shell14.Y0.g("sv_select.ogg");
                shell14.R4(shell14.N3);
                return;
            }
            case 17: {
                J4 shell13 = this.b;
                shell13.y = this.c;
                shell13.h2 = 0.0f;
                shell13.Y0.g("sv_select.ogg");
                shell13.R4(shell13.N3);
                return;
            }
            case 18: {
                J4 shell12 = this.b;
                shell12.M8 = this.c;
                shell12.O8 = 0;
                shell12.h2 = 0.0f;
                shell12.Y0.g("sv_select.ogg");
                shell12.R4(shell12.N3);
                return;
            }
            case 19: {
                J4 shell11 = this.b;
                shell11.N8 = this.c;
                shell11.O8 = 0;
                shell11.h2 = 0.0f;
                shell11.Y0.g("sv_select.ogg");
                shell11.R4(shell11.N3);
                return;
            }
            case 20: {
                J4 shell10 = this.b;
                shell10.u = this.c;
                shell10.w = false;
                shell10.e2 = null;
                shell10.l2 = 0.0f;
                shell10.Y0.g("sv_select.ogg");
                shell10.R4(shell10.N3);
                return;
            }
            case 21: {
                J4 shell9 = this.b;
                shell9.K = this.c;
                shell9.l2 = 0.0f;
                shell9.Y0.g("sv_select.ogg");
                shell9.R4(shell9.N3);
                return;
            }
            case 22: {
                J4 shell8 = this.b;
                shell8.t = this.c;
                shell8.h2 = 0.0f;
                shell8.a2 = 0;
                shell8.Y0.g("sv_select.ogg");
                shell8.R4(shell8.N3);
                return;
            }
            case 23: {
                J4 shell7 = this.b;
                int n2 = shell7.a2;
                int n3 = this.c;
                if (n2 == 1) {
                    shell7.Y1 = n3;
                } else {
                    shell7.Z1 = n3;
                }
                shell7.a2 = 0;
                shell7.h2 = 0.0f;
                shell7.Y0.g("sv_select.ogg");
                shell7.R4(shell7.N3);
                return;
            }
            case 24: {
                J4 shell6 = this.b;
                shell6.z = this.c;
                shell6.Y0.g("sv_select.ogg");
                shell6.R4(shell6.N3);
                return;
            }
            case 25: {
                J4 shell5 = this.b;
                shell5.i8 = this.c;
                shell5.Y0.g("sv_select.ogg");
                shell5.R4(shell5.N3);
                return;
            }
            case 26: {
                J4 shell4 = this.b;
                shell4.v = this.c;
                shell4.Y0.g("sv_select.ogg");
                shell4.R4(shell4.N3);
                return;
            }
            case 27: {
                J4 shell3 = this.b;
                shell3.W = this.c;
                shell3.l2 = 0.0f;
                shell3.Y0.g("sv_select.ogg");
                shell3.R4(shell3.N3);
                return;
            }
            case 28: {
                J4 shell2 = this.b;
                shell2.E = this.c;
                shell2.F = 0;
                shell2.H2 = 0.0f;
                shell2.Y0.g("sv_select.ogg");
                shell2.R4(shell2.N3);
                return;
            }
            default: { // 29
                J4 shell = this.b;
                int n = shell.F + 1;
                if (n < this.c) {
                    shell.F = n;
                    shell.H2 = 0.0f;
                    shell.Y0.g("sfx_scroll.ogg");
                    shell.R4(shell.N3);
                }
                return;
            }
        }
    }
}
