// FRAGMENT
// Menu button: each overlay takes it first (power, guardian, setup, browser, avatar), else it shows or hides the menu.
// Suggested name: onMenuButton
public final void Y4() {
    if (this.h5.b() || this.i5.d()) {
        return;
    }
    P2 setup = this.g5;
    if (setup.b == 2) {
        O2[] steps = setup.e;
        if (steps.length > 0 && steps[setup.f].a == 16) {
            setup.a.Y0.g("ui_success_01.ogg");
            setup.N(setup.f + 1);
        }
    }
    if (setup.b != 0 || !this.G1) {
        return;
    }
    long now = SystemClock.uptimeMillis();
    if (now - this.l5 < 450L) {
        return;
    }
    this.l5 = now;
    if (this.w4()) {
        if (this.I1) {
            return;
        }
        this.V6(true);
        return;
    }
    if (this.z4) {
        f0 browser = this.f9;
        if (browser != null) {
            browser.m = false;
            U1 browserWindow = browser.a;
            if (!browserWindow.o && !browserWindow.q) {
                browserWindow.r = null;
                browserWindow.c.runOnUiThread(new S1(browserWindow, 2));
            }
            browser.a.f(new I(browser, 3));
            w4 fullscreenCallback = browser.d;
            if (fullscreenCallback != null) {
                fullscreenCallback.a(false);
            }
            browser.c.run();
            return;
        }
    }
    I4 mainPanel = this.M3[0];
    if (mainPanel.b && mainPanel.a == D4.p) {
        this.y3(false);
        return;
    }
    if (this.I1 && this.N1 > 0.5f) {
        this.V6(false);
        return;
    }
    this.g8();
    I4[] panels = this.M3;
    if (!panels[0].b && !panels[1].b && (!panels[2].b && !this.x4())) {
        if (this.v2 == null) {
            this.p5(D4.a);
        } else {
            this.p5(D4.g);
        }
    }
    this.V6(true);
}
