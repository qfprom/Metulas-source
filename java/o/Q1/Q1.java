package o;

import android.os.SystemClock;
import android.view.MotionEvent;

/**
 * Sends a scroll event to an app window. Suggested name: WindowScroll. a=window, b=x, c=y, d=amount.
 */
public final class Q1 implements Runnable {
    public final U1 a;
    public final float b;
    public final float c;
    public final float d;

    // Stores the captured values.
    public Q1(U1 window, float x, float y, float amount) {
        this.a = window;
        this.b = x;
        this.c = y;
        this.d = amount;
    }

    // Builds a mouse scroll MotionEvent (action 8, source 8194) and dispatches it. Suggested name: run.
    public final void run() {
        U1 window = this.a;
        if (window.h == null) {
            return;
        }
        MotionEvent.PointerProperties props = new MotionEvent.PointerProperties();
        props.id = 0;
        props.toolType = 3;
        MotionEvent.PointerCoords coords = new MotionEvent.PointerCoords();
        coords.x = this.b;
        coords.y = this.c;
        coords.setAxisValue(9, -this.d);
        long now = SystemClock.uptimeMillis();
        MotionEvent event = MotionEvent.obtain(now, now, 8, 1, new MotionEvent.PointerProperties[]{props}, new MotionEvent.PointerCoords[]{coords}, 0, 0, 1.0f, 1.0f, 0, 0, 8194, 0);
        window.h.getWindow().getDecorView().dispatchGenericMotionEvent(event);
        event.recycle();
    }
}
