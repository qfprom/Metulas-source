// FRAGMENT
// Leaves the avatar editor or share view and restores the panel that was open before (A8 panel, B8 open, C8 keep the group view).
// Suggested name: restorePreviousPanel. a1: silent.
public final void F3(boolean silent) {
    this.g8();
    this.m8 = 0.0f;
    this.n8 = false;
    this.o8 = false;
    this.D8.clear();
    this.E8.clear();
    this.u0(0);
    D4 panel = this.A8;
    this.R1 = panel;
    boolean open = this.B8;
    this.K1 = open;
    I4 main = this.M3[0];
    main.a = panel;
    main.b = open;
    main.d = open ? 1.0f : 0.0f;
    this.g8();
    V4 sounds = this.Y0;
    if (this.C8) {
        if (!silent) {
            sounds.g("ui_disappear2");
        }
    } else {
        this.I1 = false;
        if (!silent) {
            sounds.g("ui_disappear.ogg");
        }
    }
    this.R4(1);
    int[] panelIds = J4.L9;
    for (int i = 0; i < 3; i++) {
        this.R4(panelIds[i]);
    }
}
