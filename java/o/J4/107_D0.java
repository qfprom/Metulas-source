// FRAGMENT
// Clips the hit zones of one page, from index first on, to a rectangle; removes zones that fall outside. E1 is the scroll offset.
// Suggested name: clipHits
public final void D0(int page, int first, RectF clip) {
    if (this.E1 != 0.0f) {
        float y = this.E1;
        clip = new RectF(clip.left + 0.0f, clip.top + y, clip.right + 0.0f, clip.bottom + y);
    }
    List list = this.i1[page];
    int n1 = list.size() - 1;
    for (; n1 >= first; n1--) {
        RectF rect = new RectF(((F4) list.get(n1)).b);
        if (rect.intersect(clip)) {
            ((F4) list.get(n1)).b = rect;
        } else {
            list.remove(n1);
        }
    }
}
