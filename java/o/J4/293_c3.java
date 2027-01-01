// FRAGMENT
// Draws the 'Unknown Sources' library page for v44, v50 and v57: warning banner and one row per app.
// Suggested name: drawUnknownSources. Class, not J4 field: o.a.
public final void c3(Canvas canvas, float width, float height, ArrayList unknownApps) {
    float contentR = width - 40.0f;
    float contentB = height - 10.0f;
    boolean light = this.a1.getInt("theme", 0) == 1;
    RectF banner = new RectF(40.0f, 124.0f, contentR, 260.0f);
    this.z6(canvas, banner.left, banner.top, banner.right, banner.bottom, 12.0f, this.e);
    this.M1(canvas, "info_filled_24", banner.left + 48.0f, banner.centerY(), 36.0f, this.f);
    float textL = banner.left + 96.0f;
    float textW = banner.width() - 190.0f;
    this.f8(canvas, "Running apps from unknown sources may put your account and device at risk.", textL, banner.top + 42.0f, 22.0f, this.f, this.z1, Paint.Align.LEFT, textW);
    float ourW = this.f8(canvas, "Our ", textL, banner.top + 74.0f, 22.0f, this.f, this.z1, Paint.Align.LEFT, 0.0f);
    float policyL = textL + ourW;
    float policyW = this.f8(canvas, "Platform Abuse Policy", policyL, banner.top + 74.0f, 22.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
    this.f8(canvas, " also prohibits piracy, illicit modding, cheating, and other", policyL + policyW, banner.top + 74.0f, 22.0f, this.f, this.z1, Paint.Align.LEFT, Math.max(40.0f, textW - ourW - policyW));
    this.f8(canvas, "unauthorized usage.", textL, banner.top + 106.0f, 22.0f, this.f, this.z1, Paint.Align.LEFT, textW);
    RectF policyRect = new RectF(banner.right - 76.0f, banner.centerY() - 28.0f, banner.right - 20.0f, banner.centerY() + 28.0f);
    this.w0(canvas, this.N3, "u:policy", policyRect, 12.0f, 0, this.l, new x3(this, 8));
    this.M1(canvas, "open_tab_filled_24", policyRect.centerX(), policyRect.centerY(), 28.0f, this.h);
    float listT = banner.bottom + 20.0f;
    float viewH = contentB - listT;
    float maxScroll = Math.max(0.0f, (float) unknownApps.size() * 114.0f - viewH);
    this.i2 = maxScroll;
    this.h2 = Math.min(this.h2, maxScroll);
    float clipT = listT - 4.0f;
    RectF clip = new RectF(32.0f, clipT, 8.0f + contentR, contentB);
    this.i6(this.N3, "scroll", clip, null).j = true;
    int firstHit = a.c(this.i1[this.N3], canvas, clip);
    if (unknownApps.isEmpty()) {
        this.f8(canvas, "No unknown source apps installed", width / 2.0f, (listT + contentB) / 2.0f, 26.0f, this.h, this.z1, Paint.Align.CENTER, 0.0f);
    }
    int rowColor = light ? this.e : 0xFF33363B;
    for (int i = 0; i < unknownApps.size(); i++) {
        s app = (s) unknownApps.get(i);
        float rowT = (float) i * 114.0f + listT - this.h2;
        float rowB = rowT + 114.0f;
        if (!(rowB < clipT) && !(rowT > contentB)) {
            RectF rowRect = new RectF(40.0f, rowT, contentR, rowB - 12.0f);
            String rowId = a.m("u:", app.a);
            String moreId = a.m("um:", app.a);
            boolean hovered = this.a4(rowId) || this.a4(moreId);
            this.z6(canvas, rowRect.left, rowRect.top, rowRect.right, rowRect.bottom, 12.0f, hovered ? (light ? this.l : 0xFF3B3F47) : rowColor);
            if (hovered) {
                this.C5(canvas, rowRect, 12.0f, this.j, 3.6f);
            }
            this.f8(canvas, app.b, rowRect.left + 26.0f, rowRect.top + 44.0f, 24.0f, this.f, this.A1, Paint.Align.LEFT, rowRect.width() - 120.0f);
            this.f8(canvas, app.a, rowRect.left + 26.0f, 78.0f + rowRect.top, 19.0f, this.h, this.z1, Paint.Align.LEFT, rowRect.width() - 120.0f);
            RectF moreRect = new RectF(rowRect.right - 74.0f, rowRect.centerY() - 28.0f, rowRect.right - 18.0f, rowRect.centerY() + 28.0f);
            if (this.a4(moreId)) {
                this.z6(canvas, moreRect.left, moreRect.top, moreRect.right, moreRect.bottom, 28.0f, this.l);
            }
            this.M1(canvas, "more_vertical_filled_24", moreRect.centerX(), moreRect.centerY(), 28.0f, this.f);
            if (this.a2 == 0 && this.u2 == null && this.w6 == null) {
                RectF rowHit = new RectF(rowRect.left, rowRect.top, moreRect.left - 4.0f, rowRect.bottom);
                if (rowHit.intersect(clip)) {
                    this.i6(this.N3, rowId, rowHit, new o3(this, app, 15));
                }
                RectF moreHit = new RectF(moreRect);
                if (moreHit.intersect(clip)) {
                    this.i6(this.N3, moreId, moreHit, new l3(this, app, moreRect, 1));
                }
            }
        }
    }
    canvas.restore();
    this.D0(this.N3, firstHit, clip);
    float scrollMax = this.i2;
    if (!(scrollMax > 0.0f)) {
        return;
    }
    float thumbH = Math.max(60.0f, viewH * viewH / (viewH + scrollMax));
    float thumbY = a.p(this.h2, this.i2, viewH - thumbH, listT);
    this.z6(canvas, width - 26.0f, thumbY, width - 19.0f, thumbY + thumbH, 4.0f, 0x80FFFFFF);
}
