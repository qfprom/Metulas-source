package o;

import com.stormwiwormpi.metulas.NotifListener;

// Shared lambda class: 30 actions on one friend (o.R4), chosen by field a. Suggested name: FriendAction.
public final class Q2 implements Runnable {
    public final int a;
    public final J4 b;
    public final R4 c;

    // Stores the values.
    public Q2(J4 shell, R4 friend, int n) {
        this.a = n;
        this.b = shell;
        this.c = friend;
    }

    // Runs the action that field a selects.
    public final void run() {
        switch (this.a) {
            case 0: {
                this.b.q6();
                this.b.e1 = null;
                NotifListener.i(this.b.X0);
                this.b.Y0.f(0.9f, "oculus_parties_connected.ogg", false);
                this.b.A7 = this.c.b;
                this.b.f1 = this.c.a;
                this.b.j7 = false;
                this.b.f7 = false;
                this.b.d7 = 0;
                T4 social = this.b.d1;
                if (social != null) {
                    social.t = 0;
                }
                this.b.M6(false);
                T4 social2 = this.b.d1;
                if (social2 != null) {
                    social2.a(this.c);
                }
                this.b.p5(D4.n);
                this.b.a7 = 0;
                this.b.g7 = true;
                this.b.R4(1);
                this.b.R4(this.b.N3);
                return;
            }
            case 1: {
                this.b.p5(D4.n);
                this.b.D7 = this.c.a;
                this.b.R4(this.b.N3);
                return;
            }
            case 2: {
                this.b.I7.add(this.c.a);
                this.b.Y0.g("ui_disappear.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            case 3: {
                J4.U(this.b, this.c);
                return;
            }
            case 4: {
                J4.M(this.b, this.c);
                return;
            }
            case 5: {
                J4.R(this.b, this.c);
                return;
            }
            case 6: {
                this.b.d1.k(this.c);
                this.b.R4(this.b.N3);
                return;
            }
            case 7: {
                this.b.d1.b(this.c);
                this.b.U6("You and @" + this.c.b + " are now friends");
                return;
            }
            case 8: {
                this.b.d1.k(this.c);
                return;
            }
            case 9: {
                J4.A(this.b, this.c);
                return;
            }
            case 10: {
                J4.T(this.b, this.c);
                return;
            }
            case 11: {
                T4 social3 = this.b.d1;
                if (social3 != null) {
                    social3.b(this.c);
                }
                this.b.Y0.g("ui_success_01.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            case 12: {
                T4 social4 = this.b.d1;
                if (social4 != null) {
                    social4.k(this.c);
                }
                this.b.Y0.g("sfx_back.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            case 13: {
                this.b.getClass();
                String str = this.c.a;
                this.b.z7 = str;
                this.b.X = 1;
                T4 social5 = this.b.d1;
                if (social5 != null) {
                    social5.N(str);
                }
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            case 14: {
                this.b.Y0.g("sv_select.ogg");
                this.b.v7(this.c.b);
                this.b.X = 2;
                this.b.R4(this.b.N3);
                return;
            }
            case 15: {
                J4.C(this.b, this.c);
                return;
            }
            case 16: {
                J4.r(this.b, this.c);
                return;
            }
            case 17: {
                this.b.getClass();
                this.b.v7(this.c.b);
                this.b.p5(D4.n);
                return;
            }
            case 18: {
                this.b.getClass();
                this.b.v7(this.c.b);
                return;
            }
            case 19: {
                T4 social6 = this.b.d1;
                if (social6 != null) {
                    social6.b(this.c);
                }
                this.b.R4(this.b.N3);
                return;
            }
            case 20: {
                this.b.getClass();
                String str2 = this.c.a;
                this.b.z7 = str2;
                this.b.S = 1;
                T4 social7 = this.b.d1;
                if (social7 != null) {
                    social7.N(str2);
                }
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            case 21: {
                this.b.getClass();
                this.b.v7(this.c.b);
                this.b.S = 2;
                this.b.R4(this.b.N3);
                return;
            }
            case 22: {
                this.b.d1.b(this.c);
                this.b.U6("You and @" + this.c.b + " are now friends");
                this.b.R4(this.b.N3);
                return;
            }
            case 23: {
                this.b.getClass();
                this.b.D7 = this.c.a;
                this.b.R4(this.b.N3);
                return;
            }
            case 24: {
                this.b.l7 = false;
                String str3 = this.c.a;
                this.b.z7 = str3;
                this.b.h2 = 0.0f;
                T4 social8 = this.b.d1;
                if (social8 != null) {
                    social8.N(str3);
                }
                this.b.R4(this.b.N3);
                return;
            }
            case 25: {
                this.b.getClass();
                this.b.v7(this.c.b);
                return;
            }
            case 26: {
                this.b.getClass();
                this.b.v7(this.c.b);
                this.b.a7 = 2;
                this.b.g7 = false;
                this.b.R4(this.b.N3);
                return;
            }
            case 27: {
                T4 social9 = this.b.d1;
                if (social9 != null) {
                    social9.k(this.c);
                }
                this.b.R4(this.b.N3);
                return;
            }
            case 28: {
                this.b.getClass();
                if (this.c.k) {
                    return;
                }
                T4 social10 = this.b.d1;
                if (social10 == null) {
                    return;
                }
                social10.h0(this.c);
                a.k("Friend request sent to @", this.c.b, this.b);
                this.b.R4(this.b.N3);
                return;
            }
            default: {
                this.b.a7 = 1;
                this.b.e7 = false;
                String str4 = this.c.a;
                this.b.z7 = str4;
                T4 social11 = this.b.d1;
                if (social11 != null) {
                    social11.N(str4);
                }
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(this.b.N3);
                this.b.R4(1);
                return;
            }
        }
    }
}
