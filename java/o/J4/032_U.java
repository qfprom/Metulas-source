// FRAGMENT
// Sends a friend request with a click sound, if none was sent. Suggested name: sendFriendRequestWithSound
public static void U(J4 self, R4 user) {
    self.getClass();
    if (!user.k) {
        self.d1.h0(user);
        self.Y0.g("sv_select.ogg");
        a.k("Friend request sent to @", user.b, self);
        self.R4(self.N3);
    }
}
