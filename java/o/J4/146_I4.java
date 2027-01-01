// FRAGMENT
// Starts entry index of the Rift library list ia. This list only exists in the Rift menu (theme 5).
// Entry 0 switches the Rift world N, 5 opens the browser, 6 the store; the demos look for an installed app.
// Suggested name: launchRiftEntry
public final void I4(int index) {
    if (index < 0) {
        return;
    }
    String[][] entries = J4.ia;
    if (index >= entries.length) {
        return;
    }
    this.Y0.g("v57_app_launch");
    this.a1.edit().putLong(this.c0("t_rift:" + entries[index][0]), System.currentTimeMillis()).apply();
    if (index == 0) {
        int world = this.N;
        this.N = world == 0 ? 1 : world == 1 ? 2 : 0;
        this.a1.edit().putInt("env_mode", 0).apply();
        this.U6("Entered " + (new String[]{"Rift Core 2.0 Void", "Oculus Rift Home 2.0", "Rift Movie Lounge"})[this.N]);
        this.R4(1);
        this.R4(this.N3);
        return;
    }
    if (index == 5) {
        this.U = true;
        this.p5(D4.l);
        return;
    }
    if (index == 6) {
        this.V3.f();
        this.p5(D4.o);
        return;
    }
    String entryId = entries[index][0];
    Iterator it = this.Z0.l.iterator();
    while (it.hasNext()) {
        s app = (s) it.next();
        String packageName = app.a.toLowerCase(Locale.ROOT);
        if ("first_contact".equals(entryId) && packageName.contains("firstcontact") || "first_steps".equals(entryId) && packageName.contains("firststeps") || "dreamdeck".equals(entryId) && packageName.contains("dreamdeck")) {
            this.F4(app, false);
            return;
        }
    }
    this.T = index;
    this.L = 0;
    this.p5(D4.a);
    this.R4(this.N3);
    this.R4(1);
}
