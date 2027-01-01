// FRAGMENT
// Draws the store panel of the older menus (v1, v17, v44, v50): side bar, filters, search bar, item grid and account page.
// v57 goes to Y2, an open item goes to U2. Suggested name: drawStore. o9 page: 0 Games, 1 Apps, 2 Entertainment, 3 Wishlist, 4 account, 5 Homes, 6 itch.io.
// z9: open item, y9: search text, s9: open filter group (-1 none), t9 u9 v9 w9 x9: filter values, h2: scroll, i2: scroll limit.
public final void S2(Canvas canvas, float width, float height) {
    if (this.x4()) {
        // LEFT OUT: Steam
    } else if (this.u4()) {
        // LEFT OUT: Rift
    } else if (this.q4()) {
        // LEFT OUT: Home 1.0
    } else {
        this.V3.f();
        H5 openItem = this.z9;
        if (openItem == null) {
            if (this.C4()) {
                this.Y2(canvas, width, height);
            } else {
                boolean showFilters = this.z9 == null && this.o9 != 4;
                canvas.save();
                canvas.clipRect(0.0f, 0.0f, 326.0f, height);
                this.z6(canvas, 0.0f, 0.0f, 366.0f, height + 40.0f, 24.0f, this.d);
                canvas.restore();
                this.f8(canvas, "Store", 42.0f, 86.0f, 36.0f, this.f, this.A1, Paint.Align.LEFT, 266.0f);
                int wishlistCount = this.V3.K();
                String[] navNames = new String[]{"Games", "Apps", "Entertainment", "Homes", "itch.io", "Wishlist"};
                int[] navPages = new int[]{0, 1, 2, 5, 6, 3};
                for (int i = 0; i < 6; i++) {
                    int page = navPages[i];
                    int navOffset = i * 64;
                    RectF navRect = new RectF(10.0f, (float) (navOffset + 126), 316.0f, (float) (navOffset + 180));
                    boolean navActive = this.o9 == page && this.z9 == null && this.y9.isEmpty();
                    this.w0(canvas, this.N3, a.f("st:nav:", i), navRect, 4.0f, navActive ? 0xff1d6df3 : 0, navActive ? 0x1fffffff : this.l, new R2(this, page, 5));
                    this.f8(canvas, page != 3 || wishlistCount <= 0 ? navNames[i] : navNames[i] + " (" + wishlistCount + ")", 42.0f, navRect.centerY() + 8.0f, 22.0f, navActive ? 0xfff0f0f0 : this.h, navActive ? this.A1 : this.z1, Paint.Align.LEFT, 266.0f);
                }
                RectF realStoreRect = new RectF(10.0f, height - 140.0f, 316.0f, height - 84.0f);
                this.w0(canvas, this.N3, "st:nav:real", realStoreRect, 4.0f, this.e, this.l, new U2(this, 29));
                this.M1(canvas, "store_filled_24", 46.0f, realStoreRect.centerY(), 24.0f, this.f);
                this.f8(canvas, "Meta Quest Store", 76.0f, realStoreRect.centerY() + 7.0f, 19.5f, this.f, this.A1, Paint.Align.LEFT, 234.0f);
                RectF accountRect = new RectF(10.0f, height - 76.0f, 316.0f, height - 18.0f);
                boolean accountActive = this.o9 == 4 && this.z9 == null;
                this.w0(canvas, this.N3, "st:nav:acc", accountRect, 4.0f, accountActive ? 0xff1d6df3 : 0, accountActive ? 0x1fffffff : this.l, new c3(this, 0));
                this.r0(canvas, 50.0f, accountRect.centerY(), 17.0f);
                this.f8(canvas, "Your Account", 80.0f, accountRect.centerY() + 7.0f, 20.0f, accountActive ? 0xfff0f0f0 : this.f, accountActive ? this.A1 : this.z1, Paint.Align.LEFT, 230.0f);
                float filterLeft = width - 342.0f;
                if (showFilters) {
                    this.w1.setColor(this.k);
                    canvas.drawRect(filterLeft, 26.0f, filterLeft + 1.5f, height - 26.0f, this.w1);
                    int openGroup = this.s9;
                    if (openGroup >= 0) {
                        String[] options = new String[][]{I5.F, I5.G, I5.H, I5.I, I5.J}[openGroup];
                        int chosen = new int[]{this.t9, this.u9, this.v9, this.w9, this.x9}[openGroup];
                        float optionLeft = filterLeft + 18.0f;
                        RectF filterBackRect = new RectF(optionLeft, 52.0f, filterLeft + 66.0f, 98.0f);
                        this.w0(canvas, this.N3, "st:fback", filterBackRect, 4.0f, 0, this.l, new c3(this, 2));
                        this.M1(canvas, "arrow_left_filled_24", filterBackRect.centerX(), filterBackRect.centerY(), 26.0f, this.f);
                        this.f8(canvas, I5.E[this.s9], filterBackRect.right + 8.0f, 84.0f, 26.0f, this.f, this.A1, Paint.Align.LEFT, 246.0f);
                        float listBottom = height - 16.0f;
                        for (int i = 0; i < options.length; i++) {
                            float optionTop = (float) i * 56.0f + 122.0f;
                            float optionBottom = optionTop + 56.0f;
                            if (!(optionBottom <= listBottom + 10.0f)) {
                                break;
                            }
                            RectF optionRect = new RectF(optionLeft, optionTop, width - 18.0f, optionBottom - 6.0f);
                            boolean optionActive = i == chosen;
                            this.w0(canvas, this.N3, a.f("st:fopt:", i), optionRect, 4.0f, optionActive ? 0xff1d6df3 : 0, optionActive ? 0x1fffffff : this.l, new R2(this, i, 7));
                            this.f8(canvas, options[i], optionRect.left + 16.0f, optionRect.centerY() + 7.0f, 19.0f, optionActive ? 0xfff0f0f0 : this.f, optionActive ? this.A1 : this.z1, Paint.Align.LEFT, optionRect.width() - 48.0f);
                            if (optionActive) {
                                this.M1(canvas, "check_circle_filled_24", optionRect.right - 22.0f, optionRect.centerY(), 20.0f, 0xfff0f0f0);
                            }
                        }
                    } else {
                        this.f8(canvas, "Filter by", filterLeft + 34.0f, 86.0f, 32.0f, this.f, this.A1, Paint.Align.LEFT, 222.0f);
                        if (this.H7()) {
                            RectF resetRect = new RectF(width - 108.0f, 56.0f, width - 26.0f, 94.0f);
                            this.w0(canvas, this.N3, "st:freset", resetRect, 4.0f, this.e, this.l, new c3(this, 1));
                            this.f8(canvas, "Reset", resetRect.centerX(), resetRect.centerY() + 6.0f, 17.0f, this.j, this.A1, Paint.Align.CENTER, 0.0f);
                        }
                        int[] filterValues = new int[]{this.t9, this.u9, this.v9, this.w9, this.x9};
                        String[][] filterOptions = new String[][]{I5.F, I5.G, I5.H, I5.I, I5.J};
                        for (int i = 0; i < 5; i++) {
                            float groupTop = (float) (i * 72 + 126);
                            RectF groupRect = new RectF(filterLeft + 18.0f, groupTop, width - 18.0f, groupTop + 62.0f);
                            this.w0(canvas, this.N3, a.f("st:fg:", i), groupRect, 4.0f, 0, this.l, new R2(this, i, 6));
                            boolean groupSet = filterValues[i] > 0;
                            float groupY = groupRect.centerY();
                            this.f8(canvas, I5.E[i], groupRect.left + 16.0f, groupSet ? groupY - 2.0f : groupY + 7.0f, 21.0f, this.f, this.z1, Paint.Align.LEFT, groupRect.width() - 56.0f);
                            if (groupSet) {
                                this.f8(canvas, filterOptions[i][filterValues[i]], groupRect.left + 16.0f, groupRect.centerY() + 22.0f, 16.0f, this.j, this.A1, Paint.Align.LEFT, groupRect.width() - 56.0f);
                            }
                            if (this.G7("chevron_right.png") == null) {
                                this.M1(canvas, "chevron_right_filled_24", groupRect.right - 22.0f, groupRect.centerY(), 19.0f, this.h);
                            } else {
                                this.T2(canvas, "chevron_right.png", groupRect.right - 22.0f, groupRect.centerY(), 17.0f);
                            }
                        }
                    }
                }
                float contentRight = showFilters ? filterLeft - 34.0f : width - 40.0f;
                boolean canGoBack = this.z9 != null || !this.y9.isEmpty() || this.o9 == 4;
                RectF backRect = new RectF(358.0f, 22.0f, 408.0f, 72.0f);
                this.w0(canvas, this.N3, "st:back", backRect, 4.0f, 0, canGoBack ? this.l : 0, canGoBack ? new c3(this, 3) : null);
                this.M1(canvas, "arrow_left_filled_24", backRect.centerX(), backRect.centerY(), 26.0f, canGoBack ? this.f : this.h);
                float contentWidth = contentRight - 364.0f;
                float searchWidth = Math.min(480.0f, contentWidth - 140.0f);
                float edgeSum = 364.0f + contentRight;
                float searchLeft = (edgeSum - searchWidth) / 2.0f;
                RectF searchRect = new RectF(searchLeft, 25.0f, searchLeft + searchWidth, 69.0f);
                this.w0(canvas, this.N3, "st:search", searchRect, 22.0f, this.e, this.l, new c3(this, 4));
                this.M1(canvas, "search_filled_24", searchRect.left + 24.0f, searchRect.centerY(), 21.0f, this.h);
                boolean typing = this.D3 && this.s2.equals("store_search");
                this.f8(canvas, typing ? String.valueOf(this.L3).concat("|") : this.y9.isEmpty() ? (this.W6 && "store".equals(this.X6) ? "Listening\u2026" : this.o9 == 6 ? "Search itch.io Games\u2026" : "Search for Games, Genres and More") : this.y9, searchRect.left + 48.0f, searchRect.centerY() + 7.0f, 18.0f, typing || !this.y9.isEmpty() ? this.f : this.W6 ? this.j : this.h, this.z1, Paint.Align.LEFT, searchWidth - (float) (this.y9.isEmpty() ? 92 : 132));
                if (!this.y9.isEmpty()) {
                    float searchRight = searchRect.right;
                    RectF clearRect = new RectF(searchRight - 88.0f, searchRect.top + 3.0f, searchRight - 48.0f, searchRect.bottom - 3.0f);
                    this.w0(canvas, this.N3, "st:sclr", clearRect, 20.0f, 0, this.l, new c3(this, 5));
                    this.M1(canvas, "close_filled_24", clearRect.centerX(), clearRect.centerY(), 19.0f, this.h);
                }
                float searchRight = searchRect.right;
                RectF voiceRect = new RectF(searchRight - 44.0f, searchRect.top + 2.0f, searchRight - 4.0f, searchRect.bottom - 2.0f);
                this.w0(canvas, this.N3, "st:voice", voiceRect, 20.0f, this.W6 ? this.i : 0, this.l, new U2(this, 25));
                this.M1(canvas, "microphone_on_filled_24", voiceRect.centerX(), voiceRect.centerY(), 20.0f, this.W6 ? 0xfff0f0f0 : this.f);
                RectF refreshRect = new RectF(contentRight - 44.0f, 24.0f, contentRight, 70.0f);
                this.w0(canvas, this.N3, "st:refresh", refreshRect, 4.0f, 0, this.l, new U2(this, 26));
                this.M1(canvas, "refresh_circle_filled_24", refreshRect.centerX(), refreshRect.centerY(), 24.0f, this.h);
                H5 item = this.z9;
                if (item == null) {
                    if (this.o9 != 4) {
                        String title;
                        if (this.y9.isEmpty()) {
                            int titlePage = this.o9;
                            title = titlePage == 3 ? "Your Wishlist" : titlePage == 5 ? "Homes" : titlePage == 6 ? "itch.io" : titlePage == 1 ? "Apps" : titlePage == 2 ? "Entertainment" : "Games";
                        } else {
                            title = a.i("Results for \"", this.y9, "\"");
                        }
                        this.f8(canvas, title, 364.0f, 128.0f, 28.0f, this.f, this.A1, Paint.Align.LEFT, contentWidth);
                        ArrayList items = this.V3.m(this.o9, this.y9, this.t9, this.u9, this.v9, this.w9, this.x9);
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
                            this.f8(canvas, emptyText, edgeSum / 2.0f, (156.0f + gridBottom) / 2.0f, 22.0f, this.h, this.z1, Paint.Align.CENTER, contentWidth - 40.0f);
                        } else {
                            float cardWidth = (contentWidth - (float) 2 * 18.0f) / (float) 3;
                            float imageHeight = 9.0f * cardWidth / 16.0f;
                            float rowHeight = imageHeight + 62.0f + 26.0f;
                            float viewHeight = gridBottom - 156.0f;
                            float scrollLimit = Math.max(0.0f, (float) ((items.size() + 2) / 3) * rowHeight - 26.0f - viewHeight + 18.0f);
                            this.i2 = scrollLimit;
                            this.h2 = Math.min(this.h2, scrollLimit);
                            RectF gridRect = new RectF(356.0f, 150.0f, contentRight + 8.0f, gridBottom);
                            this.i6(this.N3, "scroll", gridRect, null).j = true;
                            int hitStart = a.c(this.i1[this.N3], canvas, gridRect);
                            for (int i = 0; i < items.size(); i++) {
                                H5 gridItem = (H5) items.get(i);
                                float cardLeft = a.l(cardWidth, 18.0f, (float) (i % 3), 364.0f);
                                float cardTop = (float) (i / 3) * rowHeight + 156.0f - this.h2;
                                if (!(cardTop + rowHeight < 150.0f) && !(cardTop > gridBottom)) {
                                    float cardRight = cardLeft + cardWidth;
                                    RectF imageRect = new RectF(cardLeft, cardTop, cardRight, cardTop + imageHeight);
                                    String itemHitId = a.m("st:item:", gridItem.a);
                                    boolean hovered = this.a4(itemHitId);
                                    Bitmap cover = this.V3.l(gridItem);
                                    if (cover == null) {
                                        this.z6(canvas, imageRect.left, imageRect.top, imageRect.right, imageRect.bottom, 7.0f, this.e);
                                        this.T2(canvas, "store_48.png", imageRect.centerX(), imageRect.centerY(), 46.0f);
                                    } else {
                                        this.t1(canvas, imageRect, cover, 7.0f);
                                    }
                                    if (gridItem.y) {
                                        float imageBottom = imageRect.bottom;
                                        this.z6(canvas, imageRect.left, imageBottom - 10.0f, imageRect.right, imageBottom, 2.0f, 0xcc000000);
                                        float imageLeft = imageRect.left;
                                        this.z6(canvas, imageLeft, imageRect.bottom - 10.0f, a.p((float) gridItem.z, 100.0f, imageRect.width(), imageLeft), imageRect.bottom, 2.0f, this.j);
                                    }
                                    if (hovered) {
                                        this.C5(canvas, new RectF(imageRect.left - 3.0f, imageRect.top - 3.0f, imageRect.right + 3.0f, imageRect.bottom + 3.0f), 9.0f, 0xff4a90ff, 3.5f);
                                    }
                                    String packageName = gridItem.c;
                                    boolean installed = packageName != null && !packageName.isEmpty() && this.Z0.l(gridItem.c);
                                    String priceText = gridItem.y ? a.e(gridItem.z, "%") : installed ? "Installed" : gridItem.c();
                                    float priceWidth = Math.max(76.0f, this.X4(priceText, 16.0f, this.A1) + 22.0f);
                                    float priceTop = imageRect.bottom + 14.0f;
                                    RectF priceRect = new RectF(cardRight - priceWidth, priceTop, cardRight, priceTop + 32.0f);
                                    this.z6(canvas, priceRect.left, priceRect.top, priceRect.right, priceRect.bottom, 4.0f, installed || gridItem.y ? 0xff1d6df3 : 0xff3d3f44);
                                    this.f8(canvas, priceText, priceRect.centerX(), priceRect.centerY() + 5.5f, 16.0f, 0xfff0f0f0, this.A1, Paint.Align.CENTER, priceWidth - 10.0f);
                                    float nameWidth = cardWidth - priceWidth - 12.0f;
                                    float nameX = cardLeft + 2.0f;
                                    this.f8(canvas, gridItem.b, nameX, 27.0f + imageRect.bottom, 20.0f, this.f, this.A1, Paint.Align.LEFT, nameWidth);
                                    this.f8(canvas, gridItem.d(), nameX, 51.0f + imageRect.bottom, 15.0f, this.h, this.z1, Paint.Align.LEFT, nameWidth);
                                    this.i6(this.N3, itemHitId, new RectF(cardLeft, cardTop, cardRight, imageRect.bottom + 62.0f), new a3(this, gridItem, 4));
                                }
                            }
                            canvas.restore();
                            this.D0(this.N3, hitStart, gridRect);
                            float limit = this.i2;
                            if (limit > 0.0f) {
                                float thumbHeight = Math.max(60.0f, viewHeight * viewHeight / (viewHeight + limit));
                                float thumbTop = a.p(this.h2, this.i2, viewHeight - thumbHeight, 156.0f);
                                this.z6(canvas, contentRight + 6.0f, thumbTop, contentRight + 13.0f, thumbTop + thumbHeight, 4.0f, 0x80ffffff);
                            }
                        }
                    } else {
                        this.f8(canvas, "Your Account", 364.0f, 152.0f, 28.0f, this.f, this.A1, Paint.Align.LEFT, contentWidth);
                        RectF profileRect = new RectF(364.0f, 178.0f, contentRight, 304.0f);
                        this.z6(canvas, profileRect.left, profileRect.top, profileRect.right, profileRect.bottom, 7.0f, this.e);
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
                        RectF wishlistRect = new RectF(profileRect.right - 350.0f, profileRect.centerY() - 26.0f, profileRect.right - 186.0f, profileRect.centerY() + 26.0f);
                        this.w0(canvas, this.N3, "st:acc_wl", wishlistRect, 4.0f, 0xff1c6cf0, 0xff3a82f6, new U2(this, 27));
                        this.f8(canvas, "Wishlist", wishlistRect.centerX(), wishlistRect.centerY() + 7.0f, 18.0f, 0xfff0f0f0, this.A1, Paint.Align.CENTER, 0.0f);
                        RectF profileButtonRect = new RectF(profileRect.right - 172.0f, profileRect.centerY() - 26.0f, profileRect.right - 20.0f, profileRect.centerY() + 26.0f);
                        this.w0(canvas, this.N3, "st:acc_prof", profileButtonRect, 4.0f, this.c, this.l, new U2(this, 28));
                        this.f8(canvas, "Profile", profileButtonRect.centerX(), profileButtonRect.centerY() + 7.0f, 18.0f, this.f, this.A1, Paint.Align.CENTER, 0.0f);
                        this.f8(canvas, "Installed on Headset", 364.0f, 356.0f, 24.0f, this.f, this.A1, Paint.Align.LEFT, contentWidth);
                        float listEnd = height - 8.0f;
                        RectF listRect = new RectF(356.0f, 376.0f, contentRight + 8.0f, listEnd);
                        this.i6(this.N3, "scroll", listRect, null).j = true;
                        int listHitStart = a.c(this.i1[this.N3], canvas, listRect);
                        float rowTop = 376.0f - this.h2;
                        for (int i = 0; i < installedApps.size(); i++) {
                            s rowApp = (s) installedApps.get(i);
                            float nextRowTop = rowTop + 78.0f;
                            if (nextRowTop >= 376.0f && rowTop <= listEnd) {
                                RectF rowRect = new RectF(364.0f, rowTop, contentRight, nextRowTop - 10.0f);
                                this.w0(canvas, this.N3, a.f("st:inst:", i), rowRect, 4.0f, this.e, this.l, new o3(this, rowApp, 15));
                                float rowLeft = rowRect.left;
                                this.f0(canvas, new RectF(rowLeft + 10.0f, rowRect.top + 8.0f, rowLeft + 94.0f, rowRect.bottom - 8.0f), rowApp, 4.0f, false);
                                this.f8(canvas, rowApp.b, 112.0f + rowRect.left, rowRect.centerY() + 7.0f, 21.0f, this.f, this.A1, Paint.Align.LEFT, rowRect.width() - 240.0f);
                                RectF openRect = new RectF(rowRect.right - 114.0f, rowRect.centerY() - 20.0f, rowRect.right - 16.0f, rowRect.centerY() + 20.0f);
                                this.z6(canvas, openRect.left, openRect.top, openRect.right, openRect.bottom, 4.0f, 0xff1c6cf0);
                                this.f8(canvas, "Open", openRect.centerX(), openRect.centerY() + 6.0f, 17.0f, 0xfff0f0f0, this.A1, Paint.Align.CENTER, 0.0f);
                            }
                            rowTop = nextRowTop;
                        }
                        canvas.restore();
                        this.D0(this.N3, listHitStart, listRect);
                        float listLimit = Math.max(0.0f, (float) installedApps.size() * 78.0f - (listEnd - 376.0f));
                        this.i2 = listLimit;
                        this.h2 = Math.min(this.h2, listLimit);
                    }
                } else {
                    // Older detail page. Cannot normally run: an open item (z9) already went to U2 at the start.
                    this.V3.i(item);
                    float detailBottom = height - 8.0f;
                    float trackLeft = contentRight + 8.0f;
                    RectF detailRect = new RectF(356.0f, 98.0f, trackLeft, detailBottom);
                    this.i6(this.N3, "scroll", detailRect, null).j = true;
                    int detailHitStart = a.c(this.i1[this.N3], canvas, detailRect);
                    float top = 110.0f - this.h2;
                    RectF heroRect = new RectF(364.0f, top, 984.0f, top + 348.75f);
                    Bitmap heroImage = this.V3.l(item);
                    if (heroImage == null) {
                        this.z6(canvas, heroRect.left, heroRect.top, heroRect.right, heroRect.bottom, 7.0f, this.e);
                        this.T2(canvas, "store_48.png", heroRect.centerX(), heroRect.centerY(), 72.0f);
                    } else {
                        this.t1(canvas, heroRect, heroImage, 7.0f);
                    }
                    float infoLeft = heroRect.right + 32.0f;
                    float infoWidth = contentRight - infoLeft;
                    this.f8(canvas, item.b, infoLeft, top + 36.0f, 34.0f, this.f, this.A1, Paint.Align.LEFT, infoWidth);
                    int downloads = item.q;
                    this.f8(canvas, a.h(item.d(), downloads <= 0 ? "" : " \u00b7 ".concat(String.format(Locale.US, "%,d downloads", new Object[]{Integer.valueOf(downloads)}))), infoLeft, top + 72.0f, 19.0f, this.h, this.z1, Paint.Align.LEFT, infoWidth);
                    float starsY = top + 106.0f;
                    float rawRating = item.p;
                    float rating = rawRating > 0.1f ? Math.min(5.0f, rawRating) : 4.5f;
                    for (int i = 0; i < 5; i++) {
                        float star = (float) i;
                        this.T2(canvas, rating >= 0.8f + star ? "star_gold.png" : rating >= star + 0.3f ? "star_half.png" : "star_dim.png", infoLeft + 11.0f + (float) (i * 24), starsY, 20.0f);
                    }
                    this.T2(canvas, "comfort_green.png", infoLeft + 152.0f, starsY, 22.0f);
                    String comfort = item.k;
                    this.f8(canvas, comfort == null ? "Comfortable" : comfort, infoLeft + 170.0f, starsY + 7.0f, 17.0f, this.h, this.A1, Paint.Align.LEFT, infoWidth - 172.0f);
                    String itemPackage = item.c;
                    boolean itemInstalled = itemPackage != null && !itemPackage.isEmpty() && this.Z0.l(item.c);
                    boolean wishlisted = this.V3.r(item.a);
                    float buyTop = top + 148.0f;
                    float buyBottom = buyTop + 56.0f;
                    RectF buyRect = new RectF(infoLeft, buyTop, infoLeft + Math.max(220.0f, infoWidth - 216.0f - 14.0f), buyBottom);
                    if (item.y) {
                        this.z6(canvas, buyRect.left, buyRect.top, buyRect.right, buyRect.bottom, 4.0f, this.e);
                        float buyLeft = buyRect.left;
                        this.z6(canvas, buyLeft, buyRect.top, buyLeft + Math.max(8.0f, (float) item.z / 100.0f * buyRect.width()), buyRect.bottom, 4.0f, 0xff1c6cf0);
                        this.i6(this.N3, "st:buy", buyRect, new a3(this, item, 0));
                        this.f8(canvas, item.A == null ? a.g("Downloading\u2026 ", item.z, "%") : item.A, buyRect.centerX(), buyRect.centerY() + 8.0f, 21.0f, 0xfff0f0f0, this.A1, Paint.Align.CENTER, buyRect.width() - 20.0f);
                    } else {
                        this.w0(canvas, this.N3, "st:buy", buyRect, 4.0f, 0xff1c6cf0, 0xff3a82f6, new a3(this, item, 1));
                        this.f8(canvas, itemInstalled ? "Open" : "Install", buyRect.centerX(), buyRect.centerY() + 8.0f, 22.0f, 0xfff0f0f0, this.A1, Paint.Align.CENTER, buyRect.width() - 20.0f);
                    }
                    float infoRight = infoLeft + infoWidth;
                    RectF wishRect = new RectF(buyRect.right + 14.0f, buyTop, infoRight, buyBottom);
                    this.w0(canvas, this.N3, "st:wl", wishRect, 4.0f, wishlisted ? this.i : this.e, this.l, new a3(this, item, 2));
                    this.M1(canvas, "star_full_filled_24", wishRect.left + 26.0f, wishRect.centerY(), 22.0f, wishlisted ? 0xfff2bf00 : this.f);
                    this.f8(canvas, wishlisted ? "Wishlisted" : "Add to Wishlist", 46.0f + wishRect.left, wishRect.centerY() + 7.0f, 18.0f, wishlisted ? 0xfff0f0f0 : this.f, this.A1, Paint.Align.LEFT, wishRect.width() - 54.0f);
                    RectF webRect = new RectF(infoLeft, buyBottom + 12.0f, infoRight, buyBottom + 62.0f);
                    this.w0(canvas, this.N3, "st:web", webRect, 4.0f, this.e, this.l, new a3(this, item, 3));
                    this.M1(canvas, "open_tab_filled_24", webRect.left + 26.0f, webRect.centerY(), 20.0f, this.f);
                    this.f8(canvas, "View Listing Page", webRect.centerX() + 10.0f, webRect.centerY() + 7.0f, 19.0f, this.f, this.A1, Paint.Align.CENTER, webRect.width() - 60.0f);
                    if (item.A != null && !item.y) {
                        this.f8(canvas, item.A, infoLeft, webRect.bottom + 30.0f, 17.0f, this.j, this.A1, Paint.Align.LEFT, infoWidth);
                    }
                    float dividerY = Math.max(heroRect.bottom, webRect.bottom) + 34.0f;
                    this.w1.setColor(this.k);
                    canvas.drawRect(364.0f, dividerY, contentRight, dividerY + 1.5f, this.w1);
                    float aboutY = dividerY + 30.0f;
                    this.f8(canvas, "About", 364.0f, aboutY, 25.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
                    String description = item.f;
                    float detailsDividerY = this.w8(canvas, description == null || description.isEmpty() ? "Loading description\u2026" : item.f, 364.0f, aboutY + 36.0f, contentWidth, this.h, 30.0f) + 18.0f;
                    this.w1.setColor(this.k);
                    canvas.drawRect(364.0f, detailsDividerY, contentRight, detailsDividerY + 1.5f, this.w1);
                    float detailsY = detailsDividerY + 32.0f;
                    this.f8(canvas, "Additional Details", 364.0f, detailsY, 25.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
                    float tableTop = detailsY + 28.0f;
                    String version = item.n;
                    String versionText = version == null || version.isEmpty() ? "Latest" : item.n;
                    String releaseDate = item.g;
                    String releaseText = releaseDate == null || releaseDate.isEmpty() ? "Available Now" : item.g;
                    String playMode = item.a();
                    String playerModes = item.b();
                    String detailPackage = item.c;
                    String[][] details = new String[][]{new String[]{"Version", versionText}, new String[]{"Release Date", releaseText}, new String[]{"Play Mode", playMode}, new String[]{"Supported Player Modes", playerModes}, new String[]{"Package", detailPackage == null || detailPackage.isEmpty() ? "Loading\u2026" : item.c}, new String[]{"Category", item.d()}};
                    float cellWidth = (contentWidth - 20.0f) / 2.0f;
                    for (int i = 0; i < 6; i++) {
                        float cellLeft = a.l(cellWidth, 20.0f, (float) (i % 2), 364.0f);
                        float cellTop = tableTop + (float) (i / 2 * 74);
                        this.z6(canvas, cellLeft, cellTop, cellLeft + cellWidth, cellTop + 62.0f, 4.0f, this.e);
                        float cellTextX = cellLeft + 18.0f;
                        float cellTextWidth = cellWidth - 36.0f;
                        this.f8(canvas, details[i][0], cellTextX, cellTop + 24.0f, 15.0f, this.h, this.z1, Paint.Align.LEFT, cellTextWidth);
                        this.f8(canvas, details[i][1], cellTextX, cellTop + 48.0f, 18.0f, this.f, this.A1, Paint.Align.LEFT, cellTextWidth);
                    }
                    canvas.restore();
                    this.D0(this.N3, detailHitStart, detailRect);
                    float detailLimit = Math.max(0.0f, tableTop + (float) 242 + this.h2 - detailBottom + 20.0f);
                    this.i2 = detailLimit;
                    this.h2 = Math.min(this.h2, detailLimit);
                    float detailScrollMax = this.i2;
                    if (detailScrollMax > 0.0f) {
                        float detailViewHeight = detailBottom - 98.0f;
                        float detailThumbHeight = Math.max(60.0f, detailViewHeight * detailViewHeight / (detailScrollMax + detailViewHeight));
                        float detailThumbTop = a.p(this.h2, this.i2, detailViewHeight - detailThumbHeight, 98.0f);
                        this.z6(canvas, trackLeft, detailThumbTop, contentRight + 15.0f, detailThumbTop + detailThumbHeight, 4.0f, 0x80ffffff);
                    }
                }
            }
        } else {
            this.U2(canvas, width, height, openItem);
        }
    }
}
