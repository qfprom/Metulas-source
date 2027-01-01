// FRAGMENT
// Draws one media thumbnail, cropped to fill, with play time and sync badge; loads a missing picture on a thread.
// Name collision: o.a is a class here; J4 has a field with the same name.
// Suggested name: drawMediaThumb
public final void Z2(Canvas canvas, RectF rect, E1 media, float radius) {
    Path path = a.d(canvas);
    path.addRoundRect(rect, radius, radius, Path.Direction.CW);
    canvas.clipPath(path);
    this.w1.setColor(0xFF1F1F1F);
    canvas.drawRect(rect, this.w1);
    Bitmap bitmap = media.e;
    if (bitmap == null) {
        File file = media.a;
        boolean flag = media.b;
        if (file != null) {
            String absolutePath = file.getAbsolutePath();
            boolean load = false;
            synchronized (this.b9) {
                if (this.b9.containsKey(absolutePath)) {
                    bitmap = (Bitmap) this.b9.get(absolutePath);
                } else {
                    load = this.c9.add(absolutePath);
                }
            }
            if (load) {
                new Thread(new U3(this, flag, absolutePath, 0), "metulas-fthumb").start();
            }
        }
    }
    if (bitmap == null) {
        M1(canvas, media.b ? "video_capture_filled_24" : "image_filled_24", rect.centerX(), rect.centerY(), 46.0f, this.h);
    } else {
        float f1 = Math.max(rect.width() / (float) bitmap.getWidth(), rect.height() / (float) bitmap.getHeight());
        float x = (float) bitmap.getWidth() * f1 / 2.0f;
        float y = (float) bitmap.getHeight() * f1 / 2.0f;
        canvas.drawBitmap(bitmap, null, new RectF(rect.centerX() - x, rect.centerY() - y, rect.centerX() + x, rect.centerY() + y), this.x1);
    }
    if (media.b) {
        long time = media.d;
        if (time > 0L) {
            String text = String.format(Locale.US, "%d:%02d", new Object[] {Long.valueOf(time / 60000L), Long.valueOf(media.d / 1000L % 60L)});
            float x2 = X4(text, 18.0f, this.A1);
            float x3 = rect.left + 10.0f;
            float y2 = rect.bottom;
            z6(canvas, x3, y2 - 38.0f, x2 + 42.0f + x3, y2 - 10.0f, 8.0f, 0xB8000000);
            M1(canvas, "play_filled_24", rect.left + 25.0f, rect.bottom - 24.0f, 18.0f, -1);
            f8(canvas, text, rect.left + 38.0f, rect.bottom - 17.0f, 18.0f, -1, this.A1, Paint.Align.LEFT, 0.0f);
        }
    }
    if (s4(media.a)) {
        float x4 = rect.right;
        float y3 = rect.top;
        z6(canvas, x4 - 38.0f, y3 + 10.0f, x4 - 10.0f, y3 + 38.0f, 14.0f, 0xB8000000);
        M1(canvas, "sync_circle_filled_24", rect.right - 24.0f, rect.top + 24.0f, 18.0f, 0xFF6BE467);
    }
    canvas.restore();
}
