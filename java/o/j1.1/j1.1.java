package o;

import android.content.Context;

/** Next try of n1.d with the same values; g = tries so far. */
public final class j1 implements Runnable {
    public final n1 a;
    public final Context b;
    public final String c;
    public final float d;
    public final boolean e;
    public final int f;
    public final int g;

    public j1(n1 owner, Context context, String name, float value, boolean flag, int number, int tries) {
        this.a = owner;
        this.b = context;
        this.c = name;
        this.d = value;
        this.e = flag;
        this.f = number;
        this.g = tries;
    }

    // Calls n1.d with g + 1.
    @Override
    public final void run() {
        this.a.d(this.b, this.c, this.d, this.e, this.f, this.g + 1);
    }
}
