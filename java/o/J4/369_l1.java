// FRAGMENT
// Draws a bitmap cropped to fill a rounded rectangle, with zoom and alpha. v50 enlarges the radius.
// Suggested name: drawBitmapCover
public final void l1(Canvas canvas, RectF rect, Bitmap bitmap, float radius, float zoom, int alpha) {
    if (bitmap != null && !bitmap.isRecycled() && bitmap.getWidth() > 0 && bitmap.getHeight() > 0) {
        if (B4() && radius > 0.5f && rect.width() > 40.0f) {
            radius = Math.max(radius, Math.min(24.0f, Math.min(rect.width(), rect.height()) * 0.24f));
        }
        WeakHashMap weakHashMap = this.u6;
        BitmapShader bitmapShader = (BitmapShader) weakHashMap.get(bitmap);
        if (bitmapShader == null) {
            Shader.TileMode tileMode = Shader.TileMode.CLAMP;
            bitmapShader = new BitmapShader(bitmap, tileMode, tileMode);
            weakHashMap.put(bitmap, bitmapShader);
        }
        float f1 = (float) bitmap.getWidth();
        float f2 = (float) bitmap.getHeight();
        float f3 = Math.max(1.0f, zoom) * Math.max(rect.width() / f1, rect.height() / f2);
        float f4 = rect.centerX();
        float f5 = rect.centerY();
        Matrix matrix = this.t6;
        matrix.setScale(f3, f3);
        matrix.postTranslate(f4 - f1 * f3 * 0.5f, f5 - f2 * f3 * 0.5f);
        bitmapShader.setLocalMatrix(matrix);
        Paint paint = this.s6;
        paint.setShader(bitmapShader);
        paint.setAlpha(alpha);
        canvas.drawRoundRect(rect, radius, radius, paint);
        paint.setShader(null);
        paint.setAlpha(255);
    }
}
