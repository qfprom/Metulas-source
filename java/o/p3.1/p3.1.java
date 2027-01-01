package o;

import com.stormwiwormpi.metulas.MainActivity;

// Callback object that does one of several things, chosen by field a (sliders, results, texts). Suggested name: ShellCallback.
// The class name is o.p3; the folder has the suffix .1 because Windows ignores the letter case.
public final class p3 implements H4, S4 {
    public final int a;
    public final J4 b;

    // Stores the values.
    public p3(J4 shell, int n) {
        this.a = n;
        this.b = shell;
    }

    // Result callback with a text. Suggested name: onResult.
    public void a(String str, boolean flag) {
        this.b.getClass();
        switch (this.a) {
            case 5: {
                this.b.P5(new U3(this.b, flag, str, 5));
                return;
            }
            case 10: {
                this.b.P5(new U3(this.b, flag, str, 4));
                return;
            }
            case 11: {
                this.b.P5(new U3(this.b, flag, str, 6));
                return;
            }
            default: {
                this.b.P5(new U3(this.b, flag, str, 3));
                return;
            }
        }
    }

    // Slider callback: brightness, volume, text size and others. Suggested name: onValue.
    public void b(float f) {
        switch (this.a) {
            case 1: {
                this.b.Q6(f);
                this.b.R4(1);
                return;
            }
            case 2: {
                this.b.J6(f);
                this.b.R4(1);
                return;
            }
            case 3: {
                this.b.Q6(f);
                return;
            }
            case 4: {
                this.b.J6(f);
                return;
            }
            case 5:
            case 10:
            case 11:
            case 15:
            case 16:
            default: {
                break;
            }
            case 6: {
                this.b.getClass();
                float f2 = (float) Math.round((f * 1.5f + 0.5f) * 100.0f) / 100.0f;
                if (Math.abs(f2 - 1.0f) < 0.04f) {
                    f2 = 1.0f;
                }
                this.b.R6(f2);
                return;
            }
            case 7: {
                J4.u(this.b, f);
                return;
            }
            case 8: {
                this.b.Q6(f);
                this.b.R4(this.b.N3);
                this.b.R4(1);
                return;
            }
            case 9: {
                this.b.J6(f);
                this.b.R4(this.b.N3);
                return;
            }
            case 12: {
                this.b.Q6(f);
                this.b.R4(this.b.N3);
                return;
            }
            case 13: {
                this.b.getClass();
                this.b.Q6((float) Math.round(f * 10.0f) / 10.0f);
                this.b.R4(this.b.N3);
                return;
            }
            case 14: {
                this.b.getClass();
                this.b.J6(Math.max(0.1f, (float) Math.round(f * 10.0f) / 10.0f));
                this.b.R4(this.b.N3);
                return;
            }
            case 17: {
                this.b.a1.edit().putFloat("haptics", f).apply();
                this.b.R4(this.b.N3);
                return;
            }
            case 18: {
                this.b.getClass();
                float f3 = 1.0f;
                float f4 = f < 0.5f ? 0.6f * f + 0.7f : a.o(f, 0.5f, 1.6f, 1.0f);
                if (!(Math.abs(f - 0.5f) < 0.05f)) {
                    f3 = f4;
                }
                this.b.i5.a.a1.edit().putFloat("guard_sens", f3).apply();
                MainActivity.nativeGuardDo(5, f3);
                this.b.R4(this.b.N3);
                return;
            }
            case 19: {
                this.b.getClass();
                float f5 = f * 2.0f - 1.0f;
                if (Math.abs(f5) < 0.06f) {
                    f5 = 0.0f;
                }
                this.b.a1.edit().putFloat("audio_balance", f5).apply();
                this.b.R4(this.b.N3);
                return;
            }
        }
        this.b.getClass();
        float f6 = f * 1.5f + 0.5f;
        if (Math.abs(f6 - 1.0f) < 0.04f) {
            f6 = 1.0f;
        }
        this.b.R6((float) Math.round(f6 * 100.0f) / 100.0f);
    }

    // Text callback. Suggested name: onText.
    public void c(String str) {
        switch (this.a) {
            case 0: {
                this.b.getClass();
                this.b.P5(new b2(10, str, this.b));
                return;
            }
            default: {
                this.b.a4 = str;
                this.b.U3.c();
                return;
            }
        }
    }

    // Login result callback. Suggested name: onLogin.
    public void d(String str, boolean flag) {
        this.b.getClass();
        this.b.P5(new U3(this.b, flag, str, 2));
    }
}
