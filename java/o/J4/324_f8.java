// FRAGMENT
// Draws text, shortened with an ellipsis if maxWidth > 0, and returns its width. Suggested name: drawText.
// x6 is the font scale. The y value is the base line.
public final float f8(Canvas canvas, String text, float x, float y, float size, int color, Typeface typeface, Paint.Align align, float maxWidth) {
    TextPaint paint = this.y1;
    paint.setTypeface(typeface);
    paint.setTextSize(size * this.x6);
    paint.setColor(color);
    paint.setTextAlign(align);
    String shown = maxWidth > 0.0f ? TextUtils.ellipsize(text, paint, maxWidth, TextUtils.TruncateAt.END).toString() : text;
    canvas.drawText(shown, x, y, paint);
    return paint.measureText(shown);
}
