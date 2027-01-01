// FRAGMENT
// Draws one key of the v17 keyboard and adds its hit zone on page 3. Codes start with a section sign.
// Suggested name: drawV17Key
public final void P1(Canvas canvas, RectF rect, String key, boolean upper) {
    float left = rect.left;
    float f1 = rect.top;
    String hitId = "k17:" + key + "@" + (int) left + "," + (int) f1;
    boolean hovered = a4(hitId);
    int color = hovered ? this.i : "\u00a7SHIFT".equals(key) && (this.G3 || this.G8) ? 0xFF242830 : 0xFF0A0B0D;
    Paint paint = this.w1;
    paint.setColor(color);
    canvas.drawRect(rect.left + 0.75f, rect.top + 0.75f, rect.right - 0.75f, rect.bottom - 0.75f, paint);
    C5(canvas, rect, 0.0f, 0xFF222429, 1.2f);
    float x = rect.centerX();
    float y = rect.centerY();
    if (key.startsWith("\u00a7")) {
        switch (key) {
            case "\u00a7BS": {
                M1(canvas, "kb_ic_keyboard_back_outline_24", x, y, 30.0f, 0xFFF2F2F2);
                i6(3, hitId, rect, new U2(this, 5)).o = true;
                break;
            }
            case "\u00a7ABC": {
                f8(canvas, "abc", x, y + 8.0f, 21.0f, 0xFFF2F2F2, this.z1, Paint.Align.CENTER, 0.0f);
                i6(3, hitId, rect, new U2(this, 10));
                break;
            }
            case "\u00a7SYM": {
                f8(canvas, "#$%", x, y + 8.0f, 21.0f, 0xFFF2F2F2, this.z1, Paint.Align.CENTER, 0.0f);
                i6(3, hitId, rect, new U2(this, 9));
                break;
            }
            case "\u00a7HIDE": {
                M1(canvas, "close_filled_24", x, y, 24.0f, 0xFFE8E8E8);
                i6(3, hitId, rect, new U2(this, 11));
                break;
            }
            case "\u00a7EMOJI": {
                f8(canvas, "\u263a", x, y + 11.0f, 30.0f, hovered ? -1 : 0xFFFFC843, this.z1, Paint.Align.CENTER, 0.0f);
                i6(3, hitId, rect, new U2(this, 8));
                break;
            }
            case "\u00a7ENTER": {
                M1(canvas, "search_filled_24", x, y, 30.0f, -1);
                i6(3, hitId, rect, new U2(this, 13));
                break;
            }
            case "\u00a7GLOBE": {
                M1(canvas, "kb_ic_world_outline_24", x, y, 28.0f, hovered ? -1 : 0xFF4296FF);
                i6(3, hitId, rect, new U2(this, 7));
                break;
            }
            case "\u00a7SHIFT": {
                M1(canvas, this.G8 ? "kb_ic_uppercase_lock_filled_24" : this.G3 ? "kb_ic_uppercase_arrow_filled_24" : "kb_ic_uppercase_arrow_outline_24", x, y, 28.0f, 0xFFF2F2F2);
                i6(3, hitId, rect, new U2(this, 6));
                break;
            }
            case "\u00a7SPACE": {
                float y2 = rect.bottom;
                z6(canvas, x - 28.0f, y2 - 18.0f, 28.0f + x, y2 - 14.0f, 2.0f, 0xAAFFFFFF);
                i6(3, hitId, rect, new U2(this, 12)).o = true;
                break;
            }
        }
    } else {
        if (upper && key.length() == 1) {
            key = key.toUpperCase(Locale.ROOT);
        }
        float size = key.length() <= 2 ? 29.0f : 19.0f;
        f8(canvas, key, x, y + 0.34f * size, size, 0xFFF2F2F2, this.z1, Paint.Align.CENTER, rect.width() - 4.0f);
        i6(3, hitId, rect, new b2(3, key, this)).o = true;
    }
}
