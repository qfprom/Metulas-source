// FRAGMENT
// Adds the two window resize zones and draws the corner line of the hovered one.
// Suggested name: drawResizeCorners
public final void t2(Canvas canvas, float width, float y) {
    Paint paint = new Paint(1);
    paint.setStyle(Paint.Style.STROKE);
    paint.setStrokeCap(Paint.Cap.ROUND);
    paint.setStrokeWidth(10.0f);
    paint.setColor(-1);
    for (int i = 0; i < 2; i++) {
        String hitId = i == 0 ? "resize:l" : "resize:r";
        i6(this.N3, hitId, i == 0 ? new RectF(0.0f, 2.0f + y, 170.0f, 160.0f + y - 72.0f) : new RectF(width - 170.0f, 2.0f + y, width, 160.0f + y - 72.0f), null).n = true;
        if (a4(hitId)) {
            float x = i == 0 ? 12.0f : width - 12.0f;
            float y2 = 12.0f + y;
            float f1 = i == 0 ? 1.0f : -1.0f;
            Path path = new Path();
            path.moveTo(x, y2);
            float y3 = y2 + 32.0f;
            path.quadTo(x, y3, 32.0f * f1 + x, y3);
            path.lineTo(f1 * 102.0f + x, y3);
            canvas.drawPath(path, paint);
        }
    }
}
