// FRAGMENT
// Learns the last typed word for the keyboard suggestions. Keeps at most 80 words. Suggested name: learnWord.
public final void J4(String text) {
    if (text != null) {
        String trimmed = text.trim();
        int lastSpace = trimmed.lastIndexOf(32);
        String word = (lastSpace < 0 ? trimmed : trimmed.substring(lastSpace + 1)).replaceAll("[^A-Za-z0-9'.-]", "");
        if (word.length() >= 3 && word.length() <= 24) {
            LinkedHashSet words = this.J8;
            words.add(word);
            if (words.size() > 80) {
                Iterator oldest = words.iterator();
                if (oldest.hasNext()) {
                    oldest.next();
                    oldest.remove();
                }
            }
        }
    }
}
