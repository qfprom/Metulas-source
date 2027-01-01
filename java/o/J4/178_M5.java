// FRAGMENT
// Draws a 48 px high text button that ends at "right" in the page header.
// Suggested name: drawHeaderButton.
public final void M5(Canvas canvas, String id, float right, float top, String label, Runnable action) {
    RectF rect = new RectF(right - (this.X4(label, 23.0f, this.A1) + 48.0f), 24.0f + top, right, 72.0f + top);
    this.w0(canvas, this.N3, id, rect, this.C4() ? rect.height() / 2.0f : 8.0f, this.e, this.l, action);
    this.f8(canvas, label, rect.centerX(), rect.centerY() + 8.0f, 23.0f, this.f, this.A1, Paint.Align.CENTER, 0.0f);
}
