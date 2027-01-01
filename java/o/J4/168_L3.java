// FRAGMENT
// Custom cover of an app from the folder custom_thumbs, cached in r6 (a missing file is cached as null). Suggested name: customCover.
public final Bitmap L3(String packageName) {
    if (packageName == null || packageName.isEmpty()) {
        return null;
    }
    HashMap cache = this.r6;
    synchronized (cache) {
        if (this.r6.containsKey(packageName)) {
            Bitmap cached = (Bitmap) this.r6.get(packageName);
            if (cached != null && !cached.isRecycled()) {
                return cached;
            }
        }
    }
    File file = this.U0(packageName);
    if (file.isFile()) {
        Bitmap decoded = BitmapFactory.decodeFile(file.getAbsolutePath());
        HashMap cacheForPut = this.r6;
        synchronized (cacheForPut) {
            this.r6.put(packageName, decoded);
        }
        return decoded;
    }
    HashMap cacheForMissing = this.r6;
    synchronized (cacheForMissing) {
        this.r6.put(packageName, null);
    }
    return null;
}
