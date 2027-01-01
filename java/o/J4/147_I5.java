// FRAGMENT
// Opens or closes the extra PC desktop panel (page D4.s = PC) in slot 2. Suggested name: updatePcPanel
public final void I5(boolean forceClose) {
    if (forceClose) {
        this.w5 = false;
    }
    boolean show = !forceClose && this.x4() && this.D7() && this.G1 && this.u5.c.a && this.u5.d == 1 && !this.w5 && !this.w4() && !this.i5.b() && !this.h5.a();
    this.g8();
    int slot = 0;
    boolean present = false;
    boolean changed = false;
    D4 pcPage;
    while (true) {
        pcPage = D4.s;
        if (slot >= 3) {
            break;
        }
        I4[] slots = this.M3;
        I4 panel = slots[slot];
        boolean presentNext;
        boolean changedNext;
        if (!panel.b || panel.a != pcPage) {
            presentNext = present;
            changedNext = changed;
        } else if (!show || slot != 2) {
            I4 emptyPanel = new I4();
            slots[slot] = emptyPanel;
            emptyPanel.a = D4.a;
            emptyPanel.b = false;
            presentNext = present;
            changedNext = true;
        } else {
            presentNext = true;
            changedNext = changed;
        }
        slot++;
        present = presentNext;
        changed = changedNext;
    }
    boolean redraw;
    if (!show || present) {
        redraw = changed;
    } else {
        // LEFT OUT: Steam (show needs x4(); creates the 1660 x 860 PC panel in M3[2])
        redraw = true;
    }
    this.u0(this.O3);
    if (redraw) {
        if (this.D3 && "desk_pc".equals(this.s2)) {
            this.E0();
        }
        int[] surfaces = J4.L9;
        int s = 0;
        while (s < 3) {
            this.R4(surfaces[s]);
            s++;
        }
    }
}
