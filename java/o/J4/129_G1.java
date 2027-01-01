// FRAGMENT
// "File details" dialog of the Files app for the file V8, with "Install APK" for .apk files.
// Suggested name: drawFileDetails
public final void G1(Canvas canvas, float width, float height) {
    File file = V8;
    if (file != null) {
        boolean isV57 = C4();
        Paint paint = w1;
        paint.setColor(0xAA000000);
        canvas.drawRect(0.0f, 0.0f, width, height, paint);
        i6(N3, "fdet:bg", new RectF(0.0f, 0.0f, width, height), new I3(this, 20));
        boolean isApk = !file.isDirectory() && file.getName().toLowerCase(Locale.ROOT).endsWith(".apk");
        float cardLeft = (width - 700.0f) / 2.0f;
        float cardTop = (height - 420.0f) / 2.0f;
        float radius = 2.0f * (float) (isV57 ? 18 : 10);
        RectF cardRect = new RectF(cardLeft, cardTop, 700.0f + cardLeft, 420.0f + cardTop);
        z6(canvas, cardRect.left, cardRect.top, cardRect.right, cardRect.bottom, radius, o);
        C5(canvas, cardRect, radius, k, 1.5f);
        i6(N3, "fdet:card", cardRect, new Z1(4));
        f8(canvas, "File details", cardRect.left + 36.0f, cardRect.top + 62.0f, 30.0f, f, A1, Paint.Align.LEFT, 628.0f);
        String typeText;
        if (file.isDirectory()) {
            typeText = "Folder";
        } else if (isApk) {
            typeText = "Android Package (.apk)";
        } else {
            Locale locale = Locale.ROOT;
            typeText = r4(file.getName().toLowerCase(locale)) ? "Photo" : D4(file.getName().toLowerCase(locale)) ? "Video" : "File";
        }
        String sizeText = file.isDirectory() ? a.e(file.list() == null ? 0 : file.list().length, " items") : Formatter.formatShortFileSize(X0, file.length());
        String modifiedText = new SimpleDateFormat("MMM d, yyyy \u00b7 h:mm a", Locale.getDefault()).format(new Date(file.lastModified()));
        String[][] lines = new String[][]{new String[]{"Name", file.getName()}, new String[]{"Type", typeText}, new String[]{"Size", sizeText}, new String[]{"Modified", modifiedText}, new String[]{"Location", file.getAbsolutePath()}};
        float lineY = cardRect.top + 112.0f;
        for (int index = 0; index < 5; index++) {
            String[] line = lines[index];
            f8(canvas, line[0], cardRect.left + 36.0f, lineY, 20.0f, h, A1, Paint.Align.LEFT, 150.0f);
            f8(canvas, line[1], 190.0f + cardRect.left, lineY, 20.0f, f, z1, Paint.Align.LEFT, 474.0f);
            lineY += 44.0f;
        }
        float buttonTop = cardRect.bottom - 88.0f;
        if (isApk) {
            float cardX = cardRect.left;
            float buttonBottom = buttonTop + 58.0f;
            R7(canvas, "fdet:inst", new RectF(cardX + 36.0f, buttonTop, cardX + 320.0f, buttonBottom), "Install APK", true, new w3(this, file, 8));
            float cardRight = cardRect.right;
            R7(canvas, "fdet:close", new RectF(cardRight - 256.0f, buttonTop, cardRight - 36.0f, buttonBottom), "Close", false, new I3(this, 20));
        } else {
            float cardRight2 = cardRect.right;
            R7(canvas, "fdet:close", new RectF(cardRight2 - 256.0f, buttonTop, cardRight2 - 36.0f, 58.0f + buttonTop), "Close", true, new I3(this, 20));
        }
    }
}
