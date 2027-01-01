// FRAGMENT
// Draws a SteamVR dashboard icon from assets steam/icons (cached in v0), or a normal icon if the picture is missing. Colour 0 means no tint.
// Used for the SteamVR menu, kept complete because the whole method belongs to it.
// Suggested name: drawSteamIcon
public final void O2(Canvas canvas, String name, float centerX, float centerY, float size, int tint) {
    if ("svr_notif".equals(name)) {
        M1(canvas, "notifications_filled_24", centerX, centerY, size, tint == 0 ? -1 : tint);
    } else {
        String assetName;
        if ("svr_audio".equals(name)) {
            assetName = "svr_volume";
        } else {
            assetName = "svr_home".equals(name) ? "home" : "svr_notif".equals(name) ? "svr_chat" : name;
        }
        HashMap iconCache = v0;
        Bitmap bitmap;
        if (iconCache.containsKey(assetName)) {
            bitmap = (Bitmap) iconCache.get(assetName);
        } else {
            try {
                byte[] data = z5.K(X0, "steam/icons/" + assetName + ".png");
                if (data == null || data.length <= 0) {
                    bitmap = null;
                } else {
                    bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
                }
            } catch (Throwable ignored) {
                bitmap = null;
            }
            iconCache.put(assetName, bitmap);
        }
        if (bitmap != null && !bitmap.isRecycled()) {
            float half = 0.5f * size;
            RectF target = new RectF(centerX - half, centerY - half, centerX + half, centerY + half);
            if (tint == 0) {
                canvas.drawBitmap(bitmap, null, target, x1);
            } else {
                Paint paint = D0;
                paint.setColorFilter(new PorterDuffColorFilter(tint, PorterDuff.Mode.SRC_IN));
                canvas.drawBitmap(bitmap, null, target, paint);
                paint.setColorFilter(null);
            }
        } else {
            String fallback;
            if ("svr_settings".equals(name)) {
                fallback = "settings_filled_24";
            } else if ("svr_people_a".equals(name)) {
                fallback = "friends_filled_24";
            } else if (!"svr_volume".equals(name) && !"svr_audio".equals(name)) {
                if ("svr_volume_mute".equals(name)) {
                    fallback = "volume_off_filled_24";
                } else if ("svr_power".equals(name)) {
                    fallback = "power_filled_24";
                } else if (!"home".equals(name) && !"svr_home".equals(name)) {
                    fallback = "back".equals(name) ? "arrow_left_filled_24" : "close".equals(name) ? "close_filled_24" : "apps_filled_48";
                } else {
                    fallback = "home_filled_24";
                }
            } else {
                fallback = "volume_on_filled_24";
            }
            M1(canvas, fallback, centerX, centerY, size, tint == 0 ? -1 : tint);
        }
    }
}
