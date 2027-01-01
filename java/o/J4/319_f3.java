// FRAGMENT
// Draws a soft horizontal bar that fades out at both ends; with hover it gets wider and stronger. Suggested name: drawGrabBar
public final void f3(Canvas canvas, float cx, float top, float halfWidth, float height, float hover) {
    float amount = Math.max(0.0f, Math.min(1.0f, hover));
    SharedPreferences prefs = this.a1;
    int middle = J4.C6(prefs.getInt("theme", 0) == 1 ? 0xFF1C2B33 : 0xFFF4F8FC, 0.58f * amount + 0.36f);
    int side = J4.C6(prefs.getInt("theme", 0) == 1 ? 0xFF1C2B33 : 0xFFDCE6EE, 0.44f * amount + 0.22f);
    float half = (amount * 0.14f + 1.0f) * halfWidth;
    Paint paint = this.w1;
    paint.setStyle(Paint.Style.FILL);
    paint.setColor(0xFFFFFFFF);
    float left = cx - half;
    float right = cx + half;
    int[] colors = new int[]{0x00FFFFFF, side, middle, middle, side, 0x00FFFFFF};
    float[] stops = new float[]{0.0f, 0.18f, 0.36f, 0.64f, 0.82f, 1.0f};
    paint.setShader(new LinearGradient(left, top, right, top, colors, stops, Shader.TileMode.CLAMP));
    float radius = height / 2.0f;
    canvas.drawRoundRect(left, top, right, top + height, radius, radius, paint);
    paint.setShader(null);
}
