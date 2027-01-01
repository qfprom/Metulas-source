package o;

import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

/** Moves a floating window (f6, c = WindowManager) with the finger; x counts from the right side. */
public final class e6 implements View.OnTouchListener {
    public float a;                              // finger x at the start
    public float b;                              // finger y at the start
    public int c;                                // window x at the start
    public int d;                                // window y at the start
    public final WindowManager.LayoutParams e;
    public final f6 f;

    public e6(f6 owner, WindowManager.LayoutParams params) {
        this.e = params;
        this.f = owner;
    }

    // Press stores the start, movement (2) moves the window; never below 0.
    @Override
    public final boolean onTouch(View view, MotionEvent event) {
        if (event.getActionMasked() == 0) {
            this.a = event.getRawX();
            this.b = event.getRawY();
            this.c = this.e.x;
            this.d = this.e.y;
        } else if (event.getActionMasked() == 2) {
            this.e.x = Math.max(0, this.c - (int) (event.getRawX() - this.a));
            this.e.y = Math.max(0, this.d + (int) (event.getRawY() - this.b));
            try {
                this.f.c.updateViewLayout(view, this.e);
            } catch (Exception ignored) {
            }
        }
        return true;
    }
}
