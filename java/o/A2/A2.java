package o;

import android.view.MotionEvent;
import android.view.ViewPropertyAnimator;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.util.function.Consumer;

// Round on-screen game button (phone mode) that calls a Consumer with pressed/released. Suggested name: TouchButtonView.
public final class A2 extends FrameLayout {
    public final int a;
    public final float b;
    public final Consumer c;
    public boolean d;
    public final J2 e;

    // Stores the values.
    public A2(J2 oJ2, String str, float f, float f2, float f3, int n, Consumer consumer) {
        // The smali stores field e before the super call; Java needs super first.
        super(oJ2.a);
        this.e = oJ2;
        this.a = n;
        float f4 = Math.min(f, f2) * 0.5f;
        this.b = f4;
        this.c = consumer;
        TextView textView = oJ2.w(str, f3, -1, true);
        textView.setGravity(17);
        this.addView(textView, new FrameLayout.LayoutParams(-1, -1));
        this.setBackground(oJ2.b(f4, n, 0x2effffff));
        this.setContentDescription(str);
        oJ2.x.add(this);
    }

    // Shows and reports the pressed state. Suggested name: setPressedState.
    public final void a(boolean flag) {
        if (this.d == flag) {
            return;
        }
        this.d = flag;
        this.setBackground(this.e.b(this.b, flag ? 0xff3d9bff : this.a, flag ? 0xddffffff : 0x2effffff));
        float f = 1.0f;
        ViewPropertyAnimator scaleX = this.animate().scaleX(flag ? 0.93f : 1.0f);
        if (flag) {
            f = 0.93f;
        }
        scaleX.scaleY(f).setDuration(flag ? 50L : 120L).start();
        this.c.accept(flag);
    }

    // Implements the interface or base class.
    public final boolean onTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            this.performHapticFeedback(3);
            this.a(true);
            return true;
        }
        if (actionMasked != 1 && actionMasked != 3) {
            return true;
        }
        this.a(false);
        return true;
    }
}
