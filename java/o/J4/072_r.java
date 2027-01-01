// FRAGMENT
// Action of the send button in a chat: sends the typed message, or opens the keyboard.
// Suggested name: submitChatMessage
public static void r(J4 menu, R4 person) {
    StringBuilder typed = menu.L3;
    String message = typed.toString().trim();
    if (message.isEmpty()) {
        menu.v5("people_chat", null);
    } else {
        menu.I6(person.a, message);
        typed.setLength(0);
        menu.Y0.g("sv_select.ogg");
    }
    menu.R4(menu.N3);
}
