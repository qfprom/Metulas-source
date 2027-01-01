// FRAGMENT
// Returns the eased hover amount 0..1 of a hit id. Animated only when a7() is true, otherwise 0 or 1.
// Suggested name: hoverAmount
public final float Z3(int page, String hitId) {
    if (a7()) {
        float f1;
        if (hitId != null && hitId.equals(this.w2) && (page < 0 || page == this.b2)) {
            f1 = this.C2;
        } else {
            if (hitId == null || !hitId.equals(this.x2) || page >= 0 && page != this.z2) {
                return 0.0f;
            }
            f1 = this.D2;
        }
        return J4.h3(f1);
    }
    if (!a4(hitId)) {
        return 0.0f;
    }
    return 1.0f;
}
