// FRAGMENT
// Draws the suggestion list under the URL field: bookmarks and history (at most 3), well-known sites (to 4), search suggestions m9 (to 6), then the typed text.
// Suggested name: drawUrlSuggestions. A row is {label, detail, target, "1" for a search}.
public final void p1(Canvas canvas, RectF urlRect, f0 browser) {
    String typed = this.L3.toString().trim();
    String query = typed.toLowerCase(Locale.ROOT);
    ArrayList rows = new ArrayList();
    HashSet seen = new HashSet();
    ArrayList saved = new ArrayList();
    saved.addAll(f0.m(this.a1, "browser_bookmarks"));
    saved.addAll(f0.m(this.a1, "browser_history"));
    int savedCount = saved.size();
    for (int i = 0; i < savedCount; i++) {
        String[] entry = (String[]) saved.get(i);
        if (rows.size() >= 3) {
            break;
        }
        if (entry != null && entry.length >= 2) {
            String rawUrl = entry[1];
            if (rawUrl != null && !f0.k(rawUrl)) {
                String entryTitle = entry[0];
                String url = entry[1].trim();
                String shortUrl = url.replaceFirst("^https?://(www\\.)?", "");
                if ((query.isEmpty() || shortUrl.toLowerCase(Locale.ROOT).contains(query) || (entryTitle == null ? "" : entryTitle.trim()).toLowerCase(Locale.ROOT).contains(query)) && seen.add(url.toLowerCase(Locale.ROOT))) {
                    rows.add(new String[]{shortUrl, url, url, "0"});
                }
            }
        }
    }
    if (!query.isEmpty() && rows.size() < 4) {
        String[] knownSites = new String[]{"sidequestvr.com", "youtube.com", "itch.io", "moonrider.xyz", "github.com", "reddit.com", "twitch.tv", "google.com", "wikipedia.org"};
        for (int i = 0; i < 9; i++) {
            String site = knownSites[i];
            if (rows.size() >= 4) {
                break;
            }
            if (site.contains(query) && seen.add("https://" + site + "/")) {
                rows.add(new String[]{site, "https://" + site + "/", "https://".concat(site), "0"});
            }
        }
    }
    if (!query.isEmpty()) {
        Iterator iterator = this.m9.iterator();
        while (iterator.hasNext()) {
            String suggestion = (String) iterator.next();
            if (rows.size() >= 6) {
                break;
            }
            if (seen.add("g:" + suggestion.toLowerCase(Locale.ROOT))) {
                rows.add(new String[]{suggestion, "", suggestion, "1"});
            }
        }
        if (seen.add("g:".concat(query))) {
            rows.add(new String[]{typed, "", typed, "1"});
        }
    }
    if (!rows.isEmpty()) {
        float top = urlRect.bottom + 8.0f;
        RectF panel = new RectF(urlRect.left, top, urlRect.right, (float) rows.size() * 58.0f + 16.0f + top);
        boolean v57 = this.C4();
        float radius = (float) (v57 ? 16 : 6) * 2.0f;
        int panelColor = v57 ? this.o : 0xf52a2c30;
        this.z6(canvas, panel.left + 3.0f, panel.top + 8.0f, panel.right + 3.0f, panel.bottom + 8.0f, radius, 0x66000000);
        this.z6(canvas, panel.left, panel.top, panel.right, panel.bottom, radius, panelColor);
        this.C5(canvas, panel, radius, 0x2cffffff, 1.5f);
        float y = panel.top + 8.0f;
        int i = 0;
        while (true) {
            if (i >= rows.size()) {
                return;
            }
            String[] row = (String[]) rows.get(i);
            float nextY = y + 58.0f;
            RectF rowRect = new RectF(panel.left + 8.0f, y, panel.right - 8.0f, nextY);
            String id = "bsug:" + i;
            if (this.a4(id)) {
                float rowL = rowRect.left;
                float rowT = rowRect.top;
                float rowR = rowRect.right;
                float rowB = rowRect.bottom;
                int hoverColor = v57 ? this.l : 0xff3e4147;
                this.z6(canvas, rowL, rowT, rowR, rowB, (float) (v57 ? 10 : 4) * 2.0f, hoverColor);
            }
            if ("1".equals(row[3])) {
                this.f8(canvas, row[0], rowRect.left + 20.0f, rowRect.centerY() + 8.0f, 22.0f, 0xfff0f0f0, this.z1, Paint.Align.LEFT, rowRect.width() - 80.0f);
                this.M1(canvas, "search_filled_24", rowRect.right - 28.0f, rowRect.centerY(), 24.0f, 0xffa5a5a5);
            } else {
                float labelW = rowRect.width() * 0.56f;
                this.f8(canvas, row[0], rowRect.left + 20.0f, rowRect.centerY() + 8.0f, 22.0f, 0xfff0f0f0, this.A1, Paint.Align.LEFT, labelW);
                this.f8(canvas, row[1], rowRect.right - 20.0f, rowRect.centerY() + 8.0f, 19.0f, 0xffa5a5a5, this.z1, Paint.Align.RIGHT, rowRect.width() - labelW - 52.0f);
            }
            this.i6(this.N3, id, rowRect, new y3(this, browser, row, 1));
            i = i + 1;
            if (i < rows.size()) {
                this.w1.setColor(0x16ffffff);
                canvas.drawRect(panel.left + 20.0f, nextY - 1.0f, panel.right - 20.0f, nextY, this.w1);
            }
            y = nextY;
        }
    }
}
