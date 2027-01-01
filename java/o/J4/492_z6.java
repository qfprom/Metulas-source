// FRAGMENT
// Draws a filled rounded rectangle; w6 adapts the radius (v50), Q7 adapts the colour.
// Suggested name: fillRoundRect.
public final void z6(Canvas canvas, float left, float top, float right, float bottom, float radius, int color) {
    float corner = this.w6(radius, right - left, bottom - top);
    Paint paint = this.w1;
    paint.setShader(null);
    paint.setColor(this.Q7(color));
    paint.setStyle(Paint.Style.FILL);
    canvas.drawRoundRect(left, top, right, bottom, corner, corner, paint);
}
