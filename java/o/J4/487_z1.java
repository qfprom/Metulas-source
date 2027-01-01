// FRAGMENT
// Draws the v17 dock (menu_ver 2) on surface 1 (1440 x 420): bar y 126..290, width 954 or 1086 with a running app.
// Suggested name: drawDockV17. Classes, not J4 fields: o.D4, o.J4, o.a.
public final void z1(Canvas canvas) {
    float surfaceW = (float) J4.I9[1];
    String runningPkg = this.v2;
    s runningApp = runningPkg == null ? null : this.D3(runningPkg);
    boolean hasRunning = runningApp != null;
    float runningW = hasRunning ? 132.0f : 0.0f;
    float dockW = 934.0f + runningW + 20.0f;
    float dockL = (surfaceW - dockW) / 2.0f;
    float dockR = dockL + dockW;
    this.z6(canvas, dockL, 126.0f, dockR, 290.0f, 16.0f, this.b);
    this.C5(canvas, new RectF(dockL + 0.5f, 126.5f, dockR - 0.5f, 289.5f), 16.0f, 0x1AFFFFFF, 1.2f);
    this.B5 = new RectF(dockL, 126.0f, dockR, 290.0f);
    this.i6(1, "grab:dock", new RectF(dockL, 278.0f, dockR, 344.0f), null).k = true;
    float statusL = 14.0f + dockL;
    RectF statusRect = new RectF(statusL, 138.0f, statusL + 244.0f, 278.0f);
    this.w0(canvas, 1, "dock17:status", statusRect, 12.0f, this.a4("dock17:status") ? 0x22FFFFFF : 0, 0x28FFFFFF, new z0(this, 28));
    float clockX = 16.0f + statusRect.left;
    float clockY = 38.0f + statusRect.top;
    float clockW = this.f8(canvas, this.G3(this.m4() ? "H:mm" : "h:mm", Locale.getDefault()), clockX, clockY, 26.0f, this.g, this.z1, Paint.Align.LEFT, 0.0f);
    if (!this.m4()) {
        this.f8(canvas, this.G3("a", Locale.US).toUpperCase(Locale.ROOT), clockX + clockW + 5.0f, clockY - 4.0f, 14.0f, this.g, this.A1, Paint.Align.LEFT, 0.0f);
    }
    this.M1(canvas, this.q8() ? "wifi_on_filled_24" : "wifi_off_filled_24", statusRect.right - 34.0f, statusRect.top + 28.0f, 26.0f, this.q8() ? 0xFFE6E6E6 : 0xFF707276);
    float statusTop = statusRect.top;
    float iconY = statusTop + 88.0f;
    float dotsY = statusTop + 118.0f;
    float statusLeft = statusRect.left;
    float leftTouchX = statusLeft + 44.0f;
    float headsetX = statusLeft + 118.0f;
    float rightTouchX = statusLeft + 192.0f;
    this.M1(canvas, "touch_2_left_filled_24", leftTouchX, iconY, 32.0f, this.W3.a < 0 ? 0xFF707276 : 0xFFE8E8E8);
    this.d3(canvas, leftTouchX, dotsY, this.W3.a);
    this.M1(canvas, "headset_filled_24", headsetX, iconY, 32.0f, 0xFFE8E8E8);
    this.d3(canvas, headsetX, dotsY, this.b4 < 0 ? 100 : this.b4);
    this.M1(canvas, "touch_2_right_filled_24", rightTouchX, iconY, 32.0f, this.W3.b < 0 ? 0xFF707276 : 0xFFE8E8E8);
    this.d3(canvas, rightTouchX, dotsY, this.W3.b);
    float profileL = 18.0f + dockL + 244.0f;
    float profileX = 60.0f + profileL;
    RectF profileRect = new RectF(profileX - 42.0f, 166.0f, profileX + 42.0f, 250.0f);
    boolean profileOpen = this.E3(D4.f) >= 0;
    if (this.a4("dock17:profile")) {
        this.w1.setColor(0x28FFFFFF);
        canvas.drawCircle(profileX, 208.0f, 44.0f, this.w1);
    }
    this.r0(canvas, profileX, 208.0f, 36.0f);
    this.w1.setColor(this.b);
    float dotX = 25.0f + profileX;
    canvas.drawCircle(dotX, 233.0f, 9.0f, this.w1);
    this.w1.setColor(0xFF47D147);
    canvas.drawCircle(dotX, 233.0f, 6.2f, this.w1);
    this.i6(1, "dock17:profile", profileRect, new z0(this, 29));
    if (profileOpen) {
        this.z6(canvas, profileX - 36.0f, 126.0f, profileX + 36.0f, 131.5f, 2.5f, this.i);
    }
    float buttonsL = profileL + 120.0f;
    String[] ids = new String[]{"dock17:apps", "dock17:notifs", "dock17:share", "dock17:settings"};
    String[] icons = new String[]{"apps_filled_48", "notifications_filled_24", "share_filled_24", "settings_filled_24"};
    String[] labels = new String[]{"Apps", "Notifications", "Sharing", "Settings"};
    boolean[] open = new boolean[]{this.E3(D4.a) >= 0, this.E3(D4.j) >= 0, this.E3(D4.e) >= 0, this.E3(D4.c) >= 0 || this.E3(D4.b) >= 0};
    Runnable[] actions = new Runnable[]{new U2(this, 1), new U2(this, 2), new d4(this, 18), new U2(this, 3)};
    String tip;
    float tipX;
    if (this.a4("dock17:status")) {
        tip = this.b4 < 0 ? "Quick Actions" : a.g("Headset ", this.b4, "% \u00b7 Quick Actions");
        tipX = statusRect.centerX();
    } else if (this.a4("dock17:profile")) {
        tip = "Profile";
        tipX = profileX;
    } else {
        tip = null;
        tipX = 0.0f;
    }
    for (int i = 0; i < 4; i++) {
        float cellL = (float) i * 136.0f + buttonsL;
        float cellCx = cellL + 68.0f;
        RectF cellRect = new RectF(cellL + 10.0f, 140.0f, (float) (i + 1) * 136.0f + buttonsL - 10.0f, 276.0f);
        boolean hovered = this.a4(ids[i]);
        Float hoverAnim = (Float) this.R2.get(ids[i]);
        float hover = hoverAnim == null ? (hovered ? 1.0f : 0.0f) : J4.h3(hoverAnim.floatValue());
        float iconScale = 0.14f * hover + 1.0f;
        if (hover > 0.01f) {
            this.z6(canvas, cellRect.left, cellRect.top, cellRect.right, cellRect.bottom, 12.0f, J4.C6(0x24FFFFFF, hover));
        }
        this.M1(canvas, icons[i], cellCx, 208.0f, (i == 0 ? 42.0f : 40.0f) * iconScale, open[i] || hovered ? -1 : 0xFFC8CACF);
        if (i == 1 && !NotifListener.j().isEmpty()) {
            this.w1.setColor(this.i);
            float dotOffset = iconScale * 15.0f;
            canvas.drawCircle(cellCx + dotOffset, 208.0f - dotOffset, 6.5f, this.w1);
        }
        if (open[i]) {
            this.z6(canvas, cellCx - 44.0f, 126.0f, cellCx + 44.0f, 131.5f, 2.5f, this.i);
        }
        this.i6(1, ids[i], cellRect, actions[i]);
        if (hovered) {
            tip = labels[i];
            tipX = cellCx;
        }
    }
    if (hasRunning) {
        float runCx = runningW * 0.5f + (buttonsL + 544.0f);
        RectF runRect = new RectF(runCx - 40.0f, 168.0f, runCx + 40.0f, 248.0f);
        boolean resumeOpen = this.E3(D4.g) >= 0;
        this.f0(canvas, runRect, runningApp, 10.0f, false);
        if (this.a4("dock17:run")) {
            this.C5(canvas, runRect, 10.0f, 0xCCFFFFFF, 2.5f);
        }
        if (resumeOpen) {
            this.z6(canvas, runCx - 44.0f, 126.0f, runCx + 44.0f, 131.5f, 2.5f, this.i);
        }
        this.i6(1, "dock17:run", runRect, new U2(this, 4));
        if (this.a4("dock17:run")) {
            tip = runningApp.b;
            tipX = runCx;
        }
    }
    if (tip == null) {
        return;
    }
    float tipW = this.X4(tip, 20.0f, this.A1) + 32.0f;
    float tipHalf = tipW / 2.0f;
    float tipL = Math.max(dockL, Math.min(dockR - tipW, tipX - tipHalf));
    this.z6(canvas, tipL, 80.0f, tipL + tipW, 116.0f, 8.0f, 0xEE141517);
    this.f8(canvas, tip, tipL + tipHalf, 104.0f, 20.0f, 0xFFF0F0F0, this.A1, Paint.Align.CENTER, tipW - 12.0f);
}
