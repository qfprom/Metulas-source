// FRAGMENT
// Draws the Browser panel. v1 goes to q1, v17 (and Rift) to r1. v44, v57 and v50 are drawn here: tab strip, tool bar
// with address field, the web page bitmap and tooltips; then suggestions (p1), menus (o1) and dialog (n1).
// Suggested name: drawBrowserPanel
// Note: o.a, o.s, o.I and so on are classes of package "o"; fields of J4 have the same names.
public final void m1(Canvas canvas, float w, float h) {
    this.g9 = this.N3;
    if (this.f9 == null) {
        this.s5(null);
    }
    f0 browser = this.f9;
    if (browser == null) {
        return;
    }
    if (this.z4()) {
        this.q1(canvas, w, h, browser);
        return;
    }
    if (this.x4()) {
        // LEFT OUT: Steam
        return;
    }
    if (this.u4() && this.U) {
        // LEFT OUT: Rift (this.Y0().j)
        return;
    }
    if (this.A4() || this.u4()) {
        this.r1(canvas, w, h, browser);
        return;
    }
    c0 tab = browser.y();
    boolean isPrivate = tab != null && tab.h;
    boolean isLight = this.a1.getInt("theme", 0) == 1;
    boolean isV57 = this.C4();
    boolean isV57OrV50 = isV57 || this.B4();
    int tabBarColor = this.Q7(isPrivate ? 0xFF1F182B : isV57OrV50 ? isLight ? 0xFFC5CFD8 : 0xFF15222A : isLight ? 0xFFB8B8B8 : 0xFF19191B);
    int toolBarColor = isPrivate ? 0xFF2E2540 : isV57OrV50 ? isLight ? 0xFFD9E0E7 : 0xFF1C2B33 : isLight ? 0xFFD2D2D2 : 0xFF2B2C2E;
    int urlColor = isPrivate ? 0xFF221B30 : isV57OrV50 ? isLight ? 0xFFE6ECF0 : 0xFF283842 : isLight ? 0xFFE6E6E6 : 0xFF1E1F21;
    Path path = o.a.d(canvas);
    float topRadius = isV57 ? 0.0f : 24.0f;
    RectF headerRect = new RectF(0.0f, 0.0f, w, 200.0f);
    float[] headerRadii = new float[] {topRadius, topRadius, topRadius, topRadius, 0.0f, 0.0f, 0.0f, 0.0f};
    path.addRoundRect(headerRect, headerRadii, Path.Direction.CW);
    canvas.clipPath(path);
    this.w1.setColor(tabBarColor);
    canvas.drawRect(0.0f, 0.0f, w, 72.0f, this.w1);
    this.w1.setColor(toolBarColor);
    canvas.drawRect(0.0f, 72.0f, w, 160.0f, this.w1);
    canvas.restore();
    CopyOnWriteArrayList tabs = browser.i;
    float tabWidth = Math.min(400.0f, (w - 120.0f) / (float) Math.max(1, tabs.size()));
    float tabLeft = 10.0f;
    for (int i = 0; i < tabs.size(); i++) {
        c0 item = (c0) tabs.get(i);
        float tabRight = tabLeft + tabWidth;
        RectF tabRect = new RectF(tabLeft, 10.0f, tabRight - 4.0f, 72.0f);
        String hitId = o.a.f("btab:", i);
        boolean isCurrent = item == tab;
        int tabColor = isCurrent ? item.h ? 0xFF2E2540 : isV57OrV50 ? isLight ? 0xFFD9E0E7 : 0xFF273741 : isLight ? 0xFFD2D2D2 : 0xFF2B2C2E : this.a4(hitId) ? item.h ? 0xFF272038 : isV57OrV50 ? isLight ? 0xFFCFD8E0 : 0xFF203039 : isLight ? 0xFFC4C4C4 : 0xFF232426 : tabBarColor;
        Path tabPath = new Path();
        float tabRadius = isV57 ? 16.0f : 14.0f;
        float[] tabRadii = new float[] {tabRadius, tabRadius, tabRadius, tabRadius, 0.0f, 0.0f, 0.0f, 0.0f};
        tabPath.addRoundRect(tabRect, tabRadii, Path.Direction.CW);
        this.w1.setColor(tabColor);
        canvas.drawPath(tabPath, this.w1);
        if (!isCurrent) {
            int next = i + 1;
            if (next < tabs.size() && tabs.get(next) != tab) {
                this.w1.setColor(0x28FFFFFF);
                float dividerX = tabRect.right;
                canvas.drawRect(dividerX, 22.0f, dividerX + 2.0f, 58.0f, this.w1);
            }
        }
        this.i6(this.N3, hitId, new RectF(tabRect), new t3(this, browser, i, 0));
        Bitmap favicon = item.j;
        if (favicon != null) {
            canvas.drawBitmap(favicon, null, new RectF(tabRect.left + 16.0f, tabRect.centerY() - 14.0f, tabRect.left + 44.0f, tabRect.centerY() + 14.0f), this.x1);
        } else {
            String icon = item.h ? "lock_filled_24" : "internet_filled_24";
            float tabIconX = 30.0f + tabRect.left;
            this.M1(canvas, icon, tabIconX, tabRect.centerY(), 26.0f, item.h ? 0xFFB896FF : this.h);
        }
        String tabTitle = item.c;
        this.f8(canvas, tabTitle, tabRect.left + 56.0f, tabRect.centerY() + 8.0f, 21.0f, isCurrent ? this.f : this.h, this.z1, Paint.Align.LEFT, tabWidth - 118.0f);
        RectF btabxRect = new RectF(tabRect.right - 50.0f, tabRect.centerY() - 20.0f, tabRect.right - 10.0f, tabRect.centerY() + 20.0f);
        this.w0(canvas, this.N3, o.a.f("btabx:", i), btabxRect, 20.0f, 0x00000000, this.l, new t3(this, browser, i, 1));
        this.M1(canvas, "close_circle_filled_24", btabxRect.centerX(), btabxRect.centerY(), 24.0f, this.h);
        tabLeft = tabRight;
    }
    RectF newRect = new RectF(tabLeft + 6.0f, 14.0f, tabLeft + 62.0f, 68.0f);
    this.w0(canvas, this.N3, "btab:new", newRect, 28.0f, 0x00000000, this.l, new u3(this, browser, isPrivate, 0));
    this.M1(canvas, "add_filled_24", newRect.centerX(), newRect.centerY(), 32.0f, this.f);
    boolean isStartPage = tab == null || f0.k(tab.b);
    boolean canGoBack = tab != null && tab.e;
    this.c4(42.0f, 116.0f, canvas, new o.I(browser, 10), "b:back", "arrow_left_filled_24", canGoBack);
    boolean canGoForward = tab != null && tab.f;
    this.c4(104.0f, 116.0f, canvas, new o.I(browser, 11), "b:fwd", "arrow_right_filled_48", canGoForward);
    String reloadIcon = tab != null && tab.g ? "close_filled_24" : "refresh_filled_48";
    this.c4(166.0f, 116.0f, canvas, new o.I(browser, 12), "b:reload", reloadIcon, true);
    this.c4(228.0f, 116.0f, canvas, new v3(0, browser, this), "b:home", "home_filled_24", !isStartPage);
    float rightButtonsX = w - 226.0f;
    RectF urlRect2 = new RectF(270.0f, 84.0f, rightButtonsX - 14.0f, 148.0f);
    boolean isTyping = this.D3 && this.s2.equals("url");
    this.z6(canvas, urlRect2.left, urlRect2.top, urlRect2.right, urlRect2.bottom, 32.0f, urlColor);
    this.C5(canvas, urlRect2, 32.0f, isTyping ? this.j : 0x22FFFFFF, isTyping ? 3.0f : 1.5f);
    this.w0(canvas, this.N3, "b:url", new RectF(urlRect2.left, urlRect2.top, urlRect2.right - 122.0f, urlRect2.bottom), 32.0f, 0x00000000, 0x18FFFFFF, new r3(this, 19));
    boolean isHttps = !isStartPage && tab.b.startsWith("https://");
    float urlLeft = urlRect2.left;
    float urlTextX;
    if (isPrivate) {
        this.z6(canvas, urlLeft + 12.0f, 98.0f, urlLeft + 114.0f, 134.0f, 18.0f, 0xFF5A3E99);
        this.f8(canvas, "Private", urlRect2.left + 63.0f, 123.0f, 18.0f, 0xFFFFFFFF, this.A1, Paint.Align.CENTER, 0.0f);
        urlTextX = urlRect2.left + 128.0f;
    } else {
        this.M1(canvas, isHttps ? "lock_filled_24" : "search_filled_24", urlLeft + 32.0f, 116.0f, 24.0f, isHttps ? 0xFF6BE467 : this.h);
        urlTextX = urlLeft + 58.0f;
    }
    String urlText = isTyping ? String.valueOf(this.L3).concat("|") : !isStartPage ? tab.b.replaceFirst("^https?://", "") : "Search or enter website";
    this.f8(canvas, urlText, urlTextX, 124.0f, 22.0f, isTyping ? this.f : !isStartPage ? 0xFFE4E6EB : 0xFF8A8D91, this.z1, Paint.Align.LEFT, Math.max(80.0f, urlRect2.right - 126.0f - urlTextX));
    this.c4(urlRect2.right - 92.0f, 116.0f, canvas, new r3(this, 20), "b:mic", "microphone_on_filled_24", true);
    boolean isBookmarked = tab != null && browser.j(tab.b);
    float urlRight = urlRect2.right;
    RectF bookmarkRect = new RectF(urlRight - 60.0f, 88.0f, urlRight - 4.0f, 144.0f);
    this.w0(canvas, this.N3, "b:bookmark", bookmarkRect, 28.0f, 0x00000000, !isStartPage ? this.l : 0x00000000, !isStartPage ? new v3(1, browser, this) : null);
    this.M1(canvas, "star_full_filled_24", bookmarkRect.centerX(), 116.0f, 28.0f, !isStartPage ? isBookmarked ? this.j : this.f : 0x4CFFFFFF);
    float sizeX = rightButtonsX + 36.0f;
    this.c4(sizeX, 116.0f, canvas, new r3(this, 16), "b:size", "display_mode_filled_24", true);
    float displayX = rightButtonsX + 104.0f;
    this.c4(displayX, 116.0f, canvas, new r3(this, 17), "b:display", "desktop_filled_24", true);
    float moreX = rightButtonsX + 172.0f;
    this.c4(moreX, 116.0f, canvas, new a4(this, 4), "b:more", "more_horizontal_filled_24", true);
    this.w1.setColor(0x1EFFFFFF);
    canvas.drawRect(0.0f, 159.0f, w, 160.0f, this.w1);
    if (tab != null && tab.g && tab.d < 100) {
        this.z6(canvas, 0.0f, 155.0f, (float) Math.max(5, tab.d) * w / 100.0f, 159.0f, 2.0f, this.j);
    }
    RectF webRect2 = new RectF(0.0f, 160.0f, w, h);
    int webWidth = (int) w;
    int webHeight = (int) (h - 160.0f);
    browser.v(webWidth, webHeight);
    Bitmap page = browser.a.a();
    if (page != null) {
        canvas.drawBitmap(page, new Rect(0, 0, webWidth, webHeight), webRect2, null);
    } else {
        Paint paint;
        int emptyColor;
        L53: {
            paint = this.w1;
            if (!isV57OrV50) {
                emptyColor = 0xFF18191C;
            } else {
                if (isLight) {
                    emptyColor = 0xFFD9E0E7;
                    break L53;
                }
                emptyColor = 0xFF1C2B33;
            }
        }
        paint.setColor(emptyColor);
        canvas.drawRect(webRect2, this.w1);
    }
    L55: {
        browser.a.e(page);
        this.i6(this.N3, "web", webRect2, null).l = true;
        if (this.h9 == 0) {
            if (this.a4("b:back")) {
                this.d8(canvas, webWidth, 42.0f, 204.0f, "Back");
            } else {
                float tipX;
                String tipText;
                L56: {
                    if (this.a4("b:fwd")) {
                        tipX = 104.0f;
                        tipText = "Forward";
                    } else if (this.a4("b:reload")) {
                        tipText = tab != null && tab.g ? "Stop" : "Reload";
                        tipX = 166.0f;
                    } else if (this.a4("b:home")) {
                        tipX = 228.0f;
                        tipText = "Home";
                    } else {
                        if (this.a4("b:mic")) {
                            tipX = urlRect2.right - 92.0f;
                            tipText = "Voice Search";
                            break L56;
                        }
                        if (!this.a4("b:bookmark") || isStartPage) {
                            if (this.a4("b:size")) {
                                tipX = sizeX;
                                tipText = "Resize Window";
                                break L56;
                            }
                            if (this.a4("b:display")) {
                                tipText = this.j9 ? "Exit Theater View" : "Theater View";
                                tipX = displayX;
                                break L56;
                            }
                            if (!this.a4("b:more")) {
                                break L55;
                            }
                            tipX = moreX;
                            tipText = "More Options";
                            break L56;
                        }
                        float bookmarkX = bookmarkRect.centerX();
                        tipText = isBookmarked ? "Remove Bookmark" : "Bookmark";
                        tipX = bookmarkX;
                    }
                }
                this.d8(canvas, webWidth, tipX, 204.0f, tipText);
            }
        }
    }
    if (isTyping && this.h9 == 0) {
        this.p1(canvas, urlRect2, browser);
    }
    if (this.h9 != 0) {
        this.o1(canvas, w, h, browser);
    }
    if (this.C3 == null) {
        return;
    }
    this.n1(canvas, w, h, browser);
}

