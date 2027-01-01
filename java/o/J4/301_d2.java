// FRAGMENT
// Menu version card of the settings: preview picture, title, text and the selected ring or check mark.
// Suggested name: drawMenuVersionCard
public final void d2(Canvas canvas, RectF rect, z4 version, boolean selected, String hitId, W3 onClick) {
    q3();
    float leftX = rect.left;
    float topY = rect.top;
    float width = rect.width();
    float height = rect.height();
    float radius = 2.0f * (float) (C4() ? 16 : 8);
    w0(canvas, N3, hitId, rect, radius, e, l, onClick);
    if (selected) {
        C5(canvas, rect, radius, j, 3.5f);
    }
    float rightX = leftX + width;
    float bottomY = topY + height;
    RectF previewRect = new RectF(leftX + 14.0f, topY + 14.0f, rightX - 14.0f, bottomY - 102.0f);
    float previewRadius = C4() ? 12.0f : 6.0f;
    int versionId = version.a;
    Bitmap bitmap;
    if (versionId < 0) {
        bitmap = null;
    } else {
        Bitmap[] previews = z0;
        bitmap = versionId >= previews.length ? null : previews[versionId];
    }
    if (bitmap == null || bitmap.isRecycled()) {
        if (versionId == 7) {
            e3(canvas, previewRect, previewRadius);
        } else {
            z6(canvas, previewRect.left, previewRect.top, previewRect.right, previewRect.bottom, previewRadius, 0xFF1A1C20);
            M1(canvas, "oculus_filled_48", previewRect.centerX(), previewRect.centerY(), 46.0f, 0x88FFFFFF);
        }
    } else {
        t1(canvas, previewRect, bitmap, previewRadius);
    }
    C5(canvas, previewRect, previewRadius, 0x28FFFFFF, 1.2f);
    float textX = leftX + 20.0f;
    f8(canvas, (String) version.b, textX, bottomY - 60.0f, 22.0f, f, A1, Paint.Align.LEFT, width - 78.0f);
    v8(canvas, (String) version.d, textX, bottomY - 34.0f, width - 40.0f, 15.5f, h, 20.0f);
    float markX = rightX - 32.0f;
    float markY = bottomY - 68.0f;
    Paint paint = w1;
    if (selected) {
        paint.setColor(i);
        canvas.drawCircle(markX, markY, 14.0f, paint);
        M1(canvas, "check_alt_filled_24", markX, markY, 17.0f, -1);
    } else {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.2f);
        paint.setColor(h);
        canvas.drawCircle(markX, markY, 13.0f, paint);
        paint.setStyle(Paint.Style.FILL);
    }
}
