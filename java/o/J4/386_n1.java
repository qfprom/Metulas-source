// FRAGMENT
// Draws the small menu for a long-pressed picture in the browser: download, or open in a new tab.
// Suggested name: drawBrowserImageMenu
public final void n1(Canvas canvas, float width, float height, f0 browser) {
    String imageUrl = this.C3;
    if (imageUrl != null) {
        boolean isV57 = this.C4();
        float cardRadius = (float) (isV57 ? 16 : 4) * 2.0f;
        float rowRadius = (float) (isV57 ? 10 : 3) * 2.0f;
        this.i6(this.N3, "bimg:dismiss", new RectF(0.0f, 160.0f, width, height), new O3(this, 20));
        float left = Math.max(16.0f, Math.min(width - 350.0f - 16.0f, this.z3));
        float top = Math.max(168.0f, Math.min(height - 140.0f - 16.0f, this.A3));
        RectF card = new RectF(left, top, 350.0f + left, 140.0f + top);
        this.z6(canvas, card.left, card.top, card.right, card.bottom, cardRadius, this.o);
        this.C5(canvas, card, cardRadius, this.k, 1.5f);
        float row1Top = card.top + 8.0f;
        RectF downloadRow = new RectF(card.left + 8.0f, row1Top, card.right - 8.0f, row1Top + 62.0f);
        this.w0(canvas, this.N3, "bimg:dl", downloadRow, rowRadius, 0, this.l, new T3(this, browser, imageUrl, 0));
        this.M1(canvas, "download_filled_24", downloadRow.left + 30.0f, downloadRow.centerY(), 26.0f, this.f);
        Paint.Align alignLeft = Paint.Align.LEFT;
        this.f8(canvas, "Download image", downloadRow.left + 62.0f, downloadRow.centerY() + 8.0f, 22.0f, this.f, this.z1, alignLeft, 0.0f);
        float row2Top = card.top + 8.0f;
        RectF openRow = new RectF(card.left + 8.0f, row2Top + 62.0f, card.right - 8.0f, row2Top + 124.0f);
        this.w0(canvas, this.N3, "bimg:open", openRow, rowRadius, 0, this.l, new T3(this, browser, imageUrl, 1));
        this.M1(canvas, "image_filled_24", openRow.left + 30.0f, openRow.centerY(), 26.0f, this.f);
        this.f8(canvas, "Open image in new tab", openRow.left + 62.0f, openRow.centerY() + 8.0f, 22.0f, this.f, this.z1, alignLeft, 0.0f);
        return;
    }
}
