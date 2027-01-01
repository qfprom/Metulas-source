package o;

import android.graphics.Bitmap;
import com.stormwiwormpi.metulas.MainActivity;
import java.nio.ByteBuffer;

/** New environment thumbnail from the native code. a = MainActivity, b = environment, c = RGBA, d x e = size. */
public final class u1 implements Runnable {
    public final MainActivity a;
    public final int b;
    public final byte[] c;
    public final int d;
    public final int e;

    public u1(MainActivity activity, int environment, byte[] pixels, int width, int height) {
        this.a = activity;
        this.b = environment;
        this.c = pixels;
        this.d = width;
        this.e = height;
    }

    // Stores the picture in J4.Z4 and as a file (h case 7), draws three panels again. No pixels: J4.a5 = failed.
    @Override
    public final void run() {
        J4 app = this.a.a;
        if (this.b < 0 || this.b >= app.s3()) {
            return;
        }
        if (this.c == null) {
            app.a5[this.b] = true;
            return;
        }
        Bitmap picture = Bitmap.createBitmap(this.d, this.e, Bitmap.Config.ARGB_8888);
        picture.copyPixelsFromBuffer(ByteBuffer.wrap(this.c));
        app.Z4[this.b] = picture;
        new Thread(new h(app, this.b, picture, 7), "metulas-thumb-save").start();
        for (int index = 0; index < 3; index++) {
            app.R4(J4.L9[index]);
        }
    }
}
