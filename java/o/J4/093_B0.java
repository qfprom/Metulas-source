// FRAGMENT
// Starts the GitHub update check on its own thread, unless a check or a download already runs.
// Suggested name: checkForUpdates
public final void B0() {
    if (!this.C6 && !this.D6) {
        this.C6 = true;
        this.E6 = true;
        this.J6 = "Checking GitHub for updates\u2026";
        R4(this.N3);
        new Thread(new x3(this, 3), "metulas-upd-chk").start();
    }
}
