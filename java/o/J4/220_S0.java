// FRAGMENT
// The last word being typed: the text after the last separator of the active keyboard buffer (I8 for web and desktop, else L3).
// Suggested name: currentWord
public final String S0() {
    String typed = (!s2.equals("web") && !s2.startsWith("desk_") ? L3 : I8).toString();
    if (typed.isEmpty()) {
        return "";
    }
    int index;
    for (index = typed.length() - 1; index >= 0; index--) {
        char letter = typed.charAt(index);
        if (letter == ' ' || letter == '/' || letter == '?' || letter == '&' || letter == '=' || letter == '\n') {
            break;
        }
    }
    return typed.substring(index + 1);
}
