// FRAGMENT
// Draws text in 0xFF9AA0A8 with line breaks between words. Each line is moved down by the line height.
// Suggested name: drawWrappedText
public final void t8(Canvas canvas, String text, float textX, float textY, float maxWidth, float textSize, Typeface typeface, float lineHeight) {
    StringBuilder line = new StringBuilder();
    String[] words = text.split(" ");
    int count = words.length;
    for (int index = 0; index < count; index++) {
        String word = words[index];
        String candidate = line.length() == 0 ? word : a.n(String.valueOf(line), " ", word);
        if (line.length() <= 0 || !(X4(candidate, textSize, typeface) > maxWidth)) {
            line = new StringBuilder(candidate);
        } else {
            f8(canvas, line.toString(), textX, textY, textSize, 0xFF9AA0A8, typeface, Paint.Align.LEFT, 0.0f);
            textY += lineHeight;
            line = new StringBuilder(word);
        }
    }
    if (line.length() > 0) {
        f8(canvas, line.toString(), textX, textY, textSize, 0xFF9AA0A8, typeface, Paint.Align.LEFT, 0.0f);
    }
}
