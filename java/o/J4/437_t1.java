// FRAGMENT
// Draws a picture in a dark rounded tile (0xFF1F1F1F).
// Suggested name: drawThumbnail
public final void t1(Canvas canvas, RectF rect, Bitmap bitmap, float radius) {
    this.z6(canvas, rect.left, rect.top, rect.right, rect.bottom, radius, 0xFF1F1F1F);
    if (bitmap == null || bitmap.isRecycled()) {
        return;
    }
    this.l1(canvas, rect, bitmap, radius, 1.0f, 255);
}
