// FRAGMENT
// Sends a friend request, if none was sent. Suggested name: sendFriendRequestOnce
public static void R(J4 self, R4 user) {
    self.getClass();
    if (!user.k) {
        self.d1.h0(user);
        a.k("Friend request sent to @", user.b, self);
    }
}
