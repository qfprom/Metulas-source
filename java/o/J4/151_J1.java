// FRAGMENT
// Draws the v57 Files window: rounded side bar, storage bar, header with filter and more buttons, 3-column media grid, sort/filter menu and more menu.
// Suggested name: drawFilesPageV57. Same state fields as I1. Folder lists go to H1.
public final void J1(Canvas canvas, float w, float h) {
    int selectedColor = this.a1.getInt("theme", 0) == 1 ? 0xffb8c4ce : 0xff2a3b45;
    this.w1.setColor(this.d);
    canvas.drawRect(0.0f, 0.0f, 296.0f, h, this.w1);
    String[] labels = new String[]{"Recents", "Media", "Downloads"};
    String[] icons = new String[]{"history_filled_24", "view_gallery_filled_24", "download_filled_24"};
    int[] sections = new int[]{0, 1, 2};
    int nav = 0;
    float navY = 24.0f;
    while (nav < 3) {
        int section = sections[nav];
        RectF navRect = new RectF(16.0f, navY, 280.0f, 54.0f + navY);
        boolean selected = this.L8 == section;
        this.w0(canvas, this.N3, "fnav57:" + section, navRect, 27.0f, selected ? selectedColor : 0, this.l, new R2(this, section, 20));
        this.M1(canvas, icons[nav], navRect.left + 30.0f, navRect.centerY(), 24.0f, this.f);
        this.f8(canvas, labels[nav], navRect.left + 58.0f, navRect.centerY() + 7.5f, 20.5f, this.f, selected ? this.A1 : this.z1, Paint.Align.LEFT, 200.0f);
        nav = nav + 1;
        navY = navY + 62.0f;
    }
    float locationsY = navY + 22.0f;
    this.f8(canvas, "Locations", 28.0f, locationsY + 20.0f, 19.5f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
    float headsetY = locationsY + 40.0f;
    RectF headsetRect = new RectF(16.0f, headsetY, 280.0f, headsetY + 54.0f);
    boolean headsetSelected = this.L8 == 4;
    this.w0(canvas, this.N3, "fnav57:4", headsetRect, 27.0f, headsetSelected ? selectedColor : 0, this.l, new r3(this, 27));
    this.M1(canvas, "file_filled_24", headsetRect.left + 30.0f, headsetRect.centerY(), 24.0f, this.f);
    this.f8(canvas, "This Headset", headsetRect.left + 58.0f, headsetRect.centerY() + 7.5f, 20.5f, this.f, headsetSelected ? this.A1 : this.z1, Paint.Align.LEFT, 200.0f);
    try {
        StatFs stat = new StatFs(Environment.getExternalStorageDirectory().getPath());
        long total = stat.getTotalBytes();
        long free = stat.getAvailableBytes();
        float storageY = h - 56.0f;
        String storageText = Formatter.formatShortFileSize(this.X0, free) + " free";
        Typeface storageFont = this.z1;
        int storageColor = this.h;
        this.f8(canvas, storageText, 26.0f, storageY, 15.5f, storageColor, storageFont, Paint.Align.LEFT, 244.0f);
        float barTop = storageY + 12.0f;
        float barBottom = storageY + 20.0f;
        this.z6(canvas, 26.0f, barTop, 270.0f, barBottom, 4.0f, this.m);
        this.z6(canvas, 26.0f, barTop, Math.max(8.0f, 244.0f * (total <= 0L ? 0.0f : (float) Math.max(0L, total - free) / (float) total)) + 26.0f, barBottom, 4.0f, this.j);
    } catch (Throwable ignored) {
    }
    float right = w - 30.0f;
    File storageRoot = Environment.getExternalStorageDirectory();
    File folder = this.P0();
    float headerX;
    if (this.L8 != 4 || folder.equals(storageRoot) || folder.getParentFile() == null) {
        headerX = 326.0f;
    } else {
        RectF backRect = new RectF(326.0f, 18.0f, 370.0f, 62.0f);
        this.w0(canvas, this.N3, "f57:back", backRect, 22.0f, 0, this.l, new w3(this, folder, 0));
        this.M1(canvas, "arrow_left_filled_24", backRect.centerX(), backRect.centerY(), 22.0f, this.f);
        headerX = 378.0f;
    }
    String header;
    L345: {
        if (this.L8 == 4) {
            header = folder.equals(storageRoot) ? "This Headset" : folder.getName();
        } else {
            if (this.L8 == 1) {
                header = "Media";
                break L345;
            }
            if (this.L8 == 2) {
                header = "Downloads";
                break L345;
            }
            header = "Recents";
        }
    }
    this.f8(canvas, header, headerX, 49.0f, 22.0f, this.f, this.A1, Paint.Align.LEFT, right - headerX - 180.0f);
    RectF moreRect = new RectF(right - 46.0f, 18.0f, right, 64.0f);
    this.w0(canvas, this.N3, "f57:more", moreRect, 23.0f, this.O8 == 2 ? this.l : 0, this.l, new M3(this, 27));
    this.M1(canvas, "more_horizontal_filled_24", moreRect.centerX(), moreRect.centerY(), 23.0f, this.f);
    float moreLeft = moreRect.left;
    RectF filterRect = new RectF(moreLeft - 54.0f, 18.0f, moreLeft - 8.0f, 64.0f);
    this.w0(canvas, this.N3, "f57:filter", filterRect, 23.0f, this.O8 == 1 || this.N8 != 0 ? this.l : 0, this.l, new M3(this, 28));
    this.M1(canvas, "filter_filled_24", filterRect.centerX(), filterRect.centerY(), 23.0f, this.N8 == 0 ? this.f : this.j);
    if (!this.Q8.isEmpty()) {
        float filterLeft = filterRect.left;
        RectF searchRect = new RectF(filterLeft - 210.0f, 22.0f, filterLeft - 14.0f, 60.0f);
        this.z6(canvas, searchRect.left, searchRect.top, searchRect.right, searchRect.bottom, 19.0f, this.e);
        this.f8(canvas, "\"" + this.Q8 + "\"", searchRect.left + 16.0f, 6.0f + searchRect.centerY(), 16.0f, this.f, this.z1, Paint.Align.LEFT, searchRect.width() - 48.0f);
        float searchRight = searchRect.right;
        RectF clearRect = new RectF(searchRight - 36.0f, searchRect.top, searchRight, searchRect.bottom);
        this.w0(canvas, this.N3, "f57:clr", clearRect, 18.0f, 0, this.l, new r3(this, 22));
        this.M1(canvas, "close_filled_16", clearRect.centerX(), clearRect.centerY(), 16.0f, this.h);
    }
    if (!o0.a()) {
        float midX = (326.0f + right) / 2.0f;
        float midY = h / 2.0f;
        this.f8(canvas, "Allow \"All files access\" to browse and install files on this headset.", midX, midY - 26.0f, 22.0f, this.h, this.z1, Paint.Align.CENTER, right - 326.0f);
        this.R7(canvas, "f:allow", new RectF(midX - 110.0f, midY, midX + 110.0f, midY + 56.0f), "Allow", true, new r3(this, 23));
        return;
    }
    if (this.L8 == 0 || this.L8 == 1) {
        ArrayList items = new ArrayList();
        HashSet seenPaths = new HashSet();
        Iterator iterator = this.U3.b.iterator();
        while (iterator.hasNext()) {
            E1 capture = (E1) iterator.next();
            File captureFile = capture.a;
            if (captureFile != null && captureFile.exists()) {
                File captureFile2 = capture.a;
                if (this.T4(captureFile2, captureFile2.getName()) && seenPaths.add(capture.a.getAbsolutePath())) {
                    items.add(capture);
                }
            }
        }
        if (this.L8 == 0) {
            File[] downloads = new File(Environment.getExternalStorageDirectory(), "Download").listFiles();
            if (downloads != null) {
                for (int i = 0; i < downloads.length; i++) {
                    File download = downloads[i];
                    if (!download.isDirectory() && !download.getName().startsWith(".") && this.T4(download, download.getName()) && seenPaths.add(download.getAbsolutePath())) {
                        E1 entry = new E1();
                        entry.a = download;
                        entry.b = J4.D4(download.getName().toLowerCase(Locale.ROOT));
                        entry.c = download.lastModified();
                        items.add(entry);
                    }
                }
            }
        }
        Collections.sort(items, new J3(this, 2));
        float listBottom = h - 10.0f;
        float cellW = (right - 12.0f - 326.0f - 2.0f * 22.0f) / 3.0f;
        float thumbH = 9.0f * cellW / 16.0f;
        float cellH = thumbH + 66.0f;
        float rowH = cellH + 22.0f;
        float viewH = listBottom - 80.0f;
        float maxScroll = Math.max(0.0f, (float) ((items.size() + 2) / 3) * rowH - 22.0f - viewH);
        this.i2 = maxScroll;
        this.h2 = Math.min(this.h2, maxScroll);
        RectF scrollRect = new RectF(318.0f, 72.0f, right, listBottom);
        this.i6(this.N3, "scroll", scrollRect, null).j = true;
        if (items.isEmpty()) {
            String emptyText;
            if (this.L8 == 0) {
                emptyText = "No recent files";
            } else {
                emptyText = this.U3.c ? "Loading\u2026" : "No photos or videos yet";
            }
            this.f8(canvas, emptyText, (326.0f + right) / 2.0f, h / 2.0f, 22.0f, this.h, this.z1, Paint.Align.CENTER, right - 326.0f - 80.0f);
        } else {
            canvas.save();
            canvas.clipRect(scrollRect);
            for (int i = 0; i < items.size(); i++) {
                E1 item = (E1) items.get(i);
                File file = item.a;
                String lowerName = file.getName().toLowerCase(Locale.ROOT);
                boolean isMedia = J4.r4(lowerName) || J4.D4(lowerName);
                boolean isApk = lowerName.endsWith(".apk");
                float x = (cellW + 22.0f) * (float) (i % 3) + 326.0f;
                float y = (float) (i / 3) * rowH + 80.0f - this.h2;
                float cellBottom = y + cellH;
                if (!(cellBottom < 72.0f) && !(y > listBottom)) {
                    String id = "mc57:" + i;
                    boolean hover = this.a4(id);
                    float cellRight = x + cellW;
                    RectF thumb = new RectF(x, y, cellRight, y + thumbH);
                    Path clip = a.d(canvas);
                    clip.addRoundRect(thumb, 16.0f, 16.0f, Path.Direction.CW);
                    canvas.clipPath(clip);
                    if (hover) {
                        canvas.scale(1.035f, 1.035f, thumb.centerX(), thumb.centerY());
                    }
                    if (isMedia) {
                        this.Z2(canvas, thumb, item, 0.0f);
                    } else {
                        this.w1.setColor(0xff15222a);
                        canvas.drawRect(thumb, this.w1);
                        this.M1(canvas, isApk ? "apps_filled_48" : "file_filled_24", thumb.centerX(), thumb.centerY(), 46.0f, isApk ? this.j : this.h);
                    }
                    canvas.restore();
                    if (hover) {
                        this.C5(canvas, thumb, 16.0f, 0xff0a84ff, 2.8f);
                    }
                    float textX = x + 2.0f;
                    float textMaxW = cellW - 46.0f;
                    this.f8(canvas, file.getName(), textX, thumb.bottom + 26.0f, 18.5f, this.f, this.A1, Paint.Align.LEFT, textMaxW);
                    String mime;
                    if (lowerName.endsWith(".png")) {
                        mime = "image/png";
                    } else if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg")) {
                        mime = "image/jpeg";
                    } else if (lowerName.endsWith(".webp")) {
                        mime = "image/webp";
                    } else if (lowerName.endsWith(".mp4")) {
                        mime = "video/mp4";
                    } else {
                        mime = lowerName.endsWith(".apk") ? "application/apk" : "file";
                    }
                    this.f8(canvas, mime + " \u00b7 " + Formatter.formatShortFileSize(this.X0, file.length()), textX, 50.0f + thumb.bottom, 15.0f, this.h, this.z1, Paint.Align.LEFT, textMaxW);
                    RectF hitRect = new RectF(x, y, cellRight, cellBottom);
                    if (hitRect.intersect(scrollRect)) {
                        this.i6(this.N3, id, hitRect, new c4(this, file, isMedia, items, i));
                    }
                    float thumbBottom = thumb.bottom;
                    RectF menuAnchor = new RectF(cellRight - 40.0f, thumbBottom + 8.0f, cellRight, thumbBottom + 46.0f);
                    RectF menuHit = new RectF(menuAnchor);
                    if (menuHit.intersect(scrollRect)) {
                        this.w0(canvas, this.N3, "fmore:m:" + i, menuHit, 19.0f, 0, this.l, new i(this, file, menuAnchor, 13));
                        this.M1(canvas, "more_horizontal_filled_24", menuAnchor.centerX(), menuAnchor.centerY(), 21.0f, this.f);
                    }
                }
            }
            canvas.restore();
            if (this.i2 > 0.0f) {
                float thumbBarH = Math.max(54.0f, viewH * viewH / (viewH + this.i2));
                float thumbBarY = this.h2 / this.i2 * (viewH - thumbBarH) + 80.0f;
                this.z6(canvas, w - 18.0f, thumbBarY, w - 12.0f, thumbBarY + thumbBarH, 3.0f, 0x99ffffff);
            }
        }
    } else {
        this.H1(canvas, h, 326.0f, right, folder);
    }
    if (this.O8 == 1) {
        this.i6(this.N3, "fdd:dismiss", new RectF(0.0f, 0.0f, w, h), new r3(this, 24));
        float filterMenuLeft = Math.max(326.0f, Math.min(w - 280.0f - 20.0f, filterRect.right - 280.0f));
        float filterMenuTop = filterRect.bottom + 8.0f;
        RectF filterMenu = new RectF(filterMenuLeft, filterMenuTop, filterMenuLeft + 280.0f, (float) (J4.Ra.length + J4.Sa.length) * 48.0f + 56.0f + filterMenuTop);
        this.z6(canvas, filterMenu.left, filterMenu.top, filterMenu.right, filterMenu.bottom, 20.0f, this.o);
        this.C5(canvas, filterMenu, 20.0f, 0x24ffffff, 1.3f);
        float sortTitleY = filterMenu.top + 14.0f;
        this.f8(canvas, "Sort by", filterMenu.left + 18.0f, sortTitleY + 16.0f, 15.0f, this.h, this.A1, Paint.Align.LEFT, 0.0f);
        float rowY = sortTitleY + 24.0f;
        for (int i = 0; i < J4.Ra.length; i++) {
            RectF sortRow = new RectF(filterMenu.left + 8.0f, rowY, filterMenu.right - 8.0f, rowY + 46.0f);
            this.w0(canvas, this.N3, "fdd57:s:" + i, sortRow, 14.0f, 0, this.l, new F3(this, i, 18));
            int sortMode = this.M8;
            this.f8(canvas, J4.Ra[i], sortRow.left + 14.0f, sortRow.centerY() + 6.5f, 19.0f, i == sortMode ? this.j : this.f, i == sortMode ? this.A1 : this.z1, Paint.Align.LEFT, 0.0f);
            if (i == this.M8) {
                this.M1(canvas, "check_alt_filled_24", sortRow.right - 22.0f, sortRow.centerY(), 19.0f, this.j);
            }
            rowY = rowY + 48.0f;
        }
        this.f8(canvas, "Filter", filterMenu.left + 18.0f, rowY + 16.0f, 15.0f, this.h, this.A1, Paint.Align.LEFT, 0.0f);
        int i = 0;
        float filterRowY = rowY + 24.0f;
        while (i < J4.Sa.length) {
            RectF filterRow = new RectF(filterMenu.left + 8.0f, filterRowY, filterMenu.right - 8.0f, filterRowY + 46.0f);
            this.w0(canvas, this.N3, "fdd57:f:" + i, filterRow, 14.0f, 0, this.l, new F3(this, i, 19));
            int filterMode = this.N8;
            this.f8(canvas, J4.Sa[i], filterRow.left + 14.0f, filterRow.centerY() + 6.5f, 19.0f, i == filterMode ? this.j : this.f, i == filterMode ? this.A1 : this.z1, Paint.Align.LEFT, 0.0f);
            if (i == this.N8) {
                this.M1(canvas, "check_alt_filled_24", filterRow.right - 22.0f, filterRow.centerY(), 19.0f, this.j);
            }
            i = i + 1;
            filterRowY = filterRowY + 48.0f;
        }
    } else if (this.O8 == 2) {
        this.i6(this.N3, "fdd:dismiss", new RectF(0.0f, 0.0f, w, h), new r3(this, 24));
        int sectionNow = this.L8;
        ArrayList menuItems = new ArrayList();
        menuItems.add(new Object[]{"Search files", "search_filled_24", new M3(this, 24)});
        if (sectionNow == 2 || sectionNow == 4) {
            boolean grid = this.P8;
            menuItems.add(new Object[]{grid ? "List view" : "Grid view", grid ? "list_view_filled_24" : "widget_filled_24", new M3(this, 25)});
            menuItems.add(new Object[]{"New folder", "add_filled_24", new r3(this, 29)});
        }
        menuItems.add(new Object[]{"Refresh", "refresh_filled_48", new M3(this, 26)});
        float menuLeft = Math.max(326.0f, Math.min(w - 250.0f - 20.0f, moreRect.right - 250.0f));
        float menuTop = moreRect.bottom + 8.0f;
        RectF menuRect = new RectF(menuLeft, menuTop, 250.0f + menuLeft, (float) menuItems.size() * 52.0f + 16.0f + menuTop);
        this.z6(canvas, menuRect.left, menuRect.top, menuRect.right, menuRect.bottom, 20.0f, this.o);
        this.C5(canvas, menuRect, 20.0f, 0x24ffffff, 1.3f);
        for (int i = 0; i < menuItems.size(); i++) {
            float itemsTop = menuRect.top + 8.0f;
            RectF itemRect = new RectF(menuRect.left + 8.0f, (float) i * 52.0f + itemsTop, menuRect.right - 8.0f, (float) (i + 1) * 52.0f + itemsTop);
            this.w0(canvas, this.N3, "fm57:" + i, itemRect, 14.0f, 0, this.l, (Runnable) ((Object[]) menuItems.get(i))[2]);
            this.M1(canvas, (String) ((Object[]) menuItems.get(i))[1], itemRect.left + 24.0f, itemRect.centerY(), 20.0f, this.f);
            this.f8(canvas, (String) ((Object[]) menuItems.get(i))[0], itemRect.left + 48.0f, itemRect.centerY() + 6.5f, 19.0f, this.f, this.z1, Paint.Align.LEFT, 186.0f);
        }
    }
    if (this.S8 != null) {
        this.E1(canvas, w, h, 326.0f, right);
    }
    if (this.U8 != null) {
        this.F1(canvas, w, h);
    }
    if (this.V8 != null) {
        this.G1(canvas, w, h);
    }
}
