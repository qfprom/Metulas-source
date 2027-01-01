// FRAGMENT
// Lambda body: handles a menu button press, at most once every 1200 ms.
// Suggested name: onMenuButton.
public static void E(J4 self) {
    if (!self.G1 || !self.e5 || self.j3) {
        return;
    }
    long now = SystemClock.uptimeMillis();
    if (now - self.f3 < 1200L) {
        return;
    }
    self.f3 = now;
    self.Y2 = now;
    boolean appOverlay = self.I1 && self.N1 > 0.5f && self.U2 != null;
    self.Y4();
    if (appOverlay || self.j3) {
        return;
    }
    if (!self.e5) {
        self.Y2 = SystemClock.uptimeMillis();
        self.b3.post(new V3(self, 8));
        return;
    }
    if (self.j3) {
        return;
    }
    int generation = self.c3.get();
    self.a1(generation);
    self.b3.postDelayed(new F3(self, generation, 5), 260L);
}
