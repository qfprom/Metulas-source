// FRAGMENT
// Action of the quit button of a running app: forgets all resume data, closes the app and opens Explore.
// Suggested name: quitApp
public static void j(J4 menu, s app) {
    menu.Y0.g("sfx_back.ogg");
    String packageName = app.a;
    if (packageName != null) {
        menu.d6.add(packageName);
    }
    if (menu.G4 != null && menu.G4.equals(packageName)) {
        menu.F4 = null;
        menu.G4 = null;
    }
    menu.v2 = null;
    menu.U2 = null;
    menu.k3 = null;
    menu.V2 = null;
    menu.Z3 = null;
    menu.j3 = false;
    ReturnService.h(menu.X0);
    ReturnService.f(menu.X0);
    AppCloserService.a(null, false);
    if (d2.c) {
        d2.o();
    }
    menu.G0(app);
    menu.p5(D4.k);
}
