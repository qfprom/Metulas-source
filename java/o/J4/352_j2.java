// FRAGMENT
// Draws the v57 conversation pane (x 110..right) inside the People page o2: header, bubbles, photo and invite cards, input row,
// photo tray, reaction bar, info menu and leave dialog. Suggested name: drawConversationV57
public final void j2(Canvas canvas, float w, float h, float right, float bottom, ArrayList people, int fieldFill, boolean lightTheme) {
    if (this.z7 == null && !people.isEmpty()) {
        this.z7 = ((E4) people.get(0)).a;
    }
    int peopleCount = people.size();
    int i = 0;
    E4 person;
    while (true) {
        if (i >= peopleCount) {
            person = null;
            break;
        }
        E4 scan = (E4) people.get(i);
        if (scan.a.equals(this.z7)) {
            person = scan;
            break;
        }
        i++;
    }
    if (person == null) {
        float cx = (110.0f + right) / 2.0f;
        float midY = bottom / 2.0f;
        this.M1(canvas, "friends_filled_24", cx, midY - 44.0f, 60.0f, this.h);
        this.f8(canvas, "Start a conversation", cx, midY + 16.0f, 24.0f, this.f, this.A1, Paint.Align.CENTER, 0.0f);
        this.f8(canvas, "Pick a friend from the left rail or tap + to message someone.", cx, midY + 48.0f, 18.0f, this.h, this.z1, Paint.Align.CENTER, right - 110.0f - 80.0f);
        this.R7(canvas, "p57:emptyNew", new RectF(cx - 105.0f, midY + 74.0f, cx + 105.0f, midY + 124.0f), "New message", true, new V3(this, 18)); // opens the "New message" dialog
    } else {
        T4 social = this.d1;
        if (social != null && social.A(person.a) > 0) {
            this.d1.N(person.a);
        }
        T4 social2 = this.d1;
        boolean blocked = social2 != null && social2.H(person.a);
        T4 social3 = this.d1;
        boolean muted = social3 != null && social3.J(person.a);
        T4 social4 = this.d1;
        R4 user = social4 == null ? null : social4.q(person.a);
        this.p2(canvas, person, 136.0f, 48.0f, 24.0f);
        float paneW = right - 110.0f;
        float nameEnd = 174.0f + this.f8(canvas, person.b, 174.0f, 55.0f, 23.0f, this.f, this.A1, Paint.Align.LEFT, Math.max(120.0f, paneW - 380.0f));
        RectF infoRect = new RectF(nameEnd + 10.0f, 26.0f, nameEnd + 54.0f, 70.0f);
        int surface = this.N3;
        int infoFill = this.k7 ? this.l : 0;
        this.w0(canvas, surface, "chat:info", infoRect, 22.0f, infoFill, this.l, new V3(this, 19)); // toggles the info menu
        this.M1(canvas, "more_horizontal_filled_16", infoRect.centerX(), infoRect.centerY(), 22.0f, this.f);
        RectF hdrProfRect = new RectF(right - 52.0f, 22.0f, right, 74.0f);
        this.w0(canvas, this.N3, "chat:hdrProf", hdrProfRect, 26.0f, fieldFill, this.l, new i3(this, person, 10)); // opens the profile
        this.M1(canvas, "three_people_filled_24", hdrProfRect.centerX(), hdrProfRect.centerY(), 24.0f, this.f);
        if (!blocked) {
            float callRight = hdrProfRect.left - 14.0f;
            RectF partyRect = new RectF(callRight - 198.0f, 22.0f, callRight, 74.0f);
            this.w0(canvas, this.N3, "chat:party", partyRect, 26.0f, this.i, 0xFF1A78EC, new i3(this, person, 11)); // starts a party call (v7)
            this.M1(canvas, "party_add_filled_24", partyRect.left + 32.0f, partyRect.centerY(), 23.0f, 0xFFFFFFFF);
            this.f8(canvas, "Start a call", partyRect.left + 58.0f, partyRect.centerY() + 7.0f, 19.5f, 0xFFFFFFFF, this.A1, Paint.Align.LEFT, 130.0f);
        }
        ArrayList bubbles = new ArrayList();
        T4 social5 = this.d1;
        if (social5 != null) {
            Iterator it = social5.s(person.a).iterator();
            while (it.hasNext()) {
                Q4 stored = (Q4) it.next();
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
        float footerH = !blocked && !this.H7 ? 74.0f : 124.0f;
        float listBottom = bottom - footerH;
        RectF pickedRect;
        B4 picked;
        if (bubbles.isEmpty()) {
            float cx2 = (110.0f + right) / 2.0f;
            float emptyY = (92.0f + listBottom) / 2.0f;
            this.p2(canvas, person, cx2, emptyY - 58.0f, 44.0f);
            this.f8(canvas, person.b, cx2, emptyY + 12.0f, 24.0f, this.f, this.A1, Paint.Align.CENTER, 0.0f);
            this.f8(canvas, "Type a message below to start chatting", cx2, emptyY + 44.0f, 18.0f, this.h, this.z1, Paint.Align.CENTER, paneW - 60.0f);
            this.i2 = 0.0f;
            this.h2 = 0.0f;
            pickedRect = null;
            picked = null;
        } else {
            float maxBubbleW = 0.64f * paneW;
            int bubbleCount = bubbles.size();
            ArrayList wrapped = new ArrayList(bubbleCount);
            float[] bubbleW = new float[bubbleCount];
            float[] bubbleH = new float[bubbleCount];
            float[] gapAfter = new float[bubbleCount];
            boolean[] showTime = new boolean[bubbleCount];
            int m = 0;
            float totalH = 12.0f;
            while (m < bubbleCount) {
                B4 cur = (B4) bubbles.get(m);
                // A time line is drawn before the first message and after a gap of more than 20 minutes.
                boolean timeBreak = cur.g > 0L && (m == 0 || ((B4) bubbles.get(m - 1)).g > 0L && cur.g - ((B4) bubbles.get(m - 1)).g > 1200000L);
                showTime[m] = timeBreak;
                float topH = timeBreak ? totalH + 34.0f : totalH;
                boolean isImage = !cur.e && cur.b != null && cur.b.startsWith("[img:");
                boolean isInvite = !cur.e && cur.b != null && cur.b.startsWith("[invite:");
                if (isImage) {
                    wrapped.add(Collections.EMPTY_LIST);
                    bubbleW[m] = Math.min(maxBubbleW, 340.0f);
                    bubbleH[m] = 200.0f;
                } else if (isInvite) {
                    wrapped.add(Collections.EMPTY_LIST);
                    bubbleW[m] = Math.min(maxBubbleW, 380.0f);
                    bubbleH[m] = 112.0f;
                } else {
                    String body = cur.e ? (cur.d ? "You unsent a message" : "Unsent a message") : cur.b;
                    ArrayList lines = this.u8(maxBubbleW - 38.0f, 20.5f, this.z1, body);
                    wrapped.add(lines);
                    int lineCount = lines.size();
                    int ln = 0;
                    float widest = 0.0f;
                    while (ln < lineCount) {
                        widest = Math.max(widest, this.X4((String) lines.get(ln), 20.5f, this.z1));
                        ln++;
                    }
                    bubbleW[m] = Math.min(maxBubbleW, Math.max(66.0f, widest + 38.0f));
                    bubbleH[m] = (float) lines.size() * 29.0f + 22.0f;
                }
                boolean hasReaction = !cur.e && cur.c != null && !cur.c.isEmpty();
                int next = m + 1;
                boolean sameGroup = next < bubbleCount && ((B4) bubbles.get(next)).d == cur.d && (((B4) bubbles.get(next)).g <= 0L || cur.g <= 0L || ((B4) bubbles.get(next)).g - cur.g <= 1200000L);
                float gap = hasReaction ? 24.0f : sameGroup ? 6.0f : 14.0f;
                gapAfter[m] = gap;
                totalH = bubbleH[m] + gap + topH;
                m = next;
            }
            float contentTotal = totalH + 16.0f;
            float viewH = Math.max(1.0f, listBottom - 92.0f);
            float maxScroll = Math.max(0.0f, contentTotal - viewH);
            this.i2 = maxScroll;
            this.h2 = Math.max(0.0f, Math.min(this.h2, maxScroll));
            RectF listRect = new RectF(110.0f, 92.0f, right, listBottom);
            this.i6(this.N3, "scroll", listRect, null).j = true;
            int hitStart = a.c(this.i1[this.N3], canvas, listRect);
            float startY = contentTotal <= viewH ? 98.0f : listBottom - contentTotal + (this.i2 - this.h2);
            int otherFill = lightTheme ? 0xFFC5CFD8 : 0xFF2B3B45;
            int mineFill = lightTheme ? 0xFF0064E0 : 0xFF101C23;
            int b = 0;
            float y0 = startY;
            RectF hitRect = null;
            B4 hitBubble = null;
            while (b < bubbleCount) {
                B4 item = (B4) bubbles.get(b);
                float bubbleTop;
                if (showTime[b]) {
                    if (y0 + 30.0f >= 92.0f && y0 <= listBottom) {
                        this.f8(canvas, this.H3(item.g), (110.0f + right) / 2.0f, y0 + 22.0f, 15.5f, this.h, this.A1, Paint.Align.CENTER, 0.0f);
                    }
                    bubbleTop = y0 + 34.0f;
                } else {
                    bubbleTop = y0;
                }
                float bh = bubbleH[b];
                float bw = bubbleW[b];
                float bubbleBottom = bubbleTop + bh;
                RectF hitRectNext = hitRect;
                B4 hitBubbleNext = hitBubble;
                if (bubbleBottom + 22.0f >= 84.0f && bubbleTop <= listBottom + 8.0f) {
                    float bubbleLeft = item.d ? right - bw : 156.0f;
                    RectF bubbleRect = new RectF(bubbleLeft, bubbleTop, bw + bubbleLeft, bubbleBottom);
                    int following = b + 1;
                    boolean lastOfGroup = following >= bubbleCount || ((B4) bubbles.get(following)).d != item.d || showTime[following];
                    if (!item.d && lastOfGroup) {
                        this.p2(canvas, person, 128.0f, bubbleBottom - 18.0f, 17.0f);
                    }
                    if (!item.e) {
                        boolean image = item.b != null && item.b.startsWith("[img:") && item.b.endsWith("]");
                        boolean invite = item.b != null && item.b.startsWith("[invite:") && item.b.endsWith("]");
                        boolean mine = item.d;
                        int bubbleFill = mine ? mineFill : otherFill;
                        int bubbleHover = mine ? (lightTheme ? 0xFF1A78EC : 0xFF182832) : lightTheme ? 0xFFB8C4CE : 0xFF364954;
                        if (image) {
                            String imgTag = item.b;
                            String imgPath = imgTag.substring(5, imgTag.length() - 1);
                            Iterator captureIt = this.U3.b.iterator();
                            Bitmap photo;
                            while (true) {
                                if (!captureIt.hasNext()) {
                                    photo = null;
                                    break;
                                }
                                E1 capture = (E1) captureIt.next();
                                File captureFile = capture.a;
                                if (captureFile != null && captureFile.getAbsolutePath().equals(imgPath)) {
                                    photo = capture.e;
                                    break;
                                }
                            }
                            if (photo == null || photo.isRecycled()) {
                                this.z6(canvas, bubbleRect.left, bubbleRect.top, bubbleRect.right, bubbleRect.bottom, 32.0f, bubbleFill);
                                this.M1(canvas, "image_filled_24", bubbleRect.centerX(), bubbleRect.centerY(), 40.0f, this.h);
                            } else {
                                this.t1(canvas, bubbleRect, photo, 32.0f);
                            }
                            if (item.f && !blocked) {
                                int surface2 = this.N3;
                                this.i6(surface2, a.f("mmsg:", b), bubbleRect, new W3(this, item, 0));
                                StringBuilder hitName = new StringBuilder("mmsg:");
                                hitName.append(b);
                                if (this.a4(hitName.toString()) || item.a.equals(this.E7)) {
                                    float moreX = item.d ? bubbleRect.left - 44.0f : bubbleRect.right + 8.0f;
                                    RectF moreRect = new RectF(moreX, bubbleRect.centerY() - 18.0f, 36.0f + moreX, bubbleRect.centerY() + 18.0f);
                                    this.z6(canvas, moreRect.left, moreRect.top, moreRect.right, moreRect.bottom, 18.0f, fieldFill);
                                    this.M1(canvas, "more_horizontal_filled_16", moreRect.centerX(), moreRect.centerY(), 18.0f, this.f);
                                }
                            }
                        } else if (invite) {
                            String inviteTag = item.b;
                            String inviteBody = inviteTag.substring(8, inviteTag.length() - 1);
                            int colonAt = inviteBody.indexOf(58);
                            String invitePkg = colonAt <= 0 ? inviteBody : inviteBody.substring(0, colonAt);
                            String inviteTitle = colonAt <= 0 ? inviteBody : inviteBody.substring(colonAt + 1);
                            this.z6(canvas, bubbleRect.left, bubbleRect.top, bubbleRect.right, bubbleRect.bottom, 32.0f, otherFill);
                            this.C5(canvas, bubbleRect, 32.0f, 0x26FFFFFF, 1.2f);
                            this.M1(canvas, "horizon_filled_24", bubbleRect.left + 32.0f, bubbleRect.top + 34.0f, 26.0f, 0xFF4DA3FF);
                            this.f8(canvas, "Group App Invite", bubbleRect.left + 56.0f, bubbleRect.top + 30.0f, 14.5f, this.h, this.A1, Paint.Align.LEFT, bubbleRect.width() - 72.0f);
                            this.f8(canvas, inviteTitle, bubbleRect.left + 56.0f, bubbleRect.top + 54.0f, 19.0f, this.f, this.A1, Paint.Align.LEFT, bubbleRect.width() - 72.0f);
                            float inviteBottom = bubbleRect.bottom;
                            RectF joinRect = new RectF(bubbleRect.left + 16.0f, inviteBottom - 44.0f, bubbleRect.right - 16.0f, inviteBottom - 10.0f);
                            int surface3 = this.N3;
                            this.w0(canvas, surface3, a.f("minv:", b), joinRect, 17.0f, this.i, 0xFF1A78EC, new W2(this, invitePkg, inviteTitle, 3));
                            this.f8(canvas, "Join in VR", joinRect.centerX(), joinRect.centerY() + 6.0f, 16.5f, 0xFFFFFFFF, this.A1, Paint.Align.CENTER, 0.0f);
                        } else {
                            if (!item.f || blocked) {
                                this.z6(canvas, bubbleRect.left, bubbleRect.top, bubbleRect.right, bubbleRect.bottom, 36.0f, bubbleFill);
                            } else {
                                int surface4 = this.N3;
                                this.w0(canvas, surface4, a.f("mmsg:", b), bubbleRect, 36.0f, bubbleFill, bubbleHover, new W3(this, item, 0));
                                StringBuilder hitName2 = new StringBuilder("mmsg:");
                                hitName2.append(b);
                                if (this.a4(hitName2.toString()) || item.a.equals(this.E7)) {
                                    float moreX2 = item.d ? bubbleRect.left - 44.0f : bubbleRect.right + 8.0f;
                                    RectF moreRect2 = new RectF(moreX2, bubbleRect.centerY() - 18.0f, 36.0f + moreX2, bubbleRect.centerY() + 18.0f);
                                    this.z6(canvas, moreRect2.left, moreRect2.top, moreRect2.right, moreRect2.bottom, 18.0f, fieldFill);
                                    this.M1(canvas, "more_horizontal_filled_16", moreRect2.centerX(), moreRect2.centerY(), 18.0f, this.f);
                                }
                            }
                            Iterator lineIt = ((List) wrapped.get(b)).iterator();
                            float lineY = bubbleTop + 31.0f;
                            while (lineIt.hasNext()) {
                                String line = (String) lineIt.next();
                                int lineColor = item.d ? (lightTheme ? 0xFFFFFFFF : 0xFFF2F6FA) : this.f;
                                this.f8(canvas, line, bubbleLeft + 19.0f, lineY, 20.5f, lineColor, this.z1, Paint.Align.LEFT, 0.0f);
                                lineY += 29.0f;
                            }
                        }
                        if (item.c != null && !item.c.isEmpty()) {
                            float badgeX = item.d ? bubbleRect.left + 16.0f : bubbleRect.right - 16.0f;
                            float badgeY = bubbleRect.bottom + 2.0f;
                            RectF badgeRect = new RectF(badgeX - 20.0f, badgeY - 14.0f, badgeX + 20.0f, badgeY + 14.0f);
                            this.z6(canvas, badgeRect.left, badgeRect.top, badgeRect.right, badgeRect.bottom, 14.0f, fieldFill);
                            this.C5(canvas, badgeRect, 14.0f, this.a, 2.2f);
                            this.f8(canvas, item.c, badgeRect.centerX(), badgeRect.centerY() + 7.0f, 17.0f, this.f, this.z1, Paint.Align.CENTER, 0.0f);
                        }
                        if (item.a.equals(this.E7)) {
                            hitRectNext = new RectF(bubbleRect);
                            hitBubbleNext = item;
                        }
                    } else {
                        this.C5(canvas, bubbleRect, 36.0f, this.k, 1.6f);
                        String unsentText = item.d ? "You unsent a message" : "Unsent a message";
                        this.f8(canvas, unsentText, bubbleLeft + 19.0f, bubbleTop + 31.0f, 18.5f, this.h, this.z1, Paint.Align.LEFT, 0.0f);
                    }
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
            RectF blockedRect = new RectF(110.0f, bottom - 114.0f, right, bottom - 8.0f);
            this.z6(canvas, blockedRect.left, blockedRect.top, blockedRect.right, blockedRect.bottom, 28.0f, this.e);
            this.f8(canvas, a.m("You've blocked messages and calls from @", person.b), blockedRect.left + 20.0f, blockedRect.top + 38.0f, 19.5f, this.f, this.A1, Paint.Align.LEFT, blockedRect.width() - 180.0f);
            this.f8(canvas, "Unblock them to message or call again.", blockedRect.left + 20.0f, blockedRect.top + 68.0f, 16.5f, this.h, this.z1, Paint.Align.LEFT, blockedRect.width() - 180.0f);
            this.R7(canvas, "chat:unblk", new RectF(blockedRect.right - 154.0f, blockedRect.centerY() - 24.0f, blockedRect.right - 18.0f, blockedRect.centerY() + 24.0f), "Unblock", true, new i3(this, person, 7)); // unblocks
        } else {
            if (this.H7) {
                float trayTop = bottom - 70.0f - 128.0f;
                RectF trayRect = new RectF(110.0f, trayTop, right, 128.0f + trayTop);
                this.z6(canvas, trayRect.left, trayRect.top, trayRect.right, trayRect.bottom, 28.0f, this.o);
                this.C5(canvas, trayRect, 28.0f, 0x20FFFFFF, 1.2f);
                float trayY = trayRect.top;
                int q = 0;
                float quickX = 122.0f;
                while (true) {
                    String[] quickReplies = J4.ma;
                    if (q >= quickReplies.length) {
                        break;
                    }
                    String quickText = quickReplies[q];
                    float quickW = this.X4(quickText, 15.5f, this.A1) + 24.0f;
                    float quickRight = quickX + quickW;
                    if (quickRight > right - 12.0f) {
                        break;
                    }
                    RectF qrRect = new RectF(quickX, trayY + 10.0f, quickRight, trayY + 44.0f);
                    int surface5 = this.N3;
                    this.w0(canvas, surface5, a.f("chat:qr:", q), qrRect, 17.0f, fieldFill, this.l, new X3(this, person, quickText, 1));
                    this.f8(canvas, quickText, qrRect.centerX(), qrRect.centerY() + 5.5f, 15.5f, this.f, this.A1, Paint.Align.CENTER, 0.0f);
                    q++;
                    quickX = quickW + 8.0f + quickX;
                }
                float thumbTop = trayRect.top + 52.0f;
                Iterator thumbIt = this.U3.b.iterator();
                float thumbX = 122.0f;
                int thumbCount = 0;
                int thumbsShown;
                while (true) {
                    if (!thumbIt.hasNext()) {
                        thumbsShown = thumbCount;
                        break;
                    }
                    E1 shot = (E1) thumbIt.next();
                    if (!shot.b) {
                        File shotFile = shot.a;
                        if (shotFile != null && shotFile.isFile()) {
                            float thumbRight = thumbX + 112.0f;
                            if (!(thumbRight > right - 12.0f)) {
                                String shotPath = shot.a.getAbsolutePath();
                                RectF thumbRect = new RectF(thumbX, thumbTop, thumbRight, 66.0f + thumbTop);
                                Bitmap thumb = shot.e;
                                if (thumb == null || thumb.isRecycled()) {
                                    this.z6(canvas, thumbRect.left, thumbRect.top, thumbRect.right, thumbRect.bottom, 16.0f, fieldFill);
                                    this.M1(canvas, "image_filled_24", thumbRect.centerX(), thumbRect.centerY(), 24.0f, this.h);
                                } else {
                                    this.t1(canvas, thumbRect, shot.e, 16.0f);
                                }
                                int surface6 = this.N3;
                                this.i6(surface6, a.f("chat:img:", thumbCount), thumbRect, new X3(this, person, shotPath, 2));
                                int countPlus = thumbCount + 1;
                                if (countPlus >= 6) {
                                    thumbsShown = countPlus;
                                    break;
                                }
                                thumbX += 122.0f;
                                thumbCount = countPlus;
                            }
                        }
                    }
                }
                if (thumbsShown == 0) {
                    this.f8(canvas, "Take a screenshot in Camera to share photos directly in chat", 126.0f, thumbTop + 40.0f, 16.0f, this.h, this.z1, Paint.Align.LEFT, paneW - 32.0f);
                }
            }
            float inputTop = bottom - 62.0f;
            float inputBottom = bottom - 8.0f;
            float inputH = inputBottom - inputTop;
            RectF galRect = new RectF(110.0f, inputTop, 110.0f + inputH, inputBottom);
            int surface7 = this.N3;
            float radius = inputH / 2.0f;
            int galFill = this.H7 ? this.i : fieldFill;
            this.w0(canvas, surface7, "chat:gal", galRect, radius, galFill, this.l, new d4(this, 9));
            float cx3 = galRect.centerX();
            float cy = galRect.centerY();
            int iconColor = this.H7 ? 0xFFFFFFFF : this.f;
            this.M1(canvas, "image_filled_24", cx3, cy, 22.0f, iconColor);
            String typed = !this.D3 || !this.s2.equals("people_chat") ? "" : this.L3.toString();
            boolean nothingTyped = typed.trim().isEmpty();
            RectF sendRect = new RectF(right - inputH, inputTop, right, inputBottom);
            int surface8 = this.N3;
            int sendFill = nothingTyped ? fieldFill : this.i;
            this.w0(canvas, surface8, "chat:send", sendRect, radius, sendFill, this.i, new p(this, !nothingTyped, person, 5));
            float cx4 = sendRect.centerX();
            float cy2 = sendRect.centerY();
            int iconColor2 = nothingTyped ? this.f : 0xFFFFFFFF;
            this.M1(canvas, "send_filled_24", cx4, cy2, 22.0f, iconColor2);
            RectF fieldRect = new RectF(galRect.right + 12.0f, inputTop, sendRect.left - 12.0f, inputBottom);
            this.z6(canvas, fieldRect.left, fieldRect.top, fieldRect.right, fieldRect.bottom, radius, fieldFill);
            if (this.D3 && this.s2.equals("people_chat")) {
                this.C5(canvas, fieldRect, radius, this.j, 4.0f);
            }
            this.w0(canvas, this.N3, "chat:input", new RectF(fieldRect.left, fieldRect.top, fieldRect.right - 56.0f, fieldRect.bottom), radius, 0, this.l, new V3(this, 9)); // keyboard for "people_chat"
            String inputText = this.W6 ? "Listening\u2026" : typed.isEmpty() ? "Type a message\u2026" : this.O7(20.0f, fieldRect.width() - 88.0f, this.z1, typed);
            float x = fieldRect.left + 22.0f;
            float y2 = fieldRect.centerY() + 7.0f;
            int color2 = this.W6 ? this.j : typed.isEmpty() ? this.h : this.f;
            this.f8(canvas, inputText, x, y2, 20.0f, color2, this.z1, Paint.Align.LEFT, fieldRect.width() - 84.0f);
            float fieldRight = fieldRect.right;
            RectF voiceRect = new RectF(fieldRight - 52.0f, fieldRect.top + 3.0f, fieldRight - 4.0f, fieldRect.bottom - 3.0f);
            int surface9 = this.N3;
            int voiceFill = this.W6 ? this.i : 0;
            this.w0(canvas, surface9, "chat:voice", voiceRect, 24.0f, voiceFill, this.l, new V3(this, 10)); // voice input for "chat"
            float cx5 = voiceRect.centerX();
            float cy3 = voiceRect.centerY();
            int iconColor3 = this.W6 ? 0xFFFFFFFF : this.f;
            this.M1(canvas, "microphone_on_filled_24", cx5, cy3, 22.0f, iconColor3);
        }
        if (pickedRect != null && picked != null && user != null) {
            this.i6(this.N3, "chat:rxDismiss", new RectF(0.0f, 0.0f, w, h), new V3(this, 11)); // closes the reaction bar (E7 = null)
            float extraW = picked.d ? 116.0f : 16.0f;
            float barW = (float) J4.na.length * 44.0f + extraW;
            float barX = Math.max(110.0f, Math.min(right - barW, pickedRect.centerX() - barW / 2.0f));
            float barAbove = pickedRect.top - 54.0f - 10.0f;
            float barY = barAbove < 96.0f ? Math.min(listBottom - 54.0f - 4.0f, pickedRect.bottom + 10.0f) : barAbove;
            RectF barRect = new RectF(barX, barY, barW + barX, barY + 54.0f);
            float barL = barRect.left;
            float barT = barRect.top;
            float barR = barRect.right;
            float barB = barRect.bottom;
            int barFill = lightTheme ? 0xFFE6ECF0 : 0xFF2D3C45;
            this.z6(canvas, barL, barT, barR, barB, 32.0f, barFill);
            int barStroke = lightTheme ? 0x22000000 : 0xFF101A20;
            this.C5(canvas, barRect, 32.0f, barStroke, 4.0f);
            int r = 0;
            float emojiX = barRect.left + 8.0f;
            while (true) {
                String[] reactions = J4.na;
                if (r >= reactions.length) {
                    break;
                }
                String emoji = reactions[r];
                RectF rxRect = new RectF(emojiX, barRect.top + 5.0f, 42.0f + emojiX, barRect.bottom - 5.0f);
                int surface10 = this.N3;
                boolean current = emoji.equals(picked.c);
                String hitId = a.f("chat:rx:", r);
                int emojiFill = current ? this.i : 0;
                this.w0(canvas, surface10, hitId, rxRect, 21.0f, emojiFill, this.l, new q(this, user, picked, emoji, 6));
                this.f8(canvas, emoji, rxRect.centerX(), rxRect.centerY() + 7.0f, 21.0f, 0xFFFFFFFF, this.z1, Paint.Align.CENTER, 0.0f);
                r++;
                emojiX += 44.0f;
            }
            if (picked.d) {
                this.w1.setColor(this.k);
                canvas.drawRect(emojiX + 2.0f, barRect.top + 12.0f, emojiX + 3.5f, barRect.bottom - 12.0f, this.w1);
                RectF unsendRect = new RectF(emojiX + 8.0f, barRect.top + 7.0f, barRect.right - 8.0f, barRect.bottom - 7.0f);
                this.w0(canvas, this.N3, "chat:unsend", unsendRect, 18.0f, 0, 0x30FFFFFF, new i(this, user, picked, 12));
                this.f8(canvas, "Unsend", unsendRect.centerX(), unsendRect.centerY() + 6.5f, 17.0f, this.f, this.A1, Paint.Align.CENTER, 0.0f);
            }
        }
        if (this.k7) {
            this.i6(this.N3, "chat:infoDismiss", new RectF(0.0f, 0.0f, w, h), new V3(this, 12)); // closes the info menu
            float menuLeft = Math.min(right - 300.0f, infoRect.left);
            float menuTop = infoRect.bottom + 8.0f;
            float menuRight = menuLeft + 300.0f;
            float menuBottom = menuTop + 380.0f;
            this.z6(canvas, menuLeft, menuTop, menuRight, menuBottom, 32.0f, this.o);
            this.C5(canvas, new RectF(menuLeft, menuTop, menuRight, menuBottom), 32.0f, 0x22FFFFFF, 1.4f);
            String[] menuIcons = new String[]{"profile_filled_48", "party_add_filled_24", "share_filled_24", "horizon_filled_24", "do_not_disturb_on_filled_24", "trash_filled_24", "friends_block_filled_24"};
            String muteLabel = muted ? "Unmute notifications" : "Mute notifications";
            String blockLabel = blocked ? "Unblock" : "Block";
            String[] menuLabels = new String[]{"View profile", "Start a call", "Copy Horizon group link", "Invite to app in chat", muteLabel, "Leave chat", blockLabel};
            int mi = 0;
            while (mi < 7) {
                float menuY = menuTop + 8.0f;
                int miNext = mi + 1;
                RectF infRect = new RectF(menuLeft + 8.0f, (float) mi * 52.0f + menuY, menuRight - 8.0f, (float) miNext * 52.0f + menuY);
                int surface11 = this.N3;
                this.w0(canvas, surface11, a.f("chat:inf:", mi), infRect, 20.0f, 0, this.l, new Y3(this, mi, person, blocked, muted, user, 1));
                int iconColor4 = mi < 5 || mi == 6 && blocked ? this.f : 0xFFFF6B6B;
                this.M1(canvas, menuIcons[mi], infRect.left + 22.0f, infRect.centerY(), 21.0f, iconColor4);
                this.f8(canvas, menuLabels[mi], infRect.left + 48.0f, infRect.centerY() + 7.0f, 18.5f, iconColor4, this.z1, Paint.Align.LEFT, 232.0f);
                mi = miNext;
            }
        }
        if (this.m7) {
            this.i6(this.N3, "chat:lvDismiss", new RectF(0.0f, 0.0f, w, h), new V3(this, 15)); // closes the leave dialog
            this.w1.setColor(0x99000000);
            canvas.drawRect(0.0f, 0.0f, w, h, this.w1);
            float dlgLeft = (w - 500.0f) / 2.0f;
            float dlgTop = (h - 228.0f) / 2.0f;
            float dlgRight = dlgLeft + 500.0f;
            float dlgBottom = dlgTop + 228.0f;
            this.z6(canvas, dlgLeft, dlgTop, dlgRight, dlgBottom, 32.0f, this.o);
            float x2 = dlgLeft + 28.0f;
            this.f8(canvas, "Leave chat?", x2, dlgTop + 48.0f, 25.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
            this.f8(canvas, "This conversation will be cleared and archived.", x2, dlgTop + 86.0f, 18.5f, this.h, this.z1, Paint.Align.LEFT, 444.0f);
            float btnTop = dlgBottom - 70.0f;
            float btnBottom = dlgBottom - 20.0f;
            this.R7(canvas, "chat:lvCan", new RectF(dlgRight - 280.0f, btnTop, dlgRight - 154.0f, btnBottom), "Cancel", false, new V3(this, 15)); // closes the leave dialog
            RectF lvOkRect = new RectF(dlgRight - 142.0f, btnTop, dlgRight - 24.0f, btnBottom);
            this.w0(canvas, this.N3, "chat:lvOk", lvOkRect, 25.0f, 0xFFD63232, 0xFFE84848, new i3(this, person, 8)); // leaves the chat (N)
            this.f8(canvas, "Leave", lvOkRect.centerX(), lvOkRect.centerY() + 7.0f, 19.0f, 0xFFFFFFFF, this.A1, Paint.Align.CENTER, 0.0f);
        }
    }
}
