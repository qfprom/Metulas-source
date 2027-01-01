// FRAGMENT
// True when a picture is practically transparent: every sixth pixel has alpha 24 or less.
// Suggested name: isBlankBitmap
public static boolean v0(Bitmap bitmap) {
    for (int y = 0; y < bitmap.getHeight(); y += 6) {
        for (int x = 0; x < bitmap.getWidth(); x += 6) {
            if (bitmap.getPixel(x, y) >>> 24 > 24) {
                return false;
            }
        }
    }
    return true;
}
