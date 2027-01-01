package o;

import com.stormwiwormpi.metulas.MainActivity;

// Shared lambda class: 0 = browser navigation button, 1 = account row, 2 = boundary page command. Suggested name: NavAccountGuardAction.
public final class B0 implements Runnable {
    public final int a;
    public final boolean b;
    public final int c;
    public final Object d;
    public final Object e;

    // Stores the values.
    public B0(J4 shell, boolean flag, A4 account, int n) {
        this.a = 1;
        this.d = shell;
        this.b = flag;
        this.e = account;
        this.c = n;
    }

    // Stores the values.
    public B0(T0 desktop, boolean flag, int n, f0 browser) {
        this.a = 0;
        this.d = desktop;
        this.b = flag;
        this.c = n;
        this.e = browser;
    }

    // Stores the values.
    public B0(l5 ol5, String str, int n, boolean flag) {
        this.a = 2;
        this.d = ol5;
        this.e = str;
        this.c = n;
        this.b = flag;
    }

    // Runs the action that field a selects.
    public final void run() {
        int n = 5;
        boolean flag = false;
        switch (this.a) {
            case 0: {
                T0 desktop = (T0) this.d;
                if (!this.b) {
                    desktop.getClass();
                    return;
                }
                desktop.a.Y0.g("sv_select.ogg");
                f0 browser = (f0) this.e;
                if (this.c == 0) {
                    browser.b();
                    return;
                }
                if (this.c != 1) {
                    browser.q();
                    return;
                }
                browser.g();
                return;
            }
            case 1: {
                J4 shell = (J4) this.d;
                if (this.b) {
                    shell.getClass();
                    if (((A4) this.e).g) {
                        shell.p5(D4.f);
                        return;
                    }
                }
                shell.g8 = this.c;
                shell.Y0.g("sv_select.ogg");
                shell.R4(shell.N3);
                return;
            }
            default: {
                l5 ol5 = (l5) this.d;
                s1 os1 = ol5.b.i5;
                String str = (String) this.e;
                str.getClass();
                switch (str) {
                    case "radius": {
                        MainActivity.nativeGuardDo(1, 1.0f);
                        break;
                    }
                    case "keep": {
                        float[] floats = os1.b;
                        MainActivity.nativeGuardState(floats);
                        if (this.c == 1) {
                            if (floats[13] > 0.5f) {
                                flag = true;
                            }
                            os1.A(flag);
                        } else {
                            os1.n = true;
                            os1.a.a1.edit().putBoolean("no_boundary", false).putBoolean("guard_on", true).putFloat("guard_floor", floats[4]).apply();
                        }
                        break;
                    }
                    case "step": {
                        if (this.c == 0 && this.b) {
                            os1.q();
                        }
                        int n2 = this.c == 7 ? 2 : this.c != 2 && this.c != 3 ? (this.c == 4 ? 3 : this.c == 5 ? 4 : 0) : 1;
                        boolean flag2 = os1.c == 14;
                        if (n2 == 0) {
                            os1.c = 0;
                            if (!flag2) {
                                break;
                            }
                        } else {
                            os1.c = 14;
                            if (n2 == 1) {
                                n = 2;
                            } else if (n2 != 2) {
                                n = n2 == 4 ? 3 : 4;
                            }
                            os1.f = n;
                        }
                        os1.r();
                        break;
                    }
                    case "clear": {
                        os1.n();
                        break;
                    }
                    case "erase": {
                        MainActivity.nativeGuardDo(2, 0.0f);
                        break;
                    }
                    case "floor": {
                        if (this.c == 1) {
                            MainActivity.nativeGuardDo(3, 1.05f);
                        }
                        break;
                    }
                    case "quick": {
                        os1.getClass();
                        MainActivity.nativeGuardDo(1, 1.0f);
                        MainActivity.nativeGuardState(os1.b);
                        os1.A(true);
                        os1.r();
                        os1.a.h6();
                        break;
                    }
                }
                ol5.i = 0.0;
                return;
            }
        }
    }
}
