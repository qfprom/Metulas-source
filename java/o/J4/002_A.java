// FRAGMENT
// Removes a friend: clears the friend and sent-request flags, saves the list, closes the profile page, shows a message.
// Suggested name: removeFriend
// Note: o.a is the class "a" of package "o"; fields of J4 have the same names.
public static void A(J4 self, R4 friend) {
    T4 social = self.d1;
    social.getClass();
    friend.i = false;
    friend.k = false;
    social.e0();
    social.c.g();
    self.D7 = null;
    o.a.k("Removed @", friend.b, self);
    self.R4(self.N3);
}
