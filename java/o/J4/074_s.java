// FRAGMENT
// Runs a1(token) only while an app is running under the overlay and the launch token is still current.
// Suggested name: tickIfCurrent (lambda body)
public static void s(J4 self, int token) {
    if (!self.X2 && self.e5 && !self.j3 && self.c3.get() == token) {
        self.a1(token);
    }
}
