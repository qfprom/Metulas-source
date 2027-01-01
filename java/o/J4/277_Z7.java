// FRAGMENT
// Opens the panel if it is closed, otherwise closes it. Suggested name: togglePanel. E5: minimised panels, E3: slot of a panel.
public final void Z7(D4 panel) {
    if (!this.w4()) {
        boolean wasMinimised = this.E5.remove(panel);
        if (wasMinimised && this.E3(panel) < 0) {
            this.p5(panel);
        } else {
            this.g8();
            int slot = this.E3(panel);
            if (slot < 0) {
                this.p5(panel);
            } else {
                this.u0(slot);
                this.F0(true);
                this.g8();
            }
        }
    }
}
