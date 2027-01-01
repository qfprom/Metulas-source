// FRAGMENT
// Draws one key of the Rift PC-style keyboard and adds its hit zone on page 3. Codes start with a section sign.
// Suggested name: drawRiftKey
public final void O1(Canvas canvas, RectF rect, String label, String code, boolean upper) {
    float left = rect.left;
    float f1 = rect.top;
    String hitId = "kr2:" + label + "@" + (int) left + "," + (int) f1;
    boolean hovered = a4(hitId);
    z6(canvas, rect.left, rect.top, rect.right, rect.bottom, 3.0f, hovered ? 0xFF0E6CF0 : ("\u00a7SHIFT".equals(code) || "\u00a7RSHIFT".equals(code)) && this.G3 || "\u00a7CAPS".equals(code) && this.G8 ? 0xFF3A4456 : 0xFF2B2E35);
    C5(canvas, rect, 3.0f, hovered ? 0xFF28C8FF : 0xFF3E414A, 1.0f);
    if ("\u00a7BS".equals(code)) {
        label = "\u232b";
    } else if ("\u00a7TAB".equals(code)) {
        label = "Tab \u21e5";
    } else if ("\u00a7CAPS".equals(code)) {
        label = "Caps";
    } else if ("\u00a7ENTER".equals(code)) {
        label = "\u23ce";
    } else if (!"\u00a7SHIFT".equals(code) && !"\u00a7RSHIFT".equals(code)) {
        if (!"\u00a7CTRL".equals(code) && !"\u00a7RCTRL".equals(code)) {
            if ("\u00a7WIN".equals(code)) {
                label = "\u229e";
            } else if (!"\u00a7ALT".equals(code) && !"\u00a7RALT".equals(code)) {
                if ("\u00a7MENU".equals(code)) {
                    label = "\u2630";
                } else if ("\u00a7SPACE".equals(code)) {
                    label = "\u2423";
                } else if (upper && label.length() == 1 && Character.isLetter(label.charAt(0))) {
                    label = label.toUpperCase(Locale.ROOT);
                }
            } else {
                label = "Alt";
            }
        } else {
            label = "Ctrl";
        }
    } else {
        label = "Shift";
    }
    float size = label.length() <= 3 ? label.length() <= 1 ? 21.0f : 16.5f : 14.0f;
    f8(canvas, label, rect.centerX(), 0.35f * size + rect.centerY(), size, 0xFFF2F4F7, this.A1, Paint.Align.CENTER, rect.width() - 4.0f);
    if (!code.isEmpty()) {
        if ("\u00a7BS".equals(code)) {
            i6(3, hitId, rect, new U2(this, 5)).o = true;
        } else if ("\u00a7ENTER".equals(code)) {
            i6(3, hitId, rect, new U2(this, 13));
        } else if ("\u00a7SPACE".equals(code)) {
            i6(3, hitId, rect, new U2(this, 12)).o = true;
        } else if ("\u00a7TAB".equals(code)) {
            i6(3, hitId, rect, new a4(this, 2));
        } else if (!"\u00a7SHIFT".equals(code) && !"\u00a7RSHIFT".equals(code)) {
            if ("\u00a7CAPS".equals(code)) {
                i6(3, hitId, rect, new a4(this, 3));
            } else if ("\u00a7ESC".equals(code)) {
                i6(3, hitId, rect, new U2(this, 11));
            } else if (!code.startsWith("\u00a7")) {
                i6(3, hitId, rect, new b2(3, label, this)).o = true;
            }
        } else {
            i6(3, hitId, rect, new U2(this, 6));
        }
    }
}
