// FRAGMENT
// Draws a large settings tile with icon, title and subtitle. Suggested name: drawSettingsTile
public final void U7(Canvas canvas, String hitId, RectF rect, String icon, String title, String subtitle, Runnable action) {
    this.w0(canvas, this.N3, hitId, rect, 8.0f, this.e, this.l, action);
    this.M1(canvas, icon, rect.left + 44.0f, rect.top + 44.0f, 44.0f, this.f);
    this.f8(canvas, title, rect.left + 24.0f, rect.bottom - 52.0f, 34.0f, this.f, this.z1, Paint.Align.LEFT, rect.width() - 40.0f);
    this.f8(canvas, subtitle, rect.left + 24.0f, rect.bottom - 20.0f, 21.0f, this.h, this.z1, Paint.Align.LEFT, rect.width() - 40.0f);
}
