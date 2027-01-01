// FRAGMENT
// Attaches the in-game overlay activity and opens the RESUME page for the running app. Suggested name: attachOverlay
public final void p0(OverlayActivity overlay, String pkg) {
    this.W2 = overlay;
    this.G1 = true;
    this.e5 = true;
    this.I1 = true;
    this.N1 = 1.0f;
    this.i6 = false;
    this.e6 = 0L;
    D4 resumePage = D4.g;
    if (pkg == null || pkg.isEmpty()) {
        String lastPkg = this.v2;
        if (lastPkg != null && this.D3(lastPkg) != null) {
            this.U2 = this.v2;
            this.p5(resumePage);
        }
    } else {
        this.v2 = pkg;
        this.U2 = pkg;
        if (this.D3(pkg) == null) {
            this.Z0.q(5000L);
            this.p5(D4.a);
        } else {
            this.p5(resumePage);
        }
    }
    this.M3[0].d = 1.0f;
    this.O1 = 1.0f;
    this.u4 = true;
    if (this.d1 != null) {
        this.M7();
    }
    this.U3.c();
    this.R4(2);
    this.R4(1);
    this.R4(3);
    this.R4(6);
}
