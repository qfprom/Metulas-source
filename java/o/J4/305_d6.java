// FRAGMENT
// Updates the Guardian mode text F9 from the app boundary, or reads the headset boundary once in a thread.
// Suggested name: refreshGuardianMode
public final void d6() {
    s1 boundary = i5;
    if (a1.getBoolean("no_boundary", false)) { // not in the original
        if (!"Off".equals(F9)) {
            F9 = "Off";
            h6();
        }
        return;
    }
    if (boundary.n) {
        if (!(boundary.m ? "Stationary" : "Roomscale").equals(F9)) {
            F9 = i5.m ? "Stationary" : "Roomscale";
            h6();
        }
    } else if (!G9) {
        G9 = true;
        new Thread(new d4(this, 26), "metulas-guardian").start();
    }
}
