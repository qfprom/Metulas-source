// FRAGMENT
// Draws one dock app tile with icon, hover overlay and the mark of an open app. v50 (theme 7) has the press and hover animation.
// Suggested name: drawDockTile
public final void d1(Canvas canvas, RectF rect, int dockIndex, String hitId, boolean active) {
    L12: {
        boolean hovered = a4(hitId);
        boolean isV50 = B4();
        String[] items = J4.T9;
        float radius;
        float x;
        float y;
        float x2;
        float y2;
        int color;
        if (isV50) {
            Float floatValue = (Float) this.R2.get(hitId);
            float alpha = floatValue == null ? hovered ? 1.0f : 0.0f : J4.h3(floatValue.floatValue());
            float f1 = T5(1, hitId);
            RectF rect2 = J4.D6(rect, f1);
            radius = f1 * 16.0f;
            Q3(canvas, rect2, radius, dockIndex);
            M1(canvas, items[dockIndex], rect2.centerX(), rect2.centerY(), f1 * 48.0f, -1);
            if (!(alpha > 0.01f)) {
                break L12;
            }
            x = rect2.left;
            y = rect2.top;
            x2 = rect2.right;
            y2 = rect2.bottom;
            color = J4.C6(0x28FFFFFF, alpha);
        } else {
            Q3(canvas, rect, 16.0f, dockIndex);
            M1(canvas, items[dockIndex], rect.centerX(), rect.centerY(), 48.0f, -1);
            if (!hovered) {
                break L12;
            }
            x = rect.left;
            y = rect.top;
            x2 = rect.right;
            y2 = rect.bottom;
            color = this.l;
            radius = 16.0f;
        }
        z6(canvas, x, y, x2, y2, radius, color);
    }
    if (active) {
        A6(canvas, rect.centerX());
    }
}
