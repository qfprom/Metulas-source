// FRAGMENT
// Lambda body: opens the chat of a friend and plays the select sound.
// Suggested name: openFriendChat.
public static void C(J4 self, R4 friend) {
    String friendId = friend.a;
    self.z7 = friendId;
    T4 social = self.d1;
    if (social != null) {
        social.N(friendId);
    }
    self.Y0.g("sv_select.ogg");
    self.R4(self.N3);
}
