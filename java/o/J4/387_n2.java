// FRAGMENT
// Draws the v1 (2019) Social page with the tabs Friends, Parties, Messages and Add Friends, or a sign-in page for guests.
// Suggested name: drawSocialV1
public final void n2(Canvas canvas, float w, float h) {
    this.z6(canvas, 0.0f, 0.0f, w, h, 10.0f, 0xFF26272B);
    this.C5(canvas, new RectF(0.5f, 0.5f, w - 0.5f, h - 0.5f), 10.0f, 0xFF3A3C42, 1.2f);
    canvas.save();
    canvas.clipRect(0.0f, 0.0f, w, 118.0f);
    this.z6(canvas, 0.0f, 0.0f, w, 134.0f, 10.0f, 0xFF1B1C1F);
    canvas.restore();
    this.w1.setColor(0xFF36383E);
    canvas.drawRect(0.0f, 117.0f, w, 118.5f, this.w1);
    if (this.p4()) {
        this.f8(canvas, "Social", 36.0f, 68.0f, 32.0f, 0xFFFFFFFF, this.A1, Paint.Align.LEFT, 300.0f);
        float cx = w * 0.5f;
        this.M1(canvas, "friends_filled_24", cx, h * 0.36f, 84.0f, 0xFF5A5D66);
        this.f8(canvas, "Sign in to use Social", cx, h * 0.51f, 30.0f, 0xFFFFFFFF, this.A1, Paint.Align.CENTER, w - 120.0f);
        this.f8(canvas, "Log in or create a username to add friends, start parties, and send messages.", cx, h * 0.58f, 20.0f, 0xFFA4A6AC, this.z1, Paint.Align.CENTER, w - 160.0f);
        float loginTop = h * 0.66f;
        float loginBottom = 54.0f + loginTop;
        this.R7(canvas, "v1soc:login", new RectF(cx - 220.0f, loginTop, cx - 12.0f, loginBottom), "Log In", true, new a4(this, 6)); // log in
        this.R7(canvas, "v1soc:signup", new RectF(cx + 12.0f, loginTop, cx + 220.0f, loginBottom), "Create Account", false, new a4(this, 12)); // create a username
    } else {
        T4 social = this.d1;
        List friends = social == null ? Collections.EMPTY_LIST : social.t();
        T4 social2 = this.d1;
        List requests = social2 == null ? Collections.EMPTY_LIST : social2.y();
        T4 social3 = this.d1;
        int unreadTotal = social3 == null ? 0 : social3.z();
        this.f8(canvas, "Social", 36.0f, 52.0f, 28.0f, 0xFFFFFFFF, this.A1, Paint.Align.LEFT, 240.0f);
        if (this.A7 != null) {
            RectF inptyRect = new RectF(w - 310.0f, 16.0f, w - 32.0f, 56.0f);
            this.w0(canvas, this.N3, "v1soc:inpty", inptyRect, 6.0f, 0xFF1B3A2A, 0xFF244D38, new a4(this, 13)); // opens the Parties tab
            this.w1.setColor(0xFF47D147);
            canvas.drawCircle(inptyRect.left + 20.0f, inptyRect.centerY(), 6.0f, this.w1);
            this.f8(canvas, a.m("In Party \u00b7 ", this.A7), inptyRect.left + 36.0f, inptyRect.centerY() + 6.5f, 17.0f, 0xFFFFFFFF, this.A1, Paint.Align.LEFT, inptyRect.width() - 48.0f);
        }
        int tab;
        if (this.e7) {
            tab = 3;
        } else {
            int page = this.a7;
            tab = page != 1 ? (page != 2 ? 0 : 1) : 2;
        }
        String[] tabNames = new String[]{"Friends", "Parties", "Messages", "Add Friends"};
        int count = friends.size();
        int partyCount = this.A7 == null ? 0 : 1;
        int[] tabCounts = new int[]{count, partyCount, unreadTotal, requests.size()};
        int i = 0;
        while (i < 4) {
            int iNext = i + 1;
            RectF tabRect = new RectF((float) i * 216.0f + 32.0f, 66.0f, (float) iNext * 216.0f + 32.0f - 8.0f, 117.0f);
            boolean tabActive = tab == i;
            int surface = this.N3;
            this.w0(canvas, surface, a.f("v1soc:tab:", i), tabRect, 0.0f, 0, 0x1AFFFFFF, new b4(this, i, 0));
            int badge = tabCounts[i];
            String tabLabel;
            if (badge > 0) {
                StringBuilder tabText = new StringBuilder();
                tabText.append(tabNames[i]);
                tabText.append(" (");
                tabText.append(badge);
                tabText.append(")");
                tabLabel = tabText.toString();
            } else {
                tabLabel = tabNames[i];
            }
            float cx2 = tabRect.centerX();
            float y = tabRect.centerY() + 7.0f;
            int color = tabActive ? 0xFFFFFFFF : 0xFFA4A6AC;
            Typeface font = tabActive ? this.A1 : this.z1;
            this.f8(canvas, tabLabel, cx2, y, 20.0f, color, font, Paint.Align.CENTER, tabRect.width() - 10.0f);
            if (tabActive) {
                float bottom2 = tabRect.bottom;
                this.z6(canvas, tabRect.left + 16.0f, bottom2 - 4.0f, tabRect.right - 16.0f, bottom2, 2.0f, this.i);
            }
            i = iNext;
        }
        float right = w - 36.0f;
        float top0;
        if (this.e1 != null) {
            RectF inviteRect = new RectF(36.0f, 136.0f, right, 212.0f);
            this.z6(canvas, inviteRect.left, inviteRect.top, inviteRect.right, inviteRect.bottom, 6.0f, 0xFF1C3828);
            this.C5(canvas, inviteRect, 6.0f, 0xFF34C759, 1.5f);
            this.f8(canvas, "Party invite from @".concat(String.valueOf(this.e1)), inviteRect.left + 22.0f, inviteRect.centerY() + 8.0f, 21.0f, 0xFFFFFFFF, this.A1, Paint.Align.LEFT, inviteRect.width() - 300.0f);
            this.R7(canvas, "v1soc:acc", new RectF(inviteRect.right - 252.0f, inviteRect.centerY() - 22.0f, inviteRect.right - 132.0f, inviteRect.centerY() + 22.0f), "Join", true, new a4(this, 14)); // accepts the party invite
            this.R7(canvas, "v1soc:dec", new RectF(inviteRect.right - 120.0f, inviteRect.centerY() - 22.0f, inviteRect.right - 14.0f, inviteRect.centerY() + 22.0f), "Decline", false, new a4(this, 15)); // declines the party invite
            top0 = 226.0f;
        } else {
            top0 = 136.0f;
        }
        if (tab == 0) {
            if (friends.isEmpty()) {
                float cx3 = w * 0.5f;
                this.M1(canvas, "friends_filled_24", cx3, h * 0.44f, 82.0f, 0xFF565860);
                float maxWidth = w - 120.0f;
                this.f8(canvas, "No friends yet", cx3, h * 0.57f, 26.0f, 0xFFEAECEF, this.A1, Paint.Align.CENTER, maxWidth);
                this.f8(canvas, "Add friends to start a party or send messages.", cx3, h * 0.63f, 19.0f, 0xFF9EA0A6, this.z1, Paint.Align.CENTER, maxWidth);
                float addTop = 0.69f * h;
                this.R7(canvas, "v1soc:goadd", new RectF(cx3 - 110.0f, addTop, cx3 + 110.0f, addTop + 52.0f), "Add Friends", true, new a4(this, 7)); // opens the Add Friends tab
            } else {
                RectF gridRect = new RectF(30.0f, top0, right + 6.0f, h - 16.0f);
                this.i6(this.N3, "scroll", gridRect, null).j = true;
                canvas.save();
                canvas.clipRect(gridRect);
                int hitStart = this.i1[this.N3].size();
                float cardW = (right - 36.0f - 16.0f) * 0.5f;
                float gridY = top0 - this.h2;
                int f = 0;
                while (f < friends.size()) {
                    R4 user = (R4) friends.get(f);
                    float cardX = a.l(cardW, 16.0f, (float) (f % 2), 36.0f);
                    float cardY = (float) (f / 2) * 120.0f + gridY;
                    RectF cardRect = new RectF(cardX, cardY, cardX + cardW, 104.0f + cardY);
                    float cardBottom = cardRect.bottom;
                    if (cardBottom >= gridRect.top) {
                        float cardTop = cardRect.top;
                        if (cardTop <= gridRect.bottom) {
                            this.z6(canvas, cardRect.left, cardTop, cardRect.right, cardBottom, 6.0f, 0xFF2F3137);
                            E4 person = new E4();
                            person.a = user.a;
                            person.b = user.b;
                            person.e = user.b();
                            person.h = user.f;
                            this.p2(canvas, person, cardRect.left + 46.0f, cardRect.centerY(), 30.0f);
                            float maxWidth2 = cardW - 300.0f;
                            this.f8(canvas, a.m("@", user.b), cardRect.left + 90.0f, cardRect.top + 42.0f, 21.0f, 0xFFFFFFFF, this.A1, Paint.Align.LEFT, maxWidth2);
                            String statusText = user.b() ? (user.d == null || user.d.isEmpty() ? "Online" : user.d) : "Offline";
                            float x = cardRect.left + 90.0f;
                            float y2 = cardRect.top + 72.0f;
                            int color2 = user.b() ? 0xFF6BE467 : 0xFF9EA0A6;
                            this.f8(canvas, statusText, x, y2, 16.5f, color2, this.z1, Paint.Align.LEFT, maxWidth2);
                            RectF ptyRect = new RectF(cardRect.right - 208.0f, cardRect.centerY() - 20.0f, cardRect.right - 112.0f, cardRect.centerY() + 20.0f);
                            int surface2 = this.N3;
                            this.w0(canvas, surface2, a.f("v1f:pty:", f), ptyRect, 5.0f, this.i, this.j, new Q2(this, user, 26)); // starts a party call and opens Parties
                            String partyLabel = this.A7 == null ? "Party" : "Invite";
                            this.f8(canvas, partyLabel, ptyRect.centerX(), ptyRect.centerY() + 6.5f, 16.5f, 0xFFFFFFFF, this.A1, Paint.Align.CENTER, 0.0f);
                            RectF msgRect = new RectF(cardRect.right - 102.0f, cardRect.centerY() - 20.0f, cardRect.right - 12.0f, cardRect.centerY() + 20.0f);
                            int surface3 = this.N3;
                            this.w0(canvas, surface3, a.f("v1f:msg:", f), msgRect, 5.0f, 0xFF42454D, 0xFF565963, new Q2(this, user, 29)); // opens the conversation
                            this.f8(canvas, "Chat", msgRect.centerX(), msgRect.centerY() + 6.5f, 16.5f, 0xFFEAECEF, this.z1, Paint.Align.CENTER, 0.0f);
                        }
                    }
                    f++;
                }
                int rows = (friends.size() + 1) / 2;
                canvas.restore();
                this.D0(this.N3, hitStart, gridRect);
                float maxScroll = Math.max(0.0f, (float) rows * 120.0f + top0 - gridRect.bottom + 12.0f);
                this.i2 = maxScroll;
                this.h2 = Math.max(0.0f, Math.min(this.h2, maxScroll));
            }
        } else {
            if (tab == 1) {
                if (this.A7 != null) {
                    RectF partyRect = new RectF(36.0f, top0, right, top0 + 144.0f);
                    this.z6(canvas, partyRect.left, partyRect.top, partyRect.right, partyRect.bottom, 6.0f, 0xFF2F3137);
                    this.M1(canvas, "parties_filled_24", partyRect.left + 52.0f, partyRect.centerY(), 46.0f, this.i);
                    this.f8(canvas, a.m("Party \u00b7 ", this.A7), partyRect.left + 98.0f, partyRect.top + 52.0f, 24.0f, 0xFFFFFFFF, this.A1, Paint.Align.LEFT, partyRect.width() - 420.0f);
                    boolean micMuted = this.f7;
                    String voiceText = micMuted ? "Microphone muted" : "Voice chat active";
                    float x2 = partyRect.left + 98.0f;
                    float y3 = partyRect.top + 86.0f;
                    int color3 = micMuted ? 0xFFFF9F0A : 0xFF6BE467;
                    this.f8(canvas, voiceText, x2, y3, 18.0f, color3, this.z1, Paint.Align.LEFT, partyRect.width() - 420.0f);
                    RectF muteRect = new RectF(partyRect.right - 296.0f, partyRect.centerY() - 24.0f, partyRect.right - 156.0f, partyRect.centerY() + 24.0f);
                    String muteLabel = this.f7 ? "Unmute" : "Mute Mic";
                    this.R7(canvas, "v1pty:mute", muteRect, muteLabel, false, new I3(this, 7));
                    this.R7(canvas, "v1pty:end", new RectF(partyRect.right - 144.0f, partyRect.centerY() - 24.0f, partyRect.right - 16.0f, partyRect.centerY() + 24.0f), "Leave", false, new d4(this, 8));
                    this.f8(canvas, "Invite Friends to Party", 36.0f, partyRect.bottom + 42.0f, 21.0f, 0xFFCFD2D8, this.A1, Paint.Align.LEFT, 400.0f);
                    int inv = 0;
                    float invY = partyRect.bottom + 62.0f;
                    while (inv < friends.size() && invY + 68.0f < h - 16.0f) {
                        R4 invUser = (R4) friends.get(inv);
                        RectF invRect = new RectF(36.0f, invY, right, invY + 64.0f);
                        this.z6(canvas, invRect.left, invRect.top, invRect.right, invRect.bottom, 6.0f, 0xFF2B2D32);
                        this.f8(canvas, a.m("@", invUser.b), invRect.left + 22.0f, invRect.centerY() + 7.0f, 20.0f, 0xFFFFFFFF, this.A1, Paint.Align.LEFT, invRect.width() - 200.0f);
                        this.R7(canvas, a.f("v1pty:inv:", inv), new RectF(invRect.right - 150.0f, invRect.centerY() - 20.0f, invRect.right - 14.0f, invRect.centerY() + 20.0f), "Invite", true, new Q2(this, invUser, 25)); // invites to the party
                        inv++;
                        invY += 74.0f;
                    }
                } else {
                    this.f8(canvas, "Start a Party with a Friend", 36.0f, top0 + 26.0f, 23.0f, 0xFFFFFFFF, this.A1, Paint.Align.LEFT, 500.0f);
                    this.f8(canvas, "Voice chat with friends across apps and Oculus Home.", 36.0f, top0 + 56.0f, 18.0f, 0xFF9EA0A6, this.z1, Paint.Align.LEFT, right - 36.0f);
                    if (friends.isEmpty()) {
                        float cx4 = w * 0.5f;
                        this.M1(canvas, "parties_filled_24", cx4, h * 0.5f, 76.0f, 0xFF565860);
                        this.f8(canvas, "Add a friend first to start a voice party.", cx4, h * 0.65f, 20.0f, 0xFFB8BBC2, this.z1, Paint.Align.CENTER, w - 120.0f);
                        float addTop2 = 0.72f * h;
                        this.R7(canvas, "v1pty:add", new RectF(cx4 - 110.0f, addTop2, cx4 + 110.0f, 50.0f + addTop2), "Add Friends", true, new a4(this, 7)); // opens the Add Friends tab
                    } else {
                        int call = 0;
                        float callY = top0 + 78.0f;
                        while (call < friends.size() && callY + 72.0f < h - 16.0f) {
                            R4 callUser = (R4) friends.get(call);
                            RectF callRect = new RectF(36.0f, callY, right, callY + 68.0f);
                            this.z6(canvas, callRect.left, callRect.top, callRect.right, callRect.bottom, 6.0f, 0xFF2F3137);
                            E4 callPerson = new E4();
                            callPerson.a = callUser.a;
                            callPerson.b = callUser.b;
                            callPerson.e = callUser.b();
                            callPerson.h = callUser.f;
                            this.p2(canvas, callPerson, callRect.left + 38.0f, callRect.centerY(), 24.0f);
                            this.f8(canvas, a.m("@", callUser.b), 76.0f + callRect.left, callRect.centerY() + 7.0f, 20.0f, 0xFFFFFFFF, this.A1, Paint.Align.LEFT, callRect.width() - 280.0f);
                            this.R7(canvas, a.f("v1pty:call:", call), new RectF(callRect.right - 184.0f, callRect.centerY() - 21.0f, callRect.right - 14.0f, callRect.centerY() + 21.0f), "Start Party", true, new Q2(this, callUser, 26)); // starts a party call and opens Parties
                            call++;
                            callY += 78.0f;
                        }
                    }
                }
            } else if (tab == 2) {
                if (friends.isEmpty()) {
                    float cx5 = w * 0.5f;
                    this.M1(canvas, "oculus_chat_filled_24", cx5, h * 0.46f, 80.0f, 0xFF565860);
                    this.f8(canvas, "No conversations yet", cx5, h * 0.59f, 24.0f, 0xFFEAECEF, this.A1, Paint.Align.CENTER, w - 120.0f);
                } else {
                    if (this.z7 == null) {
                        this.z7 = ((R4) friends.get(0)).a;
                    }
                    int conv = 0;
                    while (conv < friends.size()) {
                        float convY = (float) conv * 64.0f + top0;
                        if (!(convY < h - 24.0f)) {
                            break;
                        }
                        R4 convUser = (R4) friends.get(conv);
                        RectF uRect = new RectF(36.0f, convY, 326.0f, convY + 56.0f);
                        boolean convSelected = convUser.a.equals(this.z7);
                        int surface4 = this.N3;
                        String hitId = a.f("v1m:u:", conv);
                        int convFill = convSelected ? this.i : 0xFF2F3137;
                        int convHover = convSelected ? this.j : 0xFF3E4048;
                        this.w0(canvas, surface4, hitId, uRect, 6.0f, convFill, convHover, new Q2(this, convUser, 15)); // selects this conversation
                        String convName = a.m("@", convUser.b);
                        float x3 = uRect.left + 16.0f;
                        float y4 = uRect.centerY() + 7.0f;
                        Typeface convFont = convSelected ? this.A1 : this.z1;
                        this.f8(canvas, convName, x3, y4, 19.0f, 0xFFFFFFFF, convFont, Paint.Align.LEFT, 258.0f);
                        conv++;
                    }
                    RectF threadRect = new RectF(344.0f, top0, right, h - 86.0f);
                    this.z6(canvas, threadRect.left, threadRect.top, threadRect.right, threadRect.bottom, 6.0f, 0xFF1C1D21);
                    T4 social4 = this.d1;
                    List messages = social4 != null && this.z7 != null ? social4.s(this.z7) : Collections.EMPTY_LIST;
                    int mi = messages.size() - 1;
                    float msgBottom = threadRect.bottom - 20.0f;
                    while (mi >= 0 && msgBottom > threadRect.top + 36.0f) {
                        Q4 msg = (Q4) messages.get(mi);
                        boolean mine = msg.b;
                        float maxMsgW = threadRect.width() * 0.72f;
                        float msgW = Math.min(maxMsgW, this.X4(msg.c, 18.5f, this.z1) + 34.0f);
                        RectF msgBubble;
                        if (mine) {
                            float msgRight = threadRect.right - 16.0f;
                            msgBubble = new RectF(msgRight - msgW, msgBottom - 42.0f, msgRight, msgBottom);
                        } else {
                            float msgLeft = threadRect.left + 16.0f;
                            msgBubble = new RectF(msgLeft, msgBottom - 42.0f, msgLeft + msgW, msgBottom);
                        }
                        float ml = msgBubble.left;
                        float mt = msgBubble.top;
                        float mr = msgBubble.right;
                        float mb = msgBubble.bottom;
                        int msgFill = mine ? this.i : 0xFF34363C;
                        this.z6(canvas, ml, mt, mr, mb, 8.0f, msgFill);
                        this.f8(canvas, msg.c, msgBubble.left + 14.0f, msgBubble.centerY() + 6.5f, 18.5f, 0xFFFFFFFF, this.z1, Paint.Align.LEFT, msgW - 24.0f);
                        mi--;
                        msgBottom = msgBottom - 52.0f;
                    }
                    float inputTop = h - 72.0f;
                    float inputBottom = h - 18.0f;
                    RectF inputRect = new RectF(344.0f, inputTop, right - 122.0f, inputBottom);
                    boolean typing = this.D3 && this.s2.equals("chat");
                    this.z6(canvas, inputRect.left, inputRect.top, inputRect.right, inputRect.bottom, 6.0f, 0xFF1A1B1F);
                    int inputStroke = typing ? this.i : 0x26FFFFFF;
                    this.C5(canvas, inputRect, 6.0f, inputStroke, 1.5f);
                    this.w0(canvas, this.N3, "v1m:inp", inputRect, 6.0f, 0, 0x18FFFFFF, new a4(this, 8)); // keyboard for "chat"
                    String inputText = typing ? String.valueOf(this.L3).concat("|") : "Write a message...";
                    float x4 = inputRect.left + 16.0f;
                    float y5 = inputRect.centerY() + 7.0f;
                    int color4 = typing ? 0xFFFFFFFF : 0xFF8E9096;
                    this.f8(canvas, inputText, x4, y5, 19.0f, color4, this.z1, Paint.Align.LEFT, inputRect.width() - 28.0f);
                    this.R7(canvas, "v1m:send", new RectF(right - 110.0f, inputTop, right, inputBottom), "Send", true, new a4(this, 9)); // sends the typed message
                }
            } else {
                RectF searchRect = new RectF(36.0f, top0, right, top0 + 54.0f);
                boolean searching = this.D3 && this.s2.equals("friend");
                this.z6(canvas, searchRect.left, searchRect.top, searchRect.right, searchRect.bottom, 6.0f, 0xFF1A1B1F);
                int searchStroke = searching ? this.i : 0x26FFFFFF;
                this.C5(canvas, searchRect, 6.0f, searchStroke, 1.5f);
                this.w0(canvas, this.N3, "v1af:srch", searchRect, 6.0f, 0, 0x18FFFFFF, new a4(this, 10)); // keyboard for "friend"
                this.M1(canvas, "search_filled_24", searchRect.left + 26.0f, searchRect.centerY(), 22.0f, 0xFF9EA0A6);
                String query = this.s2.equals("friend") ? this.L3.toString() : "";
                String searchText = query.isEmpty() ? "Search by username..." : query;
                float x5 = searchRect.left + 52.0f;
                float y6 = searchRect.centerY() + 7.0f;
                int color5 = query.isEmpty() ? 0xFF9EA0A6 : 0xFFFFFFFF;
                this.f8(canvas, searchText, x5, y6, 19.0f, color5, this.z1, Paint.Align.LEFT, searchRect.width() - 72.0f);
                float belowSearch = top0 + 72.0f;
                float sectionY;
                if (!requests.isEmpty()) {
                    this.f8(canvas, a.g("Friend Requests (", requests.size(), ")"), 36.0f, belowSearch + 20.0f, 20.0f, 0xFFCFD2D8, this.A1, Paint.Align.LEFT, 400.0f);
                    int rq = 0;
                    float rqY = belowSearch + 34.0f;
                    while (rq < requests.size()) {
                        float rqBottom = rqY + 72.0f;
                        if (!(rqBottom < h - 16.0f)) {
                            break;
                        }
                        R4 rqUser = (R4) requests.get(rq);
                        RectF rqRect = new RectF(36.0f, rqY, right, rqBottom);
                        this.z6(canvas, rqRect.left, rqRect.top, rqRect.right, rqRect.bottom, 6.0f, 0xFF2F3137);
                        this.f8(canvas, a.m("@", rqUser.b), rqRect.left + 22.0f, rqRect.centerY() + 7.0f, 20.0f, 0xFFFFFFFF, this.A1, Paint.Align.LEFT, rqRect.width() - 280.0f);
                        this.R7(canvas, a.f("v1rq:acc:", rq), new RectF(rqRect.right - 236.0f, rqRect.centerY() - 20.0f, rqRect.right - 124.0f, rqRect.centerY() + 20.0f), "Accept", true, new Q2(this, rqUser, 19)); // accepts the request
                        this.R7(canvas, a.f("v1rq:dec:", rq), new RectF(rqRect.right - 112.0f, rqRect.centerY() - 20.0f, rqRect.right - 12.0f, rqRect.centerY() + 20.0f), "Ignore", false, new Q2(this, rqUser, 27)); // ignores the request
                        rq++;
                        rqY += 82.0f;
                    }
                    sectionY = rqY;
                } else {
                    sectionY = belowSearch;
                }
                ArrayList suggestions = new ArrayList();
                if (this.d1 != null) {
                    String queryLower = query.trim().toLowerCase(Locale.ROOT);
                    ArrayList discovered = this.d1.v();
                    int discoveredCount = discovered.size();
                    int di = 0;
                    while (di < discoveredCount) {
                        R4 disc = (R4) discovered.get(di);
                        if (queryLower.isEmpty() || disc.b != null && disc.b.toLowerCase(Locale.ROOT).contains(queryLower)) {
                            suggestions.add(disc);
                        }
                        di++;
                    }
                }
                this.f8(canvas, "People You May Know", 36.0f, sectionY + 20.0f, 20.0f, 0xFFCFD2D8, this.A1, Paint.Align.LEFT, 400.0f);
                int sg = 0;
                float sgY = sectionY + 34.0f;
                while (sg < suggestions.size()) {
                    float sgBottom = sgY + 72.0f;
                    if (!(sgBottom < h - 16.0f)) {
                        break;
                    }
                    R4 sgUser = (R4) suggestions.get(sg);
                    RectF sgRect = new RectF(36.0f, sgY, right, sgBottom);
                    this.z6(canvas, sgRect.left, sgRect.top, sgRect.right, sgRect.bottom, 6.0f, 0xFF2F3137);
                    this.f8(canvas, a.m("@", sgUser.b), sgRect.left + 22.0f, sgRect.centerY() + 7.0f, 20.0f, 0xFFFFFFFF, this.A1, Paint.Align.LEFT, sgRect.width() - 180.0f);
                    String addId = a.f("v1dc:add:", sg);
                    RectF addRect = new RectF(sgRect.right - 148.0f, sgRect.centerY() - 20.0f, sgRect.right - 14.0f, sgRect.centerY() + 20.0f);
                    boolean sent = sgUser.k;
                    String addLabel = sent ? "Sent" : "Add Friend";
                    this.R7(canvas, addId, addRect, addLabel, !sent, new Q2(this, sgUser, 28)); // sends a friend request
                    sg++;
                    sgY += 82.0f;
                }
            }
        }
    }
}
