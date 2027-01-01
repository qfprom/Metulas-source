package o;

import android.graphics.Bitmap;
import android.media.Image;
import android.media.ImageReader;
import android.util.Log;
import java.nio.ByteBuffer;

/** New image from an ImageReader; a = 0: virtual display (U1), other: hand camera (m2). Suggested name: ImageListener. */
public final class R1 implements ImageReader.OnImageAvailableListener {
    public final int a;
    public final Object b;

    // Keeps the owner and the case number.
    public R1(Object owner, int which) {
        this.a = which;
        this.b = owner;
    }

    // Copies the picture out of the reader and hands it to the owner.
    @Override
    public final void onImageAvailable(ImageReader reader) {
        switch (this.a) {
            case 0:
                displayImage((U1) this.b, reader);
                return;
            default:
                cameraImage((m2) this.b, reader);
        }
    }

    // Body of case 0 (inline in the original). Puts the picture in a free bitmap of U1.j, makes it the
    // newest one (U1.k) and calls U1.d. U1.l is the bitmap in use by the drawing side.
    private static void displayImage(U1 display, ImageReader reader) {
        try (Image image = reader.acquireLatestImage()) {
            if (image == null || display.o) {
                return;
            }
            Image.Plane plane = image.getPlanes()[0];
            int bytes = plane.getRowStride() * display.b;
            int width = plane.getRowStride() / plane.getPixelStride();
            ByteBuffer pixels = plane.getBuffer();
            if (display.m == null || display.m.capacity() < bytes) {
                display.m = ByteBuffer.allocateDirect(bytes);
            }
            display.m.clear();
            pixels.rewind();
            display.m.put(pixels);
            display.m.rewind();
            Bitmap target;
            synchronized (display.i) {
                int n = 0;
                while (n < display.j.length) {
                    Bitmap used = display.j[n];
                    if (used == null || (used != display.k && used != display.l)) {
                        break;
                    }
                    n++;
                }
                if (n == display.j.length) {
                    return;
                }
                if (display.j[n] == null || display.j[n].getWidth() != width) {
                    display.j[n] = Bitmap.createBitmap(width, display.b, Bitmap.Config.ARGB_8888);
                }
                target = display.j[n];
            }
            target.copyPixelsFromBuffer(display.m);
            synchronized (display.i) {
                display.k = target;
            }
            display.d.run();
        } catch (Exception e) {
            // This picture is skipped.
        }
    }

    // Body of the other case (inline in the original). Copies the three YUV planes into m2.Q, works out the
    // rotation and runs the hand models (m2.k). The first error is logged once.
    private static void cameraImage(m2 hands, ImageReader reader) {
        Image image = null; // null again as soon as it is closed
        try {
            image = reader.acquireLatestImage();
            if (image == null) {
                return;
            }
            if (!hands.m || !hands.k) {
                return;
            }
            hands.g();
            if (!hands.w || hands.t == null || hands.u == null) {
                return;
            }
            Image.Plane[] planes = image.getPlanes();
            if (planes.length < 3) {
                return;
            }
            hands.Q.d = image.getWidth();
            hands.Q.e = image.getHeight();
            hands.Q.f = planes[0].getRowStride();
            hands.Q.g = planes[0].getPixelStride();
            hands.Q.h = planes[1].getRowStride();
            hands.Q.i = planes[1].getPixelStride();
            hands.Q.a = m2.d(planes[0].getBuffer(), hands.Q.a);
            hands.Q.b = m2.d(planes[1].getBuffer(), hands.Q.b);
            hands.Q.c = m2.d(planes[2].getBuffer(), hands.Q.c);
            hands.Q.t = image.getTimestamp();
            image.close();
            image = null;
            j2 frame = hands.Q;
            int screen = hands.q == 1 ? 90 : hands.q == 2 ? 180 : hands.q == 3 ? 270 : 0;
            boolean front = hands.r;
            int rotation = front ? (hands.s + screen) % 360 : ((hands.s - screen) + 360) % 360;
            frame.b(rotation, front);
            frame.r = frame.j < frame.k ? hands.T : hands.S;
            frame.s = frame.j < frame.k ? hands.S : hands.T;
            hands.k(frame, hands.r);
        } catch (Throwable t) {
            if (!hands.U) {
                hands.U = true;
                Log.w("MetulasHands", "frame failed", t);
            }
        } finally {
            if (image != null) {
                image.close();
            }
        }
    }
}
