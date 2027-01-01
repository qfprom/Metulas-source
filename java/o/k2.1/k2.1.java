package o;

// State of one tracked hand with filters. Suggested name: TrackedHand.
// The class name is o.k2; the folder has the suffix .1 because Windows ignores the letter case.
public final class k2 {
    public final i2 A;
    public final i2 B;
    public final i2 C;
    public final float[] D;
    public float E;
    public float F;
    public float G;
    public boolean a;
    public boolean b;
    public boolean c;
    public boolean d;
    public boolean e;
    public boolean f;
    public boolean g;
    public float h;
    public float i;
    public float j;
    public float k;
    public float l;
    public float m;
    public long n;
    public long o;
    public int p;
    public int q;
    public int r;
    public int s;
    public int t;
    public int u;
    public int v;
    public int w;
    public float x;
    public float y;
    public final float[] z;

    // Stores the values.
    public k2() {
        this.q = -1;
        this.z = new float[42];
        this.A = new i2(2, 1.6f, 14.0f);
        this.B = new i2(1, 0.5f, 3.0f);
        this.C = new i2(63, 2.2f, 22.0f);
        this.D = new float[63];
    }

    // Clears the hand state. Suggested name: reset.
    public final void a() {
        this.g = false;
        this.f = false;
        this.e = false;
        this.d = false;
        this.c = false;
        this.b = false;
        this.a = false;
        this.x = 0.0f;
        this.m = 0.0f;
        this.l = 0.0f;
        this.w = 0;
        this.v = 0;
        this.u = 0;
        this.t = 0;
        this.s = 0;
        this.r = 0;
        this.p = 0;
        this.q = -1;
        this.C.e = false;
        this.B.e = false;
        this.A.e = false;
    }
}
