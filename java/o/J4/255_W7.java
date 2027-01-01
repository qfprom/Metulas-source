// FRAGMENT
// Adds the three-dot button on every app tile whose hit id starts with the prefix, then draws the open context menu (a3) or dialog (N1).
// Suggested name: drawTileMoreButtons.
public final void W7(Canvas canvas, float width, float height, String prefix) {
    if (this.u2 == null && this.w6 == null && this.a2 == 0) {
        ArrayList hits = new ArrayList(this.i1[this.N3]);
        int count = hits.size();
        for (int i = 0; i < count; i++) {
            F4 hit = (F4) hits.get(i);
            String hitId = hit.c;
            if (hitId != null && hitId.startsWith(prefix)) {
                s app = this.D3(hit.c.substring(prefix.length()));
                if (app != null) {
                    RectF tile = new RectF(hit.b);
                    String moreId = a.m("tmore:", app.a);
                    if (!(tile.height() < 70.0f)) {
                        float tileRight = tile.right;
                        float tileTop = tile.top;
                        RectF button = new RectF(tileRight - 58.0f, 8.0f + tileTop, tileRight - 10.0f, tileTop + 56.0f);
                        this.i6(this.N3, moreId, button, new l3(this, app, tile, 2));
                        boolean alwaysShow = this.s;
                        if (alwaysShow || this.a4(hit.c) || this.a4(moreId)) {
                            float left = button.left;
                            float top = button.top;
                            float right = button.right;
                            float bottom = button.bottom;
                            float radius = this.v4() ? 4.0f : 24.0f;
                            this.z6(canvas, left, top, right, bottom, radius, this.a4(moreId) ? 0xff2e3338 : 0xdd111417);
                            this.M1(canvas, "more_horizontal_filled_16", button.centerX(), button.centerY(), 26.0f, -1);
                        }
                    }
                }
            }
        }
    }
    if (this.u2 != null) {
        this.a3(canvas, width, height);
    }
    if (this.w6 != null) {
        this.N1(canvas, width, height);
    }
}
