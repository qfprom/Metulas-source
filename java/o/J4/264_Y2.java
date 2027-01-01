// FRAGMENT
// Draws the store panel of the v57 menu: side bar, filters, search bar, Top Selling list, item grid and account page. Suggested name: drawStoreV57.
// Preference "theme" == 1 is the light theme, every other value is dark. Same store fields as in S2 (o9 page, y9 search, s9 filter group, h2 scroll).
// o9: 0 Games, 1 Apps, 2 Entertainment, 3 Wishlist, 4 account, 5 Homes, 6 itch.io.
public final void Y2(Canvas canvas, float width, float height) {
    boolean light = this.a1.getInt("theme", 0) == 1;
    boolean showFilters = this.o9 != 4;
    int activeColor = light ? 0xffbac6d0 : 0xff2e3e48;
    int buttonColor = light ? 0xffc6d0d9 : 0xff2a3a44;
    int filterBackground = light ? 0xffd0d9e1 : 0xff17242c;
    this.w1.setColor(this.d);
    canvas.drawRect(0.0f, 0.0f, 304.0f, height, this.w1);
    this.f8(canvas, "Store", 36.0f, 78.0f, 34.0f, this.f, this.A1, Paint.Align.LEFT, 248.0f);
    int wishlistCount = this.V3.K();
    String[] navNames = new String[]{"Games", "Apps", "Entertainment", "Homes", "itch.io", "Wishlist"};
    int[] navPages = new int[]{0, 1, 2, 5, 6, 3};
    for (int i = 0; i < 6; i++) {
        int page = navPages[i];
        int navOffset = i * 62;
        RectF navRect = new RectF(16.0f, (float) (navOffset + 114), 288.0f, (float) (navOffset + 166));
        boolean navActive = this.o9 == page && this.y9.isEmpty();
        this.w0(canvas, this.N3, a.f("st:nav:", i), navRect, 26.0f, navActive ? activeColor : 0, this.l, new R2(this, page, 5));
        this.f8(canvas, page != 3 || wishlistCount <= 0 ? navNames[i] : navNames[i] + " (" + wishlistCount + ")", 38.0f, navRect.centerY() + 7.5f, 21.0f, navActive ? this.f : this.h, navActive ? this.A1 : this.z1, Paint.Align.LEFT, 244.0f);
    }
    RectF realStoreRect = new RectF(16.0f, height - 134.0f, 288.0f, height - 82.0f);
    this.w0(canvas, this.N3, "st:nav:real", realStoreRect, 26.0f, buttonColor, this.l, new U2(this, 29));
    this.M1(canvas, "store_filled_24", 46.0f, realStoreRect.centerY(), 22.0f, this.f);
    this.f8(canvas, "Meta Quest Store", 74.0f, realStoreRect.centerY() + 7.0f, 18.5f, this.f, this.A1, Paint.Align.LEFT, 212.0f);
    RectF accountRect = new RectF(16.0f, height - 72.0f, 288.0f, height - 18.0f);
    boolean accountActive = this.o9 == 4;
    this.w0(canvas, this.N3, "st:nav:acc", accountRect, 26.0f, accountActive ? activeColor : 0, this.l, new c3(this, 0));
    this.r0(canvas, 48.0f, accountRect.centerY(), 17.0f);
    this.f8(canvas, "Your Account", 76.0f, accountRect.centerY() + 7.0f, 19.5f, this.f, accountActive ? this.A1 : this.z1, Paint.Align.LEFT, 210.0f);
    float filterLeft = width - 286.0f;
    if (showFilters) {
        this.w1.setColor(filterBackground);
        canvas.drawRect(filterLeft, 0.0f, width, height, this.w1);
        int openGroup = this.s9;
        String[] groupNames = I5.E;
        String[] dealOptions = I5.J;
        String[] playerOptions = I5.I;
        String[] playModeOptions = I5.H;
        String[] ratingOptions = I5.G;
        String[] genreOptions = I5.F;
        if (openGroup >= 0) {
            String[] options = new String[][]{genreOptions, ratingOptions, playModeOptions, playerOptions, dealOptions}[openGroup];
            int chosen = new int[]{this.t9, this.u9, this.v9, this.w9, this.x9}[openGroup];
            float optionLeft = filterLeft + 14.0f;
            RectF filterBackRect = new RectF(optionLeft, 46.0f, filterLeft + 60.0f, 92.0f);
            this.w0(canvas, this.N3, "st:fback", filterBackRect, 23.0f, buttonColor, this.l, new c3(this, 2));
            this.M1(canvas, "arrow_left_filled_16", filterBackRect.centerX(), filterBackRect.centerY(), 22.0f, this.f);
            this.f8(canvas, groupNames[this.s9], filterBackRect.right + 12.0f, 77.0f, 24.0f, this.f, this.A1, Paint.Align.LEFT, 192.0f);
            float listBottom = height - 16.0f;
            for (int i = 0; i < options.length; i++) {
                float optionTop = (float) i * 54.0f + 112.0f;
                float optionBottom = 54.0f + optionTop;
                if (!(optionBottom <= listBottom + 10.0f)) {
                    break;
                }
                RectF optionRect = new RectF(optionLeft, optionTop, width - 14.0f, optionBottom - 6.0f);
                boolean optionActive = i == chosen;
                this.w0(canvas, this.N3, a.f("st:fopt:", i), optionRect, 24.0f, optionActive ? activeColor : 0, this.l, new R2(this, i, 7));
                this.f8(canvas, options[i], optionRect.left + 16.0f, optionRect.centerY() + 6.5f, 18.5f, this.f, optionActive ? this.A1 : this.z1, Paint.Align.LEFT, optionRect.width() - 48.0f);
                if (optionActive) {
                    this.M1(canvas, "check_box_circle_filled_24", optionRect.right - 22.0f, optionRect.centerY(), 20.0f, this.j);
                }
            }
        } else {
            this.f8(canvas, "Filter By", filterLeft + 28.0f, 78.0f, 28.0f, this.f, this.A1, Paint.Align.LEFT, 176.0f);
            if (this.H7()) {
                RectF resetRect = new RectF(width - 96.0f, 50.0f, width - 20.0f, 86.0f);
                this.w0(canvas, this.N3, "st:freset", resetRect, 18.0f, buttonColor, this.l, new c3(this, 1));
                this.f8(canvas, "Reset", resetRect.centerX(), resetRect.centerY() + 6.0f, 16.0f, this.j, this.A1, Paint.Align.CENTER, 0.0f);
            }
            int[] filterValues = new int[]{this.t9, this.u9, this.v9, this.w9, this.x9};
            String[][] filterOptions = new String[][]{genreOptions, ratingOptions, playModeOptions, playerOptions, dealOptions};
            for (int i = 0; i < 5; i++) {
                float groupTop = (float) (i * 66 + 114);
                RectF groupRect = new RectF(filterLeft + 14.0f, groupTop, width - 14.0f, 56.0f + groupTop);
                this.w0(canvas, this.N3, a.f("st:fg:", i), groupRect, 28.0f, 0, this.l, new R2(this, i, 6));
                boolean groupSet = filterValues[i] > 0;
                float groupY = groupRect.centerY();
                this.f8(canvas, groupNames[i], groupRect.left + 16.0f, groupSet ? groupY - 2.0f : groupY + 7.0f, 20.0f, this.f, this.z1, Paint.Align.LEFT, groupRect.width() - 48.0f);
                if (groupSet) {
                    this.f8(canvas, filterOptions[i][filterValues[i]], groupRect.left + 16.0f, groupRect.centerY() + 20.0f, 15.0f, this.j, this.A1, Paint.Align.LEFT, groupRect.width() - 48.0f);
                }
                this.M1(canvas, "chevron_right_filled_24", groupRect.right - 20.0f, groupRect.centerY(), 18.0f, this.h);
            }
        }
    }
    float contentRight = showFilters ? filterLeft - 28.0f : width - 36.0f;
    if (!this.y9.isEmpty() || this.o9 == 4) {
        RectF backRect = new RectF(336.0f, 22.0f, 382.0f, 68.0f);
        this.w0(canvas, this.N3, "st:back", backRect, 23.0f, buttonColor, this.l, new x3(this, 18));
        this.M1(canvas, "arrow_left_filled_16", backRect.centerX(), backRect.centerY(), 22.0f, this.f);
    }
    float contentWidth = contentRight - 336.0f;
    float searchWidth = Math.min(486.0f, contentWidth - 124.0f);
    float edgeSum = 336.0f + contentRight;
    float searchLeft = (edgeSum - searchWidth) / 2.0f;
    RectF searchRect = new RectF(searchLeft, 22.0f, searchLeft + searchWidth, 68.0f);
    this.w0(canvas, this.N3, "st:search", searchRect, 23.0f, buttonColor, this.l, new c3(this, 4));
    this.M1(canvas, "search_filled_24", searchRect.left + 24.0f, searchRect.centerY(), 20.0f, this.h);
    boolean typing = this.D3 && this.s2.equals("store_search");
    this.f8(canvas, typing ? String.valueOf(this.L3).concat("|") : this.y9.isEmpty() ? (this.W6 && "store".equals(this.X6) ? "Listening\u2026" : this.o9 == 6 ? "Search itch.io Games\u2026" : "Search for Games, Genres and More") : this.y9, searchRect.left + 48.0f, searchRect.centerY() + 6.5f, 18.0f, typing || !this.y9.isEmpty() ? this.f : this.W6 ? this.j : this.h, this.z1, Paint.Align.LEFT, searchWidth - (float) (this.y9.isEmpty() ? 92 : 132));
    if (!this.y9.isEmpty()) {
        float clearRight = searchRect.right;
        RectF clearRect = new RectF(clearRight - 88.0f, searchRect.top + 3.0f, clearRight - 48.0f, searchRect.bottom - 3.0f);
        this.w0(canvas, this.N3, "st:sclr", clearRect, 20.0f, 0, this.l, new c3(this, 5));
        this.M1(canvas, "close_filled_24", clearRect.centerX(), clearRect.centerY(), 18.0f, this.h);
    }
    float voiceRight = searchRect.right;
    RectF voiceRect = new RectF(voiceRight - 44.0f, searchRect.top + 3.0f, voiceRight - 4.0f, searchRect.bottom - 3.0f);
    this.w0(canvas, this.N3, "st:voice", voiceRect, 20.0f, this.W6 ? this.i : 0, this.l, new U2(this, 25));
    this.M1(canvas, "microphone_on_filled_24", voiceRect.centerX(), voiceRect.centerY(), 19.0f, this.W6 ? 0xfff0f0f0 : this.f);
    RectF refreshRect = new RectF(contentRight - 46.0f, 22.0f, contentRight, 68.0f);
    this.w0(canvas, this.N3, "st:refresh", refreshRect, 23.0f, 0, this.l, new U2(this, 26));
    this.M1(canvas, "refresh_circle_filled_24", refreshRect.centerX(), refreshRect.centerY(), 24.0f, this.h);
    int currentPage = this.o9;
    if (currentPage != 4) {
        ArrayList items = this.V3.m(currentPage, this.y9, this.t9, this.u9, this.v9, this.w9, this.x9);
        float gridBottom = height - 8.0f;
        if (items.isEmpty()) {
            String emptyText;
            if (this.o9 != 6 || !this.V3.z) {
                if (this.V3.y) {
                    emptyText = "Searching Store\u2026";
                } else if (this.o9 != 6 || !this.V3.r || !this.y9.isEmpty()) {
                    if (this.V3.q && this.y9.isEmpty() && this.o9 != 3 && this.o9 != 6) {
                        emptyText = "Loading Store\u2026";
                    } else {
                        int emptyPage = this.o9;
                        emptyText = emptyPage != 3 || !this.y9.isEmpty() || this.H7() ? (this.y9.isEmpty() ? "No results. Please try another filter combination." : a.i("No results matching \"", this.y9, "\"")) : "There aren't any items in your wishlist yet.";
                    }
                } else {
                    emptyText = "Loading itch.io\u2026";
                }
            } else {
                emptyText = "Searching itch.io\u2026";
            }
            this.f8(canvas, emptyText, edgeSum / 2.0f, (84.0f + gridBottom) / 2.0f, 22.0f, this.h, this.z1, Paint.Align.CENTER, contentWidth - 40.0f);
        } else {
            String search = this.y9;
            boolean showTopSelling = search.isEmpty() && !this.H7() && (this.o9 == 0 || this.o9 == 1 || this.o9 == 2) && items.size() >= 6;
            int topCount = showTopSelling ? 6 : 0;
            int gridCount = Math.max(0, items.size() - topCount);
            float cardWidth = (contentWidth - (float) 2 * 18.0f) / (float) 3;
            float imageHeight = 9.0f * cardWidth / 16.0f;
            float rowHeight = imageHeight + 60.0f + 24.0f;
            float viewHeight = gridBottom - 84.0f;
            float scrollLimit = Math.max(0.0f, a.a((float) ((gridCount + 2) / 3), rowHeight, (showTopSelling ? 374.0f : 0.0f) + 46.0f, 30.0f) - viewHeight);
            this.i2 = scrollLimit;
            this.h2 = Math.max(0.0f, Math.min(this.h2, scrollLimit));
            float trackLeft = contentRight + 8.0f;
            RectF gridRect = new RectF(328.0f, 84.0f, trackLeft, gridBottom);
            this.i6(this.N3, "scroll", gridRect, null).j = true;
            int hitStart = a.c(this.i1[this.N3], canvas, gridRect);
            float scrollTop = 90.0f - this.h2;
            float popularTop;
            if (showTopSelling) {
                this.f8(canvas, "Top Selling", 336.0f, scrollTop + 26.0f, 26.0f, this.f, this.A1, Paint.Align.LEFT, contentWidth);
                float rankTop = scrollTop + 44.0f;
                float rankWidth = (contentWidth - 28.0f) / 2.0f;
                for (int i = 0; i < 6; i++) {
                    H5 rankItem = (H5) items.get(i);
                    int rankRow = i % 3;
                    float rankLeft = a.l(rankWidth, 28.0f, (float) (i / 3), 336.0f);
                    float rankY = (float) rankRow * 100.0f + rankTop;
                    float rankBottom = rankY + 100.0f;
                    if (!(rankBottom < 74.0f) && !(rankY > gridBottom + 10.0f)) {
                        float rankRight = rankLeft + rankWidth;
                        RectF rankRect = new RectF(rankLeft - 8.0f, rankY + 4.0f, rankRight + 8.0f, rankBottom - 6.0f);
                        String rankHitId = a.m("st:rank:", rankItem.a);
                        if (this.a4(rankHitId)) {
                            this.z6(canvas, rankRect.left, rankRect.top, rankRect.right, rankRect.bottom, 24.0f, this.l);
                        }
                        RectF rankImageRect = new RectF(rankLeft, rankY + 11.0f, rankLeft + 78.0f, rankY + 89.0f);
                        Bitmap rankCover = this.V3.l(rankItem);
                        if (rankCover == null) {
                            this.z6(canvas, rankImageRect.left, rankImageRect.top, rankImageRect.right, rankImageRect.bottom, 20.0f, this.e);
                            this.T2(canvas, "store_48.png", rankImageRect.centerX(), rankImageRect.centerY(), 36.0f);
                        } else {
                            this.t1(canvas, rankImageRect, rankCover, 20.0f);
                        }
                        this.f8(canvas, String.valueOf(i + 1), rankLeft + 96.0f, rankY + 52.0f, 19.5f, this.h, this.A1, Paint.Align.LEFT, 26.0f);
                        String rankPackage = rankItem.c;
                        boolean rankInstalled = rankPackage != null && !rankPackage.isEmpty() && this.Z0.l(rankItem.c);
                        String rankPrice;
                        if (rankItem.y) {
                            rankPrice = a.e(rankItem.z, "%");
                        } else if (rankInstalled) {
                            rankPrice = "Installed";
                        } else {
                            rankPrice = rankItem.c();
                        }
                        float rankPriceWidth = Math.max(76.0f, this.X4(rankPrice, 15.5f, this.A1) + 28.0f);
                        RectF rankPriceRect = new RectF(rankRight - rankPriceWidth, rankY + 32.0f, rankRight, rankY + 68.0f);
                        this.z6(canvas, rankPriceRect.left, rankPriceRect.top, rankPriceRect.right, rankPriceRect.bottom, 18.0f, rankItem.y ? this.i : buttonColor);
                        this.f8(canvas, rankPrice, rankPriceRect.centerX(), rankPriceRect.centerY() + 5.5f, 15.5f, rankItem.y ? -1 : this.f, this.A1, Paint.Align.CENTER, rankPriceWidth - 12.0f);
                        float rankNameX = rankLeft + 120.0f;
                        float rankNameWidth = rankPriceRect.left - rankNameX - 10.0f;
                        this.f8(canvas, rankItem.b, rankNameX, rankY + 45.0f, 19.5f, this.f, this.A1, Paint.Align.LEFT, Math.max(60.0f, rankNameWidth));
                        this.f8(canvas, rankItem.d(), rankNameX, rankY + 70.0f, 14.5f, this.h, this.z1, Paint.Align.LEFT, Math.max(60.0f, rankNameWidth));
                        if (rankRow < 2) {
                            this.w1.setColor(light ? 0x12000000 : 0x14ffffff);
                            canvas.drawRect(rankLeft + 92.0f, rankBottom - 1.0f, rankRight, rankBottom, this.w1);
                        }
                        this.i6(this.N3, rankHitId, rankRect, new a3(this, rankItem, 4));
                    }
                }
                popularTop = rankTop + 326.0f;
            } else {
                popularTop = scrollTop;
            }
            String title;
            if (showTopSelling) {
                title = "Most Popular";
            } else if (this.y9.isEmpty()) {
                int titlePage = this.o9;
                title = titlePage == 3 ? "Wishlist" : titlePage == 5 ? "Homes" : titlePage == 6 ? "itch.io" : titlePage == 1 ? "Apps" : titlePage == 2 ? "Entertainment" : "Games";
            } else {
                title = a.i("Results for \"", this.y9, "\"");
            }
            this.f8(canvas, title, 336.0f, popularTop + 26.0f, 26.0f, this.f, this.A1, Paint.Align.LEFT, contentWidth);
            float gridTop = popularTop + 46.0f;
            for (int i = 0; i < gridCount; i++) {
                H5 item = (H5) items.get(topCount + i);
                float cardLeft = a.l(cardWidth, 18.0f, (float) (i % 3), 336.0f);
                float cardTop = (float) (i / 3) * rowHeight + gridTop;
                if (!(cardTop + rowHeight < 74.0f) && !(cardTop > gridBottom + 10.0f)) {
                    float cardRight = cardLeft + cardWidth;
                    RectF imageRect = new RectF(cardLeft, cardTop, cardRight, cardTop + imageHeight);
                    String itemHitId = a.m("st:item:", item.a);
                    boolean hovered = this.a4(itemHitId);
                    Bitmap cover = this.V3.l(item);
                    if (cover == null) {
                        this.z6(canvas, imageRect.left, imageRect.top, imageRect.right, imageRect.bottom, 24.0f, this.e);
                        this.T2(canvas, "store_48.png", imageRect.centerX(), imageRect.centerY(), 46.0f);
                    } else {
                        this.t1(canvas, imageRect, cover, 24.0f);
                    }
                    if (item.y) {
                        float imageBottom = imageRect.bottom;
                        this.z6(canvas, imageRect.left, imageBottom - 10.0f, imageRect.right, imageBottom, 5.0f, 0xcc000000);
                        float imageLeft = imageRect.left;
                        this.z6(canvas, imageLeft, imageRect.bottom - 10.0f, a.p((float) item.z, 100.0f, imageRect.width(), imageLeft), imageRect.bottom, 5.0f, this.j);
                    }
                    if (hovered) {
                        this.z6(canvas, imageRect.left, imageRect.top, imageRect.right, imageRect.bottom, 24.0f, 0x1effffff);
                        this.C5(canvas, imageRect, 24.0f, 0x80ffffff, 2.5f);
                    }
                    String packageName = item.c;
                    String priceText = item.y ? a.e(item.z, "%") : packageName == null || packageName.isEmpty() || !this.Z0.l(item.c) ? item.c() : "Installed";
                    float priceWidth = Math.max(74.0f, this.X4(priceText, 15.5f, this.A1) + 26.0f);
                    float priceTop = imageRect.bottom + 12.0f;
                    RectF priceRect = new RectF(cardRight - priceWidth, priceTop, cardRight, priceTop + 34.0f);
                    this.z6(canvas, priceRect.left, priceRect.top, priceRect.right, priceRect.bottom, 17.0f, item.y ? this.i : buttonColor);
                    this.f8(canvas, priceText, priceRect.centerX(), priceRect.centerY() + 5.5f, 15.5f, item.y ? -1 : this.f, this.A1, Paint.Align.CENTER, priceWidth - 10.0f);
                    float nameWidth = cardWidth - priceWidth - 10.0f;
                    float nameX = cardLeft + 2.0f;
                    this.f8(canvas, item.b, nameX, imageRect.bottom + 26.0f, 19.5f, this.f, this.A1, Paint.Align.LEFT, nameWidth);
                    this.f8(canvas, item.d(), nameX, 49.0f + imageRect.bottom, 14.5f, this.h, this.z1, Paint.Align.LEFT, nameWidth);
                    this.i6(this.N3, itemHitId, new RectF(cardLeft, cardTop, cardRight, imageRect.bottom + 60.0f), new a3(this, item, 4));
                }
            }
            canvas.restore();
            this.D0(this.N3, hitStart, gridRect);
            if (this.h2 > 120.0f) {
                float topButtonLeft = (edgeSum - 178.0f) / 2.0f;
                float topButtonTop = height - 62.0f;
                RectF topButtonRect = new RectF(topButtonLeft, topButtonTop, 178.0f + topButtonLeft, topButtonTop + 44.0f);
                this.w0(canvas, this.N3, "st:top", topButtonRect, 22.0f, light ? 0xe6c6d0d9 : 0xe82d3e48, this.l, new x3(this, 17));
                this.C5(canvas, topButtonRect, 22.0f, light ? 0x20000000 : 0x24ffffff, 1.2f);
                this.M1(canvas, "arrow_up_circle_filled_24", topButtonRect.left + 28.0f, topButtonRect.centerY(), 20.0f, this.f);
                this.f8(canvas, "Back to Top", topButtonRect.left + 48.0f, topButtonRect.centerY() + 6.5f, 17.5f, this.f, this.A1, Paint.Align.LEFT, 122.0f);
            }
            float limit = this.i2;
            if (limit > 0.0f) {
                float thumbHeight = Math.max(60.0f, viewHeight * viewHeight / (viewHeight + limit));
                float thumbTop = a.p(this.h2, this.i2, viewHeight - thumbHeight, 84.0f);
                this.z6(canvas, trackLeft, thumbTop, contentRight + 14.0f, thumbTop + thumbHeight, 3.0f, light ? 0x44000000 : 0x55ffffff);
            }
        }
    } else {
        this.f8(canvas, "Your Account", 336.0f, 134.0f, 28.0f, this.f, this.A1, Paint.Align.LEFT, contentWidth);
        RectF profileRect = new RectF(336.0f, 158.0f, contentRight, 282.0f);
        this.z6(canvas, profileRect.left, profileRect.top, profileRect.right, profileRect.bottom, 28.0f, this.e);
        this.r0(canvas, profileRect.left + 64.0f, profileRect.centerY(), 40.0f);
        this.f8(canvas, "@".concat(this.W5()), profileRect.left + 124.0f, profileRect.centerY() - 8.0f, 28.0f, this.f, this.A1, Paint.Align.LEFT, profileRect.width() - 480.0f);
        ArrayList installedApps = new ArrayList();
        Iterator iterator = this.Z0.l.iterator();
        while (iterator.hasNext()) {
            s app = (s) iterator.next();
            if (!app.g && !app.h) {
                installedApps.add(app);
            }
        }
        this.f8(canvas, wishlistCount + " in Wishlist \u00b7 " + installedApps.size() + " Installed", profileRect.left + 124.0f, profileRect.centerY() + 26.0f, 19.0f, this.h, this.z1, Paint.Align.LEFT, profileRect.width() - 480.0f);
        this.R7(canvas, "st:acc_wl", new RectF(profileRect.right - 350.0f, profileRect.centerY() - 25.0f, profileRect.right - 186.0f, profileRect.centerY() + 25.0f), "Wishlist", true, new U2(this, 27));
        this.R7(canvas, "st:acc_prof", new RectF(profileRect.right - 172.0f, profileRect.centerY() - 25.0f, profileRect.right - 20.0f, profileRect.centerY() + 25.0f), "Profile", false, new U2(this, 28));
        this.f8(canvas, "Installed on Headset", 336.0f, 334.0f, 24.0f, this.f, this.A1, Paint.Align.LEFT, contentWidth);
        float listEnd = height - 8.0f;
        RectF listRect = new RectF(328.0f, 354.0f, contentRight + 8.0f, listEnd);
        this.i6(this.N3, "scroll", listRect, null).j = true;
        int listHitStart = a.c(this.i1[this.N3], canvas, listRect);
        float rowTop = 354.0f - this.h2;
        for (int i = 0; i < installedApps.size(); i++) {
            s rowApp = (s) installedApps.get(i);
            float nextRowTop = rowTop + 78.0f;
            if (nextRowTop >= 354.0f && rowTop <= listEnd) {
                RectF rowRect = new RectF(336.0f, rowTop, contentRight, nextRowTop - 10.0f);
                this.w0(canvas, this.N3, a.f("st:inst:", i), rowRect, 24.0f, this.e, this.l, new o3(this, rowApp, 15));
                float rowLeft = rowRect.left;
                this.f0(canvas, new RectF(rowLeft + 10.0f, rowRect.top + 8.0f, rowLeft + 94.0f, rowRect.bottom - 8.0f), rowApp, 16.0f, false);
                this.f8(canvas, rowApp.b, rowRect.left + 112.0f, rowRect.centerY() + 7.0f, 21.0f, this.f, this.A1, Paint.Align.LEFT, rowRect.width() - 240.0f);
                RectF openRect = new RectF(rowRect.right - 114.0f, rowRect.centerY() - 19.0f, rowRect.right - 16.0f, rowRect.centerY() + 19.0f);
                this.z6(canvas, openRect.left, openRect.top, openRect.right, openRect.bottom, 19.0f, this.i);
                this.f8(canvas, "Open", openRect.centerX(), openRect.centerY() + 6.0f, 17.0f, 0xfff0f0f0, this.A1, Paint.Align.CENTER, 0.0f);
            }
            rowTop = nextRowTop;
        }
        canvas.restore();
        this.D0(this.N3, listHitStart, listRect);
        float listLimit = Math.max(0.0f, (float) installedApps.size() * 78.0f - (listEnd - 354.0f));
        this.i2 = listLimit;
        this.h2 = Math.min(this.h2, listLimit);
    }
}
