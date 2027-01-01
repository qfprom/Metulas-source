// FRAGMENT
// Settings row with a switch for the Rift settings (only F2 calls it). Returns the next row y.
// Suggested name: drawRiftToggleRow
public final float x2(Canvas canvas, float rightX, float topY, String title, String subtitle, String hitId, boolean on, Runnable onClick) {
    float rowHeight = subtitle.isEmpty() ? 74.0f : 88.0f;
    float rowBottom = topY + rowHeight;
    w0(canvas, N3, hitId, new RectF(320.0f, topY, rightX, rowBottom), 2.0f, 0, 0x16FFFFFF, new e3(3, onClick, this));
    float maxWidth = rightX - 320.0f - 110.0f;
    f8(canvas, title, 326.0f, topY + (subtitle.isEmpty() ? 44.0f : 34.0f), 20.5f, 0xFFEEEEEE, A1, Paint.Align.LEFT, maxWidth);
    if (!subtitle.isEmpty()) {
        f8(canvas, subtitle, 326.0f, topY + 64.0f, 16.5f, 0xFF999999, z1, Paint.Align.LEFT, maxWidth);
    }
    float centerY = rowHeight * 0.5f + topY;
    RectF switchRect = new RectF(rightX - 68.0f, centerY - 16.0f, rightX - 6.0f, centerY + 16.0f);
    z6(canvas, switchRect.left, switchRect.top, switchRect.right, switchRect.bottom, 16.0f, on ? 0xFF005BB7 : 0xFF444444);
    Paint paint = w1;
    paint.setColor(-1);
    canvas.drawCircle(on ? switchRect.right - 16.0f : switchRect.left + 16.0f, switchRect.centerY(), 12.5f, paint);
    paint.setColor(0x1EFFFFFF);
    float nextRowY = 1.0f + rowBottom;
    canvas.drawRect(320.0f, rowBottom, rightX, nextRowY, paint);
    return nextRowY;
}
