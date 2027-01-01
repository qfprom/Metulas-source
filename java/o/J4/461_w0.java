// FRAGMENT
// Draws a round-rect button with hover colour (animated when a7() is true) and adds its hit area. Suggested name: drawHitButton
public final void w0(Canvas canvas, int surface, String hitId, RectF rect, float radius, int fill, int hover, Runnable action) {
    if (this.a7()) {
        float pressScale = this.T5(surface, hitId);
        RectF scaled = J4.D6(rect, pressScale);
        float scaledR = radius * pressScale;
        if (fill >>> 24 != 0) {
            this.z6(canvas, scaled.left, scaled.top, scaled.right, scaled.bottom, scaledR, fill);
        }
        float hoverAmt = this.Z3(surface, hitId);
        if (hoverAmt > 0.01f && hover >>> 24 != 0) {
            float left = scaled.left;
            float top = scaled.top;
            float right = scaled.right;
            float bottom = scaled.bottom;
            this.z6(canvas, left, top, right, bottom, scaledR, J4.C6(hover, hoverAmt));
        }
    } else {
        this.z6(canvas, rect.left, rect.top, rect.right, rect.bottom, radius, fill);
        if (this.a4(hitId)) {
            this.z6(canvas, rect.left, rect.top, rect.right, rect.bottom, radius, hover);
        }
    }
    this.i6(surface, hitId, rect, action);
}
