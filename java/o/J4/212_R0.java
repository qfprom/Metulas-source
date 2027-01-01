// FRAGMENT
// Bit mask of the capture and call state for the native side: 1 in a call (T4.C and T4.M), 2 recording (o0.s), 4 o6.c.
// Suggested name: statusBits.
public final int R0() {
    T4 social = this.d1;
    int callBit = social == null || !social.C || !this.d1.M ? 0 : 1;
    o0 capture = this.c1;
    int bits = capture == null || !capture.s ? callBit : callBit | 0x2;
    if (!this.o6.c) {
        return bits;
    }
    return bits | 0x4;
}
