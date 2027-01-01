// FRAGMENT
// Selects the dock by menu version, then draws the v44 (menu_ver 0) and v50 (menu_ver 7) dock: bar y 114..290, or ..358 with a party row.
// Suggested name: drawDock. Not in the package list, but the v44 and v50 dock is only here. Classes, not J4 fields: o.J4, o.a.
public final void w1(Canvas canvas) {
    if (this.C4()) {
        this.A1(canvas);
        return;
    }
    if (this.A4()) {
        this.z1(canvas);
        return;
    }
    if (this.z4()) {
        this.y1(canvas);
        return;
    }
    if (this.u4()) {
        // LEFT OUT: Rift
        return;
    }
    if (this.x4()) {
        // LEFT OUT: Steam
        return;
    }
    if (this.q4()) {
        // LEFT OUT: Home 1.0
        return;
    }
    float surfaceW = (float) J4.I9[1];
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
    float dockW = (float) 4 * 116.0f + 252.0f + (recent.isEmpty() ? 0.0f : (float) recent.size() * 116.0f + 24.0f) + 116.0f + 16.0f;
    float dockL = (surfaceW - dockW) / 2.0f;
    float dockR = dockL + dockW;
    float dockB = (this.A7 != null || this.e1 != null ? 68.0f : 0.0f) + 290.0f;
    this.z6(canvas, dockL, 114.0f, dockR, dockB, this.B4() ? 50.0f : 24.0f, this.b);
    this.B5 = new RectF(dockL, 114.0f, dockR, dockB);
    RectF quickRect = new RectF(18.0f + dockL, 136.0f, 160.0f + dockL, 268.0f);
    this.w0(canvas, 1, "dock:quick", quickRect, 12.0f, this.E3(D4.b) < 0 ? 0 : this.l, this.l, new k4(this, 1));
    float clockX = dockL + 29.0f;
    float clockW = this.f8(canvas, this.G3(this.m4() ? "H:mm" : "h:mm", Locale.getDefault()), clockX, 179.0f, 30.0f, this.g, this.z1, Paint.Align.LEFT, 0.0f);
    if (!this.m4()) {
        this.f8(canvas, this.G3("a", Locale.US).toUpperCase(Locale.ROOT), clockX + clockW + 4.4f, 169.4f, 16.4f, this.g, this.A1, Paint.Align.LEFT, 0.0f);
    }
    this.M1(canvas, this.t0(), dockL + 54.0f, 240.0f, 42.0f, this.f);
    this.M1(canvas, this.q8() ? "wifi_on_filled_24" : "wifi_off_filled_24", dockL + 120.0f, 240.0f, 40.0f, this.f);
    String tip;
    float tipX;
    if (this.a4("dock:quick")) {
        if (this.b4 < 0) {
            tip = "Quick settings";
        } else {
            String charging = this.c4 ? " \u00b7 Charging" : "";
            tip = "Headset " + this.b4 + "%" + charging;
        }
        tipX = quickRect.centerX();
    } else {
        tipX = 0.0f;
        tip = null;
    }
    float columnX = dockL + 206.0f;
    float columnL = columnX - 32.0f;
    float columnR = 32.0f + columnX;
    this.w0(canvas, 1, "dock:profile", new RectF(columnL, 138.0f, columnR, 202.0f), 32.0f, this.E3(D4.f) < 0 ? 0 : this.l, this.l, new k4(this, 14));
    this.r0(canvas, columnX, 170.0f, 24.0f);
    if (this.a4("dock:profile")) {
        tipX = columnX;
        tip = "Profile";
    }
    this.w0(canvas, 1, "dock:notif", new RectF(columnL, 208.0f, columnR, 272.0f), 12.0f, this.E3(D4.j) < 0 ? 0 : this.l, this.l, new k4(this, 15));
    this.M1(canvas, "notifications_filled_24", columnX, 240.0f, 40.0f, this.f);
    if (!NotifListener.j().isEmpty()) {
        this.w1.setColor(this.j);
        canvas.drawCircle(columnX + 14.0f, 226.0f, 8.0f, this.w1);
    }
    if (this.a4("dock:notif")) {
        tip = "Notifications";
        tipX = columnX;
    }
    float innerL = dockL + 16.0f;
    float x = innerL + 236.0f;
    for (int i = 0; i < 4; i++) {
        z4 tile = J4.Y9[i];
        RectF tileRect = new RectF(x + 10.0f, 154.0f, x + 106.0f, 250.0f);
        String tileId = "dock:".concat((String) tile.b);
        boolean open = ((String) tile.b).equals("share") ? this.E3(D4.e) >= 0 : ((String) tile.b).equals("explore") ? this.E3(D4.k) >= 0 : ((String) tile.b).equals("people") ? this.E3(D4.n) >= 0 : ((String) tile.b).equals("store") ? this.E3(D4.o) >= 0 : ((String) tile.b).equals("browser") ? this.E3(D4.l) >= 0 : this.E3(D4.d) >= 0 && this.M3[this.E3(D4.d)].p == tile;
        this.d1(canvas, tileRect, tile.a, tileId, open);
        if (((String) tile.b).equals("people") && this.d1 != null && !this.p4()) {
            int unread = this.d1.z();
            if (unread > 0) {
                float badgeX = tileRect.right - 6.0f;
                float badgeY = tileRect.top + 6.0f;
                this.w1.setColor(0xFF317CF2);
                canvas.drawCircle(badgeX, badgeY, 19.0f, this.w1);
                this.f8(canvas, unread <= 9 ? String.valueOf(unread) : "9+", badgeX, 7.6f + badgeY, 21.0f, -1, this.A1, Paint.Align.CENTER, 0.0f);
            }
        }
        float nextX = x + 116.0f;
        this.i6(1, tileId, new RectF(x, 114.0f, nextX, 290.0f), new W3(this, tile, 3));
        if (this.a4(tileId)) {
            tip = (String) tile.c;
            tipX = tileRect.centerX();
        }
        x = nextX;
    }
    if (!recent.isEmpty()) {
        this.w1.setColor(this.k);
        float dividerX = x + 12.0f;
        canvas.drawRect(dividerX - 1.0f, 166.0f, dividerX + 1.0f, 238.0f, this.w1);
        int recentCount = recent.size();
        x += 24.0f;
        for (int r = 0; r < recentCount; r++) {
            Object item = recent.get(r);
            RectF itemRect = new RectF(x + 10.0f, 154.0f, x + 106.0f, 250.0f);
            float itemR = x + 116.0f;
            RectF itemHit = new RectF(x, 114.0f, itemR, 290.0f);
            if (item instanceof D4) {
                D4 itemPanel = (D4) item;
                String runId = "run:".concat(String.valueOf(itemPanel));
                String runLabel = itemPanel == D4.l ? "Browser" : itemPanel == D4.c ? "Settings" : "Files";
                this.d1(canvas, itemRect, itemPanel == D4.l ? 1 : itemPanel == D4.c ? 5 : 3, runId, this.E3(itemPanel) >= 0);
                this.i6(1, runId, itemHit, new X2(this, itemPanel, 1));
                if (this.a4(runId)) {
                    tip = runLabel;
                    tipX = itemRect.centerX();
                }
            } else {
                s app = (s) item;
                boolean running = app.a.equals(this.v2) || app.a.equals(this.U2);
                String dynId = a.m("dyn:", app.a);
                String dynCloseId = a.m("dynx:", app.a);
                boolean dynHovered = this.a4(dynId) || this.a4(dynCloseId);
                this.g0(canvas, itemRect, app, 16.0f, false, 1.0f);
                if (dynHovered) {
                    this.z6(canvas, itemRect.left, itemRect.top, itemRect.right, itemRect.bottom, 16.0f, this.l);
                }
                if (running) {
                    RectF dynRing = new RectF(itemRect.left - 3.0f, itemRect.top - 3.0f, itemRect.right + 3.0f, itemRect.bottom + 3.0f);
                    this.C5(canvas, new RectF(itemRect.left - 4.5f, itemRect.top - 4.5f, itemRect.right + 4.5f, itemRect.bottom + 4.5f), 20.5f, 0x481A8CFF, 6.5f);
                    this.C5(canvas, dynRing, 19.0f, 0xFF1A8CFF, 3.8f);
                }
                this.i6(1, dynId, itemHit, new Y2(this, running, app, 3));
                if (running) {
                    this.A6(canvas, itemRect.centerX());
                }
                if (dynHovered) {
                    tip = app.b;
                    tipX = itemRect.centerX();
                }
            }
            x = itemR;
        }
    }
    RectF appsRect = new RectF(x + 10.0f, 154.0f, x + 106.0f, 250.0f);
    this.z6(canvas, appsRect.left, appsRect.top, appsRect.right, appsRect.bottom, 16.0f, this.a4("dock:apps") ? this.l : this.c);
    this.M1(canvas, "apps_filled_48", appsRect.centerX(), appsRect.centerY(), 52.0f, this.f);
    this.i6(1, "dock:apps", new RectF(x, 114.0f, x + 116.0f, 290.0f), new k4(this, 16));
    if (this.a4("dock:apps")) {
        tip = "Library";
        tipX = appsRect.centerX();
    }
    this.D5 = new RectF();
    float grabY;
    if (this.e1 == null || this.A7 != null) {
        if (this.A7 == null) {
            grabY = 304.0f;
        } else {
            this.w1.setColor(this.k);
            canvas.drawRect(innerL, 290.0f, dockR - 16.0f, 291.5f, this.w1);
            float viewL = dockL + 14.0f;
            RectF viewRect = new RectF(viewL, 300.0f, 216.0f + viewL, 348.0f);
            this.w0(canvas, 1, "dp:view", viewRect, 16.0f, 0xFF1E7E3E, 0xFF28964D, new d4(this, 5));
            this.M1(canvas, "party_join_filled_24", viewRect.left + 30.0f, viewRect.centerY(), 24.0f, -1);
            this.f8(canvas, "View Party", viewRect.left + 54.0f, viewRect.centerY() + 8.0f, 21.0f, -1, this.A1, Paint.Align.LEFT, 0.0f);
            float leaveR = dockR - 14.0f;
            RectF leaveRect = new RectF(leaveR - 84.0f, 300.0f, leaveR, 348.0f);
            this.w0(canvas, 1, "dp:leave", leaveRect, 16.0f, 0xFFD63232, 0xFFE84848, new d4(this, 8));
            this.M1(canvas, "party_leave_filled_24", leaveRect.centerX(), leaveRect.centerY(), 26.0f, -1);
            float segmentsR = leaveRect.left - 14.0f;
            float segmentsL = segmentsR - 318.0f;
            boolean light = this.a1.getInt("theme", 0) == 1;
            int segmentActive = light ? 0xFFE6E6E6 : 0xFF4A4B4F;
            this.z6(canvas, segmentsL, 300.0f, segmentsR, 348.0f, 16.0f, light ? 0xFFAFAFAF : 0xFF1A1B1E);
            float partyL = segmentsL + 4.0f;
            RectF partyRect = new RectF(partyL, 304.0f, 114.0f + partyL, 344.0f);
            float partyR = partyRect.right;
            RectF muteRect = new RectF(partyR, 304.0f, 86.0f + partyR, 344.0f);
            RectF appRect = new RectF(muteRect.right, 304.0f, segmentsR - 4.0f, 344.0f);
            this.w0(canvas, 1, "dp:party", partyRect, 12.0f, this.d7 == 0 ? segmentActive : 0, this.l, new k4(this, 2));
            int partyMode = this.d7;
            this.f8(canvas, "Party", partyRect.centerX(), partyRect.centerY() + 8.0f, 20.0f, partyMode == 0 ? this.f : this.h, partyMode == 0 ? this.A1 : this.z1, Paint.Align.CENTER, 0.0f);
            this.w0(canvas, 1, "dp:mute", muteRect, 12.0f, this.d7 == 1 ? segmentActive : 0, this.l, new k4(this, 8));
            this.M1(canvas, "microphone_off_filled_24", muteRect.centerX(), muteRect.centerY(), 24.0f, this.d7 == 1 ? this.f : this.h);
            this.w0(canvas, 1, "dp:app", appRect, 12.0f, this.d7 == 2 ? segmentActive : 0, this.l, new k4(this, 9));
            int appMode = this.d7;
            this.f8(canvas, "App", appRect.centerX(), appRect.centerY() + 8.0f, 20.0f, appMode == 2 ? this.f : this.h, appMode == 2 ? this.A1 : this.z1, Paint.Align.CENTER, 0.0f);
            if (this.a4("dp:view")) {
                tip = "View Party";
                tipX = viewRect.centerX();
            } else if (this.a4("dp:party")) {
                tip = "Switch to party voice chat";
                tipX = partyRect.centerX();
            } else if (this.a4("dp:mute")) {
                tip = this.d7 == 1 ? "Microphone muted" : "Mute microphone";
                tipX = muteRect.centerX();
            } else if (this.a4("dp:app")) {
                tip = "Switch to app voice chat";
                tipX = appRect.centerX();
            } else if (this.a4("dp:leave")) {
                tip = "Leave party";
                tipX = leaveRect.centerX();
            }
            grabY = 372.0f;
        }
    } else {
        R4 invite = this.e1;
        this.w1.setColor(this.k);
        canvas.drawRect(innerL, 290.0f, dockR - 16.0f, 291.5f, this.w1);
        this.M1(canvas, "party_join_filled_24", dockL + 36.0f, 324.0f, 26.0f, 0xFF4CD964);
        this.f8(canvas, a.h(invite.b, " invited you to a Party"), dockL + 62.0f, 332.0f, 21.0f, this.f, this.A1, Paint.Align.LEFT, dockW - 360.0f);
        float declineR = dockR - 14.0f;
        RectF declineRect = new RectF(declineR - 124.0f, 300.0f, declineR, 348.0f);
        this.w0(canvas, 1, "dp:decline", declineRect, 16.0f, 0xFFD63232, 0xFFE84848, new z0(this, 10));
        this.f8(canvas, "Decline", declineRect.centerX(), declineRect.centerY() + 8.0f, 20.0f, -1, this.A1, Paint.Align.CENTER, 0.0f);
        float acceptR = declineRect.left - 12.0f;
        RectF acceptRect = new RectF(acceptR - 134.0f, 300.0f, acceptR, 348.0f);
        this.w0(canvas, 1, "dp:accept", acceptRect, 16.0f, 0xFF1E7E3E, 0xFF28964D, new Q2(this, invite, 0));
        this.f8(canvas, "Join Party", acceptRect.centerX(), acceptRect.centerY() + 8.0f, 20.0f, -1, this.A1, Paint.Align.CENTER, 0.0f);
        grabY = 372.0f;
    }
    boolean grabHovered = this.a4("grab:dock");
    float centerX = surfaceW / 2.0f;
    this.z6(canvas, centerX - (float) (grabHovered ? 110 : 90), grabY, centerX + (float) (grabHovered ? 110 : 90), grabY + 12.0f, 6.0f, grabHovered ? -1 : 0xCCF0F0F0);
    RectF grabRect = new RectF(centerX - 170.0f, grabY - 12.0f, centerX + 170.0f, Math.min((float) J4.J9[1], grabY + 36.0f));
    this.C5 = grabRect;
    this.i6(1, "grab:dock", grabRect, null).k = true;
    if (this.Q3 != 0) {
        String countdown = String.valueOf(Math.max(1, 3 - (int) (this.F1 - this.T3)));
        this.z6(canvas, centerX - 45.0f, 8.0f, centerX + 45.0f, 80.0f, 16.0f, this.n);
        this.f8(canvas, countdown, centerX, 62.0f, 46.0f, this.f, this.A1, Paint.Align.CENTER, 0.0f);
    }
    if (tip == null) {
        return;
    }
    this.d8(canvas, (int) surfaceW, tipX, 110.0f, tip);
}
