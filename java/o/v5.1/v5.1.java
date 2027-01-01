package o;

// LEFT OUT: Steam. Empty stand-in with the same fields and methods, so that shared code compiles.
public final class v5 {
    public static int N;
    public static int O;
    public static o.v5 P;
    public static android.os.Handler Q;
    public static float[] R;
    public static o.b S;
    public static boolean T;
    public static java.util.HashMap U;
    public static java.util.Map V;
    public static java.util.HashMap W;
    public float[] A;
    public float[] B;
    public int C;
    public int D;
    public int E;
    public long F;
    public boolean G;
    public long H;
    public boolean I;
    public boolean J;
    public boolean K;
    public float L;
    public float M;
    public android.app.Activity a;
    public o.J4 b;
    public o.l5 c;
    public boolean d;
    public boolean e;
    public boolean f;
    public boolean g;
    public boolean h;
    public long i;
    public java.lang.String j;
    public android.graphics.SurfaceTexture k;
    public android.view.Surface l;
    public int m;
    public float[] n;
    public float[] o;
    public float[] p;
    public android.hardware.display.VirtualDisplay q;
    public android.app.Presentation r;
    public android.webkit.WebView s;
    public int t;
    public long u;
    public float v;
    public float w;
    public boolean x;
    public android.view.Surface y;
    public android.view.Surface z;
    public v5(android.app.Activity p0, o.J4 p1) { }
    public static java.lang.String a(o.v5 p0) { return null; }
    public static void b(o.v5 p0, java.lang.String p1) { }
    // Kept, because other parts use it: copies a window (or, without one, a surface) to a bitmap and hands it to the receiver.
    public static void c(android.view.Window window, android.view.Surface surface, int width, int height, java.util.function.Consumer receiver) {
        synchronized (v5.class) {
            if (Q == null) {
                android.os.HandlerThread thread = new android.os.HandlerThread("metulas-copy");
                thread.start();
                Q = new android.os.Handler(thread.getLooper());
            }
        }
        try {
            android.graphics.Bitmap bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888);
            o5 finished = new o5(receiver, bitmap);
            if (window != null) {
                android.view.PixelCopy.request(window, bitmap, finished, Q);
            } else {
                android.view.PixelCopy.request(surface, bitmap, finished, Q);
            }
        } catch (Throwable error) {
            android.util.Log.w("SteamUi", "copy", error);
            receiver.accept(null);
        }
    }
    public static void d(float[] p0, int p1, int p2) { }
    public static java.io.ByteArrayInputStream m(android.content.Context p0, java.lang.String p1) { return null; }
    public static o.b o(android.content.Context p0) { return null; }
    public static java.nio.ByteBuffer p(java.nio.channels.FileChannel p0, long p1, int p2) { return null; }
    public static android.webkit.WebResourceResponse q(java.lang.String p0, java.io.InputStream p1, java.util.Map p2) { return null; }
    public final void e(java.lang.String p0, java.lang.Object[] p1) { }
    public final void f(android.view.Surface p0) { }
    public final void g(android.view.Surface p0, boolean p1) { }
    public final byte[] h(boolean p0) { return null; }
    public final void i(java.nio.ByteBuffer p0) { }
    public final boolean j() { return false; }
    public final void k(java.lang.String p0) { }
    public final void l() { }
    public final void n(android.view.Surface p0) { }
    public final void r(int p0, float p1, float p2, boolean p3, float p4) { }
    public final void s(android.view.Surface p0) { }
    public final int t(int p0, float[] p1) { return 0; }
    public final void u(long p0, int p1, int p2) { }
    public final void v(boolean p0) { }
}
