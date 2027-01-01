// FRAGMENT
// Returns whether a panel gets the 64 px extra height: only QUICK and SHARE in v44 and v50.
// Suggested name: hasShortBar. Class, not J4 field: o.D4.
public final boolean S3(D4 panel) {
    if (this.C4() || this.A4() || this.z4() || this.q4() || this.u4() || this.x4()) {
        return false;
    }
    return panel == D4.b || panel == D4.e;
}
