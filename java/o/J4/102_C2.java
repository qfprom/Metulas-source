// FRAGMENT
// Draws the rows of one settings sub page. Row text: type|title|subtitle|key|options or default|default index.
// Types: A action button, C choice (drop-down), D description, H header, I info, S slider, T toggle, X custom section (d7). Returns the next row y.
// Suggested name: drawSettingsRows
public final float C2(Canvas canvas, String[] rows, float leftX, float rightX, float rowY) {
    for (int rowIndex = 0; rowIndex < rows.length; rowIndex++) {
        String[] row = rows[rowIndex].split("\\|", -1);
        if (C4() && row.length > 2 && row[1].contains("Guardian")) {
            row[1] = row[1].replace("Guardian", "Boundary");
        }
        String hitId = "row:" + W1 + ":" + X1 + ":" + rowIndex;
        String type = row[0];
        switch (type) {
            case "A":
                float nextRowY = y6(canvas, rowY, leftX, rightX, row[1], m8(row[2]), 330.0f);
                M5(canvas, hitId, rightX, rowY, row[3], new h3(this, row, 2));
                rowY = nextRowY;
                break;
            case "C":
                String[] options = row[4].split(";");
                int defaultIndex = Integer.parseInt(row[5]);
                int selected = a.b(a1, row[3], defaultIndex, options.length - 1, 0);
                float nextRowY2 = y6(canvas, rowY, leftX, rightX, row[1], row[2], 350.0f);
                RectF choiceRect = new RectF(rightX - Math.max(210.0f, X4(options[selected], 23.0f, A1) + 74.0f), 22.0f + rowY, rightX, rowY + 74.0f);
                w0(canvas, N3, hitId, choiceRect, C4() ? choiceRect.height() / 2.0f : 8.0f, row[3].equals(e2) ? l : e, l, new k(this, row, options, defaultIndex, choiceRect));
                f8(canvas, options[selected], choiceRect.left + 20.0f, choiceRect.centerY() + 8.0f, 23.0f, f, A1, Paint.Align.LEFT, choiceRect.width() - 58.0f);
                M1(canvas, "chevron_down_filled_24", choiceRect.right - 24.0f, choiceRect.centerY(), 22.0f, f);
                rowY = nextRowY2;
                break;
            case "D":
                rowY = v8(canvas, row[1], leftX, rowY + 40.0f, rightX - leftX, 22.0f, h, 32.0f) + 12.0f;
                break;
            case "H":
                f8(canvas, row[1], leftX, rowY + 56.0f, 23.0f, h, A1, Paint.Align.LEFT, rightX - leftX);
                rowY += 76.0f;
                break;
            case "I":
                rowY = y6(canvas, rowY, leftX, rightX, row[1], m8(row[2]), 0.0f);
                break;
            case "S":
                rowY = W6(canvas, hitId, rowY, leftX, rightX, row[1], row[3]);
                break;
            case "T":
                boolean on = S5(row[3], row[4]);
                float nextRowY3 = y6(canvas, rowY, leftX, rightX, row[1], row[2], 140.0f);
                Y7(canvas, hitId, rightX, rowY, on, new p(this, row, on, 4));
                rowY = nextRowY3;
                break;
            case "X":
                rowY = d7(canvas, row[1], leftX, rightX, rowY);
                break;
        }
    }
    return rowY;
}
