package o;

import android.content.Intent;
import android.util.Log;
import com.stormwiwormpi.metulas.MainActivity;

// Shared lambda class: 30 shell actions with one int value, chosen by field a. Suggested name: ShellIntAction.
public final class R2 implements Runnable {
    public final int a;
    public final J4 b;
    public final int c;

    // Stores the values.
    public R2(J4 shell, int n, int n2) {
        this.a = n2;
        this.b = shell;
        this.c = n;
    }

    // Runs the action that field a selects.
    public final void run() {
        switch (this.a) {
            case 0: {
                this.b.r8 = this.c;
                this.b.u8 = 0.0f;
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(5);
                return;
            }
            case 1: {
                int[] ints = this.b.O0();
                ints[0] = Math.max(0, Math.min(31, this.c));
                this.b.Z5(ints);
                return;
            }
            case 2: {
                if (!this.b.e5 || this.b.j3 || this.b.c3.get() != this.c) {
                    return;
                }
                try {
                    Intent addFlags = new Intent(this.b.X0, MainActivity.class).addFlags(0x30030000);
                    addFlags.putExtra("metulas_dismiss_menu", true);
                    this.b.X0.startActivity(addFlags);
                    this.b.X0.overridePendingTransition(0, 0);
                    return;
                } catch (Exception ex) {
                    Log.w("Metulas", "dismissHeadsetMenu: ".concat(String.valueOf(ex)));
                    return;
                }
            }
            case 3: {
                if (this.b.p8 == this.c) {
                    return;
                }
                this.b.p8 = this.c;
                this.b.q8 = 0;
                this.b.r8 = 0;
                this.b.s8 = 0.0f;
                this.b.u8 = 0.0f;
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(4);
                this.b.R4(5);
                return;
            }
            case 4: {
                this.b.q8 = this.c;
                this.b.r8 = 0;
                this.b.u8 = 0.0f;
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(4);
                this.b.R4(5);
                return;
            }
            case 5: {
                J4.I(this.b, this.c);
                return;
            }
            case 6: {
                this.b.s9 = this.c;
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            case 7: {
                J4.X(this.b, this.c);
                return;
            }
            case 8: {
                this.b.X1 = this.c;
                this.b.l2 = 0.0f;
                this.b.j8 = false;
                this.b.e2 = null;
                this.b.P5 = 0;
                this.b.e8 = false;
                this.b.f8 = false;
                this.b.g8 = -1;
                if (this.b.h5()) {
                    this.b.H2 = 0.0f;
                }
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            case 9: {
                J4.p(this.b, this.c);
                return;
            }
            case 10: {
                block1: {
                    this.b.x = this.c;
                    this.b.A = 0;
                    this.b.Y0.g("v57_dock_click");
                    D4 page;
                    if (this.c == 1) {
                        page = D4.n;
                    } else if (this.c == 2) {
                        page = D4.e;
                    } else {
                        if (this.c != 3) {
                            break block1;
                        }
                        page = D4.j;
                    }
                    this.b.p5(page);
                }
                this.b.R4(1);
                return;
            }
            case 11: {
                this.b.b7 = this.c;
                this.b.C7 = null;
                this.b.R4(this.b.N3);
                return;
            }
            case 12: {
                this.b.a7 = this.c;
                this.b.e7 = false;
                this.b.D7 = null;
                this.b.C7 = null;
                this.b.k7 = false;
                this.b.l7 = false;
                this.b.m7 = false;
                this.b.E7 = null;
                this.b.h2 = 0.0f;
                this.b.R4(this.b.N3);
                return;
            }
            case 13: {
                this.b.V6 = (this.b.V6 + 1) % this.c;
                this.b.R4(this.b.N3);
                return;
            }
            case 14: {
                this.b.X = this.c;
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            case 15: {
                this.b.t5(this.c);
                return;
            }
            case 16: {
                this.b.V[this.c] = false;
                this.b.F0(true);
                return;
            }
            case 17: {
                boolean[] flags = this.b.V;
                flags[this.c] ^= true;
                this.b.Y0.g("v57_dock_grab");
                this.b.U6(flags[this.c] ? "Pinned to Experience" : "Unpinned");
                this.b.R4(this.b.N3);
                return;
            }
            case 18: {
                this.b.Y0.g("sv_select.ogg");
                this.b.B = this.c;
                int n = 2;
                if (this.c == 2) {
                    n = 1;
                } else if (this.c != 0) {
                    n = 0;
                }
                this.b.L8 = n;
                this.b.h2 = 0.0f;
                this.b.R4(this.b.N3);
                return;
            }
            case 19: {
                if (this.b.O8 == 1) {
                    this.b.M8 = this.c;
                } else {
                    this.b.N8 = this.c;
                }
                this.b.O8 = 0;
                this.b.h2 = 0.0f;
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            case 20: {
                this.b.L8 = this.c;
                this.b.S8 = null;
                this.b.O8 = 0;
                this.b.h2 = 0.0f;
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            case 21: {
                this.b.V6 = (this.b.V6 + 1) % this.c;
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            case 22: {
                this.b.I4(this.c);
                return;
            }
            case 23: {
                if (this.b.L != this.c) {
                    this.b.H2 = 0.0f;
                }
                this.b.L = this.c;
                this.b.T = -1;
                this.b.h2 = 0.0f;
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            case 24: {
                this.b.h7 = false;
                T4 social = this.b.d1;
                R4 friend;
                if (social == null) {
                    friend = null;
                } else {
                    String str = this.b.f1;
                    if (str == null) {
                        str = this.b.A7;
                    }
                    friend = social.q(str);
                }
                if (this.c == 0) {
                    this.b.g7 = false;
                    this.b.D7 = friend == null ? this.b.A7 : friend.a;
                } else {
                    String str2;
                    String str3;
                    if (this.c == 1) {
                        str2 = this.b.A7;
                        if (friend == null || social == null) {
                            this.b.o3();
                        } else {
                            social.h(friend);
                        }
                        str3 = "Blocked @";
                    } else {
                        str2 = this.b.A7;
                        str3 = "Reported @";
                    }
                    a.k(str3, str2, this.b);
                }
                this.b.R4(this.b.N3);
                return;
            }
            case 25: {
                this.b.I = (this.b.I + 1) % this.c;
                this.b.Y0.g("sfx_scroll.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            case 26: {
                this.b.G = this.c;
                this.b.H = 0;
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            case 27: {
                int n2 = this.b.H + 1;
                if (n2 >= this.c) {
                    return;
                }
                this.b.H = n2;
                this.b.Y0.g("sfx_scroll.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            case 28: {
                this.b.I = (this.b.I + this.c - 1) % this.c;
                this.b.Y0.g("sfx_scroll.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            default: {
                this.b.h0 = 0;
                this.b.i0 = this.c;
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(this.b.N3);
                return;
            }
        }
    }
}
