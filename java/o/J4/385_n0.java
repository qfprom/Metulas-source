// FRAGMENT
// Asks before an app starts (w6 = app, v6 = reason) and shows the question in the library.
// Suggested name: askBeforeLaunch
public final void n0(s app, int reason) {
    if (!this.x4() || this.d0 == null) {
        this.p5(D4.a);
        this.w6 = app;
        this.v6 = reason;
        this.Y0.g("oc_notif_toast.wav");
        this.R4(this.N3);
        return;
    }
    // LEFT OUT: Steam
}
