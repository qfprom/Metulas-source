// FRAGMENT
// Writes a RectF as 4 floats into an array at slot * 16 + corner * 4.
// Suggested name: putRect
public static void a6(float[] uv, int slot, int corner, RectF rect) {
    int base = corner * 4 + slot * 16;
    uv[base] = rect.left;
    uv[base + 1] = rect.top;
    uv[base + 2] = rect.right;
    uv[base + 3] = rect.bottom;
}
