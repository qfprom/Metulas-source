// FRAGMENT
// Selects the library by menu version, then draws the v44 and v50 library (default content 1536 x 960): 4 columns.
// Suggested name: drawLibrary. Not in the package list, but the v44 and v50 library is only here. Classes, not J4 fields: o.J4, o.a.
public final void T1(Canvas canvas, float width, float height) {
    if (this.x4()) {
        // LEFT OUT: Steam
        return;
    }
    if (this.u4()) {
        // LEFT OUT: Rift
        return;
    }
    if (this.q4()) {
        // LEFT OUT: Home 1.0
        return;
    }
    if (this.z4()) {
        this.X1(canvas, width, height);
        this.W7(canvas, width, height, "v1app:");
        return;
    }
    if (this.A4()) {
        this.Y1(canvas, width, height);
        this.W7(canvas, width, height, "v17app:");
        return;
    }
    if (this.C4()) {
        this.Z1(canvas, width, height);
        return;
    }
    ArrayList apps = this.B3();
    this.f8(canvas, "App Library", 40.0f, 74.0f, 34.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
    RectF filterRect = new RectF(width - 360.0f, 30.0f, width - 40.0f, 98.0f);
    float sortR = filterRect.left - 16.0f;
    RectF sortRect = new RectF(sortR - 300.0f, 30.0f, sortR, 98.0f);
    float searchR = sortRect.left - 16.0f;
    RectF searchButton = new RectF(searchR - 68.0f, 30.0f, searchR, 98.0f);
    if (this.H3) {
        RectF searchField = new RectF(300.0f, 30.0f, searchButton.left - 16.0f, 98.0f);
        this.z6(canvas, searchField.left, searchField.top, searchField.right, searchField.bottom, 8.0f, this.e);
        this.C5(canvas, searchField, 8.0f, 0xFF1364E7, 3.0f);
        String query = this.s2.equals("search") ? this.L3.toString() : "";
        this.f8(canvas, query.isEmpty() ? "Search apps" : query, searchField.left + 24.0f, searchField.centerY() + 9.0f, 25.0f, query.isEmpty() ? this.h : this.f, this.z1, Paint.Align.LEFT, searchField.width() - 90.0f);
        float fieldR = searchField.right;
        RectF clearRect = new RectF(fieldR - 62.0f, searchField.top + 6.0f, fieldR - 6.0f, searchField.bottom - 6.0f);
        this.w0(canvas, this.N3, "search:clear", clearRect, 8.0f, 0, this.l, new f3(this, 16));
        this.M1(canvas, "close_filled_24", clearRect.centerX(), clearRect.centerY(), 28.0f, this.f);
        this.i6(this.N3, "search:field", new RectF(searchField.left, searchField.top, searchField.right - 62.0f, searchField.bottom), new f3(this, 17));
    }
    this.w0(canvas, this.N3, "search", searchButton, 8.0f, this.H3 ? this.i : this.e, this.l, new f3(this, 18));
    this.M1(canvas, "search_filled_24", searchButton.centerX(), searchButton.centerY(), 36.0f, this.f);
    this.g3(canvas, "dd:sort", sortRect, J4.X9[this.Z1], new f3(this, 19));
    int savedFilter = this.Y1;
    if (savedFilter < 0 || savedFilter >= 5) {
        this.Y1 = 0;
    }
    String filterLabel;
    if (this.Z0.m) {
        filterLabel = "Loading\u2026";
    } else {
        int filter = this.Y1;
        String filterName = J4.W9[filter];
        int filterCount = this.M0(filter);
        filterLabel = filterName + " (" + filterCount + ")";
    }
    this.g3(canvas, "dd:filter", filterRect, filterLabel, new f3(this, 20));
    if (this.Y1 == 4) {
        this.c3(canvas, width, height, apps);
        this.U1(canvas, width, height, sortRect, filterRect);
        return;
    }
    float contentR = width - 60.0f;
    float contentB = height - 10.0f;
    float tileW = (contentR - 40.0f - (float) 3 * 24.0f) / (float) 4;
    float tileH = 96.0f * tileW / 170.0f;
    float rowH = tileH + 24.0f;
    float viewH = contentB - 128.0f;
    float maxScroll = Math.max(0.0f, (float) ((apps.size() + 3) / 4) * rowH - 24.0f - viewH);
    this.i2 = maxScroll;
    this.h2 = Math.min(this.h2, maxScroll);
    RectF clip = new RectF(32.0f, 120.0f, contentR + 8.0f, contentB);
    this.i6(this.N3, "scroll", clip, null).j = true;
    if (apps.isEmpty()) {
        this.f8(canvas, this.Z0.m ? "Loading your apps\u2026" : "No apps here yet", width / 2.0f, height / 2.0f, 30.0f, this.h, this.z1, Paint.Align.CENTER, 0.0f);
    }
    canvas.save();
    canvas.clipRect(clip);
    for (int i = 0; i < apps.size(); i++) {
        s app = (s) apps.get(i);
        float tileL = a.l(tileW, 24.0f, (float) (i % 4), 40.0f);
        float tileT = (float) (i / 4) * rowH + 128.0f - this.h2;
        float tileB = tileT + tileH;
        if (!(tileB < 120.0f) && !(tileT > contentB)) {
            String appId = a.m("app:", app.a);
            String moreId = a.m("more:", app.a);
            RectF tileRect = new RectF(tileL, tileT, tileL + tileW, tileB);
            boolean hovered = this.a4(appId) || this.a4(moreId);
            float hover;
            if (this.B4()) {
                Float hoverAnim = (Float) this.R2.get(appId);
                hover = hoverAnim == null ? (hovered ? 1.0f : 0.0f) : J4.h3(hoverAnim.floatValue());
            } else {
                hover = 0.0f;
            }
            RectF drawn = this.B4() ? J4.D6(tileRect, this.T5(this.N3, appId) * (0.024f * hover + 1.0f)) : tileRect;
            if (app.h) {
                if (this.y4 == null) {
                    this.y4 = new Paint();
                    ColorMatrix gray = new ColorMatrix();
                    gray.setSaturation(0.0f);
                    this.y4.setColorFilter(new ColorMatrixColorFilter(gray));
                }
                canvas.saveLayer(drawn, this.y4);
                this.g0(canvas, drawn, app, 17.0f, true, 1.0f);
                canvas.restore();
                this.z6(canvas, drawn.left, drawn.top, drawn.right, drawn.bottom, 17.0f, 0x7A000000);
                if (!hovered) {
                    this.w1.setColor(0xCC222326);
                    canvas.drawCircle(drawn.right - 30.0f, drawn.top + 30.0f, 20.0f, this.w1);
                    if (this.G7("download_24.png") == null) {
                        this.M1(canvas, "cloud_filled_24", drawn.right - 30.0f, drawn.top + 30.0f, 22.0f, 0xFFE8E8E8);
                    } else {
                        this.T2(canvas, "download_24.png", drawn.right - 30.0f, drawn.top + 30.0f, 22.0f);
                    }
                    this.f8(canvas, app.b, 14.0f + drawn.left, drawn.bottom - 16.0f, 20.0f, 0xFFD0D0D4, this.A1, Paint.Align.LEFT, drawn.width() - 28.0f);
                }
            } else {
                this.g0(canvas, drawn, app, 17.0f, true, hover * 0.055f + 1.0f);
                if (app.f) {
                    float badgeW = this.X4("Unknown Sources", 17.0f, this.A1);
                    float badgeL = drawn.left;
                    float badgeT = drawn.top;
                    this.z6(canvas, badgeL + 10.0f, badgeT + 10.0f, badgeL + 30.0f + badgeW, badgeT + 40.0f, 6.0f, 0xB0000000);
                    this.f8(canvas, "Unknown Sources", drawn.left + 20.0f, drawn.top + 31.0f, 17.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
                }
            }
            if (hovered) {
                this.w1.setShader(new LinearGradient(0.0f, drawn.top, 0.0f, drawn.bottom, 0x700A0E16, 0xCC0A0D13, Shader.TileMode.CLAMP));
                canvas.drawRoundRect(drawn, 17.0f, 17.0f, this.w1);
                this.w1.setShader(null);
                if (app.h) {
                    float installY = drawn.height() * 0.34f + drawn.top;
                    float installW = this.X4("Install", 21.0f, this.A1);
                    float installL = drawn.centerX() - (installW + 28.0f) / 2.0f;
                    float installIconX = installL + 12.0f;
                    if (this.G7("download_24.png") == null) {
                        this.M1(canvas, "cloud_filled_24", installIconX, installY, 24.0f, -1);
                    } else {
                        this.T2(canvas, "download_24.png", installIconX, installY, 22.0f);
                    }
                    this.f8(canvas, "Install", installL + 28.0f, installY + 7.0f, 21.0f, -1, this.A1, Paint.Align.LEFT, 0.0f);
                    this.f8(canvas, app.b, drawn.left + 16.0f, drawn.bottom - 40.0f, 21.0f, -1, this.A1, Paint.Align.LEFT, drawn.width() - 78.0f);
                    this.f8(canvas, "Not installed", drawn.left + 16.0f, drawn.bottom - 15.0f, 16.0f, 0xFFC0C4CC, this.z1, Paint.Align.LEFT, drawn.width() - 78.0f);
                } else {
                    float openY = drawn.height() * 0.34f + drawn.top;
                    float openW = this.X4("Open", 21.0f, this.A1);
                    float openL = drawn.centerX() - (openW + 32.0f) / 2.0f;
                    this.M1(canvas, "play_circle_filled_24", openL + 12.0f, openY, 26.0f, -1);
                    this.f8(canvas, "Open", openL + 30.0f, openY + 7.5f, 21.0f, -1, this.A1, Paint.Align.LEFT, 0.0f);
                    this.f8(canvas, app.b, drawn.left + 16.0f, drawn.bottom - 40.0f, 21.0f, -1, this.A1, Paint.Align.LEFT, drawn.width() - 78.0f);
                    this.f8(canvas, this.k6(app.a), drawn.left + 16.0f, drawn.bottom - 15.0f, 16.0f, 0xFFC0C4CC, this.z1, Paint.Align.LEFT, drawn.width() - 78.0f);
                }
                this.C5(canvas, drawn, 17.0f, 0xFF317CF2, 3.0f);
            } else if (app.a.equals(this.v2) || app.a.equals(this.U2)) {
                RectF ring = new RectF(drawn.left - 2.0f, drawn.top - 2.0f, drawn.right + 2.0f, drawn.bottom + 2.0f);
                this.C5(canvas, new RectF(drawn.left - 4.0f, drawn.top - 4.0f, drawn.right + 4.0f, drawn.bottom + 4.0f), 21.0f, 0x481A8CFF, 7.5f);
                this.C5(canvas, ring, 19.0f, 0xFF1A8CFF, 4.5f);
            }
            RectF hit = new RectF(drawn);
            if (this.a2 == 0 && this.u2 == null && this.w6 == null && hit.intersect(clip)) {
                this.i6(this.N3, appId, hit, new o3(this, app, 15));
                float drawnR = drawn.right;
                float drawnB = drawn.bottom;
                RectF moreRect = new RectF(drawnR - 56.0f, drawnB - 56.0f, drawnR - 8.0f, drawnB - 8.0f);
                if (hovered) {
                    if (this.a4(moreId)) {
                        this.z6(canvas, moreRect.left, moreRect.top, moreRect.right, moreRect.bottom, 24.0f, 0x44FFFFFF);
                    }
                    this.M1(canvas, "more_vertical_filled_24", moreRect.centerX(), moreRect.centerY(), 26.0f, -1);
                }
                if (moreRect.intersect(clip)) {
                    this.i6(this.N3, moreId, moreRect, new l3(this, app, drawn, 0));
                }
            }
        }
    }
    canvas.restore();
    float scrollMax = this.i2;
    if (scrollMax > 0.0f) {
        float thumbH = Math.max(60.0f, viewH * viewH / (viewH + scrollMax));
        float thumbY = a.p(this.h2, this.i2, viewH - thumbH, 128.0f);
        this.z6(canvas, width - 32.0f, thumbY, width - 24.0f, thumbY + thumbH, 4.0f, 0x99FFFFFF);
    }
    float topAnim = this.j2;
    if (topAnim > 0.02f && this.a2 == 0 && this.u2 == null && this.w6 == null) {
        float topInverse = 1.0f - topAnim;
        float topEase = 1.0f - topInverse * topInverse * topInverse;
        float topW = this.X4("Scroll to top", 21.0f, this.A1) + 64.0f;
        float topX = width / 2.0f;
        float topY = a.o(1.0f, topEase, 26.0f, contentB - 30.0f);
        float topHalf = topW / 2.0f;
        RectF topRect = new RectF(topX - topHalf, topY - 23.0f, topHalf + topX, topY + 23.0f);
        canvas.saveLayerAlpha(topRect.left - 8.0f, topRect.top - 8.0f, topRect.right + 8.0f, topRect.bottom + 8.0f, Math.round(255.0f * topEase));
        float topScale = topEase * 0.1f + 0.9f;
        canvas.scale(topScale, topScale, topX, topY);
        this.w0(canvas, this.N3, "lib:top", topRect, 23.0f, 0xE628292D, this.i, new f3(this, 21));
        this.M1(canvas, "arrow_up_circle_filled_24", topRect.left + 26.0f, topY, 24.0f, -1);
        this.f8(canvas, "Scroll to top", topRect.left + 46.0f, topY + 7.5f, 21.0f, -1, this.A1, Paint.Align.LEFT, 0.0f);
        canvas.restore();
    }
    this.U1(canvas, width, height, sortRect, filterRect);
}
