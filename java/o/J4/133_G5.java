// FRAGMENT
// Returns the used height in pixels of a surface: content height plus window bar, limited by J9.
// Suggested name: getUsedSurfaceHeight. Classes, not J4 fields: o.D4, o.J4.
public final int G5(int surface) {
    int fullHeight = J4.J9[surface];
    int windowIndex = J4.X6(surface);
    if (surface == 2 && (this.h5.a() || this.i5.b()) || windowIndex < 0) {
        return fullHeight;
    }
    I4[] windows = this.M3;
    I4 window = windows[windowIndex];
    if (this.I1) {
        I4 main = windows[0];
        if (main.b && main.a == D4.p && (surface == 4 || surface == 5)) {
            return Math.min(fullHeight, 1124);
        }
    }
    int savedHeight = window.o;
    int contentHeight = savedHeight <= 0 ? (int) (this.A4() || this.z4() ? 860.0f : this.C4() ? 1040.0f : 960.0f) : savedHeight;
    int barHeight;
    if (this.z4()) {
        barHeight = 0;
    } else if (this.A4()) {
        barHeight = this.R3(window.a) ? (int) Math.ceil(56.0) : 0;
    } else if (this.R3(window.a)) {
        barHeight = (int) Math.ceil(160.0);
    } else {
        barHeight = this.S3(window.a) ? (int) Math.ceil(64.0) : 0;
    }
    return Math.min(fullHeight, Math.max(64, contentHeight + barHeight + 4));
}
