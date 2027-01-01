// FRAGMENT
// Opens the Android share sheet for a file (image, video or any type). Suggested name: shareFile.
public final void S6(File file) {
    if (file == null) {
        return;
    }
    try {
        Uri uri = ApkProvider.a(file);
        String lowerName = file.getName().toLowerCase(Locale.ROOT);
        String mimeType = J4.r4(lowerName) ? "image/*" : J4.D4(lowerName) ? "video/*" : "*/*";
        Intent intent = new Intent("android.intent.action.SEND").setType(mimeType).putExtra("android.intent.extra.STREAM", uri).addFlags(0x10000001);
        J4.H5(20000L);
        Activity activity = this.X0;
        activity.startActivity(Intent.createChooser(intent, "Share " + file.getName()).addFlags(0x10000000));
    } catch (Throwable ignored) {
        a.k("Share: ", file.getName(), this);
    }
}
