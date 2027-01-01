package o;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.RectF;
import java.util.concurrent.Callable;

// Draws an app icon into the cache. Suggested name: RenderIcon.
public final class p4 implements Callable {
    public final J4 a;
    public final s b;

    // Constructor: stores the values.
    public p4(J4 shell, s app) {
        this.a = shell;
        this.b = app;
    }

    // Draws the app tile as a 256 x 256 picture with radius 46 and stores it in J4.O0.
    public final Object call() {
        J4 j4 = this.a;
        j4.getClass();
        Bitmap createBitmap = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        s thes = this.b;
        j4.g0(canvas, new RectF(0.0f, 0.0f, 256.0f, 256.0f), thes, 46.0f, false, 1.0f);
        j4.O0.put(thes.a, createBitmap);
        return createBitmap;
    }
}
