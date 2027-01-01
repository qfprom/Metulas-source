// FRAGMENT
// Draws the v1 app library (default content 1480 x 860): 282 wide side panel, main panel from x 310, 4 square columns.
// Suggested name: drawLibraryV1. Class, not J4 field: o.a.
public final void X1(Canvas canvas, float width, float height) {
    float panelW = width - 310.0f;
    this.z6(canvas, 0.0f, 0.0f, 282.0f, height, 10.0f, 0xFF26272B);
    float bottom = height - 0.5f;
    this.C5(canvas, new RectF(0.5f, 0.5f, 281.5f, bottom), 10.0f, 0xFF3A3C42, 1.2f);
    this.z6(canvas, 310.0f, 0.0f, width, height, 10.0f, 0xFF26272B);
    this.C5(canvas, new RectF(310.5f, 0.5f, width - 0.5f, bottom), 10.0f, 0xFF3A3C42, 1.2f);
    String[] navLabels = new String[]{"All", "Installed", "Not Installed", "Updates", "Unknown Sources", "Tutorials"};
    int[] navCounts = new int[]{this.M0(0), this.M0(1), this.M0(2), 0, this.M0(4), 1};
    float navY = 84.0f;
    for (int n = 0; n < 6; n++) {
        RectF navRect = new RectF(0.0f, navY, 282.0f, 62.0f + navY);
        boolean navSelected = this.y == n;
        this.w0(canvas, this.N3, a.f("v1lib:nav:", n), navRect, 0.0f, navSelected ? this.i : 0, navSelected ? this.j : 0x22FFFFFF, new F3(this, n, 17));
        this.f8(canvas, navLabels[n], navRect.left + 26.0f, navRect.centerY() + 8.0f, 20.5f, navSelected ? -1 : 0xFFC0C2C8, navSelected ? this.A1 : this.z1, Paint.Align.LEFT, 196.0f);
        if (navCounts[n] > 0) {
            float countX = navRect.right - 34.0f;
            float countY = navRect.centerY();
            this.w1.setColor(navSelected ? 0xFF151618 : 0xFF34363C);
            canvas.drawCircle(countX, countY, 17.0f, this.w1);
            this.f8(canvas, String.valueOf(navCounts[n]), countX, countY + 6.0f, 16.0f, -1, this.A1, Paint.Align.CENTER, 30.0f);
        }
        this.w1.setColor(0x16FFFFFF);
        float navB = navRect.bottom;
        canvas.drawRect(18.0f, navB, 264.0f, navB + 1.0f, this.w1);
        navY += 64.0f;
    }
    ArrayList apps = new ArrayList();
    String query = this.s2.equals("search") ? this.L3.toString().toLowerCase(Locale.ROOT) : "";
    int nav = this.y;
    int filter = nav == 1 ? 1 : nav == 2 ? 2 : nav == 4 ? 4 : 0;
    Iterator it = this.Z0.l.iterator();
    while (it.hasNext()) {
        s candidate = (s) it.next();
        int page = this.y;
        if (page != 3 && (page != 5 || candidate.b.toLowerCase(Locale.ROOT).contains("first") || candidate.b.toLowerCase(Locale.ROOT).contains("tutorial") || candidate.b.toLowerCase(Locale.ROOT).contains("guide")) && (this.y == 5 || this.U4(candidate, filter)) && (query.isEmpty() || candidate.b.toLowerCase(Locale.ROOT).contains(query))) {
            apps.add(candidate);
        }
    }
    java.util.Comparator order;
    if (this.Z1 == 0) {
        ArrayList history = this.W3();
        HashMap rank = new HashMap(history.size() * 2 + 4);
        for (int h = 0; h < history.size(); h++) {
            rank.put((String) history.get(h), Integer.valueOf(h));
        }
        order = new B3(rank, 0);
    } else {
        order = new n(12);
    }
    Collections.sort(apps, order);
    float contentR = width - 36.0f;
    this.f8(canvas, "Apps", 346.0f, 52.0f, 22.0f, 0xFFAEB0B6, this.z1, Paint.Align.LEFT, 240.0f);
    RectF sortRect = new RectF(contentR - 210.0f, 20.0f, contentR, 66.0f);
    this.w0(canvas, this.N3, "v1lib:sort", sortRect, 6.0f, 0, 0x22FFFFFF, new M3(this, 23));
    this.f8(canvas, this.Z1 == 0 ? "Most Recent" : "A\u2013Z", sortRect.right - 36.0f, sortRect.centerY() + 7.0f, 20.0f, 0xFFB8BAC0, this.z1, Paint.Align.RIGHT, 160.0f);
    this.M1(canvas, "chevron_down_filled_24", sortRect.right - 16.0f, sortRect.centerY(), 20.0f, 0xFFB8BAC0);
    int appCount = apps.size();
    float textW = panelW - 80.0f;
    this.f8(canvas, navLabels[this.y] + " (" + appCount + ")", 346.0f, 118.0f, 34.0f, -1, this.A1, Paint.Align.LEFT, textW);
    float contentB = height - 16.0f;
    if (apps.isEmpty()) {
        this.f8(canvas, this.y == 3 ? "All apps are up to date" : "No apps in this category", panelW * 0.5f + 310.0f, (contentB + 148.0f) * 0.5f, 24.0f, this.h, this.z1, Paint.Align.CENTER, textW);
        return;
    }
    float tileSize = (contentR - 346.0f - (float) 3 * 22.0f) / (float) 4;
    float step = tileSize + 22.0f;
    float viewH = contentB - 148.0f;
    float maxScroll = Math.max(0.0f, (float) ((apps.size() + 3) / 4) * step - viewH + 20.0f);
    this.i2 = maxScroll;
    this.h2 = Math.max(0.0f, Math.min(this.h2, maxScroll));
    RectF clip = new RectF(320.0f, 148.0f, width - 10.0f, contentB);
    this.i6(this.N3, "scroll", clip, null).j = true;
    canvas.save();
    canvas.clipRect(clip);
    int firstHit = this.i1[this.N3].size();
    for (int i = 0; i < apps.size(); i++) {
        s app = (s) apps.get(i);
        float tileL = (float) (i % 4) * step + 346.0f;
        float tileT = (float) (i / 4) * step + 148.0f - this.h2;
        float tileB = tileT + tileSize;
        if (!(tileB < 138.0f) && !(tileT > contentB + 10.0f)) {
            RectF tileRect = new RectF(tileL, tileT, tileL + tileSize, tileB);
            boolean hovered = this.a4("v1app:" + app.a);
            this.g0(canvas, tileRect, app, 10.0f, false, 1.0f);
            if (hovered) {
                this.C5(canvas, tileRect, 10.0f, 0xEEFFFFFF, 3.2f);
                this.w1.setColor(0xCC111214);
                float tileBottom = tileRect.bottom;
                canvas.drawRect(tileRect.left, tileBottom - 44.0f, tileRect.right, tileBottom, this.w1);
                this.f8(canvas, app.b, tileRect.centerX(), tileRect.bottom - 15.0f, 18.0f, -1, this.A1, Paint.Align.CENTER, tileSize - 16.0f);
            }
            if (!app.h) {
                this.w1.setColor(this.i);
                canvas.drawCircle(tileRect.right - 16.0f, tileRect.top + 16.0f, 6.5f, this.w1);
            }
            this.i6(this.N3, a.m("v1app:", app.a), tileRect, new o3(this, app, 15));
        }
    }
    canvas.restore();
    this.D0(this.N3, firstHit, clip);
    float scrollMax = this.i2;
    if (!(scrollMax > 1.0f)) {
        return;
    }
    float thumbH = Math.max(60.0f, viewH / (viewH + scrollMax) * viewH);
    float thumbY = a.p(this.h2, this.i2, viewH - thumbH, 148.0f);
    this.z6(canvas, width - 14.0f, thumbY, width - 8.0f, thumbH + thumbY, 3.0f, 0xBBFFFFFF);
}
