// FRAGMENT
// Draws a settings row with title, description and value and returns the y below it. 320 is the left edge.
// Suggested name: drawValueRow
public final float v2(Canvas canvas, float right, float top, String title, String description, String value, String hitId, Runnable action) {
    float rowHeight = description.isEmpty() ? 74.0f : 88.0f;
    float bottom = top + rowHeight;
    this.w0(canvas, this.N3, hitId, new RectF(320.0f, top, right, bottom), 2.0f, 0, 0x16FFFFFF, new e3(3, action, this));
    Paint.Align alignLeft = Paint.Align.LEFT;
    float textWidth = right - 320.0f - 240.0f;
    this.f8(canvas, title, 326.0f, top + (description.isEmpty() ? 44.0f : 34.0f), 20.5f, 0xFFEEEEEE, this.A1, alignLeft, textWidth);
    if (!description.isEmpty()) {
        this.f8(canvas, description, 326.0f, top + 64.0f, 16.5f, 0xFF999999, this.z1, alignLeft, textWidth);
    }
    this.f8(canvas, value, right - 10.0f, a.a(rowHeight, 0.5f, top, 7.0f), 19.5f, 0xFFEEEEEE, this.A1, Paint.Align.RIGHT, 220.0f);
    Paint paint = this.w1;
    paint.setColor(0x1EFFFFFF);
    float nextY = 1.0f + bottom;
    canvas.drawRect(320.0f, bottom, right, nextY, paint);
    return nextY;
}
