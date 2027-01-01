// FRAGMENT
// Draws the Sharing / Camera window: Cast, Take Photo, Record Video and Go Live tiles, countdown, and the recent captures (v17, v44/v50/v1 and v57 layouts).
// Suggested name: drawSharingPage. U3.b = list of captures (E1: a file, b is video, c date, d duration in ms, e thumbnail). J7 = capture with open menu, Q3/T3 = pending countdown.
public final void I2(Canvas canvas, float w, float h) {
    if (this.x4()) {
        // LEFT OUT: Steam
        return;
    }
    if (this.A4()) {
        canvas.save();
        canvas.clipRect(0.0f, 0.0f, 310.0f, h);
        this.z6(canvas, 0.0f, 0.0f, 334.0f, h, 16.0f, this.d);
        canvas.restore();
        this.w1.setColor(0x16ffffff);
        canvas.drawRect(309.0f, 0.0f, 310.0f, h, this.w1);
        this.f8(canvas, "Sharing", 34.0f, 64.0f, 34.0f, this.f, this.A1, Paint.Align.LEFT, 260.0f);
        RectF navRect = new RectF(18.0f, 96.0f, 292.0f, 152.0f);
        this.z6(canvas, navRect.left, navRect.top, navRect.right, navRect.bottom, 8.0f, this.i);
        this.f8(canvas, "Sharing", navRect.left + 20.0f, navRect.centerY() + 8.0f, 22.0f, -1, this.A1, Paint.Align.LEFT, navRect.width() - 32.0f);
        float right = w - 40.0f;
        if (this.Q3 != 0) {
            this.f8(canvas, "Starting in " + Math.max(1, 3 - (int) (this.F1 - this.T3)) + "\u2026", right, 56.0f, 22.0f, this.j, this.A1, Paint.Align.RIGHT, 0.0f);
        }
        boolean recording = this.t4();
        float contentW = right - 348.0f;
        float tileW = (contentW - 60.0f) / 4.0f;
        String[] labels = new String[]{"Cast", "Take Photo", recording ? "Stop Recording" : "Record Video", "Go Live"};
        String[] icons = new String[]{"headset_casting_filled_24", "camera_filled_24", recording ? "stop_circle_filled_24" : "video_capture_filled_24", "video_camera_filled_24"};
        String[] ids = new String[]{"v17sh:cast", "v17sh:photo", "v17sh:rec", "v17sh:live"};
        Runnable[] actions = new Runnable[]{new I3(this, 17), new f3(this, 15), new z0(this, 26), new H3(this, 22)};
        for (int i = 0; i < 4; i++) {
            float x = (tileW + 20.0f) * (float) i + 348.0f;
            RectF tile = new RectF(x, 76.0f, x + tileW, 242.0f);
            boolean active = i == 2 && recording;
            this.w0(canvas, this.N3, ids[i], tile, 10.0f, active ? 0xffb92328 : this.e, active ? 0xffd9383e : this.l, actions[i]);
            this.M1(canvas, icons[i], tile.centerX(), tile.centerY() - 18.0f, 40.0f, -1);
            this.f8(canvas, labels[i], tile.centerX(), tile.bottom - 26.0f, 20.0f, -1, this.A1, Paint.Align.CENTER, tileW - 16.0f);
        }
        this.f8(canvas, "Recents", 348.0f, 300.0f, 24.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
        List captures = this.U3.b;
        float thumbW = (contentW - 40.0f) / 3.0f;
        float thumbH = 9.0f * thumbW / 16.0f;
        if (captures.isEmpty()) {
            this.f8(canvas, "Take a photo or video to see it here.", 348.0f, 368.0f, 21.0f, this.h, this.z1, Paint.Align.LEFT, contentW);
        }
        int i = 0;
        while (true) {
            if (i >= Math.min(6, captures.size())) {
                return;
            }
            float x = (thumbW + 20.0f) * (float) (i % 3) + 348.0f;
            float y = (thumbH + 20.0f) * (float) (i / 3) + 322.0f;
            float bottom = y + thumbH;
            if (bottom > h - 16.0f) {
                return;
            }
            RectF thumb = new RectF(x, y, x + thumbW, bottom);
            this.Z2(canvas, thumb, (E1) captures.get(i), 8.0f);
            String id = "v17cap:" + i;
            if (this.a4(id)) {
                this.C5(canvas, thumb, 8.0f, -1, 3.0f);
            }
            this.i6(this.N3, id, thumb, new k3(this, captures, i, 2));
            i = i + 1;
        }
    }
    if (!this.C4()) {
        this.f8(canvas, "Sharing", w / 2.0f, 60.0f, 28.0f, this.f, this.A1, Paint.Align.CENTER, 0.0f);
        if (this.Q3 != 0) {
            this.f8(canvas, "Starting in " + Math.max(1, 3 - (int) (this.F1 - this.T3)) + "\u2026", w - 40.0f, 60.0f, 24.0f, this.j, this.A1, Paint.Align.RIGHT, 0.0f);
        }
        float contentW = w - 80.0f;
        float tileW = (contentW - 40.0f) / 3.0f;
        boolean recording = this.t4();
        String[][] tiles = new String[][]{new String[]{"headset_casting_filled_24", "Cast", "share:cast"}, new String[]{"camera_filled_24", "Take Photo", "share:photo"}, new String[]{recording ? "stop_circle_filled_24" : "video_capture_filled_24", recording ? "Stop Recording" : "Record Video", "share:video"}};
        Runnable[] actions = new Runnable[]{new f3(this, 14), new f3(this, 15), new z0(this, 26)};
        for (int i = 0; i < 3; i++) {
            float x = (tileW + 20.0f) * (float) i + 40.0f;
            RectF tile = new RectF(x, 96.0f, x + tileW, 266.0f);
            this.w0(canvas, this.N3, tiles[i][2], tile, 8.0f, i != 2 || !recording ? this.e : this.i, this.l, actions[i]);
            this.M1(canvas, tiles[i][0], tile.left + 44.0f, tile.top + 46.0f, 40.0f, this.f);
            this.f8(canvas, tiles[i][1], tile.left + 24.0f, tile.bottom - 30.0f, 28.0f, this.f, this.z1, Paint.Align.LEFT, tile.width() - 40.0f);
        }
        this.f8(canvas, "Recent", 40.0f, 330.0f, 26.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
        List captures = this.U3.b;
        float thumbW = (contentW - 60.0f) / 4.0f;
        float thumbH = 9.0f * thumbW / 16.0f;
        if (captures.isEmpty()) {
            this.f8(canvas, o0.a() ? "Photos and videos you take show up here." : "Allow \"All files access\" in Settings \u203a Security to see captures here.", 40.0f, 406.0f, 24.0f, this.h, this.z1, Paint.Align.LEFT, contentW);
        }
        int i = 0;
        while (true) {
            if (i >= Math.min(8, captures.size())) {
                return;
            }
            float x = (thumbW + 20.0f) * (float) (i % 4) + 40.0f;
            float y = (thumbH + 20.0f) * (float) (i / 4) + 356.0f;
            RectF thumb = new RectF(x, y, x + thumbW, y + thumbH);
            String id = "cap:" + i;
            this.Z2(canvas, thumb, (E1) captures.get(i), 8.0f);
            if (this.a4(id)) {
                this.C5(canvas, thumb, 8.0f, this.j, 4.0f);
            }
            this.i6(this.N3, id, thumb, new k3(this, captures, i, 0));
            i = i + 1;
        }
    }
    boolean light = this.a1.getInt("theme", 0) == 1;
    if (this.Q3 != 0) {
        this.f8(canvas, "Starting in " + Math.max(1, 3 - (int) (this.F1 - this.T3)) + "\u2026", 30.0f, 44.0f, 21.0f, this.j, this.A1, Paint.Align.LEFT, 0.0f);
    }
    float right = w - 30.0f;
    RectF settingsRect = new RectF(right - 144.0f, 14.0f, right, 54.0f);
    this.w0(canvas, this.N3, "cam57:set", settingsRect, 20.0f, 0, this.l, new I3(this, 21));
    this.M1(canvas, "settings_filled_24", settingsRect.left + 26.0f, settingsRect.centerY(), 22.0f, this.f);
    this.f8(canvas, "Settings", settingsRect.left + 48.0f, settingsRect.centerY() + 7.0f, 19.0f, this.f, this.A1, Paint.Align.LEFT, 90.0f);
    float contentW = w - 60.0f;
    float tileW = (contentW - 48.0f) / 4.0f;
    boolean recording = this.t4();
    String[] labels = new String[]{"Cast", "Take Photo", recording ? "Stop Recording" : "Record Video", "Go Live"};
    String[] ids = new String[]{"share:cast", "share:photo", "share:video", "share:live"};
    String[] icons = new String[]{"headset_casting_filled_24", "camera_filled_24", recording ? "stop_circle_filled_24" : "video_capture_filled_24", null};
    Runnable[] actions = new Runnable[]{new I3(this, 22), new f3(this, 15), new z0(this, 26), new I3(this, 23)};
    int tileColor = light ? 0xffc5cfd8 : 0xff2b3b45;
    int tileHover = light ? 0xffb6c3ce : 0xff394d59;
    for (int i = 0; i < 4; i++) {
        float x = (tileW + 16.0f) * (float) i + 30.0f;
        RectF tile = new RectF(x, 66.0f, x + tileW, 226.0f);
        boolean active = i == 2 && recording;
        this.w0(canvas, this.N3, ids[i], tile, 18.0f, active ? 0xffb92328 : tileColor, active ? 0xffd9383e : tileHover, actions[i]);
        float pressScale = this.T5(this.N3, ids[i]);
        canvas.save();
        canvas.scale(pressScale, pressScale, tile.centerX(), tile.centerY());
        String icon = icons[i];
        if (icon == null) {
            float tileLeft = tile.left;
            float tileTop = tile.top;
            RectF liveRect = new RectF(tileLeft + 18.0f, tileTop + 22.0f, tileLeft + 58.0f, tileTop + 46.0f);
            this.z6(canvas, liveRect.left, liveRect.top, liveRect.right, liveRect.bottom, 5.0f, this.f);
            this.f8(canvas, "LIVE", liveRect.centerX(), liveRect.centerY() + 4.5f, 12.5f, tileColor, this.A1, Paint.Align.CENTER, 0.0f);
        } else {
            this.M1(canvas, icon, tile.left + 32.0f, tile.top + 34.0f, 28.0f, active ? -1 : this.f);
        }
        this.f8(canvas, labels[i], tile.left + 20.0f, tile.bottom - 24.0f, 22.0f, active ? -1 : this.f, this.z1, Paint.Align.LEFT, tileW - 36.0f);
        canvas.restore();
    }
    this.f8(canvas, "Recents", 30.0f, 264.0f, 21.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
    List captures = this.U3.b;
    float listBottom = h - 10.0f;
    if (captures.isEmpty()) {
        this.f8(canvas, o0.a() ? "Photos and videos you take show up here." : "Allow \"All files access\" in Settings \u203a Security to see captures here.", 30.0f, 326.0f, 21.0f, this.h, this.z1, Paint.Align.LEFT, contentW);
        return;
    }
    float thumbH = tileW * 9.0f / 16.0f;
    int count = captures.size();
    float rowH = thumbH + 16.0f;
    float maxScroll = Math.max(0.0f, (float) ((count + 4) / 4) * rowH - 16.0f - (listBottom - 282.0f) + 16.0f);
    this.i2 = maxScroll;
    this.h2 = Math.max(0.0f, Math.min(this.h2, maxScroll));
    RectF scrollRect = new RectF(0.0f, 278.0f, w, listBottom);
    this.i6(this.N3, "scroll", scrollRect, null).j = true;
    int hitStart = a.c(this.i1[this.N3], canvas, scrollRect);
    int menuIndex = -1;
    E1 menuCapture = null;
    int n = 0;
    RectF menuAnchor = null;
    for (; n < count + 1; n++) {
        float x = (tileW + 16.0f) * (float) (n % 4) + 30.0f;
        float y = (float) (n / 4) * rowH + 282.0f - this.h2;
        float bottom = y + thumbH;
        if (!(bottom < 278.0f) && !(y > listBottom)) {
            RectF thumb = new RectF(x, y, x + tileW, bottom);
            if (n == captures.size()) {
                this.w0(canvas, this.N3, "cap:viewall", thumb, 16.0f, tileColor, tileHover, new I3(this, 24));
                this.f8(canvas, "View All", thumb.centerX(), thumb.centerY() + 7.0f, 20.0f, this.f, this.A1, Paint.Align.CENTER, 0.0f);
            } else {
                E1 capture = (E1) captures.get(n);
                String id = "cap:" + n;
                canvas.save();
                Path clip = new Path();
                clip.addRoundRect(thumb, 16.0f, 16.0f, Path.Direction.CW);
                canvas.clipPath(clip);
                Bitmap bitmap = capture.e;
                if (bitmap == null || bitmap.isRecycled()) {
                    this.w1.setColor(0xff132028);
                    canvas.drawRect(thumb, this.w1);
                    this.M1(canvas, capture.b ? "video_capture_filled_24" : "camera_filled_24", thumb.centerX(), thumb.centerY() - 12.0f, 34.0f, 0x55ffffff);
                } else {
                    this.t1(canvas, thumb, capture.e, 0.0f);
                }
                this.w1.setColor(-1);
                float gradientBottom = thumb.bottom;
                this.w1.setShader(new LinearGradient(0.0f, gradientBottom - 76.0f, 0.0f, gradientBottom, 0, 0xd80a1218, Shader.TileMode.CLAMP));
                float thumbBottom = thumb.bottom;
                canvas.drawRect(thumb.left, thumbBottom - 76.0f, thumb.right, thumbBottom, this.w1);
                this.w1.setShader(null);
                canvas.restore();
                if (capture.b) {
                    long seconds = Math.max(1L, capture.d / 1000L);
                    String duration = String.format(Locale.US, "%d:%02d", new Object[]{Long.valueOf(seconds / 60L), Long.valueOf(seconds % 60L)});
                    float badgeW = this.X4(duration, 13.5f, this.A1) + 16.0f;
                    float badgeX = thumb.left + 10.0f;
                    float thumbTop = thumb.top;
                    this.z6(canvas, badgeX, thumbTop + 10.0f, badgeX + badgeW, thumbTop + 32.0f, 6.0f, 0xb8091217);
                    this.f8(canvas, duration, badgeW / 2.0f + (thumb.left + 10.0f), thumb.top + 25.5f, 13.5f, -1, this.A1, Paint.Align.CENTER, 0.0f);
                    this.w1.setColor(0x99000000);
                    canvas.drawCircle(thumb.centerX(), thumb.centerY() - 6.0f, 22.0f, this.w1);
                    this.M1(canvas, "play_circle_filled_24", thumb.centerX(), thumb.centerY() - 6.0f, 32.0f, -1);
                }
                if (this.a4(id)) {
                    this.z6(canvas, thumb.left, thumb.top, thumb.right, thumb.bottom, 16.0f, 0x16ffffff);
                    this.C5(canvas, thumb, 16.0f, 0xff0a84ff, 3.2f);
                }
                this.i6(this.N3, id, new RectF(thumb), new k3(this, captures, n, 3));
                File file = capture.a;
                String fileName = file == null ? "Capture" : file.getName();
                int dot = fileName.lastIndexOf(46);
                String title = dot <= 0 ? fileName : fileName.substring(0, dot);
                if (title.startsWith("com.")) {
                    String[] parts = title.split("-");
                    if (parts.length > 0) {
                        s app = this.D3(parts[0]);
                        title = app == null ? title : app.b;
                    }
                }
                this.f8(canvas, title, thumb.left + 14.0f, thumb.bottom - 30.0f, 15.5f, -1, this.A1, Paint.Align.LEFT, thumb.width() - 56.0f);
                this.f8(canvas, "Synced", thumb.left + 14.0f, thumb.bottom - 12.0f, 13.5f, 0xffb0bec8, this.z1, Paint.Align.LEFT, thumb.width() - 56.0f);
                float thumbRight = thumb.right;
                float thumbBottom2 = thumb.bottom;
                RectF moreRect = new RectF(thumbRight - 40.0f, thumbBottom2 - 44.0f, thumbRight - 4.0f, thumbBottom2 - 4.0f);
                this.w0(canvas, this.N3, "capm:" + n, moreRect, 18.0f, 0, 0x36ffffff, new F3(this, n, 9));
                this.M1(canvas, "more_vertical_filled_24", moreRect.centerX(), moreRect.centerY(), 20.0f, -1);
                if (this.J7 == n) {
                    menuIndex = n;
                    menuCapture = capture;
                    menuAnchor = new RectF(moreRect);
                }
            }
        }
    }
    canvas.restore();
    this.D0(this.N3, hitStart, scrollRect);
    if (menuAnchor != null) {
        if (menuCapture != null) {
            this.i6(this.N3, "capm:dismiss", new RectF(0.0f, 0.0f, w, h), new I3(this, 25));
            float menuLeft = Math.min(w - 210.0f - 18.0f, Math.max(18.0f, menuAnchor.right - 210.0f));
            float menuAbove = menuAnchor.top - 158.0f - 6.0f;
            float menuTop = menuAbove < 282.0f ? Math.min(h - 158.0f - 12.0f, menuAnchor.bottom + 6.0f) : menuAbove;
            float menuRight = menuLeft + 210.0f;
            float menuBottom = 158.0f + menuTop;
            this.z6(canvas, menuLeft, menuTop, menuRight, menuBottom, 24.0f, this.o);
            this.C5(canvas, new RectF(menuLeft, menuTop, menuRight, menuBottom), 24.0f, 0x24ffffff, 1.3f);
            String[] menuItems = new String[]{"View", "Open in Files", "Delete"};
            int i = 0;
            while (true) {
                if (i >= 3) {
                    return;
                }
                float itemsTop = menuTop + 8.0f;
                RectF itemRect = new RectF(menuLeft + 8.0f, (float) (i * 48) + itemsTop, menuRight - 8.0f, itemsTop + (float) ((i + 1) * 48));
                this.w0(canvas, this.N3, "capm:o:" + i, itemRect, 16.0f, 0, this.l, new m0(this, i, captures, menuIndex, menuCapture));
                this.f8(canvas, menuItems[i], itemRect.left + 16.0f, 6.5f + itemRect.centerY(), 18.0f, i == 2 ? 0xffff6b6b : this.f, this.z1, Paint.Align.LEFT, 178.0f);
                i = i + 1;
            }
        }
    }
}
