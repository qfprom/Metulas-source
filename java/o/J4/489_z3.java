// FRAGMENT
// Fills a rounded rectangle with a diagonal gradient.
// Suggested name: fillGradient
public final void z3(Canvas canvas, float left, float top, float right, float bottom, float radius, int startColor, int endColor) {
    Paint paint = this.w1;
    paint.setStyle(Paint.Style.FILL);
    paint.setColor(-1);
    paint.setShader(new LinearGradient(left, top, right, bottom, startColor, endColor, Shader.TileMode.CLAMP));
    if (radius > 0.5f) {
        canvas.drawRoundRect(left, top, right, bottom, radius, radius, paint);
    } else {
        canvas.drawRect(left, top, right, bottom, paint);
    }
    paint.setShader(null);
}
