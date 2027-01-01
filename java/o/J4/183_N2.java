// FRAGMENT
// Draws the cover picture of an app in a rounded tile: custom picture, downloaded cover, app banner or a fallback with icon and letter.
// Suggested name: drawAppCover. a4: corner radius.
public final void N2(Canvas canvas, RectF rect, s app, float radius) {
    W4.f(this.X0.getCacheDir());
    Bitmap custom = this.L3(app.a);
    Bitmap downloaded = custom != null || app.g ? custom : W4.d(app.b, 0, new V3(this, 2));
    Bitmap cover = downloaded != null || app.g ? downloaded : this.Z0.c(app, 0, new V3(this, 3));
    if (cover == null) {
        this.A3(canvas, rect.left, rect.top, rect.right, rect.bottom, radius, 0xff32373f, 0xff1a2027);
        Bitmap background = app.l;
        if (background != null && !background.isRecycled()) {
            this.l1(canvas, rect, app.l, radius, 1.0f, 70);
            this.A3(canvas, rect.left, rect.top, rect.right, rect.bottom, radius, 0, 0x99000000);
        }
        float size = Math.min(rect.width() * 0.52f, rect.height() * 0.46f);
        // Home 1.0 (q4) writes the name below the icon; kept, because it also moves the icon.
        boolean homeOneLabel = this.q4() && app.b != null;
        float iconY = homeOneLabel ? rect.height() * 0.4f + rect.top : rect.centerY();
        float half = (homeOneLabel ? size * 0.8f : size) * 0.5f;
        RectF iconRect = new RectF(rect.centerX() - half, iconY - half, rect.centerX() + half, iconY + half);
        if (J4.N7(app) < 0 && app.k != null && !app.k.isRecycled()) {
            canvas.drawBitmap(app.k, null, iconRect, this.x1);
        } else if (J4.N7(app) < 0) {
            this.z6(canvas, iconRect.left, iconRect.top, iconRect.right, iconRect.bottom, iconRect.width() * 0.2f, 0xff505867);
            String name = app.b;
            this.f8(canvas, name == null || name.isEmpty() ? "?" : app.b.substring(0, 1).toUpperCase(Locale.ROOT), iconRect.centerX(), iconRect.height() * 0.18f + iconRect.centerY(), iconRect.height() * 0.5f, -1, this.A1, Paint.Align.CENTER, 0.0f);
        } else {
            this.g0(canvas, iconRect, app, iconRect.width() * 0.18f, false, 1.0f);
        }
        if (homeOneLabel) {
            this.f8(canvas, app.b, rect.centerX(), rect.bottom - rect.height() * 0.12f, Math.min(18.0f, rect.height() * 0.16f), 0xffeeeeee, this.z1, Paint.Align.CENTER, rect.width() - 20.0f);
        }
    } else {
        this.z6(canvas, rect.left, rect.top, rect.right, rect.bottom, radius, 0xff1a2027);
        this.l1(canvas, rect, cover, radius, 1.0f, 255);
    }
}
