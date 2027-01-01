// FRAGMENT
// "Invite to Game" pop-up of the chat: list of the installed games with an Invite button.
// Suggested name: drawInviteToGame
public final void s1(Canvas canvas, float width, float height) {
    i6(N3, "cgp:dismiss", new RectF(0.0f, 0.0f, width, height), new d4(this, 7));
    float cardLeft = (width - 620.0f) / 2.0f;
    float cardTop = (height - 540.0f) / 2.0f;
    float cardRight = cardLeft + 620.0f;
    float cardBottom = 540.0f + cardTop;
    z6(canvas, cardLeft, cardTop, cardRight, cardBottom, 20.0f, o);
    C5(canvas, new RectF(cardLeft, cardTop, cardRight, cardBottom), 20.0f, 0x2AFFFFFF, 1.5f);
    float titleX = cardLeft + 28.0f;
    f8(canvas, "Invite to Game", titleX, cardTop + 48.0f, 25.0f, f, A1, Paint.Align.LEFT, 530.0f);
    f8(canvas, "Your friend must also have the game installed to join.", titleX, cardTop + 76.0f, 17.0f, h, z1, Paint.Align.LEFT, 530.0f);
    RectF closeRect = new RectF(cardRight - 58.0f, cardTop + 14.0f, cardRight - 14.0f, 58.0f + cardTop);
    w0(canvas, N3, "cgp:close", closeRect, 22.0f, 0, l, new d4(this, 7));
    M1(canvas, "close_filled_24", closeRect.centerX(), closeRect.centerY(), 22.0f, h);
    ArrayList games = new ArrayList();
    Iterator iterator = Z0.l.iterator();
    while (iterator.hasNext()) {
        s app = (s) iterator.next();
        if (!app.h && !V3(app) && N7(app) < 0 && o4(app)) {
            games.add(app);
        }
    }
    Collections.sort(games, new B3(W3(), 2));
    float listTop = cardTop + 96.0f;
    float listBottom = cardBottom - 20.0f;
    RectF scrollRect = new RectF(cardLeft + 16.0f, listTop, cardRight - 16.0f, listBottom);
    i6(N3, "cgp:scroll", scrollRect, null).j = true;
    float maxScroll = Math.max(0.0f, (float) games.size() * 74.0f - scrollRect.height());
    p7 = maxScroll;
    o7 = Math.max(0.0f, Math.min(o7, maxScroll));
    if (games.isEmpty()) {
        f8(canvas, "No installed games found", cardLeft + 310.0f, cardTop + 270.0f, 20.0f, h, z1, Paint.Align.CENTER, 560.0f);
    } else {
        canvas.save();
        canvas.clipRect(scrollRect);
        for (int index = 0; index < games.size(); index++) {
            s game = (s) games.get(index);
            float rowTop = (float) index * 74.0f + listTop - o7;
            float rowBottom = 64.0f + rowTop;
            if (!(rowBottom < listTop) && !(rowTop > listBottom)) {
                RectF rowRect = new RectF(scrollRect.left + 4.0f, rowTop, scrollRect.right - 4.0f, rowBottom);
                z6(canvas, rowRect.left, rowRect.top, rowRect.right, rowRect.bottom, 12.0f, e);
                float rowLeft = rowRect.left;
                RectF iconRect = new RectF(12.0f + rowLeft, rowRect.top + 8.0f, rowLeft + 60.0f, rowRect.bottom - 8.0f);
                f0(canvas, iconRect, game, 12.0f, false);
                f8(canvas, game.b, iconRect.right + 16.0f, 7.0f + rowRect.centerY(), 20.0f, f, A1, Paint.Align.LEFT, rowRect.width() - 220.0f);
                float rowRight = rowRect.right;
                RectF invRect = new RectF(rowRight - 132.0f, rowRect.top + 10.0f, rowRight - 10.0f, rowRect.bottom - 10.0f);
                if (invRect.top >= listTop - 10.0f && invRect.bottom <= 10.0f + listBottom) {
                    R7(canvas, a.f("cgp:inv:", index), invRect, "Invite", true, new o3(this, game, 19));
                }
            }
        }
        canvas.restore();
        float scrollRange = p7;
        if (scrollRange > 0.0f) {
            float barLeft = cardRight - 22.0f;
            float viewHeight = listBottom - listTop;
            float thumbHeight = Math.max(44.0f, viewHeight * viewHeight / (scrollRange + viewHeight));
            float thumbTop = a.p(o7, p7, viewHeight - thumbHeight, listTop);
            z6(canvas, barLeft, thumbTop, 6.0f + barLeft, thumbTop + thumbHeight, 3.0f, 0x88FFFFFF);
        }
    }
}
