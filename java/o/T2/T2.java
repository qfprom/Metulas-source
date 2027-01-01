package o;

// Decompiled from o/T2. Names are the obfuscated ones.
// Runnable for switches in the menus. c is the current value.
public final class T2 implements Runnable {
    public final int a;
    public final J4 b;
    public final boolean c;

    // Keeps the values for run().
    public T2(int n, J4 shell, boolean flag) {
        this.a = n;
        this.b = shell;
        this.c = flag;
    }

    // Flips one setting or handles one switch.
    public final void run() {
        String text;
        String text2;
        String text3;
        int n18;
        T4 social2;
        String text4;
        switch (this.a) {
            case 0: {
                J4 shell28 = this.b;
                shell28.a1.edit().putBoolean("show_home_mirror", !this.c).apply();
                shell28.Y0.g("sv_select.ogg");
                shell28.R4(4);
                return;
            }
            case 1: {
                J4 shell27 = this.b;
                shell27.Y0.g("sv_select.ogg");
                shell27.i5.C(this.c);
                return;
            }
            case 2: {
                J4 shell26 = this.b;
                boolean flag4 = this.c;
                if (flag4 && shell26.f9 != null) {
                    shell26.D3 = false;
                    shell26.h9 = 0;
                    social2 = shell26.d1;
                    if (social2 != null) {
                        text4 = "WebXR";
                        social2.r0(text4);
                    }
                } else {
                    if (!flag4) {
                        social2 = shell26.d1;
                        if (social2 != null) {
                            text4 = "In Home";
                            social2.r0(text4);
                        }
                    }
                }
                shell26.R4(shell26.g9);
                return;
            }
            case 3: {
                J4.a(this.b, this.c);
                return;
            }
            case 4: {
                boolean off19 = !this.c;
                J4 shell25 = this.b;
                shell25.N6("night", off19);
                return;
            }
            case 5: {
                this.b.N6("sounds", this.c);
                return;
            }
            case 6: {
                J4 shell24 = this.b;
                int n17 = shell24.P;
                if (this.c) {
                    n18 = 4;
                } else {
                    n18 = 1;
                }
                shell24.P = (n17 + n18) % 5;
                shell24.H2 = 0.0f;
                shell24.Y0.g("sfx_scroll.ogg");
                shell24.R4(shell24.N3);
                return;
            }
            case 7: {
                boolean flag3 = this.c;
                J4 shell23 = this.b;
                shell23.d1.t0(!flag3);
                shell23.Y0.g("sv_select.ogg");
                if (!flag3) {
                    text3 = "Sharing your screen in Party";
                } else {
                    text3 = "Stopped screen sharing";
                }
                shell23.U6(text3);
                shell23.R4(shell23.N3);
                return;
            }
            case 8: {
                boolean off16 = !this.c;
                J4 shell22 = this.b;
                shell22.N6("full_view", off16);
                return;
            }
            case 9: {
                boolean off15 = !this.c;
                J4 shell21 = this.b;
                shell21.N6("hand_tracking", off15);
                return;
            }
            case 10: {
                J4 shell20 = this.b;
                shell20.getClass();
                if (this.c) {
                    text2 = "VideoStop.ogg";
                } else {
                    text2 = "VideoRecord.ogg";
                }
                shell20.Y0.g(text2);
                shell20.b8();
                shell20.R4(shell20.N3);
                shell20.R4(1);
                return;
            }
            case 11: {
                J4 shell19 = this.b;
                shell19.a1.edit().putBoolean("show_home_mirror", !this.c).apply();
                shell19.Y0.g("sv_select.ogg");
                shell19.R4(shell19.N3);
                return;
            }
            case 12: {
                J4 shell18 = this.b;
                shell18.u = this.c ? 1 : 0;
                shell18.l2 = 0.0f;
                shell18.Y0.g("sfx_back.ogg");
                shell18.R4(shell18.N3);
                return;
            }
            case 13: {
                boolean off14 = !this.c;
                J4 shell17 = this.b;
                shell17.N6("v17_tracking", off14);
                return;
            }
            case 14: {
                boolean off13 = !this.c;
                J4 shell16 = this.b;
                shell16.N6("v17_rec_dot", off13);
                return;
            }
            case 15: {
                boolean off12 = !this.c;
                J4 shell15 = this.b;
                shell15.N6("sounds", off12);
                return;
            }
            case 16: {
                boolean off11 = !this.c;
                J4 shell14 = this.b;
                shell14.N6("hover_sounds", off11);
                return;
            }
            case 17: {
                boolean off10 = !this.c;
                J4 shell13 = this.b;
                shell13.P6("hand_tracking", off10);
                return;
            }
            case 18: {
                boolean off9 = !this.c;
                J4 shell12 = this.b;
                shell12.N6("v17_auto_hands", off9);
                return;
            }
            case 19: {
                boolean flag2 = this.c;
                J4 shell11 = this.b;
                shell11.N6("v17_pt_shortcut", !flag2);
                if (!flag2) {
                    shell11.w = true;
                }
                shell11.R4(shell11.N3);
                return;
            }
            case 20: {
                boolean off8 = !this.c;
                J4 shell10 = this.b;
                shell10.N6("v17_multi_win", off8);
                return;
            }
            case 21: {
                boolean off7 = !this.c;
                J4 shell9 = this.b;
                shell9.P6("night", off7);
                return;
            }
            case 22: {
                J4 shell8 = this.b;
                shell8.N6("sounds", this.c);
                shell8.Y0.g("sv_select.ogg");
                shell8.R4(shell8.N3);
                return;
            }
            case 23: {
                boolean off6 = !this.c;
                J4 shell7 = this.b;
                shell7.P6("auto_sw_upd", off6);
                return;
            }
            case 24: {
                boolean off5 = !this.c;
                J4 shell6 = this.b;
                shell6.P6("auto_sec_upd", off5);
                return;
            }
            case 25: {
                J4 shell5 = this.b;
                T4 social = shell5.d1;
                if (social != null) {
                    boolean flag = this.c;
                    social.t0(!flag);
                    shell5.Y0.g("sv_select.ogg");
                    if (!flag) {
                        text = "Sharing your screen in call";
                    } else {
                        text = "Stopped screen sharing";
                    }
                    shell5.U6(text);
                    shell5.R4(7);
                    shell5.R4(shell5.N3);
                } else {
                    shell5.p5(D4.e);
                }
                return;
            }
            case 26: {
                boolean off4 = !this.c;
                J4 shell4 = this.b;
                shell4.P6("$autostart", off4);
                return;
            }
            case 27: {
                boolean off3 = !this.c;
                J4 shell3 = this.b;
                shell3.P6("bold_text", off3);
                return;
            }
            case 28: {
                boolean off2 = !this.c;
                J4 shell2 = this.b;
                shell2.P6("high_contrast", off2);
                return;
            }
            case 30: // not in the original: no boundary
                this.b.P6("no_boundary", !this.c);
                return;
            default: { // 29
                boolean off = !this.c;
                J4 shell = this.b;
                shell.P6("screen_reader", off);
                return;
            }
        }
    }
}
