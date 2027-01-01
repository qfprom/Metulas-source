// FRAGMENT
// Draws the white hover outline of an item, faded with the hover animation. Suggested name: drawHoverOutline.
public final void X3(Canvas canvas, RectF rect, String hitId) {
    float hover = this.Z3(this.N3, hitId);
    if (hover > 0.01f) {
        this.C5(canvas, rect, 2.0f, Math.round(hover * 255.0f) << 24 | 0xffffff, 3.0f);
    }
}
