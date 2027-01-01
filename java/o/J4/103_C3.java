// FRAGMENT
// Finds the topmost hit region of a panel under a point. "grab" selects grab bars (flag j) or normal regions.
// Suggested name: hitTest.
public final F4 C3(float x, float y, int panel, boolean grab) {
    List hits = this.i1[panel];
    for (int i = hits.size() - 1; i >= 0; i--) {
        F4 hit = (F4) hits.get(i);
        if (hit.j == grab && hit.b.contains(x, y)) {
            return hit;
        }
    }
    return null;
}
