// FRAGMENT
// Toggles the microphone mute, also for the running party, and redraws panels 1, 2, 4 and 5.
// Suggested name: toggleMic
public final void c8() {
    boolean muted = !y4();
    this.f7 = muted;
    if (this.A7 != null) {
        this.d7 = muted ? 1 : 0;
        T4 objT4 = this.d1;
        if (objT4 != null) {
            objT4.t = muted ? 1 : 0;
        }
    }
    M6(muted);
    R4(1);
    int[] ints = J4.L9;
    for (int i = 0; i < 3; i++) {
        R4(ints[i]);
    }
}
