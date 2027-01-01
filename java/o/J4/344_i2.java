// FRAGMENT
// Draws the People panel of v44, v17 and v50: tabs, profile page, chats, add friends, settings, friend cards.
// v57 goes to o2, v1 to n2, guests get a locked page, an open party goes to h2.
// Suggested name: drawPeoplePanel
// Note: o.a, o.s, o.i and so on are classes of package "o"; fields of J4 have the same names.
public final void i2(Canvas canvas, float w, float h) {
    if (this.x4()) {
        // LEFT OUT: Steam (this.m2)
        return;
    }
    if (this.u4()) {
        // LEFT OUT: Rift (this.l2)
        return;
    }
    if (this.z4()) {
        this.n2(canvas, w, h);
        return;
    }
    float contentY;
    if (this.p4()) {
        this.z6(canvas, 0.0f, 0.0f, w, h, (float) (this.C4() ? 20 : 12) * 2.0f, this.a);
        float guestX = w / 2.0f;
        this.M1(canvas, "friends_filled_24", guestX, h * 0.3f, 84.0f, this.h);
        this.f8(canvas, "People & Online Features Locked", guestX, h * 0.44f, 32.0f, this.f, this.A1, Paint.Align.CENTER, w - 120.0f);
        this.v8(canvas, "You\'re currently browsing as a Guest. Log in with an existing account or create a free username to add friends, chat, share your screen, and join calls.", w * 0.18f, h * 0.5f, w * 0.64f, 20.0f, this.h, 29.0f);
        float guestLoginLeft = guestX - 230.0f - 12.0f;
        float guestButtonTop = h * 0.65f;
        float guestButtonBottom = guestButtonTop + 58.0f;
        this.R7(canvas, "ppl:guestLogin", new RectF(guestLoginLeft, guestButtonTop, guestLoginLeft + 230.0f, guestButtonBottom), "Log In", true, new f3(this, 22));
        float guestSignupLeft = guestX + 12.0f;
        this.R7(canvas, "ppl:guestSignup", new RectF(guestSignupLeft, guestButtonTop, 230.0f + guestSignupLeft, guestButtonBottom), "Create Account", false, new f3(this, 28));
        return;
    }
    if (this.g7 && this.A7 != null) {
        this.h2(canvas, w, h);
        return;
    }
    if (this.z4()) {
        this.n2(canvas, w, h);
        return;
    }
    if (this.C4()) {
        this.o2(canvas, w, h);
        return;
    }
    canvas.save();
    canvas.clipRect(0.0f, 0.0f, 84.0f, h);
    this.z6(canvas, 0.0f, 0.0f, 124.0f, h + 40.0f, 24.0f, this.d);
    canvas.restore();
    if (this.a7 > 2) {
        this.a7 = 2;
    }
    String[] tabIcons = new String[] {"friends_filled_24", "oculus_chat_filled_24", "settings_filled_24"};
    T4 social = this.d1;
    int unreadCount = social == null ? 0 : social.z();
    int tab = 0;
    Paint paint;
    while (true) {
        paint = this.w1;
        if (tab >= 3) {
            break;
        }
        float tabY = (float) (tab * 86 + 260);
        RectF tabRect = new RectF(14.0f, tabY - 28.0f, 70.0f, tabY + 28.0f);
        boolean isTabSelected = this.a7 == tab && !this.e7 && this.D7 == null;
        this.w0(canvas, this.N3, o.a.f("ppl:tab:", tab), tabRect, 28.0f, isTabSelected ? this.l : 0x00000000, this.l, new R2(this, tab, 12));
        String icon = tabIcons[tab];
        this.M1(canvas, icon, tabRect.centerX(), tabRect.centerY(), 28.0f, isTabSelected ? this.f : this.h);
        if (tab == 1 && unreadCount > 0) {
            paint.setColor(0xFF317CF2);
            canvas.drawCircle(tabRect.right - 10.0f, tabRect.top + 10.0f, 9.0f, paint);
            this.f8(canvas, unreadCount > 9 ? "9+" : String.valueOf(unreadCount), tabRect.right - 10.0f, tabRect.top + 15.0f, 12.0f, 0xFFFFFFFF, this.A1, Paint.Align.CENTER, 0.0f);
        }
        tab++;
    }
    float right = w - 32.0f;
    float listBottom = h - 10.0f;
    R4 profileFriend;
    if (this.D7 != null) {
        RectF backRect = new RectF(112.0f, 24.0f, 166.0f, 78.0f);
        this.w0(canvas, this.N3, "prf:back", backRect, 27.0f, 0x00000000, this.l, new m3(this, 5));
        this.M1(canvas, "arrow_left_filled_24", backRect.centerX(), backRect.centerY(), 28.0f, this.f);
        this.f8(canvas, "Profile", 180.0f, 61.0f, 28.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
        profileFriend = social == null ? null : social.q(this.D7);
        ArrayList friendRows = this.H0();
        int friendRowCount = friendRows.size();
        int r = 0;
        E4 profileRow;
        while (true) {
            if (r >= friendRowCount) {
                profileRow = null;
                break;
            }
            int rNext = r + 1;
            E4 candidate = (E4) friendRows.get(r);
            if (candidate.a.equals(this.D7) || candidate.b.equalsIgnoreCase(this.D7)) {
                profileRow = candidate;
                break;
            }
            r = rNext;
        }
        if (profileRow == null && profileFriend != null) {
            E4 newRow = new E4();
            newRow.a = profileFriend.a;
            String profileName = profileFriend.b;
            newRow.b = profileName;
            newRow.c = o.a.m("@", profileName);
            boolean isOnline = profileFriend.b();
            newRow.e = isOnline;
            newRow.d = isOnline ? profileFriend.d : "Offline";
            newRow.h = profileFriend.f % 6;
            profileRow = newRow;
        }
        float profileX = (112.0f + right) / 2.0f;
        if (profileRow == null) {
            this.f8(canvas, "User not found", profileX, 284.0f, 24.0f, this.h, this.z1, Paint.Align.CENTER, 0.0f);
            return;
        }
        this.p2(canvas, profileRow, profileX, 194.0f, 74.0f);
        Paint.Align align2 = Paint.Align.CENTER;
        float profileMaxWidth = right - 112.0f - 40.0f;
        this.f8(canvas, o.a.m("@", profileRow.b), profileX, 316.0f, 34.0f, this.f, this.A1, align2, profileMaxWidth);
        String statusText = profileRow.d;
        int statusColor = profileRow.e ? 0xFF6BE467 : this.h;
        float rightButtonLeft;
        float rightButtonRight;
        L19: {
            this.f8(canvas, statusText, profileX, 356.0f, 21.0f, statusColor, this.z1, align2, profileMaxWidth);
            float leftButtonLeft = profileX - 208.0f;
            float leftButtonRight = leftButtonLeft + 200.0f;
            this.R7(canvas, "prf:party", new RectF(leftButtonLeft, 406.0f, leftButtonRight, 464.0f), "Start Party", true, new i3(this, profileRow, 1));
            rightButtonLeft = leftButtonRight + 16.0f;
            rightButtonRight = 400.0f + leftButtonLeft + 16.0f;
            this.R7(canvas, "prf:chat", new RectF(rightButtonLeft, 406.0f, rightButtonRight, 464.0f), "Message", false, new i3(this, profileRow, 4));
            String label;
            String hitId;
            RectF rect;
            Runnable onClick;
            if (profileFriend != null && profileFriend.i) {
                RectF rect8 = new RectF(leftButtonLeft, 480.0f, leftButtonRight, 538.0f);
                label = "Remove Friend";
                hitId = "prf:unfr";
                rect = rect8;
                onClick = new Q2(this, profileFriend, 9);
            } else {
                if (profileFriend != null && !profileFriend.k) {
                    this.R7(canvas, "prf:add", new RectF(leftButtonLeft, 480.0f, leftButtonRight, 538.0f), "Add Friend", true, new Q2(this, profileFriend, 10));
                    break L19;
                }
                RectF rect10 = new RectF(leftButtonLeft, 480.0f, leftButtonRight, 538.0f);
                label = "Request Sent";
                hitId = "prf:add";
                rect = rect10;
                onClick = new Z1(3);
            }
            this.R7(canvas, hitId, rect, label, false, onClick);
        }
        this.R7(canvas, "prf:blk", new RectF(rightButtonLeft, 480.0f, rightButtonRight, 538.0f), "Block", false, new o.i(this, profileFriend, profileRow, 10));
        return;
    }
    int currentTab = this.a7;
    if (currentTab == 1) {
        this.e2(canvas, w, h, listBottom);
        return;
    }
    List[] hitLists = this.i1;
    if (this.e7) {
        RectF backRect2 = new RectF(112.0f, 24.0f, 166.0f, 78.0f);
        this.w0(canvas, this.N3, "sug:back", backRect2, 27.0f, 0x00000000, this.l, new f3(this, 23));
        this.M1(canvas, "arrow_left_filled_24", backRect2.centerX(), backRect2.centerY(), 28.0f, this.f);
        Paint.Align align3 = Paint.Align.LEFT;
        this.f8(canvas, "Add Friends", 180.0f, 61.0f, 28.0f, this.f, this.A1, align3, 0.0f);
        String typedName = this.D3 && this.s2.equals("people_add") ? this.L3.toString() : "";
        RectF unameRect = new RectF(112.0f, 94.0f, right - 196.0f, 152.0f);
        this.w0(canvas, this.N3, "sug:uname", unameRect, 29.0f, this.e, this.l, new f3(this, 24));
        if (this.D3 && this.s2.equals("people_add")) {
            this.C5(canvas, unameRect, 29.0f, this.j, 4.0f);
        }
        this.M1(canvas, "search_filled_24", unameRect.left + 28.0f, unameRect.centerY(), 22.0f, this.h);
        String addFieldText = typedName.isEmpty() ? "Add friend by @username\u2026" : typedName;
        this.f8(canvas, addFieldText, 58.0f + unameRect.left, unameRect.centerY() + 8.0f, 21.0f, typedName.isEmpty() ? this.h : this.f, this.z1, align3, unameRect.width() - 78.0f);
        this.R7(canvas, "sug:sendAdd", new RectF(right - 182.0f, 94.0f, right, 152.0f), "Add Friend", true, new f3(this, 25));
        float suggestBottom = h - 12.0f;
        List suggestions = social == null ? Collections.EMPTY_LIST : social.v();
        List sentRequests = social == null ? Collections.EMPTY_LIST : social.w();
        RectF scrollRect = new RectF(104.0f, 168.0f, right + 8.0f, suggestBottom);
        this.i6(this.N3, "scroll", scrollRect, null).j = true;
        int saveCount = o.a.c(hitLists[this.N3], canvas, scrollRect);
        contentY = 172.0f - this.h2;
        float sectionY;
        if (sentRequests.isEmpty()) {
            sectionY = contentY;
        } else {
            this.f8(canvas, "Sent Requests", 112.0f, contentY + 20.0f, 21.0f, this.h, this.A1, align3, 0.0f);
            float sentTop = contentY + 36.0f;
            for (int s = 0; s < sentRequests.size(); s++) {
                R4 sentFriend = (R4) sentRequests.get(s);
                if (sentTop + 88.0f >= 168.0f && sentTop <= suggestBottom) {
                    RectF sentRect = new RectF(112.0f, sentTop, right, 84.0f + sentTop);
                    this.z6(canvas, sentRect.left, sentRect.top, sentRect.right, sentRect.bottom, 12.0f, this.e);
                    E4 sentRow = new E4();
                    sentRow.a = sentFriend.a;
                    sentRow.b = sentFriend.b;
                    sentRow.e = sentFriend.b();
                    sentRow.h = sentFriend.f;
                    this.p2(canvas, sentRow, sentRect.left + 44.0f, sentRect.centerY(), 26.0f);
                    Paint.Align align4 = Paint.Align.LEFT;
                    this.f8(canvas, o.a.m("@", sentFriend.b), sentRect.left + 88.0f, sentRect.centerY() - 2.0f, 22.0f, this.f, this.A1, align4, sentRect.width() - 290.0f);
                    this.f8(canvas, "Pending request", sentRect.left + 88.0f, sentRect.centerY() + 24.0f, 17.0f, this.h, this.z1, align4, sentRect.width() - 290.0f);
                    this.R7(canvas, o.a.f("sug:can:", s), new RectF(sentRect.right - 168.0f, sentRect.centerY() - 22.0f, sentRect.right - 16.0f, sentRect.centerY() + 22.0f), "Cancel", false, new Q2(this, sentFriend, 4));
                }
                sentTop = sentTop + 94.0f;
            }
            sectionY = sentTop + 12.0f;
        }
        String mayKnowTitle = suggestions.isEmpty() ? "People You May Know" : o.a.g("People You May Know (", suggestions.size(), ")");
        this.f8(canvas, mayKnowTitle, 112.0f, sectionY + 20.0f, 21.0f, this.h, this.A1, Paint.Align.LEFT, 0.0f);
        float firstSuggestTop = sectionY + 36.0f;
        float suggestTop;
        if (!suggestions.isEmpty()) {
            suggestTop = firstSuggestTop;
        } else {
            this.f8(canvas, "Enter a @username above to add a friend", (112.0f + right) / 2.0f, firstSuggestTop + 90.0f, 21.0f, this.h, this.z1, Paint.Align.CENTER, right - 112.0f - 80.0f);
            suggestTop = firstSuggestTop + 120.0f;
        }
        for (int g = 0; g < suggestions.size(); g++) {
            R4 suggestFriend = (R4) suggestions.get(g);
            if (suggestTop + 94.0f >= 168.0f && suggestTop <= suggestBottom) {
                RectF suggestRect = new RectF(112.0f, suggestTop, right, suggestTop + 90.0f);
                this.z6(canvas, suggestRect.left, suggestRect.top, suggestRect.right, suggestRect.bottom, 12.0f, this.e);
                E4 suggestRow = new E4();
                suggestRow.a = suggestFriend.a;
                suggestRow.b = suggestFriend.b;
                suggestRow.e = suggestFriend.b();
                suggestRow.h = suggestFriend.f;
                this.p2(canvas, suggestRow, suggestRect.left + 48.0f, suggestRect.centerY(), 28.0f);
                Paint.Align align5 = Paint.Align.LEFT;
                this.f8(canvas, suggestFriend.b, suggestRect.left + 96.0f, suggestRect.centerY() - 4.0f, 23.0f, this.f, this.A1, align5, suggestRect.width() - 360.0f);
                String suggestName = suggestFriend.b;
                String suggestStatus = suggestFriend.b() ? suggestFriend.d : "Offline";
                StringBuilder suggestLine = new StringBuilder("@");
                suggestLine.append(suggestName);
                suggestLine.append(" \u00b7 ");
                suggestLine.append(suggestStatus);
                String suggestLineText = suggestLine.toString();
                float suggestTextX = suggestRect.left + 96.0f;
                float suggestTextY = suggestRect.centerY() + 22.0f;
                int suggestColor = suggestFriend.b() ? 0xFF6BE467 : this.h;
                this.f8(canvas, suggestLineText, suggestTextX, suggestTextY, 18.0f, suggestColor, this.z1, align5, suggestRect.width() - 360.0f);
                RectF addRect = new RectF(suggestRect.right - 250.0f, suggestRect.centerY() - 24.0f, suggestRect.right - 72.0f, suggestRect.centerY() + 24.0f);
                boolean suggestRequested = suggestFriend.k;
                this.R7(canvas, o.a.f("sug:add:", g), addRect, suggestRequested ? "Request sent" : "Add friend", !suggestRequested, new Q2(this, suggestFriend, 5));
                RectF rmRect = new RectF(suggestRect.right - 56.0f, suggestRect.centerY() - 22.0f, suggestRect.right - 12.0f, suggestRect.centerY() + 22.0f);
                this.w0(canvas, this.N3, o.a.f("sug:rm:", g), rmRect, 12.0f, 0x00000000, this.l, new Q2(this, suggestFriend, 6));
                this.M1(canvas, "close_filled_24", rmRect.centerX(), rmRect.centerY(), 24.0f, this.h);
            }
            suggestTop = suggestTop + 100.0f;
        }
        canvas.restore();
        this.D0(this.N3, saveCount, scrollRect);
        float suggestMaxScroll = Math.max(0.0f, suggestTop + this.h2 - suggestBottom + 16.0f);
        this.i2 = suggestMaxScroll;
        this.h2 = Math.min(this.h2, suggestMaxScroll);
        return;
    }
    if (currentTab == 2) {
        Paint.Align align6 = Paint.Align.LEFT;
        this.f8(canvas, "Settings", 112.0f, 60.0f, 30.0f, this.f, this.A1, align6, 0.0f);
        float micRowY = this.y6(canvas, 96.0f, 112.0f, right, "Username", "@".concat(this.W5()), 320.0f);
        this.M5(canvas, "ppl:chUser", right, 96.0f, "Change", new f3(this, 26));
        Activity activity = this.X0;
        boolean micAllowed = activity.checkSelfPermission("android.permission.RECORD_AUDIO") == 0;
        float notifRowY = this.y6(canvas, micRowY, 112.0f, right, "Party Microphone", micAllowed ? "Allowed \u00b7 stays active in apps and games" : "Allow microphone for Party voice chat", 320.0f);
        this.M5(canvas, "ppl:micPerm", right, micRowY, micAllowed ? "Allowed" : "Allow", new f3(this, 27));
        String label5 = NotifListener.a(activity) ? "Allowed" : "Allow Notification Access for chat replies";
        float afterNotifY = this.y6(canvas, notifRowY, 112.0f, right, "Chat Notifications", label5, 320.0f);
        String label6 = NotifListener.a(activity) ? "Allowed" : "Allow";
        this.M5(canvas, "ppl:notifPerm", right, notifRowY, label6, new z0(this, 8));
        List blocked = social == null ? Collections.EMPTY_LIST : social.r();
        if (blocked.isEmpty()) {
            return;
        }
        float blockedTitleY = afterNotifY + 16.0f;
        this.f8(canvas, "Blocked Users", 112.0f, blockedTitleY + 28.0f, 22.0f, this.h, this.A1, align6, 0.0f);
        float blockedY = blockedTitleY + 48.0f;
        int b = 0;
        while (true) {
            if (b >= blocked.size() || blockedY + 76.0f >= h - 16.0f) {
                return;
            }
            String blockedId = ((String[]) blocked.get(b))[0];
            String blockedName = ((String[]) blocked.get(b))[1];
            float nextBlockedY = this.y6(canvas, blockedY, 112.0f, right, o.a.m("@", blockedName), "Blocked", 260.0f);
            this.M5(canvas, o.a.f("ppl:unblk:", b), right, blockedY, "Unblock", new W2(this, blockedId, blockedName, 1));
            blockedY = nextBlockedY;
            b++;
        }
    }
    Paint.Align align7 = Paint.Align.LEFT;
    this.f8(canvas, "People", 112.0f, 60.0f, 30.0f, this.f, this.A1, align7, 0.0f);
    String searchQuery = this.B7;
    if (searchQuery != null && !searchQuery.trim().isEmpty()) {
        String quotedQuery = o.a.i("\"", this.B7.trim(), "\"");
        float queryChipWidth = this.X4(quotedQuery, 19.0f, this.A1) + 56.0f;
        RectF srchClrRect = new RectF(244.0f, 30.0f, 244.0f + queryChipWidth, 68.0f);
        this.w0(canvas, this.N3, "ppl:srchClr", srchClrRect, 19.0f, this.e, this.l, new f3(this, 29));
        this.f8(canvas, quotedQuery, srchClrRect.left + 16.0f, srchClrRect.centerY() + 7.0f, 19.0f, this.f, this.A1, align7, queryChipWidth - 44.0f);
        this.M1(canvas, "close_filled_24", srchClrRect.right - 20.0f, srchClrRect.centerY(), 16.0f, this.h);
    }
    RectF srchRect = new RectF(right - 108.0f, 24.0f, right - 60.0f, 72.0f);
    this.w0(canvas, this.N3, "ppl:srch", srchRect, 24.0f, 0x00000000, this.l, new m3(this, 0));
    this.M1(canvas, "search_filled_24", srchRect.centerX(), srchRect.centerY(), 24.0f, this.f);
    RectF folRect = new RectF(right - 48.0f, 24.0f, right, 72.0f);
    this.w0(canvas, this.N3, "ppl:fol", folRect, 24.0f, 0x00000000, this.l, new m3(this, 1));
    this.M1(canvas, "friends_add_filled_24", folRect.centerX(), folRect.centerY(), 24.0f, this.f);
    int requestCount = social == null ? 0 : social.y().size();
    String requestsLabel = requestCount > 0 ? o.a.g("Requests (", requestCount, ")") : "Requests";
    String[] filterTabs = new String[] {"Mutuals", "Suggested", requestsLabel};
    float filterLeft = 112.0f;
    for (int t = 0; t < 3; t++) {
        float filterWidth = this.X4(filterTabs[t], 21.0f, this.A1) + 40.0f;
        RectF fRect = new RectF(filterLeft, 88.0f, filterLeft + filterWidth, 132.0f);
        boolean isFilterSelected = this.b7 == t;
        this.w0(canvas, this.N3, o.a.f("ppl:f:", t), fRect, 22.0f, isFilterSelected ? this.i : this.e, this.l, new R2(this, t, 11));
        String filterLabel = filterTabs[t];
        this.f8(canvas, filterLabel, fRect.centerX(), fRect.centerY() + 7.0f, 21.0f, isFilterSelected ? 0xFFF0F0F0 : this.f, this.A1, Paint.Align.CENTER, 0.0f);
        filterLeft = filterWidth + 12.0f + filterLeft;
    }
    String[] sortLabels = new String[] {"Filter: All", "Filter: Online", "Filter: A-Z"};
    String sortLabel = sortLabels[this.c7 % 3];
    RectF sortRect = new RectF(right - (this.X4(sortLabel, 20.0f, this.z1) + 56.0f), 88.0f, right, 132.0f);
    this.w0(canvas, this.N3, "ppl:sort", sortRect, 22.0f, 0x00000000, this.l, new h3(this, sortLabels, 1));
    this.f8(canvas, sortLabel, sortRect.right - 40.0f, 117.0f, 20.0f, this.h, this.z1, Paint.Align.RIGHT, 0.0f);
    this.M1(canvas, "apps_filled_48", sortRect.right - 18.0f, 110.0f, 20.0f, this.f);
    int filter = this.b7;
    if (filter == 2) {
        List requests = social == null ? Collections.EMPTY_LIST : social.y();
        if (requests.isEmpty()) {
            this.f8(canvas, "No pending friend requests", (112.0f + right) / 2.0f, 310.0f, 23.0f, this.h, this.z1, Paint.Align.CENTER, 0.0f);
            return;
        }
        float requestTop = 150.0f;
        int q = 0;
        while (true) {
            if (q >= requests.size() || requestTop + 96.0f >= h - 16.0f) {
                return;
            }
            R4 requestFriend = (R4) requests.get(q);
            RectF requestRect = new RectF(112.0f, requestTop, right, requestTop + 94.0f);
            this.z6(canvas, requestRect.left, requestRect.top, requestRect.right, requestRect.bottom, 12.0f, this.e);
            E4 requestRow = new E4();
            requestRow.a = requestFriend.a;
            requestRow.b = requestFriend.b;
            requestRow.e = requestFriend.b();
            requestRow.h = requestFriend.f;
            this.p2(canvas, requestRow, requestRect.left + 48.0f, requestRect.centerY(), 30.0f);
            Paint.Align align8 = Paint.Align.LEFT;
            this.f8(canvas, requestFriend.b, requestRect.left + 96.0f, requestRect.centerY() - 4.0f, 24.0f, this.f, this.A1, align8, requestRect.width() - 400.0f);
            this.f8(canvas, o.a.i("@", requestFriend.b, " \u00b7 Friend request"), requestRect.left + 96.0f, requestRect.centerY() + 24.0f, 19.0f, this.h, this.z1, align8, 0.0f);
            this.R7(canvas, o.a.f("req:acc:", q), new RectF(requestRect.right - 310.0f, requestRect.centerY() - 25.0f, requestRect.right - 166.0f, requestRect.centerY() + 25.0f), "Accept", true, new Q2(this, requestFriend, 7));
            this.R7(canvas, o.a.f("req:dec:", q), new RectF(requestRect.right - 154.0f, requestRect.centerY() - 25.0f, requestRect.right - 16.0f, requestRect.centerY() + 25.0f), "Decline", false, new Q2(this, requestFriend, 8));
            requestTop = requestTop + 106.0f;
            q++;
        }
    }
    if (filter == 1) {
        List suggested = social == null ? Collections.EMPTY_LIST : social.v();
        if (suggested.isEmpty()) {
            this.f8(canvas, "No suggested people yet", (112.0f + right) / 2.0f, 310.0f, 23.0f, this.h, this.z1, Paint.Align.CENTER, 0.0f);
            return;
        }
        RectF scrollRect2 = new RectF(104.0f, 146.0f, right + 8.0f, listBottom);
        this.i6(this.N3, "scroll", scrollRect2, null).j = true;
        int saveCount2 = o.a.c(hitLists[this.N3], canvas, scrollRect2);
        float suggestedTop = 150.0f - this.h2;
        for (int u = 0; u < suggested.size(); u++) {
            R4 suggestedFriend = (R4) suggested.get(u);
            if (suggestedTop + 96.0f >= 146.0f && suggestedTop <= listBottom) {
                RectF suggestedRect = new RectF(112.0f, suggestedTop, right, suggestedTop + 94.0f);
                this.z6(canvas, suggestedRect.left, suggestedRect.top, suggestedRect.right, suggestedRect.bottom, 12.0f, this.e);
                E4 suggestedRow = new E4();
                suggestedRow.a = suggestedFriend.a;
                suggestedRow.b = suggestedFriend.b;
                suggestedRow.e = suggestedFriend.b();
                suggestedRow.h = suggestedFriend.f;
                this.p2(canvas, suggestedRow, suggestedRect.left + 48.0f, suggestedRect.centerY(), 30.0f);
                Paint.Align align9 = Paint.Align.LEFT;
                this.f8(canvas, suggestedFriend.b, suggestedRect.left + 96.0f, suggestedRect.centerY() - 4.0f, 24.0f, this.f, this.A1, align9, suggestedRect.width() - 360.0f);
                String suggestedName = suggestedFriend.b;
                String suggestedStatus = suggestedFriend.b() ? suggestedFriend.d : "Offline";
                StringBuilder suggestedLine = new StringBuilder("@");
                suggestedLine.append(suggestedName);
                suggestedLine.append(" \u00b7 ");
                suggestedLine.append(suggestedStatus);
                String suggestedLineText = suggestedLine.toString();
                float suggestedTextX = suggestedRect.left + 96.0f;
                float suggestedTextY = suggestedRect.centerY() + 24.0f;
                int suggestedColor = suggestedFriend.b() ? 0xFF6BE467 : this.h;
                this.f8(canvas, suggestedLineText, suggestedTextX, suggestedTextY, 19.0f, suggestedColor, this.z1, align9, 0.0f);
                RectF addRect2 = new RectF(suggestedRect.right - 220.0f, suggestedRect.centerY() - 25.0f, suggestedRect.right - 16.0f, suggestedRect.centerY() + 25.0f);
                boolean suggestedRequested = suggestedFriend.k;
                this.R7(canvas, o.a.f("met:add:", u), addRect2, suggestedRequested ? "Request sent" : "Add friend", !suggestedRequested, new Q2(this, suggestedFriend, 5));
            }
            suggestedTop = suggestedTop + 106.0f;
        }
        canvas.restore();
        this.D0(this.N3, saveCount2, scrollRect2);
        float suggestedMaxScroll = Math.max(0.0f, (float) (suggested.size() * 106) - (listBottom - 150.0f) + 12.0f);
        this.i2 = suggestedMaxScroll;
        this.h2 = Math.min(this.h2, suggestedMaxScroll);
        return;
    }
    ArrayList visibleRows = new ArrayList();
    String rawQuery = this.B7;
    String query = rawQuery == null ? "" : rawQuery.trim().toLowerCase(Locale.ROOT);
    ArrayList allRows = this.H0();
    int allRowCount = allRows.size();
    int a = 0;
    while (a < allRowCount) {
        int aNext = a + 1;
        E4 rowToFilter = (E4) allRows.get(a);
        if (this.c7 == 1 && !rowToFilter.e) {
            a = aNext;
            continue;
        }
        if (!query.isEmpty()) {
            Locale locale = Locale.ROOT;
            if (!rowToFilter.b.toLowerCase(locale).contains(query) && !rowToFilter.c.toLowerCase(locale).contains(query)) {
                a = aNext;
                continue;
            }
        }
        visibleRows.add(rowToFilter);
        a = aNext;
    }
    if (this.c7 == 2) {
        Collections.sort(visibleRows, new o.n(10));
    }
    float cellWidth = (right - 112.0f - (float) 4 * 18.0f) / (float) 5;
    RectF scrollRect3 = new RectF(104.0f, 142.0f, right + 8.0f, listBottom);
    this.i6(this.N3, "scroll", scrollRect3, null).j = true;
    int saveCount3 = o.a.c(hitLists[this.N3], canvas, scrollRect3);
    int visibleCount = visibleRows.size();
    int cellCount = visibleCount + 1;
    int cell = 0;
    E4 menuRow = null;
    RectF menuAnchor = null;
    while (cell < cellCount) {
        float cellLeft = o.a.l(cellWidth, 18.0f, (float) (cell % 5), 112.0f);
        float cellTop = (float) (cell / 5) * 286.0f + 150.0f - this.h2;
        float cellBottom = 268.0f + cellTop;
        if (cellBottom >= 142.0f && cellTop <= listBottom) {
            RectF cellRect = new RectF(cellLeft, cellTop, cellLeft + cellWidth, cellBottom);
            if (cell == 0) {
                this.w0(canvas, this.N3, "ppl:createParty", cellRect, 16.0f, this.e, this.l, new m3(this, 3));
                paint.setColor(0x28FFFFFF);
                canvas.drawCircle(cellRect.centerX(), cellRect.top + 106.0f, 48.0f, paint);
                this.M1(canvas, "party_add_filled_24", cellRect.centerX(), cellRect.top + 106.0f, 40.0f, this.f);
                this.f8(canvas, this.A7 == null ? "Create Party" : this.j7 ? "View Call" : "View Party", cellRect.centerX(), 194.0f + cellRect.top, 22.0f, this.f, this.A1, Paint.Align.CENTER, cellWidth - 20.0f);
            } else {
                E4 cellRow = (E4) visibleRows.get(cell - 1);
                String cardHitId = o.a.m("ppl:card:", cellRow.a);
                String partyHitId = o.a.m("ppl:party:", cellRow.a);
                String chatHitId = o.a.m("ppl:chat:", cellRow.a);
                String moreHitId = o.a.m("ppl:more:", cellRow.a);
                boolean isCellHovered = this.a4(cardHitId) || this.a4(partyHitId) || this.a4(chatHitId) || this.a4(moreHitId);
                this.z6(canvas, cellRect.left, cellRect.top, cellRect.right, cellRect.bottom, 16.0f, this.e);
                this.M1(canvas, "oculus_filled_24", cellRect.left + 24.0f, cellRect.top + 22.0f, 20.0f, this.f);
                this.p2(canvas, cellRow, cellRect.centerX(), cellRect.top + 90.0f, 48.0f);
                this.i6(this.N3, cardHitId, new RectF(cellRect), new i3(this, cellRow, 2));
                float cellRectRight = cellRect.right;
                float cellRectTop = cellRect.top;
                RectF moreRect = new RectF(cellRectRight - 40.0f, cellRectTop + 4.0f, cellRectRight - 4.0f, cellRectTop + 40.0f);
                this.w0(canvas, this.N3, moreHitId, moreRect, 18.0f, 0x00000000, this.l, new i3(this, cellRow, 3));
                this.M1(canvas, "more_vertical_filled_24", moreRect.centerX(), moreRect.centerY(), 20.0f, this.h);
                if (cellRow.a.equals(this.C7)) {
                    menuRow = cellRow;
                    menuAnchor = cellRect;
                }
                int lineColor;
                Paint.Align lineAlign;
                float lineY;
                String lineText;
                float lineX;
                float lineMaxWidth;
                Typeface lineTypeface;
                if (!isCellHovered) {
                    Paint.Align align11 = Paint.Align.CENTER;
                    float cellTextWidth = cellWidth - 24.0f;
                    this.f8(canvas, cellRow.b, cellRect.centerX(), cellRect.top + 172.0f, 22.0f, this.f, this.A1, align11, cellTextWidth);
                    this.f8(canvas, cellRow.c, cellRect.centerX(), cellRect.top + 202.0f, 17.0f, this.h, this.z1, align11, cellTextWidth);
                    String cellStatus = cellRow.d;
                    float cellStatusX = cellRect.centerX();
                    float cellStatusY = 232.0f + cellRect.top;
                    lineColor = cellRow.e ? 0xFF6BE467 : this.h;
                    lineAlign = align11;
                    lineY = cellStatusY;
                    lineText = cellStatus;
                    lineX = cellStatusX;
                    lineMaxWidth = cellTextWidth;
                    lineTypeface = this.z1;
                } else {
                    this.C5(canvas, cellRect, 16.0f, this.j, 4.0f);
                    float hoverButtonWidth = (cellWidth - 24.0f) / 2.0f;
                    float partyButtonLeft = cellRect.left + 8.0f;
                    float cellRectBottom = cellRect.bottom;
                    RectF partyButtonRect = new RectF(partyButtonLeft, cellRectBottom - 76.0f, partyButtonLeft + hoverButtonWidth, cellRectBottom - 10.0f);
                    float chatButtonRight = cellRect.right - 8.0f;
                    float cellRectBottom2 = cellRect.bottom;
                    RectF chatButtonRect = new RectF(chatButtonRight - hoverButtonWidth, cellRectBottom2 - 76.0f, chatButtonRight, cellRectBottom2 - 10.0f);
                    this.w0(canvas, this.N3, partyHitId, partyButtonRect, 12.0f, 0x2EFFFFFF, this.i, new i3(this, cellRow, 1));
                    this.M1(canvas, "party_join_filled_24", partyButtonRect.centerX(), partyButtonRect.top + 24.0f, 24.0f, this.f);
                    Paint.Align align10 = Paint.Align.CENTER;
                    this.f8(canvas, "Party", partyButtonRect.centerX(), partyButtonRect.bottom - 12.0f, 17.0f, this.f, this.A1, align10, 0.0f);
                    this.w0(canvas, this.N3, chatHitId, chatButtonRect, 12.0f, 0x2EFFFFFF, this.i, new i3(this, cellRow, 2));
                    this.M1(canvas, "chat_filled_24", chatButtonRect.centerX(), chatButtonRect.top + 24.0f, 24.0f, this.f);
                    lineAlign = align10;
                    lineY = chatButtonRect.bottom - 12.0f;
                    lineText = "Chat";
                    lineX = chatButtonRect.centerX();
                    lineMaxWidth = 0.0f;
                    lineColor = this.f;
                    lineTypeface = this.A1;
                }
                this.f8(canvas, lineText, lineX, lineY, 17.0f, lineColor, lineTypeface, lineAlign, lineMaxWidth);
            }
        }
        cell++;
    }
    canvas.restore();
    this.D0(this.N3, saveCount3, scrollRect3);
    float gridMaxScroll = Math.max(0.0f, (float) ((visibleCount + 5) / 5) * 286.0f - 18.0f - (listBottom - 150.0f));
    this.i2 = gridMaxScroll;
    this.h2 = Math.min(this.h2, gridMaxScroll);
    if (menuRow == null || menuAnchor == null) {
        return;
    }
    this.i6(this.N3, "ppl:mdismiss", new RectF(0.0f, 0.0f, w, h), new m3(this, 4));
    float menuLeft = Math.min(w - 240.0f - 20.0f, Math.max(112.0f, menuAnchor.right - 240.0f));
    float menuTop = Math.min(h - 296.0f - 20.0f, Math.max(150.0f, menuAnchor.top + 42.0f));
    float menuRight = 240.0f + menuLeft;
    this.z6(canvas, menuLeft, menuTop, menuRight, menuTop + 296.0f, 12.0f, this.o);
    String[] menuItems = new String[] {"View profile", "Start Party", "Message", "Remove friend", "Block"};
    int item = 0;
    while (item < 5) {
        float menuItemsTop = menuTop + 8.0f;
        int itemNext = item + 1;
        RectF cmRect = new RectF(menuLeft + 8.0f, (float) (item * 56) + menuItemsTop, menuRight - 8.0f, menuItemsTop + (float) (itemNext * 56));
        this.w0(canvas, this.N3, o.a.f("ppl:cm:", item), cmRect, 8.0f, 0x00000000, this.l, new o.h(this, menuRow, item, 6));
        String itemLabel = menuItems[item];
        this.f8(canvas, itemLabel, cmRect.left + 16.0f, cmRect.centerY() + 7.0f, 20.0f, item >= 3 ? 0xFFFF5B5B : this.f, this.z1, Paint.Align.LEFT, 0.0f);
        item = itemNext;
    }
}

