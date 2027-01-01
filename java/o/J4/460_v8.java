// FRAGMENT
// Draws text with word wrap and returns the y for the next line.
// Suggested name: drawWrappedText
public final float v8(Canvas canvas, String text, float x, float y, float maxWidth, float textSize, int color, float lineHeight) {
    TextPaint textPaint = this.y1;
    textPaint.setTypeface(this.z1);
    textPaint.setTextSize(textSize);
    textPaint.setColor(color);
    textPaint.setTextAlign(Paint.Align.LEFT);
    StringBuilder line = new StringBuilder();
    String[] words = text.split(" ");
    int wordCount = words.length;
    for (int i = 0; i < wordCount; i++) {
        String word = words[i];
        String candidate = line.length() == 0 ? word : a.n(String.valueOf(line), " ", word);
        if (textPaint.measureText(candidate) <= maxWidth || line.length() <= 0) {
            line = new StringBuilder(candidate);
        } else {
            canvas.drawText(line.toString(), x, y, textPaint);
            y += lineHeight;
            line = new StringBuilder(word);
        }
    }
    if (line.length() <= 0) {
        return y;
    }
    canvas.drawText(line.toString(), x, y, textPaint);
    return y + lineHeight;
}
