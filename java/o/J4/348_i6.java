// FRAGMENT
// Adds a hit zone to a page. The scroll offset E1 is added to the rectangle.
// Suggested name: addHit
public final F4 i6(int page, String hitId, RectF rect, Runnable action) {
    F4 action2 = new F4();
    action2.h = -1.0f;
    action2.a = page;
    action2.c = hitId;
    if (this.E1 != 0.0f) {
        float y = this.E1;
        rect = new RectF(rect.left + 0.0f, rect.top + y, rect.right + 0.0f, rect.bottom + y);
    }
    action2.b = rect;
    action2.e = action;
    this.i1[page].add(action2);
    return action2;
}
