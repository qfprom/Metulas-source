// FRAGMENT
// Draws the v17 and v1 keyboard on panel 3: letters on the left board, number pad on the right board.
// Suggested name: drawKeyboardV17. P1 draws one key.
public final void R1(Canvas canvas) {
    float panelW = (float) J4.I9[3];
    float panelH = (float) J4.J9[3];
    float left = (panelW - 1004.0f) * 0.5f;
    float mainRight = 726.0f + left;
    RectF mainBoard = new RectF(left, 26.0f, mainRight, 362.0f);
    float padLeft = mainRight + 14.0f;
    RectF padBoard = new RectF(padLeft, 26.0f, 1004.0f + left, 362.0f);
    this.N2 = new RectF(mainBoard.left, mainBoard.top, padBoard.right, mainBoard.bottom);
    this.z6(canvas, mainBoard.left, mainBoard.top, mainBoard.right, mainBoard.bottom, 4.0f, 0xF408090B);
    this.C5(canvas, mainBoard, 4.0f, 0xFF2A2C32, 1.5f);
    this.z6(canvas, padBoard.left, padBoard.top, padBoard.right, padBoard.bottom, 4.0f, 0xF408090B);
    this.C5(canvas, padBoard, 4.0f, 0xFF2A2C32, 1.5f);
    float grabTop = mainBoard.bottom + 18.0f;
    boolean grabHover = this.a4("grab:key");
    float middleX = panelW * 0.5f;
    this.z6(canvas, middleX - (grabHover ? 96.0f : 78.0f), grabTop, middleX + (grabHover ? 96.0f : 78.0f), 10.0f + grabTop, 5.0f, grabHover ? 0xFFFFFFFF : 0xBBCCCCCC);
    RectF grabRect = new RectF(middleX - 160.0f, mainBoard.bottom + 4.0f, middleX + 160.0f, panelH);
    this.O2 = grabRect;
    this.i6(3, "grab:key", grabRect, null).k = true;
    boolean upper = this.G3 || this.G8;
    int page = this.F8;
    // page 1 symbols, 3 emoji, otherwise letters
    String[][] rows = page == 1 ? new String[][] {
            {"!", "@", "#", "$", "%", "^", "&", "*", "(", ")"}, {"-", "_", "=", "+", "[", "]", "{", "}", "\\", "|"},
            {"\u00a7ABC", ":", ";", "\"", "\'", "<", ">", "/", "?", "."}
        } : page == 3 ? new String[][] {
            {
            "\ud83d\ude00", "\ud83d\ude02", "\ud83d\ude0d", "\ud83d\ude0e", "\ud83d\ude2d", "\ud83d\udd25", "\ud83d\udc4d", "\ud83d\udc4e",
            "\u2764\ufe0f", "\ud83c\udf89"
        },
            {
            "\ud83d\ude4f", "\ud83d\udc40", "\ud83d\udc80", "\u2728", "\ud83c\udfae", "\ud83e\udd7d", "\ud83c\udfb5", "\ud83d\udcaf", "\ud83d\udc4b",
            "\ud83e\udd1d"
        },
            {"\u00a7ABC", "\ud83d\ude0a", "\ud83e\udd14", "\ud83d\ude2e", "\ud83e\udd73", "\ud83d\ude80", "\u2b50", "\u26a1", "\ud83d\udcac", "\ud83d\ude4c"}
        } : new String[][] {
            {"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"}, {"a", "s", "d", "f", "g", "h", "j", "k", "l", "\'"},
            {"\u00a7SHIFT", "z", "x", "c", "v", "b", "n", "m", ",", "."}
        };
    for (int row = 0; row < 3; row++) {
        float rowTop = (float) row * 84.0f + 26.0f;
        int col = 0;
        while (col < 10) {
            int nextCol = col + 1;
            this.P1(canvas, new RectF((float) col * 66.0f + left, rowTop, (float) nextCol * 66.0f + left, rowTop + 84.0f), rows[row][col], upper);
            col = nextCol;
        }
    }
    float x1 = left + 66.0f;
    this.P1(canvas, new RectF(left, 278.0f, x1, 362.0f), "\u00a7GLOBE", false);
    float x2 = 132.0f + left;
    this.P1(canvas, new RectF(x1, 278.0f, x2, 362.0f), this.F8 == 3 ? "\u00a7ABC" : "\u00a7EMOJI", false);
    float x3 = 198.0f + left;
    this.P1(canvas, new RectF(x2, 278.0f, x3, 362.0f), this.F8 == 1 ? "\u00a7ABC" : "\u00a7SYM", false);
    float x4 = left + 660.0f;
    this.P1(canvas, new RectF(x3, 278.0f, x4, 362.0f), "\u00a7SPACE", false);
    float x5 = x4 + 66.0f;
    this.P1(canvas, new RectF(x4, 26.0f, x5, 194.0f), "\u00a7BS", false);
    this.P1(canvas, new RectF(x4, 194.0f, x5, 362.0f), "\u00a7ENTER", false);
    String[][] padRows = new String[][] {{"7", "8", "9", "+"}, {"4", "5", "6", "-"}, {"1", "2", "3", "*"}, {"0", ".com", "@", "\u00a7HIDE"}};
    for (int padRow = 0; padRow < 4; padRow++) {
        float padTop = (float) padRow * 84.0f + 26.0f;
        int padCol = 0;
        while (padCol < 4) {
            int nextPadCol = padCol + 1;
            this.P1(canvas, new RectF((float) padCol * 66.0f + padLeft, padTop, (float) nextPadCol * 66.0f + padLeft, padTop + 84.0f), padRows[padRow][padCol], false);
            padCol = nextPadCol;
        }
    }
}
