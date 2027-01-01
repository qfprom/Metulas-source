// FRAGMENT
// Returns a rectangle scaled for the hover and press animation of a hit id.
// Suggested name: getAnimatedRect.
public final RectF Y3(RectF rect, String id) {
    float hoverScale = this.Z3(this.N3, id) * 0.03f + 1.0f;
    float scale = this.T5(this.N3, id) * hoverScale;
    return new RectF(rect.centerX() - rect.width() * 0.5f * scale, rect.centerY() - rect.height() * 0.5f * scale, rect.width() * 0.5f * scale + rect.centerX(), rect.height() * 0.5f * scale + rect.centerY());
}
