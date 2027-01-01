// FRAGMENT
// Gives the width of a window slot, or the default width of the active look.
// Suggested name: windowWidth.
public final float Z6(int slot) {
    if (slot == 0 && this.h5.a()) {
        return 1100.0f;
    }
    if (slot == 0 && this.i5.b()) {
        return 1200.0f;
    }
    int defaultWidth = this.x4() ? 1660 : this.A4() || this.z4() || this.q4() || this.u4() ? 1480 : this.C4() ? 1624 : 1536;
    if (slot >= 0) {
        I4[] windows = this.M3;
        if (slot < windows.length) {
            int width = windows[slot].n;
            if (width <= 0) {
                return (float) defaultWidth;
            }
            return (float) width;
        }
    }
    return (float) defaultWidth;
}
