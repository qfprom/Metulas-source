// FRAGMENT
// Decodes a picture file with a power-of-two sample size, so that both sides stay at least minSize.
// Suggested name: decodeSampled
public static Bitmap V0(File file, int minSize) {
    BitmapFactory.Options options = new BitmapFactory.Options();
    options.inJustDecodeBounds = true;
    BitmapFactory.decodeFile(file.getPath(), options);
    int n1 = 1;
    while (true) {
        int n2 = n1 * 2;
        if (options.outWidth / n2 < minSize || options.outHeight / n2 < minSize) {
            BitmapFactory.Options options2 = new BitmapFactory.Options();
            options2.inSampleSize = n1;
            return BitmapFactory.decodeFile(file.getPath(), options2);
        }
        n1 = n2;
    }
}
