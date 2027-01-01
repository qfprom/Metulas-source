// FRAGMENT
// Draws a large quick settings tile (icon, title, subtitle) with press scale. Suggested name: drawQuickTile. a7: active.
public final void V7(Canvas canvas, String hitId, RectF rect, String icon, String title, String subtitle, boolean active, Runnable action) {
    this.w0(canvas, this.N3, hitId, rect, 28.0f, active ? this.i : this.e, this.l, new e3(3, action, this));
    float scale = this.T5(this.N3, hitId);
    int color = active ? -1 : this.f;
    canvas.save();
    canvas.scale(scale, scale, rect.centerX(), rect.centerY());
    this.M1(canvas, icon, rect.left + 44.0f, rect.top + 42.0f, 36.0f, color);
    this.f8(canvas, title, rect.left + 26.0f, rect.bottom - 52.0f, 26.5f, color, this.A1, Paint.Align.LEFT, rect.width() - 44.0f);
    this.f8(canvas, subtitle, rect.left + 26.0f, rect.bottom - 20.0f, 17.5f, active ? 0xccffffff : this.h, this.z1, Paint.Align.LEFT, rect.width() - 44.0f);
    canvas.restore();
}
