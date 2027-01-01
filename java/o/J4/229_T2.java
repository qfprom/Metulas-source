// FRAGMENT
// Draws a named image centred at x, y; its longer side becomes size.
// Suggested name: drawImageCentered
public final void T2(Canvas canvas, String name, float centerX, float centerY, float size) {
    Bitmap bitmap = this.G7(name);
    if (bitmap != null) {
        float bitmapWidth = (float) bitmap.getWidth();
        float bitmapHeight = (float) bitmap.getHeight();
        float scale = size / Math.max(1.0f, Math.max(bitmapWidth, bitmapHeight));
        float halfWidth = bitmapWidth * scale / 2.0f;
        float halfHeight = bitmapHeight * scale / 2.0f;
        canvas.drawBitmap(bitmap, null, new RectF(centerX - halfWidth, centerY - halfHeight, centerX + halfWidth, centerY + halfHeight), this.x1);
        return;
    }
}
