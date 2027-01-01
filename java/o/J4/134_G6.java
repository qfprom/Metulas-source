// FRAGMENT
// Draws one v17 quick-settings slider: filled bar with an icon at both ends, plus its hit zone. F4.h holds the value.
// Suggested name: drawV17Slider
public final void G6(Canvas canvas, String hitId, RectF rect, String leftIcon, String rightIcon, float fraction, H4 onChange) {
    float f1 = Math.max(0.0f, Math.min(1.0f, fraction));
    z6(canvas, rect.left, rect.top, rect.right, rect.bottom, 6.0f, 0xFF2B2D32);
    float x = rect.left;
    z6(canvas, x, rect.top, x + Math.max(54.0f, rect.width() * f1), rect.bottom, 6.0f, this.i);
    if (a4(hitId)) {
        C5(canvas, rect, 6.0f, 0x99FFFFFF, 2.0f);
    }
    M1(canvas, leftIcon, rect.left + 28.0f, rect.centerY(), 24.0f, -1);
    M1(canvas, rightIcon, rect.right - 28.0f, rect.centerY(), 24.0f, 0xEEFFFFFF);
    F4 hit = i6(this.N3, hitId, new RectF(rect.left, rect.top - 8.0f, rect.right, rect.bottom + 8.0f), null);
    hit.g = onChange;
    hit.h = f1;
}
