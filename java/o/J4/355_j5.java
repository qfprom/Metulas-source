// FRAGMENT
// Returns the picture of a notification (large icon, app icon, or small icon on a coloured disc) and caches it.
// Suggested name: notificationIcon
public final Bitmap j5(StatusBarNotification statusBarNotification) {
    Activity activity = this.X0;
    String key = statusBarNotification.getKey();
    long postTime = statusBarNotification.getPostTime();
    String text = key + "@" + postTime;
    HashMap hashMap = this.e9;
    if (!hashMap.containsKey(text)) {
        Notification notification = statusBarNotification.getNotification();
        Bitmap bitmap = null;
        try {
            Icon largeIcon = notification.getLargeIcon();
            Drawable drawable = largeIcon == null ? null : largeIcon.loadDrawable(activity);
            if (drawable != null) {
                bitmap = t.w(drawable, 96);
            }
        } catch (Exception ignored) {
        }
        if (bitmap == null || J4.v0(bitmap)) {
            String packageName = statusBarNotification.getPackageName();
            HashMap hashMap2 = this.d9;
            bitmap = (Bitmap) hashMap2.get(packageName);
            if (bitmap == null && !hashMap2.containsKey(packageName)) {
                try {
                    bitmap = t.w(activity.getPackageManager().getApplicationIcon(packageName), 96);
                } catch (Exception ignored) {
                }
                hashMap2.put(packageName, bitmap);
            }
            if (bitmap == null || J4.v0(bitmap)) {
                bitmap = null;
            }
        }
        if (bitmap == null) {
            bitmap = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            Paint paint = new Paint(1);
            paint.setColor(this.i);
            canvas.drawCircle(48.0f, 48.0f, 48.0f, paint);
            Drawable drawable2 = null;
            try {
                Icon smallIcon = notification.getSmallIcon();
                drawable2 = smallIcon == null ? null : smallIcon.loadDrawable(activity);
            } catch (Exception ignored) {
            }
            if (drawable2 == null) {
                drawable2 = b4("notifications_filled_24");
                if (drawable2 != null) {
                    drawable2 = drawable2.getConstantState().newDrawable().mutate();
                }
            }
            if (drawable2 != null) {
                Drawable drawable3 = drawable2.mutate();
                drawable3.setTint(-1);
                drawable3.setBounds(24, 24, 72, 72);
                drawable3.draw(canvas);
            }
        }
        if (hashMap.size() > 64) {
            hashMap.clear();
        }
        hashMap.put(text, bitmap);
        return bitmap;
    }
    return (Bitmap) hashMap.get(text);
}
