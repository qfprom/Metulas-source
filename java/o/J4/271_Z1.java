// FRAGMENT
// Draws the v57 app library (default content 1624 x 1040): search pill, filter, grid of 4 columns.
// Suggested name: drawLibraryV57. Classes, not J4 fields: o.J4, o.a.
public final void Z1(Canvas canvas, float width, float height) {
    int filter = this.Y1;
    if (filter < 0 || filter >= 5) {
        this.Y1 = 0;
    }
    ArrayList apps = this.B3();
    boolean light = this.a1.getInt("theme", 0) == 1;
    float searchW = Math.min(928.0f, width - 260.0f);
    RectF searchRect = new RectF((width - searchW) / 2.0f, 26.0f, (searchW + width) / 2.0f, 102.0f);
    String query = this.s2.equals("search") ? this.L3.toString() : "";
    this.w0(canvas, this.N3, "search:field", searchRect, 38.0f, this.e, this.l, new x3(this, 15));
    if (this.D3 && this.s2.equals("search")) {
        this.C5(canvas, searchRect, 38.0f, this.j, 3.0f);
    }
    this.M1(canvas, "search_filled_24", searchRect.left + 44.0f, searchRect.centerY(), 32.0f, this.h);
    this.f8(canvas, query.isEmpty() ? "Search apps" : query, 84.0f + searchRect.left, 9.0f + searchRect.centerY(), 24.0f, query.isEmpty() ? this.h : this.f, this.z1, Paint.Align.LEFT, searchRect.width() - 144.0f);
    if (!query.isEmpty()) {
        float searchR = searchRect.right;
        RectF clearRect = new RectF(searchR - 64.0f, searchRect.top + 8.0f, searchR - 8.0f, searchRect.bottom - 8.0f);
        this.w0(canvas, this.N3, "search:clear", clearRect, clearRect.height() / 2.0f, 0, this.l, new f3(this, 16));
        this.M1(canvas, "close_filled_16", clearRect.centerX(), clearRect.centerY(), 24.0f, this.f);
    }
    float filterR = width - 52.0f;
    RectF filterRect = new RectF(filterR - 76.0f, 26.0f, filterR, 102.0f);
    boolean filterActive = this.Y1 != 0 || this.Z1 != 0;
    this.w0(canvas, this.N3, "dd:filter", filterRect, 38.0f, this.a2 == 2 ? this.i : this.e, this.l, new f3(this, 20));
    this.M1(canvas, "filter_filled_24", filterRect.centerX(), filterRect.centerY(), 32.0f, this.a2 == 2 ? -1 : this.f);
    if (filterActive && this.a2 != 2) {
        this.w1.setColor(this.j);
        canvas.drawCircle(filterRect.right - 12.0f, filterRect.top + 12.0f, 8.0f, this.w1);
    }
    if (this.Y1 == 4) {
        this.c3(canvas, width, height, apps);
        this.V1(canvas, width, height, filterRect);
        return;
    }
    float contentR = width - 64.0f;
    float contentB = height - 10.0f;
    float tileW = (contentR - 56.0f - (float) 3 * 34.0f) / (float) 4;
    float tileH = 96.0f * tileW / 170.0f;
    float rowH = tileH + 44.0f + 26.0f;
    float viewH = contentB - 128.0f;
    float maxScroll = Math.max(0.0f, (float) ((apps.size() + 3) / 4) * rowH - 26.0f - viewH);
    this.i2 = maxScroll;
    this.h2 = Math.min(this.h2, maxScroll);
    RectF clip = new RectF(44.0f, 116.0f, contentR + 12.0f, contentB);
    this.i6(this.N3, "scroll", clip, null).j = true;
    if (apps.isEmpty()) {
        this.f8(canvas, this.Z0.m ? "Loading your apps\u2026" : "No apps found", width / 2.0f, height / 2.0f, 28.0f, this.h, this.z1, Paint.Align.CENTER, 0.0f);
    }
    canvas.save();
    canvas.clipRect(clip);
    for (int i = 0; i < apps.size(); i++) {
        s app = (s) apps.get(i);
        float tileL = a.l(tileW, 34.0f, (float) (i % 4), 56.0f);
        float tileT = (float) (i / 4) * rowH + 128.0f - this.h2;
        float tileB = tileT + tileH;
        if (!(tileB + 44.0f < 120.0f) && !(tileT > contentB)) {
            String appId = a.m("app:", app.a);
            String moreId = a.m("more:", app.a);
            RectF tileRect = new RectF(tileL, tileT, tileL + tileW, tileB);
            boolean hovered = this.a4(appId) || this.a4(moreId);
            Float hoverAnim = (Float) this.R2.get(appId);
            float hover = hoverAnim == null ? (hovered ? 1.0f : 0.0f) : J4.h3(hoverAnim.floatValue());
            float scale = (0.024f * hover + 1.0f) * this.T5(this.N3, appId);
            RectF drawn = J4.D6(tileRect, scale);
            float radius = scale * 28.0f;
            float artScale = 0.055f * hover + 1.0f;
            if (app.h) {
                if (this.y4 == null) {
                    this.y4 = new Paint();
                    ColorMatrix gray = new ColorMatrix();
                    gray.setSaturation(0.0f);
                    this.y4.setColorFilter(new ColorMatrixColorFilter(gray));
                }
                canvas.saveLayer(drawn, this.y4);
                this.g0(canvas, drawn, app, radius, true, artScale);
                canvas.restore();
                this.z6(canvas, drawn.left, drawn.top, drawn.right, drawn.bottom, radius, 0x7A000000);
            } else if (J4.N7(app) != 0 || this.L3(app.a) != null) {
                this.g0(canvas, drawn, app, radius, true, artScale);
            } else {
                this.Q3(canvas, drawn, radius, 0);
                this.M1(canvas, "store_filled_24", drawn.centerX(), drawn.centerY() - 16.0f, drawn.height() * 0.36f * artScale, -1);
                this.f8(canvas, "Store", drawn.centerX(), drawn.centerY() + 44.0f, artScale * 24.0f, -1, this.A1, Paint.Align.CENTER, 0.0f);
            }
            if (app.h && hover < 0.5f) {
                this.w1.setColor(0xCC121E25);
                canvas.drawCircle(drawn.right - 28.0f, drawn.top + 28.0f, 20.0f, this.w1);
                this.M1(canvas, "cloud_filled_24", drawn.right - 28.0f, drawn.top + 28.0f, 22.0f, 0xFFF1F4F7);
            }
            boolean running = app.a.equals(this.v2) || app.a.equals(this.U2);
            if (running) {
                RectF ring = new RectF(drawn.left - 2.0f, drawn.top - 2.0f, drawn.right + 2.0f, drawn.bottom + 2.0f);
                this.C5(canvas, new RectF(drawn.left - 4.0f, drawn.top - 4.0f, drawn.right + 4.0f, drawn.bottom + 4.0f), radius + 4.0f, 0x481A8CFF, 7.5f);
                this.C5(canvas, ring, radius + 2.0f, 0xFF1A8CFF, 4.5f);
            }
            if (hover > 0.01f) {
                this.z6(canvas, drawn.left, drawn.top, drawn.right, drawn.bottom, radius, J4.C6(0x38000000, hover));
                if (!running) {
                    this.C5(canvas, drawn, radius, J4.C6(0xCCFFFFFF, hover), 2.8f);
                }
            }
            this.f8(canvas, J4.N7(app) == 0 ? "Meta Quest Store" : app.b, tileRect.centerX(), tileRect.bottom + 32.0f, 20.5f, this.f, this.z1, Paint.Align.CENTER, tileW - 8.0f);
            RectF hit = new RectF(tileRect.left, tileRect.top, tileRect.right, tileRect.bottom + 44.0f - 4.0f);
            if (this.a2 == 0 && this.u2 == null && this.w6 == null && hit.intersect(clip)) {
                this.i6(this.N3, appId, hit, new o3(this, app, 15));
                float drawnR = drawn.right;
                float drawnT = drawn.top;
                RectF moreRect = new RectF(drawnR - 56.0f, drawnT + 10.0f, drawnR - 10.0f, drawnT + 56.0f);
                if (hover > 0.05f) {
                    this.z6(canvas, moreRect.left, moreRect.top, moreRect.right, moreRect.bottom, 23.0f, J4.C6(this.a4(moreId) ? 0xDD0E161B : 0xAA0E161B, hover));
                    this.M1(canvas, "more_horizontal_filled_16", moreRect.centerX(), moreRect.centerY(), 24.0f, J4.C6(-1, hover));
                }
                if (moreRect.intersect(clip)) {
                    this.i6(this.N3, moreId, moreRect, new l3(this, app, tileRect, 0));
                }
            }
        }
    }
    canvas.restore();
    float scrollMax = this.i2;
    if (scrollMax > 0.0f) {
        float thumbH = Math.max(60.0f, viewH * viewH / (viewH + scrollMax));
        float thumbY = a.p(this.h2, this.i2, viewH - thumbH, 128.0f);
        this.z6(canvas, width - 28.0f, thumbY, width - 20.0f, thumbY + thumbH, 4.0f, light ? 0x66000000 : 0x80FFFFFF);
    }
    this.V1(canvas, width, height, filterRect);
}
