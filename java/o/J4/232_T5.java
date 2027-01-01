// FRAGMENT
// Scale of a pressed button: shrinks by up to 5 % (v57, v50) or 3 % (others) with the press animation E2.
// y2 = pressed hit id, A2 = its hand or panel index. Suggested name: getPressScale
public final float T5(int hand, String hitId) {
    return this.a7() && hitId != null && this.E2 > 0.001f && hitId.equals(this.y2) && (hand < 0 || hand == this.A2) ? 1.0f - J4.h3(this.E2) * (this.h5() ? 0.05f : 0.03f) : 1.0f;
}
