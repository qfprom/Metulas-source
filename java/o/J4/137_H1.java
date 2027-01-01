// FRAGMENT
// Draws the content of one folder as a 4-column grid (P8) or as rows, with icon, name, date, size, Install button for APKs and a more button.
// Suggested name: drawFolderList. J3(this, 1) sorts the files, T4 is the search and filter test, r4 = image name, D4 = video name.
public final void H1(Canvas canvas, float h, float left, float right, File folder) {
    File[] files = folder.listFiles();
    ArrayList items = new ArrayList();
    if (files != null) {
        for (int i = 0; i < files.length; i++) {
            File file = files[i];
            if (!file.getName().startsWith(".") && this.T4(file, file.getName())) {
                items.add(file);
            }
        }
    }
    Collections.sort(items, new J3(this, 1));
    float listBottom = h - 12.0f;
    RectF scrollRect = new RectF(left - 8.0f, 96.0f, right, listBottom);
    this.i6(this.N3, "scroll", scrollRect, null).j = true;
    if (items.isEmpty()) {
        this.f8(canvas, this.Q8.isEmpty() ? "This folder is empty" : "No matching files", (left + right) / 2.0f, h / 2.0f, 26.0f, this.h, this.z1, Paint.Align.CENTER, 0.0f);
        return;
    }
    canvas.save();
    canvas.clipRect(scrollRect);
    Activity context = this.X0;
    if (this.P8) {
        float cellW = (right - 12.0f - left - 3.0f * 18.0f) / 4.0f;
        float thumbH = cellW * 0.56f;
        float cellH = thumbH + 78.0f;
        float rowH = cellH + 18.0f;
        float maxScroll = Math.max(0.0f, (float) ((items.size() + 3) / 4) * rowH - 18.0f - (listBottom - 104.0f));
        this.i2 = maxScroll;
        this.h2 = Math.min(this.h2, maxScroll);
        for (int i = 0; i < items.size(); i++) {
            float x = (cellW + 18.0f) * (float) (i % 4) + left;
            float y = (float) (i / 4) * rowH + 104.0f - this.h2;
            float cellBottom = y + cellH;
            if (!(cellBottom < 96.0f) && !(y > listBottom)) {
                File file = (File) items.get(i);
                String lowerName = file.getName().toLowerCase(Locale.ROOT);
                boolean isImage = !file.isDirectory() && J4.r4(lowerName);
                boolean isVideo = !file.isDirectory() && J4.D4(lowerName);
                boolean isApk = !file.isDirectory() && lowerName.endsWith(".apk");
                RectF cell = new RectF(x, y, x + cellW, cellBottom);
                String id = "fg:" + i;
                this.z6(canvas, cell.left, cell.top, cell.right, cell.bottom, 8.0f, this.e);
                if (this.a4(id)) {
                    this.z6(canvas, cell.left, cell.top, cell.right, cell.bottom, 8.0f, this.l);
                }
                float cellTop = cell.top;
                RectF thumb = new RectF(cell.left, cellTop, cell.right, cellTop + thumbH);
                if (isImage || isVideo) {
                    E1 entry = new E1();
                    entry.a = file;
                    entry.b = isVideo;
                    entry.c = file.lastModified();
                    this.Z2(canvas, thumb, entry, 8.0f);
                } else {
                    this.z6(canvas, thumb.left, thumb.top, thumb.right, thumb.bottom, 8.0f, 0xff1f2227);
                    String icon;
                    if (file.isDirectory()) {
                        icon = "folder_filled_24";
                    } else {
                        icon = isApk ? "apps_filled_48" : "file_filled_24";
                    }
                    int iconColor;
                    if (file.isDirectory()) {
                        iconColor = 0xfff0c04a;
                    } else {
                        iconColor = isApk ? this.j : this.h;
                    }
                    this.M1(canvas, icon, thumb.centerX(), thumb.centerY(), 46.0f, iconColor);
                    if (isApk) {
                        float badgeLeft = thumb.left;
                        float badgeBottom = thumb.bottom;
                        this.z6(canvas, badgeLeft + 8.0f, badgeBottom - 32.0f, badgeLeft + 72.0f, badgeBottom - 8.0f, 6.0f, this.i);
                        this.f8(canvas, "APK", thumb.left + 40.0f, thumb.bottom - 14.0f, 15.0f, 0xfff0f0f0, this.A1, Paint.Align.CENTER, 0.0f);
                    }
                }
                float textMaxW = cellW - 60.0f;
                this.f8(canvas, file.getName(), cell.left + 12.0f, cell.top + thumbH + 34.0f, 20.0f, this.f, this.A1, Paint.Align.LEFT, textMaxW);
                String details;
                if (file.isDirectory()) {
                    details = "Folder";
                } else {
                    details = (isApk ? "Tap to Install \u00b7 " : "") + Formatter.formatShortFileSize(context, file.length());
                }
                this.f8(canvas, details, cell.left + 12.0f, 62.0f + (cell.top + thumbH), 16.0f, isApk ? this.j : this.h, this.z1, Paint.Align.LEFT, textMaxW);
                RectF hitRect = new RectF(cell);
                if (hitRect.intersect(scrollRect)) {
                    this.i6(this.N3, id, hitRect, new w3(this, file, 11));
                }
                float cellRight = cell.right;
                float thumbBottom = cell.top + thumbH;
                RectF menuAnchor = new RectF(cellRight - 48.0f, thumbBottom + 14.0f, cellRight - 6.0f, thumbBottom + 64.0f);
                RectF menuHit = new RectF(menuAnchor);
                if (menuHit.intersect(scrollRect)) {
                    this.w0(canvas, this.N3, "fmore:g:" + i, menuHit, 6.0f, 0, this.l, new i(this, file, menuAnchor, 13));
                    this.M1(canvas, "more_horizontal_filled_24", menuAnchor.centerX(), menuAnchor.centerY(), 24.0f, this.h);
                }
            }
        }
    } else {
        float maxScroll = Math.max(0.0f, (float) items.size() * 88.0f - (listBottom - 104.0f));
        this.i2 = maxScroll;
        float scroll = Math.min(this.h2, maxScroll);
        this.h2 = scroll;
        int i = 0;
        float y = 104.0f - scroll;
        while (i < items.size()) {
            File file = (File) items.get(i);
            float nextY = y + 88.0f;
            if (nextY >= 96.0f && y <= listBottom) {
                RectF row = new RectF(left, y, right - 12.0f, nextY - 8.0f);
                String lowerName = file.getName().toLowerCase(Locale.ROOT);
                boolean isImage = !file.isDirectory() && J4.r4(lowerName);
                boolean isVideo = !file.isDirectory() && J4.D4(lowerName);
                boolean isApk = !file.isDirectory() && lowerName.endsWith(".apk");
                RectF rowHit = new RectF(row);
                if (rowHit.intersect(scrollRect)) {
                    this.w0(canvas, this.N3, "f:" + i, rowHit, 6.0f, 0, this.l, new w3(this, file, 11));
                }
                String icon;
                L564: {
                    if (file.isDirectory()) {
                        icon = "folder_filled_24";
                    } else if (isApk) {
                        icon = "apps_filled_48";
                    } else if (isImage) {
                        icon = "image_filled_24";
                    } else {
                        if (!isVideo) {
                            icon = "file_filled_24";
                            break L564;
                        }
                        icon = "video_capture_filled_24";
                    }
                }
                int iconColor;
                if (file.isDirectory()) {
                    iconColor = 0xfff0c04a;
                } else {
                    iconColor = isApk ? this.j : this.f;
                }
                this.M1(canvas, icon, 38.0f + row.left, row.centerY(), 32.0f, iconColor);
                this.f8(canvas, file.getName(), row.left + 80.0f, row.centerY() - 2.0f, 23.0f, this.f, this.z1, Paint.Align.LEFT, row.width() - (float) (isApk ? 330 : 210));
                String details = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(new Date(file.lastModified()));
                if (!file.isDirectory()) {
                    details = details + " \u00b7 " + Formatter.formatShortFileSize(context, file.length());
                }
                this.f8(canvas, isApk ? details + " \u00b7 APK" : details, row.left + 80.0f, 25.0f + row.centerY(), 18.0f, isApk ? this.j : this.h, this.z1, Paint.Align.LEFT, 0.0f);
                if (isApk) {
                    RectF installRect = new RectF(row.right - 200.0f, row.centerY() - 23.0f, row.right - 72.0f, row.centerY() + 23.0f);
                    RectF installHit = new RectF(installRect);
                    if (installHit.intersect(scrollRect)) {
                        this.w0(canvas, this.N3, "finst:" + i, installHit, 6.0f, this.i, this.j, new w3(this, file, 12));
                        this.f8(canvas, "Install", installRect.centerX(), installRect.centerY() + 7.0f, 20.0f, 0xfff0f0f0, this.A1, Paint.Align.CENTER, 0.0f);
                    }
                }
                RectF menuAnchor = new RectF(row.right - 60.0f, row.centerY() - 26.0f, row.right - 8.0f, row.centerY() + 26.0f);
                RectF menuHit = new RectF(menuAnchor);
                if (menuHit.intersect(scrollRect)) {
                    this.w0(canvas, this.N3, "fmore:l:" + i, menuHit, 6.0f, 0, this.l, new i(this, file, menuAnchor, 13));
                    this.M1(canvas, "more_vertical_filled_24", menuAnchor.centerX(), menuAnchor.centerY(), 26.0f, this.h);
                }
                Paint paint = this.w1;
                paint.setColor(this.k);
                float rowBottom = row.bottom;
                canvas.drawRect(row.left, 3.0f + rowBottom, row.right, 4.0f + rowBottom, paint);
            }
            i = i + 1;
            y = nextY;
        }
    }
    canvas.restore();
}
