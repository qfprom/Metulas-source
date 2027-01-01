// FRAGMENT
// Lambda body: launches the app of a game entry, or calls x7 for it, then redraws. Used by the Steam library.
// Suggested name: onGameAction.
public static void K(J4 self, boolean launch, H5 game) {
    if (launch) {
        s app = self.D3(game.c);
        if (app != null) {
            self.F4(app, false);
        }
    } else {
        self.x7(game);
    }
    self.Y0.g("sv_select.ogg");
    self.R4(self.N3);
}
