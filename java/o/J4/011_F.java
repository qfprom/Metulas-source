// FRAGMENT
// Sets b8 (account menu state), plays the select sound and redraws the centre panel. Called from m3 case 7. b8 is read by r2 (profile panel).
// Suggested name: onOpenB8Page (name only)
public static void F(J4 self) {
    self.b8 = true;
    self.Y0.g("sv_select.ogg");
    self.R4(self.N3);
}
