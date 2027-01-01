// FRAGMENT
// Returns an icon from assets rift2/icons, with a cache that also keeps misses.
// Suggested name: getRiftIcon. Class, not J4 field: o.z5.
public final Bitmap P3(String name) {
    HashMap cache = this.B0;
    if (cache.containsKey(name)) {
        return (Bitmap) cache.get(name);
    }
    Bitmap bitmap = null;
    try {
        byte[] data = z5.K(this.X0, "rift2/icons/" + name + ".png");
        if (data != null && data.length > 0) {
            bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
        }
    } catch (Throwable ignored) {
    }
    cache.put(name, bitmap);
    return bitmap;
}
