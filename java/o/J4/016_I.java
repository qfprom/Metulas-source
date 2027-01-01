// FRAGMENT
// Selects page p1 (o9) of the store/media style window and resets its detail item, query and scroll; page 6 also starts V3.e().
// Suggested name: selectPage (lambda body)
public static void I(J4 self, int page) {
    self.o9 = page;
    self.z9 = null;
    self.y9 = "";
    self.h2 = 0.0f;
    if (page == 6) {
        self.V3.e();
    }
    self.Y0.g("sv_select.ogg");
    self.R4(self.N3);
}
