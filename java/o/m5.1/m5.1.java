package o;

import android.os.SystemClock;
import android.view.Surface;
import android.webkit.WebView;

// Decompiled from o/m5.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Runnable for the web room (v5).
public final class m5 implements Runnable {
    public final int a;
    public final v5 b;

    // Keeps the values for run().
    public m5(v5 room, int n) {
        this.a = n;
        this.b = room;
    }

    // Runs job a on the room.
    public final void run() {
        Surface surface;
        switch (this.a) {
            case 0: {
                v5 room4 = this.b;
                int n = room4.C + 1;
                long time = SystemClock.uptimeMillis();
                room4.u(time, 0, n);
                return;
            }
            case 1: {
                WebView webView3 = this.b.s;
                if (webView3 != null) {
                    webView3.invalidate();
                }
                return;
            }
            case 2: {
                v5 room = this.b;
                try {
                    if (room.s != null) {
                        room.s.destroy();
                    }
                } catch (Throwable ignored) {
                }
                try {
                    if (room.r != null) {
                        room.r.dismiss();
                    }
                } catch (Throwable ignored) {
                }
                try {
                    if (room.q != null) {
                        room.q.release();
                    }
                } catch (Throwable ignored) {
                }
                room.s = null;
                room.r = null;
                room.q = null;
                return;
            }
            case 3: {
                v5 room2 = this.b;
                if (room2.s != null) {
                    room2.h = false;
                    room2.o = new float[0];
                    WebView webView = room2.s;
                    String text = room2.j;
                    StringBuilder stringBuilder = new StringBuilder("https://steamloopback.host/");
                    webView.loadUrl(stringBuilder.append(text).toString());
                }
                return;
            }
            default: { // 4
                v5 room = this.b;
                if (room.y != null) {
                    surface = room.y;
                } else {
                    surface = room.l;
                }
                if (room.q != null) {
                    room.s(surface);
                } else {
                    if (surface != null) {
                        room.n(surface);
                    }
                }
                return;
            }
        }
    }
}
