// FRAGMENT
// Shift key: one press toggles shift, two presses within 0.45 s switch caps lock on, the next one switches it off.
// Suggested name: onShiftKey
public final void T6() {
    if (this.G8) {
        this.G8 = false;
        this.G3 = false;
    } else {
        boolean shiftOn = this.G3;
        if (shiftOn && this.F1 - this.H8 < 0.45) {
            this.G8 = true;
        } else {
            this.G3 = shiftOn ^ true;
        }
    }
    this.H8 = this.F1;
    this.Y0.g("kb_layout.ogg");
    this.R4(3);
}
