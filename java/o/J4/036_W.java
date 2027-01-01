// FRAGMENT
// Starts an installed store entry, or begins its download if it is not installed. Suggested name: openStoreEntry
public static void W(J4 self, H5 entry) {
    self.getClass();
    if (entry != null) {
        if (entry.c != null && !entry.c.isEmpty() && self.Z0.l(entry.c)) {
            s app = self.D3(entry.c);
            if (app != null && !app.h) {
                self.F4(app, false);
                return;
            }
            J4.H5(5000L);
            self.j3 = true;
            if (self.Z0.n(entry.c)) {
                self.U2 = null;
                self.i5(entry.c);
                self.s8(entry.c, false);
                return;
            }
            self.j3 = false;
        }
        self.x7(entry);
    }
}
