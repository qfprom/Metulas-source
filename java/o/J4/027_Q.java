// FRAGMENT
// Click wrapper of the v57 dock: click sound, runs the action, redraws the dock (panel 1) and the current panel.
// Suggested name: runDockClick (lambda body)
public static void Q(J4 self, Runnable action) {
    self.Y0.g("v57_dock_click");
    action.run();
    self.R4(1);
    self.R4(self.N3);
}
