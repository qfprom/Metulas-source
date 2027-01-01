// FRAGMENT
// Text button: primary buttons use the accent colour i; rounded in v57, radius 8 in all others; the label follows the press animation.
// Suggested name: drawTextButton
public final void R7(Canvas canvas, String hitId, RectF rect, String label, boolean primary, Runnable onClick) {
    w0(canvas, N3, hitId, rect, C4() ? Math.min(rect.height() / 2.0f, 40.0f) : 8.0f, primary ? i : e, l, onClick);
    float pressScale = T5(N3, hitId);
    if (!(Math.abs(pressScale - 1.0f) > 0.001f)) {
        f8(canvas, label, rect.centerX(), rect.centerY() + 9.0f, 26.0f, primary ? 0xFFF0F0F0 : f, A1, Paint.Align.CENTER, rect.width() - 16.0f);
    } else {
        canvas.save();
        canvas.scale(pressScale, pressScale, rect.centerX(), rect.centerY());
        f8(canvas, label, rect.centerX(), rect.centerY() + 9.0f, 26.0f, primary ? 0xFFF0F0F0 : f, A1, Paint.Align.CENTER, rect.width() - 16.0f);
        canvas.restore();
    }
}
