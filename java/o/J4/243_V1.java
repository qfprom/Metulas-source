// FRAGMENT
// Library overlays of v57: app menu (a3), combined "Filter by / Sort by" card (a2 == 2) and the app dialog (N1).
// Suggested name: drawLibraryFilterCard
public final void V1(Canvas canvas, float width, float height, RectF button) {
    if (u2 != null) {
        a3(canvas, width, height);
    }
    if (a2 == 2) {
        i6(N3, "dd:dismiss", new RectF(0.0f, 0.0f, width, height), new I3(this, 4));
        float cardRight = button.right;
        float cardTop = button.bottom + 12.0f;
        RectF cardRect = new RectF(cardRight - 390.0f, cardTop, cardRight, (float) 494 + cardTop);
        float remaining = 1.0f - p2;
        float eased = 1.0f - remaining * remaining * remaining;
        canvas.saveLayerAlpha(cardRect.left - 8.0f, cardRect.top - 8.0f, cardRect.right + 8.0f, cardRect.bottom + 16.0f, Math.round(255.0f * eased));
        canvas.translate(0.0f, (1.0f - eased) * -10.0f);
        z6(canvas, cardRect.left, cardRect.top, cardRect.right, cardRect.bottom, 20.0f, o);
        C5(canvas, cardRect, 20.0f, k, 1.5f);
        float titleTop = cardRect.top + 18.0f;
        f8(canvas, "Filter by", cardRect.left + 24.0f, titleTop + 26.0f, 20.0f, h, A1, Paint.Align.LEFT, 0.0f);
        float rowY = titleTop + 40.0f;
        for (int index = 0; index < 5; index++) {
            RectF optRect = new RectF(cardRect.left + 12.0f, rowY, cardRect.right - 12.0f, rowY + 54.0f);
            boolean filterSelected = Y1 == index;
            w0(canvas, N3, a.f("opt:2:", index), optRect, 24.0f, filterSelected ? i : 0, l, new b4(this, index, 4));
            f8(canvas, (index == 1 ? "Meta Quest apps" : W9[index]) + " (" + M0(index) + ")", optRect.left + 18.0f, optRect.centerY() + 8.0f, 22.0f, filterSelected ? -1 : f, filterSelected ? A1 : z1, Paint.Align.LEFT, optRect.width() - 32.0f);
            rowY += 58.0f;
        }
        Paint paint = w1;
        paint.setColor(k);
        canvas.drawRect(cardRect.left + 20.0f, rowY + 6.0f, cardRect.right - 20.0f, rowY + 7.5f, paint);
        rowY += 18.0f;
        f8(canvas, "Sort by", cardRect.left + 24.0f, rowY + 26.0f, 20.0f, h, A1, Paint.Align.LEFT, 0.0f);
        rowY += 40.0f;
        float sortWidth = (cardRect.width() - 36.0f) / 2.0f;
        for (int sortIndex = 0; sortIndex < 2; sortIndex++) {
            float sortLeft = a.l(sortWidth, 12.0f, (float) sortIndex, cardRect.left + 12.0f);
            RectF sortRect = new RectF(sortLeft, rowY, sortLeft + sortWidth, rowY + 54.0f);
            boolean sortSelected = Z1 == sortIndex;
            w0(canvas, N3, a.f("opt:1:", sortIndex), sortRect, 27.0f, sortSelected ? i : e, l, new b4(this, sortIndex, 5));
            f8(canvas, X9[sortIndex], sortRect.centerX(), sortRect.centerY() + 8.0f, 21.0f, sortSelected ? -1 : f, A1, Paint.Align.CENTER, 0.0f);
        }
        canvas.restore();
    }
    if (w6 != null) {
        N1(canvas, width, height);
    }
}
