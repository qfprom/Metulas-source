// FRAGMENT
// Plays the select sound and then runs an action. Suggested name: clickAndRun
public static void d(J4 self, Runnable action) {
    self.Y0.g("sv_select.ogg");
    action.run();
}
