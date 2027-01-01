package o;

import android.content.Context;

// Decompiled from o/i1.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Starts a game through n1.
public final class i1 implements Runnable {
    public final n1 a;
    public final Context b;
    public final String c;
    public final float d;
    public final boolean e;
    public final int f;

    // Keeps the values for run().
    public i1(n1 n1Obj, Context context, String text, float f, boolean flag, int n) {
        this.a = n1Obj;
        this.b = context;
        this.c = text;
        this.d = f;
        this.e = flag;
        this.f = n;
    }

    // Calls n1.d with the stored values.
    public final void run() {
        this.a.d(this.b, this.c, this.d, this.e, this.f, 0);
    }
}
