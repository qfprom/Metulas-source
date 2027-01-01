// FRAGMENT
// Draws the three v17 battery dots. Level: 67 and up 3, 34 and up 2, 6 and up 1, otherwise 0.
// Suggested name: drawBatteryDots
public final void d3(Canvas canvas, float x, float y, int percent) {
    int n1 = percent >= 0 ? percent < 67 ? percent < 34 ? percent <= 5 ? 0 : 1 : 2 : 3 : 0;
    int color = n1 > 1 ? 0xFF47D147 : 0xFFECAE00;
    float x2 = x - 11.5f;
    for (int i = 0; i < 3; i++) {
        Paint paint = this.w1;
        paint.setColor(i >= n1 ? 0xFF515151 : color);
        canvas.drawCircle((float) i * 11.5f + x2, y, 4.2f, paint);
    }
}
