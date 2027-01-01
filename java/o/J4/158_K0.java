// FRAGMENT
// Returns up to three word suggestions for the keyboard: own words (J8) first, then the word list Ma by prefix, then by substring.
// Suggested name: keyboardSuggestions
public final String[] K0(String typed) {
    String[] items = new String[3];
    String text = typed == null ? "" : typed.trim();
    if (text.isEmpty()) {
        String text2;
        String text3;
        String text4;
        if (this.s2.equals("url")) {
            text2 = "youtube.com";
            text3 = "sidequestvr.com";
            text4 = "itch.io";
        } else if (this.s2.equals("people_chat")) {
            text2 = "Hey!";
            text3 = "Want to play?";
            text4 = "Join my party";
        } else {
            text2 = "Games";
            text3 = "YouTube";
            text4 = "SideQuest";
        }
        return new String[] {text2, text3, text4};
    }
    Locale locale = Locale.ROOT;
    String text5 = text.toLowerCase(locale);
    boolean flag = Character.isUpperCase(text.charAt(0));
    boolean flag2 = text.length() > 1 && text.equals(text.toUpperCase(locale));
    ArrayList arrayList = new ArrayList(3);
    HashSet hashSet = new HashSet();
    Iterator iterator = this.J8.iterator();
    while (iterator.hasNext()) {
        String text6 = (String) iterator.next();
        String text7 = text6.toLowerCase(Locale.ROOT);
        if (text7.startsWith(text5) && hashSet.add(text7)) {
            arrayList.add(J4.S4(text6, flag, flag2));
            if (arrayList.size() >= 3) {
                break;
            }
        }
    }
    String[] items2 = J4.Ma;
    if (arrayList.size() < 3) {
        for (int i = 0; i < items2.length; i++) {
            String text8 = items2[i];
            if (text8.startsWith(text5) && hashSet.add(text8)) {
                arrayList.add(J4.S4(text8, flag, flag2));
                if (arrayList.size() >= 3) {
                    break;
                }
            }
        }
    }
    int n1 = 0;
    if (arrayList.size() < 3 && text5.length() >= 2) {
        for (int j = 0; j < items2.length; j++) {
            String text9 = items2[j];
            if (text9.contains(text5) && hashSet.add(text9)) {
                arrayList.add(J4.S4(text9, flag, flag2));
                if (arrayList.size() >= 3) {
                    break;
                }
            }
        }
    }
    for (; n1 < arrayList.size() && n1 < 3; n1++) {
        items[n1] = (String) arrayList.get(n1);
    }
    return items;
}
