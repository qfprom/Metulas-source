// FRAGMENT
// Loads a picture from the asset folder "store/", with a cache that also remembers failures as null.
// Suggested name: storeBitmap
public final Bitmap G7(String name) {
    HashMap cache = this.A9;
    Bitmap bitmap = (Bitmap) cache.get(name);
    if (bitmap == null && !cache.containsKey(name)) {
        try {
            try (ByteArrayInputStream in = z5.H(this.X0, "store/".concat(name))) {
                bitmap = BitmapFactory.decodeStream(in);
            }
        } catch (Throwable ignored) {
        }
        cache.put(name, bitmap);
    }
    return bitmap;
}
