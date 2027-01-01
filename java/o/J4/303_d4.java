// FRAGMENT
// Draws a square icon button with an active state.
// Suggested name: drawIconToggle.
public final void d4(Canvas canvas, String id, RectF rect, String icon, boolean active, int activeColor, int activeHover, Runnable action) {
    this.w0(canvas, this.N3, id, rect, 8.0f, active ? activeColor : this.e, active ? activeHover : this.l, new e3(3, action, this));
    this.M1(canvas, icon, rect.centerX(), rect.centerY(), 40.0f, active ? 0xFFFFFFFF : this.f);
}
