// FRAGMENT
// Shows the RESUME panel in the main window when an app is paused.
// Suggested name: showResumePanel. Classes, not J4 fields: o.D4, o.J4.
public final void z5() {
    if (this.w4()) {
        return;
    }
    if (this.x4()) {
        // LEFT OUT: Steam
        return;
    }
    this.E5.remove(D4.g);
    this.g8();
    for (int i = 1; i < 3; i++) {
        I4 side = this.M3[i];
        if (side.b && side.a == D4.g) {
            side.b = false;
            side.d = 0.0f;
        }
    }
    I4 main = this.M3[0];
    boolean mainVisible = main.b;
    if (!mainVisible || main.a != D4.g) {
        if (mainVisible && main.a != D4.g && !this.z4() && !this.q4()) {
            this.c5(this.L5());
        }
        I4 slot = this.M3[0];
        slot.a = D4.g;
        slot.b = true;
        slot.i = this.F1;
        slot.d = 0.0f;
        slot.j = -1;
        slot.m = -1;
        slot.n = this.A4() || this.z4() || this.q4() || this.u4() ? 1480 : this.C4() ? 1624 : 1536;
        slot.o = this.A4() || this.z4() || this.q4() || this.u4() ? 860 : this.C4() ? 1040 : 960;
    }
    this.u0(0);
    for (int k = 0; k < 3; k++) {
        I4 window = this.M3[k];
        if (window.b || window.d > 0.01f) {
            this.R4(J4.L9[k]);
        }
    }
    this.R4(1);
}
