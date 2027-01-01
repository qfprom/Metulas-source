package o;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;

// On-screen thumb stick for phones. Suggested name: StickView.
public final class G2 extends View {
    public final u2 a; // listener
    public final Paint b; // paint
    public String c; // label
    public float d; // x, -1 to 1
    public float e; // y, -1 to 1, up is positive
    public float f; // start x
    public float g; // start y
    public boolean h; // touched
    public final J2 i; // owner

    // Creates the stick with its label and listener.
    public G2(J2 pad, String label, u2 listener) {
        super(pad.a);
        this.i = pad;
        Paint paint = new Paint(1);
        this.b = paint;
        this.c = label;
        this.a = listener;
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.create("sans-serif-medium", 0));
    }

    // Lets go: centres the stick and tells the listener. Suggested name: release.
    public final void a() {
        if (this.h || this.d != 0.0f || this.e != 0.0f) {
            this.h = false;
            this.e = 0.0f;
            this.d = 0.0f;
            this.a.a(0.0f, 0.0f);
            this.invalidate();
        }
    }

    // Draws the ring, the knob and the label.
    public final void onDraw(Canvas canvas) {
        float centerX = (float) this.getWidth() * 0.5f;
        float centerY = (float) this.getHeight() * 0.5f;
        J2 j2 = this.i;
        float radius = Math.min(centerX, centerY) - (float) j2.d(2.0f);
        float radius2 = 0.42f * radius;
        Paint paint = this.b;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x8c14171c);
        canvas.drawCircle(centerX, centerY, radius, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth((float) j2.d(1.5f));
        paint.setColor(this.h ? 0xff3d9bff : 0x40ffffff);
        canvas.drawCircle(centerX, centerY, radius, paint);
        float f = radius - radius2;
        float centerX2 = this.d * f + centerX;
        float centerY2 = centerY - this.e * f;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(this.h ? -1 : 0xe6e6ebf2);
        canvas.drawCircle(centerX2, centerY2, radius2, paint);
        paint.setColor(this.h ? 0xff0a78f0 : 0xff3a424e);
        paint.setTextSize((float) j2.d(12.5f));
        canvas.drawText(this.c, centerX2, centerY2 + (float) j2.d(4.5f), paint);
    }

    // Follows the finger; the value is limited to a circle of radius 1. A touch near the centre starts from the finger.
    public final boolean onTouchEvent(MotionEvent event) {
        float f;
        L16: {
            f = Math.max(1.0f, (float) Math.min(this.getWidth(), this.getHeight()) * 0.34f);
            int actionMasked = event.getActionMasked();
            if (actionMasked != 0) {
                if (actionMasked != 1) {
                    if (actionMasked == 2) {
                        break L16;
                    }
                    if (actionMasked != 3) {
                        return true;
                    }
                }
                this.a();
                return true;
            }
            this.h = true;
            boolean flag = Math.hypot((double) (event.getX() - (float) this.getWidth() * 0.5f), (double) (event.getY() - (float) this.getHeight() * 0.5f)) < (double) (0.7f * f);
            this.f = flag ? event.getX() : (float) this.getWidth() * 0.5f;
            this.g = flag ? event.getY() : (float) this.getHeight() * 0.5f;
        }
        float f2 = (event.getX() - this.f) / f;
        float f3 = (this.g - event.getY()) / f;
        float hypot = (float) Math.hypot((double) f2, (double) f3);
        if (hypot > 1.0f) {
            f2 /= hypot;
            f3 /= hypot;
        }
        this.d = f2;
        this.e = f3;
        this.a.a(f2, f3);
        this.invalidate();
        return true;
    }
}
