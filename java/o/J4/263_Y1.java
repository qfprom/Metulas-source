// FRAGMENT
// Draws the v17 app library (default content 1480 x 860): 310 wide side bar, grid of 3 columns, drop-down menus.
// Suggested name: drawLibraryV17. Classes, not J4 fields: o.J4, o.a.
public final void Y1(Canvas canvas, float width, float height) {
    canvas.save();
    canvas.clipRect(0.0f, 0.0f, 310.0f, height);
    this.z6(canvas, 0.0f, 0.0f, 334.0f, height, 16.0f, this.d);
    canvas.restore();
    this.w1.setColor(0x16FFFFFF);
    canvas.drawRect(309.0f, 0.0f, 310.0f, height, this.w1);
    this.f8(canvas, "Apps", 34.0f, 64.0f, 34.0f, this.f, this.A1, Paint.Align.LEFT, 260.0f);
    Iterator scan = this.Z0.l.iterator();
    boolean hasUnknown;
    while (true) {
        if (!scan.hasNext()) {
            hasUnknown = false;
            break;
        }
        if (this.U4((s) scan.next(), 4)) {
            hasUnknown = true;
            break;
        }
    }
    if (this.t == 2 && !hasUnknown) {
        this.t = 1;
    }
    String[] navLabels = hasUnknown ? new String[]{"Quick Start", "All Apps", "Unknown Sources"} : new String[]{"Quick Start", "All Apps"};
    float navY = 96.0f;
    for (int n = 0; n < navLabels.length; n++) {
        RectF navRect = new RectF(18.0f, navY, 292.0f, navY + 56.0f);
        boolean navSelected = this.t == n;
        this.w0(canvas, this.N3, a.f("v17app:nav:", n), navRect, 8.0f, navSelected ? this.i : 0, navSelected ? this.j : 0x22FFFFFF, new F3(this, n, 22));
        this.f8(canvas, navLabels[n], navRect.left + 20.0f, navRect.centerY() + 8.0f, 22.0f, navSelected ? -1 : this.h, navSelected ? this.A1 : this.z1, Paint.Align.LEFT, navRect.width() - 32.0f);
        navY += 64.0f;
    }
    ArrayList apps = new ArrayList();
    int page = this.t;
    if (page == 0) {
        ArrayList history = this.W3();
        int historyCount = history.size();
        for (int h = 0; h < historyCount; h++) {
            s recentApp = this.D3((String) history.get(h));
            if (recentApp != null && !recentApp.h && !apps.contains(recentApp)) {
                apps.add(recentApp);
            }
        }
        Iterator quickIt = this.Z0.l.iterator();
        while (quickIt.hasNext()) {
            s quickApp = (s) quickIt.next();
            if (!quickApp.h && (J4.N7(quickApp) == 1 || apps.size() < 9) && !apps.contains(quickApp)) {
                apps.add(quickApp);
            }
        }
    } else if (page == 2) {
        Iterator unknownIt = this.Z0.l.iterator();
        while (unknownIt.hasNext()) {
            s unknownApp = (s) unknownIt.next();
            if (this.U4(unknownApp, 4)) {
                apps.add(unknownApp);
            }
        }
    } else {
        apps.addAll(this.B3());
    }
    float contentR = width - 40.0f;
    int titlePage = this.t;
    this.f8(canvas, titlePage == 0 ? "Quick Start" : titlePage == 2 ? "Unknown Sources" : "All Apps", 346.0f, 62.0f, 24.0f, this.f, this.z1, Paint.Align.LEFT, 360.0f);
    String sortLabel = this.Z1 == 0 ? "Most Recent" : "A\u2013Z";
    int filter = this.Y1;
    int appCount = apps.size();
    String filterLabel = (filter == 0 ? "All" : J4.W9[filter]) + " (" + appCount + ")";
    RectF filterRect = new RectF(contentR - 246.0f, 26.0f, contentR, 78.0f);
    float filterL = filterRect.left;
    RectF sortRect = new RectF(filterL - 256.0f, 26.0f, filterL - 16.0f, 78.0f);
    if (this.t == 1) {
        this.w0(canvas, this.N3, "v17:sort", sortRect, 8.0f, this.a2 == 2 ? this.l : this.e, this.l, new O3(this, 18));
        this.f8(canvas, sortLabel, sortRect.left + 18.0f, sortRect.centerY() + 7.0f, 20.0f, this.f, this.z1, Paint.Align.LEFT, sortRect.width() - 52.0f);
        this.M1(canvas, "chevron_down_filled_24", sortRect.right - 22.0f, sortRect.centerY(), 20.0f, this.f);
        this.w0(canvas, this.N3, "v17:filt", filterRect, 8.0f, this.a2 == 1 ? this.l : this.e, this.l, new O3(this, 19));
        this.f8(canvas, filterLabel, filterRect.left + 18.0f, filterRect.centerY() + 7.0f, 20.0f, this.f, this.z1, Paint.Align.LEFT, filterRect.width() - 52.0f);
        this.M1(canvas, "chevron_down_filled_24", filterRect.right - 22.0f, filterRect.centerY(), 20.0f, this.f);
    }
    float contentB = height - 18.0f;
    float tileW = (contentR - 18.0f - 346.0f - (float) 2 * 24.0f) / (float) 3;
    float tileH = 9.0f * tileW / 16.0f;
    float rowH = tileH + 24.0f;
    float viewH = contentB - 110.0f;
    float maxScroll = Math.max(0.0f, (float) ((apps.size() + 2) / 3) * rowH - 24.0f - viewH);
    this.i2 = maxScroll;
    this.h2 = Math.max(0.0f, Math.min(this.h2, maxScroll));
    RectF clip = new RectF(338.0f, 102.0f, contentR, contentB);
    this.i6(this.N3, "scroll", clip, null).j = true;
    if (apps.isEmpty()) {
        this.f8(canvas, this.Z0.m ? "Loading apps\u2026" : "No apps found", (346.0f + contentR) * 0.5f, (contentB + 110.0f) * 0.5f, 24.0f, this.h, this.z1, Paint.Align.CENTER, 0.0f);
    }
    canvas.save();
    canvas.clipRect(clip);
    int firstHit = this.i1[this.N3].size();
    for (int i = 0; i < apps.size(); i++) {
        s app = (s) apps.get(i);
        float tileL = a.l(tileW, 24.0f, (float) (i % 3), 346.0f);
        float tileT = (float) (i / 3) * rowH + 110.0f - this.h2;
        float tileB = tileT + tileH;
        if (!(tileB < 102.0f) && !(tileT > contentB + 8.0f)) {
            String appId = a.m("v17app:", app.a);
            RectF tileRect = new RectF(tileL, tileT, tileL + tileW, tileB);
            boolean hovered = this.a4(appId);
            Float hoverAnim = (Float) this.R2.get(appId);
            float hover = hoverAnim == null ? (hovered ? 1.0f : 0.0f) : J4.h3(hoverAnim.floatValue());
            this.g0(canvas, tileRect, app, 10.0f, true, 0.1f * hover + 1.0f);
            if (app.a.equals(this.v2) || app.a.equals(this.U2)) {
                this.C5(canvas, new RectF(tileRect.left - 2.0f, tileRect.top - 2.0f, tileRect.right + 2.0f, tileRect.bottom + 2.0f), 12.0f, 0xFF1A8CFF, 4.0f);
            } else if (hover > 0.01f) {
                this.z6(canvas, tileRect.left, tileRect.top, tileRect.right, tileRect.bottom, 10.0f, J4.C6(0x28000000, hover));
                this.C5(canvas, tileRect, 10.0f, J4.C6(0xEEFFFFFF, hover), 3.0f);
            }
            if (hover > 0.05f) {
                float tileBottom = tileRect.bottom;
                this.z6(canvas, tileRect.left, tileBottom - 44.0f, tileRect.right, tileBottom, 10.0f, J4.C6(0xCC111214, hover));
                this.f8(canvas, app.b, tileRect.left + 14.0f, tileRect.bottom - 14.0f, 19.0f, J4.C6(-1, hover), this.A1, Paint.Align.LEFT, tileRect.width() - 28.0f);
            }
            if (this.a2 == 0) {
                this.i6(this.N3, appId, tileRect, new o3(this, app, 14));
            }
        }
    }
    canvas.restore();
    this.D0(this.N3, firstHit, clip);
    float scrollMax = this.i2;
    if (scrollMax > 1.0f) {
        float thumbH = Math.max(64.0f, viewH / (viewH + scrollMax) * viewH);
        float thumbY = a.p(this.h2, this.i2, viewH - thumbH, 110.0f);
        this.z6(canvas, width - 20.0f, thumbY, width - 12.0f, thumbY + thumbH, 4.0f, 0x88FFFFFF);
    }
    int openMenu = this.a2;
    if (openMenu != 1 && openMenu != 2) {
        return;
    }
    RectF anchor = openMenu == 1 ? filterRect : sortRect;
    String[] options = openMenu == 1 ? new String[]{"All", "Oculus apps", "Installed", "Not installed", "Unknown Sources"} : new String[]{"Most Recent", "A\u2013Z"};
    int current = openMenu == 1 ? this.Y1 : this.Z1;
    float menuT = anchor.bottom + 8.0f;
    RectF menuRect = new RectF(anchor.left, menuT, anchor.right, (float) options.length * 54.0f + 12.0f + menuT);
    this.z6(canvas, menuRect.left, menuRect.top, menuRect.right, menuRect.bottom, 8.0f, this.o);
    this.C5(canvas, menuRect, 8.0f, 0x2AFFFFFF, 1.2f);
    for (int o = 0; o < options.length; o++) {
        float menuTop = menuRect.top;
        float optionY = (float) o * 54.0f;
        RectF optionRect = new RectF(menuRect.left + 6.0f, menuTop + 6.0f + optionY, menuRect.right - 6.0f, menuTop + 56.0f + optionY);
        this.w0(canvas, this.N3, a.f("v17dd:", o), optionRect, 6.0f, o == current ? this.i : 0, o == current ? this.j : 0x26FFFFFF, new F3(this, o, 23));
        this.f8(canvas, options[o], optionRect.left + 16.0f, optionRect.centerY() + 7.0f, 19.0f, -1, o == current ? this.A1 : this.z1, Paint.Align.LEFT, optionRect.width() - 28.0f);
    }
}
