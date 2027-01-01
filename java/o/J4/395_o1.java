// FRAGMENT
// Draws the browser menu (h9 1: items and zoom) or one of its lists: 2 bookmarks, 3 history, other downloads with progress bar.
// Suggested name: drawBrowserMenu. f0.w = downloads (b0: a name, b path, c bytes done, d total, e finished, f failed). Row = {name, detail, target, progress}; progress "-1" = size unknown.
public final void o1(Canvas canvas, float w, float h, f0 browser) {
    boolean v57 = this.C4();
    float radius = (float) (v57 ? 16 : 8) * 2.0f;
    float itemRadius = (float) (v57 ? 10 : 4) * 2.0f;
    int panelColor = v57 ? this.o : 0xff252527;
    this.i6(this.N3, "bmenu:dismiss", new RectF(0.0f, 160.0f, w, h), new x3(this, 4));
    float left = w - 480.0f - 16.0f;
    int menu = this.h9;
    float lastY, lastX;
    String lastText;
    int lastColor;
    Typeface lastFont;
    Paint.Align lastAlign;
    if (menu == 1) {
        String[][] menuItems = new String[][]{new String[]{"New Private Tab", "lock_filled_24", ""}, new String[]{browser.l ? "Desktop Site (On)" : "Mobile Site (On)", "desktop_filled_24", browser.l ? "chk" : ""}, new String[]{"Bookmarks", "star_full_filled_24", ">"}, new String[]{"Downloads", "arrow_up_circle_filled_24", ">"}, new String[]{"History", "refresh_circle_filled_24", ">"}, new String[]{"Close All Tabs", "close_circle_filled_24", ""}, new String[]{"Clear Browsing Data", "trash_filled_24", ""}};
        float itemsH = 7.0f * 64.0f;
        float menuH = itemsH + 86.0f + 84.0f;
        if (v57) {
            this.z6(canvas, left + 2.0f, 176.0f, left + 480.0f + 2.0f, menuH + 168.0f + 8.0f, radius, 0x55000000);
        }
        float menuRight = left + 480.0f;
        float menuBottom = 168.0f + menuH;
        this.z6(canvas, left, 168.0f, menuRight, menuBottom, radius, panelColor);
        this.C5(canvas, new RectF(left, 168.0f, menuRight, menuBottom), radius, 0x22ffffff, 1.5f);
        this.i6(this.N3, "bmenu:panel", new RectF(left, 168.0f, menuRight, menuBottom), null);
        this.f8(canvas, "Menu", left + 28.0f, 224.0f, 28.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
        for (int i = 0; i < 7; i++) {
            RectF itemRect = new RectF(left + 10.0f, (float) i * 64.0f + 246.0f, menuRight - 10.0f, (float) (i + 1) * 64.0f + 246.0f);
            this.w0(canvas, this.N3, "bmenu:" + i, itemRect, itemRadius, 0, this.l, new t3(i, browser, this));
            this.M1(canvas, menuItems[i][1], itemRect.left + 30.0f, itemRect.centerY(), 26.0f, this.h);
            this.f8(canvas, menuItems[i][0], 62.0f + itemRect.left, itemRect.centerY() + 8.0f, 23.0f, this.f, this.z1, Paint.Align.LEFT, 0.0f);
            if (">".equals(menuItems[i][2])) {
                this.M1(canvas, "chevron_right_filled_24", itemRect.right - 28.0f, itemRect.centerY(), 26.0f, this.h);
            } else if ("chk".equals(menuItems[i][2])) {
                this.M1(canvas, "check_alt_filled_24", itemRect.right - 28.0f, itemRect.centerY(), 26.0f, this.j);
            }
        }
        float dividerY = 246.0f + itemsH + 8.0f;
        this.w1.setColor(this.k);
        float zoomRight = menuRight - 20.0f;
        canvas.drawRect(left + 20.0f, dividerY - 4.0f, zoomRight, dividerY - 3.0f, this.w1);
        lastY = dividerY + 44.0f;
        this.f8(canvas, "Zoom", left + 30.0f, lastY, 24.0f, this.f, this.z1, Paint.Align.LEFT, 0.0f);
        float zoomTop = dividerY + 10.0f;
        float zoomBottom = dividerY + 64.0f;
        RectF zoomOutRect = new RectF(menuRight - 246.0f, zoomTop, menuRight - 188.0f, zoomBottom);
        RectF zoomInRect = new RectF(menuRight - 78.0f, zoomTop, zoomRight, zoomBottom);
        this.w0(canvas, this.N3, "bzoom:-", zoomOutRect, 28.0f, this.e, this.l, new v3(2, browser, this));
        this.w0(canvas, this.N3, "bzoom:+", zoomInRect, 28.0f, this.e, this.l, new v3(3, browser, this));
        this.f8(canvas, "\u2212", zoomOutRect.centerX(), zoomOutRect.centerY() + 9.0f, 28.0f, this.f, this.A1, Paint.Align.CENTER, 0.0f);
        this.f8(canvas, "+", zoomInRect.centerX(), zoomInRect.centerY() + 9.0f, 28.0f, this.f, this.A1, Paint.Align.CENTER, 0.0f);
        lastText = browser.k + "%";
        lastX = (zoomOutRect.right + zoomInRect.left) / 2.0f;
        lastColor = this.f;
        lastFont = this.z1;
        lastAlign = Paint.Align.CENTER;
    } else {
        String title;
        if (menu == 2) {
            title = "Bookmarks";
        } else {
            title = menu == 3 ? "History" : "Downloads";
        }
        ArrayList rows = new ArrayList();
        if (this.h9 == 2 || this.h9 == 3) {
            ArrayList saved = f0.m(this.a1, this.h9 == 2 ? "browser_bookmarks" : "browser_history");
            int savedCount = saved.size();
            for (int i = 0; i < savedCount; i++) {
                String[] entry = (String[]) saved.get(i);
                String name = entry[0];
                String url = entry[1];
                String label;
                if (f0.k(url)) {
                    label = "";
                } else {
                    try {
                        String host = Uri.parse(url).getHost();
                        label = host == null ? url : host.toLowerCase(Locale.ROOT);
                    } catch (Exception ignored) {
                        label = url;
                    }
                }
                rows.add(new String[]{name, label, entry[1], ""});
            }
        } else {
            HashSet activeFiles = new HashSet();
            Iterator iterator = f0.w.iterator();
            while (iterator.hasNext()) {
                b0 download = (b0) iterator.next();
                if (!download.e || download.f) {
                    if (download.b != null) {
                        activeFiles.add(download.b);
                    }
                    String status, progressText;
                    if (download.f) {
                        status = "Download failed";
                        progressText = "";
                    } else if (download.d <= 0L) {
                        status = "Downloading\u2026 " + Formatter.formatShortFileSize(this.X0, download.c);
                        progressText = "-1";
                    } else {
                        int percent = Math.min(100, Math.max(0, Math.round(download.a() * 100.0f)));
                        String doneText = Formatter.formatShortFileSize(this.X0, download.c);
                        String sizeText = Formatter.formatShortFileSize(this.X0, download.d);
                        status = doneText + " / " + sizeText + " \u00b7 " + percent + "%";
                        progressText = String.valueOf(download.a());
                    }
                    rows.add(new String[]{download.a, status, download.b == null ? "" : download.b, progressText});
                }
            }
            File[] files = new File(Environment.getExternalStorageDirectory(), "Download").listFiles();
            if (files != null) {
                Arrays.sort(files, new n(8));
                for (int i = 0; i < files.length; i++) {
                    File file = files[i];
                    if (file.isFile() && !activeFiles.contains(file.getPath())) {
                        rows.add(new String[]{file.getName(), Formatter.formatShortFileSize(this.X0, file.length()), file.getPath(), ""});
                    }
                }
            }
        }
        int rowCount = Math.min(rows.size(), 9);
        float panelH = Math.min(h - 168.0f - 16.0f, (float) Math.max(1, rowCount) * 78.0f + 96.0f + 16.0f);
        if (v57) {
            this.z6(canvas, left + 2.0f, 176.0f, left + 480.0f + 2.0f, 168.0f + panelH + 8.0f, radius, 0x55000000);
        }
        float right = left + 480.0f;
        float bottom = 168.0f + panelH;
        this.z6(canvas, left, 168.0f, right, bottom, radius, panelColor);
        this.C5(canvas, new RectF(left, 168.0f, right, bottom), radius, 0x22ffffff, 1.5f);
        this.i6(this.N3, "bmenu:panel", new RectF(left, 168.0f, right, bottom), null);
        RectF backRect = new RectF(left + 12.0f, 182.0f, left + 78.0f, 248.0f);
        this.w0(canvas, this.N3, "bmenu:back", backRect, 33.0f, 0, this.l, new x3(this, 5));
        this.M1(canvas, "arrow_left_filled_24", backRect.centerX(), backRect.centerY(), 30.0f, this.f);
        this.f8(canvas, title, left + 90.0f, 226.0f, 28.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
        if (this.h9 == 3 && !rows.isEmpty()) {
            RectF clearRect = new RectF(right - 122.0f, 192.0f, right - 18.0f, 238.0f);
            this.w0(canvas, this.N3, "bhist:clear", clearRect, 22.0f, this.e, this.l, new v3(4, browser, this));
            this.f8(canvas, "Clear", clearRect.centerX(), clearRect.centerY() + 7.0f, 20.0f, this.f, this.A1, Paint.Align.CENTER, 0.0f);
        }
        if (!rows.isEmpty()) {
            int i = 0;
            while (true) {
                if (i >= rowCount) {
                    return;
                }
                String[] row = (String[]) rows.get(i);
                boolean downloading;
                if (row.length <= 3) {
                    downloading = false;
                } else {
                    String rowProgress = row[3];
                    downloading = rowProgress != null && !rowProgress.isEmpty();
                }
                RectF rowRect = new RectF(left + 10.0f, (float) i * 78.0f + 258.0f, right - 10.0f, (float) (i + 1) * 78.0f + 258.0f);
                this.w0(canvas, this.N3, "blist:" + i, rowRect, itemRadius, 0, this.l, new x0(this, downloading, row, browser, 4));
                this.f8(canvas, row[0], rowRect.left + 20.0f, rowRect.top + 30.0f, 22.0f, this.f, this.z1, Paint.Align.LEFT, rowRect.width() - (float) (this.h9 == 2 ? 100 : 40));
                this.f8(canvas, row[1], rowRect.left + 20.0f, 56.0f + rowRect.top, 18.0f, downloading ? 0xff66d1ff : this.h, this.z1, Paint.Align.LEFT, rowRect.width() - 100.0f);
                if (downloading) {
                    float barLeft = rowRect.left + 20.0f;
                    float barRight = rowRect.right - 20.0f;
                    float barTop = rowRect.bottom - 10.0f;
                    float barBottom = barTop + 6.0f;
                    this.z6(canvas, barLeft, barTop, barRight, barBottom, 3.0f, 0x33ffffff);
                    float progress;
                    try {
                        progress = Float.parseFloat(row[3]);
                    } catch (Throwable ignored) {
                        progress = -1.0f;
                    }
                    if (progress >= 0.0f) {
                        this.z6(canvas, barLeft, barTop, Math.max(8.0f, Math.min(1.0f, progress) * (barRight - barLeft)) + barLeft, barBottom, 3.0f, this.i);
                    } else {
                        float barW = barRight - barLeft;
                        float pulseW = 0.3f * barW;
                        float pulseX = (barW - pulseW) * (float) (this.F1 * 0.7 % 1.0) + barLeft;
                        this.z6(canvas, pulseX, barTop, pulseX + pulseW, barBottom, 3.0f, this.i);
                        this.R4(this.N3);
                    }
                }
                if (this.h9 == 2) {
                    RectF removeRect = new RectF(rowRect.right - 64.0f, rowRect.centerY() - 26.0f, rowRect.right - 12.0f, rowRect.centerY() + 26.0f);
                    this.w0(canvas, this.N3, "bmark:x" + i, removeRect, 26.0f, 0, this.l, new y3(this, browser, row, 0));
                    this.M1(canvas, "close_filled_24", removeRect.centerX(), removeRect.centerY(), 26.0f, this.h);
                }
                i = i + 1;
            }
        }
        int emptyMenu = this.h9;
        if (emptyMenu == 2) {
            lastText = "No bookmarks yet";
        } else {
            lastText = emptyMenu == 3 ? "No history yet" : "No downloads yet";
        }
        lastColor = this.h;
        lastX = left + 30.0f;
        lastY = 308.0f;
        lastFont = this.z1;
        lastAlign = Paint.Align.LEFT;
    }
    this.f8(canvas, lastText, lastX, lastY, 23.0f, lastColor, lastFont, lastAlign, 0.0f);
}
