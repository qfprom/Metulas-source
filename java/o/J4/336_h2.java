// FRAGMENT
// Draws the party / call page of People: tool bar, screen share or member tiles, game invite banner,
// member menu and the "Invite to Party" dialog. No theme branch of its own, only v57 radius and colours.
// Suggested name: drawPartyPage
// Note: o.a, o.s, o.i and so on are classes of package "o"; fields of J4 have the same names.
public final void h2(Canvas canvas, float w, float h) {
    boolean isV57 = this.C4();
    float radius = isV57 ? 26.0f : 12.0f;
    int halfRadius = isV57 ? 14 : 8;
    float radius4 = (float) halfRadius * 2.0f;
    float right = w - 36.0f;
    RectF backRect = new RectF(36.0f, 26.0f, 88.0f, 78.0f);
    float x3;
    this.w0(canvas, this.N3, "pty:back", backRect, 26.0f, 0x00000000, this.l, new x3(this, 21));
    this.M1(canvas, "arrow_left_filled_24", backRect.centerX(), backRect.centerY(), 28.0f, this.f);
    this.f8(canvas, "Party", 100.0f, 62.0f, 30.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
    ArrayList memberIds = new ArrayList();
    ArrayList memberNames = new ArrayList();
    if (this.d1 != null) {
        for (int m = 0; m < this.d1.G0.size(); m++) {
            String memberId = (String) this.d1.G0.get(m);
            if (memberId != null && !memberId.isEmpty()) {
                memberIds.add(memberId);
                String memberName = m < this.d1.H0.size() ? (String) this.d1.H0.get(m) : null;
                if (memberName == null || memberName.isEmpty()) {
                    R4 memberFriend = (R4) this.d1.f.get(memberId);
                    memberName = memberFriend == null ? memberId : memberFriend.b;
                }
                memberNames.add(memberName);
            }
        }
    }
    if (memberIds.isEmpty()) {
        String partyName = this.A7;
        if (partyName != null && !partyName.equals("Open Party")) {
            String partnerId = this.f1;
            memberIds.add(partnerId == null ? this.A7 : partnerId);
            memberNames.add(this.A7);
        }
    }
    boolean isAlone = memberIds.isEmpty();
    Paint.Align align = Paint.Align.LEFT;
    this.f8(canvas, o.a.e(Math.max(0, 7 - memberIds.size()), " spots available \u00b7 Invite only"), 198.0f, 60.0f, 20.0f, this.h, this.z1, align, 420.0f);
    RectF leaveRect = new RectF(right - 76.0f, 26.0f, right, 78.0f);
    this.w0(canvas, this.N3, "pty:leave", leaveRect, radius, 0xFFD63232, 0xFFE84848, new d4(this, 8));
    this.M1(canvas, "party_leave_filled_24", leaveRect.centerX(), leaveRect.centerY(), 26.0f, 0xFFFFFFFF);
    float leaveLeft = leaveRect.left;
    RectF audioRect = new RectF(leaveLeft - 132.0f, 26.0f, leaveLeft - 14.0f, 78.0f);
    this.w0(canvas, this.N3, "pty:audio", audioRect, radius, this.f7 ? this.e : this.i, this.l, new x3(this, 25));
    String icon = this.f7 ? "microphone_off_filled_24" : "volume_on_filled_24";
    float audioIconX = audioRect.centerX();
    this.M1(canvas, icon, audioIconX, audioRect.centerY(), 26.0f, this.f7 ? this.f : 0xFFF0F0F0);
    float audioLeft = audioRect.left;
    RectF addRect = new RectF(audioLeft - 204.0f, 26.0f, audioLeft - 14.0f, 78.0f);
    this.w0(canvas, this.N3, "pty:add", addRect, radius, this.i7 ? this.i : this.e, this.l, new x3(this, 26));
    this.M1(canvas, "friends_add_filled_24", addRect.left + 26.0f, addRect.centerY(), 24.0f, this.i7 ? 0xFFF0F0F0 : this.f);
    x3 = addRect.left + 50.0f;
    this.f8(canvas, "Add to Party", x3, addRect.centerY() + 8.0f, 20.0f, this.i7 ? 0xFFF0F0F0 : this.f, this.A1, align, 0.0f);
    float addLeft = addRect.left;
    RectF setRect = new RectF(addLeft - 66.0f, 26.0f, addLeft - 14.0f, 78.0f);
    this.w0(canvas, this.N3, "pty:set", setRect, 26.0f, 0x00000000, this.l, new x3(this, 27));
    this.M1(canvas, "settings_filled_24", setRect.centerX(), setRect.centerY(), 26.0f, this.f);
    T4 social = this.d1;
    boolean isSharing = social != null && social.C;
    if (!isAlone) {
        T4 social2 = this.d1;
        if (social2 != null && social2.M) {
            float setLeft = setRect.left;
            RectF shareRect = new RectF(setLeft - 186.0f, 26.0f, setLeft - 14.0f, 78.0f);
            this.w0(canvas, this.N3, "pty:share", shareRect, radius, isSharing ? this.i : this.e, this.l, new T2(7, this, isSharing));
            this.M1(canvas, "desktop_filled_24", shareRect.left + 26.0f, shareRect.centerY(), 24.0f, isSharing ? 0xFFF0F0F0 : this.f);
            String shareLabel = isSharing ? "Stop Share" : "Share Screen";
            this.f8(canvas, shareLabel, shareRect.left + 50.0f, shareRect.centerY() + 7.0f, 19.0f, isSharing ? 0xFFF0F0F0 : this.f, this.A1, align, shareRect.width() - 56.0f);
        }
    }
    T4 social3 = this.d1;
    Bitmap bitmap;
    boolean isRemoteFrame;
    if (social3 == null) {
        bitmap = null;
        isRemoteFrame = false;
    } else {
        Object frameLock = social3.B;
        synchronized (frameLock) {
            if (this.d1.D != null && !this.d1.D.isRecycled() && System.currentTimeMillis() - this.d1.F < 8000L) {
                isRemoteFrame = true;
                bitmap = this.d1.D;
            } else if (this.d1.C && this.d1.E != null && !this.d1.E.isRecycled()) {
                isRemoteFrame = false;
                bitmap = this.d1.E;
            } else {
                isRemoteFrame = false;
                bitmap = null;
            }
        }
    }
    int memberCount = memberIds.size();
    int tileCount = memberCount + 1;
    float gap = tileCount > 3 ? 16.0f : 28.0f;
    float memberCountF = (float) memberCount;
    float gapTotal = memberCountF * gap;
    float tileWidth = Math.min(420.0f, (w - 72.0f - gapTotal) / (float) Math.max(1, tileCount));
    float tilesLeft = (w - ((float) tileCount * tileWidth + gapTotal)) / 2.0f;
    if (bitmap != null) {
        float videoAreaHeight = Math.max(240.0f, h - 184.0f - 104.0f);
        float videoWidth = Math.min(w - 96.0f, Math.min(videoAreaHeight, 480.0f) * 16.0f / 9.0f);
        float videoHeight = 9.0f * videoWidth / 16.0f;
        float videoLeft = (w - videoWidth) / 2.0f;
        float videoTop = Math.max(0.0f, (videoAreaHeight - videoHeight) / 2.0f) + 104.0f;
        RectF videoRect = new RectF(videoLeft, videoTop, videoWidth + videoLeft, videoTop + videoHeight);
        this.z6(canvas, videoRect.left, videoRect.top, videoRect.right, videoRect.bottom, 12.0f, 0xFF101216);
        try {
            synchronized (this.d1.B) {
                if (!bitmap.isRecycled()) {
                    canvas.save();
                    Path path = new Path();
                    path.addRoundRect(videoRect, 12.0f, 12.0f, Path.Direction.CW);
                    canvas.clipPath(path);
                    canvas.drawBitmap(bitmap, null, videoRect, this.x1);
                    canvas.restore();
                }
            }
        } catch (Throwable ignored) {
            // all errors while drawing the frame are ignored
        }
        this.C5(canvas, videoRect, 12.0f, 0x33FFFFFF, 1.5f);
        String shareCaption = !isRemoteFrame ? "You  \u00b7  Sharing Your Screen" : o.a.i("@", this.A7, "  \u00b7  Live Screen Share");
        float captionWidth = this.X4(shareCaption, 17.0f, this.A1) + 38.0f;
        float captionLeft = videoRect.left + 14.0f;
        float videoRectTop = videoRect.top;
        this.z6(canvas, captionLeft, videoRectTop + 14.0f, captionWidth + captionLeft, 46.0f + videoRectTop, 16.0f, 0xCC181A1F);
        this.w1.setColor(0xFFFF453A);
        canvas.drawCircle(videoRect.left + 30.0f, videoRect.top + 30.0f, 5.0f, this.w1);
        this.f8(canvas, shareCaption, 44.0f + videoRect.left, videoRect.top + 36.0f, 17.0f, 0xFFFFFFFF, this.A1, Paint.Align.LEFT, 0.0f);
        float cy = h - 142.0f;
        float smallTileWidth = Math.min(240.0f, (w - 120.0f) / (float) Math.max(1, tileCount));
        float smallTilesX = w * 0.5f - memberCountF * smallTileWidth * 0.5f;
        for (int i = 0; i < tileCount; i++) {
            float cx = (float) i * smallTileWidth + smallTilesX;
            T4 social4 = this.d1;
            float smallLevel = i == 0 ? social4 == null ? 0.0f : social4.u() : social4 == null ? 0.0f : social4.x();
            if (smallLevel > 0.04f) {
                this.C5(canvas, new RectF(cx - 26.0f - 4.0f, cy - 26.0f - 4.0f, cx + 26.0f + 4.0f, cy + 26.0f + 4.0f), 30.0f, Math.round(smallLevel * 255.0f) << 24 | 0x004CD964, 3.2f);
            }
            if (i == 0) {
                this.r0(canvas, cx, cy, 26.0f);
                this.f8(canvas, "You", cx + 26.0f + 12.0f, cy + 6.0f, 19.0f, this.f, this.A1, Paint.Align.LEFT, smallTileWidth - 72.0f);
            } else {
                int smallIndex = i - 1;
                String smallId = (String) memberIds.get(smallIndex);
                String smallName = (String) memberNames.get(smallIndex);
                ArrayList smallRows = this.H0();
                int smallRowCount = smallRows.size();
                int j = 0;
                E4 smallRow;
                while (true) {
                    if (j >= smallRowCount) {
                        smallRow = null;
                        break;
                    }
                    E4 smallCandidate = (E4) smallRows.get(j);
                    String smallCandidateId = smallCandidate.a;
                    if (smallCandidateId != null && smallCandidateId.equals(smallId)) {
                        smallRow = smallCandidate;
                        break;
                    }
                    String smallCandidateName = smallCandidate.b;
                    if (smallCandidateName != null && smallCandidateName.equals(smallName)) {
                        smallRow = smallCandidate;
                        break;
                    }
                    j++;
                }
                if (smallRow != null) {
                    this.p2(canvas, smallRow, cx, cy, 26.0f);
                } else {
                    this.w1.setColor(0xFF3A3E44);
                    canvas.drawCircle(cx, cy, 26.0f, this.w1);
                }
                this.f8(canvas, smallName, cx + 26.0f + 12.0f, cy + 6.0f, 19.0f, this.f, this.A1, Paint.Align.LEFT, smallTileWidth - 72.0f);
            }
        }
    } else {
        for (int tile = 0; tile < tileCount; tile++) {
            float tileLeft = o.a.l(tileWidth, gap, (float) tile, tilesLeft);
            RectF tileRect = new RectF(tileLeft, 128.0f, tileLeft + tileWidth, 688.0f);
            this.z6(canvas, tileRect.left, tileRect.top, tileRect.right, tileRect.bottom, radius4, this.e);
            float avatarX = tileRect.centerX();
            float avatarY = tileRect.top + 110.0f;
            float radius2 = tileCount > 3 ? 52.0f : 66.0f;
            T4 social5 = this.d1;
            float voiceLevel = tile == 0 ? social5 == null ? 0.0f : social5.u() : social5 == null ? 0.0f : social5.x();
            if (voiceLevel > 0.04f) {
                this.C5(canvas, new RectF(avatarX - radius2 - 5.0f, avatarY - radius2 - 5.0f, avatarX + radius2 + 5.0f, avatarY + radius2 + 5.0f), radius2 + 5.0f, Math.round(voiceLevel * 255.0f) << 24 | 0x004CD964, 3.5f);
            }
            if (tile == 0) {
                this.r0(canvas, avatarX, avatarY, radius2);
                this.w1.setColor(this.f7 ? 0xFFB01717 : voiceLevel > 0.12f ? 0xFF1F7A3E : 0xFF2B2E33);
                float badgeOffset = radius2 * 0.72f;
                float cx2 = avatarX + badgeOffset;
                float cy2 = avatarY + badgeOffset;
                canvas.drawCircle(cx2, cy2, 18.0f, this.w1);
                this.M1(canvas, this.f7 ? "microphone_off_filled_24" : "microphone_on_filled_24", cx2, cy2, 20.0f, 0xFFFFFFFF);
                Paint.Align align2 = Paint.Align.CENTER;
                float maxWidth = tileWidth - 32.0f;
                this.f8(canvas, "You", avatarX, tileRect.top + 224.0f, 26.0f, this.f, this.A1, align2, maxWidth);
                this.f8(canvas, "Leader", avatarX, tileRect.top + 256.0f, 20.0f, this.h, this.z1, align2, maxWidth);
            } else {
                int memberIndex = tile - 1;
                String tileId = (String) memberIds.get(memberIndex);
                String tileName = (String) memberNames.get(memberIndex);
                ArrayList tileRows = this.H0();
                int tileRowCount = tileRows.size();
                int k = 0;
                E4 tileRow;
                while (true) {
                    if (k >= tileRowCount) {
                        tileRow = null;
                        break;
                    }
                    int kNext = k + 1;
                    E4 candidate = (E4) tileRows.get(k);
                    String candidateId = candidate.a;
                    if (candidateId != null && candidateId.equals(tileId)) {
                        tileRow = candidate;
                        break;
                    }
                    String candidateName = candidate.b;
                    if (candidateName != null && candidateName.equals(tileName)) {
                        tileRow = candidate;
                        break;
                    }
                    k = kNext;
                }
                if (tileRow != null) {
                    this.p2(canvas, tileRow, avatarX, avatarY, radius2);
                } else {
                    this.w1.setColor(0xFF3A3E44);
                    canvas.drawCircle(avatarX, avatarY, radius2, this.w1);
                    this.M1(canvas, "profile_filled_48", avatarX, avatarY, 70.0f, this.h);
                }
                if (tile == 1) {
                    float tileRight = tileRect.right;
                    float tileTop = tileRect.top;
                    RectF moreRect = new RectF(tileRight - 56.0f, tileTop + 14.0f, tileRight - 12.0f, tileTop + 58.0f);
                    this.w0(canvas, this.N3, "pty:more", moreRect, 22.0f, 0x00000000, this.l, new x3(this, 28));
                    this.M1(canvas, "more_vertical_filled_24", moreRect.centerX(), moreRect.centerY(), 26.0f, this.h);
                }
                Paint.Align align3 = Paint.Align.CENTER;
                float maxWidth2 = tileWidth - 32.0f;
                this.f8(canvas, tileName, avatarX, tileRect.top + 224.0f, 26.0f, this.f, this.A1, align3, maxWidth2);
                this.f8(canvas, "In Party", avatarX, tileRect.top + 256.0f, 20.0f, 0xFF6BE467, this.z1, align3, maxWidth2);
            }
            RectF homeRect = new RectF(tileRect.left + 20.0f, tileRect.top + 296.0f, tileRect.right - 20.0f, tileRect.bottom - 20.0f);
            float homeLeft = homeRect.left;
            float homeTop = homeRect.top;
            float homeRight = homeRect.right;
            float homeBottom = homeRect.bottom;
            this.z6(canvas, homeLeft, homeTop, homeRight, homeBottom, isV57 ? 20.0f : 12.0f, isV57 ? 0xFF142129 : 0xFF1D1E21);
            this.M1(canvas, "home_filled_24", homeRect.centerX(), homeRect.centerY() - 22.0f, 46.0f, 0xFFFFFFFF);
            String ownHomeName = this.w3(this.u3());
            String homeTitle;
            String homeSubtitle;
            if (tile == 0) {
                homeTitle = ownHomeName;
                homeSubtitle = "Your Home";
            } else {
                int homeIndex = tile - 1;
                String homeOwnerId = (String) memberIds.get(homeIndex);
                String homeOwnerName = (String) memberNames.get(homeIndex);
                T4 social6 = this.d1;
                R4 homeOwner = social6 == null ? null : (R4) social6.f.get(homeOwnerId);
                String ownersHome = o.a.h(homeOwnerName, "\'s Home");
                if (homeOwner != null && homeOwner.e != null && !homeOwner.e.isEmpty()) {
                    homeTitle = homeOwner.e;
                    homeSubtitle = ownersHome;
                } else {
                    homeTitle = "Home";
                    homeSubtitle = ownersHome;
                }
            }
            Paint.Align align4 = Paint.Align.CENTER;
            this.f8(canvas, homeSubtitle, homeRect.centerX(), 34.0f + homeRect.centerY(), 22.0f, 0xFFFFFFFF, this.A1, align4, homeRect.width() - 20.0f);
            this.f8(canvas, homeTitle, homeRect.centerX(), homeRect.centerY() + 62.0f, 18.0f, 0xAAFFFFFF, this.z1, align4, homeRect.width() - 20.0f);
        }
    }
    float footerTop = h - 102.0f;
    this.w1.setColor(0x28000000);
    canvas.drawRect(0.0f, footerTop, w, h, this.w1);
    this.z6(canvas, 36.0f, footerTop + 22.0f, 92.0f, footerTop + 78.0f, 16.0f, this.e);
    this.M1(canvas, "explore_filled_24", 64.0f, footerTop + 50.0f, 28.0f, this.f);
    Paint.Align align5 = Paint.Align.LEFT;
    this.f8(canvas, "Invite your party to an app", 112.0f, footerTop + 58.0f, 22.0f, this.h, this.z1, align5, 600.0f);
    this.R7(canvas, "pty:chooseApp", new RectF(right - 240.0f, footerTop + 20.0f, right, footerTop + 80.0f), "Invite to Game", true, new x3(this, 29));
    T4 social7 = this.d1;
    if (social7 != null && social7.J != null) {
        String invitePackage = this.d1.J;
        String inviteApp = this.d1.K == null ? invitePackage : this.d1.K;
        String inviteFrom = this.d1.I == null ? "Friend" : this.d1.I;
        String inviteData = this.d1.H;
        o.s app = this.D3(invitePackage);
        boolean isInstalled = app != null && !app.h && this.o4(app);
        RectF inviteRect = new RectF(40.0f, 94.0f, w - 40.0f, 166.0f);
        float inviteLeft = inviteRect.left;
        float inviteTop = inviteRect.top;
        this.z6(canvas, inviteLeft, inviteTop, inviteRect.right, inviteRect.bottom, 16.0f, isInstalled ? 0xFF1E365C : 0xFF3A2424);
        this.C5(canvas, inviteRect, 16.0f, isInstalled ? 0x88317CF2 : 0x88E84848, 1.5f);
        this.M1(canvas, "apps_filled_48", inviteRect.left + 36.0f, inviteRect.centerY(), 28.0f, isInstalled ? 0xFF72B0FF : 0xFFFF7A7A);
        StringBuilder inviteText = new StringBuilder("@");
        inviteText.append(inviteFrom);
        inviteText.append(" invited you to ");
        inviteText.append(inviteApp);
        this.f8(canvas, inviteText.toString(), inviteRect.left + 68.0f, 31.0f + inviteRect.top, 20.0f, 0xFFFFFFFF, this.A1, align5, inviteRect.width() - 370.0f);
        this.f8(canvas, isInstalled ? "You have this game installed \u2014 tap Join to play together" : "You don\'t have this game installed on your headset", inviteRect.left + 68.0f, inviteRect.top + 56.0f, 16.0f, 0xCCFFFFFF, this.z1, align5, inviteRect.width() - 370.0f);
        float inviteRight = inviteRect.right;
        RectF dismissRect = new RectF(inviteRight - 122.0f, inviteRect.top + 14.0f, inviteRight - 14.0f, inviteRect.bottom - 14.0f);
        this.R7(canvas, "callinv:dismiss", dismissRect, "Dismiss", false, new d4(this, 10));
        if (isInstalled) {
            float dismissLeft = dismissRect.left;
            RectF joinRect = new RectF(dismissLeft - 140.0f, inviteRect.top + 14.0f, dismissLeft - 12.0f, inviteRect.bottom - 14.0f);
            this.R7(canvas, "callinv:join", joinRect, "Join Game", true, new o.q(this, inviteData, inviteApp, app, 7));
        }
    }
    if (this.n7) {
        this.s1(canvas, w, h);
    }
    if (this.h7 && !isAlone) {
        this.i6(this.N3, "pty:mdismiss", new RectF(0.0f, 0.0f, w, h), new C3(this, 0));
        float menuLeft = tilesLeft + tileWidth + gap + tileWidth - 60.0f;
        float menuRight = menuLeft + 280.0f;
        this.z6(canvas, menuLeft, 190.0f, menuRight, 406.0f, 12.0f, this.o);
        String[] menuItems = new String[] {"View profile", "Block", "Report"};
        int item = 0;
        while (item < 3) {
            String itemLabel = menuItems[item];
            int itemNext = item + 1;
            RectF mRect = new RectF(menuLeft + 8.0f, (float) (item * 66) + 198.0f, menuRight - 8.0f, 198.0f + (float) (itemNext * 66));
            this.w0(canvas, this.N3, o.a.f("pty:m:", item), mRect, 8.0f, 0x00000000, this.l, new R2(this, item, 24));
            this.f8(canvas, itemLabel, mRect.left + 20.0f, mRect.centerY() + 8.0f, 22.0f, this.f, this.z1, Paint.Align.LEFT, 0.0f);
            item = itemNext;
        }
    }
    if (!this.i7) {
        return;
    }
    this.i6(this.N3, "pty:adismiss", new RectF(0.0f, 0.0f, w, h), new x3(this, 22));
    float addPanelLeft = (w - 480.0f) / 2.0f;
    float addPanelRight = addPanelLeft + 480.0f;
    this.z6(canvas, addPanelLeft, 120.0f, addPanelRight, 640.0f, 16.0f, this.o);
    this.f8(canvas, "Invite to Party", addPanelLeft + 24.0f, 168.0f, 24.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
    RectF acloseRect = new RectF(addPanelRight - 58.0f, 132.0f, addPanelRight - 14.0f, 176.0f);
    this.w0(canvas, this.N3, "pty:aclose", acloseRect, 22.0f, 0x00000000, this.l, new x3(this, 22));
    this.M1(canvas, "close_filled_24", acloseRect.centerX(), acloseRect.centerY(), 22.0f, this.h);
    T4 social8 = this.d1;
    List onlineFriends = social8 == null ? Collections.EMPTY_LIST : social8.t();
    int f;
    float friendTop;
    if (!onlineFriends.isEmpty()) {
        f = 0;
        friendTop = 196.0f;
    } else {
        float addPanelX = addPanelLeft + 240.0f;
        this.f8(canvas, "Add friends in People to invite them", addPanelX, 360.0f, 20.0f, this.h, this.z1, Paint.Align.CENTER, 432.0f);
        this.R7(canvas, "pty:goadd", new RectF(addPanelX - 110.0f, 396.0f, addPanelX + 110.0f, 448.0f), "Add Friends", true, new x3(this, 23));
        f = 0;
        friendTop = 196.0f;
    }
    while (f < onlineFriends.size() && 70.0f + friendTop < 624.0f) {
        R4 inviteFriend;
        RectF friendRect;
        boolean inParty;
        L72: {
            inviteFriend = (R4) onlineFriends.get(f);
            friendRect = new RectF(addPanelLeft + 16.0f, friendTop, addPanelRight - 16.0f, 68.0f + friendTop);
            this.z6(canvas, friendRect.left, friendRect.top, friendRect.right, friendRect.bottom, 12.0f, this.e);
            E4 friendRow = new E4();
            friendRow.a = inviteFriend.a;
            friendRow.b = inviteFriend.b;
            friendRow.e = inviteFriend.b();
            friendRow.h = inviteFriend.f;
            this.p2(canvas, friendRow, friendRect.left + 32.0f, friendRect.centerY(), 22.0f);
            this.f8(canvas, o.a.m("@", inviteFriend.b), friendRect.left + 66.0f, friendRect.centerY() + 7.0f, 20.0f, this.f, this.A1, Paint.Align.LEFT, friendRect.width() - 210.0f);
            T4 social9 = this.d1;
            if (social9 != null) {
                String inviteFriendId = inviteFriend.a;
                if (inviteFriendId != null && (inviteFriendId.equals(social9.r) || social9.G0.contains(inviteFriendId))) {
                    inParty = true;
                    break L72;
                }
            }
            inParty = false;
        }
        RectF invRect = new RectF(friendRect.right - 130.0f, friendRect.centerY() - 20.0f, friendRect.right - 10.0f, friendRect.centerY() + 20.0f);
        String label = inParty ? "In Party" : "Invite";
        this.R7(canvas, o.a.f("pty:inv:", f), invRect, label, !inParty, new o.p(this, inParty, inviteFriend, 2));
        friendTop = friendTop + 76.0f;
        f++;
    }
}

