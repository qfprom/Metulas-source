// FRAGMENT
// Draws the v44/v50/v17 style chat page: chat list on the left (x 102..448), conversation on the right (x 486..w-26), plus the
// info menu, the leave dialog, the reaction bar and the "New message" dialog. Not used by v57 (see j2) or v1 (see n2).
// Suggested name: drawChatPage
public final void e2(Canvas canvas, float w, float h, float contentH) {
    LinkedHashMap personById = new LinkedHashMap();
    ArrayList baseFriends = this.H0();
    int friendCount = baseFriends.size();
    int i = 0;
    while (i < friendCount) {
        E4 baseFriend = (E4) baseFriends.get(i);
        personById.put(baseFriend.a, baseFriend);
        i++;
    }
    if (this.d1 != null) {
        Iterator it = this.d1.g.keySet().iterator();
        while (it.hasNext()) {
            String userId = (String) it.next();
            if (!personById.containsKey(userId)) {
                R4 chatUser = (R4) this.d1.f.get(userId);
                String userName = chatUser != null ? chatUser.b : null;
                if (userName == null) {
                    userName = (String) this.d1.l.get(userId);
                }
                if (userName != null && !userName.isEmpty()) {
                    E4 extra = new E4();
                    extra.a = userId;
                    extra.b = userName;
                    extra.c = "@".concat(userName);
                    boolean online = chatUser != null && chatUser.b() && !this.d1.H(userId);
                    extra.e = online;
                    String status;
                    if (this.d1.H(userId)) {
                        status = "Blocked";
                    } else if (extra.e) {
                        String userStatus = chatUser.d;
                        status = userStatus != null ? userStatus : "Online";
                    } else {
                        status = "Offline";
                    }
                    extra.d = status;
                    int colorSource = chatUser == null ? Math.abs(userId.hashCode()) : chatUser.f;
                    extra.h = colorSource % 6;
                    personById.put(userId, extra);
                }
            }
        }
        if (this.z7 != null && !personById.containsKey(this.z7)) {
            R4 selUser = this.d1.q(this.z7);
            if (selUser != null) {
                E4 selPerson = new E4();
                selPerson.a = selUser.a;
                String selName = selUser.b;
                selPerson.b = selName;
                selPerson.c = a.m("@", selName);
                boolean selOnline = selUser.b() && !this.d1.H(selUser.a);
                selPerson.e = selOnline;
                String selStatus = this.d1.H(selUser.a) ? "Blocked" : selPerson.e ? selUser.d : "Offline";
                selPerson.d = selStatus;
                selPerson.h = selUser.f % 6;
                personById.put(selUser.a, selPerson);
            }
        }
    }
    ArrayList people = new ArrayList(personById.values());
    Collections.sort(people, new J3(this, 0));
    ArrayList shown = new ArrayList();
    String query = this.B7 != null ? this.B7.trim().toLowerCase(Locale.ROOT) : "";
    int peopleCount = people.size();
    int filterIdx = 0;
    while (filterIdx < peopleCount) {
        E4 candidate = (E4) people.get(filterIdx);
        if (query.isEmpty() || candidate.b.toLowerCase(Locale.ROOT).contains(query) || candidate.d.toLowerCase(Locale.ROOT).contains(query)) {
            shown.add(candidate);
        }
        filterIdx++;
    }
    this.w1.setColor(this.k);
    canvas.drawRect(464.0f, 14.0f, 465.5f, contentH, this.w1);
    this.f8(canvas, "Chats", 102.0f, 56.0f, 28.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
    RectF newRect = new RectF(400.0f, 24.0f, 448.0f, 72.0f);
    int surface = this.N3;
    int newFill = this.l7 ? this.i : this.e;
    this.w0(canvas, surface, "chat:new", newRect, 24.0f, newFill, this.l, new V3(this, 13)); // opens the "New message" dialog
    float cx2 = newRect.centerX();
    float cy2 = newRect.centerY();
    int iconColor = this.l7 ? 0xFFF0F0F0 : this.f;
    this.M1(canvas, "compose_filled_24", cx2, cy2, 24.0f, iconColor);
    RectF srchRect = new RectF(102.0f, 82.0f, 448.0f, 128.0f);
    this.w0(canvas, this.N3, "chat:srch", srchRect, 23.0f, this.e, this.l, new m3(this, 0));
    this.M1(canvas, "search_filled_24", srchRect.left + 24.0f, srchRect.centerY(), 22.0f, this.h);
    String searchText = query.isEmpty() ? "Search Chats" : this.B7;
    float x = srchRect.left + 48.0f;
    float y2 = srchRect.centerY() + 7.0f;
    int color = query.isEmpty() ? this.h : this.f;
    this.f8(canvas, searchText, x, y2, 19.0f, color, this.z1, Paint.Align.LEFT, srchRect.width() - 88.0f);
    if (!query.isEmpty()) {
        float srchRight = srchRect.right;
        RectF srchClrRect = new RectF(srchRight - 38.0f, srchRect.top + 4.0f, srchRight - 4.0f, srchRect.bottom - 4.0f);
        this.w0(canvas, this.N3, "chat:srchClr", srchClrRect, 18.0f, 0, this.l, new f3(this, 29));
        this.M1(canvas, "close_filled_24", srchClrRect.centerX(), srchClrRect.centerY(), 18.0f, this.h);
    }
    if (this.z7 == null && !shown.isEmpty()) {
        this.z7 = ((E4) shown.get(0)).a;
    }
    int row = 0;
    float rowY = 142.0f;
    while (row < shown.size() && 82.0f + rowY < contentH) {
        E4 rowPerson = (E4) shown.get(row);
        RectF rowRect = new RectF(102.0f, rowY, 448.0f, 80.0f + rowY);
        boolean selected = rowPerson.a.equals(this.z7);
        T4 social = this.d1;
        int unread = social == null ? 0 : social.A(rowPerson.a);
        T4 social2 = this.d1;
        boolean rowMuted = social2 != null && social2.J(rowPerson.a);
        boolean inCall = this.A7 != null && (rowPerson.a.equals(this.f1) || rowPerson.b.equals(this.A7));
        int surface2 = this.N3;
        String hitId = a.f("cht:row:", row);
        int rowFill = selected ? this.l : 0;
        this.w0(canvas, surface2, hitId, rowRect, 16.0f, rowFill, this.l, new i3(this, rowPerson, 9)); // selects this chat
        this.p2(canvas, rowPerson, rowRect.left + 34.0f, rowRect.centerY(), 26.0f);
        T4 social3 = this.d1;
        List messages = social3 == null ? Collections.EMPTY_LIST : social3.s(rowPerson.a);
        List localLines = (List) this.F7.get(rowPerson.a);
        String rowStatus = rowPerson.d;
        long lastTime;
        String preview;
        if (!messages.isEmpty()) {
            Q4 msg = (Q4) messages.get(messages.size() - 1);
            long msgTime = msg.d;
            String msgPreview;
            if (msg.f) {
                msgPreview = msg.b ? "You unsent a message" : "Unsent a message";
            } else {
                String youPrefix = msg.b ? "You: " : "";
                msgPreview = a.h(youPrefix, msg.c);
            }
            lastTime = msgTime;
            preview = msgPreview;
        } else {
            String localPreview;
            if (localLines == null || localLines.isEmpty()) {
                localPreview = rowStatus;
            } else {
                String[] lastLine = (String[]) localLines.get(localLines.size() - 1);
                String localPrefix = "me".equals(lastLine[0]) ? "You: " : "";
                localPreview = a.h(localPrefix, lastLine[1]);
            }
            lastTime = 0L;
            preview = localPreview;
        }
        String timeLabel = J4.I3(lastTime);
        float timeWidth = timeLabel.isEmpty() ? 0.0f : this.X4(timeLabel, 15.0f, this.z1) + 12.0f;
        String rowName = rowPerson.b;
        float x2 = rowRect.left + 72.0f;
        float y3 = rowRect.centerY() - 5.0f;
        int color9 = this.f;
        Typeface nameFont = unread <= 0 && !selected ? this.z1 : this.A1;
        this.f8(canvas, rowName, x2, y3, 21.0f, color9, nameFont, Paint.Align.LEFT, rowRect.width() - 88.0f - timeWidth);
        if (!timeLabel.isEmpty()) {
            float x3 = rowRect.right - 12.0f;
            float y4 = rowRect.centerY() - 6.0f;
            int color2 = unread <= 0 ? this.h : 0xFF317CF2;
            this.f8(canvas, timeLabel, x3, y4, 15.0f, color2, this.z1, Paint.Align.RIGHT, 0.0f);
        }
        float badgeSpace = unread > 0 || rowMuted || inCall ? 32.0f : 12.0f;
        float x4 = rowRect.left + 72.0f;
        float y5 = rowRect.centerY() + 21.0f;
        int color3 = unread <= 0 ? this.h : this.f;
        Typeface previewFont = unread <= 0 ? this.z1 : this.A1;
        this.f8(canvas, preview, x4, y5, 17.0f, color3, previewFont, Paint.Align.LEFT, rowRect.width() - 76.0f - badgeSpace);
        if (inCall) {
            this.w1.setColor(0xFF6BE467);
            canvas.drawCircle(rowRect.right - 16.0f, rowRect.centerY() + 15.0f, 6.0f, this.w1);
        } else if (unread > 0) {
            this.w1.setColor(0xFF317CF2);
            canvas.drawCircle(rowRect.right - 16.0f, rowRect.centerY() + 15.0f, 6.5f, this.w1);
        } else if (rowMuted) {
            this.M1(canvas, "do_not_disturb_on_filled_24", rowRect.right - 18.0f, rowRect.centerY() + 15.0f, 16.0f, this.h);
        }
        row++;
        rowY += 84.0f;
    }
    if (shown.isEmpty()) {
        String emptyText = query.isEmpty() ? "No conversations yet" : "No matches";
        this.f8(canvas, emptyText, 275.0f, 234.0f, 20.0f, this.h, this.z1, Paint.Align.CENTER, 330.0f);
        if (query.isEmpty()) {
            this.R7(canvas, "chat:emptyNew", new RectF(142.0f, 264.0f, 408.0f, 316.0f), "New message", true, new V3(this, 18)); // opens the "New message" dialog
        }
    }
    float right = w - 26.0f;
    int peopleTotal = people.size();
    int findIdx = 0;
    E4 person;
    while (true) {
        if (findIdx >= peopleTotal) {
            person = null;
            break;
        }
        E4 scan = (E4) people.get(findIdx);
        if (scan.a.equals(this.z7)) {
            person = scan;
            break;
        }
        findIdx++;
    }
    if (person == null) {
        float cx3 = (486.0f + right) / 2.0f;
        float midY = contentH / 2.0f;
        this.M1(canvas, "oculus_chat_filled_24", cx3, midY - 48.0f, 60.0f, this.h);
        float paneW = right - 486.0f;
        this.f8(canvas, "Select a conversation", cx3, midY + 18.0f, 24.0f, this.f, this.A1, Paint.Align.CENTER, paneW - 60.0f);
        this.f8(canvas, "Send messages and make voice calls with friends in VR.", cx3, midY + 52.0f, 19.0f, this.h, this.z1, Paint.Align.CENTER, paneW - 80.0f);
        this.R7(canvas, "chat:startBtn", new RectF(cx3 - 115.0f, midY + 80.0f, cx3 + 115.0f, midY + 134.0f), "New message", true, new V3(this, 18)); // opens the "New message" dialog
    } else {
        T4 social4 = this.d1;
        if (social4 != null && social4.A(person.a) > 0) {
            this.d1.N(person.a);
        }
        T4 social5 = this.d1;
        boolean blocked = social5 != null && social5.H(person.a);
        T4 social6 = this.d1;
        boolean muted = social6 != null && social6.J(person.a);
        T4 social7 = this.d1;
        R4 user = social7 == null ? null : social7.q(person.a);
        RectF hdrProfRect = new RectF(486.0f, 24.0f, right - 196.0f, 84.0f);
        this.w0(canvas, this.N3, "chat:hdrProf", hdrProfRect, 16.0f, 0, this.l, new i3(this, person, 10)); // opens the profile
        this.p2(canvas, person, 516.0f, 54.0f, 25.0f);
        this.f8(canvas, person.b, 554.0f, 49.0f, 24.0f, this.f, this.A1, Paint.Align.LEFT, hdrProfRect.width() - 78.0f);
        String statusText;
        int statusColor;
        if (blocked) {
            statusText = "Blocked";
            statusColor = 0xFFFF6B6B;
        } else {
            boolean active = person.e;
            statusText = active ? "Active now" : person.d;
            statusColor = active ? 0xFF6BE467 : this.h;
        }
        Typeface font3 = this.z1;
        this.f8(canvas, statusText, 554.0f, 73.0f, 17.0f, statusColor, font3, Paint.Align.LEFT, 200.0f);
        RectF infoRect = new RectF(right - 52.0f, 28.0f, right, 80.0f);
        int surface3 = this.N3;
        int infoFill = this.k7 ? this.i : this.e;
        this.w0(canvas, surface3, "chat:info", infoRect, 26.0f, infoFill, this.l, new V3(this, 19)); // toggles the info menu
        float cx4 = infoRect.centerX();
        float cy3 = infoRect.centerY();
        int iconColor2 = this.k7 ? 0xFFF0F0F0 : this.f;
        this.M1(canvas, "info_filled_24", cx4, cy3, 24.0f, iconColor2);
        if (!blocked) {
            float left = infoRect.left;
            RectF partyRect = new RectF(left - 62.0f, 28.0f, left - 10.0f, 80.0f);
            this.w0(canvas, this.N3, "chat:party", partyRect, 26.0f, this.e, 0xFF1E7E3E, new i3(this, person, 11)); // starts a party call (v7)
            this.M1(canvas, "party_add_filled_24", partyRect.centerX(), partyRect.centerY(), 24.0f, this.f);
        }
        this.w1.setColor(this.k);
        canvas.drawRect(486.0f, 90.0f, right, 91.5f, this.w1);
        ArrayList bubbles = new ArrayList();
        T4 social8 = this.d1;
        if (social8 != null) {
            Iterator it2 = social8.s(person.a).iterator();
            while (it2.hasNext()) {
                Q4 stored = (Q4) it2.next();
                B4 fromStored = new B4();
                fromStored.a = stored.a;
                fromStored.d = stored.b;
                fromStored.b = stored.c;
                fromStored.g = stored.d;
                String reaction = stored.e != null ? stored.e : "";
                fromStored.c = reaction;
                fromStored.e = stored.f;
                fromStored.f = true;
                bubbles.add(fromStored);
            }
        }
        if (bubbles.isEmpty() && person.f && person.d != null && !person.d.isEmpty()) {
            B4 fromNotif = new B4();
            fromNotif.a = "notif_0";
            fromNotif.d = false;
            fromNotif.b = person.d;
            fromNotif.g = System.currentTimeMillis();
            fromNotif.c = "";
            fromNotif.e = false;
            fromNotif.f = false;
            bubbles.add(fromNotif);
        }
        List localMsgs = (List) this.F7.get(person.a);
        if (localMsgs != null) {
            int localIdx = 0;
            while (localIdx < localMsgs.size()) {
                String[] localLine = (String[]) localMsgs.get(localIdx);
                B4 fromLocal = new B4();
                fromLocal.a = a.f("loc_", localIdx);
                fromLocal.d = "me".equals(localLine[0]);
                fromLocal.b = localLine[1];
                fromLocal.g = 0L;
                fromLocal.c = "";
                fromLocal.e = false;
                fromLocal.f = false;
                bubbles.add(fromLocal);
                localIdx++;
            }
        }
        float footerH = blocked ? 132.0f : 122.0f;
        float listBottom = contentH - footerH;
        RectF pickedRect;
        B4 picked;
        if (bubbles.isEmpty()) {
            float cx5 = (486.0f + right) / 2.0f;
            float emptyY = (98.0f + listBottom) / 2.0f;
            this.p2(canvas, person, cx5, emptyY - 66.0f, 46.0f);
            this.f8(canvas, a.m("@", person.b), cx5, emptyY + 8.0f, 25.0f, this.f, this.A1, Paint.Align.CENTER, 0.0f);
            this.f8(canvas, a.i("Say hello to @", person.b, " or pick a quick reply below"), cx5, emptyY + 72.0f, 18.0f, this.h, this.z1, Paint.Align.CENTER, right - 486.0f - 60.0f);
            this.i2 = 0.0f;
            this.h2 = 0.0f;
            pickedRect = null;
            picked = null;
        } else {
            float maxBubbleW = (right - 486.0f) * 0.7f;
            int bubbleCount = bubbles.size();
            ArrayList wrapped = new ArrayList(bubbleCount);
            float[] bubbleW = new float[bubbleCount];
            float[] bubbleH = new float[bubbleCount];
            boolean[] showTime = new boolean[bubbleCount];
            float[] gapAfter = new float[bubbleCount];
            int m = 0;
            float totalH = 12.0f;
            while (m < bubbleCount) {
                B4 cur = (B4) bubbles.get(m);
                // A time line is drawn before the first message and after a gap of more than 20 minutes.
                boolean timeBreak = cur.g > 0L && (m == 0 || ((B4) bubbles.get(m - 1)).g > 0L && cur.g - ((B4) bubbles.get(m - 1)).g > 1200000L);
                showTime[m] = timeBreak;
                float topH = timeBreak ? totalH + 34.0f : totalH;
                String body = cur.e ? (cur.d ? "You unsent a message" : "Unsent a message") : cur.b;
                ArrayList lines = this.u8(maxBubbleW - 38.0f, 21.0f, this.z1, body);
                wrapped.add(lines);
                int lineCount = lines.size();
                int ln = 0;
                float widest = 0.0f;
                while (ln < lineCount) {
                    widest = Math.max(widest, this.X4((String) lines.get(ln), 21.0f, this.z1));
                    ln++;
                }
                bubbleW[m] = Math.min(maxBubbleW, Math.max(66.0f, widest + 38.0f));
                bubbleH[m] = (float) lines.size() * 29.0f + 22.0f;
                boolean hasReaction = !cur.e && cur.c != null && !cur.c.isEmpty();
                int next = m + 1;
                boolean sameGroup = next < bubbleCount && ((B4) bubbles.get(next)).d == cur.d && (((B4) bubbles.get(next)).g <= 0L || cur.g <= 0L || ((B4) bubbles.get(next)).g - cur.g <= 1200000L);
                float gap = hasReaction ? 24.0f : sameGroup ? 6.0f : 14.0f;
                gapAfter[m] = gap;
                totalH = bubbleH[m] + gap + topH;
                m = next;
            }
            float contentTotal = totalH + 16.0f;
            float viewH = Math.max(1.0f, listBottom - 98.0f);
            float maxScroll = Math.max(0.0f, contentTotal - viewH);
            this.i2 = maxScroll;
            this.h2 = Math.max(0.0f, Math.min(this.h2, maxScroll));
            RectF listRect = new RectF(486.0f, 98.0f, right, listBottom);
            this.i6(this.N3, "scroll", listRect, null).j = true;
            int hitStart = a.c(this.i1[this.N3], canvas, listRect);
            float startY = contentTotal <= viewH ? 104.0f : this.i2 - this.h2 + (listBottom - contentTotal);
            int back = bubbleCount - 1;
            int lastMine;
            while (true) {
                if (back < 0) {
                    lastMine = -1;
                    break;
                }
                if (((B4) bubbles.get(back)).d) {
                    lastMine = back;
                    break;
                }
                back--;
            }
            int b = 0;
            float y0 = startY;
            RectF hitRect = null;
            B4 hitBubble = null;
            while (b < bubbleCount) {
                B4 item = (B4) bubbles.get(b);
                float bubbleTop;
                if (showTime[b]) {
                    if (y0 + 30.0f >= 98.0f && y0 <= listBottom) {
                        this.f8(canvas, this.H3(item.g), (486.0f + right) / 2.0f, y0 + 22.0f, 16.0f, this.h, this.A1, Paint.Align.CENTER, 0.0f);
                    }
                    bubbleTop = y0 + 34.0f;
                } else {
                    bubbleTop = y0;
                }
                float bh = bubbleH[b];
                float bw = bubbleW[b];
                float bubbleBottom = bubbleTop + bh;
                RectF hitRectNext;
                B4 hitBubbleNext;
                if (!(bubbleBottom + 22.0f >= 90.0f) || !(bubbleTop <= listBottom + 8.0f)) {
                    hitRectNext = hitRect;
                    hitBubbleNext = hitBubble;
                } else {
                    float bubbleLeft;
                    if (item.d) {
                        float checkSpace = b != lastMine ? 0.0f : 22.0f;
                        bubbleLeft = right - bw - checkSpace;
                    } else {
                        bubbleLeft = 528.0f;
                    }
                    RectF bubbleRect = new RectF(bubbleLeft, bubbleTop, bw + bubbleLeft, bubbleBottom);
                    int following = b + 1;
                    boolean lastOfGroup = following >= bubbleCount || ((B4) bubbles.get(following)).d != item.d || showTime[following];
                    if (!item.d && lastOfGroup) {
                        this.p2(canvas, person, 503.0f, bubbleBottom - 18.0f, 16.0f);
                    }
                    RectF hitRectDrawn;
                    B4 hitBubbleDrawn;
                    if (item.e) {
                        this.C5(canvas, bubbleRect, 20.0f, this.k, 1.8f);
                        String unsentText = item.d ? "You unsent a message" : "Unsent a message";
                        this.f8(canvas, unsentText, bubbleLeft + 19.0f, bubbleTop + 31.0f, 19.0f, this.h, this.z1, Paint.Align.LEFT, 0.0f);
                        hitRectDrawn = hitRect;
                        hitBubbleDrawn = hitBubble;
                    } else {
                        boolean lightTheme = this.a1.getInt("theme", 0) == 1;
                        boolean mine = item.d;
                        int bubbleFill = mine ? this.i : this.e;
                        int bubbleHover;
                        if (mine) {
                            bubbleHover = 0xFF317CF2;
                        } else {
                            int otherHover = lightTheme ? 0xFFB8B8B8 : 0xFF515151;
                            bubbleHover = otherHover;
                        }
                        if (!item.f || blocked) {
                            this.z6(canvas, bubbleRect.left, bubbleRect.top, bubbleRect.right, bubbleRect.bottom, 20.0f, bubbleFill);
                        } else {
                            int surface4 = this.N3;
                            this.w0(canvas, surface4, a.f("mmsg:", b), bubbleRect, 20.0f, bubbleFill, bubbleHover, new W3(this, item, 0));
                        }
                        Iterator lineIt = ((List) wrapped.get(b)).iterator();
                        float lineY = bubbleTop + 31.0f;
                        while (lineIt.hasNext()) {
                            String line = (String) lineIt.next();
                            int color5 = item.d ? 0xFFFFFFFF : this.f;
                            this.f8(canvas, line, bubbleLeft + 19.0f, lineY, 21.0f, color5, this.z1, Paint.Align.LEFT, 0.0f);
                            lineY += 29.0f;
                        }
                        if (item.c != null && !item.c.isEmpty()) {
                            float badgeX = item.d ? bubbleRect.left + 16.0f : bubbleRect.right - 16.0f;
                            float badgeY = bubbleRect.bottom + 2.0f;
                            RectF badgeRect = new RectF(badgeX - 20.0f, badgeY - 14.0f, badgeX + 20.0f, badgeY + 14.0f);
                            this.z6(canvas, badgeRect.left, badgeRect.top, badgeRect.right, badgeRect.bottom, 14.0f, this.e);
                            this.C5(canvas, badgeRect, 14.0f, this.a, 2.5f);
                            this.f8(canvas, item.c, badgeRect.centerX(), badgeRect.centerY() + 7.0f, 18.0f, this.f, this.z1, Paint.Align.CENTER, 0.0f);
                        }
                        if (item.a.equals(this.E7)) {
                            hitRectDrawn = new RectF(bubbleRect);
                            hitBubbleDrawn = item;
                        } else {
                            hitRectDrawn = hitRect;
                            hitBubbleDrawn = hitBubble;
                        }
                    }
                    if (b == lastMine) {
                        this.M1(canvas, "check_circle_filled_24", right - 9.0f, bubbleBottom - 10.0f, 15.0f, this.h);
                    }
                    hitRectNext = hitRectDrawn;
                    hitBubbleNext = hitBubbleDrawn;
                }
                y0 = bh + gapAfter[b] + bubbleTop;
                b++;
                hitRect = hitRectNext;
                hitBubble = hitBubbleNext;
            }
            canvas.restore();
            this.D0(this.N3, hitStart, listRect);
            pickedRect = hitRect;
            picked = hitBubble;
        }
        if (blocked) {
            RectF blockedRect = new RectF(486.0f, contentH - 122.0f, right, contentH - 8.0f);
            this.z6(canvas, blockedRect.left, blockedRect.top, blockedRect.right, blockedRect.bottom, 20.0f, 0xFF232323);
            this.f8(canvas, a.m("You've blocked messages and calls from @", person.b), blockedRect.left + 20.0f, blockedRect.top + 38.0f, 20.0f, this.f, this.A1, Paint.Align.LEFT, blockedRect.width() - 190.0f);
            this.f8(canvas, "You can't message or call them in this chat, and you won't receive their messages or calls.", blockedRect.left + 20.0f, blockedRect.top + 68.0f, 17.0f, this.h, this.z1, Paint.Align.LEFT, blockedRect.width() - 190.0f);
            this.R7(canvas, "chat:unblk", new RectF(blockedRect.right - 154.0f, blockedRect.centerY() - 24.0f, blockedRect.right - 18.0f, blockedRect.centerY() + 24.0f), "Unblock", true, new i3(this, person, 7)); // unblocks
        } else {
            int quickHover = this.a1.getInt("theme", 0) != 1 ? 0xFF515151 : 0xFFB8B8B8;
            int q = 0;
            float quickX = 486.0f;
            while (true) {
                String[] quickReplies = J4.ma;
                if (q >= quickReplies.length) {
                    break;
                }
                String quickText = quickReplies[q];
                float quickW = this.X4(quickText, 17.0f, this.A1) + 28.0f;
                float quickRight = quickX + quickW;
                if (quickRight > right) {
                    break;
                }
                RectF qrRect = new RectF(quickX, contentH - 114.0f, quickRight, contentH - 76.0f);
                int surface5 = this.N3;
                this.w0(canvas, surface5, a.f("chat:qr:", q), qrRect, 19.0f, this.e, quickHover, new X3(this, person, quickText, 0));
                this.f8(canvas, quickText, qrRect.centerX(), qrRect.centerY() + 6.0f, 17.0f, this.f, this.A1, Paint.Align.CENTER, 0.0f);
                q++;
                quickX = quickW + 8.0f + quickX;
            }
            float inputTop = contentH - 66.0f;
            float inputBottom = contentH - 10.0f;
            String typed = !this.D3 || !this.s2.equals("people_chat") ? "" : this.L3.toString();
            RectF inputRect = new RectF(486.0f, inputTop, right - 130.0f, inputBottom);
            this.w0(canvas, this.N3, "chat:input", inputRect, 28.0f, this.e, this.l, new V3(this, 9)); // keyboard for "people_chat"
            if (this.D3 && this.s2.equals("people_chat")) {
                this.C5(canvas, inputRect, 28.0f, 0xFF317CF2, 4.0f);
            }
            String inputText = this.W6 ? "Listening\u2026" : typed.isEmpty() ? "Start a message\u2026" : this.O7(21.0f, inputRect.width() - 46.0f, this.z1, typed);
            float x5 = inputRect.left + 22.0f;
            float y6 = inputRect.centerY() + 7.0f;
            int color6 = this.W6 ? 0xFF317CF2 : typed.isEmpty() ? this.h : this.f;
            this.f8(canvas, inputText, x5, y6, 21.0f, color6, this.z1, Paint.Align.LEFT, inputRect.width() - 44.0f);
            RectF voiceRect = new RectF(right - 120.0f, inputTop, right - 64.0f, inputBottom);
            int surface6 = this.N3;
            int voiceFill = this.W6 ? 0xFF1364E7 : this.e;
            this.w0(canvas, surface6, "chat:voice", voiceRect, 28.0f, voiceFill, this.l, new V3(this, 10)); // voice input for "chat"
            float cx6 = voiceRect.centerX();
            float cy4 = voiceRect.centerY();
            int iconColor3 = this.W6 ? 0xFFFFFFFF : this.f;
            this.M1(canvas, "microphone_on_filled_24", cx6, cy4, 24.0f, iconColor3);
            RectF sendRect = new RectF(right - 56.0f, inputTop, right, inputBottom);
            boolean nothingTyped = typed.trim().isEmpty();
            this.w0(canvas, this.N3, "chat:send", sendRect, 28.0f, 0xFF1364E7, 0xFF317CF2, new p(this, !nothingTyped, person, 5));
            String icon = nothingTyped ? "thumbs_up_filled_24" : "send_filled_24";
            this.M1(canvas, icon, sendRect.centerX(), sendRect.centerY(), 24.0f, 0xFFFFFFFF);
        }
        if (pickedRect != null && picked != null && user != null) {
            this.i6(this.N3, "chat:rxDismiss", new RectF(0.0f, 0.0f, w, h), new V3(this, 11)); // closes the reaction bar (E7 = null)
            float extraW = picked.d ? 116.0f : 16.0f;
            float barW = (float) J4.na.length * 46.0f + extraW;
            float barX = Math.max(486.0f, Math.min(right - barW, pickedRect.centerX() - barW / 2.0f));
            float barAbove = pickedRect.top - 56.0f - 10.0f;
            float barY = barAbove < 102.0f ? Math.min(listBottom - 56.0f - 4.0f, pickedRect.bottom + 10.0f) : barAbove;
            RectF barRect = new RectF(barX, barY, barW + barX, barY + 56.0f);
            this.z6(canvas, barRect.left, barRect.top, barRect.right, barRect.bottom, 28.0f, 0xFF232323);
            this.C5(canvas, barRect, 28.0f, 0x33FFFFFF, 1.5f);
            int r = 0;
            float emojiX = barRect.left + 8.0f;
            while (true) {
                String[] reactions = J4.na;
                if (r >= reactions.length) {
                    break;
                }
                String emoji = reactions[r];
                RectF rxRect = new RectF(emojiX, barRect.top + 6.0f, emojiX + 44.0f, barRect.bottom - 6.0f);
                int surface7 = this.N3;
                boolean current = emoji.equals(picked.c);
                String hitId2 = a.f("chat:rx:", r);
                int emojiFill = current ? 0xFF1364E7 : 0;
                this.w0(canvas, surface7, hitId2, rxRect, 22.0f, emojiFill, this.l, new q(this, user, picked, emoji, 6));
                this.f8(canvas, emoji, rxRect.centerX(), rxRect.centerY() + 8.0f, 22.0f, 0xFFFFFFFF, this.z1, Paint.Align.CENTER, 0.0f);
                r++;
                emojiX += 46.0f;
            }
            if (picked.d) {
                this.w1.setColor(this.k);
                canvas.drawRect(emojiX + 2.0f, barRect.top + 12.0f, emojiX + 3.5f, barRect.bottom - 12.0f, this.w1);
                RectF unsendRect = new RectF(emojiX + 8.0f, barRect.top + 8.0f, barRect.right - 8.0f, barRect.bottom - 8.0f);
                this.w0(canvas, this.N3, "chat:unsend", unsendRect, 20.0f, 0, 0x38D63232, new i(this, user, picked, 12));
                this.f8(canvas, "Unsend", unsendRect.centerX(), unsendRect.centerY() + 7.0f, 17.0f, 0xFFFF6B6B, this.A1, Paint.Align.CENTER, 0.0f);
            }
        }
        if (this.k7) {
            this.i6(this.N3, "chat:infoDismiss", new RectF(0.0f, 0.0f, w, h), new V3(this, 12)); // closes the info menu
            float menuLeft = right - 286.0f;
            float menuRight = menuLeft + 286.0f;
            this.z6(canvas, menuLeft, 88.0f, menuRight, 440.0f, 16.0f, this.o);
            this.C5(canvas, new RectF(menuLeft, 88.0f, menuRight, 440.0f), 16.0f, 0x22FFFFFF, 1.5f);
            String[] menuIcons = new String[]{"profile_filled_48", "phone_filled_24", "party_add_filled_24", "do_not_disturb_on_filled_24", "trash_filled_24", "friends_block_filled_24"};
            String muteLabel = muted ? "Unmute notifications" : "Mute notifications";
            String blockLabel = blocked ? "Unblock" : "Block";
            String[] menuLabels = new String[]{"View profile", "Audio call", "Add to party", muteLabel, "Leave chat", blockLabel};
            int mi = 0;
            while (mi < 6) {
                int miNext = mi + 1;
                RectF infRect = new RectF(menuLeft + 8.0f, (float) mi * 56.0f + 96.0f, menuRight - 8.0f, (float) miNext * 56.0f + 96.0f);
                int surface8 = this.N3;
                this.w0(canvas, surface8, a.f("chat:inf:", mi), infRect, 10.0f, 0, this.l, new Y3(this, mi, person, blocked, muted, user, 0));
                int iconColor4 = mi < 4 || mi == 5 && blocked ? this.f : 0xFFFF6B6B;
                this.M1(canvas, menuIcons[mi], infRect.left + 24.0f, infRect.centerY(), 22.0f, iconColor4);
                this.f8(canvas, menuLabels[mi], 50.0f + infRect.left, infRect.centerY() + 7.0f, 19.0f, iconColor4, this.z1, Paint.Align.LEFT, 214.0f);
                mi = miNext;
            }
        }
        if (this.m7) {
            this.i6(this.N3, "chat:lvDismiss", new RectF(0.0f, 0.0f, w, h), new V3(this, 15)); // closes the leave dialog
            this.w1.setColor(0x99000000);
            canvas.drawRect(0.0f, 0.0f, w, h, this.w1);
            float dlgLeft = (w - 500.0f) / 2.0f;
            float dlgTop = (h - 236.0f) / 2.0f;
            float dlgRight = dlgLeft + 500.0f;
            float dlgBottom = dlgTop + 236.0f;
            this.z6(canvas, dlgLeft, dlgTop, dlgRight, dlgBottom, 20.0f, this.o);
            float x6 = dlgLeft + 28.0f;
            this.f8(canvas, "Leave chat?", x6, dlgTop + 48.0f, 25.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
            this.f8(canvas, "This conversation will be archived, and you won't get any new messages.", x6, dlgTop + 88.0f, 19.0f, this.h, this.z1, Paint.Align.LEFT, 444.0f);
            float btnTop = dlgBottom - 72.0f;
            float btnBottom = dlgBottom - 22.0f;
            this.R7(canvas, "chat:lvCan", new RectF(dlgRight - 280.0f, btnTop, dlgRight - 154.0f, btnBottom), "Cancel", false, new V3(this, 15)); // closes the leave dialog
            RectF lvOkRect = new RectF(dlgRight - 142.0f, btnTop, dlgRight - 24.0f, btnBottom);
            this.w0(canvas, this.N3, "chat:lvOk", lvOkRect, 12.0f, 0xFFD63232, 0xFFE84848, new i3(this, person, 8)); // leaves the chat (N)
            this.f8(canvas, "Leave", lvOkRect.centerX(), lvOkRect.centerY() + 7.0f, 20.0f, 0xFFFFFFFF, this.A1, Paint.Align.CENTER, 0.0f);
        }
    }
    if (this.l7) {
        this.i6(this.N3, "chat:nmDismiss", new RectF(0.0f, 0.0f, w, h), new V3(this, 16)); // closes the "New message" dialog
        this.w1.setColor(0x88000000);
        canvas.drawRect(0.0f, 0.0f, w, h, this.w1);
        float nmLeft = (w - 500.0f) / 2.0f;
        float nmTop = (h - 540.0f) / 2.0f;
        float nmRight = nmLeft + 500.0f;
        float nmBottom = nmTop + 540.0f;
        this.z6(canvas, nmLeft, nmTop, nmRight, nmBottom, 20.0f, this.o);
        this.f8(canvas, "New message", nmLeft + 26.0f, nmTop + 44.0f, 25.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
        this.M1(canvas, "lock_filled_16", nmLeft + 34.0f, nmTop + 66.0f, 15.0f, this.h);
        this.f8(canvas, "End-to-end encrypted", nmLeft + 48.0f, nmTop + 72.0f, 16.0f, this.h, this.z1, Paint.Align.LEFT, 0.0f);
        RectF nmCloseRect = new RectF(nmRight - 58.0f, nmTop + 12.0f, nmRight - 14.0f, nmTop + 56.0f);
        this.w0(canvas, this.N3, "chat:nmClose", nmCloseRect, 22.0f, 0, this.l, new V3(this, 16)); // closes the "New message" dialog
        this.M1(canvas, "close_filled_24", nmCloseRect.centerX(), nmCloseRect.centerY(), 22.0f, this.h);
        ArrayList candidates = new ArrayList();
        T4 social9 = this.d1;
        if (social9 != null) {
            candidates.addAll(social9.t());
            ArrayList discovered = this.d1.v();
            int discoveredCount = discovered.size();
            int di = 0;
            while (di < discoveredCount) {
                candidates.add((R4) discovered.get(di));
                di++;
            }
        }
        if (candidates.isEmpty()) {
            float x7 = nmLeft + 250.0f;
            this.f8(canvas, "No friends or Metulas users found yet", x7, nmTop + 240.0f, 20.0f, this.h, this.z1, Paint.Align.CENTER, 452.0f);
            this.R7(canvas, "chat:nmAdd", new RectF(x7 - 110.0f, 274.0f + nmTop, x7 + 110.0f, 328.0f + nmTop), "Add Friends", true, new V3(this, 17)); // closes the dialog, opens Add Friends
        }
        int pick = 0;
        float pickY = nmTop + 94.0f;
        while (pick < candidates.size() && 70.0f + pickY < nmBottom - 16.0f) {
            R4 pickUser = (R4) candidates.get(pick);
            RectF nmPickRect = new RectF(nmLeft + 18.0f, pickY, nmRight - 18.0f, pickY + 68.0f);
            int surface9 = this.N3;
            this.w0(canvas, surface9, a.f("chat:nmPick:", pick), nmPickRect, 16.0f, this.e, this.l, new Q2(this, pickUser, 24)); // starts a chat with this user
            E4 pickPerson = new E4();
            pickPerson.a = pickUser.a;
            pickPerson.b = pickUser.b;
            pickPerson.e = pickUser.b();
            pickPerson.h = pickUser.f;
            this.p2(canvas, pickPerson, nmPickRect.left + 34.0f, nmPickRect.centerY(), 22.0f);
            this.f8(canvas, a.m("@", pickUser.b), nmPickRect.left + 68.0f, nmPickRect.centerY() - 2.0f, 20.0f, this.f, this.A1, Paint.Align.LEFT, nmPickRect.width() - 180.0f);
            String pickStatus = pickUser.b() ? pickUser.d : "Offline";
            float x8 = nmPickRect.left + 68.0f;
            float y7 = nmPickRect.centerY() + 20.0f;
            int color7 = pickUser.b() ? 0xFF6BE467 : this.h;
            this.f8(canvas, pickStatus, x8, y7, 16.0f, color7, this.z1, Paint.Align.LEFT, nmPickRect.width() - 180.0f);
            this.f8(canvas, "Message", nmPickRect.right - 18.0f, nmPickRect.centerY() + 6.0f, 17.0f, 0xFF317CF2, this.A1, Paint.Align.RIGHT, 0.0f);
            pick++;
            pickY += 76.0f;
        }
    }
}
