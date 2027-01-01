// FRAGMENT
// Draws a tooltip whose lower edge is at "bottom", kept inside the panel width.
// Suggested name: drawTooltip.
public final void d8(Canvas canvas, int panelW, float centerX, float bottom, String text) {
    float width = this.X4(text, 20.0f, this.A1) + 32.0f;
    float half = width / 2.0f;
    float left = Math.max(4.0f, Math.min((float) (panelW - 4) - width, centerX - half));
    Typeface font;
    int textColor;
    float textX;
    float textY;
    Paint.Align align;
    if (this.C4()) {
        float anim = this.F2;
        if (anim <= 0.01f) {
            anim = 1.0f;
        }
        float eased = J4.h3(anim);
        float animBottom = a.o(1.0f, eased, 7.0f, bottom);
        int fillColor = J4.C6(this.n, eased);
        textColor = J4.C6(this.f, eased);
        float top = animBottom - 40.0f;
        float right = left + width;
        this.z6(canvas, left, top, right, animBottom, 20.0f, fillColor);
        this.C5(canvas, new RectF(left, top, right, animBottom), 20.0f, J4.C6(0x28FFFFFF, eased), 1.2f);
        textX = left + half;
        textY = animBottom - 13.0f;
        font = this.A1;
        align = Paint.Align.CENTER;
    } else {
        this.z6(canvas, left, bottom - 36.0f, left + width, bottom, 8.0f, this.n);
        textX = left + half;
        textY = bottom - 11.0f;
        textColor = this.f;
        font = this.A1;
        align = Paint.Align.CENTER;
    }
    this.f8(canvas, text, textX, textY, 20.0f, textColor, font, align, 0.0f);
}
