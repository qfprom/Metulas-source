// FRAGMENT
// Marks all three window panels and the dock (1) as dirty. Suggested name: invalidateAll.
public final void h6() {
    int[] panelIds = J4.L9;
    int i = 0;
    while (true) {
        if (i >= 3) {
            this.R4(1);
            break;
        }
        this.R4(panelIds[i]);
        i = i + 1;
    }
}
