package o;

import android.graphics.RectF;

// Shared lambda class: 0 = set game volume, 1 = open the time zone list, 2 = drag value. Suggested name: FloatPairAction.
public final class G1 implements Runnable {
    public final int a;
    public final float b;
    public final float c;
    public final Object d;

    // Stores the values.
    public G1(Object obj, float f, float f2, int n) {
        this.a = n;
        this.d = obj;
        this.b = f;
        this.c = f2;
    }

    // Runs the action that field a selects.
    public final void run() {
        switch (this.a) {
            case 0: {
                M1 oM1 = (M1) this.d;
                oM1.getClass();
                try {
                    if (oM1.b != null && oM1.e) {
                        oM1.b.setVolume(this.b, this.c);
                    }
                } catch (Throwable ignored) {
                }
                return;
            }
            case 1: {
                J4 shell = (J4) this.d;
                if ("tz_idx".equals(shell.e2)) {
                    shell.e2 = null;
                } else {
                    shell.e2 = "tz_idx";
                    shell.f2 = J4.fa;
                    shell.d2 = 0;
                    shell.g2 = new RectF(this.b - 380.0f, 18.0f + this.c, this.b, this.c + 78.0f);
                }
                shell.Y0.g("sv_select.ogg");
                shell.R4(shell.N3);
                return;
            }
            default: {
                y5 oy5 = ((u5) this.d).a.b.o6;
                if (!oy5.c || oy5.d != 64) {
                    return;
                }
                if (this.b < 0.0f) {
                    oy5.l();
                    return;
                }
                oy5.f = this.b;
                oy5.g = this.c;
                return;
            }
        }
    }
}
