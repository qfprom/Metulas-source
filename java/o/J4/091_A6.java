// FRAGMENT
// Draws the 'running' mark under a dock tile: 32 x 7 px at y 264..271.
// Suggested name: drawRunningMark.
public final void A6(Canvas canvas, float centerX) {
    this.z6(canvas, centerX - 16.0f, 264.0f, centerX + 16.0f, 271.0f, 4.0f, this.a1.getInt("theme", 0) == 1 ? 0x99232323 : 0x99FFFFFF);
}
