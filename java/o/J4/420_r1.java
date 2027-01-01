// FRAGMENT
// Draws the v17 browser window: tool bar with tab count, URL field and buttons, the web page or the start page (categories, Popular, From the Web), and the tab list.
// Suggested name: drawBrowserV17. f0 = browser: i tabs, a frame source, y() current tab, k() = is start page. c0 = tab: b URL, c title, d progress, e can go back, f can go forward, g loading, h private.
// h9 = open menu (1 main menu, 2 tab list), v = start page category, L3 = text being typed, C3 = dialog drawn by n1.
public final void r1(Canvas canvas, float w, float h, f0 browser) {
    c0 tab = browser.y();
    Integer one = Integer.valueOf(1);
    Integer zero = Integer.valueOf(0);
    boolean isHome = tab == null || f0.k(tab.b);
    canvas.save();
    canvas.clipRect(0.0f, 0.0f, w, 62.0f);
    this.z6(canvas, 0.0f, 0.0f, w, 86.0f, 16.0f, 0xff2b2c2f);
    canvas.restore();
    CopyOnWriteArrayList tabs = browser.i;
    String tabsText;
    if (tabs.size() == 1) {
        tabsText = "1 tab";
    } else {
        tabsText = tabs.size() + " tabs";
    }
    RectF tabsRect = new RectF(16.0f, 10.0f, 102.0f, 52.0f);
    this.w0(canvas, this.N3, "b17:tabs", tabsRect, 6.0f, this.h9 == 2 ? 0xff3e4046 : 0, 0x24ffffff, new V3(this, 4));
    this.f8(canvas, tabsText, tabsRect.centerX(), 38.0f, 19.0f, 0xffdadce0, this.z1, Paint.Align.CENTER, tabsRect.width() - 8.0f);
    RectF newTabRect = new RectF(110.0f, 13.0f, 146.0f, 49.0f);
    this.w0(canvas, this.N3, "b17:newtab", newTabRect, 18.0f, 0xff42444a, 0xff54575f, new v3(13, browser, this));
    this.M1(canvas, "add_filled_24", newTabRect.centerX(), 31.0f, 22.0f, -1);
    this.c4(182.0f, 31.0f, canvas, new I(browser, 10), "b:back", "arrow_left_filled_24", tab != null && tab.e);
    this.c4(228.0f, 31.0f, canvas, new I(browser, 11), "b:fwd", "arrow_right_filled_48", tab != null && tab.f);
    this.c4(274.0f, 31.0f, canvas, new I(browser, 12), "b:reload", tab == null || !tab.g ? "refresh_filled_48" : "close_filled_24", true);
    RectF urlRect = new RectF(316.0f, 8.0f, w - 216.0f, 54.0f);
    boolean editing = this.D3 && this.s2.equals("url");
    if (editing || this.a4("b:url")) {
        this.z6(canvas, urlRect.left, urlRect.top, urlRect.right, urlRect.bottom, 6.0f, editing ? 0xff1a1b1e : 0x1affffff);
        if (editing) {
            this.C5(canvas, urlRect, 6.0f, this.i, 2.0f);
        }
    }
    this.w0(canvas, this.N3, "b:url", urlRect, 6.0f, 0, 0x14ffffff, new r3(this, 19));
    boolean secure = !isHome && tab.b.startsWith("https://");
    String urlText;
    if (editing) {
        urlText = String.valueOf(this.L3).concat("|");
    } else {
        urlText = isHome ? "Search or enter website" : tab.b.replaceFirst("^https?://", "");
    }
    float urlTextW = Math.min(urlRect.width() - 60.0f, this.X4(urlText, 19.5f, this.z1));
    float iconX = editing ? urlRect.left + 24.0f : Math.max(urlRect.left + 24.0f, urlRect.centerX() - urlTextW * 0.5f - 16.0f);
    this.M1(canvas, secure ? "lock_filled_24" : "search_filled_24", iconX, 31.0f, 19.0f, secure ? 0xff6be467 : 0xffaeb0b6);
    float urlTextX = editing ? urlRect.left + 44.0f : iconX + 16.0f;
    int urlColor;
    if (editing) {
        urlColor = -1;
    } else {
        urlColor = isHome ? 0xff9ea0a6 : 0xffe8eaed;
    }
    this.f8(canvas, urlText, urlTextX, 38.0f, 19.5f, urlColor, this.z1, Paint.Align.LEFT, urlRect.right - (editing ? urlRect.left + 58.0f : iconX + 30.0f));
    float starX = w - 184.0f;
    boolean bookmarked = tab != null && browser.j(tab.b);
    this.c4(starX, 31.0f, canvas, new v3(1, browser, this), "b:bookmark", "star_full_filled_24", !isHome);
    if (bookmarked && !isHome) {
        this.M1(canvas, "star_full_filled_24", starX, 31.0f, 30.0f, this.i);
    }
    this.c4(w - 134.0f, 31.0f, canvas, new r3(this, 16), "b:size", "display_mode_filled_24", true);
    this.c4(w - 84.0f, 31.0f, canvas, new V3(this, 5), "b:display", "desktop_filled_24", true);
    this.c4(w - 34.0f, 31.0f, canvas, new V3(this, 6), "b:more", "more_vertical_filled_24", true);
    if (tab != null && tab.g && tab.d < 100) {
        this.z6(canvas, 0.0f, 59.0f, (float) Math.max(5, tab.d) * w / 100.0f, 62.0f, 1.5f, this.i);
    }
    RectF webRect = new RectF(0.0f, 62.0f, w, h);
    if (isHome) {
        this.w1.setColor(0xff202124);
        canvas.drawRect(webRect, this.w1);
        String[] categories = new String[]{"All", "Experiences", "Photos", "Videos", "Games"};
        int chipIndex = 0;
        float chipX = 38.0f;
        while (chipIndex < 5) {
            float chipW = this.X4(categories[chipIndex], 18.5f, this.A1) + 40.0f;
            RectF chip = new RectF(chipX, 82.0f, chipX + chipW, 122.0f);
            boolean selected = this.v == chipIndex;
            this.w0(canvas, this.N3, "b17cat:" + chipIndex, chip, 20.0f, selected ? this.i : 0, selected ? this.j : 0x22ffffff, new F3(this, chipIndex, 26));
            this.f8(canvas, categories[chipIndex], chip.centerX(), 6.5f + chip.centerY(), 18.5f, selected ? -1 : 0xffb0b2b8, selected ? this.A1 : this.z1, Paint.Align.CENTER, 0.0f);
            chipIndex = chipIndex + 1;
            chipX = chipW + 14.0f + chipX;
        }
        this.f8(canvas, "Popular", 38.0f, 158.0f, 24.0f, 0xfff2f2f2, this.A1, Paint.Align.LEFT, 0.0f);
        this.f8(canvas, "Commonly viewed websites in VR", 38.0f, 184.0f, 16.5f, 0xff9ea0a6, this.z1, Paint.Align.LEFT, 0.0f);
        Object[][] popular = new Object[][]{new Object[]{"f", "https://www.facebook.com", Integer.valueOf(0xff1877f2), zero}, new Object[]{"IG", "https://www.instagram.com", Integer.valueOf(0xffe1306c), one}, new Object[]{"\u25b6", "https://www.youtube.com", Integer.valueOf(0xffff0000), Integer.valueOf(2)}, new Object[]{"Vimeo", "https://vimeo.com", Integer.valueOf(0xff1ab7ea), Integer.valueOf(3)}, new Object[]{"Tw", "https://www.twitch.tv", Integer.valueOf(0xff9146ff), one}, new Object[]{"CNN", "https://www.cnn.com", Integer.valueOf(0xffcc0000), Integer.valueOf(2)}, new Object[]{"G", "https://www.google.com", Integer.valueOf(-1), zero}, new Object[]{"b", "https://www.bing.com", Integer.valueOf(0xff008373), zero}};
        for (int i = 0; i < 8; i++) {
            float x = (float) i * 136.0f + 38.0f;
            float right = 118.0f + x;
            if (right > w - 26.0f) {
                break;
            }
            RectF tile = new RectF(x, 204.0f, right, 322.0f);
            Object[] site = popular[i];
            String url = (String) site[1];
            int color = ((Integer) site[2]).intValue();
            int style = ((Integer) popular[i][3]).intValue();
            String label = (String) popular[i][0];
            boolean hover = this.a4("b17pop:" + i);
            this.z6(canvas, tile.left, tile.top, tile.right, tile.bottom, 6.0f, hover ? 0xff222429 : 0xff141518);
            if (hover) {
                this.C5(canvas, tile, 6.0f, this.i, 2.5f);
            }
            L805: {
                float cx = tile.centerX();
                float cy = tile.centerY();
                if (style == 0) {
                    this.w1.setColor(color);
                    canvas.drawCircle(cx, cy, 30.0f, this.w1);
                    this.f8(canvas, label, cx, cy + 12.0f, 34.0f, color == -1 ? 0xff4285f4 : -1, this.A1, Paint.Align.CENTER, 52.0f);
                } else {
                    float labelY, labelSize, labelMaxW;
                    Typeface labelFont;
                    if (style == 1) {
                        this.z6(canvas, cx - 28.0f, cy - 28.0f, cx + 28.0f, cy + 28.0f, 12.0f, color);
                        labelY = cy + 10.0f;
                        labelSize = 24.0f;
                        labelFont = this.A1;
                        labelMaxW = 48.0f;
                    } else {
                        if (style != 2) {
                            this.f8(canvas, label, cx, cy + 8.0f, 24.0f, -1, this.A1, Paint.Align.CENTER, 102.0f);
                            this.w1.setColor(color);
                            canvas.drawCircle(cx - 34.0f, cy + 4.0f, 4.0f, this.w1);
                            break L805;
                        }
                        this.z6(canvas, cx - 32.0f, cy - 22.0f, cx + 32.0f, cy + 22.0f, 10.0f, color);
                        labelSize = label.length() <= 1 ? 26.0f : 20.0f;
                        labelY = cy + 9.0f;
                        labelFont = this.A1;
                        labelMaxW = 56.0f;
                    }
                    this.f8(canvas, label, cx, labelY, labelSize, -1, labelFont, Paint.Align.CENTER, labelMaxW);
                }
            }
            this.i6(this.N3, "b17pop:" + i, tile, new T3(this, browser, url, 2));
        }
        this.f8(canvas, "From the Web", 38.0f, 374.0f, 24.0f, 0xfff2f2f2, this.A1, Paint.Align.LEFT, 0.0f);
        this.f8(canvas, "Immersive experiences from around the web", 38.0f, 400.0f, 16.5f, 0xff9ea0a6, this.z1, Paint.Align.LEFT, 0.0f);
        Object[][] cards;
        if (this.v == 3) {
            cards = new Object[][]{new Object[]{"YouTube VR 360\u00b0", "Watch 4K & 360\u00b0 videos in VR", "https://www.youtube.com/results?search_query=360+vr+video", Integer.valueOf(0xff8c1414), Integer.valueOf(0xffd92626)}, new Object[]{"Vimeo Staff Picks", "Curated high-definition films", "https://vimeo.com/channels/staffpicks", Integer.valueOf(0xff0e4b68), Integer.valueOf(0xff1ab7ea)}, new Object[]{"Twitch Live", "Live streams & gaming", "https://www.twitch.tv", Integer.valueOf(0xff4b2182), Integer.valueOf(0xff9146ff)}};
        } else if (this.v == 4) {
            cards = new Object[][]{new Object[]{"Moon Rider", "Free WebXR rhythm game", "https://moonrider.xyz", Integer.valueOf(0xff56165a), Integer.valueOf(0xff2164c4)}, new Object[]{"Construct Arcade", "Play browser VR games", "https://www.constructarcade.com", Integer.valueOf(0xff1b4b72), Integer.valueOf(0xff1877f2)}, new Object[]{"Poki Games", "Instant HTML5 games", "https://poki.com", Integer.valueOf(0xff145943), Integer.valueOf(0xff28a76e)}};
        } else {
            cards = new Object[][]{new Object[]{"Hello WebXR", "Interactive VR web showcase", "https://mixedreality.mozilla.org/hello-webxr/", Integer.valueOf(0xff103e4e), Integer.valueOf(0xff1fa6b8)}, new Object[]{"TRACK", "Audio-visual WebVR experience", "https://sketchfab.com/3d-models/staffpicks", Integer.valueOf(0xff0a1428), Integer.valueOf(0xff184b8c)}, new Object[]{"The National Gallery", "Virtual tour of classic artworks", "https://www.nationalgallery.org.uk/visiting/virtual-tours", Integer.valueOf(0xff2d2e34), Integer.valueOf(0xff5a5d66)}};
        }
        float cardW = (w - 76.0f - 36.0f) / 3.0f;
        for (int i = 0; i < cards.length; i++) {
            float cardX = (cardW + 18.0f) * (float) i + 38.0f;
            RectF card = new RectF(cardX, 418.0f, cardX + cardW, 418.0f + Math.min(248.0f, h - 418.0f - 20.0f));
            String cardUrl = (String) cards[i][2];
            this.w1.setShader(new LinearGradient(card.left, card.top, card.right, card.bottom, ((Integer) cards[i][3]).intValue(), ((Integer) cards[i][4]).intValue(), Shader.TileMode.CLAMP));
            canvas.drawRoundRect(card, 8.0f, 8.0f, this.w1);
            this.w1.setShader(null);
            if (this.a4("b17web:" + i)) {
                this.C5(canvas, card, 8.0f, -1, 3.0f);
            }
            float cardTextW = cardW - 36.0f;
            this.f8(canvas, (String) cards[i][0], card.left + 22.0f, card.bottom - 52.0f, 26.0f, -1, this.A1, Paint.Align.LEFT, cardTextW);
            this.f8(canvas, (String) cards[i][1], card.left + 22.0f, card.bottom - 20.0f, 16.5f, 0xddffffff, this.z1, Paint.Align.LEFT, cardTextW);
            this.i6(this.N3, "b17web:" + i, card, new T3(this, browser, cardUrl, 2));
        }
    } else {
        int webW = (int) w;
        int webH = (int) (h - 62.0f);
        browser.v(webW, webH);
        Bitmap frame = browser.a.a();
        if (frame == null) {
            this.w1.setColor(0xff18191c);
            canvas.drawRect(webRect, this.w1);
        } else {
            canvas.drawBitmap(frame, new Rect(0, 0, webW, webH), webRect, null);
        }
        browser.a.e(frame);
        this.i6(this.N3, "web", webRect, null).l = true;
    }
    if (this.h9 == 2) {
        RectF tabMenu = new RectF(14.0f, 70.0f, 374.0f, Math.min(440.0f, (float) tabs.size() * 58.0f + 16.0f) + 70.0f);
        this.z6(canvas, tabMenu.left, tabMenu.top, tabMenu.right, tabMenu.bottom, 10.0f, this.o);
        this.C5(canvas, tabMenu, 10.0f, 0x2affffff, 1.2f);
        for (int i = 0; i < tabs.size(); i++) {
            c0 menuTab = (c0) tabs.get(i);
            float menuTop = tabMenu.top;
            float rowOffset = (float) i * 58.0f;
            RectF row = new RectF(tabMenu.left + 8.0f, menuTop + 8.0f + rowOffset, tabMenu.right - 8.0f, menuTop + 60.0f + rowOffset);
            if (row.bottom > tabMenu.bottom) {
                break;
            }
            boolean current = menuTab == tab;
            this.w0(canvas, this.N3, "b17ts:" + i, row, 6.0f, current ? this.i : 0, current ? this.j : 0x24ffffff, new t3(this, browser, i, 5));
            this.f8(canvas, menuTab.c, row.left + 14.0f, row.centerY() + 7.0f, 19.0f, -1, current ? this.A1 : this.z1, Paint.Align.LEFT, row.width() - 56.0f);
            RectF rowClose = new RectF(row.right - 40.0f, row.centerY() - 18.0f, row.right - 4.0f, row.centerY() + 18.0f);
            this.w0(canvas, this.N3, "b17tx:" + i, rowClose, 18.0f, 0, 0x30ffffff, new t3(this, browser, i, 6));
            this.M1(canvas, "close_circle_filled_24", rowClose.centerX(), rowClose.centerY(), 20.0f, 0xffe0e0e0);
        }
    }
    if (editing && this.h9 == 0) {
        this.p1(canvas, urlRect, browser);
    }
    if (this.h9 == 1) {
        this.o1(canvas, w, h, browser);
    }
    if (this.C3 != null) {
        this.n1(canvas, w, h, browser);
    }
}
