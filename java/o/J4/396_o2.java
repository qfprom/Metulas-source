// FRAGMENT
// Draws the v57 People panel: left rail with conversations, profile page, settings, Contacts & Requests and the
// home page with the three columns Friends, Discover people and Chats. Light colours when pref "theme" is 1.
// Suggested name: drawPeoplePanelV57
// Note: o.a, o.s, o.i and so on are classes of package "o"; fields of J4 have the same names.
public final void o2(Canvas canvas, float w, float h) {
    boolean isLight = this.a1.getInt("theme", 0) == 1;
    int railColor = isLight ? 0xFFCDD6DE : 0xFF15222A;
    int columnColor = isLight ? 0xFFD2DBE3 : 0xFF17252E;
    int chipColor = isLight ? 0xFFC5CFD8 : 0xFF283842;
    int selectedColor = isLight ? 0xFFBAC6D0 : 0xFF2D3E48;
    LinkedHashMap rowsById = new LinkedHashMap();
    ArrayList friendRows = this.H0();
    int friendRowCount = friendRows.size();
    for (int i = 0; i < friendRowCount; i++) {
        E4 friendRow = (E4) friendRows.get(i);
        rowsById.put(friendRow.a, friendRow);
    }
    T4 social = this.d1;
    if (social != null) {
        Iterator iterator = social.g.keySet().iterator();
        while (iterator.hasNext()) {
            String chatUserId = (String) iterator.next();
            if (rowsById.containsKey(chatUserId)) {
                continue;
            }
            R4 chatFriend;
            String chatName;
            L10: {
                chatFriend = (R4) this.d1.f.get(chatUserId);
                if (chatFriend != null) {
                    String knownName = chatFriend.b;
                    if (knownName != null) {
                        chatName = knownName;
                        break L10;
                    }
                }
                chatName = (String) this.d1.l.get(chatUserId);
            }
            if (chatName == null) {
                continue;
            }
            if (chatName.isEmpty()) {
                continue;
            }
            E4 chatRow = new E4();
            chatRow.a = chatUserId;
            chatRow.b = chatName;
            chatRow.c = "@".concat(chatName);
            boolean chatOnline = chatFriend != null && chatFriend.b() && !this.d1.H(chatUserId);
            chatRow.e = chatOnline;
            String chatStatus;
            if (this.d1.H(chatUserId)) {
                chatStatus = "Blocked";
            } else if (!chatRow.e) {
                chatStatus = "Offline";
            } else {
                String presence = chatFriend.d;
                chatStatus = presence == null ? "Online" : presence;
            }
            chatRow.d = chatStatus;
            int avatarSeed = chatFriend == null ? Math.abs(chatUserId.hashCode()) : chatFriend.f;
            chatRow.h = avatarSeed % 6;
            rowsById.put(chatUserId, chatRow);
        }
    }
    ArrayList conversations = new ArrayList(rowsById.values());
    Collections.sort(conversations, new J3(this, 0));
    this.w1.setColor(railColor);
    canvas.drawRect(0.0f, 0.0f, 86.0f, h, this.w1);
    this.w1.setColor(isLight ? 0x16000000 : 0x14FFFFFF);
    canvas.drawRect(84.8f, 0.0f, 86.0f, h, this.w1);
    RectF homeRect = new RectF(15.0f, 20.0f, 71.0f, 76.0f);
    boolean isHomeSelected = this.a7 == 0 && !this.e7 && this.D7 == null;
    this.w0(canvas, this.N3, "p57:home", homeRect, 28.0f, isHomeSelected ? selectedColor : 0x00000000, this.l, new I3(this, 10));
    this.M1(canvas, "friends_filled_24", homeRect.centerX(), homeRect.centerY(), 26.0f, isHomeSelected ? this.f : this.h);
    T4 social2 = this.d1;
    int requestCount = social2 == null ? 0 : social2.y().size();
    RectF contactsRect = new RectF(15.0f, 88.0f, 71.0f, 144.0f);
    boolean isContactsSelected = (this.a7 == 3 || this.e7) && this.D7 == null;
    this.w0(canvas, this.N3, "p57:contacts", contactsRect, 28.0f, isContactsSelected ? selectedColor : 0x00000000, this.l, new I3(this, 13));
    this.M1(canvas, "profile_filled_48", contactsRect.centerX(), contactsRect.centerY(), 26.0f, isContactsSelected ? this.f : this.h);
    if (requestCount > 0) {
        this.w1.setColor(0xFF0A84FF);
        canvas.drawCircle(contactsRect.right - 8.0f, contactsRect.top + 8.0f, 6.5f, this.w1);
    }
    this.w1.setColor(isLight ? 0x1A000000 : 0x1EFFFFFF);
    canvas.drawRect(22.0f, 156.0f, 64.0f, 157.5f, this.w1);
    float railBottom = h - 84.0f;
    float railTop = 172.0f;
    for (int c = 0; c < conversations.size() && railTop + 54.0f <= railBottom; c++) {
        E4 conversation = (E4) conversations.get(c);
        boolean isConversationSelected = this.a7 == 1 && conversation.a.equals(this.z7) && this.D7 == null;
        RectF avRect = new RectF(13.0f, railTop, 73.0f, railTop + 60.0f);
        this.w0(canvas, this.N3, o.a.f("p57:av:", c), avRect, 28.0f, isConversationSelected ? selectedColor : 0x00000000, this.l, new i3(this, conversation, 6));
        this.p2(canvas, conversation, avRect.centerX(), avRect.centerY(), 23.0f);
        T4 social3 = this.d1;
        int unread = social3 == null ? 0 : social3.A(conversation.a);
        if (unread > 0) {
            this.w1.setColor(0xFF0A84FF);
            canvas.drawCircle(avRect.centerX() + 17.0f, avRect.centerY() - 17.0f, 6.5f, this.w1);
        }
        railTop = railTop + 64.0f;
    }
    float innerBottom = h - 16.0f;
    RectF newRect = new RectF(15.0f, h - 72.0f, 71.0f, innerBottom);
    this.w0(canvas, this.N3, "p57:new", newRect, 28.0f, this.l7 ? this.i : 0x00000000, this.l, new I3(this, 16));
    this.M1(canvas, "add_filled_24", newRect.centerX(), newRect.centerY(), 26.0f, this.l7 ? 0xFFF0F0F0 : this.f);
    float right = w - 26.0f;
    float listBottom = h - 14.0f;
    R4 profileFriend;
    if (this.D7 != null) {
        RectF backRect = new RectF(110.0f, 18.0f, 160.0f, 68.0f);
        this.w0(canvas, this.N3, "prf:back", backRect, 25.0f, chipColor, this.l, new m3(this, 5));
        this.M1(canvas, "arrow_left_filled_16", backRect.centerX(), backRect.centerY(), 24.0f, this.f);
        this.f8(canvas, "Profile", 176.0f, 52.0f, 26.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
        T4 social4 = this.d1;
        profileFriend = social4 == null ? null : social4.q(this.D7);
        ArrayList profileRows = this.H0();
        int profileRowCount = profileRows.size();
        int r = 0;
        E4 profileRow;
        while (true) {
            if (r >= profileRowCount) {
                profileRow = null;
                break;
            }
            int rNext = r + 1;
            E4 candidate = (E4) profileRows.get(r);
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
        float profileX = (110.0f + right) / 2.0f;
        if (profileRow == null) {
            this.f8(canvas, "User not found", profileX, 278.0f, 24.0f, this.h, this.z1, Paint.Align.CENTER, 0.0f);
            return;
        }
        this.p2(canvas, profileRow, profileX, 186.0f, 72.0f);
        Paint.Align align = Paint.Align.CENTER;
        float maxWidth = right - 110.0f - 40.0f;
        this.f8(canvas, profileRow.b, profileX, 304.0f, 32.0f, this.f, this.A1, align, maxWidth);
        String statusText = profileRow.d;
        StringBuilder profileLine = new StringBuilder("@");
        profileLine.append(profileRow.b);
        profileLine.append(" \u00b7 ");
        profileLine.append(statusText);
        String profileLineText = profileLine.toString();
        int profileLineColor = profileRow.e ? 0xFF4CD964 : this.h;
        float rightButtonLeft;
        float rightButtonRight;
        L41: {
            this.f8(canvas, profileLineText, profileX, 342.0f, 19.0f, profileLineColor, this.z1, align, maxWidth);
            float leftButtonLeft = profileX - 207.0f;
            float leftButtonRight = leftButtonLeft + 200.0f;
            this.R7(canvas, "prf:party", new RectF(leftButtonLeft, 390.0f, leftButtonRight, 444.0f), "Start a call", true, new i3(this, profileRow, 1));
            rightButtonLeft = leftButtonRight + 14.0f;
            rightButtonRight = 400.0f + leftButtonLeft + 14.0f;
            this.R7(canvas, "prf:chat", new RectF(rightButtonLeft, 390.0f, rightButtonRight, 444.0f), "Message", false, new i3(this, profileRow, 4));
            Runnable onClick;
            String label;
            RectF rect;
            String hitId;
            if (profileFriend != null && profileFriend.i) {
                RectF rect9 = new RectF(leftButtonLeft, 458.0f, leftButtonRight, 512.0f);
                onClick = new Q2(this, profileFriend, 9);
                label = "Remove Friend";
                rect = rect9;
                hitId = "prf:unfr";
            } else {
                if (profileFriend != null && !profileFriend.k) {
                    this.R7(canvas, "prf:add", new RectF(leftButtonLeft, 458.0f, leftButtonRight, 512.0f), "Add Friend", true, new Q2(this, profileFriend, 10));
                    break L41;
                }
                RectF rect11 = new RectF(leftButtonLeft, 458.0f, leftButtonRight, 512.0f);
                onClick = new Z1(3);
                label = "Request Sent";
                rect = rect11;
                hitId = "prf:add";
            }
            this.R7(canvas, hitId, rect, label, false, onClick);
        }
        this.R7(canvas, "prf:blk", new RectF(rightButtonLeft, 458.0f, rightButtonRight, 512.0f), "Block", false, new o.i(this, profileFriend, profileRow, 10));
        return;
    }
    int tab = this.a7;
    if (tab == 1) {
        this.j2(canvas, w, h, right, listBottom, conversations, chipColor, isLight);
        if (!this.l7) {
            return;
        }
        this.k2(canvas, w, h, chipColor);
        return;
    }
    float afterNotifY;
    if (tab == 2) {
        RectF setBackRect = new RectF(110.0f, 18.0f, 160.0f, 68.0f);
        this.w0(canvas, this.N3, "p57:setBack", setBackRect, 25.0f, chipColor, this.l, new I3(this, 8));
        this.M1(canvas, "arrow_left_filled_16", setBackRect.centerX(), setBackRect.centerY(), 24.0f, this.f);
        Paint.Align align2 = Paint.Align.LEFT;
        this.f8(canvas, "People Settings", 176.0f, 52.0f, 26.0f, this.f, this.A1, align2, 0.0f);
        float micRowY = this.y6(canvas, 90.0f, 110.0f, right, "Username", "@".concat(this.W5()), 320.0f);
        this.M5(canvas, "ppl:chUser", right, 90.0f, "Change", new f3(this, 26));
        boolean micAllowed = this.X0.checkSelfPermission("android.permission.RECORD_AUDIO") == 0;
        float notifRowY = this.y6(canvas, micRowY, 110.0f, right, "Party Microphone", micAllowed ? "Allowed \u00b7 stays active in apps and games" : "Allow microphone for Party voice chat", 320.0f);
        this.M5(canvas, "ppl:micPerm", right, micRowY, micAllowed ? "Allowed" : "Allow", new f3(this, 27));
        String label4 = NotifListener.a(this.X0) ? "Allowed" : "Allow Notification Access for chat replies";
        afterNotifY = this.y6(canvas, notifRowY, 110.0f, right, "Chat Notifications", label4, 320.0f);
        String label5 = NotifListener.a(this.X0) ? "Allowed" : "Allow";
        this.M5(canvas, "ppl:notifPerm", right, notifRowY, label5, new z0(this, 8));
        T4 social5 = this.d1;
        List blocked = social5 == null ? Collections.EMPTY_LIST : social5.r();
        if (!blocked.isEmpty()) {
            float blockedTitleY = afterNotifY + 16.0f;
            this.f8(canvas, "Blocked Users", 110.0f, blockedTitleY + 28.0f, 22.0f, this.h, this.A1, align2, 0.0f);
            float blockedY = blockedTitleY + 48.0f;
            for (int b = 0; b < blocked.size() && blockedY + 76.0f < innerBottom; b++) {
                String blockedId = ((String[]) blocked.get(b))[0];
                String blockedName = ((String[]) blocked.get(b))[1];
                float nextBlockedY = this.y6(canvas, blockedY, 110.0f, right, o.a.m("@", blockedName), "Blocked", 260.0f);
                this.M5(canvas, o.a.f("ppl:unblk:", b), right, blockedY, "Unblock", new W2(this, blockedId, blockedName, 1));
                blockedY = nextBlockedY;
            }
        }
        if (!this.l7) {
            return;
        }
        this.k2(canvas, w, h, chipColor);
        return;
    }
    if (tab == 3 || this.e7) {
        Paint.Align align10 = Paint.Align.LEFT;
        this.f8(canvas, "Contacts & Requests", 110.0f, 52.0f, 28.0f, this.f, this.A1, align10, 0.0f);
        String typedName = this.D3 && this.s2.equals("people_add") ? this.L3.toString() : "";
        RectF unameRect = new RectF(110.0f, 76.0f, right - 190.0f, 128.0f);
        this.w0(canvas, this.N3, "sug:uname", unameRect, 26.0f, chipColor, this.l, new f3(this, 24));
        if (this.D3 && this.s2.equals("people_add")) {
            this.C5(canvas, unameRect, 26.0f, this.j, 4.0f);
        }
        this.M1(canvas, "search_filled_24", unameRect.left + 26.0f, unameRect.centerY(), 21.0f, this.h);
        String addFieldText = typedName.isEmpty() ? "Add friend by @username\u2026" : typedName;
        this.f8(canvas, addFieldText, unameRect.left + 54.0f, unameRect.centerY() + 7.0f, 19.5f, typedName.isEmpty() ? this.h : this.f, this.z1, align10, unameRect.width() - 72.0f);
        this.R7(canvas, "sug:sendAdd", new RectF(right - 176.0f, 76.0f, right, 128.0f), "Add Friend", true, new f3(this, 25));
        RectF scrollRect = new RectF(102.0f, 144.0f, right + 8.0f, listBottom);
        this.i6(this.N3, "scroll", scrollRect, null).j = true;
        int saveCount = o.a.c(this.i1[this.N3], canvas, scrollRect);
        float contactsY = 148.0f - this.h2;
        T4 social10 = this.d1;
        List requests = social10 == null ? Collections.EMPTY_LIST : social10.y();
        float sectionY;
        if (requests.isEmpty()) {
            sectionY = contactsY;
        } else {
            this.f8(canvas, o.a.g("Friend Requests (", requests.size(), ")"), 110.0f, contactsY + 20.0f, 20.0f, this.f, this.A1, align10, 0.0f);
            float requestTop = contactsY + 34.0f;
            for (int q = 0; q < requests.size(); q++) {
                R4 requestFriend = (R4) requests.get(q);
                if (requestTop + 86.0f >= 144.0f && requestTop <= listBottom) {
                    RectF requestRect = new RectF(110.0f, requestTop, right, requestTop + 82.0f);
                    this.z6(canvas, requestRect.left, requestRect.top, requestRect.right, requestRect.bottom, 24.0f, this.e);
                    E4 requestRow = new E4();
                    requestRow.a = requestFriend.a;
                    requestRow.b = requestFriend.b;
                    requestRow.e = requestFriend.b();
                    requestRow.h = requestFriend.f;
                    this.p2(canvas, requestRow, requestRect.left + 44.0f, requestRect.centerY(), 25.0f);
                    Paint.Align align11 = Paint.Align.LEFT;
                    this.f8(canvas, requestFriend.b, requestRect.left + 84.0f, requestRect.centerY() - 3.0f, 21.0f, this.f, this.A1, align11, requestRect.width() - 380.0f);
                    this.f8(canvas, o.a.i("@", requestFriend.b, " \u00b7 Wants to connect"), requestRect.left + 84.0f, requestRect.centerY() + 21.0f, 16.0f, this.h, this.z1, align11, requestRect.width() - 380.0f);
                    this.R7(canvas, o.a.f("req:acc:", q), new RectF(requestRect.right - 280.0f, requestRect.centerY() - 22.0f, requestRect.right - 150.0f, requestRect.centerY() + 22.0f), "Accept", true, new Q2(this, requestFriend, 22));
                    this.R7(canvas, o.a.f("req:dec:", q), new RectF(requestRect.right - 138.0f, requestRect.centerY() - 22.0f, requestRect.right - 14.0f, requestRect.centerY() + 22.0f), "Decline", false, new Q2(this, requestFriend, 6));
                }
                requestTop = requestTop + 92.0f;
            }
            sectionY = requestTop + 12.0f;
        }
        T4 social11 = this.d1;
        List sentRequests = social11 == null ? Collections.EMPTY_LIST : social11.w();
        if (!sentRequests.isEmpty()) {
            this.f8(canvas, "Sent Requests", 110.0f, sectionY + 20.0f, 20.0f, this.h, this.A1, Paint.Align.LEFT, 0.0f);
            float sentTop = sectionY + 34.0f;
            for (int s = 0; s < sentRequests.size(); s++) {
                R4 sentFriend = (R4) sentRequests.get(s);
                if (sentTop + 82.0f >= 144.0f && sentTop <= listBottom) {
                    RectF sentRect = new RectF(110.0f, sentTop, right, 78.0f + sentTop);
                    this.z6(canvas, sentRect.left, sentRect.top, sentRect.right, sentRect.bottom, 24.0f, this.e);
                    E4 sentRow = new E4();
                    sentRow.a = sentFriend.a;
                    sentRow.b = sentFriend.b;
                    sentRow.e = sentFriend.b();
                    sentRow.h = sentFriend.f;
                    this.p2(canvas, sentRow, sentRect.left + 44.0f, sentRect.centerY(), 24.0f);
                    Paint.Align align12 = Paint.Align.LEFT;
                    this.f8(canvas, o.a.m("@", sentFriend.b), sentRect.left + 84.0f, sentRect.centerY() - 2.0f, 20.0f, this.f, this.A1, align12, sentRect.width() - 260.0f);
                    this.f8(canvas, "Pending request", sentRect.left + 84.0f, sentRect.centerY() + 20.0f, 15.5f, this.h, this.z1, align12, sentRect.width() - 260.0f);
                    this.R7(canvas, o.a.f("sug:can:", s), new RectF(sentRect.right - 148.0f, sentRect.centerY() - 21.0f, sentRect.right - 14.0f, sentRect.centerY() + 21.0f), "Cancel", false, new Q2(this, sentFriend, 4));
                }
                sentTop = sentTop + 88.0f;
            }
            sectionY = sentTop + 12.0f;
        }
        ArrayList allFriends = this.H0();
        Paint.Align align13 = Paint.Align.LEFT;
        this.f8(canvas, o.a.g("All Friends (", allFriends.size(), ")"), 110.0f, sectionY + 20.0f, 20.0f, this.f, this.A1, align13, 0.0f);
        float firstFriendTop = sectionY + 34.0f;
        float friendTop;
        if (!allFriends.isEmpty()) {
            friendTop = firstFriendTop;
        } else {
            this.f8(canvas, "No friends yet \u2014 search by @username above or add people from Discover people.", 110.0f, firstFriendTop + 36.0f, 19.0f, this.h, this.z1, align13, right - 110.0f - 20.0f);
            friendTop = firstFriendTop + 70.0f;
        }
        for (int f = 0; f < allFriends.size(); f++) {
            E4 friendItem = (E4) allFriends.get(f);
            if (friendTop + 82.0f >= 144.0f && friendTop <= listBottom) {
                RectF frRect = new RectF(110.0f, friendTop, right, 78.0f + friendTop);
                this.w0(canvas, this.N3, o.a.f("p57:fr:", f), frRect, 24.0f, this.e, this.l, new i3(this, friendItem, 5));
                this.p2(canvas, friendItem, frRect.left + 44.0f, frRect.centerY(), 24.0f);
                Paint.Align align14 = Paint.Align.LEFT;
                this.f8(canvas, friendItem.b, frRect.left + 84.0f, frRect.centerY() - 3.0f, 20.0f, this.f, this.A1, align14, frRect.width() - 300.0f);
                String friendStatus = friendItem.d;
                this.f8(canvas, friendStatus, frRect.left + 84.0f, frRect.centerY() + 20.0f, 16.0f, friendItem.e ? 0xFF4CD964 : this.h, this.z1, align14, frRect.width() - 300.0f);
                RectF frcRect = new RectF(frRect.right - 116.0f, frRect.centerY() - 22.0f, frRect.right - 72.0f, frRect.centerY() + 22.0f);
                this.w0(canvas, this.N3, o.a.f("p57:frc:", f), frcRect, 22.0f, chipColor, this.i, new i3(this, friendItem, 1));
                this.M1(canvas, "phone_filled_24", frcRect.centerX(), frcRect.centerY(), 20.0f, this.f);
                RectF frmRect = new RectF(frRect.right - 60.0f, frRect.centerY() - 22.0f, frRect.right - 16.0f, frRect.centerY() + 22.0f);
                this.w0(canvas, this.N3, o.a.f("p57:frm:", f), frmRect, 22.0f, chipColor, this.i, new i3(this, friendItem, 2));
                this.M1(canvas, "send_filled_24", frmRect.centerX(), frmRect.centerY(), 19.0f, this.f);
            }
            friendTop = friendTop + 88.0f;
        }
        canvas.restore();
        this.D0(this.N3, saveCount, scrollRect);
        float maxScroll = Math.max(0.0f, friendTop + this.h2 - listBottom + 16.0f);
        this.i2 = maxScroll;
        this.h2 = Math.min(this.h2, maxScroll);
        if (!this.l7) {
            return;
        }
        this.k2(canvas, w, h, chipColor);
        return;
    }
    RectF gearRect = new RectF(right - 50.0f, 18.0f, right, 68.0f);
    this.w0(canvas, this.N3, "p57:gear", gearRect, 25.0f, 0x00000000, this.l, new I3(this, 11));
    this.M1(canvas, "settings_filled_24", gearRect.centerX(), gearRect.centerY(), 24.0f, this.f);
    float startCallRight = gearRect.left - 12.0f;
    RectF startCallRect = new RectF(startCallRight - 192.0f, 18.0f, startCallRight, 68.0f);
    this.w0(canvas, this.N3, "p57:startCall", startCallRect, 25.0f, this.A7 == null ? chipColor : 0xFF1D9E5B, this.l, new m3(this, 3));
    this.M1(canvas, "party_add_filled_24", startCallRect.left + 28.0f, startCallRect.centerY(), 22.0f, this.A7 == null ? this.f : 0xFFFFFFFF);
    String callLabel = this.A7 == null ? "Start a call" : "View call";
    float callTextX = startCallRect.left + 54.0f;
    float callTextY = startCallRect.centerY() + 7.0f;
    int callTextColor = this.A7 == null ? this.f : 0xFFFFFFFF;
    Paint.Align align3 = Paint.Align.LEFT;
    this.f8(canvas, callLabel, callTextX, callTextY, 19.0f, callTextColor, this.A1, align3, 130.0f);
    String rawQuery = this.B7;
    String searchQuery = rawQuery == null ? "" : rawQuery.trim();
    RectF srchRect = new RectF(110.0f, 18.0f, startCallRect.left - 16.0f, 68.0f);
    this.w0(canvas, this.N3, "p57:srch", srchRect, 25.0f, chipColor, this.l, new m3(this, 0));
    this.M1(canvas, "search_filled_24", srchRect.left + 26.0f, srchRect.centerY(), 21.0f, this.h);
    String searchText = searchQuery.isEmpty() ? "Search for people" : searchQuery;
    float searchTextX = srchRect.left + 54.0f;
    float searchTextY = srchRect.centerY() + 7.0f;
    int searchTextColor = searchQuery.isEmpty() ? this.h : this.f;
    Typeface typeface3 = this.z1;
    float searchWidth = srchRect.width();
    this.f8(canvas, searchText, searchTextX, searchTextY, 19.5f, searchTextColor, typeface3, align3, searchWidth - (float) (searchQuery.isEmpty() ? 70 : 104));
    if (!searchQuery.isEmpty()) {
        float searchRight = srchRect.right;
        RectF srchClrRect = new RectF(searchRight - 44.0f, srchRect.top + 4.0f, searchRight - 4.0f, srchRect.bottom - 4.0f);
        this.w0(canvas, this.N3, "p57:srchClr", srchClrRect, 21.0f, 0x00000000, this.l, new f3(this, 29));
        this.M1(canvas, "close_filled_24", srchClrRect.centerX(), srchClrRect.centerY(), 18.0f, this.h);
    }
    float columnWidth = (right - 110.0f - 32.0f) / 3.0f;
    String query = searchQuery.toLowerCase(Locale.ROOT);
    RectF friendsColumn = new RectF(110.0f, 86.0f, 110.0f + columnWidth, listBottom);
    this.z6(canvas, friendsColumn.left, friendsColumn.top, friendsColumn.right, friendsColumn.bottom, 28.0f, columnColor);
    this.C5(canvas, friendsColumn, 28.0f, isLight ? 0x10000000 : 0x12FFFFFF, 1.2f);
    float columnTitleWidth = columnWidth - 40.0f;
    this.f8(canvas, "Friends", friendsColumn.left + 20.0f, friendsColumn.top + 38.0f, 22.0f, this.f, this.A1, align3, columnTitleWidth);
    ArrayList matchingFriends = new ArrayList();
    ArrayList column1Rows = this.H0();
    int column1RowCount = column1Rows.size();
    int m = 0;
    while (m < column1RowCount) {
        int mNext = m + 1;
        E4 rowToFilter = (E4) column1Rows.get(m);
        if (!query.isEmpty() && !rowToFilter.b.toLowerCase(Locale.ROOT).contains(query)) {
            m = mNext;
            continue;
        }
        matchingFriends.add(rowToFilter);
        m = mNext;
    }
    float column1Top = friendsColumn.top + 56.0f;
    T4 social6 = this.d1;
    List pendingRequests = social6 == null ? Collections.EMPTY_LIST : social6.y();
    float column1Y;
    if (pendingRequests.isEmpty()) {
        column1Y = column1Top;
    } else {
        RectF reqsBannerRect = new RectF(friendsColumn.left + 12.0f, column1Top, friendsColumn.right - 12.0f, column1Top + 54.0f);
        this.w0(canvas, this.N3, "p57:reqsBanner", reqsBannerRect, 20.0f, 0x280064E0, this.l, new I3(this, 12));
        this.M1(canvas, "friends_add_filled_24", reqsBannerRect.left + 26.0f, reqsBannerRect.centerY(), 21.0f, 0xFF4DA3FF);
        int pendingCount = pendingRequests.size();
        String pluralSuffix = pendingRequests.size() == 1 ? "" : "s";
        StringBuilder pendingText = new StringBuilder();
        pendingText.append(pendingCount);
        pendingText.append(" friend request");
        pendingText.append(pluralSuffix);
        this.f8(canvas, pendingText.toString(), reqsBannerRect.left + 50.0f, reqsBannerRect.centerY() + 6.5f, 17.5f, this.f, this.A1, Paint.Align.LEFT, reqsBannerRect.width() - 64.0f);
        column1Y = column1Top + 64.0f;
    }
    if (!matchingFriends.isEmpty()) {
        for (int k = 0; k < matchingFriends.size(); k++) {
            float column1NextY = column1Y + 72.0f;
            if (column1NextY > friendsColumn.bottom - 12.0f) {
                break;
            }
            E4 column1Row = (E4) matchingFriends.get(k);
            RectF c1Rect = new RectF(friendsColumn.left + 10.0f, column1Y, friendsColumn.right - 10.0f, column1Y + 68.0f);
            this.w0(canvas, this.N3, o.a.f("p57:c1:", k), c1Rect, 20.0f, 0x00000000, this.l, new i3(this, column1Row, 2));
            this.p2(canvas, column1Row, c1Rect.left + 30.0f, c1Rect.centerY(), 22.0f);
            Paint.Align align4 = Paint.Align.LEFT;
            this.f8(canvas, column1Row.b, c1Rect.left + 64.0f, c1Rect.centerY() - 3.0f, 18.5f, this.f, this.A1, align4, c1Rect.width() - 160.0f);
            String column1Status = column1Row.d;
            this.f8(canvas, column1Status, c1Rect.left + 64.0f, c1Rect.centerY() + 19.0f, 14.5f, column1Row.e ? 0xFF4CD964 : this.h, this.z1, align4, c1Rect.width() - 160.0f);
            RectF c1callRect = new RectF(c1Rect.right - 88.0f, c1Rect.centerY() - 19.0f, c1Rect.right - 50.0f, c1Rect.centerY() + 19.0f);
            this.w0(canvas, this.N3, o.a.f("p57:c1call:", k), c1callRect, 19.0f, chipColor, this.i, new i3(this, column1Row, 1));
            this.M1(canvas, "phone_filled_24", c1callRect.centerX(), c1callRect.centerY(), 18.0f, this.f);
            RectF c1msgRect = new RectF(c1Rect.right - 44.0f, c1Rect.centerY() - 19.0f, c1Rect.right - 6.0f, c1Rect.centerY() + 19.0f);
            this.w0(canvas, this.N3, o.a.f("p57:c1msg:", k), c1msgRect, 19.0f, chipColor, this.i, new i3(this, column1Row, 2));
            this.M1(canvas, "send_filled_24", c1msgRect.centerX(), c1msgRect.centerY(), 17.0f, this.f);
            column1Y = column1NextY;
        }
    } else {
        this.f8(canvas, query.isEmpty() ? "Friends you add appear here" : "No matching friends", friendsColumn.centerX(), friendsColumn.centerY(), 18.0f, this.h, this.z1, Paint.Align.CENTER, columnWidth - 36.0f);
    }
    float discoverLeft = friendsColumn.right + 16.0f;
    RectF discoverColumn = new RectF(discoverLeft, 86.0f, discoverLeft + columnWidth, listBottom);
    this.z6(canvas, discoverColumn.left, discoverColumn.top, discoverColumn.right, discoverColumn.bottom, 28.0f, columnColor);
    int discoverStroke = isLight ? 0x10000000 : 0x12FFFFFF;
    this.C5(canvas, discoverColumn, 28.0f, discoverStroke, 1.2f);
    this.f8(canvas, "Discover people", discoverColumn.left + 20.0f, discoverColumn.top + 38.0f, 22.0f, this.f, this.A1, Paint.Align.LEFT, columnTitleWidth);
    ArrayList discover = new ArrayList();
    T4 social7 = this.d1;
    if (social7 != null) {
        ArrayList suggestions = social7.v();
        int suggestionCount = suggestions.size();
        int g = 0;
        while (g < suggestionCount) {
            int gNext = g + 1;
            R4 suggestion = (R4) suggestions.get(g);
            if (this.I7.contains(suggestion.a)) {
                g = gNext;
                continue;
            }
            if (!query.isEmpty() && !suggestion.b.toLowerCase(Locale.ROOT).contains(query)) {
                g = gNext;
                continue;
            }
            discover.add(suggestion);
            g = gNext;
        }
    }
    float discoverTop = discoverColumn.top + 56.0f;
    float discoverBottom = discoverColumn.bottom - 68.0f;
    if (!discover.isEmpty()) {
        float discoverY = discoverTop;
        for (int d = 0; d < discover.size() && 78.0f + discoverY <= discoverBottom; d++) {
            R4 discoverFriend = (R4) discover.get(d);
            RectF discRect = new RectF(discoverColumn.left + 10.0f, discoverY, discoverColumn.right - 10.0f, discoverY + 76.0f);
            this.w0(canvas, this.N3, o.a.f("p57:disc:", d), discRect, 20.0f, 0x00000000, this.l, new Q2(this, discoverFriend, 23));
            E4 discoverRow = new E4();
            discoverRow.a = discoverFriend.a;
            discoverRow.b = discoverFriend.b;
            discoverRow.e = discoverFriend.b();
            discoverRow.h = discoverFriend.f;
            this.p2(canvas, discoverRow, discRect.left + 30.0f, discRect.centerY(), 22.0f);
            Paint.Align align6 = Paint.Align.LEFT;
            this.f8(canvas, discoverFriend.b, discRect.left + 64.0f, 24.0f + discRect.top, 18.5f, this.f, this.A1, align6, discRect.width() - 156.0f);
            this.f8(canvas, o.a.m("@", discoverFriend.b), discRect.left + 64.0f, discRect.top + 44.0f, 14.5f, this.h, this.z1, align6, discRect.width() - 156.0f);
            this.f8(canvas, "Suggested for you", discRect.left + 64.0f, discRect.top + 62.0f, 13.5f, this.h, this.z1, align6, discRect.width() - 156.0f);
            RectF disxRect = new RectF(discRect.right - 86.0f, discRect.centerY() - 19.0f, discRect.right - 48.0f, discRect.centerY() + 19.0f);
            this.w0(canvas, this.N3, o.a.f("p57:disx:", d), disxRect, 19.0f, chipColor, this.l, new Q2(this, discoverFriend, 2));
            this.M1(canvas, "close_filled_24", disxRect.centerX(), disxRect.centerY(), 17.0f, this.f);
            RectF disaRect = new RectF(discRect.right - 42.0f, discRect.centerY() - 19.0f, discRect.right - 4.0f, discRect.centerY() + 19.0f);
            this.w0(canvas, this.N3, o.a.f("p57:disa:", d), disaRect, 19.0f, discoverFriend.k ? this.i : chipColor, this.i, new Q2(this, discoverFriend, 3));
            String icon = discoverFriend.k ? "check_alt_filled_24" : "friends_add_filled_24";
            this.M1(canvas, icon, disaRect.centerX(), disaRect.centerY(), 18.0f, discoverFriend.k ? 0xFFF0F0F0 : this.f);
            discoverY = discoverY + 80.0f;
        }
    } else {
        Paint.Align align5 = Paint.Align.CENTER;
        float emptyTextWidth = columnWidth - 36.0f;
        this.f8(canvas, "No suggestions right now", discoverColumn.centerX(), discoverColumn.centerY() - 14.0f, 18.0f, this.h, this.z1, align5, emptyTextWidth);
        this.f8(canvas, "Add anyone directly by @username below", discoverColumn.centerX(), discoverColumn.centerY() + 16.0f, 15.0f, this.h, this.z1, align5, emptyTextWidth);
    }
    float discoverColumnBottom = discoverColumn.bottom;
    RectF addByURect = new RectF(discoverColumn.left + 14.0f, discoverColumnBottom - 58.0f, discoverColumn.right - 14.0f, discoverColumnBottom - 14.0f);
    this.w0(canvas, this.N3, "p57:addByU", addByURect, 22.0f, chipColor, this.l, new I3(this, 14));
    Paint.Align align7 = Paint.Align.CENTER;
    this.f8(canvas, "Add by @username", addByURect.centerX(), addByURect.centerY() + 6.5f, 17.0f, this.f, this.A1, align7, addByURect.width() - 20.0f);
    RectF chatsColumn = new RectF(discoverColumn.right + 16.0f, 86.0f, right, listBottom);
    this.z6(canvas, chatsColumn.left, chatsColumn.top, chatsColumn.right, chatsColumn.bottom, 28.0f, columnColor);
    this.C5(canvas, chatsColumn, 28.0f, isLight ? 0x10000000 : 0x12FFFFFF, 1.2f);
    Paint.Align align8 = Paint.Align.LEFT;
    this.f8(canvas, "Chats", chatsColumn.left + 20.0f, chatsColumn.top + 38.0f, 22.0f, this.f, this.A1, align8, columnTitleWidth);
    float chatsTop = chatsColumn.top + 56.0f;
    float chatsY;
    if (this.A7 == null) {
        chatsY = chatsTop;
    } else {
        RectF c3callRect = new RectF(chatsColumn.left + 12.0f, chatsTop, chatsColumn.right - 12.0f, chatsTop + 72.0f);
        this.w0(canvas, this.N3, "p57:c3call", c3callRect, 24.0f, 0xFF1A4336, 0xFF215444, new I3(this, 15));
        this.M1(canvas, "phone_filled_24", c3callRect.left + 30.0f, c3callRect.centerY(), 24.0f, 0xFF2BD47D);
        this.f8(canvas, this.A7, 58.0f + c3callRect.left, c3callRect.centerY() - 3.0f, 18.5f, 0xFFFFFFFF, this.A1, align8, c3callRect.width() - 130.0f);
        this.f8(canvas, "Active call \u00b7 Tap to open", c3callRect.left + 58.0f, c3callRect.centerY() + 19.0f, 14.5f, 0xFFB8EBD0, this.z1, align8, c3callRect.width() - 130.0f);
        chatsY = chatsTop + 82.0f;
    }
    if (!conversations.isEmpty()) {
        for (int t = 0; t < conversations.size(); t++) {
            float chatsNextY = chatsY + 72.0f;
            if (chatsNextY > chatsColumn.bottom - 12.0f) {
                break;
            }
            E4 chatItem = (E4) conversations.get(t);
            if (query.isEmpty() || chatItem.b.toLowerCase(Locale.ROOT).contains(query)) {
                RectF c3Rect = new RectF(chatsColumn.left + 10.0f, chatsY, chatsColumn.right - 10.0f, chatsY + 68.0f);
                this.w0(canvas, this.N3, o.a.f("p57:c3:", t), c3Rect, 20.0f, 0x00000000, this.l, new i3(this, chatItem, 2));
                this.p2(canvas, chatItem, c3Rect.left + 30.0f, c3Rect.centerY(), 22.0f);
                T4 social8 = this.d1;
                int chatUnread = social8 == null ? 0 : social8.A(chatItem.a);
                T4 social9 = this.d1;
                List messages = social9 == null ? Collections.EMPTY_LIST : social9.s(chatItem.a);
                String chatItemStatus = chatItem.d;
                String preview;
                if (messages.isEmpty()) {
                    preview = chatItemStatus;
                } else {
                    Q4 lastMessage = (Q4) messages.get(messages.size() - 1);
                    preview = lastMessage.f ? "Unsent a message" : o.a.h(lastMessage.b ? "You: " : "", lastMessage.c);
                }
                String chatItemName = chatItem.b;
                float chatNameX = c3Rect.left + 64.0f;
                float chatNameY = c3Rect.centerY() - 3.0f;
                int chatNameColor = this.f;
                Typeface chatNameTypeface = chatUnread > 0 ? this.A1 : this.z1;
                Paint.Align align9 = Paint.Align.LEFT;
                this.f8(canvas, chatItemName, chatNameX, chatNameY, 18.5f, chatNameColor, chatNameTypeface, align9, c3Rect.width() - 94.0f);
                float previewX = c3Rect.left + 64.0f;
                this.f8(canvas, preview, previewX, c3Rect.centerY() + 19.0f, 14.5f, chatUnread > 0 ? this.f : this.h, chatUnread > 0 ? this.A1 : this.z1, align9, c3Rect.width() - 94.0f);
                if (chatUnread <= 0) {
                    chatsY = chatsNextY;
                } else {
                    this.w1.setColor(0xFF0A84FF);
                    canvas.drawCircle(c3Rect.right - 14.0f, c3Rect.centerY(), 5.5f, this.w1);
                    chatsY = chatsNextY;
                }
            }
        }
    } else {
        this.f8(canvas, "No conversations yet", chatsColumn.centerX(), chatsColumn.centerY(), 18.0f, this.h, this.z1, align7, columnWidth - 36.0f);
    }
    if (!this.l7) {
        return;
    }
    this.k2(canvas, w, h, chipColor);
}

