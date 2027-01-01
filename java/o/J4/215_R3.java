// FRAGMENT
// Tells whether a panel may have the window bar: never in v1, Home 1.0, Rift and Steam; v17 and v57 all except
// WELCOME and AVATAR; v44 and v50 also without QUICK, NOTIFS, SHARE and RESUME. Suggested name: hasWindowBar (UNSURE: name only)
public final boolean R3(D4 panel) {
    if (this.z4() || this.q4() || this.u4() || this.x4()) {
        return false;
    }
    if (this.A4()) {
        return panel != D4.h/*WELCOME*/ && panel != D4.p/*AVATAR*/;
    }
    if (this.C4()) {
        return panel != D4.h/*WELCOME*/ && panel != D4.p/*AVATAR*/;
    }
    return panel != D4.b/*QUICK*/ && panel != D4.j/*NOTIFS*/ && panel != D4.e/*SHARE*/ && panel != D4.h/*WELCOME*/ && panel != D4.g/*RESUME*/ && panel != D4.p/*AVATAR*/;
}
