// FRAGMENT
// Starts the download of an app update on a new thread.
// Suggested name: startUpdateDownload. Class, not J4 field: o.Y0.
public final void e1() {
    if (this.D6 || this.G6.isEmpty()) {
        return;
    }
    String url = this.G6;
    long size = this.K6;
    this.D6 = true;
    this.L6 = 0.0f;
    this.J6 = "Starting download\u2026";
    V0 notification = Y0.a("update", "Metulas " + this.F6);
    notification.e = this.X0.getPackageName();
    notification.q = new a4(this, 20);
    notification.f = this.t7("metulas.metulas");
    this.Y0.g("sv_select.ogg");
    this.R4(this.N3);
    new Thread(new l4(this, notification, url, size), "metulas-upd-dl").start();
}
