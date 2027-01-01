// FRAGMENT
// Gives the width of the content on a panel: the window width, at most the panel width.
// Suggested name: contentWidth.
public final float g5(int panel) {
    int slot = J4.X6(panel);
    int width;
    if (slot >= 0) {
        I4[] windows = this.M3;
        if (windows[slot].n > 0 && !this.n8() && !this.w4()) {
            width = Math.min(J4.I9[panel], windows[slot].n);
            return (float) width;
        }
    }
    width = J4.I9[panel];
    return (float) width;
}
