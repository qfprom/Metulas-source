// FRAGMENT
// Unblocks a contact and shows a toast. Suggested name: unblockContact.
public static void w(J4 self, E4 contact) {
    T4 social = self.d1;
    if (social != null) {
        social.z0(contact.a);
    }
    a.k("Unblocked @", contact.b, self);
    self.R4(self.N3);
}
