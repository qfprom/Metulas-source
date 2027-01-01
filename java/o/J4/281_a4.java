// FRAGMENT
// Returns whether the pointer is on the hit area with this id.
// Suggested name: isHovered.
public final boolean a4(String id) {
    if (!id.equals(this.w2)) {
        return false;
    }
    int pointerSurface = this.n6;
    return pointerSurface < 0 || pointerSurface == this.b2;
}
