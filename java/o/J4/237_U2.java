// FRAGMENT
// Draws the detail page of a store item: tabs left, gallery or text in the middle, price bar below, facts right. v57 has round shapes, the older menus square ones.
// It also draws a 1280 x 720 picture of the item for the native 3D hero (nativeSetStoreHero) when item or cover change. Suggested name: drawStoreDetail.
// p9 tab: 0 Gallery, 1 Overview, 2 More Info, 3 Reviews, 4 Add-ons. q9: gallery index, r9: three-dot menu open, h2 scroll, i2 limit.
public final void U2(Canvas canvas, float width, float height, H5 item) {
    this.V3.i(item);
    Bitmap cover = this.V3.l(item);
    if (item != null) {
        String heroKey = item.a + ":" + (cover == null || cover.isRecycled() ? 0 : System.identityHashCode(cover));
        if (!heroKey.equals(this.E9)) {
            this.E9 = heroKey;
            if (this.B9 == null || this.B9.isRecycled()) {
                this.B9 = Bitmap.createBitmap(1280, 720, Bitmap.Config.ARGB_8888);
                this.C9 = new Canvas(this.B9);
                this.D9 = new int[921600];
            }
            Canvas heroCanvas = this.C9;
            heroCanvas.drawColor(0, PorterDuff.Mode.CLEAR);
            heroCanvas.save();
            Path heroClip = new Path();
            heroClip.addRoundRect(new RectF(0.0f, 0.0f, 1280.0f, 720.0f), 28.0f, 28.0f, Path.Direction.CW);
            heroCanvas.clipPath(heroClip);
            Paint heroPaint = this.w1;
            if (cover == null || cover.isRecycled()) {
                heroPaint.setColor(0xff181c24);
                heroCanvas.drawRect(0.0f, 0.0f, 1280.0f, 720.0f, heroPaint);
            } else {
                this.t1(heroCanvas, new RectF(0.0f, 0.0f, 1280.0f, 720.0f), cover, 0.0f);
                heroPaint.setColor(-1);
                heroPaint.setShader(new LinearGradient(0.0f, 0.0f, 0.0f, 175.0f, 0x88000000, 0, Shader.TileMode.CLAMP));
                heroCanvas.drawRect(0.0f, 0.0f, 1280.0f, 175.0f, heroPaint);
                heroPaint.setShader(null);
            }
            String heroTitle = item.b.toUpperCase(Locale.ROOT);
            this.f8(heroCanvas, heroTitle, 642.0f, 86.0f, 54.0f, 0xbb000000, this.A1, Paint.Align.CENTER, 921.60004f);
            this.f8(heroCanvas, heroTitle, 640.0f, 83.0f, 54.0f, -1, this.A1, Paint.Align.CENTER, 921.60004f);
            heroCanvas.restore();
            Bitmap heroBitmap = this.B9;
            heroBitmap.copyPixelsToBuffer(IntBuffer.wrap(this.D9));
            MainActivity.nativeSetStoreHero(this.D9, 1280, 720);
        }
    }
    boolean isV57 = this.C4();
    boolean light = this.a1.getInt("theme", 0) == 1;
    float sideWidth = isV57 ? 304.0f : 326.0f;
    float infoWidth = isV57 ? 316.0f : 342.0f;
    float infoLeft = width - infoWidth;
    float cardRadius = isV57 ? 24.0f : 4.0f;
    float tabRadius = isV57 ? 27.0f : 4.0f;
    int tabColor = isV57 ? (light ? 0xffbac6d0 : 0xff2e3e48) : 0xff1d6df3;
    int tabTextColor = isV57 ? this.f : 0xfff0f0f0;
    int buyColor = isV57 ? this.i : 0xff1d6df3;
    canvas.save();
    canvas.clipRect(0.0f, 0.0f, sideWidth, height);
    this.z6(canvas, 0.0f, 0.0f, sideWidth + 40.0f, height + 40.0f, (float) (isV57 ? 0 : 12) * 2.0f, this.d);
    canvas.restore();
    String name = item.b;
    String[] tabNames = new String[]{"Gallery", "Overview", "More Info", "Reviews", "Add-ons"};
    float tabsTop = Math.max(126.0f, this.v8(canvas, isV57 ? name : name.toUpperCase(Locale.ROOT), 30.0f, 62.0f, sideWidth - 52.0f, 26.0f, this.f, 32.0f) + 24.0f);
    for (int i = 0; i < 5; i++) {
        float tabTop = tabsTop + (float) (i * 64);
        RectF tabRect = new RectF(isV57 ? 16.0f : 10.0f, tabTop, sideWidth - (float) (isV57 ? 16 : 10), tabTop + 54.0f);
        boolean tabActive = this.p9 == i;
        this.w0(canvas, this.N3, a.f("st:dt:", i), tabRect, tabRadius, tabActive ? tabColor : 0, tabActive ? 0x1fffffff : this.l, new F3(this, i, 11));
        this.f8(canvas, tabNames[i], isV57 ? 38.0f : 42.0f, tabRect.centerY() + 8.0f, 22.0f, tabActive ? tabTextColor : this.h, tabActive ? this.A1 : this.z1, Paint.Align.LEFT, sideWidth - 60.0f);
    }
    float barTop = height - 124.0f;
    RectF mediaRect = isV57 ? new RectF(sideWidth + 22.0f, 18.0f, infoLeft - 22.0f, barTop - 16.0f) : new RectF(sideWidth, 0.0f, infoLeft, barTop);
    float mediaRadius = isV57 ? 28.0f : 0.0f;
    if (this.p9 != 0) {
        RectF scrollRect = new RectF(sideWidth + 32.0f, 76.0f, infoLeft - 32.0f, barTop - 14.0f);
        this.i6(this.N3, "scroll", scrollRect, null).j = true;
        int hitStart = a.c(this.i1[this.N3], canvas, scrollRect);
        float y = scrollRect.top + 8.0f - this.h2;
        float left = scrollRect.left;
        float right = scrollRect.right;
        float textBottom;
        if (this.p9 != 1) {
            float cardTop;
            float cardHeight;
            if (this.p9 != 2) {
                String noteText;
                float noteCardTop;
                float noteWidth;
                Paint.Align noteAlign;
                float noteX;
                if (this.p9 != 3) {
                    this.f8(canvas, "Add-ons", left, y + 24.0f, 26.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
                    float addonsTop = y + 54.0f;
                    this.z6(canvas, left, addonsTop, right, addonsTop + 96.0f, cardRadius, this.e);
                    float addonsX = left + 20.0f;
                    float addonsWidth = right - left - 40.0f;
                    this.f8(canvas, "No additional add-ons required", addonsX, addonsTop + 36.0f, 20.0f, this.f, this.A1, Paint.Align.LEFT, addonsWidth);
                    noteCardTop = addonsTop;
                    noteText = "All core content is included in this download.";
                    noteX = addonsX;
                    noteAlign = Paint.Align.LEFT;
                    noteWidth = addonsWidth;
                } else {
                    this.f8(canvas, "Reviews", left, y + 24.0f, 26.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
                    float reviewsTop = y + 54.0f;
                    float rawRating = item.p;
                    float rating = rawRating > 0.1f ? Math.min(5.0f, rawRating) : 4.5f;
                    this.f8(canvas, String.format(Locale.US, "%.1f", new Object[]{Float.valueOf(rating)}), left, reviewsTop + 38.0f, 46.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
                    for (int i = 0; i < 5; i++) {
                        float star = (float) i;
                        this.T2(canvas, rating >= 0.8f + star ? "star_gold.png" : rating >= star + 0.3f ? "star_half.png" : "star_dim.png", left + 102.0f + (float) (i * 28), reviewsTop + 20.0f, 24.0f);
                    }
                    float textWidth = right - left;
                    this.f8(canvas, "Rated by Quest & SideQuest players", left + 88.0f, reviewsTop + 48.0f, 17.0f, this.h, this.z1, Paint.Align.LEFT, textWidth - 96.0f);
                    float verifiedTop = reviewsTop + 82.0f;
                    this.z6(canvas, left, verifiedTop, right, verifiedTop + 96.0f, cardRadius, this.e);
                    float verifiedX = left + 20.0f;
                    float verifiedWidth = textWidth - 40.0f;
                    this.f8(canvas, "Verified Store Listing", verifiedX, verifiedTop + 36.0f, 20.0f, this.f, this.A1, Paint.Align.LEFT, verifiedWidth);
                    noteCardTop = verifiedTop;
                    noteText = "Full reviews and ratings are available on the web listing.";
                    noteX = verifiedX;
                    noteAlign = Paint.Align.LEFT;
                    noteWidth = verifiedWidth;
                }
                this.f8(canvas, noteText, noteX, noteCardTop + 68.0f, 17.0f, this.h, this.z1, noteAlign, noteWidth);
                cardTop = noteCardTop;
                cardHeight = 110.0f;
            } else {
                this.f8(canvas, "More Information", left, y + 24.0f, 26.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
                float tableTop = y + 50.0f;
                String version = item.n;
                String versionText = version == null || version.isEmpty() ? "Latest" : item.n;
                String packageName = item.c;
                String packageText = packageName == null || packageName.isEmpty() ? "Loading\u2026" : item.c;
                String category = item.d();
                int downloadCount = item.q;
                String downloadText = downloadCount <= 0 ? "Available" : String.format(Locale.US, "%,d", new Object[]{Integer.valueOf(downloadCount)});
                String playModes = item.a();
                String[][] facts = new String[][]{new String[]{"Version", versionText}, new String[]{"Package", packageText}, new String[]{"Category", category}, new String[]{"Downloads", downloadText}, new String[]{"Play Mode", playModes}, new String[]{"Player Modes", item.b()}};
                float cellWidth = (right - left - 16.0f) / 2.0f;
                for (int i = 0; i < 6; i++) {
                    float cellLeft = a.l(cellWidth, 16.0f, (float) (i % 2), left);
                    float cellTop = tableTop + (float) (i / 2 * 76);
                    this.z6(canvas, cellLeft, cellTop, cellLeft + cellWidth, cellTop + 64.0f, cardRadius, this.e);
                    float cellTextX = cellLeft + 16.0f;
                    float cellTextWidth = cellWidth - 28.0f;
                    this.f8(canvas, facts[i][0], cellTextX, cellTop + 24.0f, 15.0f, this.h, this.z1, Paint.Align.LEFT, cellTextWidth);
                    this.f8(canvas, facts[i][1], cellTextX, cellTop + 49.0f, 19.0f, this.f, this.A1, Paint.Align.LEFT, cellTextWidth);
                }
                cardTop = tableTop;
                cardHeight = (float) 228;
            }
            textBottom = cardTop + cardHeight;
        } else {
            this.f8(canvas, "Overview", left, y + 24.0f, 26.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
            String description = item.f;
            textBottom = this.w8(canvas, description == null || description.isEmpty() ? "Loading description\u2026" : item.f, left, y + 50.0f, right - left, this.f, 29.0f) + 14.0f;
        }
        canvas.restore();
        this.D0(this.N3, hitStart, scrollRect);
        float scrollLimit = Math.max(0.0f, textBottom + this.h2 - scrollRect.bottom + 18.0f);
        this.i2 = scrollLimit;
        this.h2 = Math.min(this.h2, scrollLimit);
    } else {
        ArrayList screenshots = item.D;
        int shotCount;
        synchronized (screenshots) {
            shotCount = item.D.size();
        }
        if (shotCount > 0 && (this.q9 < 0 || this.q9 >= shotCount)) {
            this.q9 = 0;
        }
        Bitmap picture;
        if (shotCount <= 0) {
            picture = cover;
        } else {
            I5 store = this.V3;
            int shotIndex = this.q9;
            store.getClass();
            // Inlined method of I5: screenshot of an item from the cache, else start its download and use the cover.
            ArrayList shotUrls = item.D;
            Object shotUrl = null;
            Bitmap fallback = null;
            boolean outOfRange;
            synchronized (shotUrls) {
                outOfRange = shotIndex < 0 || shotIndex >= item.D.size();
                if (outOfRange) {
                    fallback = store.l(item);
                } else {
                    shotUrl = item.D.get(shotIndex);
                }
            }
            if (outOfRange) {
                picture = fallback;
            } else {
                String shotKey = "ss_" + item.a + "_" + shotIndex;
                G5 imageCache = store.j;
                Bitmap cachedShot;
                synchronized (imageCache) {
                    cachedShot = (Bitmap) store.j.get(shotKey);
                }
                if (cachedShot != null && !cachedShot.isRecycled()) {
                    picture = cachedShot;
                } else {
                    if (store.k.add(shotKey)) {
                        store.g.submit(new i(store, shotKey, (String) shotUrl, 24));
                    }
                    picture = store.l(item);
                }
            }
        }
        if (picture == null || picture.isRecycled()) {
            this.z6(canvas, mediaRect.left, mediaRect.top, mediaRect.right, mediaRect.bottom, mediaRadius, this.e);
            this.T2(canvas, "store_48.png", mediaRect.centerX(), mediaRect.centerY(), 72.0f);
        } else {
            this.t1(canvas, mediaRect, picture, mediaRadius);
        }
        if (!isV57) {
            this.w1.setColor(-1);
            float shadeTop = barTop - 56.0f;
            this.w1.setShader(new LinearGradient(0.0f, shadeTop, 0.0f, barTop, 0, 0x88000000, Shader.TileMode.CLAMP));
            canvas.drawRect(sideWidth, shadeTop, infoLeft, barTop, this.w1);
            this.w1.setShader(null);
        }
        if (shotCount > 1) {
            RectF prevRect = new RectF(mediaRect.left + 18.0f, mediaRect.centerY() - 26.0f, mediaRect.left + 70.0f, mediaRect.centerY() + 26.0f);
            RectF nextRect = new RectF(mediaRect.right - 70.0f, mediaRect.centerY() - 26.0f, mediaRect.right - 18.0f, mediaRect.centerY() + 26.0f);
            float arrowRadius = isV57 ? 26.0f : cardRadius;
            this.w0(canvas, this.N3, "st:sprev", prevRect, arrowRadius, 0x77000000, 0xaa000000, new F3(this, shotCount, 12));
            this.M1(canvas, "chevron_left_filled_24", prevRect.centerX(), prevRect.centerY(), 24.0f, -1);
            this.w0(canvas, this.N3, "st:snext", nextRect, arrowRadius, 0x77000000, 0xaa000000, new F3(this, shotCount, 13));
            this.M1(canvas, "chevron_right_filled_24", nextRect.centerX(), nextRect.centerY(), 24.0f, -1);
            float dotsX = mediaRect.centerX() - (float) shotCount * 16.0f / 2.0f + 8.0f;
            for (int i = 0; i < shotCount; i++) {
                this.w1.setColor(i == this.q9 ? -1 : 0x66ffffff);
                canvas.drawCircle((float) i * 16.0f + dotsX, mediaRect.bottom - 18.0f, i == this.q9 ? 4.8f : 3.5f, this.w1);
            }
        }
    }
    float mediaLeft = mediaRect.left;
    float mediaTop = mediaRect.top;
    RectF backRect = new RectF(mediaLeft + 14.0f, mediaTop + 14.0f, mediaLeft + 64.0f, mediaTop + 64.0f);
    this.w0(canvas, this.N3, "st:dback", backRect, isV57 ? 25.0f : cardRadius, this.p9 == 0 ? 0x66000000 : 0, this.l, new M3(this, 3));
    this.M1(canvas, isV57 ? "arrow_left_filled_16" : "arrow_left_filled_24", backRect.centerX(), backRect.centerY(), 26.0f, this.p9 == 0 ? -1 : this.f);
    this.w1.setColor(this.a);
    canvas.drawRect(sideWidth, barTop, infoLeft, height, this.w1);
    if (!isV57) {
        this.w1.setColor(this.k);
        canvas.drawRect(sideWidth, barTop, infoLeft, barTop + 1.5f, this.w1);
    }
    float barLeft = sideWidth + 26.0f;
    float barRight = infoLeft - 26.0f;
    float barRating = item.p;
    this.f8(canvas, String.format(Locale.US, "%.1f \u2605   %s", new Object[]{Float.valueOf(barRating > 0.1f ? Math.min(5.0f, barRating) : 4.5f), item.C.isEmpty() ? item.j : a.n(item.j, " \u00b7 ", TextUtils.join(", ", item.C))}), barLeft, barTop + 44.0f, 19.0f, this.f, this.A1, Paint.Align.LEFT, barRight - barLeft - 370.0f);
    float policyBottom = barTop + 98.0f;
    this.w0(canvas, this.N3, "st:pol", new RectF(barLeft, barTop + 62.0f, barLeft + 330.0f, policyBottom), isV57 ? 18.0f : cardRadius, 0, this.l, new a3(this, item, 3));
    this.f8(canvas, "\u2304  Privacy Policy  |  Terms of Service", barLeft + 2.0f, barTop + 86.0f, 16.0f, this.h, this.z1, Paint.Align.LEFT, 326.0f);
    String itemPackage = item.c;
    boolean installed = itemPackage != null && !itemPackage.isEmpty() && this.Z0.l(item.c);
    boolean wishlisted = this.V3.r(item.a);
    float buttonTop = barTop + 20.0f;
    float buttonRadius = isV57 ? 25.0f : cardRadius;
    float buttonBottom = buttonTop + 50.0f;
    RectF moreRect = new RectF(barRight - 50.0f, buttonTop, barRight, buttonBottom);
    this.w0(canvas, this.N3, "st:dmore", moreRect, buttonRadius, this.e, this.l, new M3(this, 4));
    this.M1(canvas, "more_vertical_filled_24", moreRect.centerX(), moreRect.centerY(), 24.0f, this.f);
    float wishRight = moreRect.left - 10.0f;
    RectF wishRect = new RectF(wishRight - 50.0f, buttonTop, wishRight, buttonBottom);
    this.w0(canvas, this.N3, "st:wl", wishRect, buttonRadius, this.e, this.l, new a3(this, item, 2));
    float heartX = wishRect.centerX();
    float heartY = wishRect.centerY();
    int heartColor = wishlisted ? 0xffe53935 : 0xffe57373;
    Path heart = new Path();
    float heartBottom = 8.58f + heartY;
    heart.moveTo(heartX, heartBottom);
    float heartSideY = 0.88f + heartY;
    float heartTopY = heartY - 9.35f;
    heart.cubicTo(heartX - 12.65f, heartSideY, heartX - 11.549999f, heartTopY, heartX, heartY - 2.75f);
    heart.cubicTo(heartX + 11.549999f, heartTopY, heartX + 12.65f, heartSideY, heartX, heartBottom);
    heart.close();
    Paint heartPaint = this.w1;
    heartPaint.setShader(null);
    heartPaint.setColor(heartColor);
    if (wishlisted) {
        heartPaint.setStyle(Paint.Style.FILL);
        canvas.drawPath(heart, heartPaint);
    } else {
        heartPaint.setStyle(Paint.Style.STROKE);
        heartPaint.setStrokeWidth(2.4f);
        canvas.drawPath(heart, heartPaint);
        heartPaint.setStyle(Paint.Style.FILL);
    }
    float buyRight = wishRect.left - 10.0f;
    RectF buyRect = new RectF(buyRight - 230.0f, buttonTop, buyRight, buttonBottom);
    float buyTextX;
    int buyTextColor;
    float buyTextY;
    String buyText;
    if (item.y) {
        this.z6(canvas, buyRect.left, buyRect.top, buyRect.right, buyRect.bottom, buttonRadius, this.e);
        float buyLeft = buyRect.left;
        this.z6(canvas, buyLeft, buyRect.top, buyLeft + Math.max(8.0f, (float) item.z / 100.0f * buyRect.width()), buyRect.bottom, buttonRadius, buyColor);
        this.i6(this.N3, "st:buy", buyRect, new a3(this, item, 0));
        buyTextY = buyRect.centerY() + 7.0f;
        buyText = a.e(item.z, "%");
        buyTextX = buyRect.centerX();
        buyTextColor = -1;
    } else {
        this.w0(canvas, this.N3, "st:buy", buyRect, buttonRadius, buyColor, 0xff1a78ec, new a3(this, item, 1));
        buyTextY = buyRect.centerY() + 7.0f;
        buyText = installed ? "Open" : item.o > 0.001 ? item.c() : "Install";
        buyTextX = buyRect.centerX();
        buyTextColor = 0xfff0f0f0;
    }
    Typeface buyFont = this.A1;
    Paint.Align buyAlign = Paint.Align.CENTER;
    float buyTextWidth = buyRect.width() - 14.0f;
    this.f8(canvas, buyText, buyTextX, buyTextY, 20.0f, buyTextColor, buyFont, buyAlign, buyTextWidth);
    this.f8(canvas, item.A == null ? (item.w ? "Free \u00b7 Direct Quest Install" : "In-App Purchases Available") : item.A, barRight, policyBottom, 15.0f, this.h, this.z1, Paint.Align.RIGHT, 360.0f);
    if (isV57) {
        this.w1.setColor(light ? 0xffd0d9e1 : 0xff17242c);
        canvas.drawRect(infoLeft, 0.0f, width, height, this.w1);
    } else {
        this.w1.setColor(this.k);
        canvas.drawRect(infoLeft, 26.0f, infoLeft + 1.5f, height - 26.0f, this.w1);
    }
    float infoX = infoLeft + 28.0f;
    float infoTextWidth = infoWidth - 52.0f;
    String size = item.h;
    String sizeText;
    if (size == null || size.isEmpty()) {
        int sizeDownloads = item.q;
        sizeText = sizeDownloads <= 0 ? "Quest APK" : String.format(Locale.US, "%,d downloads", new Object[]{Integer.valueOf(sizeDownloads)});
    } else {
        sizeText = item.h;
    }
    String developer = item.d;
    String releaseDate = item.g;
    String[][] infoRows = new String[][]{new String[]{"Developer", developer == null || developer.isEmpty() ? "SideQuest" : item.d}, new String[]{"Release Date", releaseDate == null || releaseDate.isEmpty() ? "Available Now" : item.g}, new String[]{"Download Size", sizeText}, new String[]{"Permissions", "This app may access your profile, audio, and local storage."}, new String[]{"Play Modes", item.a()}};
    int row = 0;
    float rowY = 58.0f;
    float ageY;
    while (true) {
        if (row >= 5) {
            ageY = rowY;
            break;
        }
        String[] infoRow = infoRows[row];
        this.f8(canvas, infoRow[0], infoX, rowY, 17.0f, this.f, this.A1, Paint.Align.LEFT, infoTextWidth);
        float nextRowY = this.v8(canvas, infoRow[1], infoX, rowY + 24.0f, infoTextWidth, 16.5f, this.h, 23.0f) + 18.0f;
        if (nextRowY > height - 120.0f) {
            ageY = nextRowY;
            break;
        }
        row = row + 1;
        rowY = nextRowY;
    }
    if (ageY + 60.0f < height - 16.0f) {
        float ageWidth = infoTextWidth - 64.0f;
        this.f8(canvas, "Age Rating", infoX, ageY, 17.0f, this.f, this.A1, Paint.Align.LEFT, ageWidth);
        this.f8(canvas, "PEGI 12", infoX, ageY + 26.0f, 19.0f, this.f, this.A1, Paint.Align.LEFT, ageWidth);
        String comfort = item.k;
        this.f8(canvas, comfort == null ? "Comfortable" : comfort, infoX, ageY + 50.0f, 15.5f, this.h, this.z1, Paint.Align.LEFT, ageWidth);
        float badgeRight = width - 24.0f;
        RectF badgeRect = new RectF(badgeRight - 48.0f, ageY + 4.0f, badgeRight, 58.0f + ageY);
        this.z6(canvas, badgeRect.left, badgeRect.top, badgeRect.right, badgeRect.bottom, isV57 ? 8.0f : 3.0f, 0xffeab308);
        this.f8(canvas, "12", badgeRect.centerX(), 9.0f + badgeRect.centerY(), 24.0f, 0xff111111, this.A1, Paint.Align.CENTER, 0.0f);
    }
    if (this.r9) {
        this.i6(this.N3, "st:mdismiss", new RectF(0.0f, 0.0f, width, height), new M3(this, 5));
        float menuRight = moreRect.right;
        float menuBottom = moreRect.top;
        RectF menuRect = new RectF(menuRight - 250.0f, menuBottom - 72.0f, menuRight, menuBottom - 8.0f);
        this.z6(canvas, menuRect.left, menuRect.top, menuRect.right, menuRect.bottom, cardRadius, this.o);
        this.C5(canvas, menuRect, cardRadius, this.k, 1.2f);
        RectF webRect = new RectF(menuRect.left + 6.0f, menuRect.top + 6.0f, menuRect.right - 6.0f, menuRect.bottom - 6.0f);
        this.w0(canvas, this.N3, "st:web", webRect, isV57 ? 20.0f : cardRadius, 0, this.l, new a3(this, item, 14));
        this.f8(canvas, "View Listing Page", webRect.centerX(), webRect.centerY() + 7.0f, 18.0f, this.f, this.A1, Paint.Align.CENTER, webRect.width() - 16.0f);
    }
}
