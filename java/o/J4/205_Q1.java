// FRAGMENT
// Draws the keyboard on panel 3 (1280 x 624) for v44 and v50, and sends the other looks to their own method.
// Suggested name: drawKeyboard. v57 uses S1, v17 and v1 use R1.
public final void Q1(Canvas canvas) {
    if (this.u4()) {
        // LEFT OUT: Rift (ends with return)
    }
    if (this.C4()) {
        this.S1(canvas);
        return;
    }
    if (this.A4() || this.z4() || this.q4()) {
        this.R1(canvas);
        return;
    }
    SharedPreferences prefs = this.a1;
    boolean light = prefs.getInt("theme", 0) == 1;
    float panelW = (float) J4.I9[3];
    float panelH = (float) J4.J9[3];
    float left = (panelW - 1190.0f) / 2.0f;
    int boardColor = this.C4() || this.B4() ? (light ? 0xFFCBD2D9 : 0xFF1C2B33) : light ? 0xFFE3E5EA : 0xFF232323;
    float radius = this.C4() ? 32.0f : 8.0f;
    float right = left + 1190.0f;
    RectF board = new RectF(left - 14.0f, 0.0f, right + 14.0f, 520.0f);
    this.N2 = new RectF(board);
    this.z6(canvas, board.left, board.top, board.right, board.bottom, radius, boardColor);
    this.C5(canvas, board, radius, light ? 0x26000000 : 0x26FFFFFF, 1.5f);
    boolean grabHover = this.a4("grab:key");
    float middleX = panelW / 2.0f;
    this.z6(canvas, middleX - (float) (grabHover ? 110 : 90), 540.0f, middleX + (float) (grabHover ? 110 : 90), 552.0f, 6.0f, grabHover ? 0xFFFFFFFF : 0xCCF0F0F0);
    RectF grabRect = new RectF(middleX - 180.0f, 524.0f, middleX + 180.0f, panelH);
    this.O2 = grabRect;
    this.i6(3, "grab:key", grabRect, null).k = true;
    RectF topRow = new RectF(left, 14.0f, right, 94.0f);
    String typed = this.s2.equals("web") ? "" : this.L3.toString();
    Paint fill = this.w1;
    if (!this.s2.equals("wifi_pass") && !this.s2.equals("setup_pass") && !this.s2.equals("login_pass") && !this.s2.equals("acct_pass")) {
        String[] suggestions = this.K0(this.S0());
        float suggestionW = topRow.width() / 3.0f;
        int i = 0;
        while (i < 3) {
            String suggestion = suggestions[i];
            float rowLeft = topRow.left;
            int next = i + 1;
            RectF cell = new RectF((float) i * suggestionW + rowLeft, topRow.top, (float) next * suggestionW + rowLeft, topRow.bottom);
            if (i > 0) {
                fill.setColor(light ? 0x1E000000 : 0x1FFFFFFF);
                float cellLeft = cell.left;
                canvas.drawRect(cellLeft, cell.top + 14.0f, cellLeft + 1.5f, cell.bottom - 14.0f, fill);
            }
            if (suggestion != null && !suggestion.isEmpty()) {
                String suggestionId = a.f("kb:sug:", i);
                if (this.a4(suggestionId)) {
                    this.z6(canvas, cell.left + 4.0f, cell.top + 4.0f, cell.right - 4.0f, cell.bottom - 4.0f, 6.0f, light ? 0x1A000000 : 0xFF3B3B3B);
                }
                this.f8(canvas, suggestion, cell.centerX(), cell.centerY() + 10.0f, 27.0f, this.f, this.A1, Paint.Align.CENTER, suggestionW - 24.0f);
                this.i6(3, suggestionId, cell, new b2(2, suggestion, this));
            }
            i = next;
        }
    } else {
        this.z6(canvas, topRow.left, topRow.top, topRow.right, topRow.bottom, 6.0f, light ? 0x14000000 : 0xFF1A1B1E);
        String shownText = this.s2.equals("wifi_pass") ? "Enter Wi-Fi password" : this.s2.equals("login_pass") ? "Enter account password" : "Enter password (min 4 chars)";
        if (!typed.isEmpty()) {
            // smali: R8 copy of String.repeat with its range checks ("count is negative", "Repeating 1 bytes String"), they cannot fail here
            String shown = "\u2022".repeat(typed.length());
            String dotsAndCursor = a.h(shown, "|");
            shownText = this.O7(28.0f, topRow.width() - 40.0f, this.z1, dotsAndCursor);
        }
        this.f8(canvas, shownText, topRow.left + 22.0f, topRow.centerY() + 10.0f, 28.0f, typed.isEmpty() ? this.h : this.f, this.z1, Paint.Align.LEFT, topRow.width() - 44.0f);
    }
    fill.setColor(light ? 0x18000000 : 0x18FFFFFF);
    float topRowBottom = topRow.bottom;
    canvas.drawRect(board.left + 2.0f, topRowBottom + 2.0f, board.right - 2.0f, 3.5f + topRowBottom, fill);
    int page = this.F8;
    String[][] layout = page == 1 ? J4.Ja : page == 2 ? J4.Ka : page == 3 ? J4.La : this.s2.equals("url") ? J4.Ia : J4.Ha;
    boolean upper = this.G3 || this.G8;
    float y = topRow.bottom + 9.0f + 2.0f;
    for (int row = 0; row < layout.length; row++) {
        String[] keys = layout[row];
        int keyCount = keys.length;
        float x = left;
        for (int col = 0; col < keyCount; col++) {
            String key = keys[col];
            if (key.startsWith("\u00a7GAP")) {
                x = (float) Integer.parseInt(key.substring(4)) * 2.0f + x;
            } else {
                float keyW;
                if (key.startsWith("\u00a7ENTER")) {
                    keyW = 1190.0f - (x - left);
                } else if (key.startsWith("\u00a7SPACE")) {
                    int units = Integer.parseInt(key.substring(6));
                    keyW = (float) (units - 1) * 9.0f + (float) units * 100.0f;
                } else {
                    keyW = 100.0f;
                    if (key.equals("\u00a7SYMW2")) {
                        keyW = 209.0f;
                    }
                }
                RectF keyRect = new RectF(x, y, x + keyW, y + 94.0f);
                boolean lightKey = prefs.getInt("theme", 0) == 1;
                String keyId = "key:" + key + "@" + (int) keyRect.left + "," + (int) keyRect.top;
                boolean isEnter = key.startsWith("\u00a7ENTER");
                boolean hover = this.a4(keyId);
                boolean pressed = hover && this.E3;
                int keyColor = isEnter ? 0xFF1364E7 : !key.equals("\u00a7SHIFT") || !this.G3 && !this.G8 ? (lightKey ? 0xFFFFFFFF : 0xFF35373C) : lightKey ? 0xFFCBD2DF : 0xFF515151;
                int hoverColor = isEnter ? 0xFF317CF2 : lightKey ? 0xFFEAECEF : 0xFF4B4E56;
                int pressColor = isEnter ? 0xFF024ABE : lightKey ? 0xFFD6DAE2 : 0xFF60646E;
                RectF drawn = pressed ? new RectF(keyRect.left + 2.0f, keyRect.top + 2.0f, keyRect.right - 2.0f, keyRect.bottom - 2.0f) : keyRect;
                float l = drawn.left;
                float t = drawn.top;
                float r = drawn.right;
                float b = drawn.bottom;
                if (pressed) {
                    keyColor = pressColor;
                } else if (hover) {
                    keyColor = hoverColor;
                }
                this.z6(canvas, l, t, r, b, 6.0f, keyColor);
                if (hover && !isEnter) {
                    this.C5(canvas, drawn, 6.0f, lightKey ? 0x33000000 : 0x44FFFFFF, 1.4f);
                }
                F4 pressedHit = this.n3;
                boolean secondActive = hover && pressedHit != null && pressedHit.d != null && this.F1 - this.p3 > 0.45;
                float cx = drawn.centerX();
                float cy = drawn.centerY();
                if (key.startsWith("\u00a7")) {
                    String code = key.startsWith("\u00a7ENTER") ? "\u00a7ENTER" : key.startsWith("\u00a7SPACE") ? "\u00a7SPACE" : key;
                    String icon = null;
                    String label = null;
                    Runnable action = null;
                    boolean repeats = false;
                    switch (code) {
                        case "\u00a7BS":
                            icon = "kb_ic_keyboard_back_outline_24";
                            action = new U2(this, 5);
                            repeats = true;
                            break;
                        case "\u00a7ABC":
                            label = "abc";
                            action = new m3(this, 26);
                            break;
                        case "\u00a7MIC":
                            icon = "microphone_on_filled_24";
                            action = new m3(this, 23);
                            break;
                        case "\u00a7SET":
                            icon = "settings_filled_24";
                            action = new m3(this, 21);
                            break;
                        case "\u00a7SYM":
                        case "\u00a7SYMW2":
                            label = "!123";
                            action = new m3(this, 24);
                            break;
                        case "\u00a7HIDE":
                            icon = "kb_ic_keyboard_off_outline_24";
                            action = new m3(this, 22);
                            break;
                        case "\u00a7LANG":
                            icon = "kb_ic_world_outline_24";
                            action = new Z1(4);
                            break;
                        case "\u00a7SYM2":
                            label = "~[<";
                            action = new m3(this, 25);
                            break;
                        case "\u00a7EMOJI":
                            icon = "kb_ic_emoji_outline_24";
                            action = new m3(this, 29);
                            break;
                        case "\u00a7ENTER":
                            icon = "kb_ic_arrow_right_outline_24";
                            action = new U2(this, 13);
                            break;
                        case "\u00a7SHIFT":
                            icon = this.G3 || this.G8 ? "kb_ic_uppercase_arrow_filled_24" : "kb_ic_uppercase_arrow_outline_24";
                            action = new U2(this, 6);
                            break;
                        case "\u00a7SPACE":
                            label = "";
                            action = new U2(this, 12);
                            repeats = true;
                            break;
                        default:
                            break;
                    }
                    if (icon != null) {
                        this.M1(canvas, icon, cx, cy, 36.0f, isEnter ? 0xFFFFFFFF : this.f);
                    }
                    if (label != null) {
                        this.f8(canvas, label, cx, cy + 10.0f, 25.0f, this.f, this.z1, Paint.Align.CENTER, 0.0f);
                    }
                    if (key.equals("\u00a7SHIFT") && this.G8) {
                        float drawnBottom = drawn.bottom;
                        this.z6(canvas, cx - 14.0f, drawnBottom - 14.0f, cx + 14.0f, drawnBottom - 10.0f, 2.0f, this.f);
                    }
                    this.i6(3, keyId, keyRect, action).o = repeats;
                } else {
                    String[] chars = key.split("\t");
                    String mainChar = !upper || chars[0].length() != 1 ? chars[0] : chars[0].toUpperCase(Locale.ROOT);
                    if (!secondActive || chars.length <= 1) {
                        this.f8(canvas, mainChar, cx, cy + 12.0f, 34.0f, this.f, this.z1, Paint.Align.CENTER, 0.0f);
                        if (chars.length > 1) {
                            this.f8(canvas, chars[1], drawn.right - 10.0f, drawn.top + 22.0f, 16.0f, lightKey ? 0x66000000 : 0x66FFFFFF, this.z1, Paint.Align.RIGHT, 0.0f);
                        }
                    } else {
                        this.z6(canvas, drawn.left, drawn.top, drawn.right, drawn.bottom, 6.0f, 0xFF317CF2);
                        this.f8(canvas, chars[1], cx, cy + 12.0f, 34.0f, 0xFFFFFFFF, this.A1, Paint.Align.CENTER, 0.0f);
                    }
                    F4 charHit = this.i6(3, keyId, keyRect, new b2(3, chars[0], this));
                    if (chars.length <= 1) {
                        charHit.o = true;
                    } else {
                        String secondChar = chars[1];
                        charHit.d = secondChar;
                        charHit.f = new b2(3, secondChar, this);
                    }
                }
                x = keyW + 9.0f + x;
            }
        }
        y += 103.0f;
    }
}
