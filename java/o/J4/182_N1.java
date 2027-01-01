// FRAGMENT
// Draws the question box shown before or after a game is opened inside Metulas (w6 is the app, v6 the reason).
// Suggested name: drawOpenInsideDialog
public final void N1(Canvas canvas, float width, float height) {
    s objs = this.w6;
    if (objs != null) {
        int n1 = this.v6;
        String[] items = o0(objs, n1);
        boolean isQds = x6();
        float radius = (float) (isQds ? 18 : 8) * 2.0f;
        float radius2 = isQds ? 26.0f : 8.0f;
        z6(canvas, 0.0f, 0.0f, width, height, 0.0f, 0xB8000000);
        i6(this.N3, "ask:bg", new RectF(0.0f, 0.0f, width, height), new k4(this, 0));
        float x = Math.min(width - 80.0f, 760.0f);
        float x2 = (width - x) / 2.0f;
        float y = (height - 372.0f) / 2.0f;
        RectF rect = new RectF(x2, y, x2 + x, 372.0f + y);
        i6(this.N3, "ask:box", rect, null);
        z6(canvas, rect.left, rect.top, rect.right, rect.bottom, radius, this.o);
        C5(canvas, rect, radius, this.k, 1.5f);
        float maxWidth = x - 64.0f;
        f8(canvas, items[0], rect.left + 32.0f, rect.top + 56.0f, 28.0f, this.f, this.A1, Paint.Align.LEFT, maxWidth);
        float y2 = v8(canvas, items[1], rect.left + 32.0f, 96.0f + rect.top, maxWidth, 21.0f, this.f, 29.0f);
        v8(canvas, items[2], rect.left + 32.0f, 14.0f + y2, maxWidth, 21.0f, this.h, 29.0f);
        float x3 = rect.right - 32.0f;
        float y3 = rect.bottom;
        RectF rect2 = new RectF(x3 - 240.0f, y3 - 80.0f, x3, y3 - 26.0f);
        float x4 = rect2.left - 20.0f;
        RectF rect3 = new RectF(x4 - 240.0f, rect2.top, x4, rect2.bottom);
        w0(canvas, this.N3, "ask:no", rect3, radius2, this.e, this.l, new z3(this, objs, n1, 1));
        Paint.Align align = Paint.Align.CENTER;
        f8(canvas, items[3], rect3.centerX(), rect3.centerY() + 8.0f, 21.0f, this.f, this.A1, align, 0.0f);
        w0(canvas, this.N3, "ask:ok", rect2, radius2, this.i, this.j, new z3(this, objs, n1, 2));
        f8(canvas, items[4], rect2.centerX(), rect2.centerY() + 8.0f, 21.0f, 0xFFF0F0F0, this.A1, align, 0.0f);
    }
}
