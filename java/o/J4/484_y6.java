// FRAGMENT
// Draws one settings row (title, optional text, divider outside v57) and returns the y below it. maxWidth is the width kept free for the control.
// Suggested name: drawSettingsRow
public final float y6(Canvas canvas, float y, float left, float right, String title, String subtitle, float controlWidth) {
    float y2 = y + 44.0f;
    int color = this.f;
    Typeface typeface = C4() ? this.A1 : this.z1;
    float maxWidth2 = right - left - controlWidth;
    f8(canvas, title, left, y2, 27.0f, color, typeface, Paint.Align.LEFT, maxWidth2);
    float f1 = 56.0f + y;
    if (subtitle != null && !subtitle.isEmpty()) {
        f1 = v8(canvas, subtitle, left, y + 78.0f, maxWidth2, 21.0f, this.h, 28.0f) - 8.0f;
    }
    float f2 = Math.max(C4() ? 92.0f : 96.0f, f1 - y + 22.0f);
    if (!C4()) {
        Paint paint = this.w1;
        paint.setColor(this.k);
        float y3 = y + f2;
        canvas.drawRect(left, y3 - 1.0f, right, y3, paint);
    }
    return y + f2;
}
