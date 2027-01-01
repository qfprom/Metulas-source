// FRAGMENT
// Scales a rectangle around its centre. Suggested name: scaleRect
public static RectF D6(RectF rect, float scale) {
    if (Math.abs(scale - 1.0f) < 0.0005f) {
        return rect;
    }
    float cx = rect.centerX();
    float cy = rect.centerY();
    float halfW = rect.width() * 0.5f * scale;
    float halfH = rect.height() * 0.5f * scale;
    return new RectF(cx - halfW, cy - halfH, cx + halfW, cy + halfH);
}
