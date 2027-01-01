// FRAGMENT
// Closes the current main page (not on the welcome page). Files and Settings are added to the set E5 (meaning of E5 not checked here).
// Suggested name: closeMainPage
public static void J(J4 menu) {
    if (!menu.w4()) {
        D4 objD4 = menu.R1;
        if (objD4 == D4.i || objD4 == D4.c) {
            menu.E5.add(objD4);
        }
        menu.K1 = false;
        if (menu.D3) {
            menu.D3 = false;
        }
        menu.Y0.f(0.9f, "ui_disappear2", true);
        menu.R4(1);
    }
}
