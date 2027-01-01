// FRAGMENT
// Shows or hides the menu for the overlay over a game; only closes a menu that it opened itself.
// Suggested name: setOverlayShown.
public final void Q5(boolean shown) {
    if (shown) {
        if (this.D3) {
            this.E0();
        }
        this.w2 = null;
        if (!this.I1) {
            this.I1 = true;
            this.j5 = true;
        }
        this.J1 = true;
        this.r6(2, 1.0f);
    } else if (this.j5) {
        this.I1 = false;
        this.j5 = false;
    }
    for (int slot = 0; slot < 3; slot++) {
        this.R4(J4.L9[slot]);
    }
    this.R4(1);
}
