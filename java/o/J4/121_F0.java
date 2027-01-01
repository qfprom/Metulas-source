// FRAGMENT
// Closes the panel in the current window slot and frees its browser or PC view. Suggested name: closePanel. a1: play the close sound.
// The check of z4/q4/u4/x4 (v1, Home 1.0, Rift, SteamVR) only chooses whether a sound plays.
public final void F0(boolean playSound) {
    if (!this.w4()) {
        this.E5.remove(this.R1);
        D4 panel = this.R1;
        if (panel == D4.s || playSound && panel == D4.l && this.Z0()) {
            this.w5 = true;
        }
        this.K1 = false;
        int slot = this.O3;
        if (slot >= 0) {
            I4[] slots = this.M3;
            if (slot < slots.length) {
                slots[slot].b = false;
                this.R4(J4.L9[slot]);
            }
        }
        if (this.P3 >= 0) {
            this.P3 = -1;
            this.E7();
        }
        if (this.D3) {
            this.D3 = false;
        }
        if (this.R1 == D4.l && this.f9 != null) {
            this.z4 = false;
            this.f9.p();
            this.f9 = null;
        }
        if (this.R1 == D4.q && this.l4 != null) {
            this.l4.a();
            this.l4 = null;
        }
        boolean isV57 = this.C4();
        if ((isV57 || this.A4() || this.z4() || this.q4() || this.u4() || this.x4()) && playSound) {
            this.Y0.f(0.9f, "ui_disappear2", true);
        }
        this.R4(1);
    }
}
