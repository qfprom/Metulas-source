// FRAGMENT
// Draws a 128 px icon for a built-in panel, chosen by the last part of its package name.
// Suggested name: panelIcon
public final Bitmap t7(String packageName) {
    String text = packageName.substring(packageName.lastIndexOf(46) + 1);
    Bitmap bitmap = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888);
    Canvas canvas = new Canvas(bitmap);
    String text2 = text.equals("browser") ? "internet_filled_24" : text.equals("desktop") ? "desktop_filled_24" : text.equals("party") ? "three_people_filled_24" : text.equals("camera") ? "camera_filled_24" : text.equals("record") ? "video_capture_filled_24" : "settings_filled_24";
    Activity activity = this.X0;
    int identifier = activity.getResources().getIdentifier("v57_".concat(text2), "drawable", activity.getPackageName());
    if (identifier == 0) {
        identifier = activity.getResources().getIdentifier("v40_".concat(text2), "drawable", activity.getPackageName());
    }
    Drawable drawable = identifier == 0 ? null : activity.getDrawable(identifier);
    if (drawable == null) {
        return bitmap;
    }
    Drawable drawable2 = drawable.mutate();
    drawable2.setTint(0xFFDCDEDF);
    drawable2.setBounds(12, 12, 116, 116);
    drawable2.draw(canvas);
    return bitmap;
}
