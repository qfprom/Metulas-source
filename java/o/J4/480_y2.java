// FRAGMENT
// Draws the Rift window buttons: minimise, pin and, on the browser page, keyboard.
// Name collision: o.a is a class here; J4 has a field with the same name.
// Suggested name: drawRiftWindowButtons
public final void y2(Canvas canvas, float right, float y, int slot) {
    int index = Math.max(0, Math.min(2, slot));
    boolean flag = this.V[index];
    float x = right - 36.0f;
    float y2 = y + 36.0f;
    RectF rect = new RectF(x, y, x + 36.0f, y2);
    w0(canvas, this.N3, a.f("r2wc:min:", index), rect, 4.0f, 0, 0xFF666666, new R2(this, index, 16));
    z2(canvas, "chev_d", rect.centerX(), rect.centerY(), 24.0f, 0xFFEEEEEE);
    float x2 = x - 44.0f;
    RectF rect2 = new RectF(x2, y, x2 + 36.0f, y2);
    w0(canvas, this.N3, a.f("r2wc:pin:", index), rect2, 4.0f, flag ? 0xFF005BB7 : 0, flag ? 0xFF0880FA : 0xFF666666, new R2(this, index, 17));
    z2(canvas, flag ? "pin_on_f" : "pin_off_f", rect2.centerX(), rect2.centerY(), 24.0f, 0xFFEEEEEE);
    if (this.R1 == D4.l) {
        float x3 = x2 - 44.0f;
        RectF rect3 = new RectF(x3, y, 36.0f + x3, y2);
        w0(canvas, this.N3, a.f("r2wc:kb:", index), rect3, 4.0f, 0, 0xFF666666, new q3(this, 14));
        K2(canvas, rect3.centerX(), rect3.centerY(), 24.0f, 0xFFEEEEEE);
    }
}
