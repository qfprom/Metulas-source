// FRAGMENT
// Draws an icon from rift2/icons, tinted when the tint is not 0.
// Suggested name: drawRiftIcon.
public final void z2(Canvas canvas, String icon, float centerX, float centerY, float size, int tint) {
    Bitmap bitmap = this.P3(icon);
    if (bitmap == null || bitmap.isRecycled()) {
        return;
    }
    float half = size * 0.5f;
    RectF target = new RectF(centerX - half, centerY - half, centerX + half, centerY + half);
    if (tint == 0) {
        canvas.drawBitmap(bitmap, null, target, this.x1);
        return;
    }
    Paint paint = this.D0;
    paint.setColorFilter(new PorterDuffColorFilter(tint, PorterDuff.Mode.SRC_IN));
    canvas.drawBitmap(bitmap, null, target, paint);
    paint.setColorFilter(null);
}
