// FRAGMENT
// Sets the chosen option of the open store filter group (s9) and redraws. Suggested name: selectStoreFilterOption.
// t9 genre, u9 rating, v9 play mode, w9 player mode, x9 deals.
public static void X(J4 self, int option) {
    if (self.s9 == 0) {
        self.t9 = option;
    } else if (self.s9 == 1) {
        self.u9 = option;
    } else if (self.s9 == 2) {
        self.v9 = option;
    } else if (self.s9 == 3) {
        self.w9 = option;
    } else if (self.s9 == 4) {
        self.x9 = option;
    }
    self.h2 = 0.0f;
    self.Y0.g("sv_select.ogg");
    self.R4(self.N3);
}
