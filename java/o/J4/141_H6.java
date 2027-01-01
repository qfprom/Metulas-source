// FRAGMENT
// Draws a pill slider with an icon in the round knob and adds its hit region.
// Suggested name: drawPillSlider.
public final void H6(Canvas canvas, String id, RectF rect, String icon, float value, H4 callback) {
    float radius = rect.height() / 2.0f;
    float hover = this.Z3(this.N3, id);
    this.z6(canvas, rect.left, rect.top, rect.right, rect.bottom, radius, this.e);
    float fillRight = Math.max(rect.height() + rect.left, rect.width() * Math.max(0.0f, Math.min(1.0f, value)) + rect.left);
    this.z6(canvas, rect.left, rect.top, fillRight, rect.bottom, radius, 0xFF0A74FF);
    if (hover > 0.01f) {
        this.z6(canvas, rect.left, rect.top, rect.right, rect.bottom, radius, J4.C6(0x18FFFFFF, hover));
    }
    float knobX = fillRight - radius;
    float knobY = rect.centerY();
    Paint fill = this.w1;
    fill.setColor(-1);
    canvas.drawCircle(knobX, knobY, hover * 3.0f + (radius - 1.5f), fill);
    this.M1(canvas, icon, knobX, knobY, 28.0f, 0xFF1C2B33);
    F4 hit = this.i6(this.N3, id, new RectF(rect.left, rect.top - 10.0f, rect.right, rect.bottom + 10.0f), null);
    hit.g = callback;
    hit.h = value;
}
