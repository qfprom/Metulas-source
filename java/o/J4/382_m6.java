// FRAGMENT
// Frees the browser (f9) or PC view (l4) of a window slot. Suggested name: releaseSlot.
public final void m6(int slot) {
    if (slot >= 0 && slot < 3) {
        I4 state = this.M3[slot];
        if (state.b) {
            if (state.a == D4.l && this.f9 != null) {
                this.z4 = false;
                this.f9.p();
                this.f9 = null;
            }
            if (this.M3[slot].a == D4.q && this.l4 != null) {
                this.l4.a();
                this.l4 = null;
            }
        }
    }
}
