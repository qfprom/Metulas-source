package o;

import android.graphics.Bitmap;
import android.view.PixelCopy;
import java.util.function.Consumer;

/** Lambda: result of a PixelCopy into a bitmap. */
public final class o5 implements PixelCopy.OnPixelCopyFinishedListener {
    public final Consumer a;
    public final Bitmap b;

    public o5(Consumer consumer, Bitmap bitmap) {
        this.a = consumer;
        this.b = bitmap;
    }

    // Gives the bitmap (null on error) to the consumer and recycles it afterwards.
    @Override
    public final void onPixelCopyFinished(int result) {
        try {
            this.a.accept(result == 0 ? this.b : null);
        } finally {
            this.b.recycle();
        }
    }
}
