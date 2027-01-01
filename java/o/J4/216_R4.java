// FRAGMENT
// Marks a panel texture as dirty, so that it is drawn again. Suggested name: invalidate. k1: bit mask of dirty panels.
public final synchronized void R4(int panel) {
    if (panel >= 0) {
        this.k1 = 1 << panel | this.k1;
    }
}
