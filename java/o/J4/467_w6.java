// FRAGMENT
// v50 only (theme 7): makes corners rounder. Sides up to 84 become full pills, up to 120 at least 24, larger ones at least 28.
// Other themes get the radius back unchanged. Suggested name: adjustRadiusV50
public final float w6(float radius, float width, float height) {
    if (this.B4() && radius > 0.5f) {
        float side = Math.min(Math.abs(width), Math.abs(height));
        if (side >= 24.0f) {
            float half = side / 2.0f;
            if (radius < half - 0.5f) {
                if (side <= 84.0f) {
                    return half;
                }
                return Math.max(radius, side <= 120.0f ? 24.0f : 28.0f);
            }
        }
    }
    return radius;
}
