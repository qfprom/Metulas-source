// FRAGMENT
// Returns the default profile picture from the assets; cached in q6. Suggested name: defaultPhoto
public final Bitmap M3() {
    Bitmap bitmap = this.q6;
    if (bitmap != null) {
        return bitmap;
    }
    try {
        try (ByteArrayInputStream in = z5.H(this.X0, "default_pfp.png")) {
            bitmap = BitmapFactory.decodeStream(in);
            if (bitmap != null) {
                this.q6 = bitmap;
            }
        }
    } catch (Throwable ignored) {
    }
    return bitmap;
}
