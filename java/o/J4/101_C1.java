// FRAGMENT
// Draws the virtual environment settings: 3-column grid of homes with Active badge, menu for custom ones (index 12 and up) and the add tile, or the APK chooser (Q6). Returns the y below the content.
// Suggested name: drawEnvironmentSettings. Z4 = preview pictures, U6 = open menu, R6 = APKs found, S6 = APK being added, T6 = error text.
public final float C1(Canvas canvas, float left, float right, float top) {
    if (this.Q6) {
        float contentW = right - left;
        float y = this.v8(canvas, "Choose a home environment APK on your headset. Put it in the Download folder first, for example by downloading it in the Browser or copying it from a computer.", left, top + 34.0f, contentW, 23.0f, this.h, 32.0f) + 12.0f;
        String installing = this.S6;
        ArrayList apks = this.R6;
        float extra;
        if (installing == null) {
            if (this.T6 != null) {
                this.f8(canvas, this.T6, left, y + 34.0f, 23.0f, 0xffff5b5b, this.z1, Paint.Align.LEFT, contentW);
                y = y + 56.0f;
            }
            L153: {
                if (apks == null) {
                    this.f8(canvas, "Looking for environment APKs\u2026", left, y + 40.0f, 24.0f, this.h, this.z1, Paint.Align.LEFT, contentW);
                    y = y + 70.0f;
                } else if (apks.isEmpty()) {
                    this.f8(canvas, "No environment APKs found in Download.", left, y + 40.0f, 24.0f, this.f, this.z1, Paint.Align.LEFT, contentW);
                    y = y + 70.0f;
                } else {
                    int i = 0;
                    while (true) {
                        if (i >= apks.size() || i >= 12) {
                            break L153;
                        }
                        File apk = (File) apks.get(i);
                        float nextY = this.y6(canvas, y, left, right, apk.getName().replaceAll("(?i)\\.apk$", ""), String.format(Locale.US, "%.0f MB", new Object[]{Double.valueOf((double) apk.length() / 1000000.0)}), 0.0f);
                        this.M5(canvas, "envapk:" + i, right, y, "Add", new w3(this, apk, 20));
                        i = i + 1;
                        y = nextY;
                    }
                }
            }
            this.R7(canvas, "envapk:cancel", new RectF(left, y + 24.0f, 240.0f + left, 100.0f + y), "Cancel", false, new k4(this, 13));
            extra = 120.0f;
        } else {
            this.f8(canvas, "Adding " + installing.replaceAll("(?i)\\.apk$", "") + "\u2026", left, y + 40.0f, 26.0f, this.f, this.A1, Paint.Align.LEFT, contentW);
            this.f8(canvas, "This can take a minute.", left, y + 76.0f, 22.0f, this.h, this.z1, Paint.Align.LEFT, contentW);
            extra = 110.0f;
        }
        return y + extra;
    }
    boolean v57 = this.C4();
    float gridTop;
    if (v57) {
        RectF infoRect = new RectF(left, top + 8.0f, right, top + 98.0f);
        this.z6(canvas, infoRect.left, infoRect.top, infoRect.right, infoRect.bottom, 28.0f, this.e);
        this.M1(canvas, "info_filled_24", infoRect.left + 38.0f, infoRect.centerY(), 28.0f, this.f);
        this.v8(canvas, "Go to Physical Space settings to adjust Passthrough and switch between your real-world surroundings and a virtual environment. You can also switch in Quick Settings.", infoRect.left + 72.0f, infoRect.top + 36.0f, infoRect.width() - 96.0f, 19.0f, this.h, 26.0f);
        gridTop = top + 118.0f;
    } else {
        gridTop = this.v8(canvas, "Set the default home environment you see in VR when using the universal menu and browsing apps.", left, top + 34.0f, right - left, 23.0f, this.h, 32.0f) + 6.0f;
    }
    float cellW = (right - left - 2.0f * 18.0f) / 3.0f;
    float thumbH = cellW * 0.6f;
    float cellH = thumbH + 84.0f;
    int activeIndex = this.u3();
    boolean virtualHome = this.v3() == 0;
    int count = this.s3();
    float radius = (float) (v57 ? 14 : 4) * 2.0f;
    int shown = 0;
    for (int i = 0; i < count; i++) {
        if (i >= 7 && i < 12) { // LEFT OUT: the homes of Home 1.0, Rift and Steam
            continue;
        }
        float x = (cellW + 18.0f) * (float) (shown % 3) + left;
        float cellY = (cellH + 18.0f) * (float) (shown / 3) + gridTop;
        shown++;
        RectF cell = new RectF(x, cellY, x + cellW, cellY + cellH);
        float cellTop = cell.top;
        RectF thumb = new RectF(cell.left, cellTop, cell.right, cellTop + thumbH);
        String id = "env:" + i;
        if (!v57) {
            this.z6(canvas, cell.left, cell.top, cell.right, cell.bottom, radius, this.e);
        }
        Path clip = a.d(canvas);
        clip.addRoundRect(v57 ? thumb : cell, radius, radius, Path.Direction.CW);
        canvas.clipPath(clip);
        Bitmap bitmap = this.Z4[i];
        if (bitmap == null) {
            this.w1.setColor(v57 ? 0xff142028 : 0xff242424);
            canvas.drawRect(thumb, this.w1);
            this.M1(canvas, "environment_filled_24", thumb.centerX(), thumb.centerY(), 54.0f, 0x66ffffff);
        } else {
            this.t1(canvas, thumb, bitmap, 0.0f);
        }
        if (this.a4(id)) {
            this.w1.setColor(0x18ffffff);
            canvas.drawRect(v57 ? thumb : cell, this.w1);
        }
        canvas.restore();
        if (i == activeIndex && virtualHome) {
            float halfBadge = (this.X4("Active", 20.0f, this.A1) + 66.0f) / 2.0f;
            RectF badge = new RectF(thumb.centerX() - halfBadge, thumb.top + 14.0f, thumb.centerX() + halfBadge, thumb.top + 54.0f);
            this.z6(canvas, badge.left, badge.top, badge.right, badge.bottom, 20.0f, 0xb80e161b);
            this.M1(canvas, "check_circle_filled_24", badge.left + 24.0f, badge.centerY(), 24.0f, this.f);
            this.f8(canvas, "Active", badge.left + 44.0f, badge.centerY() + 7.0f, 20.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
        }
        this.f8(canvas, this.w3(i), (float) (v57 ? 4 : 18) + cell.left, thumb.bottom + 34.0f, 23.0f, this.f, v57 ? this.A1 : this.z1, Paint.Align.LEFT, cellW - (float) (i < 12 ? 20 : 68));
        String source;
        if (i >= 12) {
            source = "Custom";
        } else {
            source = v57 ? "Meta Quest" : "Oculus";
        }
        this.f8(canvas, source, (float) (v57 ? 4 : 18) + cell.left, 64.0f + thumb.bottom, 19.0f, this.h, this.z1, Paint.Align.LEFT, 0.0f);
        if (this.a4(id)) {
            this.C5(canvas, v57 ? thumb : cell, radius, v57 ? this.j : 0xff1c6cf0, 4.0f);
        }
        this.i6(this.N3, id, new RectF(cell), new b4(this, i, 6));
        if (i >= 12) {
            float cellRight = cell.right;
            float thumbBottom = thumb.bottom;
            RectF moreRect = new RectF(cellRight - 54.0f, thumbBottom + 14.0f, cellRight - 8.0f, thumbBottom + 62.0f);
            this.w0(canvas, this.N3, "env:more:" + i, moreRect, 20.0f, this.U6 == i ? this.l : 0, this.l, new b4(this, i, 7));
            this.M1(canvas, "more_vertical_filled_24", moreRect.centerX(), moreRect.centerY(), 24.0f, this.f);
            if (this.U6 == i) {
                float cellRight2 = cell.right;
                float moreTop = moreRect.top;
                RectF deleteRect = new RectF(cellRight2 - 196.0f, moreTop - 58.0f, cellRight2 - 8.0f, moreTop - 6.0f);
                this.w0(canvas, this.N3, "env:del:" + i, deleteRect, 12.0f, this.o, 0xffff5b5b, new b4(this, i, 8));
                this.M1(canvas, "trash_filled_24", deleteRect.left + 26.0f, deleteRect.centerY(), 22.0f, this.f);
                this.f8(canvas, "Delete Home", deleteRect.left + 50.0f, deleteRect.centerY() + 7.0f, 19.0f, this.f, this.A1, Paint.Align.LEFT, deleteRect.width() - 60.0f);
            }
        }
    }
    boolean canAdd = count < 256;
    count = shown;
    if (canAdd) {
        float addX = (cellW + 18.0f) * (float) (count % 3) + left;
        float addY = (cellH + 18.0f) * (float) (count / 3) + gridTop;
        RectF addRect = new RectF(addX, addY, addX + cellW, addY + cellH);
        boolean addHover = this.a4("env:add");
        this.z6(canvas, addRect.left, addRect.top, addRect.right, addRect.bottom, 8.0f, addHover ? this.l : this.e);
        this.C5(canvas, addRect, 8.0f, addHover ? 0xff1c6cf0 : this.k, 4.0f);
        this.M1(canvas, "add_filled_24", addRect.centerX(), 0.5f * thumbH + addRect.top, 56.0f, this.f);
        float addTextW = cellW - 30.0f;
        this.f8(canvas, "Add custom APK environment", addRect.centerX(), addRect.top + thumbH + 36.0f, 23.0f, this.f, this.z1, Paint.Align.CENTER, addTextW);
        this.f8(canvas, "From your Download folder", addRect.centerX(), addRect.top + thumbH + 66.0f, 19.0f, this.h, this.z1, Paint.Align.CENTER, addTextW);
        this.i6(this.N3, "env:add", new RectF(addRect), new k4(this, 3));
        count = count + 1;
    }
    return (cellH + 18.0f) * (float) ((count + 2) / 3) + gridTop;
}
