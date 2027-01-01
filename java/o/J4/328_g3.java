// FRAGMENT
// Drop-down button: text left, arrow right; "Unknown source..." is orange.
// Suggested name: drawDropdownButton
public final void g3(Canvas canvas, String hitId, RectF rect, String label, Runnable onClick) {
    w0(canvas, N3, hitId, rect, 8.0f, e, l, onClick);
    f8(canvas, label, rect.left + 24.0f, rect.centerY() + 9.0f, 25.0f, label.toLowerCase(Locale.ROOT).startsWith("unknown source") ? 0xFFE5A35A : f, z1, Paint.Align.LEFT, rect.width() - 80.0f);
    M1(canvas, "chevron_down_filled_24", rect.right - 34.0f, rect.centerY(), 34.0f, f);
}
