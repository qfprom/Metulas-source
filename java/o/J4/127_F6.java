// FRAGMENT
// Draws a wide slider with an icon and registers its hit area. v57 uses H6 instead.
// Suggested name: drawSlider.
public final void F6(Canvas canvas, String id, RectF rect, String icon, float value, H4 onChange) {
    if (this.C4()) {
        this.H6(canvas, id, rect, icon, value, onChange);
        return;
    }
    this.z6(canvas, rect.left, rect.top, rect.right, rect.bottom, 8.0f, this.e);
    float left = rect.left;
    this.z6(canvas, left, rect.top, Math.max(80.0f, rect.width() * value) + left, rect.bottom, 8.0f, this.i);
    if (this.a4(id)) {
        this.z6(canvas, rect.left, rect.top, rect.right, rect.bottom, 8.0f, 0x14FFFFFF);
    }
    this.M1(canvas, icon, rect.left + 44.0f, rect.centerY(), 36.0f, this.f);
    F4 hit = this.i6(this.N3, id, new RectF(rect.left, rect.top - 10.0f, rect.right, rect.bottom + 10.0f), null);
    hit.g = onChange;
    hit.h = value;
}
