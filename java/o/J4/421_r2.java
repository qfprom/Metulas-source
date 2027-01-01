// FRAGMENT
// Draws the Profile panel. v44, v57, v50: page with the full avatar, "more" menu and account dialog. v17 and v1 (and
// Rift, Home 1.0): page with the side bar "Overview". j8 = photo picker (q2), b8 = edit profile (B1).
// Suggested name: drawProfilePanel
// Note: o.a, o.s, o.I and so on are classes of package "o"; fields of J4 have the same names.
public final void r2(Canvas canvas, float w, float h) {
    if (this.x4()) {
        // LEFT OUT: Steam
        return;
    }
    this.p3();
    this.L7();
    if (!this.y8 && !this.x8) {
        this.M4();
    }
    if (this.j8) {
        this.q2(canvas, 56.0f, 36.0f, w - 56.0f);
        return;
    }
    if (this.b8) {
        this.B1(canvas, w);
        return;
    }
    if (!this.J7()) {
        canvas.save();
        canvas.clipRect(0.0f, 0.0f, 310.0f, h);
        this.z6(canvas, 0.0f, 0.0f, 334.0f, h, 16.0f, this.d);
        canvas.restore();
        this.w1.setColor(0x16FFFFFF);
        canvas.drawRect(309.0f, 0.0f, 310.0f, h, this.w1);
        Paint.Align align4 = Paint.Align.LEFT;
        this.f8(canvas, "Profile", 34.0f, 64.0f, 34.0f, this.f, this.A1, align4, 260.0f);
        RectF overviewRect = new RectF(18.0f, 96.0f, 292.0f, 152.0f);
        this.z6(canvas, overviewRect.left, overviewRect.top, overviewRect.right, overviewRect.bottom, 8.0f, this.i);
        this.f8(canvas, "Overview", overviewRect.left + 20.0f, overviewRect.centerY() + 8.0f, 22.0f, 0xFFFFFFFF, this.A1, align4, overviewRect.width() - 32.0f);
        this.r0(canvas, 436.0f, 186.0f, 72.0f);
        this.w1.setColor(this.a);
        canvas.drawCircle(486.0f, 236.0f, 13.0f, this.w1);
        this.w1.setColor(0xFF47D147);
        canvas.drawCircle(486.0f, 236.0f, 9.0f, this.w1);
        this.i6(this.N3, "prof:pfpClick", new RectF(364.0f, 114.0f, 508.0f, 258.0f), new m3(this, 7));
        float maxWidth = w - 542.0f - 48.0f;
        String nameText = this.p4() ? "Guest Mode" : this.b1();
        this.f8(canvas, nameText, 542.0f, 168.0f, 34.0f, this.f, this.A1, align4, maxWidth);
        String userText = this.p4() ? "Not signed in  \u2022  Offline" : "@".concat(this.W5());
        this.f8(canvas, userText, 542.0f, 206.0f, 22.0f, this.h, this.z1, align4, maxWidth);
        String bio = this.U5();
        String statusText = this.u4() ? "Online  \u2022  Oculus Rift Core 2.0" : this.q4() ? "Online  \u2022  Oculus Home" : "Online  \u2022  Oculus Quest";
        if (!bio.isEmpty()) {
            statusText = bio;
        }
        this.f8(canvas, statusText, 542.0f, 242.0f, 19.0f, this.h, this.z1, align4, maxWidth);
        RectF editRect2 = new RectF(364.0f, 324.0f, 574.0f, 382.0f);
        this.w0(canvas, this.N3, "prof:edit", editRect2, 8.0f, this.i, this.j, new m3(this, 7));
        Paint.Align align5 = Paint.Align.CENTER;
        this.f8(canvas, "Edit Profile", editRect2.centerX(), editRect2.centerY() + 8.0f, 21.0f, 0xFFFFFFFF, this.A1, align5, 0.0f);
        float editRight = editRect2.right;
        RectF switchRect = new RectF(editRight + 18.0f, 324.0f, editRight + 240.0f, 382.0f);
        this.w0(canvas, this.N3, "prof:switch", switchRect, 8.0f, this.e, this.l, new m3(this, 14));
        this.f8(canvas, "Switch Account", switchRect.centerX(), switchRect.centerY() + 8.0f, 21.0f, this.f, this.A1, align5, 0.0f);
        if (!this.d8) {
            return;
        }
        this.z6(canvas, 0.0f, 0.0f, w, h, 16.0f, 0xB8000000);
        float dialogLeft = (w - 640.0f) / 2.0f;
        float dialogTop = (h - 320.0f) / 2.0f;
        float dialogRight = dialogLeft + 640.0f;
        float dialogBottom = dialogTop + 320.0f;
        this.z6(canvas, dialogLeft, dialogTop, dialogRight, dialogBottom, 12.0f, this.a);
        this.C5(canvas, new RectF(dialogLeft, dialogTop, dialogRight, dialogBottom), 12.0f, 0x2AFFFFFF, 1.5f);
        float dialogX = dialogLeft + 32.0f;
        this.f8(canvas, "Switch Account", dialogX, dialogTop + 54.0f, 26.0f, this.f, this.A1, align4, 320.0f);
        String signedInAs = this.p4() ? "Guest" : "@".concat(this.W5());
        this.f8(canvas, o.a.m("Signed in as ", signedInAs), dialogX, dialogTop + 110.0f, 21.0f, this.h, this.z1, align4, 576.0f);
        RectF swCloseRect = new RectF(dialogRight - 180.0f, dialogBottom - 78.0f, dialogRight - 28.0f, dialogBottom - 24.0f);
        this.w0(canvas, this.N3, "prof:swClose", swCloseRect, 8.0f, this.e, this.l, new m3(this, 13));
        this.f8(canvas, "Close", swCloseRect.centerX(), swCloseRect.centerY() + 8.0f, 20.0f, this.f, this.A1, align5, 0.0f);
        return;
    }
    boolean isV57 = this.C4();
    float radius = isV57 ? 26.0f : 10.0f;
    RectF switchRect2 = new RectF(w - 244.0f, 24.0f, w - 32.0f, 76.0f);
    this.w0(canvas, this.N3, "prof:switch", switchRect2, radius, this.e, this.l, new m3(this, 15));
    this.M1(canvas, "profile_circle_filled_24", switchRect2.left + 28.0f, switchRect2.centerY(), 24.0f, this.f);
    Paint.Align align6 = Paint.Align.LEFT;
    this.f8(canvas, "Switch Account", switchRect2.left + 52.0f, switchRect2.centerY() + 7.0f, 19.0f, this.f, this.A1, align6, switchRect2.width() - 62.0f);
    int avatarId = o.a.b(this.a1, "av_id", 0, 31, 0);
    Bitmap ownAvatar = this.H0;
    Bitmap avatar = ownAvatar == null || ownAvatar.isRecycled() ? this.w8[avatarId] : ownAvatar;
    float avatarAreaLeft = w * 0.5f;
    float avatarAreaRight = w - 18.0f;
    float avatarX = (avatarAreaLeft + avatarAreaRight) * 0.5f;
    if (avatar == null || avatar.isRecycled()) {
        this.M1(canvas, "fb_avatar_filled_24", avatarX, 0.55f * h, 120.0f, this.h);
    } else {
        float aspect = (float) avatar.getWidth() / (float) Math.max(1, avatar.getHeight());
        float avatarHeight = Math.min(h - 90.0f, (avatarAreaRight - avatarAreaLeft) / Math.max(0.4f, aspect));
        float halfWidth = aspect * avatarHeight * 0.5f;
        canvas.drawBitmap(avatar, null, new RectF(avatarX - halfWidth, h - avatarHeight, avatarX + halfWidth, h), new Paint(3));
    }
    L22: {
        this.i6(this.N3, "prof:avClick", new RectF(avatarAreaLeft + 20.0f, 110.0f, avatarAreaRight - 18.0f, h - 10.0f), new m3(this, 16));
        this.r0(canvas, 132.0f, 228.0f, 60.0f);
        this.i6(this.N3, "prof:pfpClick", new RectF(72.0f, 168.0f, 192.0f, 288.0f), new m3(this, 7));
        float textWidth = 0.54f * w - 220.0f;
        int lineColor;
        Typeface lineTypeface;
        String lineText;
        if (this.p4()) {
            this.f8(canvas, "Guest Mode", 220.0f, 210.0f, 30.0f, this.f, this.A1, align6, textWidth);
            this.f8(canvas, "Not signed in  \u2022  Offline", 220.0f, 244.0f, 20.0f, this.h, this.z1, align6, textWidth);
            lineColor = this.h;
            lineTypeface = this.z1;
            lineText = "Sign in in Settings \u203a Accounts to add friends & chat.";
        } else {
            this.f8(canvas, this.b1(), 220.0f, 210.0f, 30.0f, this.f, this.A1, align6, textWidth);
            this.f8(canvas, "@".concat(this.W5()), 220.0f, 244.0f, 20.0f, this.h, this.z1, align6, textWidth);
            String bioText = this.U5();
            if (!bioText.isEmpty()) {
                this.v8(canvas, bioText, 220.0f, 276.0f, textWidth, 18.0f, this.h, 24.0f);
                break L22;
            }
            lineColor = this.h;
            lineTypeface = this.z1;
            lineText = "Online  \u2022  Active in Metulas";
        }
        this.f8(canvas, lineText, 220.0f, 276.0f, 17.0f, lineColor, lineTypeface, align6, textWidth);
    }
    float radius2 = isV57 ? 29.0f : 10.0f;
    RectF editRect3 = new RectF(72.0f, 408.0f, 268.0f, 466.0f);
    this.w0(canvas, this.N3, "prof:edit", editRect3, radius2, this.i, this.l, new m3(this, 17));
    this.M1(canvas, "edit_filled_24", editRect3.left + 30.0f, editRect3.centerY(), 24.0f, 0xFFF0F0F0);
    this.f8(canvas, "Edit Profile", editRect3.left + 54.0f, editRect3.centerY() + 7.0f, 20.0f, 0xFFF0F0F0, this.A1, align6, editRect3.width() - 64.0f);
    float avatarButtonLeft = editRect3.right + 14.0f;
    RectF avatarRect = new RectF(avatarButtonLeft, 408.0f, 196.0f + avatarButtonLeft, 466.0f);
    this.w0(canvas, this.N3, "prof:avatar", avatarRect, radius2, this.e, this.l, new m3(this, 18));
    this.M1(canvas, "fb_avatar_filled_24", avatarRect.left + 30.0f, avatarRect.centerY(), 24.0f, this.f);
    this.f8(canvas, "Edit Avatar", avatarRect.left + 54.0f, avatarRect.centerY() + 7.0f, 20.0f, this.f, this.A1, align6, avatarRect.width() - 64.0f);
    float moreLeft = avatarRect.right + 14.0f;
    RectF moreRect = new RectF(moreLeft, 408.0f, 58.0f + moreLeft, 466.0f);
    int hand = this.N3;
    int moreColor = this.c8 ? this.l : this.e;
    this.w0(canvas, hand, "prof:more", moreRect, radius2, moreColor, this.l, new m3(this, 19));
    this.M1(canvas, "more_vertical_filled_24", moreRect.centerX(), moreRect.centerY(), 26.0f, this.f);
    if (this.c8) {
        float menuLeft = Math.min(w - 264.0f - 24.0f, moreRect.left);
        float menuTop = moreRect.bottom + 10.0f;
        boolean isLight = this.a1.getInt("theme", 0) == 1;
        int menuHalfRadius = isV57 ? 14 : 6;
        float menuRadius = (float) menuHalfRadius * 2.0f;
        float menuRight = menuLeft + 264.0f;
        float menuBottom = menuTop + 224.0f;
        this.z6(canvas, menuLeft + 2.0f, menuTop + 5.0f, menuRight + 2.0f, menuBottom + 5.0f, menuRadius, 0x44000000);
        this.z6(canvas, menuLeft, menuTop, menuRight, menuBottom, menuRadius, isV57 ? this.o : isLight ? 0xFFEBEBEB : 0xFF3E4046);
        this.C5(canvas, new RectF(menuLeft, menuTop, menuRight, menuBottom), menuRadius, isLight ? 0x22000000 : 0x26FFFFFF, 1.2f);
        String[] menuItems = new String[] {"Accounts on This Headset", "People & Friends", "Change Username", "Privacy & Permissions"};
        Runnable[] menuActions = new Runnable[4];
        menuActions[0] = new m3(this, 8);
        menuActions[1] = new m3(this, 9);
        menuActions[2] = new m3(this, 10);
        menuActions[3] = new m3(this, 11);
        int item = 0;
        while (item < 4) {
            float menuItemsTop = menuTop + 8.0f;
            int itemNext = item + 1;
            RectF mRect = new RectF(menuLeft + 8.0f, (float) (item * 52) + menuItemsTop, menuRight - 8.0f, menuItemsTop + (float) (itemNext * 52) - 4.0f);
            this.w0(canvas, this.N3, o.a.f("prof:m:", item), mRect, (float) (isV57 ? 10 : 4) * 2.0f, 0x00000000, this.l, menuActions[item]);
            this.f8(canvas, menuItems[item], mRect.left + 16.0f, mRect.centerY() + 7.0f, 18.0f, this.f, this.z1, Paint.Align.LEFT, mRect.width() - 28.0f);
            item = itemNext;
        }
    }
    if (!this.d8) {
        return;
    }
    this.i1[this.N3].clear();
    this.z6(canvas, 0.0f, 0.0f, w, h, (float) (isV57 ? 20 : 12) * 2.0f, 0xB8000000);
    float accountsLeft = (w - 640.0f) / 2.0f;
    float accountsTop = (h - 400.0f) / 2.0f;
    float accountsRadius = (float) (isV57 ? 16 : 10) * 2.0f;
    float accountsRight = accountsLeft + 640.0f;
    float accountsBottom = accountsTop + 400.0f;
    this.z6(canvas, accountsLeft, accountsTop, accountsRight, accountsBottom, accountsRadius, this.a);
    this.C5(canvas, new RectF(accountsLeft, accountsTop, accountsRight, accountsBottom), accountsRadius, 0x2AFFFFFF, 1.5f);
    float accountsX = accountsLeft + 32.0f;
    this.f8(canvas, "Switch Account", accountsX, accountsTop + 54.0f, 26.0f, this.f, this.A1, Paint.Align.LEFT, 320.0f);
    float accountsInnerRight = accountsRight - 28.0f;
    this.R7(canvas, "prof:swManage", new RectF(accountsRight - 230.0f, accountsTop + 20.0f, accountsInnerRight, accountsTop + 68.0f), "Manage Accounts", false, new m3(this, 12));
    float cardTop = accountsTop + 98.0f;
    for (int i = 0; i < this.Y7.size(); i++) {
        A4 account = (A4) this.Y7.get(i);
        boolean isActive = account.a.equals(this.a8);
        float cardLeft = (float) i * 150.0f + accountsX;
        RectF swRect = new RectF(cardLeft, cardTop, cardLeft + 136.0f, 188.0f + cardTop);
        float cardRadius = (float) (isV57 ? 12 : 6) * 2.0f;
        this.w0(canvas, this.N3, o.a.f("prof:sw:", i), swRect, cardRadius, this.e, this.l, new n3(this, account, 0));
        if (isActive) {
            this.C5(canvas, swRect, cardRadius, this.j, 2.5f);
        }
        this.f1(canvas, account, swRect.centerX(), swRect.top + 66.0f, 38.0f);
        String roleText = account.g ? "Admin" : "Secondary";
        Paint.Align align7 = Paint.Align.CENTER;
        this.f8(canvas, roleText, swRect.centerX(), swRect.top + 126.0f, 15.0f, this.h, this.z1, align7, 124.0f);
        this.f8(canvas, account.b, swRect.centerX(), 158.0f + swRect.top, 18.0f, this.f, this.A1, align7, 120.0f);
    }
    this.R7(canvas, "prof:swClose", new RectF(accountsRight - 172.0f, accountsBottom - 74.0f, accountsInnerRight, accountsBottom - 24.0f), "Close", false, new m3(this, 13));
}

