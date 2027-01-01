package o;

import android.os.SystemClock;

// Decompiled from o/q5.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// One pointer event for the web room.
public final class q5 implements Runnable {
    public final v5 a;
    public final boolean b;
    public final boolean c;
    public final float d;
    public final float e;
    public final float f;
    public final float g;
    public final boolean h;
    public final boolean i;
    public final float j;

    // Keeps the values for run().
    public q5(v5 room, boolean pressed, boolean released, float pageX, float pageY, float viewX, float viewY, boolean hover, boolean enter, float scroll) {
        this.a = room;
        this.b = pressed;
        this.c = released;
        this.d = pageX;
        this.e = pageY;
        this.f = viewX;
        this.g = viewY;
        this.h = hover;
        this.i = enter;
        this.j = scroll;
    }

    // Turns pressed, held and released into touch or mouse events.
    public final void run() {
        int n;
        int n2;
        v5 room = this.a;
        boolean flag2 = this.b;
        boolean flag = this.c;
        float f = this.d;
        float f2 = this.e;
        float f3 = this.f;
        boolean flag4 = flag;
        float f4 = this.g;
        boolean flag6 = this.h;
        boolean flag7 = this.i;
        float f5 = this.j;
        if (room.s != null) {
            boolean flag3 = flag2;
            boolean flag5 = false;
            if (flag3 && !flag4) {
                room.x = true;
                room.u = SystemClock.uptimeMillis();
                room.v = f;
                room.w = f2;
                room.s.evaluateJavascript(("window.__room&&__room.down&&__room.down(" + f + "," + f2 + ")"), null);
                n = 0;
                room.r(n, f3, f4, false, 0.0f);
            } else {
                if (flag3) {
                    if (room.x && flag6) {
                        n = 2;
                        room.r(n, f3, f4, false, 0.0f);
                    }
                } else {
                    if (flag4) {
                        if (room.x) {
                            room.r(1, f3, f4, false, 0.0f);
                        }
                        if (room.x && !room.I && (SystemClock.uptimeMillis() - room.u) > 380L && Math.hypot((double)(f - room.v), (double)(f2 - room.w)) < 14.0) {
                            room.s.evaluateJavascript(("window.__room&&__room.late&&__room.late(" + f + "," + f2 + ")"), null);
                        }
                        room.x = flag5;
                    } else {
                        if (flag7 || flag6) {
                            if (flag7) {
                                n2 = 9;
                            } else {
                                n2 = 7;
                            }
                            room.r(n2, f3, f4, true, 0.0f);
                        }
                    }
                }
            }
            if (f5 != 0.0f) {
                room.r(8, f3, f4, true, f5);
            }
        }
    }
}
