// FRAGMENT
// Draws one app tile: custom thumbnail, normal cover, or gradient tile for a system app. wide = landscape tile with name.
// Suggested name: drawAppTile. Class, not J4 field: o.J4.
public final void g0(Canvas canvas, RectF rect, s app, float radius, boolean wide, float artScale) {
    Bitmap custom = this.L3(app.a);
    if (custom != null) {
        this.z6(canvas, rect.left, rect.top, rect.right, rect.bottom, radius, 0xFF1F1F1F);
        this.l1(canvas, rect, custom, radius, artScale, 255);
        return;
    }
    int systemKind = J4.N7(app);
    if (systemKind < 0) {
        Bitmap cover = this.Z0.c(app, 0, new q3(this, 15));
        if (cover != null) {
            this.l1(canvas, rect, cover, radius, artScale, 255);
            return;
        }
        this.z6(canvas, rect.left, rect.top, rect.right, rect.bottom, radius, app.n);
        Bitmap background = app.l;
        if (background != null && !background.isRecycled()) {
            this.l1(canvas, rect, app.l, radius, artScale, 150);
        }
        this.z6(canvas, rect.left, rect.top, rect.right, rect.bottom, radius, 0x33000000);
        Bitmap icon = app.k;
        if (icon != null && !icon.isRecycled()) {
            if (wide) {
                float iconCx = rect.width() * 0.25f + rect.left;
                float iconCy = rect.centerY();
                float iconHalf = rect.height() * 0.62f * artScale / 2.0f;
                canvas.drawBitmap(app.k, null, new RectF(iconCx - iconHalf, iconCy - iconHalf, iconCx + iconHalf, iconCy + iconHalf), this.x1);
            } else {
                this.l1(canvas, rect, app.k, radius, artScale, 255);
            }
        }
        if (!wide) {
            return;
        }
        this.f8(canvas, app.b, rect.left + rect.width() * 0.48f, rect.centerY() + 10.0f, 27.0f, -1, this.A1, Paint.Align.LEFT, rect.width() * 0.5f);
        return;
    }
    boolean v57 = this.C4();
    Paint paint = this.w1;
    if (v57 && wide) {
        if (systemKind != 9) {
            this.Q3(canvas, rect, radius, systemKind);
            String label = systemKind == 2 ? "Explore" : systemKind == 0 ? "Store" : systemKind == 1 ? "Browser" : systemKind == 3 ? "Files" : systemKind == 7 ? "Meta Quest TV" : systemKind == 8 ? "People" : systemKind == 6 ? "Camera" : systemKind == 5 ? "Settings" : app.b;
            this.M1(canvas, systemKind == 6 ? "camera_filled_24" : J4.T9[systemKind], rect.centerX(), rect.height() * 0.42f + rect.top, rect.height() * 0.34f * artScale, -1);
            this.f8(canvas, label, rect.centerX(), rect.bottom - rect.height() * 0.16f, artScale * 24.0f, -1, this.A1, Paint.Align.CENTER, rect.width() - 28.0f);
            return;
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(-1);
        paint.setShader(new LinearGradient(rect.left, rect.top, rect.right, rect.bottom, 0xFFE1605A, 0xFF8A6EBB, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect, radius, radius, paint);
        paint.setShader(null);
        J4.f2(canvas, rect.centerX(), rect.height() * 0.42f + rect.top, rect.height() * 0.165f * artScale);
        this.f8(canvas, "Move", rect.centerX(), rect.bottom - rect.height() * 0.16f, artScale * 24.0f, -1, this.A1, Paint.Align.CENTER, rect.width() - 28.0f);
        return;
    }
    if (systemKind != 9) {
        this.Q3(canvas, rect, radius, systemKind);
        String iconName = !this.C4() || systemKind != 6 ? J4.T9[systemKind] : "camera_filled_24";
        if (!wide) {
            this.M1(canvas, iconName, rect.centerX(), rect.centerY(), rect.height() * 0.5f, -1);
            return;
        }
        this.M1(canvas, iconName, rect.left + rect.width() * 0.25f, rect.centerY(), rect.height() * 0.42f, -1);
        this.f8(canvas, app.b, rect.width() * 0.62f + rect.left, rect.centerY() + 11.0f, 31.0f, -1, this.A1, Paint.Align.CENTER, rect.width() * 0.5f);
        return;
    }
    paint.setStyle(Paint.Style.FILL);
    paint.setColor(-1);
    paint.setShader(new LinearGradient(rect.left, rect.top, rect.right, rect.bottom, 0xFFE1605A, 0xFF8A6EBB, Shader.TileMode.CLAMP));
    canvas.drawRoundRect(rect, radius, radius, paint);
    paint.setShader(null);
    if (!wide) {
        J4.f2(canvas, rect.centerX(), rect.centerY(), rect.height() * 0.25f);
        return;
    }
    J4.f2(canvas, rect.width() * 0.25f + rect.left, rect.centerY(), rect.height() * 0.2f);
    this.f8(canvas, "Move", rect.width() * 0.62f + rect.left, rect.centerY() + 11.0f, 31.0f, -1, this.A1, Paint.Align.CENTER, rect.width() * 0.5f);
}
