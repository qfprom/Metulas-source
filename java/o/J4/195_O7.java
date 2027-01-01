// FRAGMENT
// Shortens a text at its start with an ellipsis until it fits, found by binary search.
// Suggested name: ellipsizeStart(size, maxWidth, font, text).
public final String O7(float size, float maxWidth, Typeface font, String text) {
    if (text != null && this.X4(text, size, font) > maxWidth) {
        int high = text.length();
        int low = 0;
        while (low < high) {
            int middle = low + high >>> 1;
            StringBuilder candidate = new StringBuilder("\u2026");
            candidate.append(text.substring(middle));
            if (this.X4(candidate.toString(), size, font) > maxWidth) {
                low = middle + 1;
            } else {
                high = middle;
            }
        }
        if (low < text.length()) {
            return a.m("\u2026", text.substring(low));
        }
    }
    return text;
}
