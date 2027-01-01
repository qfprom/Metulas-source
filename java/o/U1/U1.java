package o;

import android.app.Activity;
import android.app.Presentation;
import android.graphics.Bitmap;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.ImageReader;
import android.os.Handler;
import android.os.HandlerThread;
import android.view.KeyEvent;
import android.view.Surface;
import com.stormwiwormpi.metulas.WindowLink;
import java.nio.ByteBuffer;

// Decompiled from o/U1. Names are the obfuscated ones.
// Hidden window whose picture is drawn in the menu. Suggested name: OffscreenWindow.
public final class U1 {
    public final int a; // width
    public final int b; // height
    public final Activity c; // activity
    public final Runnable d; // called for each new picture
    public final HandlerThread e; // picture thread
    public final ImageReader f; // image reader
    public final VirtualDisplay g; // virtual display, null for an app window
    public Presentation h; // window
    public final Object i; // lock for the pictures
    public final Bitmap[] j; // picture buffers
    public Bitmap k; // newest picture
    public Bitmap l; // picture in use
    public ByteBuffer m;
    public long n;
    public volatile boolean o; // closed
    public volatile int p; // id of the app window, -1 = none
    public final boolean q; // shows another app through WindowLink
    public volatile Surface r; // target surface
    public volatile int s; // its width
    public volatile int t; // its height

    // Window with views of this app.
    public U1(Activity activity, int width, int height, Runnable onFrame) {
        this.i = new Object();
        this.j = new Bitmap[3];
        this.p = -1;
        this.q = false; // not set in the smali, so the default value
        this.c = activity;
        this.a = width;
        this.b = height;
        this.d = onFrame;
        HandlerThread thread = new HandlerThread("metulas-offscreen");
        this.e = thread;
        thread.start();
        ImageReader reader = ImageReader.newInstance(width, height, 1, 3);
        this.f = reader;
        reader.setOnImageAvailableListener(new R1(this, 0), new Handler(thread.getLooper()));
        VirtualDisplay display = null;
        try {
            DisplayManager manager = (DisplayManager) activity.getSystemService("display");
            if (manager != null) {
                display = manager.createVirtualDisplay("metulas-offscreen", width, height, 240, reader.getSurface(), 8);
            }
        } catch (Throwable ignored) {
        }
        this.g = display;
    }

    // Window for another app, opened through WindowLink.
    public U1(Activity activity, int width, int height, O3 onFrame, String app, o3 onResult) {
        this.i = new Object();
        this.j = new Bitmap[3];
        this.p = -1;
        this.c = activity;
        this.a = width;
        this.b = height;
        this.d = onFrame;
        this.q = true;
        this.g = null;
        HandlerThread handlerThread = new HandlerThread("metulas-app-window");
        this.e = handlerThread;
        handlerThread.start();
        ImageReader imageReader = ImageReader.newInstance(width, height, 1, 3);
        this.f = imageReader;
        Handler handler = new Handler(handlerThread.getLooper());
        imageReader.setOnImageAvailableListener(new R1(this, 0), handler);
        handler.post(new m0(this, width, height, app, onResult));
    }

    // Takes the newest picture and marks it as in use.
    public final Bitmap a() {
        synchronized (this.i) {
            Bitmap latest = this.k;
            this.l = latest;
            return latest;
        }
    }

    // Draws directly to a 2048 x 1024 surface.
    public final void b(Surface surface) {
        if (!this.q && !this.o) {
            this.r = surface;
            this.s = 2048;
            this.t = 1024;
            this.c.runOnUiThread(new O(this, surface, 17));
        }
    }

    // Sends a key.
    public final void c(KeyEvent keyEvent) {
        if (!this.q) {
            this.c.runOnUiThread(new O(this, keyEvent, 15));
            return;
        }
        if (this.p >= 0) {
            WindowLink.c(4, new R5(this.p, keyEvent), false);
        }
    }

    // Closes the window.
    public final void d() {
        this.o = true;
        if (!this.q) {
            this.c.runOnUiThread(new S1(this, 1));
            return;
        }
        if (this.p >= 0) {
            WindowLink.c(6, new M5(this.p), false);
        }
        this.p = -1;
        new Handler(this.e.getLooper()).postDelayed(new S1(this, 0), 300L);
    }

    // Gives a picture back.
    public final void e(Bitmap bitmap) {
        synchronized (this.i) {
            if (this.l == bitmap) {
                this.l = null;
            }
        }
    }

    // Runs on the UI thread.
    public final void f(Runnable runnable) {
        this.c.runOnUiThread(runnable);
    }

    // Scrolls. UNSURE: order x, y, amount.
    public final void g(float f, float f2, float f3) {
        if (!this.q) {
            this.c.runOnUiThread(new Q1(this, f, f2, f3));
            return;
        }
        if (this.p >= 0) {
            WindowLink.c(3, new P5(this.p, f, f2, f3), false);
        }
    }

    // Sends a pointer event.
    public final void h(int n, float f, float f2) {
        if (!this.q) {
            this.c.runOnUiThread(new T1(this, n, f, f2));
            return;
        }
        if (this.p >= 0) {
            WindowLink.c(2, new N5(this.p, f, f2, n), false);
        }
    }

    // Draws to the surface again.
    public final void i() {
        if (!this.o && !this.q) {
            Surface surface = this.r;
            int n = this.s;
            int n2 = this.t;
            Activity activity = this.c;
            activity.runOnUiThread(new n0(this, surface, n, n2, 1));
        }
    }
}
