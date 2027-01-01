// FRAGMENT
// Draws the delete dialog of the file browser over the window (file U8), with Cancel and Delete.
// Suggested name: drawFileDeleteDialog
public final void F1(Canvas canvas, float width, float height) {
    File file = this.U8;
    if (file == null) {
        return;
    }
    boolean isV57 = this.C4();
    Paint paint = this.w1;
    paint.setColor(0xAA000000);
    canvas.drawRect(0.0f, 0.0f, width, height, paint);
    this.i6(this.N3, "fdel:bg", new RectF(0.0f, 0.0f, width, height), new O3(this, 24));
    float left = (width - 640.0f) / 2.0f;
    float top = (height - 290.0f) / 2.0f;
    float radius = 2.0f * (float) (isV57 ? 18 : 10);
    RectF card = new RectF(left, top, 640.0f + left, 290.0f + top);
    this.z6(canvas, card.left, card.top, card.right, card.bottom, radius, this.o);
    this.C5(canvas, card, radius, this.k, 1.5f);
    this.i6(this.N3, "fdel:card", card, new Z1(4));
    String title = file.isDirectory() ? "Permanently delete folder?" : "Permanently delete 1 item?";
    String suffix;
    String name;
    String prefix;
    if (file.isDirectory()) {
        name = file.getName();
        prefix = "The items in \"";
        suffix = "\" will also be deleted.";
    } else {
        name = file.getName();
        prefix = "\"";
        suffix = "\" will be permanently removed from your headset.";
    }
    String message = a.i(prefix, name, suffix);
    Paint.Align alignLeft = Paint.Align.LEFT;
    this.f8(canvas, title, card.left + 36.0f, 64.0f + card.top, 30.0f, this.f, this.A1, alignLeft, 568.0f);
    this.f8(canvas, message, card.left + 36.0f, card.top + 114.0f, 22.0f, this.h, this.z1, alignLeft, 568.0f);
    float buttonTop = card.bottom - 94.0f;
    float cancelLeft = card.left + 36.0f;
    float buttonBottom = buttonTop + 62.0f;
    this.R7(canvas, "fdel:cancel", new RectF(cancelLeft, buttonTop, cancelLeft + 270.0f, buttonBottom), "Cancel", false, new O3(this, 25));
    float deleteRight = card.right - 36.0f;
    RectF deleteRect = new RectF(deleteRight - 270.0f, buttonTop, deleteRight, buttonBottom);
    this.w0(canvas, this.N3, "fdel:ok", deleteRect, isV57 ? 31.0f : 6.0f, 0xFFFF5B5B, 0xFFFF5555, new w3(this, file, 10));
    this.f8(canvas, "Delete", deleteRect.centerX(), deleteRect.centerY() + 8.0f, 23.0f, -1, this.A1, Paint.Align.CENTER, 0.0f);
}
