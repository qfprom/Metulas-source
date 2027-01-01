package o;

import android.widget.FrameLayout;

// Decompiled from o/J. Names are the obfuscated ones.
// Runnable for a browser page.
public final class J implements Runnable {
    public final int a;
    public final f0 b;
    public final c0 c;
    public final String d;

    // Keeps the values for run().
    public J(f0 f0Obj, c0 c0Obj, String text, int n) {
        this.a = n;
        this.b = f0Obj;
        this.c = c0Obj;
        this.d = text;
    }

    // Shows a tab; waits for the view if it is not there yet.
    public final void run() {
        switch (this.a) {
            case 0: {
                this.b.d(this.c, this.d);
                return;
            }
            default: { // 1
                f0 f0Obj = this.b;
                FrameLayout frameLayout = f0Obj.f;
                c0 c0Obj = this.c;
                String text = this.d;
                if (frameLayout == null) {
                    J jObj = new J(f0Obj, c0Obj, text, 0);
                    U1 u1Obj = f0Obj.a;
                    u1Obj.f(jObj);
                } else {
                    f0Obj.d(c0Obj, text);
                }
                return;
            }
        }
    }
}
