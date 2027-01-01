// FRAGMENT
// Draws the white circular logo: two open rings and a centre dot. Suggested name: drawRingLogo
public static void f2(Canvas canvas, float cx, float cy, float r) {
    Paint paint = new Paint(1);
    paint.setStyle(Paint.Style.STROKE);
    paint.setStrokeCap(Paint.Cap.ROUND);
    paint.setColor(0xFFFFFFFF);
    float stroke = Math.max(3.0f, 0.26f * r);
    paint.setStrokeWidth(stroke);
    canvas.drawArc(new RectF(cx - r, cy - r, cx + r, cy + r), -90.0f, 260.0f, false, paint);
    float innerR = 0.6f * r;
    paint.setStrokeWidth(stroke * 0.88f);
    canvas.drawArc(new RectF(cx - innerR, cy - innerR, cx + innerR, innerR + cy), -90.0f, 195.0f, false, paint);
    paint.setStyle(Paint.Style.FILL);
    canvas.drawCircle(cx, cy, r * 0.28f, paint);
}
