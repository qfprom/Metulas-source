// FRAGMENT
// Draws a round 60 px icon button, grey and inactive when not enabled.
// Suggested name: drawRoundIconButton.
public final void c4(float centerX, float centerY, Canvas canvas, Runnable action, String id, String icon, boolean enabled) {
    this.w0(canvas, this.N3, id, new RectF(centerX - 30.0f, centerY - 30.0f, centerX + 30.0f, 30.0f + centerY), 30.0f, 0, enabled ? this.l : 0, enabled ? action : null);
    this.M1(canvas, icon, centerX, centerY, 32.0f, enabled ? this.f : 0x4CFFFFFF);
}
