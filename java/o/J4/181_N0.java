// FRAGMENT
// Current scroll position of the page that a panel shows.
// Suggested name: scrollOfPanel
public final float N0(int panel) {
    if (I1) {
        I4 window = M3[0];
        if (window.b && window.a == D4.p) {
            if (panel != 4) {
                return u8;
            }
            return s8;
        }
    }
    if (n7 && R1 == D4.n) {
        return o7;
    }
    if (R1 != D4.l || !Z0()) {
        if (R1 != D4.c) {
            return h2;
        }
        return l2;
    }
    T0 browser = Y0();
    S0 browserTab = browser.t();
    int browserMode = browser.d;
    if (browserMode == 0 && browser.e == 4) {
        return browser.R;
    }
    if (browserMode != 0 || browserTab == null) {
        return 0.0f;
    }
    return browserTab.e;
}
