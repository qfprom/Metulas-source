// FRAGMENT
// Breaks a text into lines of at most maxWidth pixels; words that are too long are split by letters. Suggested name: wrapText.
// An empty text gives one empty line.
public final ArrayList u8(float maxWidth, float size, Typeface typeface, String text) {
    ArrayList lines = new ArrayList();
    if (text == null || text.isEmpty()) {
        lines.add("");
        return lines;
    }
    StringBuilder line = new StringBuilder();
    String[] words = text.split(" ", -1);
    int wordCount = words.length;
    for (int i = 0; i < wordCount; i++) {
        String word = words[i];
        if (line.length() != 0) {
            if (this.X4(a.n(String.valueOf(line), " ", word), size, typeface) <= maxWidth) {
                line.append(' ');
                line.append(word);
                continue;
            }
            lines.add(line.toString());
            line.setLength(0);
        }
        // The line is empty here. The original has this part twice (after a full line and for an empty line).
        if (this.X4(word, size, typeface) <= maxWidth) {
            line.append(word);
            continue;
        }
        for (int k = 0; k < word.length(); k++) {
            if (line.length() > 0 && this.X4(line.toString() + word.charAt(k), size, typeface) > maxWidth) {
                lines.add(line.toString());
                line.setLength(0);
            }
            line.append(word.charAt(k));
        }
    }
    if (line.length() > 0) {
        lines.add(line.toString());
    }
    return lines;
}
