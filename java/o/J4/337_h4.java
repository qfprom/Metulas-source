// FRAGMENT
// Answer to the question before the start of an app. reason: 1 may not work inside, 3 broke before, 4 is 32 bit, 2 nothing to do on no.
// Suggested name: answerLaunchQuestion. UNSURE: the exact wording of the reasons is in o0.
public final void h4(s app, int reason, boolean yes) {
    if (reason == 2 && !yes) {
        return;
    }
    if (reason == 4 && yes) {
        (new Thread(new o3(this, app, 25), "metulas-32")).start();
        return;
    }
    if (reason == 4) {
        f1.l(this.X0, app.a, "owner");
    }
    if (reason == 1 && !yes) {
        String packageName = app.a;
        f1.d(this.X0).edit().putBoolean("mute:" + packageName, true).apply();
    }
    if (reason == 3 && !yes) {
        f1.l(this.X0, app.a, "broke");
    }
    this.Q0 = app.a;
    this.F4(app, false);
}
