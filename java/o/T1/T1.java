package o;

import android.os.SystemClock;
import android.view.MotionEvent;

// Sends a pointer event to a hosted activity. Suggested name: SendTouch.
public final class T1 implements Runnable {
    public final U1 a;
    public final int b; // MotionEvent action
    public final float c;
    public final float d;

    // Constructor: stores the values.
    public T1(U1 host, int action, float x, float y) {
        this.a = host;
        this.b = action;
        this.c = x;
        this.d = y;
    }

    // Dispatches the event; action 0 (down) also stores the down time.
    public final void run() {
        U1 u1 = this.a;
        if (u1.h == null) {
            return;
        }
        long uptimeMillisValue = SystemClock.uptimeMillis();
        int n = this.b;
        if (n == 0) {
            u1.n = uptimeMillisValue;
        }
        MotionEvent obtain = MotionEvent.obtain(u1.n, uptimeMillisValue, n, this.c, this.d, 0);
        obtain.setSource(4098);
        u1.h.getWindow().getDecorView().dispatchTouchEvent(obtain);
        obtain.recycle();
    }
}
