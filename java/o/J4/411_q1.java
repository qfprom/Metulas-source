// FRAGMENT
// Draws the v1 browser as three panels: tab list on the left, page with URL bar in the middle, and bookmarks, downloads or settings on the right.
// Suggested name: drawBrowserV1. z = right panel (0 bookmarks, 1 downloads, 2 settings). Browser and tab fields: see r1.
public final void q1(Canvas canvas, float w, float h, f0 browser) {
    c0 tab = browser.y();
    boolean isPrivate = tab != null && tab.h;
    boolean isHome = tab == null || f0.k(tab.b);
    float mainRight = w - 286.0f - 22.0f;
    float mainW = mainRight - 308.0f;
    this.z6(canvas, 0.0f, 0.0f, 286.0f, h, 6.0f, 0xff1a1b1f);
    this.w1.setColor(0xff0a0b0d);
    canvas.drawRect(0.0f, 0.0f, 286.0f, 60.0f, this.w1);
    float frameBottom = h - 0.5f;
    this.C5(canvas, new RectF(0.5f, 0.5f, 285.5f, frameBottom), 6.0f, 0xff34363c, 1.2f);
    this.M1(canvas, isPrivate ? "lock_filled_24" : "browser_filled_24", 30.0f, 30.0f, 24.0f, 0xffd8dadf);
    String tabsText;
    if (browser.i.size() == 1) {
        tabsText = "1 Tab";
    } else {
        tabsText = browser.i.size() + " Tabs";
    }
    this.f8(canvas, tabsText, 56.0f, 38.0f, 21.0f, -1, this.A1, Paint.Align.LEFT, 160.0f);
    RectF newTabRect = new RectF(234.0f, 8.0f, 278.0f, 52.0f);
    this.w0(canvas, this.N3, "b1:newtab", newTabRect, 6.0f, 0, 0x28ffffff, new u3(this, browser, isPrivate, 1));
    this.M1(canvas, "add_filled_24", newTabRect.centerX(), newTabRect.centerY(), 24.0f, -1);
    int tabIndex = 0;
    float tabY = 68.0f;
    while (tabIndex < browser.i.size()) {
        float rowBottom = 54.0f + tabY;
        if (!(rowBottom < h - 140.0f)) {
            break;
        }
        c0 rowTab = (c0) browser.i.get(tabIndex);
        boolean selected = rowTab == tab;
        RectF row = new RectF(0.0f, tabY, 286.0f, rowBottom);
        int rowColor;
        if (selected) {
            rowColor = isPrivate ? 0xff1f2126 : this.i;
        } else {
            rowColor = this.a4("b1:tab:" + tabIndex) ? 0xff24262b : 0;
        }
        this.w1.setColor(rowColor);
        canvas.drawRect(row, this.w1);
        if (selected && isPrivate) {
            this.w1.setColor(this.i);
            float underlineY = row.bottom;
            canvas.drawRect(row.left, underlineY - 3.0f, row.right, underlineY, this.w1);
        }
        this.i6(this.N3, "b1:tab:" + tabIndex, new RectF(row.left, row.top, row.right - 46.0f, row.bottom), new t3(this, browser, tabIndex, 3));
        this.f8(canvas, rowTab.c, 18.0f, row.centerY() + 7.0f, 19.0f, selected ? -1 : 0xffb8bac0, selected ? this.A1 : this.z1, Paint.Align.LEFT, 218.0f);
        RectF rowClose = new RectF(242.0f, row.top + 8.0f, 280.0f, row.bottom - 8.0f);
        this.w0(canvas, this.N3, "b1:tabx:" + tabIndex, rowClose, 6.0f, 0, 0x33ffffff, new t3(this, browser, tabIndex, 4));
        this.M1(canvas, "close_filled_24", rowClose.centerX(), rowClose.centerY(), 18.0f, 0xffe8e8e8);
        tabIndex = tabIndex + 1;
        tabY = tabY + 56.0f;
    }
    RectF closeAllRect = new RectF(16.0f, h - 134.0f, 270.0f, h - 82.0f);
    this.w0(canvas, this.N3, "b1:closeall", closeAllRect, 6.0f, 0xff23252a, 0xff363840, new v3(11, browser, this));
    this.f8(canvas, "Close all", closeAllRect.centerX(), closeAllRect.centerY() + 7.0f, 19.0f, 0xffd4d6dc, this.z1, Paint.Align.CENTER, closeAllRect.width() - 16.0f);
    RectF privateRect = new RectF(16.0f, h - 70.0f, 270.0f, h - 18.0f);
    this.w0(canvas, this.N3, "b1:priv", privateRect, 6.0f, 0xff23252a, 0xff363840, new u3(this, browser, isPrivate, 2));
    this.f8(canvas, isPrivate ? "Exit Private Mode" : "Enter private mode", privateRect.centerX(), privateRect.centerY() + 7.0f, 19.0f, isPrivate ? this.i : 0xffe4e6eb, this.A1, Paint.Align.CENTER, privateRect.width() - 16.0f);
    this.z6(canvas, 308.0f, 0.0f, mainRight, h, 6.0f, 0xff0a0b0d);
    this.w1.setColor(0xff1d1e22);
    canvas.drawRect(308.0f, 0.0f, mainRight, 60.0f, this.w1);
    this.C5(canvas, new RectF(308.5f, 0.5f, mainRight - 0.5f, frameBottom), 6.0f, 0x22ffffff, 1.2f);
    this.c4(336.0f, 30.0f, canvas, new I(browser, 10), "b:back", "arrow_left_filled_24", tab != null && tab.e);
    this.c4(382.0f, 30.0f, canvas, new I(browser, 11), "b:fwd", "arrow_right_filled_48", tab != null && tab.f);
    this.c4(428.0f, 30.0f, canvas, new I(browser, 12), "b:reload", tab == null || !tab.g ? "refresh_filled_48" : "close_filled_24", true);
    RectF urlRect = new RectF(462.0f, 8.0f, mainRight - 110.0f, 52.0f);
    boolean editing = this.D3 && this.s2.equals("url");
    this.z6(canvas, urlRect.left, urlRect.top, urlRect.right, urlRect.bottom, 6.0f, editing ? 0xff101114 : 0xff141518);
    if (editing) {
        this.C5(canvas, urlRect, 6.0f, this.i, 2.0f);
    }
    this.w0(canvas, this.N3, "b:url", urlRect, 6.0f, 0, 0x18ffffff, new r3(this, 19));
    this.M1(canvas, "info_filled_24", urlRect.left + 22.0f, 30.0f, 20.0f, 0xffa4a6ac);
    String urlText;
    if (editing) {
        urlText = String.valueOf(this.L3).concat("|");
    } else {
        urlText = isHome ? "Search or enter website" : tab.b.replaceFirst("^https?://", "");
    }
    float urlTextX = 44.0f + urlRect.left;
    int urlColor;
    if (editing) {
        urlColor = -1;
    } else {
        urlColor = isHome ? 0xff9ea0a6 : 0xffeaecef;
    }
    this.f8(canvas, urlText, urlTextX, 37.0f, 19.0f, urlColor, this.z1, Paint.Align.LEFT, urlRect.width() - 56.0f);
    float starX = mainRight - 80.0f;
    boolean bookmarked = tab != null && browser.j(tab.b);
    this.c4(starX, 30.0f, canvas, new v3(1, browser, this), "b:bookmark", "star_full_filled_24", !isHome);
    if (bookmarked && !isHome) {
        this.M1(canvas, "star_full_filled_24", starX, 30.0f, 28.0f, this.i);
    }
    this.c4(mainRight - 32.0f, 30.0f, canvas, new O3(this, 22), "b:display", "desktop_filled_24", true);
    RectF webRect = new RectF(308.0f, 60.0f, mainRight, h);
    if (!isHome || !isPrivate) {
        if (isHome) {
            this.w1.setColor(0xff141518);
            canvas.drawRect(webRect, this.w1);
            this.f8(canvas, "Oculus Browser", webRect.centerX(), 86.0f + webRect.top, 30.0f, 0xfff2f2f2, this.A1, Paint.Align.CENTER, mainW - 60.0f);
            String[][] quickLinks = new String[][]{new String[]{"YouTube", "https://www.youtube.com"}, new String[]{"Google", "https://www.google.com"}, new String[]{"Wikipedia", "https://www.wikipedia.org"}, new String[]{"Twitch", "https://www.twitch.tv"}, new String[]{"Vimeo", "https://vimeo.com"}, new String[]{"Reddit", "https://www.reddit.com"}};
            float tileW = (mainW - 96.0f - 32.0f) / 3.0f;
            for (int i = 0; i < 6; i++) {
                float x = (tileW + 16.0f) * (float) (i % 3) + (webRect.left + 48.0f);
                float tileY = (float) (i / 3) * 108.0f + (webRect.top + 132.0f);
                RectF tile = new RectF(x, tileY, x + tileW, 92.0f + tileY);
                this.w0(canvas, this.N3, "b1q:" + i, tile, 8.0f, 0xff23252a, this.i, new T3(this, browser, quickLinks[i][1], 2));
                this.f8(canvas, quickLinks[i][0], tile.centerX(), tile.centerY() + 8.0f, 21.0f, -1, this.A1, Paint.Align.CENTER, tileW - 16.0f);
            }
        } else {
            int webW = (int) mainW;
            int webH = (int) (h - 60.0f);
            browser.v(webW, webH);
            Bitmap frame = browser.a.a();
            if (frame == null) {
                this.w1.setColor(0xff141518);
                canvas.drawRect(webRect, this.w1);
            } else {
                canvas.drawBitmap(frame, new Rect(0, 0, webW, webH), webRect, null);
            }
            browser.a.e(frame);
            this.i6(this.N3, "web", webRect, null).l = true;
        }
    } else {
        this.w1.setColor(0xff08090b);
        canvas.drawRect(webRect, this.w1);
        this.f8(canvas, "You are in private mode", webRect.centerX(), webRect.top + 116.0f, 30.0f, -1, this.A1, Paint.Align.CENTER, mainW - 80.0f);
        this.v8(canvas, "When you turn on private mode, the browser will not store any cookies or keep a history of the pages you visit or your searches. Any bookmarks you create and files you download will be visible after you turn off private mode. Using private mode does not mean that your browsing activity is completely private.", webRect.left + 64.0f, webRect.top + 168.0f, mainW - 128.0f, 19.0f, 0xffd0d2d8, 28.0f);
        float cx = webRect.centerX();
        float cy = webRect.bottom - 170.0f;
        RectF windowIcon = new RectF(cx - 96.0f, cy - 68.0f, cx + 96.0f, cy + 68.0f);
        this.C5(canvas, windowIcon, 4.0f, -1, 4.0f);
        this.w1.setColor(-1);
        float iconTop = windowIcon.top;
        canvas.drawRect(windowIcon.left, 28.0f + iconTop, windowIcon.right, iconTop + 32.0f, this.w1);
        canvas.drawCircle(windowIcon.left + 18.0f, windowIcon.top + 14.0f, 5.0f, this.w1);
        canvas.drawCircle(windowIcon.left + 34.0f, windowIcon.top + 14.0f, 5.0f, this.w1);
        float iconTop2 = windowIcon.top;
        this.z6(canvas, windowIcon.left + 52.0f, 10.0f + iconTop2, windowIcon.right - 14.0f, iconTop2 + 18.0f, 4.0f, -1);
        this.M1(canvas, "lock_filled_24", cx, cy + 18.0f, 52.0f, -1);
    }
    float panelLeft = mainRight + 22.0f;
    this.z6(canvas, panelLeft, 0.0f, w, h, 6.0f, 0xff141518);
    this.w1.setColor(0xff0a0b0d);
    canvas.drawRect(panelLeft, 0.0f, w, 60.0f, this.w1);
    this.C5(canvas, new RectF(panelLeft + 0.5f, 0.5f, w - 0.5f, frameBottom), 6.0f, 0xff34363c, 1.2f);
    String[] panelIcons = new String[]{"star_full_filled_24", "download_filled_24", "settings_filled_24"};
    for (int i = 0; i < 3; i++) {
        RectF panelTab = new RectF((float) i * 95.333336f + panelLeft, 0.0f, (float) (i + 1) * 95.333336f + panelLeft, 60.0f);
        boolean panelSelected = this.z == i;
        this.w0(canvas, this.N3, "b1r:" + i, panelTab, 0.0f, 0, 0x22ffffff, new F3(this, i, 24));
        this.M1(canvas, panelIcons[i], panelTab.centerX(), panelTab.centerY(), 24.0f, panelSelected ? -1 : 0xff9ea0a6);
        if (panelSelected) {
            this.w1.setColor(this.i);
            canvas.drawRect(panelTab.left, 56.0f, panelTab.right, 60.0f, this.w1);
        }
    }
    float panelX = panelLeft + 18.0f;
    float panelRight = w - 18.0f;
    if (this.z == 0) {
        ArrayList bookmarks = f0.m(this.a1, "browser_bookmarks");
        if (bookmarks.isEmpty()) {
            float panelCx = panelLeft + 143.0f;
            this.f8(canvas, "You don\'t have any", panelCx, 168.0f, 21.0f, 0xfff2f2f2, this.A1, Paint.Align.CENTER, 256.0f);
            this.f8(canvas, "bookmarks yet.", panelCx, 196.0f, 21.0f, 0xfff2f2f2, this.A1, Paint.Align.CENTER, 256.0f);
            this.v8(canvas, "Create some to keep the sites you visit the most in this list.", panelX + 8.0f, 238.0f, 234.0f, 17.0f, 0xff9ea0a6, 24.0f);
            this.M1(canvas, "star_full_filled_24", panelCx, 400.0f, 88.0f, 0xff54565c);
        } else {
            float bookmarkY = 76.0f;
            for (int i = 0; i < bookmarks.size() && bookmarkY + 56.0f < h - 16.0f; i++) {
                String[] bookmark = (String[]) bookmarks.get(i);
                RectF bookmarkRow = new RectF(panelX, bookmarkY, panelRight, bookmarkY + 52.0f);
                this.w0(canvas, this.N3, "b1bm:" + i, bookmarkRow, 6.0f, 0xff1a1b1f, this.i, new y3(this, browser, bookmark, 2));
                this.f8(canvas, bookmark[0], 12.0f + bookmarkRow.left, bookmarkRow.centerY() + 7.0f, 18.0f, 0xfff2f2f2, this.z1, Paint.Align.LEFT, bookmarkRow.width() - 24.0f);
                bookmarkY = bookmarkY + 58.0f;
            }
        }
    } else if (this.z == 1) {
        float downloadsCx = panelLeft + 143.0f;
        this.f8(canvas, "Downloads", downloadsCx, 152.0f, 22.0f, 0xfff2f2f2, this.A1, Paint.Align.CENTER, 256.0f);
        this.f8(canvas, "No recent downloads", downloadsCx, 196.0f, 17.0f, 0xff9ea0a6, this.z1, Paint.Align.CENTER, 256.0f);
        this.M1(canvas, "download_filled_24", downloadsCx, 320.0f, 72.0f, 0xff54565c);
    } else {
        this.f8(canvas, "Browser Settings", panelX, 106.0f, 21.0f, 0xfff2f2f2, this.A1, Paint.Align.LEFT, 250.0f);
        RectF desktopRect = new RectF(panelX, 134.0f, panelRight, 186.0f);
        this.w0(canvas, this.N3, "b1set:desk", desktopRect, 6.0f, 0xff1e2025, 0xff2e3038, new v3(9, browser, this));
        this.f8(canvas, "Desktop Mode: ".concat(browser.l ? "On" : "Off"), desktopRect.left + 14.0f, desktopRect.centerY() + 7.0f, 18.0f, 0xfff2f2f2, this.z1, Paint.Align.LEFT, desktopRect.width() - 24.0f);
        RectF clearRect = new RectF(panelX, 200.0f, panelRight, 252.0f);
        this.w0(canvas, this.N3, "b1set:clr", clearRect, 6.0f, 0xff1e2025, 0xff2e3038, new v3(10, browser, this));
        this.f8(canvas, "Clear Browsing Data", clearRect.left + 14.0f, clearRect.centerY() + 7.0f, 18.0f, 0xfff2f2f2, this.z1, Paint.Align.LEFT, clearRect.width() - 24.0f);
    }
    if (editing) {
        this.p1(canvas, urlRect, browser);
    }
    if (this.C3 != null) {
        this.n1(canvas, w, h, browser);
    }
}
