// FRAGMENT
// Draws the content of the centre panel: a switch over this.R1 (enum D4). Settings cards, Guardian page, plugin
// surface and the Connections list (friend suggestions, case 17) are drawn here, the rest in other methods.
// Suggested name: drawPanelContent
// Note: o.a, o.s, o.i and so on are classes of package "o"; fields of J4 have the same names.
public final void u1(Canvas canvas, float w, float h) {
    int chipColor;
    switch (this.R1.ordinal()) {
        case 0: // D4.a LIBRARY
            this.T1(canvas, w, h);
            break;
        case 1: // D4.b QUICK
            this.s2(canvas, w, h);
            break;
        case 2: // D4.c SETTINGS
            if (this.W1 >= 0) {
                this.D2(canvas, w, h);
                return;
            }
            if (this.x4()) {
                // LEFT OUT: Steam (this.G2)
                return;
            }
            if (this.u4()) {
                // LEFT OUT: Rift (this.F2)
                return;
            }
            if (this.q4()) {
                // LEFT OUT: Home 1.0 (this.E2)
                return;
            }
            if (this.A4() || this.z4()) {
                this.H2(canvas, w, h);
                return;
            }
            StringBuilder typed = this.L3;
            String[][] settingsCards = J4.ja;
            if (!this.C4()) {
                float centerX = w / 2.0f;
                RectF searchRect = new RectF(centerX - 340.0f, 30.0f, centerX + 340.0f, 98.0f);
                String query = this.s2.equals("settings") ? typed.toString() : "";
                this.w0(canvas, this.N3, "set:search", searchRect, searchRect.height() / 2.0f, this.e, this.l, new q3(this, 13));
                if (this.D3 && this.s2.equals("settings")) {
                    this.C5(canvas, searchRect, searchRect.height() / 2.0f, this.j, 3.0f);
                }
                this.M1(canvas, "search_filled_24", searchRect.left + 38.0f, searchRect.centerY(), 36.0f, this.f);
                String searchText = query.isEmpty() ? "Search Settings" : query;
                float x4 = searchRect.centerX();
                this.f8(canvas, searchText, x4, 8.0f + searchRect.centerY(), 26.0f, query.isEmpty() ? this.h : this.f, this.z1, Paint.Align.CENTER, searchRect.width() - 140.0f);
                ArrayList cards = new ArrayList();
                int cardDefCount = settingsCards.length;
                for (int c = 0; c < cardDefCount; c++) {
                    L21: {
                        String[] cardDef = settingsCards[c];
                        if (!query.isEmpty()) {
                            Locale locale2 = Locale.ROOT;
                            if (!o.a.n(cardDef[0], " ", cardDef[1]).toLowerCase(locale2).contains(query.toLowerCase(locale2))) {
                                break L21;
                            }
                        }
                        cards.add(cardDef);
                    }
                }
                float gridBottom = h - 10.0f;
                float cardWidth = (w - 80.0f - 20.0f - (float) 3 * 20.0f) / (float) 4;
                float gridHeight = gridBottom - 126.0f;
                float maxScroll = Math.max(0.0f, (float) ((cards.size() + 3) / 4) * 240.0f - 20.0f - gridHeight);
                this.m2 = maxScroll;
                this.l2 = Math.min(this.l2, maxScroll);
                RectF scrollRect = new RectF(34.0f, 120.0f, w - 40.0f, gridBottom);
                this.i6(this.N3, "scroll", scrollRect, null).j = true;
                canvas.save();
                canvas.clipRect(scrollRect);
                for (int i = 0; i < cards.size(); i++) {
                    String[] card = (String[]) cards.get(i);
                    float cardLeft = o.a.l(cardWidth, 20.0f, (float) (i % 4), 40.0f);
                    float cardTop = (float) (i / 4) * 240.0f + 126.0f - this.l2;
                    float cardBottom = 220.0f + cardTop;
                    if (cardBottom >= 126.0f && cardTop <= gridBottom) {
                        RectF cardRect = new RectF(cardLeft, cardTop, cardLeft + cardWidth, cardBottom);
                        String hitId2 = o.a.m("card:", card[0]);
                        this.z6(canvas, cardRect.left, cardRect.top, cardRect.right, cardRect.bottom, 16.0f, this.e);
                        if (this.a4(hitId2)) {
                            this.z6(canvas, cardRect.left, cardRect.top, cardRect.right, cardRect.bottom, 16.0f, this.l);
                        }
                        String cardStatus;
                        L27: {
                            this.M1(canvas, card[2], cardRect.left + 44.0f, cardRect.top + 48.0f, 42.0f, this.f);
                            if (card[0].equals("Wi-Fi")) {
                                cardStatus = this.q8() ? "Connected" : "Off";
                            } else {
                                if (!card[0].equals("Storage")) {
                                    cardStatus = card[1];
                                    break L27;
                                }
                                cardStatus = J4.F7();
                            }
                        }
                        Paint.Align align7 = Paint.Align.LEFT;
                        this.f8(canvas, card[0], cardRect.left + 24.0f, cardRect.bottom - 58.0f, 30.0f, this.f, this.z1, align7, cardRect.width() - 40.0f);
                        this.f8(canvas, cardStatus, cardRect.left + 24.0f, cardRect.bottom - 26.0f, 20.0f, this.h, this.z1, align7, cardRect.width() - 40.0f);
                        RectF cardHitRect = new RectF(cardRect);
                        int cardIndex = Arrays.asList(settingsCards).indexOf(card);
                        if (cardHitRect.intersect(scrollRect)) {
                            this.i6(this.N3, hitId2, cardHitRect, new R2(this, cardIndex, 15));
                        }
                    }
                }
                canvas.restore();
                float scrollRange = this.m2;
                if (scrollRange <= 0.0f) {
                    return;
                }
                float thumbHeight = Math.max(60.0f, gridHeight * gridHeight / (gridHeight + scrollRange));
                float thumbTop = o.a.p(this.l2, this.m2, gridHeight - thumbHeight, 126.0f);
                this.z6(canvas, w - 30.0f, thumbTop, w - 22.0f, thumbTop + thumbHeight, 4.0f, 0x99FFFFFF);
                return;
            }
            float right57 = w - 34.0f;
            RectF searchRect2 = new RectF(34.0f, 18.0f, right57, 66.0f);
            String query57 = this.s2.equals("settings") ? typed.toString() : "";
            this.w0(canvas, this.N3, "set:search", searchRect2, searchRect2.height() / 2.0f, this.e, this.l, new q3(this, 13));
            if (this.D3 && this.s2.equals("settings")) {
                this.C5(canvas, searchRect2, searchRect2.height() / 2.0f, this.j, 2.5f);
            }
            this.M1(canvas, "search_filled_24", searchRect2.left + 32.0f, searchRect2.centerY(), 24.0f, this.h);
            String searchText57 = query57.isEmpty() ? "Search Settings" : query57;
            this.f8(canvas, searchText57, searchRect2.centerX(), searchRect2.centerY() + 7.0f, 20.0f, query57.isEmpty() ? this.h : this.f, this.z1, Paint.Align.CENTER, searchRect2.width() - 120.0f);
            ArrayList cards57 = new ArrayList();
            String[][] settingsCards57 = J4.ka;
            int cardDefCount57 = settingsCards57.length;
            for (int c57 = 0; c57 < cardDefCount57; c57++) {
                L6: {
                    String[] cardDef57 = settingsCards57[c57];
                    if (!query57.isEmpty()) {
                        Locale locale = Locale.ROOT;
                        if (!o.a.n(cardDef57[0], " ", cardDef57[1]).toLowerCase(locale).contains(query57.toLowerCase(locale))) {
                            break L6;
                        }
                    }
                    cards57.add(cardDef57);
                }
            }
            float gridBottom57 = h - 12.0f;
            float cardWidth57 = (w - 68.0f - (float) 3 * 16.0f) / (float) 4;
            float gridHeight57 = gridBottom57 - 86.0f;
            float maxScroll57 = Math.max(0.0f, (float) ((cards57.size() + 3) / 4) * 192.0f - 16.0f - gridHeight57);
            this.m2 = maxScroll57;
            this.l2 = Math.min(this.l2, maxScroll57);
            RectF scrollRect2 = new RectF(28.0f, 80.0f, right57 + 6.0f, gridBottom57);
            this.i6(this.N3, "scroll", scrollRect2, null).j = true;
            canvas.save();
            canvas.clipRect(scrollRect2);
            for (int i57 = 0; i57 < cards57.size(); i57++) {
                String[] card57 = (String[]) cards57.get(i57);
                float cardLeft57 = o.a.l(cardWidth57, 16.0f, (float) (i57 % 4), 34.0f);
                float cardTop57 = (float) (i57 / 4) * 192.0f + 86.0f - this.l2;
                float cardBottom57 = 176.0f + cardTop57;
                if (cardBottom57 >= 86.0f && cardTop57 <= gridBottom57) {
                    RectF cardRect57 = new RectF(cardLeft57, cardTop57, cardLeft57 + cardWidth57, cardBottom57);
                    String hitId = o.a.m("card57:", card57[0]);
                    float hoverScale = this.T5(this.N3, hitId);
                    float alpha = this.Z3(this.N3, hitId);
                    RectF scaledRect = J4.D6(cardRect57, hoverScale);
                    float radius = 18.0f * hoverScale;
                    this.z6(canvas, scaledRect.left, scaledRect.top, scaledRect.right, scaledRect.bottom, radius, this.e);
                    if (alpha > 0.01f) {
                        this.z6(canvas, scaledRect.left, scaledRect.top, scaledRect.right, scaledRect.bottom, radius, J4.C6(this.l, alpha));
                    }
                    canvas.save();
                    canvas.scale(hoverScale, hoverScale, cardRect57.centerX(), cardRect57.centerY());
                    if (!"$meta_brand".equals(card57[2])) {
                        this.M1(canvas, card57[2], cardRect57.left + 38.0f, cardRect57.top + 38.0f, 28.0f, this.f);
                    } else {
                        this.M1(canvas, "meta_filled_24", cardRect57.left + 38.0f, cardRect57.top + 38.0f, 28.0f, this.f);
                        this.f8(canvas, "Meta", cardRect57.left + 58.0f, cardRect57.top + 46.0f, 23.0f, this.f, this.A1, Paint.Align.LEFT, 120.0f);
                    }
                    String cardStatus57 = card57[0].equals("Wi-Fi") ? this.q8() ? this.r8() : "Off" : card57[0].equals("Storage") ? J4.F7() : card57[1];
                    Paint.Align align6 = Paint.Align.LEFT;
                    this.f8(canvas, card57[0], cardRect57.left + 22.0f, cardRect57.bottom - 48.0f, 23.5f, this.f, this.A1, align6, cardRect57.width() - 36.0f);
                    this.f8(canvas, cardStatus57, cardRect57.left + 22.0f, cardRect57.bottom - 20.0f, 16.5f, this.h, this.z1, align6, cardRect57.width() - 36.0f);
                    canvas.restore();
                    RectF cardHitRect57 = new RectF(cardRect57);
                    int pageIndex = Math.max(0, Math.min(settingsCards.length - 1, Integer.parseInt(card57[3])));
                    int subPage = Integer.parseInt(card57[4]);
                    if (cardHitRect57.intersect(scrollRect2)) {
                        this.i6(this.N3, hitId, cardHitRect57, new c2(this, pageIndex, subPage, 3));
                    }
                }
            }
            canvas.restore();
            float scrollRange57 = this.m2;
            if (scrollRange57 <= 0.0f) {
                return;
            }
            float thumbHeight57 = Math.max(54.0f, gridHeight57 * gridHeight57 / (gridHeight57 + scrollRange57));
            float thumbTop57 = o.a.p(this.l2, this.m2, gridHeight57 - thumbHeight57, 86.0f);
            this.z6(canvas, w - 20.0f, thumbTop57, w - 14.0f, thumbTop57 + thumbHeight57, 3.0f, 0x99FFFFFF);
            break;
        case 3: // D4.d APP_PAGE
            if (this.x4()) {
                return;
            }
            z4 app = this.S1;
            if (app == null) {
                return;
            }
            float appX = w / 2.0f;
            this.d1(canvas, new RectF(appX - 110.0f, 160.0f, appX + 110.0f, 380.0f), app.a, null, false);
            throw null; // as in the smali: the optimizer saw that this path always fails
        case 4: // D4.e SHARE
            this.I2(canvas, w, h);
            break;
        case 5: // D4.f PROFILE
            this.r2(canvas, w, h);
            break;
        case 6: // D4.g RESUME
            this.u2(canvas, w, h);
            break;
        case 7: // D4.h WELCOME
            this.g5.l(canvas, w, h);
            break;
        case 8: // D4.i FILES
            this.I1(canvas, w, h);
            break;
        case 9: // D4.j NOTIFS
            this.g2(canvas, w, h);
            break;
        case 10: // D4.k EXPLORE
            this.D1(canvas, w, h);
            break;
        case 11: // D4.l BROWSER
            this.m1(canvas, w, h);
            break;
        case 12: // D4.m GUARDIAN
            if (this.x4()) {
                return;
            }
            this.f8(canvas, this.C4() ? "Boundary" : "Guardian", 40.0f, 74.0f, 34.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
            float width = w - 80.0f;
            this.v8(canvas, "Your boundary shows up when you get close to the edge of your play area, so you can see your surroundings.", 40.0f, 124.0f, width, 23.0f, this.h, 32.0f);
            float guardianCardWidth = (width - 24.0f) / 2.0f;
            String[][] guardianCards = new String[][] {new String[] {"Roomscale", "roomscale_filled_24", "Draw a boundary and move around your space"}, new String[] {"Stationary", "stationary_filled_24", "Stay in one place, seated or standing"}};
            for (int g = 0; g < 2; g++) {
                float guardianLeft = o.a.l(guardianCardWidth, 24.0f, (float) g, 40.0f);
                RectF gdRect = new RectF(guardianLeft, 180.0f, guardianLeft + guardianCardWidth, 580.0f);
                this.w0(canvas, this.N3, o.a.f("gd:", g), gdRect, (float) (this.C4() ? 14 : 8) * 2.0f, this.e, this.l, new T2(1, this, g == 1));
                this.M1(canvas, guardianCards[g][1], gdRect.centerX(), 130.0f + gdRect.top, 130.0f, this.f);
                Paint.Align align5 = Paint.Align.CENTER;
                this.f8(canvas, guardianCards[g][0], gdRect.centerX(), 270.0f + gdRect.top, 36.0f, this.f, this.A1, align5, 0.0f);
                this.f8(canvas, guardianCards[g][2], gdRect.centerX(), 318.0f + gdRect.top, 22.0f, this.h, this.z1, align5, gdRect.width() - 40.0f);
            }
            this.C2(canvas, new String[] {"T|Passthrough|See your room through the headset cameras|$pt|0", "A|Guardian Settings|Boundary color, Space Sense and more|Open|guardian_settings"}, 40.0f, w - 40.0f, 604.0f);
            break;
        case 13: // D4.n PEOPLE
            this.i2(canvas, w, h);
            break;
        case 14: // D4.o STORE
            this.S2(canvas, w, h);
            break;
        case 15: // D4.p AVATAR
            if (!this.J7()) {
                this.r2(canvas, w, h);
                return;
            }
            this.j1(canvas, w, h);
            break;
        case 16: // D4.q PLUGIN
            this.m4 = this.N3;
            o.f plugin = this.l4;
            if (plugin == null) {
                this.f8(canvas, "No app is open", w / 2.0f, h / 2.0f, 28.0f, this.h, this.z1, Paint.Align.CENTER, 0.0f);
                return;
            }
            this.w1.setColor(this.d);
            canvas.drawRect(0.0f, 0.0f, w, 76.0f, this.w1);
            this.w1.setColor(this.k);
            canvas.drawRect(0.0f, 74.5f, w, 76.0f, this.w1);
            RectF backRect = new RectF(16.0f, 14.0f, 154.0f, 62.0f);
            this.w0(canvas, this.N3, "plg:back", backRect, 8.0f, this.e, this.l, new j3(this, plugin, 0));
            this.M1(canvas, "arrow_left_filled_24", backRect.left + 26.0f, backRect.centerY(), 24.0f, this.f);
            Paint.Align align3 = Paint.Align.LEFT;
            this.f8(canvas, "Back", backRect.left + 48.0f, backRect.centerY() + 7.0f, 20.0f, this.f, this.A1, align3, 0.0f);
            this.f8(canvas, plugin.a, backRect.right + 22.0f, 46.0f, 24.0f, this.f, this.A1, align3, w - 470.0f);
            RectF sysRect = new RectF(w - 260.0f, 14.0f, w - 18.0f, 62.0f);
            this.w0(canvas, this.N3, "plg:sys", sysRect, 8.0f, this.i, 0xFF3A82F6, new j3(this, plugin, 1));
            Paint.Align align4 = Paint.Align.CENTER;
            this.f8(canvas, "Full Screen", sysRect.centerX(), sysRect.centerY() + 7.0f, 19.0f, 0xFFF0F0F0, this.A1, align4, 0.0f);
            RectF surfaceRect = new RectF(0.0f, 76.0f, w, h);
            Bitmap bitmap = ((U1) plugin.d).a();
            if (bitmap != null) {
                Rect srcRect = new Rect(0, 0, Math.min(bitmap.getWidth(), ((U1) plugin.d).a), Math.min(bitmap.getHeight(), ((U1) plugin.d).b));
                canvas.drawBitmap(bitmap, srcRect, surfaceRect, this.x1);
                ((U1) plugin.d).e(bitmap);
            } else {
                this.w1.setColor(0xFF1A1C22);
                canvas.drawRect(surfaceRect, this.w1);
                this.f8(canvas, plugin.c, w / 2.0f, surfaceRect.centerY(), 24.0f, this.h, this.z1, align4, w - 80.0f);
            }
            this.i6(this.N3, "plg:surface", surfaceRect, null).m = true;
            break;
        case 17: // D4.r CONNECTIONS
            if (this.x4()) {
                // LEFT OUT: Steam (this.m2)
                return;
            }
            chipColor = this.a1.getInt("theme", 0) == 1 ? 0xFFC5CFD8 : 0xFF283842;
            float maxWidth = w - 44.0f;
            this.f8(canvas, "Discover people", 22.0f, 44.0f, 21.0f, this.f, this.A1, Paint.Align.LEFT, maxWidth);
            ArrayList suggestions = new ArrayList();
            T4 social = this.d1;
            if (social != null) {
                ArrayList allSuggestions = social.v();
                int suggestionCount = allSuggestions.size();
                int s = 0;
                while (s < suggestionCount) {
                    int sNext = s + 1;
                    R4 candidate = (R4) allSuggestions.get(s);
                    if (this.I7.contains(candidate.a)) {
                        s = sNext;
                        continue;
                    }
                    suggestions.add(candidate);
                    s = sNext;
                }
            }
            ArrayList friendRows = this.H0();
            float listBottom = h - 86.0f;
            RectF scrollRect3 = new RectF(0.0f, 64.0f, w, listBottom);
            this.i6(this.N3, "scroll", scrollRect3, null).j = true;
            int saveCount = o.a.c(this.i1[this.N3], canvas, scrollRect3);
            float listY = 68.0f - this.h2;
            float y;
            if (suggestions.isEmpty()) {
                y = listY;
            } else {
                y = listY;
                for (int d = 0; d < suggestions.size(); d++) {
                    R4 suggestion = (R4) suggestions.get(d);
                    if (y + 82.0f >= 64.0f && y <= listBottom) {
                        RectF dRect = new RectF(16.0f, y, w - 22.0f + 6.0f, y + 78.0f);
                        this.w0(canvas, this.N3, o.a.f("con:d:", d), dRect, 20.0f, 0x00000000, this.l, new Q2(this, suggestion, 1));
                        E4 suggestionRow = new E4();
                        suggestionRow.a = suggestion.a;
                        suggestionRow.b = suggestion.b;
                        suggestionRow.e = suggestion.b();
                        suggestionRow.h = suggestion.f;
                        this.p2(canvas, suggestionRow, dRect.left + 32.0f, dRect.centerY(), 24.0f);
                        Paint.Align align = Paint.Align.LEFT;
                        this.f8(canvas, suggestion.b, dRect.left + 68.0f, dRect.top + 24.0f, 19.0f, this.f, this.A1, align, dRect.width() - 166.0f);
                        this.f8(canvas, o.a.m("@", suggestion.b), dRect.left + 68.0f, 45.0f + dRect.top, 15.0f, this.h, this.z1, align, dRect.width() - 166.0f);
                        this.f8(canvas, "Suggested for you", dRect.left + 68.0f, dRect.top + 64.0f, 14.0f, this.h, this.z1, align, dRect.width() - 166.0f);
                        RectF xRect = new RectF(dRect.right - 90.0f, dRect.centerY() - 20.0f, dRect.right - 50.0f, dRect.centerY() + 20.0f);
                        this.w0(canvas, this.N3, o.a.f("con:x:", d), xRect, 20.0f, chipColor, this.l, new Q2(this, suggestion, 2));
                        this.M1(canvas, "close_filled_24", xRect.centerX(), xRect.centerY(), 18.0f, this.f);
                        RectF aRect = new RectF(dRect.right - 44.0f, dRect.centerY() - 20.0f, dRect.right - 4.0f, dRect.centerY() + 20.0f);
                        this.w0(canvas, this.N3, o.a.f("con:a:", d), aRect, 20.0f, suggestion.k ? this.i : chipColor, this.i, new Q2(this, suggestion, 3));
                        String icon = suggestion.k ? "check_alt_filled_24" : "friends_add_filled_24";
                        float addIconX = aRect.centerX();
                        this.M1(canvas, icon, addIconX, aRect.centerY(), 18.0f, suggestion.k ? 0xFFFFFFFF : this.f);
                    }
                    y = y + 84.0f;
                }
            }
            float f3;
            if (!friendRows.isEmpty()) {
                if (!suggestions.isEmpty()) {
                    f3 = y + 10.0f;
                    this.f8(canvas, "Friends", 22.0f, f3 + 20.0f, 18.5f, this.h, this.A1, Paint.Align.LEFT, maxWidth);
                    y = f3 + 34.0f;
                }
                for (int f = 0; f < friendRows.size(); f++) {
                    E4 friendRow = (E4) friendRows.get(f);
                    if (76.0f + y >= 64.0f && y <= listBottom) {
                        RectF fRect = new RectF(16.0f, y, w - 22.0f + 6.0f, 72.0f + y);
                        this.w0(canvas, this.N3, o.a.f("con:f:", f), fRect, 20.0f, 0x00000000, this.l, new i3(this, friendRow, 0));
                        this.p2(canvas, friendRow, fRect.left + 32.0f, fRect.centerY(), 23.0f);
                        Paint.Align align2 = Paint.Align.LEFT;
                        this.f8(canvas, friendRow.b, fRect.left + 68.0f, fRect.centerY() - 3.0f, 19.0f, this.f, this.A1, align2, fRect.width() - 124.0f);
                        String friendStatus = friendRow.d;
                        this.f8(canvas, friendStatus, fRect.left + 68.0f, fRect.centerY() + 20.0f, 15.0f, friendRow.e ? 0xFF4CD964 : this.h, this.z1, align2, fRect.width() - 124.0f);
                        RectF fcRect = new RectF(fRect.right - 44.0f, fRect.centerY() - 20.0f, fRect.right - 4.0f, fRect.centerY() + 20.0f);
                        this.w0(canvas, this.N3, o.a.f("con:fc:", f), fcRect, 20.0f, chipColor, this.i, new i3(this, friendRow, 1));
                        this.M1(canvas, "phone_filled_24", fcRect.centerX(), fcRect.centerY(), 18.0f, this.f);
                    }
                    y = y + 78.0f;
                }
            }
            if (suggestions.isEmpty() && friendRows.isEmpty()) {
                this.f8(canvas, "Add friends in People to connect, chat, and start VR calls.", w / 2.0f, (64.0f + listBottom) / 2.0f, 18.0f, this.h, this.z1, Paint.Align.CENTER, w - 64.0f);
            }
            canvas.restore();
            this.D0(this.N3, saveCount, scrollRect3);
            float contentMaxScroll = Math.max(0.0f, y + this.h2 - listBottom + 16.0f);
            this.i2 = contentMaxScroll;
            this.h2 = Math.max(0.0f, Math.min(this.h2, contentMaxScroll));
            float buttonTop = h - 68.0f;
            float buttonRight = w - 22.0f;
            float buttonBottom = buttonTop + 52.0f;
            RectF srchRect = new RectF(buttonRight - 52.0f, buttonTop, buttonRight, buttonBottom);
            this.w0(canvas, this.N3, "con:srch", srchRect, 26.0f, chipColor, this.l, new f3(this, 11));
            this.M1(canvas, "search_filled_24", srchRect.centerX(), srchRect.centerY(), 22.0f, this.f);
            RectF openPplRect = new RectF(22.0f, buttonTop, srchRect.left - 12.0f, buttonBottom);
            this.w0(canvas, this.N3, "con:openPpl", openPplRect, 26.0f, chipColor, this.l, new f3(this, 12));
            this.f8(canvas, "Open People app", openPplRect.centerX(), openPplRect.centerY() + 7.0f, 19.5f, this.f, this.A1, Paint.Align.CENTER, openPplRect.width() - 24.0f);
            break;
        case 18: // D4.s PC
            this.Y0().j(canvas, w, h);
            break;
        default:
            break;
    }
}

