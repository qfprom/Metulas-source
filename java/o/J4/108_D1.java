// FRAGMENT
// Draws the home / Explore page: first v1 home (menu_ver 3), then v57 Horizon Feed (1), then v44 and v50 Explore (0, 7).
// Suggested name: drawExplore. Class, not J4 field: o.a.
public final void D1(Canvas canvas, float width, float height) {
    if (this.x4()) {
        // LEFT OUT: Steam
        return;
    }
    if (this.u4()) {
        // LEFT OUT: Rift
        return;
    }
    if (this.q4()) {
        // LEFT OUT: Home 1.0
        return;
    }
    if (this.z4()) {
        this.r0(canvas, 70.0f, 56.0f, 28.0f);
        this.i6(this.N3, "v1h:prof", new RectF(42.0f, 26.0f, 402.0f, 88.0f), new x3(this, 9));
        this.f8(canvas, "Welcome back, ".concat(this.b1()), 114.0f, 65.0f, 24.0f, 0xFFEAECEF, this.z1, Paint.Align.LEFT, width - 260.0f);
        RectF settingsRect = new RectF(width - 86.0f, 28.0f, width - 34.0f, 80.0f);
        this.w0(canvas, this.N3, "v1h:set", settingsRect, 26.0f, 0, 0x26FFFFFF, new V3(this, 1));
        this.M1(canvas, "settings_filled_24", settingsRect.centerX(), settingsRect.centerY(), 28.0f, 0xFFC8CACF);
        float contentB = height - 14.0f;
        RectF clip = new RectF(0.0f, 104.0f, width, contentB);
        this.i6(this.N3, "scroll", clip, null).j = true;
        int firstHit = a.c(this.i1[this.N3], canvas, clip);
        float y = 110.0f - this.h2;
        this.f8(canvas, "Continue Playing", 42.0f, y + 26.0f, 26.0f, 0xFFF2F2F2, this.z1, Paint.Align.LEFT, 480.0f);
        float continueT = y + 44.0f;
        ArrayList continueApps = new ArrayList();
        ArrayList history = this.W3();
        int historyCount = history.size();
        for (int h = 0; h < historyCount; h++) {
            s recentApp = this.D3((String) history.get(h));
            if (recentApp != null && !recentApp.h && !continueApps.contains(recentApp)) {
                continueApps.add(recentApp);
            }
        }
        Iterator fillIt = this.Z0.l.iterator();
        while (fillIt.hasNext()) {
            s fillApp = (s) fillIt.next();
            if (!fillApp.h && !continueApps.contains(fillApp) && continueApps.size() < 7) {
                continueApps.add(fillApp);
            }
        }
        int continueCount = Math.min(7, continueApps.size());
        float innerR = width - 84.0f;
        float continueSize = (innerR - 108.0f) / 7.0f;
        for (int c = 0; c < continueCount; c++) {
            s continueApp = (s) continueApps.get(c);
            float continueL = a.l(continueSize, 18.0f, (float) c, 42.0f);
            RectF continueRect = new RectF(continueL, continueT, continueL + continueSize, continueT + continueSize);
            this.f0(canvas, continueRect, continueApp, 10.0f, false);
            if (this.a4("v1h:cp:" + c)) {
                this.C5(canvas, continueRect, 10.0f, 0xEEFFFFFF, 3.0f);
            }
            this.i6(this.N3, a.f("v1h:cp:", c), continueRect, new o3(this, continueApp, 15));
        }
        float newT = continueSize + 44.0f + continueT;
        this.f8(canvas, "New In Your Library", 42.0f, newT + 26.0f, 26.0f, 0xFFF2F2F2, this.z1, Paint.Align.LEFT, 480.0f);
        float newCardsT = newT + 44.0f;
        float cardW = (innerR - 48.0f) / 3.0f;
        float artH = cardW * 0.56f;
        float cardH = artH + 112.0f;
        ArrayList installed = new ArrayList();
        Iterator installedIt = this.Z0.l.iterator();
        while (installedIt.hasNext()) {
            s installedApp = (s) installedIt.next();
            if (!installedApp.h && installed.size() < 6) {
                installed.add(installedApp);
            }
        }
        for (int n = 0; n < Math.min(3, installed.size()); n++) {
            s newApp = (s) installed.get(n);
            float cardL = a.l(cardW, 24.0f, (float) n, 42.0f);
            RectF cardRect = new RectF(cardL, newCardsT, cardL + cardW, newCardsT + cardH);
            this.z6(canvas, cardRect.left, cardRect.top, cardRect.right, cardRect.bottom, 10.0f, 0xFF2D2E33);
            float cardT = cardRect.top;
            RectF artRect = new RectF(cardRect.left, cardT, cardRect.right, cardT + artH);
            this.f0(canvas, artRect, newApp, 10.0f, false);
            this.w1.setColor(0xFF2D2E33);
            float artB = artRect.bottom;
            canvas.drawRect(cardRect.left, artB - 10.0f, cardRect.right, artB + 4.0f, this.w1);
            this.f8(canvas, newApp.b, cardRect.left + 18.0f, artRect.bottom + 34.0f, 22.0f, 0xFFF2F2F2, this.A1, Paint.Align.LEFT, cardW - 36.0f);
            this.f8(canvas, "App \u00b7 Oculus Quest", cardRect.left + 18.0f, artRect.bottom + 62.0f, 17.0f, 0xFF9EA0A6, this.z1, Paint.Align.LEFT, cardW - 120.0f);
            this.f8(canvas, "Ready to launch", cardRect.left + 18.0f, artRect.bottom + 90.0f, 16.0f, 0xFF8A8C92, this.z1, Paint.Align.LEFT, cardW - 130.0f);
            this.f8(canvas, "Installed", cardRect.right - 18.0f, artRect.bottom + 90.0f, 18.0f, 0xFFEAECEF, this.A1, Paint.Align.RIGHT, 110.0f);
            if (this.a4("v1h:new:" + n)) {
                this.C5(canvas, cardRect, 10.0f, 0xEEFFFFFF, 3.0f);
            }
            this.i6(this.N3, a.f("v1h:new:", n), cardRect, new o3(this, newApp, 15));
        }
        float originalsT = cardH + 44.0f + newCardsT;
        this.f8(canvas, "Oculus Originals", 42.0f, originalsT + 26.0f, 26.0f, 0xFFF2F2F2, this.z1, Paint.Align.LEFT, 480.0f);
        float originalsCardsT = originalsT + 44.0f;
        for (int g = 3; g < Math.min(6, installed.size()); g++) {
            s originalApp = (s) installed.get(g);
            float originalL = a.l(cardW, 24.0f, (float) (g - 3), 42.0f);
            RectF originalRect = new RectF(originalL, originalsCardsT, originalL + cardW, originalsCardsT + artH);
            this.f0(canvas, originalRect, originalApp, 10.0f, false);
            if (this.a4("v1h:orig:" + g)) {
                this.C5(canvas, originalRect, 10.0f, 0xEEFFFFFF, 3.0f);
            }
            this.i6(this.N3, a.f("v1h:orig:", g), originalRect, new o3(this, originalApp, 15));
        }
        canvas.restore();
        this.D0(this.N3, firstHit, clip);
        float maxScroll = Math.max(0.0f, artH + 28.0f + originalsCardsT + this.h2 - contentB + 12.0f);
        this.i2 = maxScroll;
        this.h2 = Math.max(0.0f, Math.min(this.h2, maxScroll));
        float scrollMax = this.i2;
        if (!(scrollMax > 1.0f)) {
            return;
        }
        float viewH = contentB - 104.0f;
        float thumbH = Math.max(56.0f, viewH / (scrollMax + viewH) * viewH);
        float thumbY = a.p(this.h2, this.i2, viewH - thumbH, 104.0f);
        this.z6(canvas, width - 14.0f, thumbY, width - 8.0f, thumbY + thumbH, 3.0f, 0xAAFFFFFF);
        return;
    }
    if (this.C4()) {
        boolean light = this.a1.getInt("theme", 0) == 1;
        RectF feedClip = new RectF(0.0f, 0.0f, width, height);
        this.i6(this.N3, "scroll", feedClip, null).j = true;
        int feedFirstHit = a.c(this.i1[this.N3], canvas, feedClip);
        float feedY = 20.0f - this.h2;
        ArrayList feedRecent = this.e6(14);
        ArrayList feedApps = new ArrayList();
        int feedRecentCount = feedRecent.size();
        for (int fr = 0; fr < feedRecentCount; fr++) {
            s feedRecentApp = (s) feedRecent.get(fr);
            if (!feedRecentApp.g) {
                feedApps.add(feedRecentApp);
            }
        }
        Iterator feedIt = this.Z0.l.iterator();
        while (feedIt.hasNext()) {
            s feedApp = (s) feedIt.next();
            if (!feedApp.g && !feedApps.contains(feedApp)) {
                feedApps.add(feedApp);
            }
        }
        float feedW = width - 220.0f;
        RectF postRect = new RectF(110.0f, feedY, 110.0f + feedW, feedY + 446.0f + 128.0f);
        this.z6(canvas, postRect.left, postRect.top, postRect.right, postRect.bottom, 20.0f, light ? 0xFFC7D1DA : 0xFF22323C);
        String heroText;
        float heroTextX;
        float heroTextY;
        float heroTextSize;
        Typeface heroFace;
        Paint.Align heroAlign;
        if (feedApps.isEmpty()) {
            this.Q3(canvas, postRect, 20.0f, 2);
            heroText = "Horizon Feed";
            heroTextX = postRect.left + 28.0f;
            heroTextY = postRect.bottom - 44.0f;
            heroTextSize = 30.0f;
            heroFace = this.A1;
            heroAlign = Paint.Align.LEFT;
        } else {
            int heroCount = Math.min(5, feedApps.size());
            s heroApp = (s) feedApps.get(this.V6 % heroCount);
            float postT = postRect.top;
            RectF heroRect = new RectF(postRect.left, postT, postRect.right, postT + 446.0f);
            Path heroPath = a.d(canvas);
            heroPath.addRoundRect(heroRect, new float[]{20.0f, 20.0f, 20.0f, 20.0f, 0.0f, 0.0f, 0.0f, 0.0f}, Path.Direction.CW);
            canvas.clipPath(heroPath);
            this.f0(canvas, heroRect, heroApp, 0.0f, true);
            canvas.restore();
            this.i6(this.N3, "ex:hero", new RectF(heroRect), new o3(this, heroApp, 15));
            float heroR = heroRect.right;
            float heroT = heroRect.top;
            RectF heroNextRect = new RectF(heroR - 64.0f, heroT + 16.0f, heroR - 16.0f, heroT + 60.0f);
            this.w0(canvas, this.N3, "ex:heroNext", heroNextRect, 22.0f, 0x55000000, 0x99000000, new R2(this, heroCount, 21));
            this.M1(canvas, "more_horizontal_filled_16", heroNextRect.centerX(), heroNextRect.centerY(), 22.0f, -1);
            float heroB = heroRect.bottom;
            float postL = postRect.left;
            RectF iconRect = new RectF(postL + 26.0f, heroB + 22.0f, postL + 84.0f, heroB + 80.0f);
            this.g0(canvas, iconRect, heroApp, 20.0f, false, 1.0f);
            float heroTextW = feedW - 316.0f;
            this.f8(canvas, heroApp.b, iconRect.right + 18.0f, heroB + 48.0f, 24.0f, this.f, this.A1, Paint.Align.LEFT, heroTextW);
            this.f8(canvas, "Destination in Meta Quest", iconRect.right + 18.0f, heroB + 76.0f, 16.5f, this.h, this.z1, Paint.Align.LEFT, heroTextW);
            this.M1(canvas, "friends_filled_24", postRect.left + 36.0f, heroB + 104.0f, 17.0f, this.h);
            String lastPlayed = this.k6(heroApp.a);
            this.f8(canvas, lastPlayed.isEmpty() ? "Installed on Headset" : "Last played ".concat(lastPlayed), 54.0f + postRect.left, heroB + 110.0f, 15.5f, this.h, this.z1, Paint.Align.LEFT, feedW - 280.0f);
            float postR = postRect.right;
            RectF goRect = new RectF(postR - 204.0f, heroB + 38.0f, postR - 26.0f, heroB + 90.0f);
            this.w0(canvas, this.N3, "ex:go", goRect, 26.0f, this.i, 0xFF1A78EC, new o3(this, heroApp, 15));
            this.M1(canvas, "horizon_filled_24", goRect.centerX() - 22.0f, goRect.centerY(), 22.0f, -1);
            heroText = "Go";
            heroTextX = goRect.centerX() + 14.0f;
            heroTextY = goRect.centerY() + 7.0f;
            heroTextSize = 20.0f;
            heroFace = this.A1;
            heroAlign = Paint.Align.CENTER;
        }
        this.f8(canvas, heroText, heroTextX, heroTextY, heroTextSize, -1, heroFace, heroAlign, 0.0f);
        float popularT = postRect.bottom + 38.0f;
        this.f8(canvas, "Popular now", 110.0f, popularT + 26.0f, 25.0f, this.f, this.A1, Paint.Align.LEFT, feedW);
        float popularTextY = popularT + 46.0f;
        float popularW = (feedW - 20.0f) / 2.0f;
        float popularH = 9.0f * popularW / 16.0f;
        int popularSkip = feedApps.size() <= 2 ? 0 : 1;
        int popularCount = Math.min(8, Math.max(0, feedApps.size() - popularSkip));
        float popularY = feedApps.isEmpty() ? this.v8(canvas, "Games you install on this headset show up here.", 110.0f, popularTextY + 30.0f, feedW, 20.0f, this.h, 28.0f) : popularTextY;
        for (int pi = 0; pi < popularCount; pi++) {
            s popularApp = (s) feedApps.get(popularSkip + pi);
            float popularL = a.l(popularW, 20.0f, (float) (pi % 2), 110.0f);
            float popularTop = a.l(popularH, 20.0f, (float) (pi / 2), popularY);
            RectF popularRect = new RectF(popularL, popularTop, popularL + popularW, popularTop + popularH);
            String popularId = a.m("exsug:", popularApp.a);
            this.g0(canvas, popularRect, popularApp, 28.0f, true, 1.0f);
            Path popularPath = a.d(canvas);
            popularPath.addRoundRect(popularRect, 28.0f, 28.0f, Path.Direction.CW);
            canvas.clipPath(popularPath);
            this.w1.setColor(-1);
            float shadeB = popularRect.bottom;
            this.w1.setShader(new LinearGradient(0.0f, shadeB - 90.0f, 0.0f, shadeB, 0, 0xD80A1218, Shader.TileMode.CLAMP));
            float popularB = popularRect.bottom;
            canvas.drawRect(popularRect.left, popularB - 90.0f, popularRect.right, popularB, this.w1);
            this.w1.setShader(null);
            canvas.restore();
            this.M1(canvas, "more_horizontal_filled_16", popularRect.right - 28.0f, popularRect.top + 24.0f, 20.0f, 0xDDFFFFFF);
            this.f8(canvas, popularApp.b, popularRect.left + 18.0f, popularRect.bottom - 20.0f, 21.0f, -1, this.A1, Paint.Align.LEFT, popularW - 36.0f);
            if (this.a4(popularId)) {
                this.z6(canvas, popularRect.left, popularRect.top, popularRect.right, popularRect.bottom, 28.0f, 0x1EFFFFFF);
                this.C5(canvas, popularRect, 28.0f, 0x80FFFFFF, 2.4f);
            }
            this.i6(this.N3, popularId, new RectF(popularRect), new o3(this, popularApp, 15));
        }
        canvas.restore();
        this.D0(this.N3, feedFirstHit, feedClip);
        float feedMaxScroll = Math.max(0.0f, (popularH + 20.0f) * (float) Math.max(1, (popularCount + 1) / 2) + 20.0f + popularY + this.h2 - height + 20.0f);
        this.i2 = feedMaxScroll;
        this.h2 = Math.max(0.0f, Math.min(this.h2, feedMaxScroll));
        return;
    }
    float searchL = (width - 540.0f) / 2.0f;
    RectF searchRect = new RectF(searchL, 22.0f, 540.0f + searchL, 76.0f);
    this.w0(canvas, this.N3, "ex:search", searchRect, 27.0f, this.e, this.l, new c3(this, 10));
    this.M1(canvas, "search_filled_24", searchRect.left + 28.0f, searchRect.centerY(), 26.0f, this.h);
    this.f8(canvas, this.W6 ? "Listening\u2026" : "Search apps, people and more", searchRect.left + 56.0f, searchRect.centerY() + 8.0f, 22.0f, this.W6 ? this.j : this.h, this.z1, Paint.Align.LEFT, 424.0f);
    float searchR = searchRect.right;
    RectF voiceRect = new RectF(searchR - 52.0f, searchRect.top + 3.0f, searchR - 4.0f, searchRect.bottom - 3.0f);
    this.w0(canvas, this.N3, "ex:voice", voiceRect, 24.0f, this.W6 ? this.i : 0, this.l, new q3(this, 0));
    this.M1(canvas, "microphone_on_filled_24", voiceRect.centerX(), voiceRect.centerY(), 24.0f, this.W6 ? 0xFFF0F0F0 : this.f);
    RectF libraryRect = new RectF(width - 84.0f, 22.0f, width - 30.0f, 76.0f);
    this.w0(canvas, this.N3, "ex:toLib", libraryRect, 16.0f, 0, this.l, new f3(this, 7));
    this.M1(canvas, "apps_filled_48", libraryRect.centerX(), libraryRect.centerY(), 28.0f, this.f);
    RectF savedRect = new RectF(width - 144.0f, 22.0f, width - 90.0f, 76.0f);
    this.w0(canvas, this.N3, "ex:toSav", savedRect, 16.0f, 0, this.l, new q3(this, 1));
    this.M1(canvas, "star_full_filled_24", savedRect.centerX(), savedRect.centerY(), 26.0f, this.f);
    float exploreB = height - 8.0f;
    RectF exploreClip = new RectF(0.0f, 94.0f, width, exploreB);
    this.i6(this.N3, "scroll", exploreClip, null).j = true;
    int exploreFirstHit = a.c(this.i1[this.N3], canvas, exploreClip);
    float exploreY = 98.0f - this.h2;
    ArrayList recent = this.e6(12);
    ArrayList exploreApps = new ArrayList();
    int recentCount = recent.size();
    for (int ri = 0; ri < recentCount; ri++) {
        s recentItem = (s) recent.get(ri);
        if (!recentItem.g) {
            exploreApps.add(recentItem);
        }
    }
    Iterator exploreIt = this.Z0.l.iterator();
    while (exploreIt.hasNext()) {
        s exploreItem = (s) exploreIt.next();
        if (!exploreItem.g && !exploreApps.contains(exploreItem)) {
            exploreApps.add(exploreItem);
        }
    }
    float columnW = (width - 72.0f - 40.0f) / 3.0f;
    float heroCardR = 36.0f + columnW;
    float columnsB = exploreY + 420.0f;
    RectF heroCard = new RectF(36.0f, exploreY, heroCardR, columnsB);
    if (exploreApps.isEmpty()) {
        this.Q3(canvas, heroCard, 16.0f, 2);
        this.f8(canvas, "Explore", heroCard.left + 24.0f, heroCard.bottom - 44.0f, 30.0f, -1, this.A1, Paint.Align.LEFT, 0.0f);
    } else {
        int slideCount = Math.min(4, exploreApps.size());
        s slideApp = (s) exploreApps.get(this.V6 % slideCount);
        this.f0(canvas, heroCard, slideApp, 16.0f, true);
        Path slidePath = a.d(canvas);
        slidePath.addRoundRect(heroCard, 16.0f, 16.0f, Path.Direction.CW);
        canvas.clipPath(slidePath);
        this.w1.setColor(-1);
        float slideB = heroCard.bottom;
        this.w1.setShader(new LinearGradient(0.0f, slideB - 170.0f, 0.0f, slideB, 0, 0xE6000000, Shader.TileMode.CLAMP));
        float slideBottom = heroCard.bottom;
        canvas.drawRect(heroCard.left, slideBottom - 170.0f, heroCard.right, slideBottom, this.w1);
        this.w1.setShader(null);
        canvas.restore();
        this.f8(canvas, slideApp.b, heroCard.left + 24.0f, heroCard.bottom - 66.0f, 28.0f, -1, this.A1, Paint.Align.LEFT, heroCard.width() - 48.0f);
        this.f8(canvas, "View Details", heroCard.left + 24.0f, heroCard.bottom - 34.0f, 20.0f, this.j, this.A1, Paint.Align.LEFT, 0.0f);
        for (int dot = 0; dot < slideCount; dot++) {
            float dotX = ((float) dot - (float) (slideCount - 1) / 2.0f) * 18.0f + heroCard.centerX();
            this.w1.setColor(dot == this.V6 % slideCount ? -1 : 0x66FFFFFF);
            canvas.drawCircle(dotX, heroCard.bottom - 14.0f, 4.5f, this.w1);
        }
        if (this.a4("ex:hero")) {
            this.C5(canvas, heroCard, 16.0f, this.j, 4.0f);
        }
        this.i6(this.N3, "ex:hero", new RectF(heroCard), new o3(this, slideApp, 15));
        float slideR = heroCard.right;
        float slideNextB = heroCard.bottom;
        this.i6(this.N3, "ex:heroNext", new RectF(slideR - 80.0f, slideNextB - 52.0f, slideR, slideNextB), new R2(this, slideCount, 13));
    }
    RectF peopleCard = new RectF(heroCardR + 20.0f, exploreY, a.a(columnW, 2.0f, 36.0f, 20.0f), columnsB);
    this.z6(canvas, peopleCard.left, peopleCard.top, peopleCard.right, peopleCard.bottom, 16.0f, this.e);
    Path peoplePath = a.d(canvas);
    peoplePath.addRoundRect(peopleCard, 16.0f, 16.0f, Path.Direction.CW);
    canvas.clipPath(peoplePath);
    this.w1.setColor(0x22000000);
    float peopleT = peopleCard.top;
    canvas.drawRect(peopleCard.left, peopleT, peopleCard.right, peopleT + 64.0f, this.w1);
    canvas.restore();
    this.M1(canvas, "friends_filled_24", peopleCard.left + 32.0f, peopleCard.top + 32.0f, 26.0f, this.f);
    this.f8(canvas, "People", peopleCard.left + 58.0f, peopleCard.top + 41.0f, 24.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
    ArrayList friends = this.H0();
    for (int f = 0; f < Math.min(3, friends.size()); f++) {
        E4 friend = (E4) friends.get(f);
        float friendT = peopleCard.top + 82.0f + (float) (f * 106);
        RectF friendRect = new RectF(peopleCard.left + 12.0f, friendT, peopleCard.right - 12.0f, friendT + 94.0f);
        this.w0(canvas, this.N3, a.f("ex:ppl:", f), friendRect, 12.0f, 0, this.l, new q3(this, 2));
        this.p2(canvas, friend, friendRect.left + 44.0f, friendRect.centerY(), 32.0f);
        this.f8(canvas, friend.b, friendRect.left + 92.0f, friendRect.centerY() - 4.0f, 23.0f, this.f, this.A1, Paint.Align.LEFT, friendRect.width() - 108.0f);
        this.f8(canvas, friend.d, friendRect.left + 92.0f, friendRect.centerY() + 24.0f, 19.0f, friend.e ? 0xFF6BE467 : this.h, this.z1, Paint.Align.LEFT, friendRect.width() - 108.0f);
    }
    if (friends.isEmpty()) {
        this.f8(canvas, "Open People to add friends", peopleCard.centerX(), peopleCard.centerY() + 20.0f, 21.0f, this.h, this.z1, Paint.Align.CENTER, peopleCard.width() - 40.0f);
        this.i6(this.N3, "ex:pplEmpty", new RectF(peopleCard), new f3(this, 12));
    }
    float columnStep = columnW + 20.0f;
    RectF savedCard = new RectF(columnStep * 2.0f + 36.0f, exploreY, width - 36.0f, columnsB);
    this.z6(canvas, savedCard.left, savedCard.top, savedCard.right, savedCard.bottom, 16.0f, this.e);
    Path savedPath = a.d(canvas);
    savedPath.addRoundRect(savedCard, 16.0f, 16.0f, Path.Direction.CW);
    canvas.clipPath(savedPath);
    this.w1.setColor(0x22000000);
    float savedT = savedCard.top;
    canvas.drawRect(savedCard.left, savedT, savedCard.right, savedT + 64.0f, this.w1);
    canvas.restore();
    this.M1(canvas, "star_full_filled_24", savedCard.left + 32.0f, savedCard.top + 32.0f, 26.0f, this.f);
    this.f8(canvas, "Saved", savedCard.left + 58.0f, savedCard.top + 41.0f, 24.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
    for (int sv = 0; sv < Math.min(3, recent.size()); sv++) {
        s savedApp = (s) recent.get(sv);
        float savedRowT = savedCard.top + 82.0f + (float) (sv * 106);
        RectF savedRowRect = new RectF(savedCard.left + 12.0f, savedRowT, savedCard.right - 12.0f, savedRowT + 94.0f);
        this.w0(canvas, this.N3, a.f("ex:sav:", sv), savedRowRect, 12.0f, 0, this.l, new o3(this, savedApp, 15));
        this.f0(canvas, new RectF(savedRowRect.left + 12.0f, savedRowRect.centerY() - 32.0f, savedRowRect.left + 76.0f, savedRowRect.centerY() + 32.0f), savedApp, 12.0f, false);
        this.f8(canvas, savedApp.b, savedRowRect.left + 92.0f, savedRowRect.centerY() - 4.0f, 22.0f, this.f, this.A1, Paint.Align.LEFT, savedRowRect.width() - 108.0f);
        this.f8(canvas, this.k6(savedApp.a), savedRowRect.left + 92.0f, savedRowRect.centerY() + 24.0f, 18.0f, this.h, this.z1, Paint.Align.LEFT, savedRowRect.width() - 108.0f);
    }
    float suggestedT = exploreY + 454.0f;
    this.f8(canvas, "Suggested For You", 36.0f, suggestedT + 26.0f, 28.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
    float suggestedCardsT = suggestedT + 48.0f;
    float suggestedH = columnW * 9.0f / 16.0f;
    int suggestedSkip = exploreApps.size() <= 3 ? 0 : 1;
    for (int sg = 0; sg < Math.min(6, Math.max(0, exploreApps.size() - suggestedSkip)); sg++) {
        s suggestedApp = (s) exploreApps.get(suggestedSkip + sg);
        float suggestedL = (float) (sg % 3) * columnStep + 36.0f;
        float suggestedTop = a.l(suggestedH, 20.0f, (float) (sg / 3), suggestedCardsT);
        RectF suggestedRect = new RectF(suggestedL, suggestedTop, suggestedL + columnW, suggestedTop + suggestedH);
        String suggestedId = a.m("exsug:", suggestedApp.a);
        this.g0(canvas, suggestedRect, suggestedApp, 16.0f, true, 1.0f);
        if (this.a4(suggestedId)) {
            this.C5(canvas, suggestedRect, 16.0f, this.j, 4.0f);
        }
        this.i6(this.N3, suggestedId, new RectF(suggestedRect), new o3(this, suggestedApp, 15));
    }
    float contentEnd = (suggestedH + 20.0f) * (float) Math.max(1, (Math.min(6, Math.max(0, exploreApps.size() - suggestedSkip)) + 2) / 3) + 16.0f + suggestedCardsT;
    canvas.restore();
    this.D0(this.N3, exploreFirstHit, exploreClip);
    float exploreMaxScroll = Math.max(0.0f, contentEnd + this.h2 - exploreB + 16.0f);
    this.i2 = exploreMaxScroll;
    this.h2 = Math.min(this.h2, exploreMaxScroll);
}
