// FRAGMENT
// Draws a rounded outline with paint w1; w6 corrects the radius for v50. Suggested name: drawRoundRectStroke
public final void C5(Canvas canvas, RectF rect, float radius, int color, float strokeWidth) {
    float cornerRadius = this.w6(radius, rect.width(), rect.height());
    Paint paint = this.w1;
    paint.setShader(null);
    paint.setColor(color);
    paint.setStyle(Paint.Style.STROKE);
    paint.setStrokeWidth(strokeWidth);
    canvas.drawRoundRect(rect, cornerRadius, cornerRadius, paint);
    paint.setStyle(Paint.Style.FILL);
}
