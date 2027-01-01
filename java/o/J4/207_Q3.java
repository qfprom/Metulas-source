// FRAGMENT
// Fills a rounded rectangle with gradient number index. v57 and v50 use the table S9, all others R9.
// Suggested name: drawGradientTile
public final void Q3(Canvas canvas, RectF rect, float radius, int index) {
    float corner = this.w6(radius, rect.width(), rect.height());
    int[][] gradients = this.C4() || this.B4() ? J4.S9 : J4.R9;
    Paint paint = this.w1;
    paint.setStyle(Paint.Style.FILL);
    paint.setColor(-1);
    int[] colors = gradients[index];
    paint.setShader(new LinearGradient(rect.left, rect.top, rect.right, rect.bottom, colors[0], colors[1], Shader.TileMode.CLAMP));
    canvas.drawRoundRect(rect, corner, corner, paint);
    paint.setShader(null);
}
