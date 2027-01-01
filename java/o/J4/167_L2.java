// FRAGMENT
// Draws one settings row (text left, button right) in the look of the Steam pages and returns the next y. Only G2 (SteamVR settings) calls it.
// Suggested name: drawSteamButtonRow.
public final float L2(Canvas canvas, float right, float y, String hitId, String label, String buttonText, Runnable action) {
    Typeface regular = this.w0;
    Typeface bold = this.y0;
    Typeface buttonFont = bold == null ? this.A1 : bold;
    this.f8(canvas, label, 306.0f, y + 35.0f, 17.5f, 0xffdcdedf, regular == null ? this.z1 : regular, Paint.Align.LEFT, right - 306.0f - 290.0f);
    float bottom = y + 56.0f;
    RectF button = new RectF(right - 260.0f, y + 9.0f, right, bottom - 9.0f);
    this.w0(canvas, this.N3, hitId, button, 3.0f, 0xff32373f, 0xff3d4450, new e3(5, action, this));
    this.f8(canvas, buttonText, button.centerX(), button.centerY() + 6.0f, 16.0f, -1, buttonFont, Paint.Align.CENTER, 244.0f);
    Paint paint = this.w1;
    paint.setColor(0xff23262e);
    canvas.drawRect(306.0f, bottom - 1.0f, right, bottom, paint);
    return bottom;
}
