// FRAGMENT
// Loads the itch.io (o9 == 6) or SideQuest catalogue again and repeats the search. Suggested name: reloadStoreCatalog
public static void Y(J4 self) {
    I5 stores = self.V3;
    if (self.o9 == 6) {
        stores.r = true;
        stores.c.run();
        new Thread(new Z3(stores, 2), "metulas-itch-cat").start();
        if (!self.y9.isEmpty()) {
            stores.F(self.y9);
        }
    } else {
        stores.q = true;
        stores.c.run();
        new Thread(new Z3(stores, 1), "metulas-sq-cat").start();
        if (!self.y9.isEmpty()) {
            stores.E(self.y9);
        }
    }
    self.R4(self.N3);
}
