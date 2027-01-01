// FRAGMENT
// Draws one Rift settings row with a slider and returns the y below it. C0 clamps the fraction.
// Suggested name: drawRiftSliderRow
public final float w2(Canvas canvas, float right, float y, String title, String subtitle, String hitId, float fraction, H4 onChange) {
    Paint.Align align = Paint.Align.LEFT;
    f8(canvas, title, 326.0f, y + 32.0f, 20.5f, 0xFFEEEEEE, this.A1, align, 400.0f);
    f8(canvas, subtitle, 326.0f, y + 62.0f, 16.5f, 0xFF999999, this.z1, align, 520.0f);
    float y2 = 46.0f + y;
    RectF rect = new RectF(right - 340.0f, y2 - 10.0f, right - 12.0f, y2 + 10.0f);
    z6(canvas, rect.left, rect.top, rect.right, rect.bottom, 10.0f, 0xFF3D3D3D);
    float left = rect.left;
    float width = rect.width();
    float x = Math.max(20.0f, J4.C0(fraction) * width) + left;
    z6(canvas, rect.left, rect.top, x, rect.bottom, 10.0f, 0xFF005BB7);
    Paint paint = this.w1;
    paint.setColor(-1);
    canvas.drawCircle(x, rect.centerY(), 14.0f, paint);
    F4 hit = i6(this.N3, hitId, new RectF(rect.left - 8.0f, rect.top - 16.0f, rect.right + 8.0f, rect.bottom + 16.0f), null);
    hit.g = onChange;
    hit.h = J4.C0(fraction);
    paint.setColor(0x1EFFFFFF);
    float y3 = 92.0f + y;
    float y4 = 1.0f + y3;
    canvas.drawRect(320.0f, y3, right, y4, paint);
    return y4;
}
