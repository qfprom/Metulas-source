// FRAGMENT
// Shows or hides the menu as an overlay above a running game. packageName is the game below it.
// Suggested name: setOverlayVisible
public final void n5(String packageName, boolean visible) {
    if (!visible) {
        this.D3 = false;
        this.I1 = false;
        f0 browser = this.f9;
        if (browser != null) {
            browser.a.f(new I(browser, 8));
        }
        this.Y0.g("ui_disappear.ogg");
        return;
    }
    this.G1 = true;
    this.I1 = true;
    this.i6 = false;
    this.e6 = 0L;
    if (!this.b5 && !this.f5) {
        this.Q4();
    }
    v0 battery = this.W3;
    if (battery != null) {
        if (battery.j) {
            battery.j = false;
            battery.c();
        }
        this.W3.c();
    }
    f0 browser2 = this.f9;
    if (browser2 != null) {
        browser2.a.f(new I(browser2, 6));
        browser2.a.i();
        if (browser2.m) {
            browser2.D();
        }
    }
    B23: {
        if (packageName == null || packageName.isEmpty()) {
            String lastApp = this.v2;
            if (lastApp == null || this.D3(lastApp) == null) {
                break B23;
            }
            this.U2 = this.v2;
        } else {
            this.v2 = packageName;
            this.U2 = packageName;
            if (this.D3(packageName) == null) {
                this.Z0.q(2000L);
            }
            if (this.D3(packageName) == null) {
                this.p5(D4.a);
                break B23;
            }
        }
        this.z5();
    }
    this.k0 = null;
    this.a0 = 0.0f;
    this.Q = 0;
    this.N1 = 0.01f;
    this.M3[0].d = 0.01f;
    this.O1 = 0.01f;
    if (this.B7() != null) {
        // LEFT OUT: Steam
    }
    this.Y0.g("ui_appear.ogg");
    this.R4(2);
    this.R4(1);
    this.R4(3);
    this.R4(4);
    this.R4(5);
    this.R4(6);
}
