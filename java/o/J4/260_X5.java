// FRAGMENT
// Uploads only the changed rows of a panel: compares the new pixels with the last ones (l1) and calls Y5(panel, firstRow, lastRow).
// Uses MainActivity.nativeDiff while X4 is true; if the native library is missing, X4 becomes false and the Java loops do the work.
// Suggested name: uploadPanelChanges
public final void X5(int panel) {
    int width = I9[panel];
    int height = J9[panel];
    int pixelCount = width * height;
    int usedHeight = G5(panel);
    int[] lastHeights = x4;
    int rows = Math.min(height, Math.max(usedHeight, lastHeights == null || panel < 0 || panel >= lastHeights.length ? height : lastHeights[panel]));
    if (rows <= 0) {
        rows = height;
    }
    int[] lastHeights2 = x4;
    if (lastHeights2 != null && panel >= 0 && panel < lastHeights2.length) {
        lastHeights2[panel] = usedHeight;
    }
    int[] pixels = m1;
    if (pixels == null || pixels.length < pixelCount) {
        pixels = new int[I9[2] * J9[2]];
        m1 = pixels;
    }
    g1[panel].copyPixelsToBuffer(IntBuffer.wrap(pixels, 0, pixelCount));
    int[] last = l1[panel];
    if (last == null) {
        return;
    }
    if (X4) {
        try {
            long range;
            synchronized (last) {
                range = MainActivity.nativeDiff(pixels, last, width, rows);
            }
            if (range >= 0L) {
                Y5(panel, (int) (range >> 32), (int) range);
            }
            return;
        } catch (UnsatisfiedLinkError ignored) {
            X4 = false;
        }
    }
    int firstRow = -1;
    for (int row = 0; row < rows && firstRow < 0; row++) {
        for (int index = row * width; index < row * width + width; index++) {
            if (pixels[index] != last[index]) {
                firstRow = row;
                break;
            }
        }
    }
    if (firstRow < 0) {
        return;
    }
    int lastRow = firstRow;
    for (int row = rows - 1; row > firstRow && lastRow == firstRow; row--) {
        for (int index = row * width; index < row * width + width; index++) {
            if (pixels[index] != last[index]) {
                lastRow = row;
                break;
            }
        }
    }
    synchronized (last) {
        int start = firstRow * width;
        System.arraycopy(pixels, start, last, start, (lastRow - firstRow + 1) * width);
    }
    Y5(panel, firstRow, lastRow);
}
