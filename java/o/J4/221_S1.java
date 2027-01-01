// FRAGMENT
// Draws the v57 keyboard on panel 3 with text line, four suggestion cells and animated keys.
// Suggested name: drawKeyboardV57.
public final void S1(Canvas canvas) {
    boolean light = this.a1.getInt("theme", 0) == 1;
    float panelW = (float) J4.I9[3];
    float panelH = (float) J4.J9[3];
    float boardW = panelW - 80.0f;
    float boardLeft = (panelW - boardW) / 2.0f;
    float left = boardLeft + 18.0f;
    float innerW = boardW - 36.0f;
    float unitW = (innerW - 100.0f) / 11.0f;
    RectF board = new RectF(boardLeft, 2.0f, (boardW + panelW) / 2.0f, 498.0f);
    this.N2 = new RectF(board);
    this.z6(canvas, board.left, board.top, board.right, board.bottom, 20.0f, light ? 0xFFE3E9EE : 0xFF15232B);
    this.C5(canvas, board, 20.0f, light ? 0x20000000 : 0x1EFFFFFF, 1.4f);
    boolean grabHover = this.a4("grab:key") || this.I3 && this.B2 == 3;
    float pointerX = this.L2;
    float grabX = pointerX < 0.0f ? panelW / 2.0f : Math.max(board.left + 120.0f, Math.min(board.right - 120.0f, pointerX));
    if (grabHover) {
        this.f3(canvas, grabX, 516.0f, 120.0f, 5.5f, 1.0f);
    }
    RectF grabRect = new RectF(board.left + 12.0f, 496.0f, board.right - 12.0f, Math.min(panelH, 544.0f));
    this.O2 = grabRect;
    this.i6(3, "grab:key", grabRect, null).k = true;
    float right = left + innerW;
    RectF textRow = new RectF(left, 14.0f, right, 58.0f);
    boolean isPassword = this.s2.equals("wifi_pass") || this.s2.equals("setup_pass") || this.s2.equals("login_pass") || this.s2.equals("acct_pass");
    String typed = this.s2.equals("web") ? "" : this.L3.toString();
    boolean cursorOn = (int) (this.F1 * 2.0) % 2 == 0;
    boolean isEmpty = typed.isEmpty();
    String shownText;
    if (isPassword) {
        if (isEmpty) {
            shownText = "Enter password";
        } else {
            // smali: R8 copy of String.repeat with its range checks ("count is negative", "Repeating 1 bytes String"), they cannot fail here
            String shown = "\u2022".repeat(typed.length());
            shownText = this.O7(24.0f, textRow.width() - 32.0f, this.z1, shown);
        }
    } else {
        shownText = isEmpty ? (this.s2.equals("url") ? "Search or enter URL" : "Type here...") : this.O7(24.0f, textRow.width() - 32.0f, this.z1, typed);
    }
    this.f8(canvas, shownText, textRow.left + 12.0f, textRow.centerY() + 8.0f, 24.0f, isEmpty ? this.h : this.f, this.z1, Paint.Align.LEFT, textRow.width() - 28.0f);
    if (!isEmpty && cursorOn) {
        float textLeft = textRow.left + 14.0f;
        float cursorX = this.X4(shownText, 24.0f, this.z1) + textLeft;
        this.z6(canvas, cursorX, textRow.top + 8.0f, cursorX + 2.5f, textRow.bottom - 8.0f, 1.2f, this.j);
    }
    Paint fill = this.w1;
    fill.setColor(light ? 0x16000000 : 0x16FFFFFF);
    float textRowBottom = textRow.bottom;
    canvas.drawRect(board.left + 2.0f, textRowBottom + 2.0f, board.right - 2.0f, 3.5f + textRowBottom, fill);
    float suggestionTop = textRow.bottom + 4.0f;
    RectF suggestionRow = new RectF(left, suggestionTop, right, 44.0f + suggestionTop);
    HashMap hoverAnims = this.T2;
    if (!isPassword) {
        String word = this.S0();
        String[] suggestions = this.K0(word);
        String[] labels = new String[4];
        labels[0] = word == null || word.isEmpty() ? "" : a.i("\"", word, "\"");
        int i = 0;
        while (i < 3) {
            int iNext = i + 1;
            labels[iNext] = suggestions[i];
            i = iNext;
        }
        float cellW = suggestionRow.width() / 4.0f;
        int cellIndex = 0;
        while (cellIndex < 4) {
            String insertText = cellIndex == 0 ? word : labels[cellIndex];
            String label = labels[cellIndex];
            float rowLeft = suggestionRow.left;
            int cellNext = cellIndex + 1;
            RectF cell = new RectF((float) cellIndex * cellW + rowLeft, suggestionRow.top, (float) cellNext * cellW + rowLeft, suggestionRow.bottom);
            if (cellIndex > 0) {
                fill.setColor(light ? 0x1A000000 : 0x1AFFFFFF);
                float cellLeft = cell.left;
                canvas.drawRect(cellLeft, cell.top + 9.0f, 1.5f + cellLeft, cell.bottom - 9.0f, fill);
            }
            if (label != null && !label.isEmpty()) {
                String suggestionId = a.f("kb:sug:", cellIndex);
                Float cellAnim = (Float) hoverAnims.get(suggestionId);
                float cellHover = cellAnim == null ? (this.a4(suggestionId) ? 1.0f : 0.0f) : J4.h3(cellAnim.floatValue());
                if (cellHover > 0.01f) {
                    this.z6(canvas, cell.left + 4.0f, cell.top + 3.0f, cell.right - 4.0f, cell.bottom - 3.0f, 12.0f, J4.C6(light ? 0x1A000000 : 0x22FFFFFF, cellHover));
                }
                this.f8(canvas, label, cell.centerX(), cell.centerY() + 7.5f, 21.0f, this.f, cellIndex == 0 ? this.z1 : this.A1, Paint.Align.CENTER, cellW - 18.0f);
                if (insertText != null && !insertText.isEmpty()) {
                    this.i6(3, suggestionId, cell, new W2(this, suggestionId, insertText, 0));
                }
            }
            cellIndex = cellNext;
        }
    }
    int page = this.F8;
    String[][] layout = page == 1 ? J4.Oa : page == 2 ? J4.Ka : page == 3 ? J4.La : J4.Na;
    boolean upper = this.G3 || this.G8;
    float y = suggestionRow.bottom + 10.0f;
    for (int row = 0; row < layout.length; row++) {
        String[] keys = layout[row];
        int keyCount = keys.length;
        float x = left;
        for (int col = 0; col < keyCount; col++) {
            String key = keys[col];
            if (key.startsWith("\u00a7GAP")) {
                x = 0.48f * unitW + x;
            } else {
                float keyW = key.startsWith("\u00a7ENTER") ? innerW - (x - left) : key.startsWith("\u00a7SPACE") ? innerW - (x - left) - unitW - 10.0f : key.equals("\u00a7SYMW2") ? unitW * 2.0f + 10.0f : unitW;
                RectF keyRect = new RectF(x, y, x + keyW, y + 84.0f);
                String keyId = "key:" + key + "@" + (int) keyRect.left + "," + (int) keyRect.top;
                boolean isEnter = key.startsWith("\u00a7ENTER");
                boolean isShift = key.equals("\u00a7SHIFT") || key.equals("\u00a7SHIFTR");
                boolean hover = this.a4(keyId);
                Float hoverValue = (Float) hoverAnims.get(keyId);
                float hoverAmount = hoverValue == null ? (hover ? 1.0f : 0.0f) : J4.h3(hoverValue.floatValue());
                Float pressValue = (Float) this.S2.get(keyId);
                float pressAmount = pressValue == null ? 0.0f : pressValue.floatValue();
                float scale = 1.0f - ((!hover || !this.E3) && pressAmount <= 0.45f ? 0.07f * pressAmount : 0.085f);
                RectF drawn = J4.D6(keyRect, scale);
                int keyColor = J4.K4(hoverAmount, isEnter ? 0xFF0064E0 : !isShift || !this.G3 && !this.G8 ? (light ? 0xFFCED7DF : 0xFF2A3A43) : light ? 0xFFB4C0CC : 0xFF425866, isEnter ? 0xFF1A78F0 : light ? 0xFFBCC8D2 : 0xFF394C58);
                if (pressAmount > 0.01f) {
                    keyColor = J4.K4(pressAmount * 0.85f, keyColor, isEnter ? 0xFF4494FF : light ? 0xFFA2B2C0 : 0xFF536A78);
                }
                float radius = 12.0f * scale;
                this.z6(canvas, drawn.left, drawn.top, drawn.right, drawn.bottom, radius, keyColor);
                if (pressAmount > 0.02f) {
                    this.C5(canvas, drawn, radius, J4.C6(isEnter ? 0xFFFFFFFF : 0xFF66B2FF, pressAmount * 0.85f), 2.2f);
                } else if (hoverAmount > 0.02f && !isEnter) {
                    this.C5(canvas, drawn, radius, J4.C6(light ? 0x26000000 : 0x3AFFFFFF, hoverAmount), 1.4f);
                }
                F4 pressedHit = this.n3;
                boolean secondActive = hover && pressedHit != null && pressedHit.d != null && this.F1 - this.p3 > 0.45;
                float cx = drawn.centerX();
                float cy = drawn.centerY();
                if (key.startsWith("\u00a7")) {
                    String code = key.startsWith("\u00a7ENTER") ? "\u00a7ENTER" : key.startsWith("\u00a7SPACE") ? "\u00a7SPACE" : isShift ? "\u00a7SHIFT" : key;
                    String icon = null;
                    String label = null;
                    Runnable action = null;
                    boolean repeats = false;
                    switch (code) {
                        case "\u00a7BS":
                            icon = "kb_ic_keyboard_back_outline_24";
                            action = new b2(15, keyId, this);
                            repeats = true;
                            break;
                        case "\u00a7ABC":
                            label = "abc";
                            action = new b2(21, keyId, this);
                            break;
                        case "\u00a7MIC":
                            icon = "kb_ic_microphone_on_outline_24";
                            action = new b2(18, keyId, this);
                            break;
                        case "\u00a7SYM":
                        case "\u00a7SYMW2":
                            label = "!123";
                            action = new b2(19, keyId, this);
                            break;
                        case "\u00a7HIDE":
                            icon = "kb_ic_keyboard_off_outline_24";
                            action = new b2(14, keyId, this);
                            break;
                        case "\u00a7SYM2":
                            label = "~[<";
                            action = new b2(20, keyId, this);
                            break;
                        case "\u00a7EMOJI":
                            icon = "kb_ic_emoji_outline_24";
                            action = new b2(22, keyId, this);
                            break;
                        case "\u00a7ENTER":
                            icon = "kb_ic_arrow_right_outline_24";
                            action = new b2(16, keyId, this);
                            break;
                        case "\u00a7SHIFT":
                            icon = this.G8 ? "kb_ic_uppercase_lock_filled_24" : this.G3 ? "kb_ic_uppercase_arrow_filled_24" : "kb_ic_uppercase_arrow_outline_24";
                            action = new b2(17, keyId, this);
                            break;
                        case "\u00a7SPACE":
                            label = "";
                            action = new b2(13, keyId, this);
                            repeats = true;
                            break;
                        default:
                            break;
                    }
                    if (icon != null) {
                        this.M1(canvas, icon, cx, cy, scale * 30.0f, isEnter ? 0xFFFFFFFF : this.f);
                    }
                    if (label != null && !label.isEmpty()) {
                        this.f8(canvas, label, cx, cy + 8.0f, 22.0f, this.f, this.A1, Paint.Align.CENTER, 0.0f);
                    }
                    if (isShift && this.G8) {
                        float drawnBottom = drawn.bottom;
                        this.z6(canvas, cx - 12.0f, drawnBottom - 11.0f, cx + 12.0f, drawnBottom - 8.0f, 1.5f, this.j);
                    }
                    this.i6(3, keyId, keyRect, action).o = repeats;
                } else {
                    String[] chars = key.split("\t");
                    String mainChar = !upper || chars[0].length() != 1 ? chars[0] : chars[0].toUpperCase(Locale.ROOT);
                    if (!secondActive || chars.length <= 1) {
                        this.f8(canvas, mainChar, cx, cy + 10.0f, 30.0f, this.f, this.z1, Paint.Align.CENTER, 0.0f);
                        if (chars.length > 1) {
                            this.f8(canvas, chars[1], drawn.right - 9.0f, 19.0f + drawn.top, 14.0f, light ? 0x62000000 : 0x5EFFFFFF, this.z1, Paint.Align.RIGHT, 0.0f);
                        }
                    } else {
                        this.z6(canvas, drawn.left, drawn.top, drawn.right, drawn.bottom, radius, 0xFF0A74FF);
                        this.f8(canvas, chars[1], cx, cy + 10.0f, 30.0f, 0xFFFFFFFF, this.A1, Paint.Align.CENTER, 0.0f);
                    }
                    F4 charHit = this.i6(3, keyId, keyRect, new W2(this, keyId, chars[0], 2));
                    if (chars.length <= 1) {
                        charHit.o = true;
                    } else {
                        String secondChar = chars[1];
                        charHit.d = secondChar;
                        charHit.f = new W2(this, keyId, secondChar, 2);
                    }
                }
                x = keyW + 10.0f + x;
            }
        }
        y += 94.0f;
    }
}
