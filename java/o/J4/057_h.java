// FRAGMENT
// Opens the detail page of one Steam library entry (LEFT-OUT theme; the setter itself is complete).
// Suggested name: openSteamAppDetail
public static void h(J4 menu, H5 steamApp) {
    menu.z9 = steamApp;
    menu.p9 = 0;
    menu.q9 = 0;
    menu.r9 = false;
    menu.V3.i(steamApp);
    menu.h2 = 0.0f;
    menu.Y0.g("sv_select.ogg");
    menu.R4(menu.N3);
}
