// FRAGMENT
// Packs the render options into one number for the native side: bit 0 p0, bits 1-2 r0, bit 3 n0, bit 4 s0, bit 5 o0, bits 6-7 phone VR mode (0 or 2).
// Suggested name: packRenderFlags.
public final float m3() {
    int base = (this.p0 ? 1 : 0) | (this.r0 & 0x3) << 1;
    int withN0 = this.n0 ? base | 0x8 : base;
    int withS0 = this.s0 ? withN0 | 0x10 : withN0;
    int flags = this.o0 ? withS0 | 0x20 : withS0;
    return (float) (((PhoneVr.c(this.X0) && (!(this.X0 instanceof MainActivity) || !((MainActivity) this.X0).e) ? 0 : 2) & 0x3) << 6 | flags);
}
