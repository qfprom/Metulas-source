// FRAGMENT
// Fills a (round) rectangle with a vertical two-colour gradient. Suggested name: fillVerticalGradient
public final void A3(Canvas canvas, float left, float top, float right, float bottom, float radius, int topColor, int bottomColor) {
    Paint paint = this.w1;
    paint.setStyle(Paint.Style.FILL);
    paint.setColor(0xFFFFFFFF);
    paint.setShader(new LinearGradient(left, top, left, bottom, topColor, bottomColor, Shader.TileMode.CLAMP));
    if (radius > 0.5f) {
        canvas.drawRoundRect(left, top, right, bottom, radius, radius, paint);
    } else {
        canvas.drawRect(left, top, right, bottom, paint);
    }
    paint.setShader(null);
}
