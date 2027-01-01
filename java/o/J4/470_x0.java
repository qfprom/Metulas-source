// FRAGMENT
// Decodes a picture at a quarter of its size and keeps it in O6 until the file changes (P6).
// Suggested name: loadCachedPreview
public final Bitmap x0(File file) {
    if (!file.isFile()) {
        return null;
    }
    if (this.O6 != null && !this.O6.isRecycled() && this.P6 == file.lastModified()) {
        return this.O6;
    }
    try {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 4;
        this.O6 = BitmapFactory.decodeFile(file.getPath(), options);
        this.P6 = file.lastModified();
    } catch (Throwable ignored) {
    }
    return this.O6;
}
