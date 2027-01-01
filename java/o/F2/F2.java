package o;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

/** Slider of the menu J2 (J2.d = dp to pixels). Suggested name: SliderView. */
public final class F2 extends View {
    public final Paint a;
    public final y2 b;                           // receives the value
    public float c;                              // value 0..1
    public boolean d;                            // is being dragged
    public final J2 e;

    public F2(J2 menu, y2 onChange) {
        super(menu.a);
        this.e = menu;
        this.a = new Paint(1);
        this.b = onChange;
    }

    // Track 5 dp high with 11 dp space at the sides, blue part up to the value, white knob.
    @Override
    public final void onDraw(Canvas canvas) {
        float side = (float) this.e.d(11.0f);
        float width = (float) this.getWidth() - side * 2.0f;
        float middle = (float) this.getHeight() * 0.5f;
        float half = (float) this.e.d(2.5f);
        this.a.setColor(0xff3a414b);
        canvas.drawRoundRect(new RectF(side, middle - half, side + width, middle + half), half, half, this.a);
        this.a.setColor(0xff0a78f0);
        canvas.drawRoundRect(new RectF(side, middle - half, this.c * width + side, middle + half), half, half,
                this.a);
        this.a.setColor(-1);
        canvas.drawCircle(width * this.c + side, middle, (float) this.e.d(this.d ? 10.5f : 9.0f), this.a);
    }

    // Press and drag set the value; release calls J2.m.
    @Override
    public final boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == 0) {
            this.d = true;
            this.getParent().requestDisallowInterceptTouchEvent(true);
        }
        if (action == 0 || action == 2) {
            float position = (event.getX() - (float) this.e.d(11.0f))
                    / Math.max(1.0f, (float) (this.getWidth() - this.e.d(22.0f)));
            this.c = Math.max(0.0f, Math.min(1.0f, position));
            this.b.accept(this.c);
        }
        if (action == 1 || action == 3) {
            this.d = false;
            this.e.m();
        }
        this.invalidate();
        return true;
    }
}
