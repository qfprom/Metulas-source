// FRAGMENT
// Loads the picture rift2/apps/<name>.jpg from the assets and keeps it in C0; a failed load is stored as null.
// Suggested name: loadRiftAppArt
public final Bitmap O3(String name) {
    HashMap cache = C0;
    if (cache.containsKey(name)) {
        return (Bitmap) cache.get(name);
    }
    Bitmap bitmap;
    try {
        byte[] data = z5.K(X0, "rift2/apps/" + name + ".jpg");
        if (data == null || data.length <= 0) {
            bitmap = null;
        } else {
            bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
        }
    } catch (Throwable ignored) {
        bitmap = null;
    }
    cache.put(name, bitmap);
    return bitmap;
}
