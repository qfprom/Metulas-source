// FRAGMENT
// Applies keyboard case to a word: caps lock makes all upper case, shift only the first letter.
// Suggested name: applyKeyboardCase
public static String S4(String word, boolean shift, boolean capsLock) {
    if (word.isEmpty()) {
        return word;
    }
    if (capsLock) {
        return word.toUpperCase(Locale.ROOT);
    }
    if (!shift) {
        return word;
    }
    return Character.toUpperCase(word.charAt(0)) + word.substring(1);
}
