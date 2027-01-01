// FRAGMENT
// Draws the Files / Gallery window: full screen viewer with video player (P3 >= 0), v1 source cards, or the side bar with tool bar and list. v57 goes to J1.
// Suggested name: drawFilesPage. L8 = section (4 = this headset), P8 = grid view, M8/N8 = sort/filter, O8 = open drop-down, Q8 = search text, X8 = viewer list, X3 = video player.
// h2/i2 = scroll position and maximum. S8, U8, V8 open the overlays E1, F1 and G1.
public final void I1(Canvas canvas, float w, float h) {
    if (this.P3 >= 0 && this.X8 != null && this.P3 < this.X8.size()) {
        List items;
        E1 item;
        M1 player;
        Bitmap frame, bitmap;
        float srcW, srcH;
        L102: {
            items = this.X8;
            item = (E1) items.get(this.P3);
            this.z6(canvas, 0.0f, 0.0f, w, h, 24.0f, 0xff000000);
            if (item.b) {
                if (this.X3 == null) {
                    this.X3 = new M1(this.X0, item.a, new F3(this, this.N3, 6));
                }
                player = this.X3;
                frame = player.a.a();
                if (frame != null) {
                    bitmap = frame;
                    srcW = 1280.0f;
                    srcH = 720.0f;
                    break L102;
                }
                bitmap = item.e;
                if (bitmap != null) {
                    srcW = (float) bitmap.getWidth();
                    srcH = (float) bitmap.getHeight();
                    break L102;
                }
                bitmap = null;
            } else {
                this.E7();
                if (this.Y8 == null || !item.a.equals(this.Z8)) {
                    this.Y8 = N1.b(item.a, 1600);
                    this.Z8 = item.a;
                }
                bitmap = this.Y8;
                if (bitmap != null) {
                    srcW = (float) bitmap.getWidth();
                    player = null;
                    frame = null;
                    srcH = (float) bitmap.getHeight();
                    break L102;
                }
                player = null;
                frame = null;
            }
            srcW = 0.0f;
            srcH = 0.0f;
        }
        if (bitmap != null) {
            float fit = Math.min(w / srcW, (h - 40.0f) / srcH);
            float cx = w / 2.0f;
            float halfW = srcW * fit / 2.0f;
            float cy = h / 2.0f;
            float halfH = fit * srcH / 2.0f;
            canvas.drawBitmap(bitmap, new Rect(0, 0, (int) srcW, (int) srcH), new RectF(cx - halfW, cy - halfH, cx + halfW, cy + halfH), this.x1);
        }
        if (player != null) {
            player.a.e(frame);
            if (player.d) {
                this.f8(canvas, "This video can\'t be played.", w / 2.0f, h - 140.0f, 26.0f, this.f, this.z1, Paint.Align.CENTER, 0.0f);
            }
            float playCx = w / 2.0f;
            RectF playRect = new RectF(playCx - 50.0f, h - 126.0f, playCx + 50.0f, h - 26.0f);
            this.w0(canvas, this.N3, "v:play", playRect, 50.0f, 0xb0000000, this.l, new O(this, player, 26));
            this.M1(canvas, player.c ? "pause_filled_24" : "play_filled_24", playRect.centerX(), playRect.centerY(), 44.0f, this.f);
            RectF seekRect = new RectF(60.0f, h - 22.0f, w - 60.0f, h - 12.0f);
            this.z6(canvas, seekRect.left, seekRect.top, seekRect.right, seekRect.bottom, 5.0f, 0x55ffffff);
            float seekLeft = seekRect.left;
            float seekTop = seekRect.top;
            float seekW = seekRect.width();
            float progress;
            try {
                if (player.b == null || player.f <= 0) {
                    progress = 0.0f;
                } else {
                    float position = (float) player.b.getCurrentPosition();
                    int duration = player.f;
                    progress = position / (float) duration;
                }
            } catch (Exception ignored) {
                progress = 0.0f;
            }
            this.z6(canvas, seekLeft, seekTop, seekW * progress + seekLeft, seekRect.bottom, 5.0f, this.j);
            this.i6(this.N3, "v:seek", new RectF(seekRect.left, seekRect.top - 14.0f, seekRect.right, seekRect.bottom + 10.0f), null).g = new D0(player, 2);
            if (player.c) {
                this.R4(this.N3);
            }
        }
        RectF viewerBackRect = new RectF(20.0f, 20.0f, 92.0f, 92.0f);
        this.w0(canvas, this.N3, "v:back", viewerBackRect, 36.0f, 0xb0000000, this.l, new H3(this, 18));
        this.M1(canvas, "arrow_left_filled_24", viewerBackRect.centerX(), viewerBackRect.centerY(), 36.0f, this.f);
        this.f8(canvas, item.a.getName(), 112.0f, 52.0f, 22.0f, this.f, this.A1, Paint.Align.LEFT, w - 260.0f);
        this.f8(canvas, new SimpleDateFormat("EEE, MMM d, yyyy  h:mm a", Locale.getDefault()).format(new Date(item.c)), 112.0f, 82.0f, 19.0f, this.h, this.z1, Paint.Align.LEFT, 0.0f);
        if (this.P3 > 0) {
            float prevCy = h / 2.0f;
            RectF prevRect = new RectF(20.0f, prevCy - 40.0f, 100.0f, prevCy + 40.0f);
            this.w0(canvas, this.N3, "v:prev", prevRect, 40.0f, 0xb0000000, this.l, new H3(this, 19));
            this.M1(canvas, "arrow_left_filled_24", prevRect.centerX(), prevRect.centerY(), 36.0f, this.f);
        }
        if (this.P3 < items.size() - 1) {
            float nextCy = h / 2.0f;
            RectF nextRect = new RectF(w - 100.0f, nextCy - 40.0f, w - 20.0f, nextCy + 40.0f);
            this.w0(canvas, this.N3, "v:next", nextRect, 40.0f, 0xb0000000, this.l, new H3(this, 20));
            this.M1(canvas, "chevron_right_filled_24", nextRect.centerX(), nextRect.centerY(), 40.0f, this.f);
        }
        return;
    }
    if (this.P3 >= 0) {
        this.P3 = -1;
        this.E7();
    }
    if (this.x4()) {
        // LEFT OUT: Steam
        return;
    }
    if (this.C4()) {
        this.J1(canvas, w, h);
        return;
    }
    if (this.z4() && this.B < 0) {
        this.f8(canvas, "Sources", w * 0.5f, 82.0f, 34.0f, -1, this.A1, Paint.Align.CENTER, 400.0f);
        float cardW = Math.min(430.0f, (w - 80.0f - 40.0f) / 3.0f);
        String[][] cards = new String[][]{new String[]{"v1gal:conn", "add_filled_24", "Connect Media", "Local DLNA & network folders"}, new String[]{"v1gal:int", "headset_filled_24", "Internal Storage", "Quest headset files & downloads"}, new String[]{"v1gal:cap", "desktop_filled_24", "Captures", "Photos & videos recorded on Quest"}};
        int i = 0;
        while (true) {
            if (i >= 3) {
                return;
            }
            float x = (cardW + 20.0f) * (float) i + (w - (cardW * 3.0f + 40.0f)) * 0.5f;
            RectF card = new RectF(x, 132.0f, x + cardW, 132.0f + cardW * 0.96f);
            boolean hover = this.a4(cards[i][0]);
            this.z6(canvas, card.left, card.top, card.right, card.bottom, 4.0f, hover ? 0xf815171b : 0xf208090b);
            this.C5(canvas, card, 4.0f, hover ? 0xeeffffff : 0x26ffffff, hover ? 3.0f : 1.2f);
            this.M1(canvas, cards[i][1], card.centerX(), card.centerY() - 28.0f, 64.0f, 0xfff2f2f2);
            float cardTextW = cardW - 36.0f;
            this.f8(canvas, cards[i][2], card.centerX(), 44.0f + card.centerY(), 25.0f, 0xfff2f2f2, this.z1, Paint.Align.CENTER, cardTextW);
            this.f8(canvas, cards[i][3], card.centerX(), card.bottom - 30.0f, 17.0f, 0xff8c8e94, this.z1, Paint.Align.CENTER, cardTextW);
            this.i6(this.N3, cards[i][0], card, new R2(this, i, 18));
            i = i + 1;
        }
    }
    this.a1.getInt("theme", 0);
    canvas.save();
    canvas.clipRect(0.0f, 0.0f, 340.0f, h);
    this.z6(canvas, 0.0f, 0.0f, 380.0f, h + 40.0f, 12.0f * 2.0f, this.d);
    canvas.restore();
    float titleX, titleY, titleSize, titleMaxW;
    int titleColor;
    String title;
    Typeface titleFont;
    if (this.z4()) {
        RectF sourcesRect = new RectF(16.0f, 24.0f, 324.0f, 76.0f);
        this.w0(canvas, this.N3, "v1gal:back", sourcesRect, 6.0f, 0, this.l, new r3(this, 26));
        this.M1(canvas, "arrow_left_filled_24", sourcesRect.left + 26.0f, sourcesRect.centerY(), 24.0f, this.f);
        titleX = sourcesRect.left + 56.0f;
        titleY = sourcesRect.centerY() + 9.0f;
        titleColor = this.f;
        title = "Sources";
        titleSize = 26.0f;
        titleFont = this.A1;
        titleMaxW = 220.0f;
    } else {
        titleColor = this.f;
        title = "Files";
        titleX = 32.0f;
        titleY = 68.0f;
        titleSize = 34.0f;
        titleFont = this.A1;
        titleMaxW = 0.0f;
    }
    this.f8(canvas, title, titleX, titleY, titleSize, titleColor, titleFont, Paint.Align.LEFT, titleMaxW);
    for (int i = 0; i < J4.Pa.length; i++) {
        int rowOffset = i * 68;
        RectF navRect = new RectF(16.0f, (float) (rowOffset + 102), 324.0f, (float) (rowOffset + 162));
        boolean selected = this.L8 == i;
        this.w0(canvas, this.N3, "fnav:" + i, navRect, 6.0f, selected ? 0x33ffffff : 0, this.l, new R2(this, i, 20));
        this.M1(canvas, J4.Qa[i], navRect.left + 36.0f, navRect.centerY(), 28.0f, selected ? this.j : this.f);
        this.f8(canvas, J4.Pa[i], navRect.left + 72.0f, navRect.centerY() + 9.0f, 24.0f, this.f, selected ? this.A1 : this.z1, Paint.Align.LEFT, 0.0f);
    }
    this.w1.setColor(this.k);
    canvas.drawRect(24.0f, 392.0f, 316.0f, 394.0f, this.w1);
    this.f8(canvas, "File location", 32.0f, 434.0f, 21.0f, this.h, this.A1, Paint.Align.LEFT, 0.0f);
    RectF headsetRect = new RectF(16.0f, 454.0f, 324.0f, 514.0f);
    boolean headsetSelected = this.L8 == 4;
    this.w0(canvas, this.N3, "fnav:4", headsetRect, 6.0f, headsetSelected ? 0x33ffffff : 0, this.l, new r3(this, 27));
    this.M1(canvas, "headset_filled_24", headsetRect.left + 36.0f, headsetRect.centerY(), 28.0f, headsetSelected ? this.j : this.f);
    this.f8(canvas, "This headset", headsetRect.left + 72.0f, headsetRect.centerY() + 9.0f, 24.0f, this.f, headsetSelected ? this.A1 : this.z1, Paint.Align.LEFT, 0.0f);
    try {
        StatFs stat = new StatFs(Environment.getExternalStorageDirectory().getPath());
        long total = stat.getTotalBytes();
        long free = stat.getAvailableBytes();
        float storageY = h - 82.0f;
        String freeText = Formatter.formatShortFileSize(this.X0, free);
        String totalText = Formatter.formatShortFileSize(this.X0, total);
        String storageText = freeText + " free of " + totalText;
        Typeface storageFont = this.z1;
        int storageColor = this.h;
        this.f8(canvas, storageText, 28.0f, storageY, 18.0f, storageColor, storageFont, Paint.Align.LEFT, 284.0f);
        float barTop = storageY + 14.0f;
        float barBottom = storageY + 24.0f;
        this.z6(canvas, 28.0f, barTop, 312.0f, barBottom, 5.0f, this.m);
        this.z6(canvas, 28.0f, barTop, Math.max(8.0f, 284.0f * (total <= 0L ? 0.0f : (float) Math.max(0L, total - free) / (float) total)) + 28.0f, barBottom, 5.0f, this.j);
    } catch (Throwable ignored) {
    }
    float right = w - 32.0f;
    File storageRoot = Environment.getExternalStorageDirectory();
    File folder = this.P0();
    float headerX;
    if (this.L8 != 4 || folder.equals(storageRoot) || folder.getParentFile() == null) {
        headerX = 372.0f;
    } else {
        RectF backRect = new RectF(372.0f, 28.0f, 424.0f, 80.0f);
        this.w0(canvas, this.N3, "f:back", backRect, 6.0f, this.e, this.l, new w3(this, folder, 0));
        this.M1(canvas, "arrow_left_filled_24", backRect.centerX(), backRect.centerY(), 26.0f, this.f);
        headerX = 438.0f;
    }
    int section = this.L8;
    String header;
    if (section == 4) {
        header = folder.equals(storageRoot) ? "This headset" : folder.getName();
    } else {
        header = J4.Pa[section];
    }
    this.f8(canvas, header, headerX, 66.0f, 32.0f, this.f, this.A1, Paint.Align.LEFT, right - headerX - 660.0f);
    RectF refreshRect = new RectF(right - 54.0f, 28.0f, right, 80.0f);
    this.w0(canvas, this.N3, "f:refresh", refreshRect, 6.0f, this.e, this.l, new r3(this, 28));
    this.M1(canvas, "refresh_filled_48", refreshRect.centerX(), refreshRect.centerY(), 26.0f, this.f);
    float x = right - 66.0f;
    if (this.L8 == 2 || this.L8 == 4) {
        RectF mkdirRect = new RectF(x - 108.0f, 28.0f, x, 80.0f);
        this.w0(canvas, this.N3, "f:mkdir", mkdirRect, 6.0f, this.e, this.l, new r3(this, 29));
        this.f8(canvas, "+ Folder", mkdirRect.centerX(), mkdirRect.centerY() + 8.0f, 20.0f, this.f, this.z1, Paint.Align.CENTER, 0.0f);
        float viewRight = x - 120.0f;
        RectF viewRect = new RectF(viewRight - 54.0f, 28.0f, viewRight, 80.0f);
        this.w0(canvas, this.N3, "f:view", viewRect, 6.0f, this.e, this.l, new x3(this, 0));
        this.M1(canvas, this.P8 ? "list_view_filled_24" : "widget_filled_24", viewRect.centerX(), viewRect.centerY(), 26.0f, this.f);
        x = viewRight - 66.0f;
    }
    RectF filterRect = new RectF(x - 134.0f, 28.0f, x, 80.0f);
    this.w0(canvas, this.N3, "f:filter", filterRect, 6.0f, this.N8 == 0 ? this.e : this.i, this.l, new x3(this, 1));
    this.M1(canvas, "filter_filled_24", filterRect.left + 26.0f, filterRect.centerY(), 22.0f, this.N8 == 0 ? this.f : 0xfff0f0f0);
    this.f8(canvas, J4.Sa[this.N8], 46.0f + filterRect.left, filterRect.centerY() + 7.0f, 20.0f, this.N8 == 0 ? this.f : 0xfff0f0f0, this.z1, Paint.Align.LEFT, filterRect.width() - 54.0f);
    float sortRight = x - 146.0f;
    RectF sortRect = new RectF(sortRight - 154.0f, 28.0f, sortRight, 80.0f);
    this.w0(canvas, this.N3, "f:sort", sortRect, 6.0f, this.e, this.l, new x3(this, 2));
    this.f8(canvas, J4.Ra[this.M8], 18.0f + sortRect.left, sortRect.centerY() + 7.0f, 20.0f, this.f, this.z1, Paint.Align.LEFT, sortRect.width() - 48.0f);
    this.M1(canvas, "chevron_down_filled_24", sortRect.right - 24.0f, sortRect.centerY(), 20.0f, this.h);
    float searchRight = sortRight - 166.0f;
    RectF searchRect = new RectF(searchRight - Math.max(170.0f, Math.min(240.0f, searchRight - headerX - 180.0f)), 28.0f, searchRight, 80.0f);
    boolean noSearch = this.Q8.isEmpty();
    this.w0(canvas, this.N3, "f:search", searchRect, 6.0f, this.e, this.l, new r3(this, 21));
    this.M1(canvas, "search_filled_24", searchRect.left + 26.0f, searchRect.centerY(), 22.0f, this.h);
    this.f8(canvas, noSearch ? "Search..." : this.Q8, searchRect.left + 48.0f, searchRect.centerY() + 7.0f, 20.0f, noSearch ? this.h : this.f, this.z1, Paint.Align.LEFT, searchRect.width() - (float) (noSearch ? 58 : 84));
    if (!noSearch) {
        float searchEdge = searchRect.right;
        RectF clearRect = new RectF(searchEdge - 40.0f, searchRect.top + 8.0f, searchEdge - 6.0f, searchRect.bottom - 8.0f);
        this.w0(canvas, this.N3, "f:search_clr", clearRect, 6.0f, 0, this.l, new r3(this, 22));
        this.M1(canvas, "close_filled_24", clearRect.centerX(), clearRect.centerY(), 18.0f, this.h);
    }
    if (!o0.a()) {
        float midX = (372.0f + right) / 2.0f;
        float midY = h / 2.0f;
        this.f8(canvas, "Allow \"All files access\" to browse and install files on this headset.", midX, midY - 30.0f, 25.0f, this.h, this.z1, Paint.Align.CENTER, right - 372.0f);
        this.R7(canvas, "f:allow", new RectF(midX - 130.0f, midY, midX + 130.0f, 70.0f + midY), "Allow", true, new r3(this, 23));
        return;
    }
    if (this.L8 == 0 || this.L8 == 1 || this.L8 == 3) {
        this.b2(canvas, h, right);
    } else {
        this.H1(canvas, h, 372.0f, right, folder);
    }
    if (this.O8 == 1 || this.O8 == 2) {
        this.i6(this.N3, "fdd:dismiss", new RectF(0.0f, 0.0f, w, h), new r3(this, 24));
        int menu = this.O8;
        String[] options = menu == 1 ? J4.Ra : J4.Sa;
        int current = menu == 1 ? this.M8 : this.N8;
        RectF anchor = menu == 1 ? sortRect : filterRect;
        float menuLeft = Math.max(372.0f, Math.min(w - 240.0f - 20.0f, anchor.right - 240.0f));
        float menuTop = anchor.bottom + 8.0f;
        RectF menuRect = new RectF(menuLeft, menuTop, menuLeft + 240.0f, (float) (options.length * 58 + 16) + menuTop);
        float menuRadius = 4.0f * 2.0f;
        this.z6(canvas, menuRect.left, menuRect.top, menuRect.right, menuRect.bottom, menuRadius, this.o);
        this.C5(canvas, menuRect, menuRadius, this.k, 1.5f);
        for (int i = 0; i < options.length; i++) {
            float itemsTop = menuRect.top + 8.0f;
            RectF itemRect = new RectF(menuRect.left + 8.0f, (float) (i * 58) + itemsTop, menuRect.right - 8.0f, itemsTop + (float) ((i + 1) * 58));
            this.w0(canvas, this.N3, "fdd:" + i, itemRect, 3.0f * 2.0f, 0, this.l, new R2(this, i, 19));
            this.f8(canvas, options[i], itemRect.left + 16.0f, itemRect.centerY() + 8.0f, 22.0f, i == current ? this.j : this.f, i == current ? this.A1 : this.z1, Paint.Align.LEFT, 0.0f);
            if (i == current) {
                this.M1(canvas, "check_alt_filled_24", itemRect.right - 26.0f, itemRect.centerY(), 22.0f, this.j);
            }
        }
    }
    if (this.S8 != null) {
        this.E1(canvas, w, h, 372.0f, right);
    }
    if (this.U8 != null) {
        this.F1(canvas, w, h);
    }
    if (this.V8 != null) {
        this.G1(canvas, w, h);
    }
}
