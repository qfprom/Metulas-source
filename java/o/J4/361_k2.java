// FRAGMENT
// Draws the "New message" popup with the list of friends and known users.
// Name collision: o.a is a class here; J4 has a field with the same name.
// Suggested name: drawNewMessageDialog
public final void k2(Canvas canvas, float width, float height, int fillColor) {
    i6(this.N3, "chat:nmDismiss", new RectF(0.0f, 0.0f, width, height), new V3(this, 16));
    Paint paint = this.w1;
    paint.setColor(0x88000000);
    canvas.drawRect(0.0f, 0.0f, width, height, paint);
    float x = (width - 500.0f) / 2.0f;
    float y = (height - 520.0f) / 2.0f;
    float x2 = 500.0f + x;
    float y2 = y + 520.0f;
    z6(canvas, x, y, x2, y2, 32.0f, this.o);
    C5(canvas, new RectF(x, y, x2, y2), 32.0f, 0x22FFFFFF, 1.4f);
    f8(canvas, "New message", x + 26.0f, y + 44.0f, 24.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
    RectF rect = new RectF(x2 - 56.0f, 12.0f + y, x2 - 14.0f, 54.0f + y);
    w0(canvas, this.N3, "chat:nmClose", rect, 21.0f, fillColor, this.l, new V3(this, 16));
    M1(canvas, "close_filled_24", rect.centerX(), rect.centerY(), 20.0f, this.f);
    ArrayList arrayList = new ArrayList();
    T4 objT4 = this.d1;
    if (objT4 != null) {
        arrayList.addAll(objT4.t());
        ArrayList arrayList2 = objT4.v();
        int count = arrayList2.size();
        int n1 = 0;
        while (n1 < count) {
            int n2 = n1 + 1;
            arrayList.add((R4) arrayList2.get(n1));
            n1 = n2;
        }
    }
    float y3 = y + 76.0f;
    if (arrayList.isEmpty()) {
        float x3 = x + 250.0f;
        f8(canvas, "No friends or Metulas users found yet", x3, y + 230.0f, 19.0f, this.h, this.z1, Paint.Align.CENTER, 452.0f);
        R7(canvas, "chat:nmAdd", new RectF(x3 - 110.0f, 264.0f + y, x3 + 110.0f, 316.0f + y), "Add by @username", true, new d4(this, 6));
    } else {
        for (int i = 0; i < arrayList.size() && 68.0f + y3 < y2 - 16.0f; i++) {
            R4 objR4 = (R4) arrayList.get(i);
            RectF rect2 = new RectF(x + 18.0f, y3, x2 - 18.0f, y3 + 64.0f);
            w0(canvas, this.N3, a.f("chat:nmPick:", i), rect2, 24.0f, this.e, this.l, new e4(this, objR4, 1));
            E4 action = new E4();
            action.a = objR4.a;
            action.b = objR4.b;
            action.e = objR4.b();
            action.h = objR4.f;
            p2(canvas, action, rect2.left + 32.0f, rect2.centerY(), 21.0f);
            Paint.Align align = Paint.Align.LEFT;
            f8(canvas, objR4.b, rect2.left + 64.0f, rect2.centerY() - 2.0f, 19.0f, this.f, this.A1, align, rect2.width() - 170.0f);
            f8(canvas, a.m("@", objR4.b), rect2.left + 64.0f, 19.0f + rect2.centerY(), 15.0f, this.h, this.z1, align, rect2.width() - 170.0f);
            f8(canvas, "Chat", rect2.right - 18.0f, rect2.centerY() + 6.0f, 16.5f, this.j, this.A1, Paint.Align.RIGHT, 0.0f);
            y3 += 72.0f;
        }
    }
}
