// FRAGMENT
// Draws the notifications page: v1, then v17, then v44, v50 and v57.
// Suggested name: drawNotifications. Class, not J4 field: o.a.
public final void g2(Canvas canvas, float width, float height) {
    if (this.x4()) {
        // LEFT OUT: Steam
        return;
    }
    if (this.u4()) {
        // LEFT OUT: Rift
        return;
    }
    Paint paint = this.w1;
    List[] hitLists = this.i1;
    if (this.z4()) {
        ArrayList v1List = NotifListener.j();
        this.f8(canvas, "Notifications", 44.0f, 66.0f, 32.0f, -1, this.A1, Paint.Align.LEFT, 420.0f);
        if (!v1List.isEmpty()) {
            float v1ClearR = width - 44.0f;
            RectF v1ClearRect = new RectF(v1ClearR - 176.0f, 28.0f, v1ClearR, 76.0f);
            this.w0(canvas, this.N3, "v1n:clear", v1ClearRect, 6.0f, 0xFF34363C, 0xFF474A52, new f3(this, 8));
            this.f8(canvas, "Clear All", v1ClearRect.centerX(), v1ClearRect.centerY() + 7.0f, 19.0f, 0xFFEAECEF, this.z1, Paint.Align.CENTER, 0.0f);
        }
        paint.setColor(0x1EFFFFFF);
        float v1R = width - 44.0f;
        canvas.drawRect(44.0f, 92.0f, v1R, 93.5f, paint);
        if (v1List.isEmpty()) {
            float v1Cx = width * 0.5f;
            this.M1(canvas, "notifications_filled_24", v1Cx, height * 0.44f, 86.0f, 0xFF54565E);
            this.f8(canvas, "You don't have any notifications.", v1Cx, height * 0.58f, 25.0f, 0xFFE4E6EB, this.z1, Paint.Align.CENTER, width - 120.0f);
            return;
        }
        float v1B = height - 18.0f;
        RectF v1Clip = new RectF(36.0f, 108.0f, v1R + 8.0f, v1B);
        this.i6(this.N3, "scroll", v1Clip, null).j = true;
        canvas.save();
        canvas.clipRect(v1Clip);
        int v1FirstHit = hitLists[this.N3].size();
        float v1Y = 108.0f - this.h2;
        for (int i1 = 0; i1 < v1List.size(); i1++) {
            StatusBarNotification v1Item = (StatusBarNotification) v1List.get(i1);
            float v1NextY = v1Y + 114.0f;
            RectF v1Row = new RectF(44.0f, v1Y, v1R, v1NextY - 12.0f);
            if (v1Row.bottom >= 108.0f && v1Row.top <= v1B) {
                this.w0(canvas, this.N3, a.m("v1nf:", v1Item.getKey()), v1Row, 6.0f, 0xFF2B2D32, 0xFF3B3E46, new g3(this, v1Item, 0));
                Bitmap v1Icon = this.j5(v1Item);
                if (v1Icon != null) {
                    this.l1(canvas, new RectF(v1Row.left + 18.0f, v1Row.centerY() - 30.0f, v1Row.left + 78.0f, v1Row.centerY() + 30.0f), v1Icon, 30.0f, 1.0f, 255);
                }
                Bundle v1Extras = v1Item.getNotification().extras;
                CharSequence v1Title = v1Extras == null ? null : v1Extras.getCharSequence("android.title");
                CharSequence v1Text = v1Extras == null ? null : v1Extras.getCharSequence("android.text");
                long v1Minutes = (System.currentTimeMillis() - v1Item.getPostTime()) / 60000L;
                String v1Age;
                if (v1Minutes >= 1L) {
                    StringBuilder v1AgeText;
                    String v1Unit;
                    if (v1Minutes >= 60L) {
                        v1AgeText = new StringBuilder().append(v1Minutes / 60L);
                        v1Unit = "h ago";
                    } else {
                        v1AgeText = new StringBuilder().append(v1Minutes);
                        v1Unit = "m ago";
                    }
                    v1AgeText.append(v1Unit);
                    v1Age = v1AgeText.toString();
                } else {
                    v1Age = "Just now";
                }
                this.f8(canvas, v1Title == null ? this.h0(v1Item.getPackageName()) : v1Title.toString(), v1Row.left + 98.0f, v1Row.top + 42.0f, 22.0f, -1, this.A1, Paint.Align.LEFT, v1Row.width() - 250.0f);
                if (v1Text != null) {
                    this.f8(canvas, v1Text.toString(), v1Row.left + 98.0f, v1Row.top + 76.0f, 18.5f, 0xFFB0B2B8, this.z1, Paint.Align.LEFT, v1Row.width() - 250.0f);
                }
                this.f8(canvas, v1Age, v1Row.right - 72.0f, v1Row.centerY() + 6.0f, 17.0f, 0xFF8E9096, this.z1, Paint.Align.RIGHT, 110.0f);
                RectF v1CloseRect = new RectF(v1Row.right - 58.0f, v1Row.centerY() - 22.0f, v1Row.right - 14.0f, v1Row.centerY() + 22.0f);
                this.w0(canvas, this.N3, a.m("v1nfx:", v1Item.getKey()), v1CloseRect, 22.0f, 0, 0x2AFFFFFF, new g3(this, v1Item, 1));
                this.M1(canvas, "close_filled_24", v1CloseRect.centerX(), v1CloseRect.centerY(), 20.0f, 0xFFA4A6AC);
            }
            v1Y = v1NextY;
        }
        canvas.restore();
        this.D0(this.N3, v1FirstHit, v1Clip);
        float v1MaxScroll = Math.max(0.0f, v1Y + this.h2 - v1B + 12.0f);
        this.i2 = v1MaxScroll;
        this.h2 = Math.max(0.0f, Math.min(this.h2, v1MaxScroll));
        return;
    }
    if (this.A4()) {
        canvas.save();
        canvas.clipRect(0.0f, 0.0f, 310.0f, height);
        this.z6(canvas, 0.0f, 0.0f, 334.0f, height, 16.0f, this.d);
        canvas.restore();
        paint.setColor(0x16FFFFFF);
        canvas.drawRect(309.0f, 0.0f, 310.0f, height, paint);
        this.f8(canvas, "Notifications", 34.0f, 64.0f, 32.0f, this.f, this.A1, Paint.Align.LEFT, 260.0f);
        RectF navRect = new RectF(18.0f, 96.0f, 292.0f, 152.0f);
        this.z6(canvas, navRect.left, navRect.top, navRect.right, navRect.bottom, 8.0f, this.i);
        this.f8(canvas, "All Notifications", navRect.left + 20.0f, navRect.centerY() + 8.0f, 21.0f, -1, this.A1, Paint.Align.LEFT, navRect.width() - 32.0f);
        float v17R = width - 40.0f;
        ArrayList v17List = NotifListener.j();
        this.f8(canvas, "Notifications", 348.0f, 62.0f, 26.0f, this.f, this.A1, Paint.Align.LEFT, 360.0f);
        if (!v17List.isEmpty()) {
            RectF v17ClearRect = new RectF(v17R - 180.0f, 26.0f, v17R, 74.0f);
            this.w0(canvas, this.N3, "v17n:clear", v17ClearRect, 8.0f, this.e, this.l, new f3(this, 9));
            this.f8(canvas, "Clear All", v17ClearRect.centerX(), v17ClearRect.centerY() + 7.0f, 19.0f, this.f, this.A1, Paint.Align.CENTER, 0.0f);
        }
        if (v17List.isEmpty()) {
            this.f8(canvas, "No new notifications.", (348.0f + v17R) * 0.5f, height * 0.5f, 24.0f, this.h, this.z1, Paint.Align.CENTER, 0.0f);
            return;
        }
        float v17FirstY = 104.0f - this.h2;
        RectF v17Clip = new RectF(340.0f, 96.0f, v17R + 8.0f, height - 16.0f);
        this.i6(this.N3, "scroll", v17Clip, null).j = true;
        canvas.save();
        canvas.clipRect(v17Clip);
        int v17FirstHit = hitLists[this.N3].size();
        int v17Count = v17List.size();
        float v17Y = v17FirstY;
        for (int i17 = 0; i17 < v17Count; i17++) {
            StatusBarNotification v17Item = (StatusBarNotification) v17List.get(i17);
            RectF v17Row = new RectF(348.0f, v17Y, v17R, v17Y + 104.0f);
            if (v17Row.bottom >= v17Clip.top && v17Row.top <= v17Clip.bottom) {
                this.w0(canvas, this.N3, a.m("v17n:", v17Item.getKey()), v17Row, 8.0f, this.e, this.l, new g3(this, v17Item, 2));
                Bitmap v17Icon = this.j5(v17Item);
                if (v17Icon != null) {
                    float v17RowL = v17Row.left;
                    float v17RowT = v17Row.top;
                    this.l1(canvas, new RectF(v17RowL + 16.0f, v17RowT + 18.0f, v17RowL + 84.0f, v17RowT + 86.0f), v17Icon, 10.0f, 1.0f, 255);
                }
                Bundle v17Extras = v17Item.getNotification().extras;
                CharSequence v17Title = v17Extras == null ? null : v17Extras.getCharSequence("android.title");
                CharSequence v17Text = v17Extras == null ? null : v17Extras.getCharSequence("android.text");
                this.f8(canvas, v17Title == null ? this.h0(v17Item.getPackageName()) : v17Title.toString(), v17Row.left + 104.0f, v17Row.top + 42.0f, 22.0f, this.f, this.A1, Paint.Align.LEFT, v17Row.width() - 130.0f);
                if (v17Text != null) {
                    this.f8(canvas, v17Text.toString(), v17Row.left + 104.0f, v17Row.top + 76.0f, 18.0f, this.h, this.z1, Paint.Align.LEFT, v17Row.width() - 130.0f);
                }
            }
            v17Y += 116.0f;
        }
        canvas.restore();
        this.D0(this.N3, v17FirstHit, v17Clip);
        float v17MaxScroll = Math.max(0.0f, v17Y + this.h2 - v17Clip.bottom + 16.0f);
        this.i2 = v17MaxScroll;
        this.h2 = Math.max(0.0f, Math.min(this.h2, v17MaxScroll));
        return;
    }
    this.f8(canvas, "Notifications", 40.0f, 74.0f, 34.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
    ArrayList list = NotifListener.j();
    if (!list.isEmpty()) {
        this.R7(canvas, "n:clear", new RectF(width - 240.0f, 30.0f, width - 40.0f, 98.0f), "Clear all", false, new f3(this, 10));
    }
    if (list.isEmpty()) {
        this.f8(canvas, "No new notifications", width / 2.0f, height / 2.0f, 30.0f, this.h, this.z1, Paint.Align.CENTER, 0.0f);
        return;
    }
    float contentB = height - 8.0f;
    float contentR = width - 40.0f;
    float maxScroll = Math.max(0.0f, (float) list.size() * 150.0f - (contentB - 124.0f));
    this.i2 = maxScroll;
    this.h2 = Math.min(this.h2, maxScroll);
    RectF clip = new RectF(0.0f, 124.0f, width, contentB);
    this.i6(this.N3, "scroll", clip, null).j = true;
    int firstHit = a.c(hitLists[this.N3], canvas, clip);
    float y = 124.0f - this.h2;
    for (int i = 0; i < list.size(); i++) {
        float nextY = y + 150.0f;
        if (!(nextY < 124.0f) && !(y > contentB)) {
            StatusBarNotification item = (StatusBarNotification) list.get(i);
            Bundle extras = item.getNotification().extras;
            CharSequence title = extras.getCharSequence("android.title");
            CharSequence text = extras.getCharSequence("android.text");
            RectF row = new RectF(40.0f, y, contentR, nextY - 16.0f);
            this.w0(canvas, this.N3, a.m("n:", item.getKey()), row, (float) (this.C4() ? 14 : 8) * 2.0f, this.e, this.l, new g3(this, item, 3));
            float rowL = row.left;
            float rowT = row.top;
            RectF iconRect = new RectF(rowL + 24.0f, 26.0f + rowT, rowL + 88.0f, rowT + 90.0f);
            Path iconPath = a.d(canvas);
            iconPath.addRoundRect(iconRect, this.C4() ? 32.0f : 14.0f, this.C4() ? 32.0f : 14.0f, Path.Direction.CW);
            canvas.clipPath(iconPath);
            canvas.drawBitmap(this.j5(item), null, iconRect, this.x1);
            canvas.restore();
            long minutes = (System.currentTimeMillis() - item.getPostTime()) / 60000L;
            String age;
            if (minutes >= 1L) {
                StringBuilder ageText;
                String unit;
                if (minutes >= 60L) {
                    if (minutes >= 1440L) {
                        ageText = new StringBuilder().append(minutes / 1440L);
                        unit = "d";
                    } else {
                        ageText = new StringBuilder().append(minutes / 60L);
                        unit = "h";
                    }
                } else {
                    ageText = new StringBuilder().append(minutes);
                    unit = "m";
                }
                ageText.append(unit);
                age = ageText.toString();
            } else {
                age = "now";
            }
            this.f8(canvas, a.n(this.h0(item.getPackageName()), " \u00b7 ", age), row.left + 112.0f, row.top + 40.0f, 20.0f, this.h, this.z1, Paint.Align.LEFT, row.width() - 220.0f);
            this.f8(canvas, title == null ? "" : title.toString(), row.left + 112.0f, row.top + 78.0f, 26.0f, this.f, this.A1, Paint.Align.LEFT, row.width() - 220.0f);
            this.f8(canvas, text == null ? "" : text.toString(), row.left + 112.0f, row.top + 112.0f, 22.0f, this.h, this.z1, Paint.Align.LEFT, row.width() - 220.0f);
            float rowR = row.right;
            float rowTop = row.top;
            RectF closeRect = new RectF(rowR - 80.0f, rowTop + 20.0f, rowR - 20.0f, rowTop + 80.0f);
            this.w0(canvas, this.N3, a.m("nx:", item.getKey()), closeRect, 30.0f, 0, this.l, new g3(this, item, 4));
            this.M1(canvas, "close_filled_24", closeRect.centerX(), closeRect.centerY(), 28.0f, this.h);
        }
        y = nextY;
    }
    canvas.restore();
    this.D0(this.N3, firstHit, clip);
}
