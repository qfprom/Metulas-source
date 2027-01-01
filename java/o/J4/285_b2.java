// FRAGMENT
// Draws the 3-column media grid of the Files window for Recents (L8 0), Media (L8 1) and Synced (L8 3).
// Suggested name: drawMediaGrid. s4(file) = is synced, z0(file) = display title, J3(this, 2) sorts the entries.
public final void b2(Canvas canvas, float h, float right) {
    ArrayList items = new ArrayList();
    HashSet seenPaths = new HashSet();
    if (this.L8 == 1 || this.L8 == 0 || this.L8 == 3) {
        Iterator iterator = this.U3.b.iterator();
        while (iterator.hasNext()) {
            E1 capture = (E1) iterator.next();
            File captureFile = capture.a;
            if (captureFile != null && captureFile.exists() && (this.L8 != 3 || this.s4(capture.a))) {
                File captureFile2 = capture.a;
                if (this.T4(captureFile2, this.z0(captureFile2)) && seenPaths.add(capture.a.getAbsolutePath())) {
                    items.add(capture);
                }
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
    float cellW = (right - 12.0f - 372.0f - 2.0f * 20.0f) / 3.0f;
    float thumbH = 9.0f * cellW / 16.0f;
    float cellH = thumbH + 92.0f;
    float rowH = cellH + 20.0f;
    float maxScroll = Math.max(0.0f, (float) ((items.size() + 2) / 3) * rowH - 20.0f - (listBottom - 104.0f));
    this.i2 = maxScroll;
    this.h2 = Math.min(this.h2, maxScroll);
    RectF scrollRect = new RectF(364.0f, 96.0f, right, listBottom);
    this.i6(this.N3, "scroll", scrollRect, null).j = true;
    if (items.isEmpty()) {
        String emptyText;
        if (this.L8 == 3) {
            emptyText = "No synced media yet. Use \u22ef on any photo or video to sync.";
        } else if (this.L8 == 0) {
            emptyText = "No recent files";
        } else {
            emptyText = this.U3.c ? "Loading\u2026" : "No photos or videos yet";
        }
        this.f8(canvas, emptyText, (372.0f + right) / 2.0f, h / 2.0f, 26.0f, this.h, this.z1, Paint.Align.CENTER, right - 372.0f - 80.0f);
        return;
    }
    canvas.save();
    canvas.clipRect(scrollRect);
    for (int i = 0; i < items.size(); i++) {
        E1 item = (E1) items.get(i);
        File file = item.a;
        String lowerName = file.getName().toLowerCase(Locale.ROOT);
        boolean isMedia = J4.r4(lowerName) || J4.D4(lowerName);
        boolean isApk = lowerName.endsWith(".apk");
        float x = (cellW + 20.0f) * (float) (i % 3) + 372.0f;
        float y = (float) (i / 3) * rowH + 104.0f - this.h2;
        float cellBottom = y + cellH;
        if (!(cellBottom < 96.0f) && !(y > listBottom)) {
            RectF cell = new RectF(x, y, x + cellW, cellBottom);
            String id = "mc:" + i;
            this.z6(canvas, cell.left, cell.top, cell.right, cell.bottom, 8.0f, this.e);
            if (this.a4(id)) {
                this.z6(canvas, cell.left, cell.top, cell.right, cell.bottom, 8.0f, this.l);
            }
            float cellTop = cell.top;
            RectF thumb = new RectF(cell.left, cellTop, cell.right, cellTop + thumbH);
            if (isMedia) {
                this.Z2(canvas, thumb, item, 8.0f);
            } else {
                this.z6(canvas, thumb.left, thumb.top, thumb.right, thumb.bottom, 8.0f, 0xff1f2227);
                this.M1(canvas, isApk ? "apps_filled_48" : "file_filled_24", thumb.centerX(), thumb.centerY(), 54.0f, isApk ? this.j : this.h);
                if (isApk) {
                    float badgeLeft = thumb.left;
                    float badgeBottom = thumb.bottom;
                    this.z6(canvas, badgeLeft + 10.0f, badgeBottom - 36.0f, badgeLeft + 94.0f, badgeBottom - 10.0f, 6.0f, this.i);
                    this.f8(canvas, "APK", thumb.left + 52.0f, thumb.bottom - 17.0f, 17.0f, 0xfff0f0f0, this.A1, Paint.Align.CENTER, 0.0f);
                }
            }
            String title;
            if (isMedia) {
                title = this.z0(file);
            } else {
                title = file.getName();
            }
            float textMaxW = cellW - 72.0f;
            this.f8(canvas, title, cell.left + 14.0f, 38.0f + (cell.top + thumbH), 22.0f, this.f, this.A1, Paint.Align.LEFT, textMaxW);
            String date = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(new Date(file.lastModified()));
            String kind;
            if (isApk) {
                kind = "APK \u00b7 " + Formatter.formatShortFileSize(this.X0, file.length());
            } else if (item.b) {
                kind = "Video";
            } else if (J4.r4(lowerName)) {
                kind = "Photo";
            } else {
                kind = Formatter.formatShortFileSize(this.X0, file.length());
            }
            this.f8(canvas, date + " \u00b7 " + kind, cell.left + 14.0f, 70.0f + (cell.top + thumbH), 17.0f, isApk ? this.j : this.h, this.z1, Paint.Align.LEFT, textMaxW);
            RectF hitRect = new RectF(cell);
            if (hitRect.intersect(scrollRect)) {
                this.i6(this.N3, id, hitRect, new c4(this, file, isMedia, items, i));
            }
            float cellRight = cell.right;
            float thumbBottom = cell.top + thumbH;
            RectF menuAnchor = new RectF(cellRight - 56.0f, 18.0f + thumbBottom, cellRight - 8.0f, thumbBottom + 72.0f);
            RectF menuHit = new RectF(menuAnchor);
            if (menuHit.intersect(scrollRect)) {
                this.w0(canvas, this.N3, "fmore:m:" + i, menuHit, 6.0f, 0, this.l, new i(this, file, menuAnchor, 13));
                this.M1(canvas, "more_horizontal_filled_24", menuAnchor.centerX(), menuAnchor.centerY(), 26.0f, this.h);
            }
        }
    }
    canvas.restore();
}
