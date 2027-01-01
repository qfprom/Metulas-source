// FRAGMENT
// Blocks a user: removes the friend entry through T4.h, closes the profile (D7) and shows "Blocked @name".
// Suggested name: blockUser (lambda body)
public static void L(J4 self, R4 friend, E4 profile) {
    if (friend != null) {
        T4 social = self.d1;
        if (social != null) {
            social.h(friend);
        }
    }
    self.D7 = null;
    a.k("Blocked @", profile.b, self);
    self.R4(self.N3);
}
