package o;

import android.graphics.Bitmap;
import android.os.SystemClock;

// Turns one RGBA camera/share frame into a bitmap and a JPEG for the call. Suggested name: ShareFrameAction.
// The class name is o.b3; the folder has the suffix .1 because Windows ignores the letter case.
public final class b3 implements Runnable {
    public final J4 a;
    public final int b;
    public final int c;
    public final byte[] d;
    public final boolean e;

    // Stores the values.
    public b3(J4 shell, int n, int n2, byte[] bytes, boolean flag) {
        this.a = shell;
        this.b = n;
        this.c = n2;
        this.d = bytes;
        this.e = flag;
    }

    // Runs the action.
    public final void run() {
        this.a.getClass();
        try {
            int[] ints = this.a.u7;
            if (ints == null || ints.length != this.b * this.c) {
                this.a.u7 = new int[this.b * this.c];
            }
            int[] ints2 = this.a.u7;
            for (int i = 0; i < this.c; i++) {
                int n = (this.c - 1 - i) * this.b * 4;
                int n2 = i * this.b;
                for (int j = 0; j < this.b; j++) {
                    int n3 = j * 4 + n;
                    ints2[n2 + j] = this.d[n3 + 2] & 0xff | ((this.d[n3] & 0xff) << 16 | 0xff000000 | (this.d[n3 + 1] & 0xff) << 8);
                }
            }
            Bitmap bitmap = this.a.v7;
            if (bitmap == null || bitmap.isRecycled() || this.a.v7.getWidth() != this.b || this.a.v7.getHeight() != this.c) {
                this.a.v7 = Bitmap.createBitmap(this.b, this.c, Bitmap.Config.ARGB_8888);
            }
            this.a.v7.setPixels(ints2, 0, this.b, 0, 0, this.b, this.c);
            this.a.w7.reset();
            this.a.v7.compress(Bitmap.CompressFormat.JPEG, this.e ? 68 : 48, this.a.w7);
            T4 social = this.a.d1;
            Bitmap bitmap2 = this.a.v7;
            if (social.C) {
                Object obj = social.B;
                synchronized (obj) {
                    social.E = bitmap2;
                }
            }
            this.a.d1.V(this.a.w7.toByteArray());
            long uptimeMillis = SystemClock.uptimeMillis();
            if (uptimeMillis - this.a.y7 >= 33L) {
                this.a.y7 = uptimeMillis;
                this.a.P5(new q3(this.a, 27));
            }
        } catch (Throwable ignored) {
            this.a.s7.set(false);
            return;
        }
        this.a.s7.set(false);
    }
}
