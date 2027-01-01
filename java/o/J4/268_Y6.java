// FRAGMENT
// Returns the pixel height of a panel slot, including the room for the bar under it. Suggested name: panelHeight
public final float Y6(int slot) {
    if (slot == 0 && this.h5.a()) {
        return 640.0f;
    }
    if (slot == 0 && this.i5.b()) {
        return 1270.0f;
    }
    float baseH = !this.A4() && !this.z4() && !this.q4() && !this.u4() && !this.x4() ? (this.C4() ? 1040.0f : 960.0f) : 860.0f;
    if (slot >= 0) {
        I4[] slots = this.M3;
        if (slot < slots.length) {
            I4 panel = slots[slot];
            int ownH = panel.o;
            float panelH = ownH <= 0 ? baseH : (float) ownH;
            float extra = 0.0f;
            if (!this.z4() && !this.q4() && !this.u4() && !this.x4()) {
                if (this.A4()) {
                    if (this.R3(panel.a)) {
                        extra = 56.0f;
                    }
                } else if (this.R3(panel.a)) {
                    extra = 160.0f;
                } else if (this.S3(panel.a)) {
                    extra = 64.0f;
                }
            }
            return Math.min((float) J4.J9[J4.L9[slot]], Math.max(64.0f, panelH + extra));
        }
    }
    float extraDefault = this.A4() ? 56.0f : this.z4() || this.q4() || this.u4() || this.x4() ? 0.0f : 160.0f;
    return baseH + extraDefault;
}
