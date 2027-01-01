// FRAGMENT
// Draws the v1 dock (menu_ver 3) on surface 1 (1440 x 420): 1396 wide, status and tab rows y 96..184, buttons y 184..298.
// Suggested name: drawDockV1. Classes, not J4 fields: o.D4, o.J4, o.a.
public final void y1(Canvas canvas) {
    float surfaceW = (float) J4.I9[1];
    float dockL = (surfaceW - 1396.0f) * 0.5f;
    int popup = this.A;
    if (popup == 1 || popup == 2) {
        float popL = (surfaceW - 620.0f) * 0.5f;
        float popR = 620.0f + popL;
        this.z6(canvas, popL, 8.0f, popR, 86.0f, 10.0f, 0xFF1D1E22);
        this.C5(canvas, new RectF(popL, 8.0f, popR, 86.0f), 10.0f, 0xFF3E4047, 1.4f);
        boolean isVolume = this.A == 1;
        this.f8(canvas, isVolume ? "Volume" : "Brightness", 24.0f + popL, 55.0f, 21.0f, 0xFFF2F2F2, this.A1, Paint.Align.LEFT, 136.0f);
        RectF slider = new RectF(popL + 162.0f, 23.0f, popR - 66.0f, 71.0f);
        float level = isVolume ? this.o8() : this.N3();
        this.z6(canvas, slider.left, slider.top, slider.right, slider.bottom, 6.0f, 0xFF34363C);
        float sliderL = slider.left;
        this.z6(canvas, sliderL, slider.top, Math.max(40.0f, slider.width() * level) + sliderL, slider.bottom, 6.0f, this.i);
        this.M1(canvas, isVolume ? "volume_on_filled_24" : "screen_brightness_on_filled_24", slider.left + 22.0f, slider.centerY(), 20.0f, -1);
        this.i6(1, "v1pop:sl", new RectF(slider.left, slider.top - 8.0f, slider.right, slider.bottom + 8.0f), null).g = new d3(this, isVolume);
        RectF closeRect = new RectF(popR - 52.0f, 26.0f, popR - 12.0f, 68.0f);
        this.w0(canvas, 1, "v1pop:close", closeRect, 20.0f, 0, 0x28FFFFFF, new c3(this, 19));
        this.M1(canvas, "close_filled_24", closeRect.centerX(), closeRect.centerY(), 20.0f, 0xFFCCCCCC);
    }
    float dockR = dockL + 1396.0f;
    this.z6(canvas, dockL, 96.0f, dockR, 298.0f, 10.0f, 0xFF2B2D32);
    canvas.save();
    canvas.clipRect(dockL, 96.0f, dockR, 184.0f);
    this.z6(canvas, dockL, 96.0f, dockR, 194.0f, 10.0f, 0xFF1B1C1F);
    canvas.restore();
    this.w1.setColor(0xFF383A40);
    canvas.drawRect(dockL, 183.0f, dockR, 184.0f, this.w1);
    this.C5(canvas, new RectF(dockL + 0.5f, 96.5f, dockR - 0.5f, 297.5f), 10.0f, 0xFF383A40, 1.2f);
    this.B5 = new RectF(dockL, this.A <= 0 ? 96.0f : 4.0f, dockR, 404.0f);
    float clockW = this.f8(canvas, this.G3(this.m4() ? "H:mm" : "h:mm a", Locale.getDefault()).toLowerCase(Locale.ROOT), dockL + 22.0f, 123.0f, 19.5f, 0xFFE8E9EC, this.z1, Paint.Align.LEFT, 0.0f);
    this.M1(canvas, this.q8() ? "wifi_on_filled_24" : "wifi_off_filled_24", 44.0f + dockL + clockW, 116.0f, 20.0f, this.q8() ? 0xFFE6E6E6 : 0xFF77797E);
    boolean roomscale = "Roomscale".equals(this.F9);
    RectF roomRect = new RectF(dockL + 68.0f + clockW, 102.0f, 222.0f + dockL + clockW, 130.0f);
    this.w0(canvas, 1, "v1:room", roomRect, 5.0f, roomscale ? 0xFF3E4046 : 0xFF28292E, 0xFF4A4D55, new c3(this, 28));
    this.M1(canvas, "roomscale_filled_24", roomRect.left + 18.0f, roomRect.centerY(), 17.0f, 0xFFEAECEF);
    this.f8(canvas, "Roomscale", roomRect.left + 34.0f, roomRect.centerY() + 6.0f, 16.5f, 0xFFEAECEF, this.z1, Paint.Align.LEFT, 114.0f);
    float roomR = roomRect.right;
    RectF statRect = new RectF(roomR + 10.0f, 102.0f, roomR + 164.0f, 130.0f);
    this.w0(canvas, 1, "v1:stat", statRect, 5.0f, roomscale ? 0xFF28292E : 0xFF3E4046, 0xFF4A4D55, new c3(this, 29));
    this.M1(canvas, "stationary_filled_24", statRect.left + 18.0f, statRect.centerY(), 17.0f, 0xFFEAECEF);
    this.f8(canvas, "Stationary", statRect.left + 34.0f, statRect.centerY() + 6.0f, 16.5f, 0xFFEAECEF, this.z1, Paint.Align.LEFT, 114.0f);
    String headsetPct = a.e(this.b4 < 0 ? 100 : this.b4, "%");
    String rightPct = a.e(this.W3.b < 0 ? 100 : this.W3.b, "%");
    String leftPct = a.e(this.W3.a < 0 ? 100 : this.W3.a, "%");
    float headsetR = dockR - 22.0f;
    float headsetW = this.X4(headsetPct, 18.5f, this.z1);
    this.f8(canvas, headsetPct, headsetR, 122.5f, 18.5f, 0xFFE8E9EC, this.z1, Paint.Align.RIGHT, 0.0f);
    this.M1(canvas, this.t0(), headsetR - headsetW - 18.0f, 116.0f, 19.0f, 0xFFE8E9EC);
    float rightR = headsetR - (headsetW + 46.0f);
    float rightW = this.X4(rightPct, 18.5f, this.z1);
    this.f8(canvas, rightPct, rightR, 122.5f, 18.5f, 0xFFE8E9EC, this.z1, Paint.Align.RIGHT, 0.0f);
    this.M1(canvas, "touch_2_right_filled_24", rightR - rightW - 16.0f, 116.0f, 19.0f, 0xFFE8E9EC);
    float leftR = rightR - (rightW + 42.0f);
    float leftW = this.X4(leftPct, 18.5f, this.z1);
    this.f8(canvas, leftPct, leftR, 122.5f, 18.5f, 0xFFE8E9EC, this.z1, Paint.Align.RIGHT, 0.0f);
    this.M1(canvas, "touch_2_left_filled_24", leftR - leftW - 16.0f, 116.0f, 19.0f, 0xFFE8E9EC);
    String[] tabs = new String[]{"Navigate", "Social", "Sharing", "Notifications", "Settings"};
    for (int t = 0; t < 5; t++) {
        RectF tabRect = new RectF((float) t * 279.2f + dockL, 136.0f, (float) (t + 1) * 279.2f + dockL, 184.0f);
        boolean selected = this.x == t;
        this.w0(canvas, 1, a.f("v1tab:", t), tabRect, 0.0f, 0, 0x18FFFFFF, new R2(this, t, 10));
        float tabTextW = this.X4(tabs[t], 22.0f, selected ? this.A1 : this.z1);
        this.f8(canvas, tabs[t], tabRect.centerX(), tabRect.centerY() + 8.0f, 22.0f, selected ? -1 : 0xFFA4A6AC, selected ? this.A1 : this.z1, Paint.Align.CENTER, 267.2f);
        if (selected) {
            float underlineHalf = 0.56f * tabTextW;
            this.z6(canvas, tabRect.centerX() - underlineHalf, tabRect.bottom - 4.5f, tabRect.centerX() + underlineHalf, tabRect.bottom, 2.0f, this.i);
        }
        if (t == 3 && !NotifListener.j().isEmpty()) {
            this.w1.setColor(this.i);
            canvas.drawCircle(a.a(tabTextW, 0.5f, tabRect.centerX(), 10.0f), tabRect.centerY() - 8.0f, 5.0f, this.w1);
        }
    }
    ArrayList buttons = new ArrayList();
    int tab = this.x;
    if (tab == 0) {
        buttons.add(new Object[]{"v1n:home", "home_filled_24", "Home", Boolean.valueOf(this.E3(D4.k) >= 0), new f3(this, 0)});
        buttons.add(new Object[]{"v1n:lib", "apps_filled_48", "Library", Boolean.valueOf(this.E3(D4.a) >= 0), new k4(this, 16)});
        buttons.add(new Object[]{"v1n:store", "store_filled_24", "Store", Boolean.valueOf(this.E3(D4.o) >= 0), new f3(this, 1)});
        buttons.add(new Object[]{"v1n:web", "browser_filled_24", "Browser", Boolean.valueOf(this.E3(D4.l) >= 0), new f3(this, 2)});
        buttons.add(new Object[]{"v1n:gal", "view_gallery_filled_24", "Gallery", Boolean.valueOf(this.E3(D4.i) >= 0), new f3(this, 4)});
        buttons.add(new Object[]{"v1n:srch", "search_filled_24", "Search", Boolean.FALSE, new c3(this, 10)});
    } else if (tab == 1) {
        boolean peopleOpen = this.E3(D4.n) >= 0;
        buttons.add(new Object[]{"v1p:fr", "friends_filled_24", "Friends", Boolean.valueOf(peopleOpen && this.a7 == 0 && !this.e7), new c3(this, 11)});
        buttons.add(new Object[]{"v1p:pty", "parties_filled_24", "Parties", Boolean.valueOf(peopleOpen && this.a7 == 2 && !this.e7), new c3(this, 12)});
        buttons.add(new Object[]{"v1p:msg", "oculus_chat_filled_24", "Messages", Boolean.valueOf(peopleOpen && this.a7 == 1 && !this.e7), new c3(this, 13)});
        buttons.add(new Object[]{"v1p:add", "friends_add_filled_24", "Add Friends", Boolean.valueOf(peopleOpen && this.e7), new c3(this, 15)});
    } else if (tab == 2) {
        boolean recording = this.t4();
        buttons.add(new Object[]{"v1s:cast", "headset_casting_filled_24", "Cast", Boolean.valueOf(this.E3(D4.e) >= 0), new c3(this, 16)});
        buttons.add(new Object[]{"v1s:photo", "camera_filled_24", "Take Photo", Boolean.FALSE, new c3(this, 17)});
        buttons.add(new Object[]{"v1s:rec", "video_capture_filled_24", recording ? "Stop Video" : "Record Video", Boolean.valueOf(recording), new c3(this, 18)});
        buttons.add(new Object[]{"v1s:live", "video_camera_filled_24", "Share Panel", Boolean.valueOf(this.E3(D4.e) >= 0), new c3(this, 16)});
    } else if (tab == 3) {
        buttons.add(new Object[]{"v1nf:all", "notifications_filled_24", "Notifications", Boolean.valueOf(this.E3(D4.j) >= 0), new k4(this, 15)});
        buttons.add(new Object[]{"v1nf:dnd", "do_not_disturb_on_filled_24", "Do Not Disturb", Boolean.valueOf(!this.a1.getBoolean("sounds", true)), new c3(this, 20)});
        buttons.add(new Object[]{"v1nf:clr", "trash_filled_24", "Clear All", Boolean.FALSE, new c3(this, 21)});
    } else {
        buttons.add(new Object[]{"v1st:vol", "volume_on_filled_24", "Volume", Boolean.valueOf(this.A == 1), new c3(this, 22)});
        buttons.add(new Object[]{"v1st:bri", "screen_brightness_on_filled_24", "Brightness", Boolean.valueOf(this.A == 2), new c3(this, 23)});
        buttons.add(new Object[]{"v1st:wifi", this.q8() ? "wifi_on_filled_24" : "wifi_off_filled_24", "Wi-Fi", Boolean.valueOf(this.E3(D4.c) >= 0 && this.u == 9), new c3(this, 24)});
        buttons.add(new Object[]{"v1st:rec", "move_filled_24", "Reset View", Boolean.FALSE, new c3(this, 25)});
        buttons.add(new Object[]{"v1st:all", "settings_filled_24", "See All", Boolean.valueOf(this.E3(D4.c) >= 0 && this.u != 9), new c3(this, 26)});
    }
    int buttonCount = buttons.size();
    float buttonW = 1396.0f / (float) Math.max(1, buttonCount);
    for (int b = 0; b < buttonCount; b++) {
        Object[] button = (Object[]) buttons.get(b);
        String id = (String) button[0];
        String icon = (String) button[1];
        String label = (String) button[2];
        boolean active = ((Boolean) button[3]).booleanValue();
        Runnable action = (Runnable) button[4];
        RectF buttonRect = new RectF((float) b * buttonW + dockL, 184.0f, (float) (b + 1) * buttonW + dockL, 298.0f);
        boolean hovered = this.a4(id);
        int fill = active || hovered ? 0xFF42444B : 0;
        if (fill != 0) {
            canvas.save();
            canvas.clipRect(buttonRect);
            this.z6(canvas, dockL, 174.0f, dockR, 298.0f, 10.0f, fill);
            canvas.restore();
        }
        if (b > 0) {
            this.w1.setColor(0x18FFFFFF);
            float buttonL = buttonRect.left;
            canvas.drawRect(buttonL, 198.0f, buttonL + 1.0f, 284.0f, this.w1);
        }
        this.M1(canvas, icon, buttonRect.centerX(), buttonRect.centerY() - 14.0f, 32.0f, -1);
        this.f8(canvas, label, buttonRect.centerX(), buttonRect.bottom - 18.0f, 19.5f, active || hovered ? -1 : 0xFFD4D6DC, this.z1, Paint.Align.CENTER, buttonW - 14.0f);
        this.i6(1, id, buttonRect, new e3(0, action, this));
    }
    float centerX = surfaceW * 0.5f;
    float addFriendX = centerX - 56.0f;
    float profileX = centerX + 56.0f;
    RectF addFriendRect = new RectF(addFriendX - 42.0f, 308.0f, addFriendX + 42.0f, 392.0f);
    this.w0(canvas, 1, "v1:addfr", addFriendRect, 42.0f, 0xFF2B2D32, 0xFF43454C, new c3(this, 27));
    this.C5(canvas, addFriendRect, 42.0f, 0x24FFFFFF, 1.2f);
    this.M1(canvas, "friends_add_filled_24", addFriendX, 350.0f, 32.0f, 0xFFF2F2F2);
    RectF profileRect = new RectF(profileX - 42.0f, 308.0f, profileX + 42.0f, 392.0f);
    if (this.a4("v1:prof") || this.E3(D4.f) >= 0) {
        this.w1.setColor(0x44FFFFFF);
        canvas.drawCircle(profileX, 350.0f, 46.0f, this.w1);
    }
    this.r0(canvas, profileX, 350.0f, 42.0f);
    this.w1.setColor(0xFF1A1B1E);
    float dotX = profileX - 27.0f;
    canvas.drawCircle(dotX, 377.0f, 9.5f, this.w1);
    this.w1.setColor(0xFF47D147);
    canvas.drawCircle(dotX, 377.0f, 6.8f, this.w1);
    this.i6(1, "v1:prof", profileRect, new z0(this, 29));
    this.i6(1, "grab:dock", new RectF(dockL, 290.0f, addFriendRect.left - 12.0f, 404.0f), null).k = true;
}
