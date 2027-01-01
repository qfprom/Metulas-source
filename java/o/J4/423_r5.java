// FRAGMENT
// Opens the avatar editor in the main window and remembers what was open before. Only v44, v57 and v50 have it.
// Suggested name: openAvatarEditor.
public final void r5() {
    if (this.G1 && this.J7()) {
        I4[] windows = this.M3;
        if (this.I1) {
            I4 openWindow = windows[0];
            if (openWindow.b && openWindow.a == D4.p) {
                return;
            }
        }
        this.g8();
        this.C8 = this.I1;
        I4 oldWindow = windows[0];
        this.B8 = oldWindow.b;
        D4 oldPage = oldWindow.a;
        if (oldPage == D4.p) {
            oldPage = D4.a;
        }
        this.A8 = oldPage;
        this.z8 = this.O0();
        this.D8.clear();
        this.E8.clear();
        this.m8 = 0.0f;
        this.n8 = false;
        this.o8 = false;
        this.p8 = 0;
        this.q8 = 0;
        this.r8 = 0;
        this.s8 = 0.0f;
        this.u8 = 0.0f;
        this.D3 = false;
        this.u2 = null;
        this.a2 = 0;
        this.M4();
        this.u0(0);
        this.R1 = D4.p;
        this.K1 = true;
        this.O1 = 1.0f;
        double openTime = this.F1;
        this.S3 = openTime;
        this.h2 = 0.0f;
        this.i2 = 0.0f;
        I4 window = windows[0];
        window.a = D4.p;
        window.b = true;
        window.d = 1.0f;
        window.i = openTime;
        window.e = 0.0f;
        this.g8();
        if (this.I1) {
            this.J1 = true;
            this.Y0.g("ui_appear2");
        } else {
            this.V6(true);
        }
        this.R4(1);
        for (int slot = 0; slot < 3; slot++) {
            this.R4(J4.L9[slot]);
        }
    }
}
