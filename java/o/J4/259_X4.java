// FRAGMENT
// Measures the width of a text with the text size factor x6.
// Suggested name: measureText.
public final float X4(String text, float size, Typeface font) {
    TextPaint paint = this.y1;
    paint.setTypeface(font);
    paint.setTextSize(size * this.x6);
    return paint.measureText(text);
}
