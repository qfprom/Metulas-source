// FRAGMENT
// Draws the v57 dock (menu_ver 1) on surface 1 (1440 x 420): bar y 168..268, tiles 68 wide, 49 px icons.
// Suggested name: drawDockV57. Classes, not J4 fields: o.J4, o.a.
public final void A1(Canvas canvas) {
    float surfaceW = (float) J4.I9[1];
    boolean light = this.a1.getInt("theme", 0) == 1;
    this.g8();
    ArrayList recent = new ArrayList();
    D4[] systemPanels = new D4[]{D4.l, D4.i, D4.c};
    for (int p = 0; p < 3; p++) {
        D4 panel = systemPanels[p];
        if (this.E3(panel) >= 0 || this.E5.contains(panel)) {
            recent.add(panel);
        }
    }
    String runningPkg = this.v2;
    s runningApp = runningPkg == null ? null : this.D3(runningPkg);
    if (runningApp != null) {
        recent.add(runningApp);
    }
    ArrayList pinned = this.N5();
    int pinnedCount = pinned.size();
    for (int k = 0; k < pinnedCount; k++) {
        s pinnedApp = this.D3((String) pinned.get(k));
        if (pinnedApp != null && recent.size() < 4 && !recent.contains(pinnedApp)) {
            recent.add(pinnedApp);
        }
    }
    String clock = this.G3(this.m4() ? "H:mm" : "h:mm a", Locale.getDefault());
    float clockW = this.X4(clock, 18.5f, this.A1);
    float quickW = clockW + 16.0f + 11.0f + 19.0f + 10.0f + 34.0f + 16.0f;
    float appsW = (float) 4 * 68.0f + (recent.isEmpty() ? 0.0f : (float) recent.size() * 68.0f + 28.0f) + 68.0f + 32.0f;
    float dockW = Math.min(surfaceW - 24.0f, Math.max(102.0f + quickW + 16.0f + 54.0f + 12.0f + 54.0f + appsW + 176.0f, 1352.0f));
    float dockL = (surfaceW - dockW) / 2.0f;
    float dockR = dockW + dockL;
    this.F5(canvas, dockL, 168.0f, dockR, 268.0f, 29.0f);
    this.C5(canvas, new RectF(dockL + 0.5f, 168.5f, dockR - 0.5f, 267.5f), 29.0f, light ? 0x1E000000 : 0x1EFFFFFF, 1.3f);
    this.B5 = new RectF(dockL, 168.0f, dockR, 268.0f);
    float innerL = dockL + 28.0f;
    int pillColor = light ? 0xFFC8D2DB : 0xFF343E4C;
    int pillActive = light ? 0xFFB6C3CE : 0xFF455362;
    float profileX = innerL + 26.0f;
    float profileScale = this.T5(1, "dock:profile");
    RectF profileRect = new RectF(profileX - 26.0f - 4.0f, 188.0f, profileX + 26.0f + 4.0f, 248.0f);
    this.w0(canvas, 1, "dock:profile", profileRect, profileRect.height() / 2.0f, this.E3(D4.f) < 0 ? 0 : pillActive, this.l, new z0(this, 29));
    canvas.save();
    canvas.scale(profileScale, profileScale, profileX, 218.0f);
    this.r0(canvas, profileX, 218.0f, 26.0f);
    this.w1.setColor(light ? 0xFFD9E0E7 : 0xFF1C2B33);
    float dotX = 17.68f + profileX;
    canvas.drawCircle(dotX, 235.68f, 6.5f, this.w1);
    this.w1.setColor(0xFF4CD964);
    canvas.drawCircle(dotX, 235.68f, 4.5f, this.w1);
    canvas.restore();
    float tipX;
    String tip;
    if (this.a4("dock:profile")) {
        tipX = profileX;
        tip = "Profile";
    } else {
        tipX = 0.0f;
        tip = null;
    }
    float quickL = innerL + 70.0f;
    RectF quickRect = new RectF(quickL, 190.0f, quickL + quickW, 246.0f);
    this.w0(canvas, 1, "dock:quick", quickRect, 28.0f, this.E3(D4.b) < 0 ? pillColor : pillActive, this.l, new U2(this, 14));
    float quickScale = this.T5(1, "dock:quick");
    canvas.save();
    canvas.scale(quickScale, quickScale, quickRect.centerX(), quickRect.centerY());
    float clockX = quickRect.left + 16.0f;
    this.f8(canvas, clock, clockX, 224.5f, 18.5f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
    float wifiX = clockX + clockW + 11.0f + 9.5f;
    this.M1(canvas, this.q8() ? "wifi_rounded_filled_16" : "wifi_off_filled_24", wifiX, 218.0f, 19.0f, this.f);
    Drawable battery = this.b4(this.l8());
    if (battery != null) {
        battery.setTint(this.f);
        float batteryL = wifiX + 9.5f + 10.0f;
        battery.setBounds(Math.round(batteryL), Math.round(208.5f), Math.round(batteryL + 34.0f), Math.round(227.5f));
        battery.draw(canvas);
    }
    canvas.restore();
    if (this.a4("dock:quick")) {
        if (this.b4 < 0) {
            tip = "Quick Settings";
        } else {
            String charging = this.c4 ? " Charging" : "";
            tip = "Quick Settings \u00b7 " + this.b4 + "%" + charging;
        }
        tipX = quickRect.centerX();
    }
    float notifL = quickW + 16.0f + quickL;
    RectF notifRect = new RectF(notifL, 191.0f, notifL + 54.0f, 245.0f);
    this.w0(canvas, 1, "dock:notif", notifRect, 27.0f, this.E3(D4.j) < 0 ? pillColor : pillActive, this.l, new U2(this, 2));
    float notifScale = this.T5(1, "dock:notif");
    this.M1(canvas, "notifications_rounded_filled_16", notifRect.centerX(), notifRect.centerY(), 20.5f * notifScale, this.f);
    if (!NotifListener.j().isEmpty()) {
        this.w1.setColor(0xFF0A84FF);
        canvas.drawCircle(notifRect.right - 9.0f, notifRect.top + 9.0f, 4.8f, this.w1);
    }
    if (this.a4("dock:notif")) {
        tip = "Notifications";
        tipX = notifRect.centerX();
    }
    float searchL = notifL + 66.0f;
    RectF searchRect = new RectF(searchL, 191.0f, searchL + 54.0f, 245.0f);
    this.w0(canvas, 1, "dock:search", searchRect, 27.0f, pillColor, this.l, new U2(this, 15));
    float searchScale = this.T5(1, "dock:search");
    this.M1(canvas, "search_filled_24", searchRect.centerX(), searchRect.centerY(), searchScale * 19.5f, this.f);
    if (this.a4("dock:search")) {
        tip = "Search";
        tipX = searchRect.centerX();
    }
    float appsL = dockR - appsW;
    if (appsL > searchRect.right + 12.0f) {
        this.i6(1, "grab:dock_space", new RectF(searchRect.right + 6.0f, 168.0f, appsL - 6.0f, 268.0f), null).k = true;
    }
    int tileStroke = light ? 0x1A000000 : 0x20FFFFFF;
    float x = appsL;
    for (int i = 0; i < 4; i++) {
        z4 tile = J4.Y9[i];
        String tileId = "dock:".concat((String) tile.b);
        boolean hovered = this.a4(tileId);
        Float hoverAnim = (Float) this.R2.get(tileId);
        float hover = hoverAnim == null ? (hovered ? 1.0f : 0.0f) : J4.h3(hoverAnim.floatValue());
        float press = this.T5(1, tileId);
        float tileCx = x + 34.0f;
        float tileHalf = 49.0f * press / 2.0f;
        RectF tileRect = new RectF(tileCx - tileHalf, 218.0f - tileHalf, tileCx + tileHalf, 218.0f + tileHalf);
        boolean open = ((String) tile.b).equals("share") ? this.E3(D4.e) >= 0 : ((String) tile.b).equals("explore") ? this.E3(D4.k) >= 0 : ((String) tile.b).equals("people") ? this.E3(D4.n) >= 0 : ((String) tile.b).equals("store") ? this.E3(D4.o) >= 0 : ((String) tile.b).equals("browser") ? this.E3(D4.l) >= 0 : this.E3(D4.d) >= 0 && this.M3[this.E3(D4.d)].p == tile;
        boolean focused = open && (((String) tile.b).equals("explore") && this.M3[0].a == D4.k || ((String) tile.b).equals("store") && this.M3[0].a == D4.o || ((String) tile.b).equals("people") && this.M3[0].a == D4.n || ((String) tile.b).equals("share") && this.M3[0].a == D4.e);
        float tileRadius = 17.0f * press;
        this.Q3(canvas, tileRect, tileRadius, tile.a);
        this.C5(canvas, tileRect, tileRadius, tileStroke, 1.0f);
        this.M1(canvas, ((String) tile.b).equals("explore") ? "feed_filled_24" : ((String) tile.b).equals("share") ? "camera_filled_24" : J4.T9[tile.a], tileRect.centerX(), tileRect.centerY(), press * 26.4f, -1);
        if (hover > 0.01f) {
            this.z6(canvas, tileRect.left, tileRect.top, tileRect.right, tileRect.bottom, tileRadius, J4.C6(0x28FFFFFF, hover));
        }
        if (open) {
            this.z6(canvas, tileCx - 7.0f, 259.0f, tileCx + 7.0f, 262.5f, 1.75f, focused ? 0xFF4DA3FF : light ? 0x991C2B33 : 0xC0DCE6EE);
        }
        if (((String) tile.b).equals("people") && this.d1 != null && !this.p4()) {
            int unread = this.d1.z();
            if (unread > 0) {
                float badgeX = tileRect.right - 1.5f;
                float badgeY = tileRect.top + 1.5f;
                this.w1.setColor(0xFF0A84FF);
                canvas.drawCircle(badgeX, badgeY, 10.5f, this.w1);
                this.f8(canvas, unread <= 9 ? String.valueOf(unread) : "9+", badgeX, badgeY + 4.2f, 12.5f, -1, this.A1, Paint.Align.CENTER, 0.0f);
            }
        }
        float nextX = x + 68.0f;
        this.i6(1, tileId, new RectF(x, 168.0f, nextX, 268.0f), new W3(this, tile, 3));
        if (hovered) {
            if (((String) tile.b).equals("explore")) {
                tip = "Horizon Feed";
            } else if (((String) tile.b).equals("share")) {
                tip = "Camera";
            } else {
                tip = (String) tile.c;
            }
            tipX = tileCx;
        }
        x = nextX;
    }
    if (!recent.isEmpty()) {
        this.w1.setColor(light ? 0x2A000000 : 0x38FFFFFF);
        float dividerX = 14.0f + x;
        canvas.drawRect(dividerX - 0.7f, 198.0f, dividerX + 0.7f, 238.0f, this.w1);
        int recentCount = recent.size();
        x += 28.0f;
        for (int r = 0; r < recentCount; r++) {
            Object item = recent.get(r);
            float itemCx = x + 34.0f;
            float itemR = x + 68.0f;
            RectF itemHit = new RectF(x, 168.0f, itemR, 268.0f);
            if (item instanceof D4) {
                D4 itemPanel = (D4) item;
                String runId = "run:".concat(String.valueOf(itemPanel));
                boolean runHovered = this.a4(runId);
                Float runAnim = (Float) this.R2.get(runId);
                float runHover = runAnim == null ? (runHovered ? 1.0f : 0.0f) : J4.h3(runAnim.floatValue());
                float runPress = this.T5(1, runId);
                float runHalf = 49.0f * runPress / 2.0f;
                RectF runRect = new RectF(itemCx - runHalf, 218.0f - runHalf, itemCx + runHalf, 218.0f + runHalf);
                int runIcon = itemPanel == D4.l ? 1 : itemPanel == D4.c ? 5 : 3;
                String runLabel = itemPanel == D4.l ? "Browser" : itemPanel == D4.c ? "Settings" : "Files";
                float runRadius = 17.0f * runPress;
                this.Q3(canvas, runRect, runRadius, runIcon);
                this.C5(canvas, runRect, runRadius, tileStroke, 1.0f);
                this.M1(canvas, J4.T9[runIcon], runRect.centerX(), runRect.centerY(), runPress * 26.4f, -1);
                if (runHover > 0.01f) {
                    this.z6(canvas, runRect.left, runRect.top, runRect.right, runRect.bottom, runRadius, J4.C6(0x28FFFFFF, runHover));
                }
                if (this.E3(itemPanel) >= 0) {
                    I4 runWindow = this.M3[0];
                    this.z6(canvas, itemCx - 7.0f, 259.0f, itemCx + 7.0f, 262.5f, 1.75f, !runWindow.b || runWindow.a != itemPanel ? (light ? 0x991C2B33 : 0xC0DCE6EE) : 0xFF4DA3FF);
                }
                this.i6(1, runId, itemHit, new X2(this, itemPanel, 0));
                if (runHovered) {
                    tip = runLabel;
                    tipX = itemCx;
                }
            } else {
                s app = (s) item;
                boolean running = app.a.equals(this.v2) || app.a.equals(this.U2);
                String dynId = a.m("dyn:", app.a);
                boolean dynHovered = this.a4(dynId);
                Float dynAnim = (Float) this.R2.get(dynId);
                float dynHover = dynAnim == null ? (dynHovered ? 1.0f : 0.0f) : J4.h3(dynAnim.floatValue());
                float dynPress = this.T5(1, dynId);
                float dynHalf = 49.0f * dynPress / 2.0f;
                RectF dynRect = new RectF(itemCx - dynHalf, 218.0f - dynHalf, itemCx + dynHalf, 218.0f + dynHalf);
                float dynRadius = 17.0f * dynPress;
                this.g0(canvas, dynRect, app, dynRadius, false, 1.0f);
                this.C5(canvas, dynRect, dynRadius, tileStroke, 1.0f);
                if (dynHover > 0.01f) {
                    this.z6(canvas, dynRect.left, dynRect.top, dynRect.right, dynRect.bottom, dynRadius, J4.C6(0x28FFFFFF, dynHover));
                }
                if (running) {
                    RectF dynRing = new RectF(dynRect.left - 2.8f, dynRect.top - 2.8f, dynRect.right + 2.8f, dynRect.bottom + 2.8f);
                    this.C5(canvas, new RectF(dynRect.left - 4.5f, dynRect.top - 4.5f, dynRect.right + 4.5f, dynRect.bottom + 4.5f), dynRadius + 4.5f, 0x481A8CFF, 6.0f);
                    this.C5(canvas, dynRing, dynRadius + 2.8f, 0xFF1A8CFF, 3.6f);
                }
                this.i6(1, dynId, itemHit, new Y2(this, running, app, 0));
                if (running) {
                    this.z6(canvas, itemCx - 7.0f, 259.0f, itemCx + 7.0f, 262.5f, 1.75f, 0xFF4DA3FF);
                }
                if (dynHovered) {
                    tip = app.b;
                    tipX = itemCx;
                }
            }
            x = itemR;
        }
    }
    boolean appsHovered = this.a4("dock:apps");
    Float appsAnim = (Float) this.R2.get("dock:apps");
    float appsHover = appsAnim == null ? (appsHovered ? 1.0f : 0.0f) : J4.h3(appsAnim.floatValue());
    float appsPress = this.T5(1, "dock:apps");
    float appsCx = x + 34.0f;
    float appsHalf = 49.0f * appsPress / 2.0f;
    RectF appsRect = new RectF(appsCx - appsHalf, 218.0f - appsHalf, appsCx + appsHalf, 218.0f + appsHalf);
    boolean libraryOpen = this.E3(D4.a) >= 0;
    float appsRadius = 17.0f * appsPress;
    this.z6(canvas, appsRect.left, appsRect.top, appsRect.right, appsRect.bottom, appsRadius, libraryOpen ? pillActive : this.c);
    this.C5(canvas, appsRect, appsRadius, tileStroke, 1.0f);
    if (appsHover > 0.01f) {
        this.z6(canvas, appsRect.left, appsRect.top, appsRect.right, appsRect.bottom, appsRadius, J4.C6(this.l, appsHover));
    }
    this.M1(canvas, "apps_filled_48", appsRect.centerX(), appsRect.centerY(), appsPress * 28.0f, this.f);
    if (libraryOpen) {
        I4 mainWindow = this.M3[0];
        this.z6(canvas, appsCx - 7.0f, 259.0f, appsCx + 7.0f, 262.5f, 1.75f, !mainWindow.b || mainWindow.a != D4.a ? (light ? 0x991C2B33 : 0xC0DCE6EE) : 0xFF4DA3FF);
    }
    this.i6(1, "dock:apps", new RectF(x, 168.0f, x + 68.0f, 268.0f), new U2(this, 1));
    if (appsHovered) {
        tip = "App Library";
        tipX = appsCx;
    }
    this.D5 = new RectF();
    float grabHover = J4.h3(this.G2);
    float grabPointer = this.K2;
    float grabX = !(grabPointer >= 0.0f) ? surfaceW / 2.0f : Math.max(dockL + 130.0f, Math.min(dockR - 130.0f, grabPointer));
    if (grabHover > 0.01f) {
        this.f3(canvas, grabX, 286.0f, 130.0f, 6.0f, grabHover);
    }
    RectF grabRect = new RectF(dockL + 12.0f, 264.0f, dockR - 12.0f, (float) J4.J9[1]);
    this.C5 = grabRect;
    this.i6(1, "grab:dock", grabRect, null).k = true;
    if (this.Q3 != 0) {
        String countdown = String.valueOf(Math.max(1, 3 - (int) (this.F1 - this.T3)));
        float centerX = surfaceW / 2.0f;
        this.z6(canvas, centerX - 45.0f, 8.0f, centerX + 45.0f, 80.0f, 28.0f, this.n);
        this.f8(canvas, countdown, centerX, 62.0f, 46.0f, this.f, this.A1, Paint.Align.CENTER, 0.0f);
    }
    if (tip == null || this.A7 != null || this.e1 != null) {
        return;
    }
    this.d8(canvas, (int) surfaceW, tipX, 156.0f, tip);
}
