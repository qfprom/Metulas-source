// FRAGMENT
// Lambda body: sends the typed message to a friend, or a thumbs-up when there is no typed text.
// Suggested name: sendMessageOrLike.
public static void k(J4 self, boolean keyboardText, E4 friend) {
    self.E7 = null;
    if (!keyboardText) {
        self.I6(friend.a, "\ud83d\udc4d");
        return;
    }
    StringBuilder typed = self.L3;
    String text = typed.toString().trim();
    typed.setLength(0);
    if (!text.isEmpty()) {
        self.I6(friend.a, text);
    }
    self.E0();
}
