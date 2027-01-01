package o;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Switch of the menu J2. Suggested name: SwitchView. */
public final class I2 extends View {
    public final Paint a;
    public boolean b;                            // on
    public float c;                              // position 0..1 during the animation
    public final J2 d;

    public I2(J2 menu) {
        super(menu.a);
        this.d = menu;
        this.a = new Paint(1);
    }

    // Grey pill, over it a blue pill with alpha c, white knob with 3 dp space.
    @Override
    public final void onDraw(Canvas canvas) {
        float height = (float) this.getHeight();
        float radius = height * 0.5f;
        this.a.setColor(0xff4a525e);
        canvas.drawRoundRect(new RectF(0.0f, 0.0f, (float) this.getWidth(), height), radius, radius, this.a);
        this.a.setColor(0xff0a78f0);
        this.a.setAlpha(Math.round(this.c * 255.0f));
        canvas.drawRoundRect(new RectF(0.0f, 0.0f, (float) this.getWidth(), height), radius, radius, this.a);
        this.a.setColor(-1);
        canvas.drawCircle(((float) this.getWidth() - height) * this.c + radius, radius,
                radius - (float) this.d.d(3.0f), this.a);
    }
}
