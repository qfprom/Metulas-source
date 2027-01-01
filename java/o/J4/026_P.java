// FRAGMENT
// Saves the edited avatar: takes the avatar values, updates and saves the account, syncs the vault, closes with sound.
// Suggested name: saveAvatarAndClose
public static void P(J4 self) {
    self.z8 = self.O0();
    self.L7();
    self.B6();
    T4 social = self.d1;
    if (social != null) {
        social.w0();
    }
    self.Y0.g("ui_success_01.ogg");
    self.F3(true);
}
