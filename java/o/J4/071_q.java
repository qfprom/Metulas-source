// FRAGMENT
// Lambda body: moves a game to the front of the list and opens its detail page. Used by the Steam library.
// Suggested name: selectGame.
public static void q(J4 self, H5 game) {
    ArrayList order = self.j0;
    order.remove(game);
    order.add(0, game);
    self.z9 = game;
    self.l0 = 0;
    self.a0 = 0.0f;
    self.Y0.g("steam_detail_in");
    self.R4(self.N3);
}
