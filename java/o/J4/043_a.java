// FRAGMENT
// Action of the add friend button: sends the typed name, or opens the keyboard for it.
// Suggested name: submitAddFriend
public static void a(J4 menu, boolean useTypedText) {
    StringBuilder typed = menu.L3;
    String userName = typed.toString().trim().replaceFirst("^@", "");
    if (!useTypedText || userName.isEmpty()) {
        menu.Y0.g("sv_select.ogg");
        menu.v5("people_add", null);
    } else {
        typed.setLength(0);
        menu.E0();
        menu.I7(userName);
    }
    menu.R4(menu.N3);
}
