// FRAGMENT
// Draws text with line breaks; an empty line is 0.45 and the gap 0.2 of a line height. Returns the y below it.
// Suggested name: drawParagraphs
public final float w8(Canvas canvas, String text, float x, float y, float maxWidth, int color, float lineHeight) {
    if (text == null || text.isEmpty()) {
        return y;
    }
    String[] items = text.split("\\n");
    for (int i = 0; i < items.length; i++) {
        String text2 = items[i].trim();
        y = text2.isEmpty() ? 0.45f * lineHeight + y : 0.2f * lineHeight + v8(canvas, text2, x, y, maxWidth, 20.0f, color, lineHeight);
    }
    return y;
}
