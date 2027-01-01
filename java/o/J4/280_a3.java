// FRAGMENT
// Draws the pop-up menu of one app (package name in u2, anchor rectangle in K3).
// Suggested name: drawAppMenu. Class, not J4 field: o.a.
public final void a3(Canvas canvas, float width, float height) {
    s app = this.D3(this.u2);
    if (app == null) {
        this.u2 = null;
        return;
    }
    boolean v57 = this.C4();
    boolean light = this.a1.getInt("theme", 0) == 1;
    this.i6(this.N3, "menu:dismiss", new RectF(0.0f, 0.0f, width, height), new d4(this, 2));
    boolean pinned = this.N5().contains(app.a);
    String pkg = app.a;
    boolean customThumb = pkg != null && !pkg.isEmpty() && this.U0(pkg).isFile();
    ArrayList rows = new ArrayList();
    if (app.h) {
        rows.add(new String[]{"Install", "cloud_filled_24", "inst"});
        rows.add(new String[]{"Change thumbnail", "view_gallery_filled_24", "thumb"});
        if (customThumb) {
            rows.add(new String[]{"Revert thumbnail", "undo_filled_24", "revert"});
        }
        rows.add(new String[]{"Hide from Library", "trash_filled_24", "hide"});
    } else {
        rows.add(new String[]{pinned ? "Unpin from universal menu" : "Pin to universal menu", "add_filled_24", "pin"});
        if (this.i4(app) == 1) {
            rows.add(new String[]{"Restore the original game", "undo_filled_24", "restore"});
        }
        rows.add(new String[]{"Change thumbnail", "view_gallery_filled_24", "thumb"});
        if (customThumb) {
            rows.add(new String[]{"Revert thumbnail", "undo_filled_24", "revert"});
        }
        rows.add(new String[]{v57 ? "App details & permissions" : "App info", "info_filled_24", "info"});
        rows.add(new String[]{"Uninstall", "trash_filled_24", "uninst"});
    }
    float menuW = v57 ? 470.0f : 510.0f;
    float rowH = v57 ? 64.0f : 68.0f;
    float pad = v57 ? 12.0f : 8.0f;
    float menuH = pad * 2.0f + (float) rows.size() * rowH + (v57 ? 12.0f : 0.0f);
    float menuL = Math.min(width - menuW - 20.0f, Math.max(20.0f, this.K3.right - 40.0f));
    float menuT = Math.min(height - menuH - 20.0f, Math.max(20.0f, this.K3.bottom - 30.0f));
    RectF menuRect = new RectF(menuL, menuT, menuW + menuL, menuH + menuT);
    float inverse = 1.0f - this.p2;
    float ease = 1.0f - inverse * inverse * inverse;
    float menuRadius = (float) (v57 ? 10 : 6) * 2.0f;
    float rowRadius = (float) (v57 ? 7 : 4) * 2.0f;
    canvas.saveLayerAlpha(menuRect.left - 12.0f, menuRect.top - 12.0f, menuRect.right + 12.0f, menuRect.bottom + 20.0f, Math.round(255.0f * ease));
    canvas.translate(0.0f, 10.0f * (1.0f - ease));
    float scale = ease * 0.06f + 0.94f;
    canvas.scale(scale, scale, menuRect.centerX(), menuRect.centerY());
    if (v57) {
        this.z6(canvas, menuRect.left + 2.0f, menuRect.top + 8.0f, menuRect.right + 2.0f, menuRect.bottom + 8.0f, menuRadius, 0x55000000);
    }
    this.z6(canvas, menuRect.left, menuRect.top, menuRect.right, menuRect.bottom, menuRadius, this.o);
    this.C5(canvas, menuRect, menuRadius, v57 ? (light ? 0x1E000000 : 0x24FFFFFF) : this.k, v57 ? 1.3f : 1.5f);
    float rowT = menuRect.top + pad;
    for (int i = 0; i < rows.size(); i++) {
        String[] row = (String[]) rows.get(i);
        String key = row[2];
        boolean destructive = "uninst".equals(key) || "hide".equals(key);
        if (v57 && destructive && i > 0) {
            Paint paint = this.w1;
            paint.setColor(light ? 0x16000000 : 0x1AFFFFFF);
            canvas.drawRect(menuRect.left + 18.0f, 4.0f + rowT, menuRect.right - 18.0f, 5.5f + rowT, paint);
            rowT += 12.0f;
        }
        float rowB = rowT + rowH;
        RectF rowRect = new RectF(menuRect.left + (float) (v57 ? 10 : 8), rowT, menuRect.right - (float) (v57 ? 10 : 8), rowB);
        this.w0(canvas, this.N3, a.m("menu:", key), rowRect, rowRadius, 0, this.l, new x0(this, key, app, pinned, 5));
        int color = destructive ? (v57 ? 0xFFFF6B6B : 0xFFFF5B5B) : this.f;
        this.M1(canvas, row[1], (float) (v57 ? 34 : 40) + rowRect.left, rowRect.centerY(), v57 ? 26.0f : 30.0f, color);
        this.f8(canvas, row[0], (float) (v57 ? 68 : 80) + rowRect.left, (float) (v57 ? 8 : 9) + rowRect.centerY(), v57 ? 21.5f : 24.0f, color, v57 ? this.A1 : this.z1, Paint.Align.LEFT, rowRect.width() - (float) (v57 ? 84 : 92));
        rowT = rowB;
    }
    canvas.restore();
}
