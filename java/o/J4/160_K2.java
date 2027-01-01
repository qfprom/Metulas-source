// FRAGMENT
// Draws a small keyboard icon with lines and squares.
// Suggested name: drawKeyboardIcon
public final void K2(Canvas canvas, float x, float y, float size, int color) {
    Paint paint = new Paint(1);
    paint.setColor(color);
    paint.setStyle(Paint.Style.STROKE);
    paint.setStrokeWidth(2.0f);
    float x2 = 0.5f * size;
    float y2 = 0.32f * size;
    canvas.drawRoundRect(new RectF(x - x2, y - y2, x + x2, y + y2), 2.0f, 2.0f, paint);
    Paint paint2 = this.w1;
    paint2.setColor(color);
    for (int i = 0; i < 2; i++) {
        float y3 = (float) i * y2 * 0.52f + (y - 0.45f * y2);
        for (int j = 0; j < 4; j++) {
            float x3 = (float) j * x2 * 0.42f + (x - x2 * 0.72f);
            canvas.drawRect(x3, y3, 0.24f * x2 + x3, 0.26f * y2 + y3, paint2);
        }
    }
    float x4 = x2 * 0.45f;
    canvas.drawRect(x - x4, 0.48f * y2 + y, x + x4, y2 * 0.72f + y, paint2);
}
