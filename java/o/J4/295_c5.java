// FRAGMENT
// Moves the panel of slot 0 to slot a1 and leaves slot 0 empty. Suggested name: movePanelToSlot.
public final void c5(int slot) {
    if (slot != 0 && slot >= 0 && slot < 3) {
        this.m6(slot);
        int[] panelIds = J4.L9;
        int mainId = panelIds[0];
        int targetId = panelIds[slot];
        I4[] slots = this.M3;
        slots[slot] = slots[0];
        slots[0] = new I4();
        if (this.g9 == mainId) {
            this.g9 = targetId;
        }
        if (this.m4 == mainId) {
            this.m4 = targetId;
        }
    }
}
